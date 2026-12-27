package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items as gridItems
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.ViewList
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.CameraAlt
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.CreateNewFolder
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material.icons.rounded.Description
import androidx.compose.material.icons.rounded.DriveFileRenameOutline
import androidx.compose.material.icons.rounded.ExpandLess
import androidx.compose.material.icons.rounded.ExpandMore
import androidx.compose.material.icons.rounded.Folder
import androidx.compose.material.icons.rounded.GridOn
import androidx.compose.material.icons.rounded.GridView
import androidx.compose.material.icons.rounded.Menu
import androidx.compose.material.icons.rounded.Merge
import androidx.compose.material.icons.rounded.MoreVert
import androidx.compose.material.icons.rounded.PhotoLibrary
import androidx.compose.material.icons.rounded.PictureAsPdf
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material.icons.rounded.StarOutline
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CheckboxDefaults
import androidx.compose.material3.DrawerValue
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalNavigationDrawer
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.rememberDrawerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.example.R
import com.example.data.model.AppSettings
import com.example.data.model.DocumentEntity
import com.example.data.model.FolderEntity
import com.example.data.model.ScanMode
import com.example.data.model.SortOption
import com.example.data.model.ViewMode
import com.example.ui.HomeFilterState
import com.example.ui.components.BlueHeaderDialog
import com.example.ui.components.NewPillBadge
import com.example.ui.components.PageCountBox
import com.example.ui.components.TextInputDialog
import com.example.ui.navigation.Screen
import com.example.ui.theme.AmberPrimary
import com.example.ui.theme.BlueSecondary
import com.example.ui.theme.CrispWhite
import com.example.ui.theme.DarkBorder
import com.example.ui.theme.DarkCard
import com.example.ui.theme.DarkCardElevated
import com.example.ui.theme.DarkDivider
import com.example.ui.theme.DarkSurface
import com.example.ui.theme.MutedGrey
import com.example.ui.theme.PureBlack
import kotlinx.coroutines.launch
import java.io.File

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeScreen(
    folders: List<FolderEntity>,
    documents: List<DocumentEntity>,
    settings: AppSettings,
    filterState: HomeFilterState,
    folderIdScope: String? = null,
    formatDate: (Long) -> String,
    formatBytes: (Long) -> String,
    onNavigate: (Screen) -> Unit,
    onBack: () -> Unit,
    onOpenDocument: (String) -> Unit,
    onOpenScanner: (ScanMode) -> Unit,
    onImportGallery: (ScanMode) -> Unit,
    onSetTag: (String) -> Unit,
    onSetSearchActive: (Boolean) -> Unit,
    onSetSearchQuery: (String) -> Unit,
    onToggleQuickAccess: () -> Unit,
    onSetViewMode: (ViewMode) -> Unit,
    onSetSortOption: (SortOption) -> Unit,
    onToggleExportFormat: () -> Unit,
    onSetSelectionMode: (Boolean) -> Unit,
    onToggleDocSelected: (String) -> Unit,
    onMergeSelected: () -> Unit,
    onTrashSelected: () -> Unit,
    onCreateFolder: (String) -> Unit,
    onRenameFolder: (String, String) -> Unit,
    onTrashFolder: (String) -> Unit,
    onRenameDoc: (String, String) -> Unit,
    onToggleFavDoc: (String) -> Unit,
    onTrashDoc: (String) -> Unit,
    onOpenSaveSheet: (DocumentEntity) -> Unit,
    onMessage: (String) -> Unit
) {
    val drawerState = rememberDrawerState(DrawerValue.Closed)
    val scope = rememberCoroutineScope()

    var showOverflow by remember { mutableStateOf(false) }
    var showImportSubmenu by remember { mutableStateOf(false) }
    var showViewSubmenu by remember { mutableStateOf(false) }
    var showSortDialog by remember { mutableStateOf(false) }
    var showCreateFolderDialog by remember { mutableStateOf(false) }
    var renameFolderTarget by remember { mutableStateOf<FolderEntity?>(null) }
    var renameDocTarget by remember { mutableStateOf<DocumentEntity?>(null) }

    val scopedFolder = remember(folderIdScope, folders) {
        folderIdScope?.let { fid -> folders.find { it.id == fid } }
    }

    // Apply tag, search, folder scoping, and sort
    val filteredDocs = remember(documents, filterState.activeTag, filterState.searchQuery, folderIdScope, settings.sortOption) {
        val base = documents.filter { doc ->
            val matchesFolder = if (folderIdScope != null) doc.folderId == folderIdScope else true
            val matchesTag = if (folderIdScope != null || filterState.activeTag == "All docs") true else doc.tag == filterState.activeTag
            val matchesSearch = if (filterState.searchQuery.isBlank()) true else {
                doc.title.contains(filterState.searchQuery, ignoreCase = true) ||
                    doc.ocrText.contains(filterState.searchQuery, ignoreCase = true)
            }
            matchesFolder && matchesTag && matchesSearch
        }
        when (settings.sortOption) {
            SortOption.NEWEST -> base.sortedByDescending { it.updatedAt }
            SortOption.OLDEST -> base.sortedBy { it.updatedAt }
            SortOption.NAME_ASC -> base.sortedBy { it.title.lowercase() }
            SortOption.NAME_DESC -> base.sortedByDescending { it.title.lowercase() }
            SortOption.SIZE_DESC -> base.sortedByDescending { it.sizeBytes }
        }
    }

    val filteredFolders = remember(folders, filterState.searchQuery, folderIdScope, filterState.activeTag) {
        if (folderIdScope != null || filterState.activeTag != "All docs") emptyList()
        else folders.filter {
            filterState.searchQuery.isBlank() || it.name.contains(filterState.searchQuery, ignoreCase = true)
        }
    }

    val docCountByFolder = remember(documents) {
        documents.groupBy { it.folderId }.mapValues { it.value.size }
    }

    val quickAccessDocs = remember(documents) {
        documents.sortedByDescending { it.updatedAt }.take(5)
    }

    ModalNavigationDrawer(
        drawerState = drawerState,
        gesturesEnabled = folderIdScope == null,
        drawerContent = {
            DocScannerDrawerContent(
                onNavigate = onNavigate,
                onCloseDrawer = { scope.launch { drawerState.close() } },
                onMessage = onMessage
            )
        }
    ) {
        Scaffold(
            containerColor = MaterialTheme.colorScheme.background,
            topBar = {
                if (filterState.selectionMode) {
                    TopAppBar(
                        colors = TopAppBarDefaults.topAppBarColors(containerColor = DarkCardElevated),
                        navigationIcon = {
                            IconButton(onClick = { onSetSelectionMode(false) }) {
                                Icon(Icons.Rounded.Close, contentDescription = "Exit selection", tint = CrispWhite)
                            }
                        },
                        title = {
                            Text("${filterState.selectedDocIds.size} selected", color = CrispWhite, style = MaterialTheme.typography.titleMedium)
                        },
                        actions = {
                            IconButton(onClick = onMergeSelected) {
                                Icon(Icons.Rounded.Merge, contentDescription = "Merge PDFs", tint = AmberPrimary)
                            }
                            IconButton(onClick = onTrashSelected) {
                                Icon(Icons.Rounded.Delete, contentDescription = "Move to trash", tint = CrispWhite)
                            }
                        }
                    )
                } else if (filterState.isSearchActive) {
                    TopAppBar(
                        colors = TopAppBarDefaults.topAppBarColors(containerColor = DarkSurface),
                        navigationIcon = {
                            IconButton(onClick = { onSetSearchActive(false) }) {
                                Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = stringResource(R.string.cd_back), tint = CrispWhite)
                            }
                        },
                        title = {
                            OutlinedTextField(
                                value = filterState.searchQuery,
                                onValueChange = onSetSearchQuery,
                                placeholder = { Text("Search docs or OCR text...", color = MutedGrey) },
                                singleLine = true,
                                colors = OutlinedTextFieldDefaults.colors(
                                    focusedBorderColor = Color.Transparent,
                                    unfocusedBorderColor = Color.Transparent,
                                    focusedTextColor = CrispWhite,
                                    unfocusedTextColor = CrispWhite
                                ),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("search_input")
                            )
                        },
                        actions = {
                            if (filterState.searchQuery.isNotEmpty()) {
                                IconButton(onClick = { onSetSearchQuery("") }) {
                                    Icon(Icons.Rounded.Close, contentDescription = "Clear search", tint = MutedGrey)
                                }
                            }
                        }
                    )
                } else {
                    TopAppBar(
                        colors = TopAppBarDefaults.topAppBarColors(containerColor = PureBlack),
                        navigationIcon = {
                            if (folderIdScope != null) {
                                IconButton(onClick = onBack) {
                                    Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = stringResource(R.string.cd_back), tint = CrispWhite)
                                }
                            } else {
                                IconButton(
                                    onClick = { scope.launch { drawerState.open() } },
                                    modifier = Modifier.testTag("open_drawer_button")
                                ) {
                                    Icon(Icons.Rounded.Menu, contentDescription = stringResource(R.string.cd_open_drawer), tint = CrispWhite)
                                }
                            }
                        },
                        title = {
                            Text(
                                text = scopedFolder?.name ?: "Doc Scanner",
                                style = MaterialTheme.typography.titleLarge,
                                color = MaterialTheme.colorScheme.onBackground,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        },
                        actions = {
                            IconButton(
                                onClick = { onSetSearchActive(true) },
                                modifier = Modifier.testTag("search_button")
                            ) {
                                Icon(Icons.Rounded.Search, contentDescription = stringResource(R.string.cd_search), tint = CrispWhite)
                            }
                            IconButton(
                                onClick = {
                                    val next = when (settings.viewMode) {
                                        ViewMode.LIST -> ViewMode.GRID
                                        ViewMode.GRID -> ViewMode.GRID_3X3
                                        ViewMode.GRID_3X3 -> ViewMode.LIST
                                    }
                                    onSetViewMode(next)
                                    onMessage("View mode: ${next.label}")
                                },
                                modifier = Modifier.testTag("view_mode_toggle")
                            ) {
                                Icon(
                                    imageVector = when (settings.viewMode) {
                                        ViewMode.LIST -> Icons.Rounded.GridView
                                        ViewMode.GRID -> Icons.Rounded.GridOn
                                        ViewMode.GRID_3X3 -> Icons.AutoMirrored.Rounded.ViewList
                                    },
                                    contentDescription = stringResource(R.string.cd_view_mode),
                                    tint = CrispWhite
                                )
                            }
                            Box {
                                IconButton(
                                    onClick = { showOverflow = true },
                                    modifier = Modifier.testTag("home_overflow_button")
                                ) {
                                    Icon(Icons.Rounded.MoreVert, contentDescription = stringResource(R.string.cd_more_options), tint = CrispWhite)
                                }
                                DropdownMenu(
                                    expanded = showOverflow,
                                    onDismissRequest = { showOverflow = false },
                                    containerColor = DarkCardElevated
                                ) {
                                    DropdownMenuItem(
                                        text = {
                                            Row(
                                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                                verticalAlignment = Alignment.CenterVertically
                                            ) {
                                                Text("PDF / JPG", color = CrispWhite)
                                                Surface(shape = RoundedCornerShape(4.dp), color = BlueSecondary) {
                                                    Text(
                                                        settings.exportFormat,
                                                        fontSize = 10.sp,
                                                        color = CrispWhite,
                                                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                                    )
                                                }
                                            }
                                        },
                                        onClick = {
                                            showOverflow = false
                                            onToggleExportFormat()
                                        }
                                    )
                                    DropdownMenuItem(
                                        text = { Text("Import  ▸", color = CrispWhite) },
                                        onClick = { showOverflow = false; showImportSubmenu = true }
                                    )
                                    DropdownMenuItem(
                                        text = { Text("PDF Tools", color = CrispWhite) },
                                        onClick = { showOverflow = false; onNavigate(Screen.PdfTools) }
                                    )
                                    DropdownMenuItem(
                                        text = { Text("Sort By", color = CrispWhite) },
                                        onClick = { showOverflow = false; showSortDialog = true }
                                    )
                                    DropdownMenuItem(
                                        text = { Text("Select", color = CrispWhite) },
                                        onClick = { showOverflow = false; onSetSelectionMode(true) }
                                    )
                                    DropdownMenuItem(
                                        text = { Text("Create Folder", color = CrispWhite) },
                                        onClick = { showOverflow = false; showCreateFolderDialog = true }
                                    )
                                    DropdownMenuItem(
                                        text = { Text("Refresh Library", color = CrispWhite) },
                                        onClick = {
                                            showOverflow = false
                                            onMessage("Local vault refreshed (${documents.size} documents)")
                                        }
                                    )
                                    DropdownMenuItem(
                                        text = { Text("View Mode  ▸", color = CrispWhite) },
                                        onClick = { showOverflow = false; showViewSubmenu = true }
                                    )
                                }
                            }
                        }
                    )
                }
            },
            floatingActionButton = {
                // Bottom-Right Dual Floating Action Button (Amber Pill: Camera + Gallery)
                Surface(
                    shape = RoundedCornerShape(32.dp),
                    color = AmberPrimary,
                    shadowElevation = 8.dp,
                    modifier = Modifier
                        .navigationBarsPadding()
                        .padding(end = 4.dp, bottom = 6.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 4.dp)
                    ) {
                        IconButton(
                            onClick = { onOpenScanner(ScanMode.DOCUMENT) },
                            modifier = Modifier
                                .size(52.dp)
                                .testTag("fab_camera")
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.CameraAlt,
                                contentDescription = stringResource(R.string.cd_camera_scan),
                                tint = Color(0xFF141100),
                                modifier = Modifier.size(26.dp)
                            )
                        }
                        Box(
                            modifier = Modifier
                                .width(1.dp)
                                .height(26.dp)
                                .background(Color(0xFF141100).copy(alpha = 0.25f))
                        )
                        IconButton(
                            onClick = { onImportGallery(ScanMode.DOCUMENT) },
                            modifier = Modifier
                                .size(52.dp)
                                .testTag("fab_gallery")
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.PhotoLibrary,
                                contentDescription = stringResource(R.string.cd_gallery_import),
                                tint = Color(0xFF141100),
                                modifier = Modifier.size(24.dp)
                            )
                        }
                    }
                }
            }
        ) { padding ->
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(padding)
            ) {
                // Folder navigation breadcrumb path
                if (folderIdScope != null && settings.folderNavPath) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp, vertical = 4.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            "Home",
                            color = BlueSecondary,
                            style = MaterialTheme.typography.bodySmall,
                            modifier = Modifier.clickable(onClick = onBack)
                        )
                        Text("  /  ", color = MutedGrey, style = MaterialTheme.typography.bodySmall)
                        Text(
                            scopedFolder?.name ?: "Folder",
                            color = CrispWhite,
                            style = MaterialTheme.typography.bodySmall
                        )
                    }
                }

                // Horizontal scrollable Tag Chips
                if (folderIdScope == null && settings.showTags) {
                    LazyRow(
                        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 10.dp),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        items(settings.customTags) { tag ->
                            val isActive = filterState.activeTag == tag
                            Surface(
                                shape = RoundedCornerShape(50),
                                color = if (isActive) AmberPrimary else DarkCard,
                                border = if (isActive) null else BorderStroke(1.dp, DarkBorder),
                                modifier = Modifier
                                    .testTag("tag_chip_${tag.lowercase().replace(" ", "_")}")
                                    .clickable { onSetTag(tag) }
                            ) {
                                Text(
                                    text = tag,
                                    color = if (isActive) Color(0xFF141100) else CrispWhite,
                                    fontWeight = if (isActive) FontWeight.Bold else FontWeight.Medium,
                                    style = MaterialTheme.typography.labelMedium,
                                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 9.dp)
                                )
                            }
                        }
                    }
                }

                // Collapsible Quick Access
                if (folderIdScope == null && settings.showQuickAccess && quickAccessDocs.isNotEmpty() && filterState.searchQuery.isBlank()) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { onToggleQuickAccess() }
                            .padding(horizontal = 16.dp, vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            text = "Quick Access",
                            style = MaterialTheme.typography.titleSmall,
                            color = CrispWhite,
                            fontWeight = FontWeight.SemiBold
                        )
                        Icon(
                            imageVector = if (filterState.quickAccessExpanded) Icons.Rounded.ExpandLess else Icons.Rounded.ExpandMore,
                            contentDescription = "Toggle Quick Access",
                            tint = MutedGrey
                        )
                    }

                    AnimatedVisibility(visible = filterState.quickAccessExpanded) {
                        LazyRow(
                            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 4.dp),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            items(quickAccessDocs, key = { "qa_${it.id}" }) { doc ->
                                Surface(
                                    shape = RoundedCornerShape(12.dp),
                                    color = DarkCard,
                                    border = BorderStroke(1.dp, DarkBorder),
                                    modifier = Modifier
                                        .width(104.dp)
                                        .clickable { onOpenDocument(doc.id) }
                                ) {
                                    Column {
                                        Box(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .height(78.dp)
                                                .background(DarkCardElevated)
                                        ) {
                                            AsyncImage(
                                                model = File(doc.thumbnailPath),
                                                contentDescription = doc.title,
                                                contentScale = ContentScale.Crop,
                                                modifier = Modifier.fillMaxSize()
                                            )
                                            if (doc.isFavourite) {
                                                Icon(
                                                    Icons.Rounded.Star,
                                                    contentDescription = null,
                                                    tint = AmberPrimary,
                                                    modifier = Modifier
                                                        .align(Alignment.TopEnd)
                                                        .padding(4.dp)
                                                        .size(16.dp)
                                                )
                                            }
                                        }
                                        Text(
                                            text = doc.title,
                                            style = MaterialTheme.typography.bodySmall,
                                            color = CrispWhite,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis,
                                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 6.dp)
                                        )
                                    }
                                }
                            }
                        }
                    }
                    Spacer(Modifier.height(6.dp))
                }

                // Empty State
                if (filteredFolders.isEmpty() && filteredDocs.isEmpty()) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .weight(1f),
                        contentAlignment = Alignment.Center
                    ) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Icon(
                                Icons.Rounded.Description,
                                contentDescription = null,
                                tint = MutedGrey,
                                modifier = Modifier.size(56.dp)
                            )
                            Spacer(Modifier.height(10.dp))
                            Text(
                                "No documents here yet",
                                style = MaterialTheme.typography.titleMedium,
                                color = CrispWhite
                            )
                            Spacer(Modifier.height(4.dp))
                            Text(
                                "Tap the amber camera or gallery button below",
                                style = MaterialTheme.typography.bodySmall,
                                color = MutedGrey
                            )
                        }
                    }
                } else {
                    when (settings.viewMode) {
                        ViewMode.LIST -> {
                            LazyColumn(
                                contentPadding = PaddingValues(start = 12.dp, end = 12.dp, top = 4.dp, bottom = 104.dp),
                                verticalArrangement = Arrangement.spacedBy(8.dp),
                                modifier = Modifier.weight(1f)
                            ) {
                                items(filteredFolders, key = { it.id }) { folder ->
                                    FolderListRow(
                                        folder = folder,
                                        docCount = docCountByFolder[folder.id] ?: 0,
                                        dateText = formatDate(folder.createdAt),
                                        onClick = { onNavigate(Screen.FolderDetail(folder.id)) },
                                        onRename = { renameFolderTarget = folder },
                                        onDelete = { onTrashFolder(folder.id) }
                                    )
                                }
                                items(filteredDocs, key = { it.id }) { doc ->
                                    DocListRow(
                                        doc = doc,
                                        dateText = formatDate(doc.updatedAt),
                                        sizeText = formatBytes(doc.sizeBytes),
                                        selectionMode = filterState.selectionMode,
                                        isSelected = filterState.selectedDocIds.contains(doc.id),
                                        onClick = {
                                            if (filterState.selectionMode) onToggleDocSelected(doc.id)
                                            else onOpenDocument(doc.id)
                                        },
                                        onToggleFav = { onToggleFavDoc(doc.id) },
                                        onRename = { renameDocTarget = doc },
                                        onSavePdf = { onOpenSaveSheet(doc) },
                                        onDelete = { onTrashDoc(doc.id) }
                                    )
                                }
                            }
                        }

                        ViewMode.GRID, ViewMode.GRID_3X3 -> {
                            val cols = if (settings.viewMode == ViewMode.GRID_3X3) 3 else 2
                            LazyVerticalGrid(
                                columns = GridCells.Fixed(cols),
                                contentPadding = PaddingValues(start = 12.dp, end = 12.dp, top = 4.dp, bottom = 104.dp),
                                horizontalArrangement = Arrangement.spacedBy(10.dp),
                                verticalArrangement = Arrangement.spacedBy(10.dp),
                                modifier = Modifier.weight(1f)
                            ) {
                                gridItems(filteredFolders, key = { it.id }) { folder ->
                                    FolderGridTile(
                                        folder = folder,
                                        docCount = docCountByFolder[folder.id] ?: 0,
                                        onClick = { onNavigate(Screen.FolderDetail(folder.id)) }
                                    )
                                }
                                gridItems(filteredDocs, key = { it.id }) { doc ->
                                    DocGridTile(
                                        doc = doc,
                                        compact = cols == 3,
                                        isSelected = filterState.selectedDocIds.contains(doc.id),
                                        selectionMode = filterState.selectionMode,
                                        onClick = {
                                            if (filterState.selectionMode) onToggleDocSelected(doc.id)
                                            else onOpenDocument(doc.id)
                                        }
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    // Import Submenu Dialog
    if (showImportSubmenu) {
        BlueHeaderDialog(title = "Import", onDismiss = { showImportSubmenu = false }) {
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                ImportOptionRow("PDF File", Icons.Rounded.PictureAsPdf, Color(0xFFFF7043)) {
                    showImportSubmenu = false
                    onImportGallery(ScanMode.DOCUMENT)
                }
                ImportOptionRow("Gallery Images", Icons.Rounded.PhotoLibrary, BlueSecondary) {
                    showImportSubmenu = false
                    onImportGallery(ScanMode.DOCUMENT)
                }
                ImportOptionRow("Passport Photo", Icons.Rounded.CameraAlt, AmberPrimary) {
                    showImportSubmenu = false
                    onOpenScanner(ScanMode.PHOTO)
                }
                ImportOptionRow("Photo ID Card", Icons.Rounded.Add, Color(0xFF4CAF50)) {
                    showImportSubmenu = false
                    onOpenScanner(ScanMode.ID_CARD)
                }
            }
        }
    }

    // View Mode Submenu Dialog
    if (showViewSubmenu) {
        BlueHeaderDialog(title = "View Mode", onDismiss = { showViewSubmenu = false }) {
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                ViewMode.entries.forEach { mode ->
                    val selected = settings.viewMode == mode
                    Surface(
                        shape = RoundedCornerShape(10.dp),
                        color = if (selected) BlueSecondary.copy(alpha = 0.2f) else Color.Transparent,
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable {
                                onSetViewMode(mode)
                                showViewSubmenu = false
                            }
                    ) {
                        Row(
                            modifier = Modifier.padding(14.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(mode.label, color = if (selected) BlueSecondary else CrispWhite, fontWeight = FontWeight.Medium)
                            if (selected) Icon(Icons.Rounded.CheckCircle, contentDescription = null, tint = BlueSecondary)
                        }
                    }
                }
            }
        }
    }

    // Sort By Dialog
    if (showSortDialog) {
        BlueHeaderDialog(title = "Sort By", onDismiss = { showSortDialog = false }) {
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                SortOption.entries.forEach { opt ->
                    val selected = settings.sortOption == opt
                    Surface(
                        shape = RoundedCornerShape(10.dp),
                        color = if (selected) AmberPrimary.copy(alpha = 0.16f) else Color.Transparent,
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable {
                                onSetSortOption(opt)
                                showSortDialog = false
                            }
                    ) {
                        Row(
                            modifier = Modifier.padding(14.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(opt.label, color = if (selected) AmberPrimary else CrispWhite, fontWeight = FontWeight.Medium)
                            if (selected) Icon(Icons.Rounded.CheckCircle, contentDescription = null, tint = AmberPrimary)
                        }
                    }
                }
            }
        }
    }

    if (showCreateFolderDialog) {
        TextInputDialog(
            title = "Create Folder",
            initialValue = "",
            label = "Folder name",
            confirmText = "Create",
            onDismiss = { showCreateFolderDialog = false },
            onConfirm = {
                if (it.isNotBlank()) onCreateFolder(it)
                showCreateFolderDialog = false
            }
        )
    }

    renameFolderTarget?.let { folder ->
        TextInputDialog(
            title = "Rename Folder",
            initialValue = folder.name,
            label = "Folder name",
            onDismiss = { renameFolderTarget = null },
            onConfirm = {
                if (it.isNotBlank()) onRenameFolder(folder.id, it)
                renameFolderTarget = null
            }
        )
    }

    renameDocTarget?.let { doc ->
        TextInputDialog(
            title = "Rename Document",
            initialValue = doc.title,
            label = "Document title",
            onDismiss = { renameDocTarget = null },
            onConfirm = {
                if (it.isNotBlank()) onRenameDoc(doc.id, it)
                renameDocTarget = null
            }
        )
    }
}

@Composable
private fun ImportOptionRow(
    title: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    tint: Color,
    onClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(10.dp))
            .clickable(onClick = onClick)
            .padding(horizontal = 8.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        Icon(icon, contentDescription = null, tint = tint)
        Text(title, color = CrispWhite, style = MaterialTheme.typography.bodyLarge)
    }
}

@Composable
private fun FolderListRow(
    folder: FolderEntity,
    docCount: Int,
    dateText: String,
    onClick: () -> Unit,
    onRename: () -> Unit,
    onDelete: () -> Unit
) {
    var menuOpen by remember { mutableStateOf(false) }

    Surface(
        shape = RoundedCornerShape(14.dp),
        color = DarkCard,
        border = BorderStroke(1.dp, DarkDivider),
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(start = 12.dp, top = 10.dp, bottom = 10.dp, end = 4.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(50.dp)
                    .clip(RoundedCornerShape(10.dp))
                    .background(BlueSecondary.copy(alpha = 0.14f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Rounded.Folder,
                    contentDescription = stringResource(R.string.cd_folder_icon),
                    tint = BlueSecondary,
                    modifier = Modifier.size(34.dp)
                )
            }
            Spacer(Modifier.width(14.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = folder.name,
                    style = MaterialTheme.typography.titleMedium,
                    color = CrispWhite,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Spacer(Modifier.height(4.dp))
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(dateText, style = MaterialTheme.typography.bodySmall, color = MutedGrey)
                    PageCountBox(docCount)
                }
            }
            Box {
                IconButton(onClick = { menuOpen = true }) {
                    Icon(Icons.Rounded.MoreVert, contentDescription = "Folder actions", tint = MutedGrey)
                }
                DropdownMenu(
                    expanded = menuOpen,
                    onDismissRequest = { menuOpen = false },
                    containerColor = DarkCardElevated
                ) {
                    DropdownMenuItem(
                        leadingIcon = { Icon(Icons.Rounded.DriveFileRenameOutline, null, tint = CrispWhite) },
                        text = { Text("Rename", color = CrispWhite) },
                        onClick = { menuOpen = false; onRename() }
                    )
                    DropdownMenuItem(
                        leadingIcon = { Icon(Icons.Rounded.Delete, null, tint = Color(0xFFEF5350)) },
                        text = { Text("Move to Trash", color = Color(0xFFEF5350)) },
                        onClick = { menuOpen = false; onDelete() }
                    )
                }
            }
        }
    }
}

@Composable
private fun DocListRow(
    doc: DocumentEntity,
    dateText: String,
    sizeText: String,
    selectionMode: Boolean,
    isSelected: Boolean,
    onClick: () -> Unit,
    onToggleFav: () -> Unit,
    onRename: () -> Unit,
    onSavePdf: () -> Unit,
    onDelete: () -> Unit
) {
    var menuOpen by remember { mutableStateOf(false) }

    Surface(
        shape = RoundedCornerShape(14.dp),
        color = if (isSelected) AmberPrimary.copy(alpha = 0.14f) else DarkCard,
        border = BorderStroke(1.dp, if (isSelected) AmberPrimary else DarkDivider),
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(start = 10.dp, top = 10.dp, bottom = 10.dp, end = 4.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            if (selectionMode) {
                Checkbox(
                    checked = isSelected,
                    onCheckedChange = { onClick() },
                    colors = CheckboxDefaults.colors(checkedColor = AmberPrimary, checkmarkColor = Color.Black)
                )
            }
            Box(
                modifier = Modifier
                    .size(width = 52.dp, height = 64.dp)
                    .clip(RoundedCornerShape(8.dp))
                    .background(DarkCardElevated)
            ) {
                AsyncImage(
                    model = File(doc.thumbnailPath),
                    contentDescription = stringResource(R.string.cd_doc_thumbnail),
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize()
                )
            }
            Spacer(Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Text(
                        text = doc.title,
                        style = MaterialTheme.typography.titleMedium,
                        color = CrispWhite,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f, fill = false)
                    )
                    if (doc.isFavourite) {
                        Icon(Icons.Rounded.Star, null, tint = AmberPrimary, modifier = Modifier.size(16.dp))
                    }
                }
                Spacer(Modifier.height(4.dp))
                Text("$dateText  •  $sizeText", style = MaterialTheme.typography.bodySmall, color = MutedGrey)
                Spacer(Modifier.height(5.dp))
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    PageCountBox(doc.pageCount.coerceAtLeast(1))
                    if (doc.isNew) NewPillBadge()
                    if (doc.tag != "All docs") {
                        Surface(
                            shape = RoundedCornerShape(4.dp),
                            color = BlueSecondary.copy(alpha = 0.16f)
                        ) {
                            Text(
                                doc.tag,
                                fontSize = 10.sp,
                                color = BlueSecondary,
                                modifier = Modifier.padding(horizontal = 6.dp, vertical = 1.dp)
                            )
                        }
                    }
                }
            }
            Box {
                IconButton(onClick = { menuOpen = true }) {
                    Icon(Icons.Rounded.MoreVert, contentDescription = "Document actions", tint = MutedGrey)
                }
                DropdownMenu(
                    expanded = menuOpen,
                    onDismissRequest = { menuOpen = false },
                    containerColor = DarkCardElevated
                ) {
                    DropdownMenuItem(
                        leadingIcon = { Icon(Icons.Rounded.PictureAsPdf, null, tint = AmberPrimary) },
                        text = { Text("Save / Export PDF", color = CrispWhite) },
                        onClick = { menuOpen = false; onSavePdf() }
                    )
                    DropdownMenuItem(
                        leadingIcon = { Icon(if (doc.isFavourite) Icons.Rounded.Star else Icons.Rounded.StarOutline, null, tint = AmberPrimary) },
                        text = { Text(if (doc.isFavourite) "Remove Favourite" else "Add to Favourite", color = CrispWhite) },
                        onClick = { menuOpen = false; onToggleFav() }
                    )
                    DropdownMenuItem(
                        leadingIcon = { Icon(Icons.Rounded.DriveFileRenameOutline, null, tint = CrispWhite) },
                        text = { Text("Rename", color = CrispWhite) },
                        onClick = { menuOpen = false; onRename() }
                    )
                    HorizontalDivider(color = DarkDivider)
                    DropdownMenuItem(
                        leadingIcon = { Icon(Icons.Rounded.Delete, null, tint = Color(0xFFEF5350)) },
                        text = { Text("Move to Trash", color = Color(0xFFEF5350)) },
                        onClick = { menuOpen = false; onDelete() }
                    )
                }
            }
        }
    }
}

