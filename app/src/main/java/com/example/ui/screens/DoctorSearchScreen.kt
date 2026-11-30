package com.example.ui.screens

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
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.Cancel
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.EventAvailable
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.Tune
import androidx.compose.material.icons.filled.Verified
import androidx.compose.material.icons.outlined.BookmarkBorder
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.data.local.DoctorEntity
import com.example.ui.theme.OnPrimary
import com.example.ui.theme.OnSecondaryContainer
import com.example.ui.theme.OnSurface
import com.example.ui.theme.OnSurfaceVariant
import com.example.ui.theme.Outline
import com.example.ui.theme.OutlineVariant
import com.example.ui.theme.Primary
import com.example.ui.theme.PrimaryContainer
import com.example.ui.theme.Secondary
import com.example.ui.theme.SecondaryContainer
import com.example.ui.theme.SecondaryFixed
import com.example.ui.theme.SurfaceContainer
import com.example.ui.theme.SurfaceContainerHigh
import com.example.ui.theme.SurfaceContainerHighest
import com.example.ui.theme.SurfaceContainerLow
import com.example.ui.theme.SurfaceContainerLowest
import com.example.ui.theme.SurfaceVariant

enum class DoctorSortMode(val label: String) {
    DISTANCE("Distance"),
    RATING("Rating"),
    FEE("Fee")
}

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun DoctorSearchScreen(
    doctors: List<DoctorEntity>,
    selectedSpecialty: String,
    searchQuery: String,
    onSelectSpecialty: (String) -> Unit,
    onSearchQueryChange: (String) -> Unit,
    onToggleBookmark: (DoctorEntity) -> Unit,
    onBookDoctor: (String) -> Unit
) {
    var sortMode by remember { mutableStateOf(DoctorSortMode.DISTANCE) }
    var showFilterSheet by remember { mutableStateOf(false) }
    var availableTodayOnly by remember { mutableStateOf(false) }
    var maxFee by remember { mutableFloatStateOf(1500f) }
    var selectedHospital by remember { mutableStateOf<String?>(null) }

    val specialties = listOf("All", "Cardiology", "Neurology", "Dermatology", "Pediatrics")
    val hospitals = listOf("Manipal Hospital", "Fortis Hospital", "Narayana Health", "Apollo Hospital")

    val filteredDoctors = remember(
        doctors, selectedSpecialty, searchQuery, sortMode, availableTodayOnly, maxFee, selectedHospital
    ) {
        doctors.filter { doc ->
            val matchesSpec = selectedSpecialty == "All" || doc.specialty.equals(selectedSpecialty, ignoreCase = true)
            val q = searchQuery.trim().lowercase()
            val matchesQuery = q.isEmpty() ||
                doc.name.lowercase().contains(q) ||
                doc.title.lowercase().contains(q) ||
                doc.specialty.lowercase().contains(q) ||
                doc.hospitalName.lowercase().contains(q)
            val matchesAvail = !availableTodayOnly || doc.availableToday
            val matchesFee = doc.inClinicFee <= maxFee.toInt()
            val matchesHosp = selectedHospital == null || doc.hospitalName.contains(selectedHospital!!, ignoreCase = true)
            matchesSpec && matchesQuery && matchesAvail && matchesFee && matchesHosp
        }.let { list ->
            when (sortMode) {
                DoctorSortMode.DISTANCE -> list.sortedBy { it.distanceKm }
                DoctorSortMode.RATING -> list.sortedByDescending { it.rating }
                DoctorSortMode.FEE -> list.sortedBy { it.inClinicFee }
            }
        }
    }

    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
        LazyColumn(
            modifier = Modifier
                .widthIn(max = 600.dp)
                .fillMaxSize(),
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 8.dp, bottom = 28.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            // Search & Filter Bar
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Surface(
                        modifier = Modifier
                            .weight(1f)
                            .height(50.dp),
                        shape = RoundedCornerShape(12.dp),
                        color = SurfaceContainerLowest,
                        shadowElevation = 2.dp
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(horizontal = 12.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = Icons.Filled.Search,
                                contentDescription = null,
                                tint = OnSurfaceVariant,
                                modifier = Modifier.size(20.dp)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Box(modifier = Modifier.weight(1f)) {
                                if (searchQuery.isEmpty()) {
                                    Text(
                                        text = "Search doctor, specialty, clinic...",
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = Outline,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                                BasicTextField(
                                    value = searchQuery,
                                    onValueChange = onSearchQueryChange,
                                    singleLine = true,
                                    textStyle = MaterialTheme.typography.bodyMedium.copy(color = OnSurface),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .testTag("doctor_search_input")
                                )
                            }
                            if (searchQuery.isNotEmpty()) {
                                IconButton(
                                    onClick = {
                                        onSearchQueryChange("")
                                        onSelectSpecialty("All")
                                    },
                                    modifier = Modifier.size(32.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Filled.Cancel,
                                        contentDescription = "Clear search",
                                        tint = Outline,
                                        modifier = Modifier.size(18.dp)
                                    )
                                }
                            }
                        }
                    }

                    Surface(
                        modifier = Modifier
                            .size(50.dp)
                            .clip(RoundedCornerShape(12.dp))
                            .clickable { showFilterSheet = true }
                            .testTag("doctor_filter_button"),
                        shape = RoundedCornerShape(12.dp),
                        color = PrimaryContainer,
                        shadowElevation = 2.dp
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = Icons.Filled.Tune,
                                contentDescription = "Filter options",
                                tint = OnPrimary,
                                modifier = Modifier.size(22.dp)
                            )
                            Box(
                                modifier = Modifier
                                    .align(Alignment.TopEnd)
                                    .padding(10.dp)
                                    .size(8.dp)
                                    .clip(CircleShape)
                                    .background(SecondaryFixed)
                            )
                        }
                    }
                }
            }

            // Specialty Quick Filter Chips
            item {
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(specialties) { spec ->
                        val active = selectedSpecialty == spec
                        Surface(
                            modifier = Modifier
                                .clip(RoundedCornerShape(999.dp))
                                .clickable { onSelectSpecialty(spec) }
                                .testTag("specialty_chip_$spec"),
                            shape = RoundedCornerShape(999.dp),
                            color = if (active) Primary else SurfaceContainerHigh,
                            shadowElevation = if (active) 2.dp else 0.dp
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                if (active && spec == "Cardiology") {
                                    Icon(
                                        imageVector = Icons.Filled.Favorite,
                                        contentDescription = null,
                                        tint = OnPrimary,
                                        modifier = Modifier.size(15.dp)
                                    )
                                    Spacer(modifier = Modifier.width(6.dp))
                                }
                                Text(
                                    text = spec,
                                    style = MaterialTheme.typography.labelMedium,
                                    color = if (active) OnPrimary else OnSurfaceVariant
                                )
                            }
                        }
                    }
                }
            }

            // Total Count & Sort Toggles
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.Bottom) {
                        Text(
                            text = "${filteredDoctors.size}",
                            style = MaterialTheme.typography.headlineSmall,
                            color = OnSurface,
                            fontWeight = FontWeight.Bold
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = if (selectedSpecialty == "All") "Specialists nearby" else "${selectedSpecialty}ists nearby",
                            style = MaterialTheme.typography.bodySmall,
                            color = OnSurfaceVariant
                        )
                    }

                    Surface(
                        shape = RoundedCornerShape(10.dp),
                        color = SurfaceContainer
                    ) {
                        Row(modifier = Modifier.padding(3.dp)) {
                            DoctorSortMode.entries.forEach { mode ->
                                val active = sortMode == mode
                                Surface(
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(7.dp))
                                        .clickable { sortMode = mode },
                                    shape = RoundedCornerShape(7.dp),
                                    color = if (active) SurfaceContainerLowest else SurfaceContainer,
                                    shadowElevation = if (active) 1.dp else 0.dp
                                ) {
                                    Text(
                                        text = mode.label,
                                        style = MaterialTheme.typography.labelSmall,
                                        color = if (active) Primary else OnSurfaceVariant,
                                        fontWeight = if (active) FontWeight.Bold else FontWeight.Medium,
                                        modifier = Modifier.padding(horizontal = 9.dp, vertical = 5.dp)
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // Doctor Listing Cards
            if (filteredDoctors.isEmpty()) {
                item {
                    Surface(
                        shape = RoundedCornerShape(16.dp),
                        color = SurfaceContainerLow
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(28.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Icon(
                                imageVector = Icons.Filled.Search,
                                contentDescription = null,
                                tint = Secondary,
                                modifier = Modifier.size(36.dp)
                            )
                            Spacer(modifier = Modifier.height(8.dp))
                            Text(
                                text = "No matching doctors found",
                                style = MaterialTheme.typography.headlineSmall,
                                color = Primary
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = "Try clearing your search or expanding the fee filter.",
                                style = MaterialTheme.typography.bodySmall,
                                color = OnSurfaceVariant
                            )
                        }
                    }
                }
            } else {
                items(filteredDoctors, key = { it.id }) { doctor ->
                    DoctorCard(
                        doctor = doctor,
                        onToggleBookmark = { onToggleBookmark(doctor) },
                        onBookClick = { onBookDoctor(doctor.id) }
                    )
                }
            }
        }
    }

    if (showFilterSheet) {
        val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
        ModalBottomSheet(
            onDismissRequest = { showFilterSheet = false },
            sheetState = sheetState,
            containerColor = SurfaceContainerLowest
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 24.dp)
                    .padding(bottom = 28.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text("Filters & Sort", style = MaterialTheme.typography.headlineSmall, color = Primary, fontWeight = FontWeight.Bold)
                        Text("Narrow down specialists nearby", style = MaterialTheme.typography.bodySmall, color = OnSurfaceVariant)
                    }
                    Surface(
                        modifier = Modifier
                            .size(36.dp)
                            .clip(CircleShape)
                            .clickable { showFilterSheet = false },
                        shape = CircleShape,
                        color = SurfaceContainer
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(Icons.Filled.Close, contentDescription = "Close filters", tint = OnSurfaceVariant, modifier = Modifier.size(18.dp))
                        }
                    }
                }

                // Sort By
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("SORT BY", style = MaterialTheme.typography.labelSmall, color = Outline)
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        DoctorSortMode.entries.forEach { mode ->
                            val active = sortMode == mode
                            Surface(
                                modifier = Modifier
                                    .weight(1f)
                                    .clip(RoundedCornerShape(12.dp))
                                    .clickable { sortMode = mode },
                                shape = RoundedCornerShape(12.dp),
                                color = if (active) Primary else SurfaceContainer
                            ) {
                                Box(
                                    modifier = Modifier.padding(vertical = 10.dp),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(
                                        text = if (mode == DoctorSortMode.RATING) "Top Rated" else if (mode == DoctorSortMode.FEE) "Fee: Low-High" else "Distance",
                                        style = MaterialTheme.typography.labelMedium,
                                        color = if (active) OnPrimary else OnSurface
                                    )
                                }
                            }
                        }
                    }
                }

                // Availability
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("AVAILABILITY", style = MaterialTheme.typography.labelSmall, color = Outline)
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Surface(
                            modifier = Modifier
                                .weight(1f)
                                .clip(RoundedCornerShape(12.dp))
                                .clickable { availableTodayOnly = true },
                            shape = RoundedCornerShape(12.dp),
                            color = if (availableTodayOnly) SurfaceContainerLow else SurfaceContainer
                        ) {
                            Row(
                                modifier = Modifier.padding(12.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Surface(
                                    modifier = Modifier.size(20.dp),
                                    shape = RoundedCornerShape(6.dp),
                                    color = if (availableTodayOnly) Primary else SurfaceContainerHighest
                                ) {
                                    if (availableTodayOnly) {
                                        Box(contentAlignment = Alignment.Center) {
                                            Icon(Icons.Filled.Check, contentDescription = null, tint = OnPrimary, modifier = Modifier.size(14.dp))
                                        }
                                    }
                                }
                                Spacer(modifier = Modifier.width(8.dp))
                                Text("Available Today", style = MaterialTheme.typography.bodySmall, color = OnSurface)
                            }
                        }
                        Surface(
                            modifier = Modifier
                                .weight(1f)
                                .clip(RoundedCornerShape(12.dp))
                                .clickable { availableTodayOnly = false },
                            shape = RoundedCornerShape(12.dp),
                            color = if (!availableTodayOnly) SurfaceContainerLow else SurfaceContainer
                        ) {
                            Row(
                                modifier = Modifier.padding(12.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Surface(
                                    modifier = Modifier.size(20.dp),
                                    shape = RoundedCornerShape(6.dp),
                                    color = if (!availableTodayOnly) Primary else SurfaceContainerHighest
                                ) {
                                    if (!availableTodayOnly) {
                                        Box(contentAlignment = Alignment.Center) {
                                            Icon(Icons.Filled.Check, contentDescription = null, tint = OnPrimary, modifier = Modifier.size(14.dp))
                                        }
                                    }
                                }
                                Spacer(modifier = Modifier.width(8.dp))
                                Text("In Next 48 Hrs", style = MaterialTheme.typography.bodySmall, color = OnSurfaceVariant)
                            }
                        }
                    }
                }

                // Consultation Fee Slider
                Column {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text("CONSULTATION FEE", style = MaterialTheme.typography.labelSmall, color = Outline)
                        Text("Up to ₹${maxFee.toInt()}", style = MaterialTheme.typography.labelMedium, color = Primary, fontWeight = FontWeight.Bold)
                    }
                    Slider(
                        value = maxFee,
                        onValueChange = { maxFee = it },
                        valueRange = 500f..2500f,
                        colors = SliderDefaults.colors(
                            thumbColor = Primary,
                            activeTrackColor = Primary,
                            inactiveTrackColor = SurfaceContainer
                        )
                    )
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Text("₹500", style = MaterialTheme.typography.labelSmall, color = Outline)
                        Text("₹2,500+", style = MaterialTheme.typography.labelSmall, color = Outline)
                    }
                }

                // Hospital Network
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("HOSPITAL NETWORK", style = MaterialTheme.typography.labelSmall, color = Outline)
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        hospitals.forEach { hospital ->
                            val selected = selectedHospital == hospital
                            Surface(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(999.dp))
                                    .clickable {
                                        selectedHospital = if (selected) null else hospital
                                    },
                                shape = RoundedCornerShape(999.dp),
                                color = if (selected) SecondaryContainer else SurfaceContainer
                            ) {
                                Text(
                                    text = hospital,
                                    style = MaterialTheme.typography.labelMedium,
                                    color = if (selected) OnSecondaryContainer else OnSurfaceVariant,
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp)
                                )
                            }
                        }
                    }
                }

                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    Button(
                        onClick = {
                            sortMode = DoctorSortMode.DISTANCE
                            availableTodayOnly = false
                            maxFee = 2500f
                            selectedHospital = null
                            showFilterSheet = false
                        },
                        colors = ButtonDefaults.buttonColors(
                            containerColor = SurfaceContainer,
                            contentColor = OnSurfaceVariant
                        ),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.height(48.dp)
                    ) {
                        Text("Reset")
                    }
                    Button(
                        onClick = { showFilterSheet = false },
                        colors = ButtonDefaults.buttonColors(containerColor = Primary),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier
                            .weight(1f)
                            .height(48.dp)
                    ) {
                        Text("Apply Filters (${filteredDoctors.size})", fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
    }
}

