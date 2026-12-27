package com.example.data.db

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import androidx.room.Dao
import androidx.room.Database
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.Update
import com.example.R
import com.example.data.model.DocumentEntity
import com.example.data.model.FolderEntity
import com.example.data.model.PageEntity
import com.example.data.model.SignatureEntity
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.withContext
import java.io.File
import java.io.FileOutputStream

@Dao
interface FolderDao {
    @Query("SELECT * FROM folders WHERE isTrashed = 0 ORDER BY createdAt DESC")
    fun observeActiveFolders(): Flow<List<FolderEntity>>

    @Query("SELECT * FROM folders WHERE isTrashed = 1 ORDER BY createdAt DESC")
    fun observeTrashedFolders(): Flow<List<FolderEntity>>

    @Query("SELECT * FROM folders WHERE id = :id LIMIT 1")
    suspend fun getFolderById(id: String): FolderEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(folder: FolderEntity)

    @Update
    suspend fun update(folder: FolderEntity)

    @Query("UPDATE folders SET isTrashed = 1 WHERE id = :id")
    suspend fun moveToTrash(id: String)

    @Query("UPDATE folders SET isTrashed = 0 WHERE id = :id")
    suspend fun restore(id: String)

    @Query("DELETE FROM folders WHERE id = :id")
    suspend fun deletePermanently(id: String)

    @Query("SELECT COUNT(*) FROM folders")
    suspend fun count(): Int
}

@Dao
interface DocumentDao {
    @Query("SELECT * FROM documents WHERE isTrashed = 0 ORDER BY updatedAt DESC")
    fun observeActiveDocuments(): Flow<List<DocumentEntity>>

    @Query("SELECT * FROM documents WHERE isTrashed = 1 ORDER BY updatedAt DESC")
    fun observeTrashedDocuments(): Flow<List<DocumentEntity>>

    @Query("SELECT * FROM documents WHERE isFavourite = 1 AND isTrashed = 0 ORDER BY updatedAt DESC")
    fun observeFavourites(): Flow<List<DocumentEntity>>

    @Query("SELECT * FROM documents WHERE id = :id LIMIT 1")
    suspend fun getDocumentById(id: String): DocumentEntity?

    @Query("SELECT * FROM documents WHERE folderId = :folderId AND isTrashed = 0 ORDER BY updatedAt DESC")
    fun observeDocumentsInFolder(folderId: String): Flow<List<DocumentEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(doc: DocumentEntity)

    @Update
    suspend fun update(doc: DocumentEntity)

    @Query("UPDATE documents SET isTrashed = 1 WHERE id = :id")
    suspend fun moveToTrash(id: String)

    @Query("UPDATE documents SET isTrashed = 0 WHERE id = :id")
    suspend fun restore(id: String)

    @Query("DELETE FROM documents WHERE id = :id")
    suspend fun deletePermanently(id: String)

    @Query("DELETE FROM documents WHERE isTrashed = 1")
    suspend fun emptyTrash()

    @Query("SELECT COUNT(*) FROM documents")
    suspend fun count(): Int
}

@Dao
interface PageDao {
    @Query("SELECT * FROM pages WHERE documentId = :docId ORDER BY orderIndex ASC")
    fun observePagesForDocument(docId: String): Flow<List<PageEntity>>

    @Query("SELECT * FROM pages WHERE documentId = :docId ORDER BY orderIndex ASC")
    suspend fun getPagesForDocument(docId: String): List<PageEntity>

    @Query("SELECT * FROM pages WHERE id = :pageId LIMIT 1")
    suspend fun getPageById(pageId: String): PageEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(page: PageEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(pages: List<PageEntity>)

    @Update
    suspend fun update(page: PageEntity)

    @Query("DELETE FROM pages WHERE id = :pageId")
    suspend fun deleteById(pageId: String)
}

@Dao
interface SignatureDao {
    @Query("SELECT * FROM signatures ORDER BY createdAt DESC")
    fun observeSignatures(): Flow<List<SignatureEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(signature: SignatureEntity)

    @Query("DELETE FROM signatures WHERE id = :id")
    suspend fun deleteById(id: String)
}

@Database(
    entities = [
        FolderEntity::class,
        DocumentEntity::class,
        PageEntity::class,
        SignatureEntity::class
    ],
    version = 1,
    exportSchema = false
)
abstract class AppDatabase : RoomDatabase() {
    abstract fun folderDao(): FolderDao
    abstract fun documentDao(): DocumentDao
    abstract fun pageDao(): PageDao
    abstract fun signatureDao(): SignatureDao

    companion object {
        @Volatile
        private var INSTANCE: AppDatabase? = null

        fun getInstance(context: Context): AppDatabase {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    "doc_scanner.db"
                ).build().also { INSTANCE = it }
            }
        }
    }
}