@Composable
private fun FolderGridTile(
    folder: FolderEntity,
    docCount: Int,
    onClick: () -> Unit
) {
    Surface(
        shape = RoundedCornerShape(14.dp),
        color = DarkCard,
        border = BorderStroke(1.dp, DarkDivider),
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
    ) {
        Column(
            modifier = Modifier.padding(12.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Icon(Icons.Rounded.Folder, null, tint = BlueSecondary, modifier = Modifier.size(56.dp))
            Spacer(Modifier.height(6.dp))
            Text(folder.name, color = CrispWhite, style = MaterialTheme.typography.titleSmall, maxLines = 1, overflow = TextOverflow.Ellipsis)
            Spacer(Modifier.height(4.dp))
            PageCountBox(docCount)
        }
    }
}

@Composable
private fun DocGridTile(
    doc: DocumentEntity,
    compact: Boolean,
    isSelected: Boolean,
    selectionMode: Boolean,
    onClick: () -> Unit
) {
    Surface(
        shape = RoundedCornerShape(12.dp),
        color = DarkCard,
        border = BorderStroke(if (isSelected) 2.dp else 1.dp, if (isSelected) AmberPrimary else DarkDivider),
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
    ) {
        Column {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .aspectRatio(if (compact) 0.78f else 0.85f)
                    .background(DarkCardElevated)
            ) {
                AsyncImage(
                    model = File(doc.thumbnailPath),
                    contentDescription = doc.title,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize()
                )
                if (selectionMode && isSelected) {
                    Box(
                        modifier = Modifier
                            .align(Alignment.TopStart)
                            .padding(6.dp)
                            .size(22.dp)
                            .clip(CircleShape)
                            .background(AmberPrimary),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(Icons.Rounded.CheckCircle, null, tint = Color.Black, modifier = Modifier.size(18.dp))
                    }
                }
                if (doc.isNew && !compact) {
                    Box(modifier = Modifier.align(Alignment.TopEnd).padding(6.dp)) {
                        NewPillBadge()
                    }
                }
            }
            Column(modifier = Modifier.padding(horizontal = 8.dp, vertical = 6.dp)) {
                Text(
                    doc.title,
                    color = CrispWhite,
                    style = if (compact) MaterialTheme.typography.bodySmall else MaterialTheme.typography.titleSmall,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                if (!compact) {
                    Spacer(Modifier.height(3.dp))
                    PageCountBox(doc.pageCount.coerceAtLeast(1))
                }
            }
        }
    }
}