@Composable
private fun DoctorCard(
    doctor: DoctorEntity,
    onToggleBookmark: () -> Unit,
    onBookClick: () -> Unit
) {
    Surface(
        shape = RoundedCornerShape(16.dp),
        color = SurfaceContainerLowest,
        shadowElevation = if (doctor.isFeatured) 4.dp else 2.dp
    ) {
        Column(modifier = Modifier.fillMaxWidth()) {
            if (doctor.isFeatured) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(5.dp)
                        .background(
                            Brush.horizontalGradient(
                                colors = listOf(Secondary, PrimaryContainer, Secondary)
                            )
                        )
                )
            }

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                // Top Row: Avatar + Basic Details
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    verticalAlignment = Alignment.Top
                ) {
                    Box(modifier = Modifier.size(66.dp)) {
                        AsyncImage(
                            model = doctor.photoUrl,
                            contentDescription = doctor.name,
                            modifier = Modifier
                                .size(64.dp)
                                .clip(RoundedCornerShape(12.dp))
                                .background(SurfaceContainer),
                            contentScale = ContentScale.Crop
                        )
                        Surface(
                            modifier = Modifier
                                .align(Alignment.BottomEnd)
                                .size(22.dp),
                            shape = CircleShape,
                            color = SurfaceContainerLowest,
                            shadowElevation = 2.dp
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(
                                    imageVector = Icons.Filled.Verified,
                                    contentDescription = "Verified Doctor",
                                    tint = Secondary,
                                    modifier = Modifier.size(15.dp)
                                )
                            }
                        }
                    }

                    Column(modifier = Modifier.weight(1f)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.Top
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = doctor.name,
                                    style = MaterialTheme.typography.headlineSmall,
                                    color = Primary,
                                    fontWeight = FontWeight.Bold,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Text(
                                    text = doctor.title,
                                    style = MaterialTheme.typography.labelMedium,
                                    color = Secondary,
                                    fontWeight = FontWeight.Bold,
                                    maxLines = 1
                                )
                            }
                            IconButton(
                                onClick = onToggleBookmark,
                                modifier = Modifier.size(36.dp)
                            ) {
                                Icon(
                                    imageVector = if (doctor.isBookmarked) Icons.Filled.Bookmark else Icons.Outlined.BookmarkBorder,
                                    contentDescription = "Bookmark doctor",
                                    tint = if (doctor.isBookmarked) Primary else Outline,
                                    modifier = Modifier.size(20.dp)
                                )
                            }
                        }
                        Text(
                            text = doctor.qualifications,
                            style = MaterialTheme.typography.bodySmall,
                            color = OnSurfaceVariant,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = "${doctor.experienceYears} yrs clinical experience",
                            style = MaterialTheme.typography.labelSmall,
                            color = Outline
                        )
                    }
                }

                // Hospital Location Banner
                Surface(
                    shape = RoundedCornerShape(10.dp),
                    color = SurfaceContainerLow
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 10.dp, vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Filled.LocationOn,
                            contentDescription = null,
                            tint = Secondary,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = buildAnnotatedString {
                                withStyle(SpanStyle(fontWeight = FontWeight.SemiBold, color = OnSurface)) {
                                    append(doctor.hospitalName)
                                }
                                append(" • ${doctor.hospitalAddress}")
                            },
                            style = MaterialTheme.typography.bodySmall,
                            color = OnSurfaceVariant,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }

                // Metrics Row: Rating + Fee
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Surface(
                            modifier = Modifier.size(24.dp),
                            shape = CircleShape,
                            color = SurfaceContainer
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(
                                    imageVector = Icons.Filled.Star,
                                    contentDescription = null,
                                    tint = Primary,
                                    modifier = Modifier.size(14.dp)
                                )
                            }
                        }
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = "${doctor.rating}",
                            style = MaterialTheme.typography.labelLarge,
                            fontWeight = FontWeight.Bold,
                            color = OnSurface
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            text = doctor.reviewCountLabel,
                            style = MaterialTheme.typography.labelSmall,
                            color = Outline
                        )
                    }

                    Row(verticalAlignment = Alignment.Bottom) {
                        Text("Fee: ", style = MaterialTheme.typography.labelSmall, color = Outline)
                        Text(
                            text = "₹${doctor.inClinicFee}",
                            style = MaterialTheme.typography.labelLarge,
                            color = Primary,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }

                // Live Availability Strip
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = SurfaceContainerLow
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 10.dp, vertical = 8.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        if (doctor.availableToday) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Box(
                                    modifier = Modifier
                                        .size(9.dp)
                                        .clip(CircleShape)
                                        .background(Secondary)
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(
                                    text = "Available Today",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = OnSecondaryContainer
                                )
                            }
                            Surface(
                                shape = RoundedCornerShape(999.dp),
                                color = SecondaryContainer
                            ) {
                                Text(
                                    text = doctor.availabilityBadgeText,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = OnSecondaryContainer,
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 3.dp)
                                )
                            }
                        } else {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(
                                    imageVector = Icons.Filled.Schedule,
                                    contentDescription = null,
                                    tint = Primary,
                                    modifier = Modifier.size(16.dp)
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = "Next Available:",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = OnSurface
                                )
                            }
                            Surface(
                                shape = RoundedCornerShape(999.dp),
                                color = SurfaceContainer
                            ) {
                                Text(
                                    text = doctor.availabilityBadgeText,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = Primary,
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 3.dp)
                                )
                            }
                        }
                    }
                }

                // Action CTA
                Button(
                    onClick = onBookClick,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp)
                        .testTag("book_doctor_${doctor.id}"),
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = if (doctor.isFeatured) Primary else SurfaceContainer,
                        contentColor = if (doctor.isFeatured) OnPrimary else Primary
                    )
                ) {
                    if (doctor.isFeatured) {
                        Icon(
                            imageVector = Icons.Filled.EventAvailable,
                            contentDescription = null,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("Book Consultation", style = MaterialTheme.typography.labelLarge)
                    } else {
                        Text("View Profile & Slots", style = MaterialTheme.typography.labelLarge)
                    }
                }
            }
        }
    }
}