object SampleDataSeeder {
    suspend fun seedIfEmpty(context: Context, db: AppDatabase) = withContext(Dispatchers.IO) {
        if (db.folderDao().count() > 0 || db.documentDao().count() > 0) return@withContext

        val docsDir = File(context.filesDir, "docs").apply { mkdirs() }
        val now = System.currentTimeMillis()
        val day = 86_400_000L

        val workFolder = FolderEntity(id = "folder_work", name = "Office & Invoices", createdAt = now - day * 5)
        val academicFolder = FolderEntity(id = "folder_academic", name = "Academic Notes", createdAt = now - day * 3)
        val idFolder = FolderEntity(id = "folder_ids", name = "ID & Cards", createdAt = now - day * 2)

        db.folderDao().insert(workFolder)
        db.folderDao().insert(academicFolder)
        db.folderDao().insert(idFolder)

        val academicPath = copyDrawable(context, R.drawable.img_doc_academic_1798363345386, docsDir, "sample_academic.jpg")
        val cardPath = copyDrawable(context, R.drawable.img_doc_business_card_1798363343785, docsDir, "sample_card.jpg")
        val idPath = copyDrawable(context, R.drawable.img_doc_id_card_1798363345807, docsDir, "sample_id.jpg")
        val invoicePath = copyDrawable(context, R.drawable.img_doc_invoice_1798363346137, docsDir, "sample_invoice.jpg")

        val academicSize = File(academicPath).length()
        val cardSize = File(cardPath).length()
        val idSize = File(idPath).length()
        val invoiceSize = File(invoicePath).length()

        val samples = listOf(
            Triple(
                DocumentEntity(
                    id = "doc_invoice_01",
                    folderId = workFolder.id,
                    title = "Acme Digital Invoice #0412",
                    tag = "All docs",
                    createdAt = now - 3_600_000L,
                    updatedAt = now - 3_600_000L,
                    isFavourite = true,
                    isNew = true,
                    thumbnailPath = invoicePath,
                    pageCount = 1,
                    sizeBytes = invoiceSize,
                    note = "Paid receipt for annual hosting and design consultation."
                ),
                invoicePath,
                "ACME DIGITAL SOLUTIONS\nInvoice No: ADS-2023-0412\nTotal Due: \$2,066.10"
            ),
            Triple(
                DocumentEntity(
                    id = "doc_physics_01",
                    folderId = academicFolder.id,
                    title = "Physics Mechanics Notes",
                    tag = "Academic",
                    createdAt = now - day,
                    updatedAt = now - day,
                    isFavourite = true,
                    isNew = true,
                    thumbnailPath = academicPath,
                    pageCount = 1,
                    sizeBytes = academicSize,
                    note = "Newton's Laws, Work-Energy Theorem, Momentum."
                ),
                academicPath,
                "Physics: Mechanics\nNewton's Laws & Dynamics\nF = ma\nKE = 1/2 mv^2"
            ),
            Triple(
                DocumentEntity(
                    id = "doc_biz_card_01",
                    folderId = idFolder.id,
                    title = "Morgan & Co Business Card",
                    tag = "Business Card",
                    createdAt = now - day * 2,
                    updatedAt = now - day * 2,
                    isFavourite = false,
                    isNew = false,
                    thumbnailPath = cardPath,
                    pageCount = 1,
                    sizeBytes = cardSize,
                    note = "Chief Strategy Officer contact card."
                ),
                cardPath,
                "MORGAN & CO.\nAlexander Morgan\nChief Strategy Officer\n+1 (555) 010-7890"
            ),
            Triple(
                DocumentEntity(
                    id = "doc_id_card_01",
                    folderId = idFolder.id,
                    title = "Quantum Employee ID Badge",
                    tag = "ID Card",
                    createdAt = now - day * 4,
                    updatedAt = now - day * 4,
                    isFavourite = false,
                    isNew = false,
                    thumbnailPath = idPath,
                    pageCount = 1,
                    sizeBytes = idSize,
                    note = "Access badge QS-89014 valid thru 12/2026."
                ),
                idPath,
                "QUANTUM SYNERGIES\nEMPLOYEE ID\nALEX J. CHEN\nID: QS-89014"
            )
        )

        samples.forEach { (doc, path, ocr) ->
            db.documentDao().insert(doc.copy(ocrText = ocr))
            db.pageDao().insert(
                PageEntity(
                    id = "page_${doc.id}",
                    documentId = doc.id,
                    orderIndex = 0,
                    originalImagePath = path,
                    renderedImagePath = path,
                    ocrText = ocr
                )
            )
        }
    }

    private fun copyDrawable(context: Context, resId: Int, dir: File, fileName: String): String {
        val outFile = File(dir, fileName)
        if (!outFile.exists()) {
            val bmp = BitmapFactory.decodeResource(context.resources, resId)
            FileOutputStream(outFile).use { fos ->
                bmp?.compress(Bitmap.CompressFormat.JPEG, 92, fos)
            }
            bmp?.recycle()
        }
        return outFile.absolutePath
    }
}
