package com.example.data.prefs

import android.content.Context
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.example.data.model.AppSettings
import com.example.data.model.FilterPreset
import com.example.data.model.PdfSettings
import com.example.data.model.SortOption
import com.example.data.model.ViewMode
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.dataStore by preferencesDataStore(name = "doc_scanner_prefs")

class SettingsRepository(private val context: Context) {
    private object Keys {
        val DARK_THEME = booleanPreferencesKey("dark_theme")
        val SHOW_FAVOURITES = booleanPreferencesKey("show_favourites")
        val SHOW_QUICK_ACCESS = booleanPreferencesKey("show_quick_access")
        val SHOW_TAGS = booleanPreferencesKey("show_tags")
        val TEMPLATE_NAME = stringPreferencesKey("template_name")
        val SCAN_QUALITY = intPreferencesKey("scan_quality")
        val DEFAULT_FILTER = stringPreferencesKey("default_filter")
        val AUTO_SAVE_GALLERY = booleanPreferencesKey("auto_save_gallery")
        val OCR_LANGUAGE = stringPreferencesKey("ocr_language")
        val LANGUAGE = stringPreferencesKey("language")
        val RECENT_ON_HOME = booleanPreferencesKey("recent_on_home")
        val ENABLE_SYSTEM_GALLERY = booleanPreferencesKey("enable_system_gallery")
        val CAMERA_AS_HOME = booleanPreferencesKey("camera_as_home")
        val CAPTURE_SOUND = booleanPreferencesKey("capture_sound")
        val FOCUS_SOUND = booleanPreferencesKey("focus_sound")
        val AUTO_CROP = booleanPreferencesKey("auto_crop")
        val SPIRIT_LEVEL = booleanPreferencesKey("spirit_level")
        val VOLUME_CAPTURE = booleanPreferencesKey("volume_capture")
        val FOLDER_NAV_PATH = booleanPreferencesKey("folder_nav_path")
        val VIEW_MODE = stringPreferencesKey("view_mode")
        val SORT_OPTION = stringPreferencesKey("sort_option")
        val EXPORT_FORMAT = stringPreferencesKey("export_format")
        val CUSTOM_TAGS = stringPreferencesKey("custom_tags")

        // PDF & Header/Footer
        val PDF_ENABLE_HF = booleanPreferencesKey("pdf_enable_hf")
        val PDF_HEADER_TEXT = stringPreferencesKey("pdf_header_text")
        val PDF_FOOTER_TEXT = stringPreferencesKey("pdf_footer_text")
        val PDF_ENABLE_MARGIN = booleanPreferencesKey("pdf_enable_margin")
        val PDF_MARGIN_L = intPreferencesKey("pdf_margin_l")
        val PDF_MARGIN_R = intPreferencesKey("pdf_margin_r")
        val PDF_MARGIN_T = intPreferencesKey("pdf_margin_t")
        val PDF_MARGIN_B = intPreferencesKey("pdf_margin_b")
        val PDF_SHOW_PAGE_NUM = booleanPreferencesKey("pdf_show_page_num")
        val PDF_SHOW_FIRST_PAGE = booleanPreferencesKey("pdf_show_first_page")
        val PDF_NUMBERING_STYLE = stringPreferencesKey("pdf_numbering_style")
        val PDF_PAGE_NUM_FORMAT = stringPreferencesKey("pdf_page_num_format")
        val PDF_PAGE_NUM_SIZE = intPreferencesKey("pdf_page_num_size")
        val PDF_BG_COLOR = intPreferencesKey("pdf_bg_color")
        val PDF_PAGE_SIZE = stringPreferencesKey("pdf_page_size")
    }

