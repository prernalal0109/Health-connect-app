package com.example.ui.screens

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Bedtime
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.LightMode
import androidx.compose.material.icons.filled.LocalPharmacy
import androidx.compose.material.icons.filled.Medication
import androidx.compose.material.icons.filled.MonitorHeart
import androidx.compose.material.icons.filled.NotificationImportant
import androidx.compose.material.icons.filled.NotificationsActive
import androidx.compose.material.icons.filled.NotificationsOff
import androidx.compose.material.icons.filled.Tune
import androidx.compose.material.icons.filled.Verified
import androidx.compose.material.icons.filled.VerifiedUser
import androidx.compose.material.icons.filled.WbSunny
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.local.MedicationEntity
import com.example.ui.theme.Error
import com.example.ui.theme.ErrorContainer
import com.example.ui.theme.OnError
import com.example.ui.theme.OnPrimary
import com.example.ui.theme.OnSecondaryContainer
import com.example.ui.theme.OnSecondaryFixed
import com.example.ui.theme.OnSurface
import com.example.ui.theme.OnSurfaceVariant
import com.example.ui.theme.Outline
import com.example.ui.theme.Primary
import com.example.ui.theme.PrimaryContainer
import com.example.ui.theme.Secondary
import com.example.ui.theme.SecondaryContainer
import com.example.ui.theme.SecondaryFixed
import com.example.ui.theme.SurfaceContainer
import com.example.ui.theme.SurfaceContainerHigh
import com.example.ui.theme.SurfaceContainerLow
import com.example.ui.theme.SurfaceContainerLowest
import kotlin.math.cos
import kotlin.math.sin

