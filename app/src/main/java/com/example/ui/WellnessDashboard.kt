package com.example.ui

import androidx.compose.animation.*
import androidx.compose.animation.core.spring
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.data.WellnessLog
import com.example.ui.theme.*

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun WellnessDashboard(
    viewModel: WellnessViewModel,
    modifier: Modifier = Modifier
) {
    val selectedDay by viewModel.selectedDay.collectAsStateWithLifecycle()
    val allLogs by viewModel.allLogs.collectAsStateWithLifecycle()
    val allMetrics by viewModel.allMetrics.collectAsStateWithLifecycle()
    val aiState by viewModel.aiState.collectAsStateWithLifecycle()
    val wellnessScore by viewModel.wellnessScore.collectAsStateWithLifecycle()

    var activePillarLogTarget by remember { mutableStateOf<String?>(null) }
    var activeMetricDialog by remember { mutableStateOf<String?>(null) }
    var showDaySelectionDialog by remember { mutableStateOf(false) }

    val metricsMap = remember(allMetrics) {
        mapOf(
            "body_fat" to (allMetrics.find { it.metricKey == "body_fat" }?.value ?: 14.5f),
            "hypertension_risk" to (allMetrics.find { it.metricKey == "hypertension_risk" }?.value ?: 12.0f),
            "stress" to (allMetrics.find { it.metricKey == "stress" }?.value ?: 28.0f),
            "recovery" to (allMetrics.find { it.metricKey == "recovery" }?.value ?: 88.0f)
        )
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding()
        ) {
            // --- TOP HEADER BAR ---
            HeaderBar(
                selectedDay = selectedDay,
                onDayClick = { showDaySelectionDialog = true }
            )

            // Scrollable Content Area
            LazyColumn(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f),
                contentPadding = PaddingValues(horizontal = 18.dp, vertical = 8.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                // --- 4 PILLARS GRID CARDS ---
                item {
                    FlowRow(
                        modifier = Modifier.fillMaxWidth(),
                        maxItemsInEachRow = 2,
                        horizontalArrangement = Arrangement.spacedBy(14.dp),
                        verticalArrangement = Arrangement.spacedBy(14.dp)
                    ) {
                        PillarGridCard(
                            title = "Move",
                            subtitle = "Strengthen Your Body",
                            color = MovePastel,
                            iconType = IconType.Arm,
                            modifier = Modifier
                                .weight(1f)
                                .testTag("pillar_move"),
                            onPillarClick = { activePillarLogTarget = "Move" }
                        )

                        PillarGridCard(
                            title = "Nourish",
                            subtitle = "Fuel for Vitality",
                            color = NourishPastel,
                            iconType = IconType.Salad,
                            modifier = Modifier
                                .weight(1f)
                                .testTag("pillar_nourish"),
                            onPillarClick = { activePillarLogTarget = "Nourish" }
                        )
                    }
                }

                item {
                    FlowRow(
                        modifier = Modifier.fillMaxWidth(),
                        maxItemsInEachRow = 2,
                        horizontalArrangement = Arrangement.spacedBy(14.dp),
                        verticalArrangement = Arrangement.spacedBy(14.dp)
                    ) {
                        PillarGridCard(
                            title = "Recharge",
                            subtitle = "Empower Your Mind",
                            color = RechargePastel,
                            iconType = IconType.Brain,
                            modifier = Modifier
                                .weight(1f)
                                .testTag("pillar_recharge"),
                            onPillarClick = { activePillarLogTarget = "Recharge" }
                        )

                        PillarGridCard(
                            title = "Dream",
                            subtitle = "Rest Deeper, Live Better",
                            color = DreamPastel,
                            iconType = IconType.Moon,
                            modifier = Modifier
                                .weight(1f)
                                .testTag("pillar_dream"),
                            onPillarClick = { activePillarLogTarget = "Dream" }
                        )
                    }
                }

                // --- WELLNESS SCORE CARD ---
                item {
                    ScoreOverviewCard(
                        score = wellnessScore,
                        aiState = aiState,
                        onGetScoreClick = { viewModel.getAiWellnessScore() },
                        modifier = Modifier.testTag("wellness_score_card")
                    )
                }

                // --- ANATOMICAL METRICS PANEL ---
                item {
                    AnatomicalMetricsCard(
                        bodyFat = metricsMap["body_fat"]!!,
                        hypertensionRisk = metricsMap["hypertension_risk"]!!,
                        stress = metricsMap["stress"]!!,
                        recovery = metricsMap["recovery"]!!,
                        onMetricClick = { key -> activeMetricDialog = key },
                        modifier = Modifier.testTag("biometrics_card")
                    )
                }
            }
        }

        // --- ACTIVE DIALOGS AND PILLARS INTERACTIVE MODALS ---

        // Pillar Log Sheets
        activePillarLogTarget?.let { category ->
            PillarLogDialog(
                category = category,
                logs = allLogs.filter { it.category == category },
                onDismiss = { activePillarLogTarget = null },
                onAddLog = { title, desc, valNum ->
                    viewModel.addLog(category, title, desc, valNum)
                },
                onDeleteLog = { idToDelete ->
                    allLogs.find { it.id == idToDelete }?.let { log ->
                        viewModel.deleteLog(log)
                    }
                }
            )
        }

        // Biometric Metric Adjustment Dialogs
        activeMetricDialog?.let { key ->
            val currentValue = metricsMap[key] ?: 50f
            MetricAdjustorDialog(
                metricKey = key,
                currentValue = currentValue,
                onDismiss = { activeMetricDialog = null },
                onSave = { updatedVal ->
                    viewModel.updateMetric(key, updatedVal)
                    activeMetricDialog = null
                }
            )
        }

        // Journey Day Selection Dialog
        if (showDaySelectionDialog) {
            DaySelectionDialog(
                selectedDay = selectedDay,
                onDismiss = { showDaySelectionDialog = false },
                onDaySelected = { day ->
                    viewModel.selectDay(day)
                    showDaySelectionDialog = false
                }
            )
        }
    }
}