    val settingsFlow: Flow<AppSettings> = context.dataStore.data.map { p ->
        val tagsRaw = p[Keys.CUSTOM_TAGS]
        val tags = if (tagsRaw.isNullOrBlank()) {
            listOf("All docs", "Business Card", "ID Card", "Academic")
        } else {
            tagsRaw.split("||").filter { it.isNotBlank() }
        }
        AppSettings(
            darkTheme = p[Keys.DARK_THEME] ?: true,
            showFavourites = p[Keys.SHOW_FAVOURITES] ?: true,
            showQuickAccess = p[Keys.SHOW_QUICK_ACCESS] ?: true,
            showTags = p[Keys.SHOW_TAGS] ?: true,
            defaultTemplateName = p[Keys.TEMPLATE_NAME] ?: "Scan_{date}",
            scanQuality = p[Keys.SCAN_QUALITY] ?: 88,
            defaultFilter = runCatching {
                FilterPreset.valueOf(p[Keys.DEFAULT_FILTER] ?: FilterPreset.ORIGINAL.name)
            }.getOrDefault(FilterPreset.ORIGINAL),
            autoSaveToGallery = p[Keys.AUTO_SAVE_GALLERY] ?: false,
            ocrLanguage = p[Keys.OCR_LANGUAGE] ?: "English",
            language = p[Keys.LANGUAGE] ?: "English",
            recentDocOnHome = p[Keys.RECENT_ON_HOME] ?: true,
            enableSystemGallery = p[Keys.ENABLE_SYSTEM_GALLERY] ?: true,
            cameraAsHome = p[Keys.CAMERA_AS_HOME] ?: false,
            captureSound = p[Keys.CAPTURE_SOUND] ?: true,
            focusSound = p[Keys.FOCUS_SOUND] ?: false,
            autoCrop = p[Keys.AUTO_CROP] ?: true,
            spiritLevel = p[Keys.SPIRIT_LEVEL] ?: true,
            volumeButtonsCapture = p[Keys.VOLUME_CAPTURE] ?: false,
            folderNavPath = p[Keys.FOLDER_NAV_PATH] ?: true,
            viewMode = runCatching {
                ViewMode.valueOf(p[Keys.VIEW_MODE] ?: ViewMode.LIST.name)
            }.getOrDefault(ViewMode.LIST),
            sortOption = runCatching {
                SortOption.valueOf(p[Keys.SORT_OPTION] ?: SortOption.NEWEST.name)
            }.getOrDefault(SortOption.NEWEST),
            exportFormat = p[Keys.EXPORT_FORMAT] ?: "PDF",
            customTags = tags,
            pdfSettings = PdfSettings(
                enableHeaderFooter = p[Keys.PDF_ENABLE_HF] ?: false,
                headerText = p[Keys.PDF_HEADER_TEXT] ?: "Doc Scanner",
                footerText = p[Keys.PDF_FOOTER_TEXT] ?: "",
                enableMargin = p[Keys.PDF_ENABLE_MARGIN] ?: true,
                marginLeft = p[Keys.PDF_MARGIN_L] ?: 24,
                marginRight = p[Keys.PDF_MARGIN_R] ?: 24,
                marginTop = p[Keys.PDF_MARGIN_T] ?: 24,
                marginBottom = p[Keys.PDF_MARGIN_B] ?: 24,
                showPageNumber = p[Keys.PDF_SHOW_PAGE_NUM] ?: true,
                showOnFirstPage = p[Keys.PDF_SHOW_FIRST_PAGE] ?: true,
                numberingStyle = p[Keys.PDF_NUMBERING_STYLE] ?: "1, 2, 3...",
                pageNumberFormat = p[Keys.PDF_PAGE_NUM_FORMAT] ?: "Page {current_page} of {total_count}",
                pageNumberTextSize = p[Keys.PDF_PAGE_NUM_SIZE] ?: 14,
                pdfBackgroundColor = p[Keys.PDF_BG_COLOR] ?: 0xFFFFFFFF.toInt(),
                pageSize = p[Keys.PDF_PAGE_SIZE] ?: "A4"
            )
        )
    }