private data class DayPill(val label: String, val day: String, val isToday: Boolean = false)
private data class ConfettiDot(val angle: Float, val speed: Float, val radius: Float, val color: Color)

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun MedicationReminderScreen(
    medications: List<MedicationEntity>,
    onMarkTaken: (MedicationEntity) -> Unit,
    onToggleReminder: (MedicationEntity) -> Unit,
    onOrderRefill: (MedicationEntity) -> Unit,
    onAddMedication: (
        name: String,
        dosageInstructions: String,
        categoryTag: String,
        timeOfDay: String,
        scheduleTimeLabel: String
    ) -> Unit,
    onShowToast: (String) -> Unit
) {
    val weekDays = remember {
        listOf(
            DayPill("MON", "21"),
            DayPill("TUE", "22"),
            DayPill("WED", "23"),
            DayPill("Today", "24", isToday = true),
            DayPill("FRI", "25"),
            DayPill("SAT", "26")
        )
    }
    var selectedDay by remember { mutableStateOf("24") }
    var refillDismissed by remember { mutableStateOf(false) }
    var showAddMedSheet by remember { mutableStateOf(false) }
    var confettiTrigger by remember { mutableIntStateOf(0) }

    var newMedName by remember { mutableStateOf("") }
    var newMedDose by remember { mutableStateOf("1 Tablet · After meal with water") }
    var newMedTag by remember { mutableStateOf("Cardio Care") }
    var newMedSlot by remember { mutableStateOf("Morning") }

    val confettiProgress = remember { Animatable(1f) }
    val confettiDots = remember(confettiTrigger) {
        val palette = listOf(Secondary, PrimaryContainer, SecondaryFixed, Color(0xFFF2994A), Color(0xFF2C657D))
        List(32) { index ->
            val angle = (index.toFloat() / 32f) * (2f * Math.PI.toFloat())
            val speed = 160f + (index % 5) * 55f
            val radius = 7f + (index % 4) * 3f
            ConfettiDot(angle, speed, radius, palette[index % palette.size])
        }
    }

    LaunchedEffect(confettiTrigger) {
        if (confettiTrigger > 0) {
            confettiProgress.snapTo(0f)
            confettiProgress.animateTo(1f, tween(durationMillis = 1050, easing = LinearEasing))
        }
    }

    val totalCount = medications.size.coerceAtLeast(1)
    val takenCount = medications.count { it.isTaken }
    val adherencePercent = ((takenCount.toFloat() / totalCount) * 100).toInt().coerceIn(0, 100)
    val lowRefillMed = remember(medications) { medications.firstOrNull { it.isRefillLow } }

    val morningMeds = remember(medications) { medications.filter { it.timeOfDay == "Morning" } }
    val afternoonMeds = remember(medications) { medications.filter { it.timeOfDay == "Afternoon" } }
    val nightMeds = remember(medications) { medications.filter { it.timeOfDay == "Night" } }

    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 600.dp),
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 16.dp, bottom = 104.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // 6-Day Date Strip
            item {
                LazyRow(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    items(weekDays) { pill ->
                        val selected = selectedDay == pill.day
                        Surface(
                            shape = RoundedCornerShape(14.dp),
                            color = if (selected) Primary else SurfaceContainerLow,
                            shadowElevation = if (selected) 3.dp else 0.dp,
                            modifier = Modifier
                                .width(if (pill.isToday) 60.dp else 52.dp)
                                .clip(RoundedCornerShape(14.dp))
                                .clickable {
                                    selectedDay = pill.day
                                    onShowToast("Viewing schedule for ${pill.label} ${pill.day} Oct")
                                }
                                .testTag("med_day_${pill.day}")
                        ) {
                            Column(
                                modifier = Modifier.padding(vertical = 10.dp, horizontal = 4.dp),
                                horizontalAlignment = Alignment.CenterHorizontally
                            ) {
                                Text(
                                    text = pill.label.uppercase(),
                                    style = MaterialTheme.typography.labelSmall,
                                    color = if (selected) OnPrimary.copy(alpha = 0.85f) else Outline
                                )
                                Spacer(modifier = Modifier.height(2.dp))
                                Text(
                                    text = pill.day,
                                    style = MaterialTheme.typography.titleMedium,
                                    color = if (selected) OnPrimary else OnSurface,
                                    fontWeight = FontWeight.Bold
                                )
                                if (pill.isToday) {
                                    Spacer(modifier = Modifier.height(3.dp))
                                    Box(
                                        modifier = Modifier
                                            .size(6.dp)
                                            .clip(CircleShape)
                                            .background(if (selected) SecondaryFixed else Secondary)
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // Adherence Hero Card with Canvas Progress Ring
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
                        Column(
                            modifier = Modifier.weight(1f),
                            verticalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(
                                    imageVector = Icons.Filled.Verified,
                                    contentDescription = null,
                                    tint = Secondary,
                                    modifier = Modifier.size(16.dp)
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = "DAILY ROUTINE HEALTH",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = Secondary,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                            Text(
                                text = "Today's Adherence: $adherencePercent%",
                                style = MaterialTheme.typography.titleLarge,
                                color = Primary,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = "Great pacing! $takenCount of $totalCount prescribed doses marked on schedule.",
                                style = MaterialTheme.typography.bodySmall,
                                color = OnSurfaceVariant
                            )
                        }

                        Spacer(modifier = Modifier.width(12.dp))

                        Box(
                            modifier = Modifier.size(70.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Canvas(modifier = Modifier.fillMaxSize()) {
                                val strokeWidth = 14f
                                drawArc(
                                    color = SurfaceContainer,
                                    startAngle = -90f,
                                    sweepAngle = 360f,
                                    useCenter = false,
                                    style = Stroke(width = strokeWidth, cap = StrokeCap.Round)
                                )
                                drawArc(
                                    color = Secondary,
                                    startAngle = -90f,
                                    sweepAngle = 360f * (adherencePercent / 100f),
                                    useCenter = false,
                                    style = Stroke(width = strokeWidth, cap = StrokeCap.Round)
                                )
                            }
                            Text(
                                text = "$adherencePercent%",
                                style = MaterialTheme.typography.labelLarge,
                                color = Primary,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }
            }

            // Refill Critical Alert Banner
            if (lowRefillMed != null && !refillDismissed) {
                item {
                    Surface(
                        shape = RoundedCornerShape(16.dp),
                        color = ErrorContainer.copy(alpha = 0.65f),
                        shadowElevation = 1.dp,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier.padding(16.dp),
                            verticalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Row(verticalAlignment = Alignment.Top) {
                                Box(
                                    modifier = Modifier
                                        .size(38.dp)
                                        .clip(CircleShape)
                                        .background(Error),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        imageVector = Icons.Filled.NotificationImportant,
                                        contentDescription = null,
                                        tint = OnError,
                                        modifier = Modifier.size(20.dp)
                                    )
                                }
                                Spacer(modifier = Modifier.width(12.dp))
                                Column(modifier = Modifier.weight(1f)) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Text(
                                            text = "REFILL REMINDER",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = Error,
                                            fontWeight = FontWeight.Bold
                                        )
                                        Surface(
                                            shape = RoundedCornerShape(999.dp),
                                            color = SurfaceContainerLowest
                                        ) {
                                            Text(
                                                text = "${lowRefillMed.refillDaysLeft} Days Left",
                                                style = MaterialTheme.typography.labelSmall,
                                                color = Error,
                                                fontWeight = FontWeight.Bold,
                                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                                            )
                                        }
                                    }
                                    Spacer(modifier = Modifier.height(2.dp))
                                    Text(
                                        text = lowRefillMed.name,
                                        style = MaterialTheme.typography.titleMedium,
                                        color = OnSurface,
                                        fontWeight = FontWeight.Bold
                                    )
                                    Text(
                                        text = "Only ${lowRefillMed.tabletsRemaining} tablets remaining in your current prescription box.",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = OnSurfaceVariant
                                    )
                                }
                            }

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.End
                            ) {
                                Surface(
                                    shape = RoundedCornerShape(10.dp),
                                    color = SurfaceContainerLowest,
                                    modifier = Modifier
                                        .height(44.dp)
                                        .clip(RoundedCornerShape(10.dp))
                                        .clickable { refillDismissed = true }
                                ) {
                                    Box(
                                        modifier = Modifier.padding(horizontal = 16.dp),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Text(
                                            text = "Dismiss",
                                            style = MaterialTheme.typography.labelMedium,
                                            color = OnSurfaceVariant,
                                            fontWeight = FontWeight.SemiBold
                                        )
                                    }
                                }
                                Spacer(modifier = Modifier.width(8.dp))
                                Button(
                                    onClick = { onOrderRefill(lowRefillMed) },
                                    shape = RoundedCornerShape(10.dp),
                                    colors = ButtonDefaults.buttonColors(containerColor = Primary, contentColor = OnPrimary),
                                    modifier = Modifier
                                        .height(44.dp)
                                        .testTag("order_refill_button")
                                ) {
                                    Icon(Icons.Filled.LocalPharmacy, contentDescription = null, modifier = Modifier.size(16.dp))
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text("Order from Pharmacy", style = MaterialTheme.typography.labelMedium)
                                }
                            }
                        }
                    }
                }
            }

            // Section Header
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Today's Med Schedule",
                        style = MaterialTheme.typography.titleMedium,
                        color = Primary,
                        fontWeight = FontWeight.Bold
                    )
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Filled.Tune,
                            contentDescription = null,
                            tint = Secondary,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            text = "Auto-logged via Sensor",
                            style = MaterialTheme.typography.labelSmall,
                            color = OnSurfaceVariant
                        )
                    }
                }
            }

            // Morning Group
            if (morningMeds.isNotEmpty()) {
                item {
                    TimelineGroupHeader(
                        icon = Icons.Filled.WbSunny,
                        iconBg = SurfaceContainerHigh,
                        iconTint = Primary,
                        title = "Morning",
                        subtitle = "After Breakfast · 8:30 AM",
                        badgeText = if (morningMeds.all { it.isTaken }) "Completed" else "Pending",
                        badgeBg = SecondaryContainer.copy(alpha = 0.5f),
                        badgeTint = OnSecondaryContainer
                    )
                }
                items(morningMeds, key = { it.id }) { med ->
                    MedicationScheduleCard(
                        medication = med,
                        highlightDue = false,
                        showBellToggle = false,
                        onTakeNow = {
                            confettiTrigger += 1
                            onMarkTaken(med)
                        },
                        onToggleBell = { onToggleReminder(med) }
                    )
                }
            }

            // Afternoon Group
            if (afternoonMeds.isNotEmpty()) {
                item {
                    val allTaken = afternoonMeds.all { it.isTaken }
                    TimelineGroupHeader(
                        icon = Icons.Filled.LightMode,
                        iconBg = SecondaryContainer.copy(alpha = 0.6f),
                        iconTint = Secondary,
                        title = "Afternoon",
                        subtitle = "After Lunch · 1:30 PM",
                        badgeText = if (allTaken) "Completed" else "Due Now",
                        badgeBg = if (allTaken) SecondaryContainer.copy(alpha = 0.5f) else SecondaryFixed,
                        badgeTint = if (allTaken) OnSecondaryContainer else OnSecondaryFixed
                    )
                }
                items(afternoonMeds, key = { it.id }) { med ->
                    MedicationScheduleCard(
                        medication = med,
                        highlightDue = !med.isTaken,
                        showBellToggle = false,
                        onTakeNow = {
                            confettiTrigger += 1
                            onMarkTaken(med)
                        },
                        onToggleBell = { onToggleReminder(med) }
                    )
                }
            }

            // Night Group
            if (nightMeds.isNotEmpty()) {
                item {
                    val allTaken = nightMeds.all { it.isTaken }
                    TimelineGroupHeader(
                        icon = Icons.Filled.Bedtime,
                        iconBg = SurfaceContainer,
                        iconTint = OnSurfaceVariant,
                        title = "Night",
                        subtitle = "Before Bed · 10:00 PM",
                        badgeText = if (allTaken) "Completed" else "Upcoming",
                        badgeBg = SurfaceContainer,
                        badgeTint = OnSurfaceVariant
                    )
                }
                items(nightMeds, key = { it.id }) { med ->
                    MedicationScheduleCard(
                        medication = med,
                        highlightDue = false,
                        showBellToggle = true,
                        onTakeNow = {
                            confettiTrigger += 1
                            onMarkTaken(med)
                        },
                        onToggleBell = { onToggleReminder(med) }
                    )
                }
            }

            // Streak Banner
            item {
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = SurfaceContainerLow,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.padding(16.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier
                                .size(42.dp)
                                .clip(CircleShape)
                                .background(SurfaceContainer),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Filled.Favorite,
                                contentDescription = null,
                                tint = Secondary
                            )
                        }
                        Spacer(modifier = Modifier.width(12.dp))
                        Column {
                            Text(
                                text = "4-Day Medication Streak!",
                                style = MaterialTheme.typography.labelLarge,
                                color = Primary,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = "Consistency is the secret to heart stability. Keep up the rhythm!",
                                style = MaterialTheme.typography.bodySmall,
                                color = OnSurfaceVariant
                            )
                        }
                    }
                }
            }
        }

        // Bottom Floating CTA Pill
        Surface(
            shape = RoundedCornerShape(999.dp),
            color = Primary,
            shadowElevation = 8.dp,
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .padding(horizontal = 24.dp, vertical = 16.dp)
                .height(52.dp)
                .clip(RoundedCornerShape(999.dp))
                .clickable { showAddMedSheet = true }
                .testTag("add_medication_fab")
        ) {
            Row(
                modifier = Modifier.padding(horizontal = 24.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(Icons.Filled.Add, contentDescription = null, tint = OnPrimary, modifier = Modifier.size(22.dp))
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = "Add Medicine / Scan Rx",
                    style = MaterialTheme.typography.labelLarge,
                    color = OnPrimary,
                    fontWeight = FontWeight.Bold
                )
            }
        }

        // Confetti Celebration Overlay
        if (confettiTrigger > 0 && confettiProgress.value < 1f) {
            Canvas(modifier = Modifier.fillMaxSize()) {
                val t = confettiProgress.value
                val cx = size.width / 2f
                val cy = size.height * 0.45f
                val alpha = (1f - t).coerceIn(0f, 1f)
                confettiDots.forEach { dot ->
                    val dist = dot.speed * t
                    val x = cx + cos(dot.angle) * dist
                    val y = cy + sin(dot.angle) * dist + (180f * t * t)
                    drawCircle(
                        color = dot.color.copy(alpha = alpha),
                        radius = dot.radius,
                        center = Offset(x, y)
                    )
                }
            }
        }
    }

    if (showAddMedSheet) {
        ModalBottomSheet(
            onDismissRequest = { showAddMedSheet = false },
            sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
            containerColor = SurfaceContainerLowest
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp, vertical = 12.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Text("Add Daily Medication", style = MaterialTheme.typography.headlineSmall, color = Primary, fontWeight = FontWeight.Bold)
                OutlinedTextField(
                    value = newMedName,
                    onValueChange = { newMedName = it },
                    label = { Text("Medicine Name & Strength") },
                    placeholder = { Text("e.g. Metformin 500mg") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth().testTag("new_med_name_input")
                )
                OutlinedTextField(
                    value = newMedDose,
                    onValueChange = { newMedDose = it },
                    label = { Text("Dosage Instructions") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    listOf("Morning", "Afternoon", "Night").forEach { slot ->
                        FilterChip(
                            selected = newMedSlot == slot,
                            onClick = { newMedSlot = slot },
                            label = { Text(slot) }
                        )
                    }
                }
                OutlinedTextField(
                    value = newMedTag,
                    onValueChange = { newMedTag = it },
                    label = { Text("Category Tag") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                Button(
                    onClick = {
                        if (newMedName.isBlank()) {
                            onShowToast("Please enter a medicine name")
                        } else {
                            val scheduleLabel = when (newMedSlot) {
                                "Morning" -> "After Breakfast · 8:30 AM"
                                "Afternoon" -> "After Lunch · 1:30 PM"
                                else -> "Before Bed · 10:00 PM"
                            }
                            onAddMedication(
                                newMedName.trim(),
                                newMedDose.trim().ifEmpty { "1 Tablet · With water" },
                                newMedTag.trim().ifEmpty { "Daily Care" },
                                newMedSlot,
                                scheduleLabel
                            )
                            newMedName = ""
                            showAddMedSheet = false
                        }
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp)
                        .testTag("save_medication_button")
                ) {
                    Text("Add to Schedule")
                }
                Spacer(modifier = Modifier.height(16.dp))
            }
        }
    }
}

@Composable
private fun TimelineGroupHeader(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    iconBg: Color,
    iconTint: Color,
    title: String,
    subtitle: String,
    badgeText: String,
    badgeBg: Color,
    badgeTint: Color
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Box(
                modifier = Modifier
                    .size(28.dp)
                    .clip(CircleShape)
                    .background(iconBg),
                contentAlignment = Alignment.Center
            ) {
                Icon(icon, contentDescription = null, tint = iconTint, modifier = Modifier.size(16.dp))
            }
            Spacer(modifier = Modifier.width(8.dp))
            Text(
                text = title,
                style = MaterialTheme.typography.labelLarge,
                color = Primary,
                fontWeight = FontWeight.Bold
            )
            Spacer(modifier = Modifier.width(6.dp))
            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodySmall,
                color = OnSurfaceVariant
            )
        }
        Surface(shape = RoundedCornerShape(999.dp), color = badgeBg) {
            Text(
                text = badgeText,
                style = MaterialTheme.typography.labelSmall,
                color = badgeTint,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
            )
        }
    }
}