// --- SUB-COMPOSABLES ---

@Composable
fun HeaderBar(
    selectedDay: Int,
    onDayClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 20.dp, vertical = 12.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        // Left Profile and Messages circular buttons
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            Box(
                modifier = Modifier
                    .size(42.dp)
                    .clip(CircleShape)
                    .background(SolidWhite)
                    .border(1.dp, CharcoalBorder, CircleShape)
                    .clickable {},
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Outlined.Person,
                    contentDescription = "Profile Settings",
                    tint = DeepCharcoal,
                    modifier = Modifier.size(20.dp)
                )
            }

            Box(
                modifier = Modifier
                    .size(42.dp)
                    .clip(CircleShape)
                    .background(SolidWhite)
                    .border(1.dp, CharcoalBorder, CircleShape)
                    .clickable {},
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = "•••",
                    color = DeepCharcoal,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold
                )
            }
        }

        // Center Title & Journey Indicators
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier.clickable { onDayClick() }
        ) {
            Text(
                text = "Wellness",
                fontSize = 20.sp,
                fontWeight = FontWeight.SemiBold,
                color = DeepCharcoal
            )
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(2.dp)
            ) {
                Text(
                    text = "Journey: First 30 (Day $selectedDay)",
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Medium,
                    color = GentleOlive
                )
                Icon(
                    imageVector = Icons.Filled.KeyboardArrowDown,
                    contentDescription = "Change Day selection",
                    tint = GentleOlive,
                    modifier = Modifier.size(16.dp)
                )
            }
        }

        // Right locked goals icon
        Box(
            modifier = Modifier
                .size(42.dp)
                .clip(CircleShape)
                .background(SolidWhite)
                .border(1.dp, CharcoalBorder, CircleShape)
                .clickable {},
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = Icons.Outlined.Lock,
                contentDescription = "Achievements",
                tint = DeepCharcoal,
                modifier = Modifier.size(20.dp)
            )
        }
    }
}

enum class IconType { Arm, Salad, Brain, Moon }