    suspend fun update(transform: (AppSettings) -> AppSettings) {
        context.dataStore.edit { p ->
            val current = AppSettings(
                darkTheme = p[Keys.DARK_THEME] ?: true,
                showFavourites = p[Keys.SHOW_FAVOURITES] ?: true,
                showQuickAccess = p[Keys.SHOW_QUICK_ACCESS] ?: true,
                showTags = p[Keys.SHOW_TAGS] ?: true,
                defaultTemplateName = p[Keys.TEMPLATE_NAME] ?: "Scan_{date}",
                scanQuality = p[Keys.SCAN_QUALITY] ?: 88,
                defaultFilter = runCatching {
                    FilterPreset.valueOf(p[Keys.DEFAULT_FILTER] ?: FilterPreset.ORIGINAL.name)
                }.getOrDefault(FilterPreset.ORIGINAL),
                autoSaveToGallery = p[Keys.AUTO_SAVE_GALLERY] ?: false,
                ocrLanguage = p[Keys.OCR_LANGUAGE] ?: "English",
                language = p[Keys.LANGUAGE] ?: "English",
                recentDocOnHome = p[Keys.RECENT_ON_HOME] ?: true,
                enableSystemGallery = p[Keys.ENABLE_SYSTEM_GALLERY] ?: true,
                cameraAsHome = p[Keys.CAMERA_AS_HOME] ?: false,
                captureSound = p[Keys.CAPTURE_SOUND] ?: true,
                focusSound = p[Keys.FOCUS_SOUND] ?: false,
                autoCrop = p[Keys.AUTO_CROP] ?: true,
                spiritLevel = p[Keys.SPIRIT_LEVEL] ?: true,
                volumeButtonsCapture = p[Keys.VOLUME_CAPTURE] ?: false,
                folderNavPath = p[Keys.FOLDER_NAV_PATH] ?: true,
                viewMode = runCatching {
                    ViewMode.valueOf(p[Keys.VIEW_MODE] ?: ViewMode.LIST.name)
                }.getOrDefault(ViewMode.LIST),
                sortOption = runCatching {
                    SortOption.valueOf(p[Keys.SORT_OPTION] ?: SortOption.NEWEST.name)
                }.getOrDefault(SortOption.NEWEST),
                exportFormat = p[Keys.EXPORT_FORMAT] ?: "PDF",
                customTags = (p[Keys.CUSTOM_TAGS] ?: "All docs||Business Card||ID Card||Academic")
                    .split("||").filter { it.isNotBlank() },
                pdfSettings = PdfSettings(
                    enableHeaderFooter = p[Keys.PDF_ENABLE_HF] ?: false,
                    headerText = p[Keys.PDF_HEADER_TEXT] ?: "Doc Scanner",
                    footerText = p[Keys.PDF_FOOTER_TEXT] ?: "",
                    enableMargin = p[Keys.PDF_ENABLE_MARGIN] ?: true,
                    marginLeft = p[Keys.PDF_MARGIN_L] ?: 24,
                    marginRight = p[Keys.PDF_MARGIN_R] ?: 24,
                    marginTop = p[Keys.PDF_MARGIN_T] ?: 24,
                    marginBottom = p[Keys.PDF_MARGIN_B] ?: 24,
                    showPageNumber = p[Keys.PDF_SHOW_PAGE_NUM] ?: true,
                    showOnFirstPage = p[Keys.PDF_SHOW_FIRST_PAGE] ?: true,
                    numberingStyle = p[Keys.PDF_NUMBERING_STYLE] ?: "1, 2, 3...",
                    pageNumberFormat = p[Keys.PDF_PAGE_NUM_FORMAT] ?: "Page {current_page} of {total_count}",
                    pageNumberTextSize = p[Keys.PDF_PAGE_NUM_SIZE] ?: 14,
                    pdfBackgroundColor = p[Keys.PDF_BG_COLOR] ?: 0xFFFFFFFF.toInt(),
                    pageSize = p[Keys.PDF_PAGE_SIZE] ?: "A4"
                )
            )
            val next = transform(current)
            p[Keys.DARK_THEME] = next.darkTheme
            p[Keys.SHOW_FAVOURITES] = next.showFavourites
            p[Keys.SHOW_QUICK_ACCESS] = next.showQuickAccess
            p[Keys.SHOW_TAGS] = next.showTags
            p[Keys.TEMPLATE_NAME] = next.defaultTemplateName
            p[Keys.SCAN_QUALITY] = next.scanQuality
            p[Keys.DEFAULT_FILTER] = next.defaultFilter.name
            p[Keys.AUTO_SAVE_GALLERY] = next.autoSaveToGallery
            p[Keys.OCR_LANGUAGE] = next.ocrLanguage
            p[Keys.LANGUAGE] = next.language
            p[Keys.RECENT_ON_HOME] = next.recentDocOnHome
            p[Keys.ENABLE_SYSTEM_GALLERY] = next.enableSystemGallery
            p[Keys.CAMERA_AS_HOME] = next.cameraAsHome
            p[Keys.CAPTURE_SOUND] = next.captureSound
            p[Keys.FOCUS_SOUND] = next.focusSound
            p[Keys.AUTO_CROP] = next.autoCrop
            p[Keys.SPIRIT_LEVEL] = next.spiritLevel
            p[Keys.VOLUME_CAPTURE] = next.volumeButtonsCapture
            p[Keys.FOLDER_NAV_PATH] = next.folderNavPath
            p[Keys.VIEW_MODE] = next.viewMode.name
            p[Keys.SORT_OPTION] = next.sortOption.name
            p[Keys.EXPORT_FORMAT] = next.exportFormat
            p[Keys.CUSTOM_TAGS] = next.customTags.joinToString("||")

            val pdf = next.pdfSettings
            p[Keys.PDF_ENABLE_HF] = pdf.enableHeaderFooter
            p[Keys.PDF_HEADER_TEXT] = pdf.headerText
            p[Keys.PDF_FOOTER_TEXT] = pdf.footerText
            p[Keys.PDF_ENABLE_MARGIN] = pdf.enableMargin
            p[Keys.PDF_MARGIN_L] = pdf.marginLeft
            p[Keys.PDF_MARGIN_R] = pdf.marginRight
            p[Keys.PDF_MARGIN_T] = pdf.marginTop
            p[Keys.PDF_MARGIN_B] = pdf.marginBottom
            p[Keys.PDF_SHOW_PAGE_NUM] = pdf.showPageNumber
            p[Keys.PDF_SHOW_FIRST_PAGE] = pdf.showOnFirstPage
            p[Keys.PDF_NUMBERING_STYLE] = pdf.numberingStyle
            p[Keys.PDF_PAGE_NUM_FORMAT] = pdf.pageNumberFormat
            p[Keys.PDF_PAGE_NUM_SIZE] = pdf.pageNumberTextSize
            p[Keys.PDF_BG_COLOR] = pdf.pdfBackgroundColor
            p[Keys.PDF_PAGE_SIZE] = pdf.pageSize
        }
    }

    suspend fun resetAll() {
        context.dataStore.edit { it.clear() }
    }
}