@Composable
private fun MedicationScheduleCard(
    medication: MedicationEntity,
    highlightDue: Boolean,
    showBellToggle: Boolean,
    onTakeNow: () -> Unit,
    onToggleBell: () -> Unit
) {
    val cardBorder = if (highlightDue) {
        Modifier.border(1.dp, Secondary.copy(alpha = 0.28f), RoundedCornerShape(16.dp))
    } else {
        Modifier
    }

    Surface(
        shape = RoundedCornerShape(16.dp),
        color = SurfaceContainerLowest,
        shadowElevation = if (highlightDue) 4.dp else 2.dp,
        modifier = Modifier
            .fillMaxWidth()
            .then(cardBorder)
    ) {
        Row(
            modifier = Modifier.padding(14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.weight(1f)
            ) {
                Box(
                    modifier = Modifier
                        .size(44.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .background(
                            if (highlightDue) SecondaryContainer.copy(alpha = 0.35f)
                            else SurfaceContainer
                        ),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = if (highlightDue) Icons.Filled.MonitorHeart else Icons.Filled.Medication,
                        contentDescription = null,
                        tint = if (showBellToggle && !medication.isTaken) Outline else Secondary
                    )
                }
                Spacer(modifier = Modifier.width(12.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(
                            text = medication.name,
                            style = MaterialTheme.typography.titleMedium,
                            color = OnSurface,
                            fontWeight = FontWeight.Bold,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.weight(1f, fill = false)
                        )
                        if (medication.isPrescribedVerified) {
                            Spacer(modifier = Modifier.width(4.dp))
                            Icon(
                                imageVector = Icons.Filled.VerifiedUser,
                                contentDescription = "Prescribed Rx",
                                tint = Primary,
                                modifier = Modifier.size(15.dp)
                            )
                        }
                    }
                    Text(
                        text = medication.dosageInstructions,
                        style = MaterialTheme.typography.bodySmall,
                        color = OnSurfaceVariant,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    Surface(
                        shape = RoundedCornerShape(999.dp),
                        color = if (highlightDue) SurfaceContainerHigh else SurfaceContainer
                    ) {
                        Text(
                            text = medication.categoryTag,
                            style = MaterialTheme.typography.labelSmall,
                            color = if (showBellToggle && !medication.isTaken) Outline else Primary,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.width(8.dp))

            when {
                medication.isTaken -> {
                    Surface(
                        shape = RoundedCornerShape(10.dp),
                        color = SurfaceContainerLow
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = Icons.Filled.CheckCircle,
                                contentDescription = null,
                                tint = Secondary,
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(
                                text = medication.takenTimeLabel ?: "Taken",
                                style = MaterialTheme.typography.labelSmall,
                                color = Secondary,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }
                showBellToggle -> {
                    IconButton(
                        onClick = onToggleBell,
                        modifier = Modifier
                            .size(48.dp)
                            .clip(CircleShape)
                            .background(SurfaceContainerLow)
                            .testTag("toggle_bell_${medication.id}")
                    ) {
                        Icon(
                            imageVector = if (medication.reminderEnabled) Icons.Filled.NotificationsActive else Icons.Filled.NotificationsOff,
                            contentDescription = "Toggle Reminder Bell",
                            tint = if (medication.reminderEnabled) Primary else Outline
                        )
                    }
                }
                else -> {
                    Button(
                        onClick = onTakeNow,
                        shape = RoundedCornerShape(999.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = Primary, contentColor = OnPrimary),
                        contentPadding = PaddingValues(horizontal = 14.dp, vertical = 10.dp),
                        modifier = Modifier
                            .height(44.dp)
                            .testTag("take_now_${medication.id}")
                    ) {
                        Icon(Icons.Filled.Check, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("Take Now", style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
    }
}