@Composable
fun PillarGridCard(
    title: String,
    subtitle: String,
    color: Color,
    iconType: IconType,
    onPillarClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .height(145.dp)
            .clip(RoundedCornerShape(32.dp))
            .background(color)
            .clickable { onPillarClick() }
            .padding(18.dp)
    ) {
        // Top Left Custom Icon representation inside the canvas card
        Box(
            modifier = Modifier
                .size(36.dp)
                .align(Alignment.TopStart),
            contentAlignment = Alignment.Center
        ) {
            Canvas(modifier = Modifier.fillMaxSize()) {
                val strokeWidth = 2.dp.toPx()
                when (iconType) {
                    IconType.Arm -> {
                        // Minimal muscle biceps curve representation
                        val bodyPath = Path().apply {
                            moveTo(size.width * 0.2f, size.height * 0.7f)
                            quadraticTo(size.width * 0.2f, size.height * 0.3f, size.width * 0.5f, size.height * 0.3f)
                            quadraticTo(size.width * 0.8f, size.height * 0.3f, size.width * 0.8f, size.height * 0.7f)
                            moveTo(size.width * 0.5f, size.height * 0.3f)
                            quadraticTo(size.width * 0.4f, size.height * 0.5f, size.width * 0.2f, size.height * 0.5f)
                        }
                        drawPath(bodyPath, DeepCharcoal, style = Stroke(strokeWidth))
                        drawCircle(DeepCharcoal, radius = 2.dp.toPx(), center = Offset(size.width * 0.5f, size.height * 0.3f))
                    }
                    IconType.Salad -> {
                        // Leafy salad bowl representation
                        drawArc(
                            color = DeepCharcoal,
                            startAngle = 0f,
                            sweepAngle = 180f,
                            useCenter = false,
                            topLeft = Offset(size.width * 0.15f, size.height * 0.35f),
                            size = size * 0.7f,
                            style = Stroke(strokeWidth)
                        )
                        drawLine(
                            color = DeepCharcoal,
                            start = Offset(size.width * 0.15f, size.height * 0.35f),
                            end = Offset(size.width * 0.85f, size.height * 0.35f),
                            strokeWidth = strokeWidth
                        )
                        // tiny leaf indicators
                        drawCircle(DeepCharcoal, radius = 2.dp.toPx(), center = Offset(size.width * 0.35f, size.height * 0.25f))
                        drawCircle(DeepCharcoal, radius = 3.dp.toPx(), center = Offset(size.width * 0.5f, size.height * 0.2f))
                        drawCircle(DeepCharcoal, radius = 2.dp.toPx(), center = Offset(size.width * 0.65f, size.height * 0.25f))
                    }
                    IconType.Brain -> {
                        // Spiritual glowing mind loops
                        drawCircle(
                            color = DeepCharcoal,
                            radius = size.width * 0.2f,
                            center = Offset(size.width * 0.5f, size.height * 0.55f),
                            style = Stroke(strokeWidth)
                        )
                        // rays pointing up
                        for (i in 0..4) {
                            val angle = Math.toRadians((210.0 + i * 30.0))
                            val startX = (size.width * 0.5f + Math.cos(angle) * (size.width * 0.25f)).toFloat()
                            val startY = (size.height * 0.55f + Math.sin(angle) * (size.width * 0.25f)).toFloat()
                            val endX = (size.width * 0.5f + Math.cos(angle) * (size.width * 0.45f)).toFloat()
                            val endY = (size.height * 0.55f + Math.sin(angle) * (size.width * 0.45f)).toFloat()
                            drawLine(DeepCharcoal, Offset(startX, startY), Offset(endX, endY), strokeWidth = 1.5.dp.toPx())
                        }
                    }
                    IconType.Moon -> {
                        // Cozy crescent moon & star
                        val cPath = Path().apply {
                            moveTo(size.width * 0.3f, size.height * 0.25f)
                            quadraticTo(size.width * 0.8f, size.height * 0.3f, size.width * 0.7f, size.height * 0.75f)
                            quadraticTo(size.width * 0.2f, size.height * 0.8f, size.width * 0.3f, size.height * 0.25f)
                        }
                        drawPath(cPath, DeepCharcoal, style = Stroke(strokeWidth))
                        // tiny stars
                        drawCircle(DeepCharcoal, radius = 1.5.dp.toPx(), center = Offset(size.width * 0.75f, size.height * 0.3f))
                    }
                }
            }
        }

        // Top Right Arrow element matching the design
        Box(
            modifier = Modifier
                .size(36.dp)
                .align(Alignment.TopEnd)
                .clip(CircleShape)
                .background(SolidWhite.copy(alpha = 0.5f))
                .border(1.dp, CharcoalBorder.copy(alpha = 0.2f), CircleShape),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = Icons.Outlined.ArrowForward,
                contentDescription = "Expand logs",
                tint = DeepCharcoal,
                modifier = Modifier.size(16.dp)
            )
        }

        // Bottom labels
        Column(
            modifier = Modifier
                .align(Alignment.BottomStart)
                .fillMaxWidth()
        ) {
            Text(
                text = title,
                fontSize = 18.sp,
                fontWeight = FontWeight.Bold,
                color = DeepCharcoal
            )
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                text = subtitle,
                fontSize = 11.sp,
                fontWeight = FontWeight.Normal,
                color = DeepCharcoal.copy(alpha = 0.65f),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
fun ScoreOverviewCard(
    score: Int,
    aiState: AiScoreState,
    onGetScoreClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Card(
        shape = RoundedCornerShape(32.dp),
        colors = CardDefaults.cardColors(containerColor = SolidWhite),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp),
        modifier = modifier
            .fillMaxWidth()
            .border(1.dp, CharcoalBorder, RoundedCornerShape(32.dp))
    ) {
        Column(
            modifier = Modifier.padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Overall Wellness Score",
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold,
                    color = DeepCharcoal
                )
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Text(
                        text = "$score",
                        fontSize = 24.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = DeepCharcoal
                    )
                    Text(
                        text = "/100",
                        fontSize = 12.sp,
                        color = GentleOlive
                    )
                }
            }

            // Simple visual line progress metric
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                LinearProgressIndicator(
                    progress = { score / 100f },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(6.dp)
                        .clip(CircleShape),
                    color = AccentTeal,
                    trackColor = OatmealBackground,
                )
                Text(
                    text = "Derived seamlessly from your logged behaviors of the day.",
                    fontSize = 11.sp,
                    color = GentleOlive,
                    modifier = Modifier.fillMaxWidth()
                )
            }

            Button(
                onClick = onGetScoreClick,
                colors = ButtonDefaults.buttonColors(containerColor = PrimaryContrast),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp)
                    .testTag("get_score_button"),
                shape = RoundedCornerShape(24.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Icon(
                        imageVector = Icons.Outlined.Star,
                        contentDescription = "AI assessment",
                        tint = Color.White,
                        modifier = Modifier.size(16.dp)
                    )
                    Text(
                        text = "Get Your Wellness Score",
                        color = Color.White,
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Medium
                    )
                }
            }

            // --- AI INSIGHT CONTAINER ---
            AnimatedVisibility(
                visible = aiState != AiScoreState.Idle,
                enter = expandVertically(animationSpec = spring()) + fadeIn(),
                exit = shrinkVertically() + fadeOut()
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(20.dp))
                        .background(OatmealBackground)
                        .padding(14.dp)
                ) {
                    when (aiState) {
                        is AiScoreState.Loading -> {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.Center,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                CircularProgressIndicator(
                                    modifier = Modifier.size(18.dp),
                                    color = AccentTeal,
                                    strokeWidth = 2.dp
                                )
                                Text(
                                    text = "Consulting holistic guide...",
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Medium,
                                    color = DeepCharcoal
                                )
                            }
                        }
                        is AiScoreState.Success -> {
                            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                Text(
                                    text = aiState.advice,
                                    fontSize = 13.sp,
                                    color = DeepCharcoal,
                                    lineHeight = 18.sp,
                                    fontWeight = FontWeight.Medium
                                )
                                Spacer(modifier = Modifier.height(2.dp))
                                Text(
                                    text = "✦ Powered by AI Guide",
                                    fontSize = 9.sp,
                                    color = GentleOlive,
                                    fontWeight = FontWeight.Medium
                                )
                            }
                        }
                        is AiScoreState.Error -> {
                            Text(
                                text = aiState.message,
                                fontSize = 12.sp,
                                color = Color.Red.copy(alpha = 0.8f),
                                fontWeight = FontWeight.Medium
                            )
                        }
                        AiScoreState.Idle -> { /* Unreachable due to visibility check */ }
                    }
                }
            }
        }
    }
}

