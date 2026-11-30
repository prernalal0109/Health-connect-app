package com.example.ui.screens

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Biotech
import androidx.compose.material.icons.filled.Bloodtype
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.CloudUpload
import androidx.compose.material.icons.filled.DocumentScanner
import androidx.compose.material.icons.filled.Download
import androidx.compose.material.icons.filled.Inventory2
import androidx.compose.material.icons.filled.LocalPharmacy
import androidx.compose.material.icons.filled.Medication
import androidx.compose.material.icons.filled.MonitorHeart
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material.icons.filled.ReceiptLong
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.Sync
import androidx.compose.material.icons.filled.Verified
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.data.local.MedicalRecordEntity
import com.example.ui.components.shareText
import com.example.ui.theme.AmberWarningBg
import com.example.ui.theme.AmberWarningText
import com.example.ui.theme.OnPrimary
import com.example.ui.theme.OnSecondaryContainer
import com.example.ui.theme.OnSurface
import com.example.ui.theme.OnSurfaceVariant
import com.example.ui.theme.Primary
import com.example.ui.theme.PrimaryContainer
import com.example.ui.theme.Secondary
import com.example.ui.theme.SecondaryContainer
import com.example.ui.theme.SuccessGreenBrightBg
import com.example.ui.theme.SuccessGreenStrong
import com.example.ui.theme.SurfaceContainer
import com.example.ui.theme.SurfaceContainerHigh
import com.example.ui.theme.SurfaceContainerHighest
import com.example.ui.theme.SurfaceContainerLow
import com.example.ui.theme.SurfaceContainerLowest

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun MedicalRecordsScreen(
    records: List<MedicalRecordEntity>,
    onAddRecord: (category: String, title: String, providerAndDate: String, statusLabel: String) -> Unit,
    onNavigateToReminders: () -> Unit,
    onShowToast: (String) -> Unit
) {
    val context = LocalContext.current
    var searchQuery by remember { mutableStateOf("") }
    var selectedCategory by remember { mutableStateOf("All") }
    var syncRotationCount by remember { mutableIntStateOf(0) }
    var syncedLabel by remember { mutableStateOf("Ayushman Bharat ID synced 2 hrs ago") }
    var inspectedRecord by remember { mutableStateOf<MedicalRecordEntity?>(null) }
    var showAddRecordSheet by remember { mutableStateOf(false) }
    var showArchiveDialog by remember { mutableStateOf(false) }

    var newCategory by remember { mutableStateOf("Lab Reports") }
    var newTitle by remember { mutableStateOf("") }
    var newProvider by remember { mutableStateOf("") }
    var newStatus by remember { mutableStateOf("Normal") }

    val syncAngle by animateFloatAsState(
        targetValue = syncRotationCount * 360f,
        animationSpec = tween(durationMillis = 650),
        label = "abha_sync_spin"
    )

    // Zero-permission Android Photo Picker per Google Play Policy
    val photoPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri != null) {
            onAddRecord(
                "Lab Reports",
                "Scanned Diagnostic Document",
                "Uploaded Scan • Today",
                "Verified"
            )
        } else {
            showAddRecordSheet = true
        }
    }

    val categories = remember(records) {
        listOf(
            "All" to records.size,
            "Lab Reports" to records.count { it.category == "Lab Reports" },
            "Prescriptions" to records.count { it.category == "Prescriptions" },
            "Discharge" to records.count { it.category == "Discharge" }
        )
    }

    val filteredRecords = remember(records, selectedCategory, searchQuery) {
        records.filter { record ->
            val catMatch = selectedCategory == "All" || record.category == selectedCategory
            val q = searchQuery.trim().lowercase()
            val queryMatch = q.isEmpty() ||
                record.title.lowercase().contains(q) ||
                record.providerAndDate.lowercase().contains(q) ||
                (record.rxItemsCsv?.lowercase()?.contains(q) == true)
            catMatch && queryMatch
        }
    }

    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 600.dp),
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 16.dp, bottom = 128.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // Title & Upload CTA
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "Medical Records & Reports",
                            style = MaterialTheme.typography.headlineSmall,
                            color = Primary,
                            fontWeight = FontWeight.Bold,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = "Centralized diagnostic vault & prescriptions",
                            style = MaterialTheme.typography.bodySmall,
                            color = OnSurfaceVariant
                        )
                    }
                    Spacer(modifier = Modifier.width(8.dp))
                    Button(
                        onClick = {
                            photoPickerLauncher.launch(
                                PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                            )
                        },
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = Primary, contentColor = OnPrimary),
                        contentPadding = PaddingValues(horizontal = 14.dp, vertical = 10.dp),
                        modifier = Modifier
                            .height(48.dp)
                            .testTag("upload_record_button")
                    ) {
                        Icon(Icons.Filled.CloudUpload, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Upload", style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold)
                    }
                }
            }

            // ABHA Health Locker Banner
            item {
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = SurfaceContainer,
                    shadowElevation = 1.dp,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.weight(1f)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(38.dp)
                                    .clip(CircleShape)
                                    .background(SurfaceContainerLowest),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.Verified,
                                    contentDescription = null,
                                    tint = Secondary,
                                    modifier = Modifier.size(20.dp)
                                )
                            }
                            Spacer(modifier = Modifier.width(10.dp))
                            Column {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Text(
                                        text = "ABHA Health Locker Connected",
                                        style = MaterialTheme.typography.labelMedium,
                                        color = Primary,
                                        fontWeight = FontWeight.Bold
                                    )
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Box(
                                        modifier = Modifier
                                            .size(8.dp)
                                            .clip(CircleShape)
                                            .background(SuccessGreenStrong)
                                    )
                                }
                                Text(
                                    text = syncedLabel,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = OnSurfaceVariant,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }

                        IconButton(
                            onClick = {
                                syncRotationCount += 1
                                syncedLabel = "Ayushman Bharat ID synced just now"
                                onShowToast("ABHA Health Locker synced")
                            },
                            modifier = Modifier
                                .size(48.dp)
                                .testTag("sync_abha_locker")
                        ) {
                            Icon(
                                imageVector = Icons.Filled.Sync,
                                contentDescription = "Force Sync ABHA Locker",
                                tint = Secondary,
                                modifier = Modifier.rotate(syncAngle)
                            )
                        }
                    }
                }
            }

            // Search Bar
            item {
                OutlinedTextField(
                    value = searchQuery,
                    onValueChange = { searchQuery = it },
                    placeholder = { Text("Search lab tests, doctors, hospitals...") },
                    leadingIcon = {
                        Icon(Icons.Filled.Search, contentDescription = null, tint = OnSurfaceVariant)
                    },
                    singleLine = true,
                    shape = RoundedCornerShape(14.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedContainerColor = SurfaceContainerLow,
                        unfocusedContainerColor = SurfaceContainerLowest,
                        focusedBorderColor = Secondary,
                        unfocusedBorderColor = Color.Transparent
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("records_search_input")
                )
            }

            // Category Filter Chips
            item {
                LazyRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    items(categories) { (label, count) ->
                        val selected = selectedCategory == label
                        Surface(
                            shape = RoundedCornerShape(999.dp),
                            color = if (selected) Primary else SurfaceContainer,
                            shadowElevation = if (selected) 2.dp else 0.dp,
                            modifier = Modifier
                                .height(40.dp)
                                .clip(RoundedCornerShape(999.dp))
                                .clickable { selectedCategory = label }
                                .testTag("record_filter_$label")
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 14.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = label,
                                    style = MaterialTheme.typography.labelMedium,
                                    color = if (selected) OnPrimary else OnSurface,
                                    fontWeight = FontWeight.SemiBold
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Box(
                                    modifier = Modifier
                                        .size(18.dp)
                                        .clip(CircleShape)
                                        .background(if (selected) PrimaryContainer else SurfaceContainerHighest),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(
                                        text = "$count",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = if (selected) OnPrimary else OnSurfaceVariant
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // Diagnostic Health Pulse Card with Sparkline Canvas
            item {
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = SurfaceContainerLowest,
                    shadowElevation = 2.dp,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.padding(16.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.weight(1f)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(42.dp)
                                    .clip(RoundedCornerShape(12.dp))
                                    .background(SecondaryContainer),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.MonitorHeart,
                                    contentDescription = null,
                                    tint = OnSecondaryContainer
                                )
                            }
                            Spacer(modifier = Modifier.width(12.dp))
                            Column {
                                Text(
                                    text = "Diagnostic Health Pulse",
                                    style = MaterialTheme.typography.labelLarge,
                                    color = Primary,
                                    fontWeight = FontWeight.Bold
                                )
                                Text(
                                    text = "${records.size} clinical files verified in vault",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = OnSurfaceVariant
                                )
                            }
                        }

                        // Sparkline Canvas
                        Canvas(
                            modifier = Modifier
                                .width(68.dp)
                                .height(30.dp)
                        ) {
                            val w = size.width
                            val h = size.height
                            val points = listOf(
                                Offset(w * 0.04f, h * 0.74f),
                                Offset(w * 0.28f, h * 0.56f),
                                Offset(w * 0.50f, h * 0.80f),
                                Offset(w * 0.75f, h * 0.30f),
                                Offset(w * 0.96f, h * 0.38f)
                            )
                            val path = Path().apply {
                                moveTo(points.first().x, points.first().y)
                                points.drop(1).forEach { lineTo(it.x, it.y) }
                            }
                            drawPath(
                                path = path,
                                color = Secondary,
                                style = Stroke(
                                    width = 6f,
                                    cap = StrokeCap.Round,
                                    join = StrokeJoin.Round
                                )
                            )
                            drawCircle(
                                color = Secondary,
                                radius = 7f,
                                center = points.last()
                            )
                        }
                    }
                }
            }

            // Record List
            items(filteredRecords, key = { it.id }) { record ->
                MedicalRecordCard(
                    record = record,
                    onViewClick = { inspectedRecord = record },
                    onShareClick = {
                        shareText(
                            context,
                            record.title,
                            "HealthConnect ${record.typeBadge}: ${record.title} (${record.providerAndDate}) — Status: ${record.statusLabel}"
                        )
                    },
                    onDownloadClick = {
                        onShowToast("Downloaded ${record.title} PDF")
                    },
                    onRefillClick = {
                        onShowToast("Prescription sent to Apollo Care Pharmacy")
                        onNavigateToReminders()
                    }
                )
            }

            // Older Archives Card
            item {
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = SurfaceContainerLow,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(20.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(42.dp)
                                .clip(CircleShape)
                                .background(SurfaceContainerLowest),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Filled.Inventory2,
                                contentDescription = null,
                                tint = OnSurfaceVariant
                            )
                        }
                        Text(
                            text = "Looking for older archives?",
                            style = MaterialTheme.typography.titleMedium,
                            color = Primary,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = "Older physical scans and historical files are automatically encrypted and organized in your secure ABHA Vault.",
                            style = MaterialTheme.typography.bodySmall,
                            color = OnSurfaceVariant,
                            textAlign = TextAlign.Center
                        )
                        TextButton(
                            onClick = { showArchiveDialog = true },
                            modifier = Modifier.testTag("access_archive_button")
                        ) {
                            Text("Access 2023 & Prior Archive", color = Secondary, fontWeight = FontWeight.Bold)
                            Spacer(modifier = Modifier.width(4.dp))
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                                contentDescription = null,
                                tint = Secondary,
                                modifier = Modifier.size(16.dp)
                            )
                        }
                    }
                }
            }
        }

        // Floating Speed-Dial Buttons
        Column(
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .padding(end = 16.dp, bottom = 16.dp),
            horizontalAlignment = Alignment.End,
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Surface(
                shape = RoundedCornerShape(999.dp),
                color = SurfaceContainerLowest,
                shadowElevation = 6.dp,
                modifier = Modifier
                    .height(44.dp)
                    .clip(RoundedCornerShape(999.dp))
                    .clickable {
                        photoPickerLauncher.launch(
                            PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                        )
                    }
                    .testTag("scan_paper_fab")
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 14.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Filled.DocumentScanner,
                        contentDescription = null,
                        tint = Secondary,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "Scan Paper",
                        style = MaterialTheme.typography.labelMedium,
                        color = Primary,
                        fontWeight = FontWeight.Bold
                    )
                }
            }

            Surface(
                shape = RoundedCornerShape(999.dp),
                color = Primary,
                shadowElevation = 8.dp,
                modifier = Modifier
                    .height(54.dp)
                    .clip(RoundedCornerShape(999.dp))
                    .clickable { showAddRecordSheet = true }
                    .testTag("new_record_fab")
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 20.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Filled.Add,
                        contentDescription = null,
                        tint = OnPrimary,
                        modifier = Modifier.size(22.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "New Record",
                        style = MaterialTheme.typography.labelLarge,
                        color = OnPrimary,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }
    }

    // View Record Details Bottom Sheet
    inspectedRecord?.let { rec ->
        ModalBottomSheet(
            onDismissRequest = { inspectedRecord = null },
            sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
            containerColor = SurfaceContainerLowest
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp, vertical = 12.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Text(rec.typeBadge, style = MaterialTheme.typography.labelSmall, color = Secondary)
                Text(rec.title, style = MaterialTheme.typography.headlineSmall, color = Primary, fontWeight = FontWeight.Bold)
                Text(rec.providerAndDate, style = MaterialTheme.typography.bodySmall, color = OnSurfaceVariant)

                if (rec.metric1Label != null && rec.metric1Value != null) {
                    Surface(shape = RoundedCornerShape(12.dp), color = SurfaceContainerLow, modifier = Modifier.fillMaxWidth()) {
                        Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            Text("Key Biomarkers", style = MaterialTheme.typography.labelMedium, color = Primary, fontWeight = FontWeight.Bold)
                            Text("${rec.metric1Label}: ${rec.metric1Value}", style = MaterialTheme.typography.bodyMedium)
                            if (rec.metric2Label != null) Text("${rec.metric2Label}: ${rec.metric2Value}", style = MaterialTheme.typography.bodyMedium)
                            if (rec.metric3Label != null) Text("${rec.metric3Label}: ${rec.metric3Value}", style = MaterialTheme.typography.bodyMedium)
                        }
                    }
                }
                if (rec.doctorNoteText != null) {
                    Surface(shape = RoundedCornerShape(12.dp), color = SurfaceContainerLow, modifier = Modifier.fillMaxWidth()) {
                        Column(modifier = Modifier.padding(12.dp)) {
                            Text(rec.doctorNoteAuthor ?: "Clinician Review", style = MaterialTheme.typography.labelMedium, color = Primary, fontWeight = FontWeight.Bold)
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(rec.doctorNoteText, style = MaterialTheme.typography.bodyMedium)
                        }
                    }
                }
                if (!rec.rxItemsCsv.isNullOrBlank()) {
                    Surface(shape = RoundedCornerShape(12.dp), color = SurfaceContainerLow, modifier = Modifier.fillMaxWidth()) {
                        Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            Text("Prescribed Medications", style = MaterialTheme.typography.labelMedium, color = Primary, fontWeight = FontWeight.Bold)
                            rec.rxItemsCsv.split(",").forEach { med ->
                                Text("• ${med.trim()} — Once daily after meal", style = MaterialTheme.typography.bodyMedium)
                            }
                        }
                    }
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Button(
                        onClick = {
                            shareText(context, rec.title, "HealthConnect Record: ${rec.title} (${rec.providerAndDate})")
                        },
                        modifier = Modifier.weight(1f)
                    ) {
                        Icon(Icons.Filled.Share, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Share with Doctor")
                    }
                    TextButton(
                        onClick = { inspectedRecord = null },
                        modifier = Modifier.weight(0.6f)
                    ) {
                        Text("Close")
                    }
                }
                Spacer(modifier = Modifier.height(16.dp))
            }
        }
    }

    // Add New Record Bottom Sheet
    if (showAddRecordSheet) {
        ModalBottomSheet(
            onDismissRequest = { showAddRecordSheet = false },
            sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
            containerColor = SurfaceContainerLowest
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp, vertical = 12.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Text("Add to ABHA Health Locker", style = MaterialTheme.typography.headlineSmall, color = Primary, fontWeight = FontWeight.Bold)
                FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    listOf("Lab Reports", "Prescriptions", "Discharge").forEach { cat ->
                        FilterChip(
                            selected = newCategory == cat,
                            onClick = { newCategory = cat },
                            label = { Text(cat) }
                        )
                    }
                }
                OutlinedTextField(
                    value = newTitle,
                    onValueChange = { newTitle = it },
                    label = { Text("Report or Prescription Title") },
                    placeholder = { Text("e.g. Thyroid Function Panel (TSH)") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth().testTag("new_record_title_input")
                )
                OutlinedTextField(
                    value = newProvider,
                    onValueChange = { newProvider = it },
                    label = { Text("Lab / Hospital & Date") },
                    placeholder = { Text("e.g. Apollo Diagnostics • Today") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    listOf("Normal", "Borderline", "Verified").forEach { st ->
                        FilterChip(
                            selected = newStatus == st,
                            onClick = { newStatus = st },
                            label = { Text(st) }
                        )
                    }
                }
                Button(
                    onClick = {
                        if (newTitle.isBlank()) {
                            onShowToast("Please enter a record title")
                        } else {
                            onAddRecord(
                                newCategory,
                                newTitle.trim(),
                                newProvider.trim().ifEmpty { "Manipal Diagnostics • Today" },
                                newStatus
                            )
                            newTitle = ""
                            newProvider = ""
                            showAddRecordSheet = false
                        }
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp)
                        .testTag("save_record_button")
                ) {
                    Text("Save to Vault")
                }
                Spacer(modifier = Modifier.height(16.dp))
            }
        }
    }

    if (showArchiveDialog) {
        AlertDialog(
            onDismissRequest = { showArchiveDialog = false },
            title = { Text("2023 & Prior ABHA Archives") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("• Annual Master Health Checkup — Manipal Hospital (19 Nov 2023)", style = MaterialTheme.typography.bodyMedium)
                    Text("• Vitamin D & B12 Assay — Dr. Lal PathLabs (04 Aug 2023)", style = MaterialTheme.typography.bodyMedium)
                    Text("• Dental Prophylaxis Record — Clove Dental (12 Feb 2023)", style = MaterialTheme.typography.bodyMedium)
                }
            },
            confirmButton = {
                Button(onClick = { showArchiveDialog = false }) { Text("Close") }
            }
        )
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun MedicalRecordCard(
    record: MedicalRecordEntity,
    onViewClick: () -> Unit,
    onShareClick: () -> Unit,
    onDownloadClick: () -> Unit,
    onRefillClick: () -> Unit
) {
    val leadIcon = when {
        record.category == "Prescriptions" -> Icons.Filled.ReceiptLong
        record.title.contains("Lipid", ignoreCase = true) -> Icons.Filled.Bloodtype
        else -> Icons.Filled.Biotech
    }

    Surface(
        shape = RoundedCornerShape(16.dp),
        color = SurfaceContainerLowest,
        shadowElevation = 2.dp,
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onViewClick)
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Top
            ) {
                Row(modifier = Modifier.weight(1f)) {
                    Box(
                        modifier = Modifier
                            .size(42.dp)
                            .clip(RoundedCornerShape(12.dp))
                            .background(SurfaceContainer),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = leadIcon,
                            contentDescription = null,
                            tint = if (record.category == "Prescriptions") Secondary else Primary
                        )
                    }
                    Spacer(modifier = Modifier.width(10.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = record.typeBadge,
                            style = MaterialTheme.typography.labelSmall,
                            color = OnSurfaceVariant
                        )
                        Text(
                            text = record.title,
                            style = MaterialTheme.typography.titleMedium,
                            color = OnSurface,
                            fontWeight = FontWeight.Bold,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = record.providerAndDate,
                            style = MaterialTheme.typography.bodySmall,
                            color = OnSurfaceVariant,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
                Spacer(modifier = Modifier.width(8.dp))

                // Status Pill
                val (pillBg, pillFg, pillIcon) = when (record.statusType) {
                    "BORDERLINE" -> Triple(AmberWarningBg, AmberWarningText, Icons.Filled.Warning)
                    "RX" -> Triple(SecondaryContainer, OnSecondaryContainer, Icons.Filled.Medication)
                    else -> Triple(SuccessGreenBrightBg, SuccessGreenStrong, Icons.Filled.CheckCircle)
                }
                Surface(
                    shape = RoundedCornerShape(999.dp),
                    color = pillBg
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(pillIcon, contentDescription = null, tint = pillFg, modifier = Modifier.size(14.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            text = record.statusLabel,
                            style = MaterialTheme.typography.labelSmall,
                            color = pillFg,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }

            // Metrics 3-column bar if available
            if (record.metric1Label != null && record.metric1Value != null) {
                Surface(
                    shape = RoundedCornerShape(10.dp),
                    color = SurfaceContainerLow,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 10.dp, horizontal = 8.dp),
                        horizontalArrangement = Arrangement.SpaceEvenly
                    ) {
                        MetricColumn(record.metric1Label, record.metric1Value, Modifier.weight(1f))
                        if (record.metric2Label != null && record.metric2Value != null) {
                            MetricColumn(record.metric2Label, record.metric2Value, Modifier.weight(1f))
                        }
                        if (record.metric3Label != null && record.metric3Value != null) {
                            MetricColumn(record.metric3Label, record.metric3Value, Modifier.weight(1f))
                        }
                    }
                }
            }

            // Doctor review note callout if available
            if (record.doctorNoteAuthor != null && record.doctorNoteText != null) {
                Surface(
                    shape = RoundedCornerShape(10.dp),
                    color = SurfaceContainerLow,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.padding(10.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        AsyncImage(
                            model = record.doctorPhotoUrl,
                            contentDescription = record.doctorNoteAuthor,
                            modifier = Modifier
                                .size(30.dp)
                                .clip(CircleShape)
                                .background(SurfaceContainer),
                            contentScale = ContentScale.Crop
                        )
                        Spacer(modifier = Modifier.width(10.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = record.doctorNoteAuthor,
                                style = MaterialTheme.typography.labelSmall,
                                color = Primary,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = record.doctorNoteText,
                                style = MaterialTheme.typography.bodySmall,
                                color = OnSurfaceVariant,
                                maxLines = 2,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                }
            }

            // Prescribed Rx chips if available
            if (!record.rxItemsCsv.isNullOrBlank()) {
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    record.rxItemsCsv.split(",").forEach { item ->
                        Surface(
                            shape = RoundedCornerShape(6.dp),
                            color = SurfaceContainer
                        ) {
                            Text(
                                text = item.trim(),
                                style = MaterialTheme.typography.labelSmall,
                                color = OnSurfaceVariant,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                            )
                        }
                    }
                }
            }

            // Action Footer
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Surface(
                    shape = RoundedCornerShape(10.dp),
                    color = SurfaceContainer,
                    modifier = Modifier
                        .height(40.dp)
                        .clip(RoundedCornerShape(10.dp))
                        .clickable(onClick = onViewClick)
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = if (record.category == "Prescriptions") Icons.Filled.ReceiptLong else Icons.Filled.Visibility,
                            contentDescription = null,
                            tint = Secondary,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = if (record.category == "Prescriptions") "View Prescription" else "View Report",
                            style = MaterialTheme.typography.labelMedium,
                            color = Secondary,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }

                Row(verticalAlignment = Alignment.CenterVertically) {
                    if (record.category == "Prescriptions") {
                        Surface(
                            shape = RoundedCornerShape(10.dp),
                            color = Primary,
                            modifier = Modifier
                                .height(40.dp)
                                .clip(RoundedCornerShape(10.dp))
                                .clickable(onClick = onRefillClick)
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 12.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.LocalPharmacy,
                                    contentDescription = null,
                                    tint = OnPrimary,
                                    modifier = Modifier.size(16.dp)
                                )
                                Spacer(modifier = Modifier.width(4.dp))
                                Text(
                                    text = "Refill",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = OnPrimary,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                        Spacer(modifier = Modifier.width(4.dp))
                    } else {
                        IconButton(onClick = onDownloadClick, modifier = Modifier.size(48.dp)) {
                            Icon(Icons.Filled.Download, contentDescription = "Download PDF", tint = OnSurfaceVariant)
                        }
                    }
                    IconButton(onClick = onShareClick, modifier = Modifier.size(48.dp)) {
                        Icon(Icons.Filled.Share, contentDescription = "Share Record", tint = OnSurfaceVariant)
                    }
                    IconButton(onClick = onViewClick, modifier = Modifier.size(48.dp)) {
                        Icon(Icons.Filled.MoreVert, contentDescription = "More options", tint = OnSurfaceVariant)
                    }
                }
            }
        }
    }
}

@Composable
private fun MetricColumn(label: String, value: String, modifier: Modifier = Modifier) {
    Column(modifier = modifier, horizontalAlignment = Alignment.CenterHorizontally) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = OnSurfaceVariant,
            maxLines = 1
        )
        Text(
            text = value,
            style = MaterialTheme.typography.labelMedium,
            color = OnSurface,
            fontWeight = FontWeight.Bold,
            maxLines = 1
        )
    }
}
