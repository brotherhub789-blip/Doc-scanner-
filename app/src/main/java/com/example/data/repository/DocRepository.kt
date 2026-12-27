package com.example.data.repository

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.net.Uri
import com.example.data.db.AppDatabase
import com.example.data.model.DocumentEntity
import com.example.data.model.FolderEntity
import com.example.data.model.PageEntity
import com.example.data.model.SignatureEntity
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.withContext
import java.io.File
import java.io.FileOutputStream
import java.util.UUID

class DocRepository(
    private val context: Context,
    private val db: AppDatabase
) {
    private val docsDir = File(context.filesDir, "docs").apply { mkdirs() }
    private val sigDir = File(context.filesDir, "signatures").apply { mkdirs() }

    val activeFolders: Flow<List<FolderEntity>> = db.folderDao().observeActiveFolders()
    val trashedFolders: Flow<List<FolderEntity>> = db.folderDao().observeTrashedFolders()
    val activeDocuments: Flow<List<DocumentEntity>> = db.documentDao().observeActiveDocuments()
    val trashedDocuments: Flow<List<DocumentEntity>> = db.documentDao().observeTrashedDocuments()
    val favourites: Flow<List<DocumentEntity>> = db.documentDao().observeFavourites()
    val signatures: Flow<List<SignatureEntity>> = db.signatureDao().observeSignatures()

    fun observePages(docId: String): Flow<List<PageEntity>> = db.pageDao().observePagesForDocument(docId)

    suspend fun getDocument(docId: String): DocumentEntity? = db.documentDao().getDocumentById(docId)

    suspend fun getPages(docId: String): List<PageEntity> = db.pageDao().getPagesForDocument(docId)

    suspend fun createFolder(name: String): FolderEntity {
        val folder = FolderEntity(name = name.trim())
        db.folderDao().insert(folder)
        return folder
    }

    suspend fun renameFolder(folderId: String, newName: String) {
        val f = db.folderDao().getFolderById(folderId) ?: return
        db.folderDao().update(f.copy(name = newName.trim()))
    }

    suspend fun trashFolder(folderId: String) = db.folderDao().moveToTrash(folderId)
    suspend fun restoreFolder(folderId: String) = db.folderDao().restore(folderId)
    suspend fun deleteFolderPermanently(folderId: String) = db.folderDao().deletePermanently(folderId)

    suspend fun createDocumentWithBitmap(
        title: String,
        folderId: String?,
        tag: String,
        bitmap: Bitmap,
        quality: Int = 90
    ): Pair<DocumentEntity, PageEntity> = withContext(Dispatchers.IO) {
        val docId = UUID.randomUUID().toString()
        val origFile = File(docsDir, "${docId}_p0_orig.jpg")
        val rendFile = File(docsDir, "${docId}_p0_rend.jpg")
        FileOutputStream(origFile).use { bitmap.compress(Bitmap.CompressFormat.JPEG, quality, it) }
        origFile.copyTo(rendFile, overwrite = true)

        val size = rendFile.length()
        val doc = DocumentEntity(
            id = docId,
            folderId = folderId,
            title = title,
            tag = tag,
            thumbnailPath = rendFile.absolutePath,
            pageCount = 1,
            sizeBytes = size,
            isNew = true
        )
        val page = PageEntity(
            documentId = docId,
            orderIndex = 0,
            originalImagePath = origFile.absolutePath,
            renderedImagePath = rendFile.absolutePath
        )
        db.documentDao().insert(doc)
        db.pageDao().insert(page)
        doc to page
    }

    suspend fun addPageToDocument(docId: String, bitmap: Bitmap, quality: Int = 90): PageEntity =
        withContext(Dispatchers.IO) {
            val existing = db.pageDao().getPagesForDocument(docId)
            val nextIdx = existing.size
            val pageId = UUID.randomUUID().toString()
            val origFile = File(docsDir, "${docId}_p${nextIdx}_${pageId.take(6)}_orig.jpg")
            val rendFile = File(docsDir, "${docId}_p${nextIdx}_${pageId.take(6)}_rend.jpg")
            FileOutputStream(origFile).use { bitmap.compress(Bitmap.CompressFormat.JPEG, quality, it) }
            origFile.copyTo(rendFile, overwrite = true)

            val page = PageEntity(
                id = pageId,
                documentId = docId,
                orderIndex = nextIdx,
                originalImagePath = origFile.absolutePath,
                renderedImagePath = rendFile.absolutePath
            )
            db.pageDao().insert(page)
            refreshDocumentStats(docId)
            page
        }

    suspend fun saveEditedPageBitmap(
        page: PageEntity,
        bitmap: Bitmap,
        filterName: String,
        filterIntensity: Float,
        rotationDegrees: Int,
        fineAngle: Float,
        flipH: Boolean,
        brightness: Float,
        contrast: Float,
        saturation: Float,
        exposure: Float,
        quality: Int = 90
    ): PageEntity = withContext(Dispatchers.IO) {
        val outFile = File(docsDir, "${page.documentId}_p${page.orderIndex}_edit_${System.currentTimeMillis()}.jpg")
        FileOutputStream(outFile).use { bitmap.compress(Bitmap.CompressFormat.JPEG, quality, it) }
        val updated = page.copy(
            renderedImagePath = outFile.absolutePath,
            filterName = filterName,
            filterIntensity = filterIntensity,
            rotationDegrees = rotationDegrees,
            fineAngle = fineAngle,
            flipHorizontal = flipH,
            brightness = brightness,
            contrast = contrast,
            saturation = saturation,
            exposure = exposure,
            updatedAt = System.currentTimeMillis()
        )
        db.pageDao().update(updated)
        refreshDocumentStats(page.documentId)
        updated
    }

    suspend fun refreshDocumentStats(docId: String) = withContext(Dispatchers.IO) {
        val doc = db.documentDao().getDocumentById(docId) ?: return@withContext
        val pages = db.pageDao().getPagesForDocument(docId)
        val totalSize = pages.sumOf { File(it.renderedImagePath).takeIf { f -> f.exists() }?.length() ?: 0L }
        val thumb = pages.firstOrNull()?.renderedImagePath ?: doc.thumbnailPath
        db.documentDao().update(
            doc.copy(
                pageCount = pages.size,
                sizeBytes = totalSize,
                thumbnailPath = thumb,
                updatedAt = System.currentTimeMillis()
            )
        )
    }

    suspend fun renameDocument(docId: String, newTitle: String) {
        val d = db.documentDao().getDocumentById(docId) ?: return
        db.documentDao().update(d.copy(title = newTitle.trim(), updatedAt = System.currentTimeMillis()))
    }

    suspend fun updateDocumentNote(docId: String, note: String) {
        val d = db.documentDao().getDocumentById(docId) ?: return
        db.documentDao().update(d.copy(note = note, updatedAt = System.currentTimeMillis()))
    }

    suspend fun updateDocumentOcr(docId: String, pageId: String?, text: String) {
        val d = db.documentDao().getDocumentById(docId) ?: return
        db.documentDao().update(d.copy(ocrText = text, updatedAt = System.currentTimeMillis()))
        if (pageId != null) {
            db.pageDao().getPageById(pageId)?.let { p ->
                db.pageDao().update(p.copy(ocrText = text))
            }
        }
    }

    suspend fun updateDocumentTag(docId: String, tag: String) {
        val d = db.documentDao().getDocumentById(docId) ?: return
        db.documentDao().update(d.copy(tag = tag, updatedAt = System.currentTimeMillis()))
    }

    suspend fun moveDocumentToFolder(docId: String, folderId: String?) {
        val d = db.documentDao().getDocumentById(docId) ?: return
        db.documentDao().update(d.copy(folderId = folderId, updatedAt = System.currentTimeMillis()))
    }

    suspend fun toggleFavourite(docId: String) {
        val d = db.documentDao().getDocumentById(docId) ?: return
        db.documentDao().update(d.copy(isFavourite = !d.isFavourite))
    }

    suspend fun clearNewBadge(docId: String) {
        val d = db.documentDao().getDocumentById(docId) ?: return
        if (d.isNew) db.documentDao().update(d.copy(isNew = false))
    }

    suspend fun trashDocument(docId: String) = db.documentDao().moveToTrash(docId)
    suspend fun restoreDocument(docId: String) = db.documentDao().restore(docId)
    suspend fun deleteDocumentPermanently(docId: String) = db.documentDao().deletePermanently(docId)
    suspend fun emptyTrash() = db.documentDao().emptyTrash()

    suspend fun saveSignatureBitmap(name: String, bitmap: Bitmap): SignatureEntity = withContext(Dispatchers.IO) {
        val id = UUID.randomUUID().toString()
        val file = File(sigDir, "sig_$id.png")
        FileOutputStream(file).use { bitmap.compress(Bitmap.CompressFormat.PNG, 100, it) }
        val sig = SignatureEntity(id = id, name = name, imagePath = file.absolutePath)
        db.signatureDao().insert(sig)
        sig
    }

    suspend fun deleteSignature(id: String) = db.signatureDao().deleteById(id)

    suspend fun mergeDocuments(sourceDocIds: List<String>, title: String): DocumentEntity? =
        withContext(Dispatchers.IO) {
            val allBitmaps = mutableListOf<Bitmap>()
            sourceDocIds.forEach { id ->
                val pages = db.pageDao().getPagesForDocument(id)
                pages.forEach { p ->
                    BitmapFactory.decodeFile(p.renderedImagePath)?.let { allBitmaps.add(it) }
                }
            }
            if (allBitmaps.isEmpty()) return@withContext null
            val (doc, _) = createDocumentWithBitmap(title, null, "All docs", allBitmaps.first())
            allBitmaps.drop(1).forEach { bmp -> addPageToDocument(doc.id, bmp) }
            allBitmaps.forEach { it.recycle() }
            db.documentDao().getDocumentById(doc.id)
        }

    suspend fun decodeBitmapFromUri(uri: Uri, maxDim: Int = 2048): Bitmap? = withContext(Dispatchers.IO) {
        runCatching {
            val bounds = BitmapFactory.Options().apply { inJustDecodeBounds = true }
            context.contentResolver.openInputStream(uri)?.use {
                BitmapFactory.decodeStream(it, null, bounds)
            }
            var sample = 1
            while (bounds.outWidth / sample > maxDim || bounds.outHeight / sample > maxDim) {
                sample *= 2
            }
            val opts = BitmapFactory.Options().apply { inSampleSize = sample }
            context.contentResolver.openInputStream(uri)?.use {
                BitmapFactory.decodeStream(it, null, opts)
            }
        }.getOrNull()
    }

    suspend fun saveTempBitmap(bitmap: Bitmap, prefix: String = "temp"): String = withContext(Dispatchers.IO) {
        val f = File(context.cacheDir, "${prefix}_${System.currentTimeMillis()}.jpg")
        FileOutputStream(f).use { bitmap.compress(Bitmap.CompressFormat.JPEG, 92, it) }
        f.absolutePath
    }
}