@Composable
fun AnatomicalMetricsCard(
    bodyFat: Float,
    hypertensionRisk: Float,
    stress: Float,
    recovery: Float,
    onMetricClick: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    Card(
        shape = RoundedCornerShape(32.dp),
        colors = CardDefaults.cardColors(containerColor = SolidWhite),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp),
        modifier = modifier
            .fillMaxWidth()
            .border(1.dp, CharcoalBorder, RoundedCornerShape(32.dp))
    ) {
        Column(
            modifier = Modifier.padding(20.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = "Biomechanical Hotspots",
                fontSize = 15.sp,
                fontWeight = FontWeight.Bold,
                color = DeepCharcoal,
                modifier = Modifier
                    .align(Alignment.Start)
                    .padding(bottom = 14.dp)
            )

            // Split Layout containing Outline Canvas on center and metrics on left / right
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(260.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                // Left Column Metrics (Body Fat & Stress)
                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.SpaceBetween,
                    horizontalAlignment = Alignment.Start
                ) {
                    InteractiveMetricSpot(
                        label = "Body Fat",
                        valueString = "${String.format("%.1f", bodyFat)}%",
                        onTap = { onMetricClick("body_fat") }
                    )
                    Spacer(modifier = Modifier.height(75.dp))
                    InteractiveMetricSpot(
                        label = "Stress Indicator",
                        valueString = "${stress.toInt()}/100",
                        onTap = { onMetricClick("stress") }
                    )
                }

                // Center Canvas (Beautiful sketched body outline)
                Box(
                    modifier = Modifier
                        .size(130.dp, 250.dp)
                        .weight(1.2f),
                    contentAlignment = Alignment.Center
                ) {
                    Canvas(modifier = Modifier.fillMaxSize()) {
                        val stroke = Stroke(
                            width = 2.dp.toPx(),
                            miter = 2f
                        )
                        val w = size.width
                        val h = size.height

                        // Draw Head circle
                        drawCircle(
                            color = GentleOlive.copy(alpha = 0.25f),
                            radius = 11.dp.toPx(),
                            center = Offset(w * 0.5f, h * 0.14f),
                            style = Stroke(1.5.dp.toPx())
                        )
                        drawCircle(
                            color = GentleOlive.copy(alpha = 0.9f),
                            radius = 2.5.dp.toPx(),
                            center = Offset(w * 0.5f, h * 0.14f)
                        )

                        // Draw stylized organic body shape representing unisex athletic balance line art
                        val bodyPath = Path().apply {
                            // Neck
                            moveTo(w * 0.47f, h * 0.2f)
                            lineTo(w * 0.47f, h * 0.22f)
                            moveTo(w * 0.53f, h * 0.2f)
                            lineTo(w * 0.53f, h * 0.22f)

                            // Shoulders
                            moveTo(w * 0.47f, h * 0.22f)
                            quadraticTo(w * 0.35f, h * 0.23f, w * 0.34f, h * 0.29f)
                            // Left arm outer
                            lineTo(w * 0.32f, h * 0.48f)
                            quadraticTo(w * 0.31f, h * 0.58f, w * 0.33f, h * 0.68f)

                            // Right side from neck to shoulder
                            moveTo(w * 0.53f, h * 0.22f)
                            quadraticTo(w * 0.65f, h * 0.23f, w * 0.66f, h * 0.29f)
                            // Right arm outer
                            lineTo(w * 0.68f, h * 0.48f)
                            quadraticTo(w * 0.69f, h * 0.58f, w * 0.67f, h * 0.68f)

                            // Left Torso waist curve
                            moveTo(w * 0.38f, h * 0.29f)
                            quadraticTo(w * 0.42f, h * 0.43f, w * 0.39f, h * 0.51f) // waist
                            quadraticTo(w * 0.36f, h * 0.58f, w * 0.4f, h * 0.64f)  // hip

                            // Right Torso waist curve
                            moveTo(w * 0.62f, h * 0.29f)
                            quadraticTo(w * 0.58f, h * 0.43f, w * 0.61f, h * 0.51f) // waist
                            quadraticTo(w * 0.64f, h * 0.58f, w * 0.6f, h * 0.64f)  // hip

                            // Left Leg
                            moveTo(w * 0.41f, h * 0.64f)
                            lineTo(w * 0.43f, h * 0.81f)
                            quadraticTo(w * 0.44f, h * 0.88f, w * 0.43f, h * 0.95f)

                            // Right Leg
                            moveTo(w * 0.59f, h * 0.64f)
                            lineTo(w * 0.57f, h * 0.81f)
                            quadraticTo(w * 0.56f, h * 0.88f, w * 0.57f, h * 0.95f)

                            // Croch split
                            moveTo(w * 0.5f, h * 0.66f)
                            lineTo(w * 0.5f, h * 0.95f)
                        }

                        drawPath(bodyPath, GentleOlive.copy(alpha = 0.45f), style = stroke)

                        // Highlight aura bubbles on active measurement spots
                        drawCircle(AccentTeal.copy(alpha = 0.15f), radius = 10.dp.toPx(), center = Offset(w * 0.36f, h * 0.38f))
                        drawCircle(AccentTeal, radius = 3.dp.toPx(), center = Offset(w * 0.36f, h * 0.38f)) // Chest / Body Fat hotspot

                        drawCircle(AccentTeal.copy(alpha = 0.15f), radius = 10.dp.toPx(), center = Offset(w * 0.64f, h * 0.33f))
                        drawCircle(AccentTeal, radius = 3.dp.toPx(), center = Offset(w * 0.64f, h * 0.33f)) // Arm / Hypertension hotspot

                        drawCircle(AccentTeal.copy(alpha = 0.15f), radius = 10.dp.toPx(), center = Offset(w * 0.50f, h * 0.45f))
                        drawCircle(AccentTeal, radius = 3.dp.toPx(), center = Offset(w * 0.50f, h * 0.45f)) // Heart / Stress hotspot

                        drawCircle(AccentTeal.copy(alpha = 0.15f), radius = 10.dp.toPx(), center = Offset(w * 0.50f, h * 0.82f))
                        drawCircle(AccentTeal, radius = 3.dp.toPx(), center = Offset(w * 0.50f, h * 0.82f)) // Legs / Recovery hotspot
                    }
                }

                // Right Column Metrics (Hypertension Risk & Recovery)
                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.SpaceBetween,
                    horizontalAlignment = Alignment.End
                ) {
                    InteractiveMetricSpot(
                        label = "Hypertension Risk",
                        valueString = "${hypertensionRisk.toInt()}%",
                        onTap = { onMetricClick("hypertension_risk") },
                        alignEnd = true
                    )
                    Spacer(modifier = Modifier.height(75.dp))
                    InteractiveMetricSpot(
                        label = "Recovery Score",
                        valueString = "${recovery.toInt()}%",
                        onTap = { onMetricClick("recovery") },
                        alignEnd = true
                    )
                }
            }
        }
    }
}

@Composable
fun InteractiveMetricSpot(
    label: String,
    valueString: String,
    onTap: () -> Unit,
    alignEnd: Boolean = false
) {
    Column(
        modifier = Modifier
            .clip(RoundedCornerShape(12.dp))
            .clickable { onTap() }
            .padding(8.dp),
        horizontalAlignment = if (alignEnd) Alignment.End else Alignment.Start,
        verticalArrangement = Arrangement.spacedBy(2.dp)
    ) {
        Text(
            text = valueString,
            fontSize = 18.sp,
            fontWeight = FontWeight.ExtraBold,
            color = DeepCharcoal
        )
        Text(
            text = label,
            fontSize = 10.sp,
            color = GentleOlive,
            textAlign = if (alignEnd) TextAlign.End else TextAlign.Start,
            maxLines = 2,
            overflow = TextOverflow.Ellipsis
        )
    }
}

// --- LOGGING MODAL SHEET FOR THE PILLARS ---

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PillarLogDialog(
    category: String,
    logs: List<WellnessLog>,
    onDismiss: () -> Unit,
    onAddLog: (title: String, desc: String, value: Double) -> Unit,
    onDeleteLog: (id: Int) -> Unit
) {
    var title by remember { mutableStateOf("") }
    var description by remember { mutableStateOf("") }
    var measurement by remember { mutableStateOf("") }

    val dialogColors = when (category) {
        "Move" -> MovePastel
        "Nourish" -> NourishPastel
        "Recharge" -> RechargePastel
        "Dream" -> DreamPastel
        else -> OatmealBackground
    }

    Dialog(onDismissRequest = onDismiss) {
        Card(
            shape = RoundedCornerShape(28.dp),
            colors = CardDefaults.cardColors(containerColor = SolidWhite),
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 24.dp)
                .border(2.dp, dialogColors, RoundedCornerShape(28.dp))
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(20.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                // Header
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(10.dp)
                                .clip(CircleShape)
                                .background(dialogColors)
                        )
                        Text(
                            text = "$category Actions",
                            fontSize = 18.sp,
                            fontWeight = FontWeight.Bold,
                            color = DeepCharcoal
                        )
                    }

                    IconButton(onClick = onDismiss) {
                        Icon(
                            imageVector = Icons.Outlined.Close,
                            contentDescription = "Dismiss",
                            tint = GentleOlive
                        )
                    }
                }

                // Add entry section
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(16.dp))
                        .background(OatmealBackground.copy(alpha = 0.5f))
                        .padding(12.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(
                        text = "New $category entry",
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                        color = GentleOlive
                    )

                    OutlinedTextField(
                        value = title,
                        onValueChange = { title = it },
                        placeholder = { Text("e.g. Morning stretch") },
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("log_title_input"),
                        singleLine = true,
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = AccentTeal,
                            unfocusedBorderColor = CharcoalBorder
                        ),
                        textStyle = LocalTextStyle.current.copy(fontSize = 13.sp)
                    )

                    OutlinedTextField(
                        value = description,
                        onValueChange = { description = it },
                        placeholder = { Text("e.g. Felt highly energetic afterwards") },
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("log_desc_input"),
                        singleLine = true,
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = AccentTeal,
                            unfocusedBorderColor = CharcoalBorder
                        ),
                        textStyle = LocalTextStyle.current.copy(fontSize = 13.sp)
                    )

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        OutlinedTextField(
                            value = measurement,
                            onValueChange = { measurement = it },
                            placeholder = { Text(
                                text = when(category) {
                                    "Move" -> "Minutes"
                                    "Nourish" -> "Liters / Oz"
                                    "Recharge" -> "Duration mins"
                                    else -> "Sleep hours"
                                }
                            ) },
                            modifier = Modifier
                                .weight(1f)
                                .testTag("log_value_input"),
                            singleLine = true,
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedBorderColor = AccentTeal,
                                unfocusedBorderColor = CharcoalBorder
                            ),
                            textStyle = LocalTextStyle.current.copy(fontSize = 13.sp)
                        )

                        Button(
                            onClick = {
                                if (title.isNotBlank()) {
                                    val logVal = measurement.toDoubleOrNull() ?: 1.0
                                    onAddLog(title, description, logVal)
                                    title = ""
                                    description = ""
                                    measurement = ""
                                }
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = PrimaryContrast),
                            shape = RoundedCornerShape(12.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Filled.Add,
                                contentDescription = "Add log",
                                tint = Color.White,
                                modifier = Modifier.size(16.dp)
                            )
                        }
                    }
                }

                // History Scroll Area
                Text(
                    text = "History logs represent dynamic scores:",
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                    color = GentleOlive
                )

                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(max = 160.dp)
                ) {
                    if (logs.isEmpty()) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 24.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                "No actions recorded yet. Tap add above!",
                                fontSize = 12.sp,
                                color = GentleOlive,
                                textAlign = TextAlign.Center
                            )
                        }
                    } else {
                        LazyColumn(
                            modifier = Modifier.fillMaxWidth(),
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            items(logs) { log ->
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clip(RoundedCornerShape(12.dp))
                                        .background(OatmealBackground)
                                        .padding(10.dp),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = log.title,
                                            fontSize = 13.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = DeepCharcoal,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                        if (log.description.isNotBlank()) {
                                            Text(
                                                text = log.description,
                                                fontSize = 10.sp,
                                                color = GentleOlive,
                                                maxLines = 2,
                                                overflow = TextOverflow.Ellipsis
                                            )
                                        }
                                    }
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                                    ) {
                                        Text(
                                            text = "${log.durationOrValue}",
                                            fontSize = 12.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = DeepCharcoal
                                        )
                                        Icon(
                                            imageVector = Icons.Filled.Delete,
                                            contentDescription = "Delete entry",
                                            tint = Color.Red.copy(alpha = 0.7f),
                                            modifier = Modifier
                                                .size(18.dp)
                                                .clickable { onDeleteLog(log.id) }
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

// --- ADAPTIVE DIALOGS FOR BIOMETRICS ---

@Composable
fun MetricAdjustorDialog(
    metricKey: String,
    currentValue: Float,
    onDismiss: () -> Unit,
    onSave: (Float) -> Unit
) {
    var sliderValue by remember { mutableStateOf(currentValue) }

    val formattedTitle = when (metricKey) {
        "body_fat" -> "Body Fat Index"
        "hypertension_risk" -> "Hypertension Risk Rate"
        "stress" -> "Stress Index Indicator"
        "recovery" -> "System Recovery Percentage"
        else -> metricKey
    }

    val valueLimit = when (metricKey) {
        "body_fat" -> 3f..45f
        else -> 0f..100f
    }

    Dialog(onDismissRequest = onDismiss) {
        Card(
            shape = RoundedCornerShape(28.dp),
            colors = CardDefaults.cardColors(containerColor = SolidWhite),
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp)
                .border(1.dp, CharcoalBorder, RoundedCornerShape(28.dp))
        ) {
            Column(
                modifier = Modifier.padding(20.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    text = "Refine $formattedTitle",
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold,
                    color = DeepCharcoal,
                    textAlign = TextAlign.Center
                )

                Spacer(modifier = Modifier.height(8.dp))

                Text(
                    text = when (metricKey) {
                        "body_fat" -> "${String.format("%.1f", sliderValue)}%"
                        else -> "${sliderValue.toInt()}%"
                    },
                    fontSize = 32.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = AccentTeal
                )

                Slider(
                    value = sliderValue,
                    onValueChange = { sliderValue = it },
                    valueRange = valueLimit,
                    colors = SliderDefaults.colors(
                        thumbColor = AccentTeal,
                        activeTrackColor = AccentTeal,
                        inactiveTrackColor = OatmealBackground
                    ),
                    modifier = Modifier.fillMaxWidth().testTag("metric_slider")
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    TextButton(onClick = onDismiss) {
                        Text("Cancel", color = GentleOlive)
                    }

                    Button(
                        onClick = { onSave(sliderValue) },
                        colors = ButtonDefaults.buttonColors(containerColor = PrimaryContrast),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Text("Update Biometric", color = Color.White)
                    }
                }
            }
        }
    }
}

@Composable
fun DaySelectionDialog(
    selectedDay: Int,
    onDismiss: () -> Unit,
    onDaySelected: (Int) -> Unit
) {
    Dialog(onDismissRequest = onDismiss) {
        Card(
            shape = RoundedCornerShape(28.dp),
            colors = CardDefaults.cardColors(containerColor = SolidWhite),
            modifier = Modifier
                .fillMaxWidth()
                .height(350.dp)
                .border(1.dp, CharcoalBorder, RoundedCornerShape(28.dp))
        ) {
            Column(
                modifier = Modifier.padding(20.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Text(
                    text = "Select Journey Day",
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold,
                    color = DeepCharcoal
                )

                LazyColumn(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    items((1..30).toList()) { d ->
                        val isCurrent = d == selectedDay
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(12.dp))
                                .background(if (isCurrent) MutedSand else OatmealBackground.copy(alpha = 0.5f))
                                .clickable { onDaySelected(d) }
                                .padding(horizontal = 14.dp, vertical = 10.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "Day $d",
                                fontSize = 14.sp,
                                fontWeight = if (isCurrent) FontWeight.Bold else FontWeight.Medium,
                                color = DeepCharcoal
                            )
                            if (isCurrent) {
                                Box(
                                    modifier = Modifier
                                        .size(8.dp)
                                        .clip(CircleShape)
                                        .background(AccentTeal)
                                )
                            }
                        }
                    }
                }

                TextButton(
                    onClick = onDismiss,
                    modifier = Modifier.align(Alignment.End)
                ) {
                    Text("Close", color = GentleOlive)
                }
            }
        }
    }
}
