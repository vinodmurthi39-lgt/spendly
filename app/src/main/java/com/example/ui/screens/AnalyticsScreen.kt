package com.example.ui.screens

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.rounded.ArrowDownward
import androidx.compose.material.icons.rounded.CalendarToday
import androidx.compose.material.icons.rounded.ChevronLeft
import androidx.compose.material.icons.rounded.ChevronRight
import androidx.compose.material.icons.rounded.FileDownload
import androidx.compose.material.icons.rounded.Lightbulb
import androidx.compose.material.icons.rounded.ShowChart
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.components.SpendlyTopBar
import com.example.util.CurrencyFormatter
import com.example.ui.theme.CategoryDining
import com.example.ui.theme.ErrorRed
import com.example.ui.theme.OnPrimaryFixed
import com.example.ui.theme.OnSurface
import com.example.ui.theme.OnSurfaceVariant
import com.example.ui.theme.OutlineColor
import com.example.ui.theme.PrimaryContainer
import com.example.ui.theme.PrimaryFixed
import com.example.ui.theme.PrimaryGreen
import com.example.ui.theme.SecondaryContainer
import com.example.ui.theme.SecondaryFixed
import com.example.ui.theme.SecondarySlate
import com.example.ui.theme.SurfaceBg
import com.example.ui.theme.SurfaceContainer
import com.example.ui.theme.SurfaceContainerHigh
import com.example.ui.theme.SurfaceContainerLow
import com.example.ui.theme.SurfaceContainerLowest
import com.example.ui.theme.SurfaceDim
import com.example.ui.viewmodel.AnalyticsUiState
import java.util.Locale

@Composable
fun AnalyticsScreen(
    uiState: AnalyticsUiState,
    onTimeframeChange: (String) -> Unit,
    onPrevMonth: () -> Unit,
    onNextMonth: () -> Unit,
    onGoToBudgets: () -> Unit,
    onDownloadReport: () -> Unit,
    onNotificationClick: () -> Unit,
    onProfileClick: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(SurfaceBg)
    ) {
        SpendlyTopBar(
            onNotificationClick = onNotificationClick,
            onProfileClick = onProfileClick
        )

        BoxWithConstraints(
            modifier = Modifier
                .fillMaxSize()
                .weight(1f),
            contentAlignment = Alignment.TopCenter
        ) {
            Column(
                modifier = Modifier
                    .widthIn(max = 640.dp)
                    .fillMaxSize()
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 20.dp, vertical = 8.dp)
                    .padding(bottom = 90.dp) // Clearance for floating bottom nav
            ) {
                // Timeframe Segmented Control (Week, Month, Quarter, Year)
                Surface(
                    shape = RoundedCornerShape(24.dp),
                    color = SurfaceContainer,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(4.dp),
                        horizontalArrangement = Arrangement.SpaceEvenly
                    ) {
                        listOf("Week", "Month", "Quarter", "Year").forEach { tf ->
                            val isSelected = uiState.selectedTimeframe.equals(tf, ignoreCase = true)
                            Surface(
                                shape = RoundedCornerShape(20.dp),
                                color = if (isSelected) SurfaceContainerLowest else Color.Transparent,
                                shadowElevation = if (isSelected) 1.dp else 0.dp,
                                onClick = { onTimeframeChange(tf) },
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("timeframe_tab_$tf")
                            ) {
                                Text(
                                    text = tf,
                                    style = MaterialTheme.typography.labelMedium.copy(
                                        fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium
                                    ),
                                    color = if (isSelected) OnSurface else OnSurfaceVariant,
                                    modifier = Modifier.padding(vertical = 8.dp),
                                    textAlign = androidx.compose.ui.text.style.TextAlign.Center
                                )
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))

                // Month Navigator Header
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Surface(
                        shape = CircleShape,
                        color = SurfaceContainerLow,
                        onClick = onPrevMonth,
                        modifier = Modifier
                            .size(36.dp)
                            .testTag("analytics_prev_month")
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = Icons.Rounded.ChevronLeft,
                                contentDescription = "Previous Month",
                                tint = OnSurfaceVariant,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                    }

                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(
                            text = uiState.monthName,
                            style = MaterialTheme.typography.headlineSmall.copy(fontWeight = FontWeight.Bold),
                            color = OnSurface
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Icon(
                            imageVector = Icons.Rounded.CalendarToday,
                            contentDescription = null,
                            tint = PrimaryGreen,
                            modifier = Modifier.size(18.dp)
                        )
                    }

                    Surface(
                        shape = CircleShape,
                        color = SurfaceContainerLow,
                        onClick = onNextMonth,
                        modifier = Modifier
                            .size(36.dp)
                            .testTag("analytics_next_month")
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = Icons.Rounded.ChevronRight,
                                contentDescription = "Next Month",
                                tint = OnSurfaceVariant,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))

                // Total Spend Hero Metric Card
                Surface(
                    shape = RoundedCornerShape(20.dp),
                    color = SurfaceContainerLowest,
                    shadowElevation = 2.dp,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(18.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "Total Spend",
                                style = MaterialTheme.typography.labelMedium,
                                color = OnSurfaceVariant
                            )

                            Surface(
                                shape = RoundedCornerShape(12.dp),
                                color = PrimaryFixed
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.ArrowDownward,
                                        contentDescription = null,
                                        tint = OnPrimaryFixed,
                                        modifier = Modifier.size(12.dp)
                                    )
                                    Spacer(modifier = Modifier.width(2.dp))
                                    Text(
                                        text = "8% vs Sept",
                                        style = MaterialTheme.typography.labelSmall.copy(fontSize = 11.sp),
                                        color = OnPrimaryFixed
                                    )
                                }
                            }
                        }

                        Row(
                            verticalAlignment = Alignment.Bottom,
                            modifier = Modifier.padding(top = 4.dp)
                        ) {
                            Text(
                                text = CurrencyFormatter.format(uiState.totalSpend),
                                style = MaterialTheme.typography.displayMedium.copy(
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 32.sp
                                ),
                                color = OnSurface
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = "of ${CurrencyFormatter.formatCompact(uiState.monthlyBudget)} budget",
                                style = MaterialTheme.typography.bodySmall,
                                color = OnSurfaceVariant,
                                modifier = Modifier.padding(bottom = 4.dp)
                            )
                        }

                        // Budget ceiling progress bar
                        val ceilingAnim by animateFloatAsState(
                            targetValue = (uiState.budgetPercentUsed / 100f).coerceIn(0f, 1f),
                            animationSpec = tween(700, easing = FastOutSlowInEasing),
                            label = "analytics_ceiling"
                        )
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(top = 10.dp)
                                .height(6.dp)
                                .clip(CircleShape)
                                .background(SurfaceContainer)
                        ) {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth(ceilingAnim)
                                    .height(6.dp)
                                    .clip(CircleShape)
                                    .background(PrimaryGreen)
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))

                // Weekly Spending Trend Card (Bars Oct vs Sep)
                Surface(
                    shape = RoundedCornerShape(20.dp),
                    color = SurfaceContainerLowest,
                    shadowElevation = 2.dp,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(18.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.Top
                        ) {
                            Column {
                                Text(
                                    text = "Weekly Spending Trend",
                                    style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
                                    color = OnSurface
                                )
                                Text(
                                    text = "Oct vs Sep by calendar week",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = OnSurfaceVariant
                                )
                            }

                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Box(
                                        modifier = Modifier
                                            .size(8.dp)
                                            .clip(CircleShape)
                                            .background(PrimaryGreen)
                                    )
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text("Oct", style = MaterialTheme.typography.labelSmall, color = OnSurfaceVariant)
                                }
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Box(
                                        modifier = Modifier
                                            .size(8.dp)
                                            .clip(CircleShape)
                                            .background(SurfaceDim)
                                    )
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text("Sep", style = MaterialTheme.typography.labelSmall, color = OnSurfaceVariant)
                                }
                            }
                        }

                        Spacer(modifier = Modifier.height(16.dp))

                        // Weekly double bars visualization
                        val maxWeekly = uiState.weeklyTrends.maxOfOrNull { maxOf(it.currentMonthAmount, it.previousMonthAmount) } ?: 650.0

                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(160.dp),
                            horizontalArrangement = Arrangement.SpaceAround,
                            verticalAlignment = Alignment.Bottom
                        ) {
                            uiState.weeklyTrends.forEach { trend ->
                                val curHeight = ((trend.currentMonthAmount / maxWeekly) * 110).dp.coerceAtLeast(12.dp)
                                val prevHeight = ((trend.previousMonthAmount / maxWeekly) * 110).dp.coerceAtLeast(12.dp)

                                Column(
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                    verticalArrangement = Arrangement.Bottom
                                ) {
                                    // Peak badge if peak
                                    if (trend.isPeak) {
                                        Surface(
                                            shape = RoundedCornerShape(10.dp),
                                            color = PrimaryContainer,
                                            modifier = Modifier.padding(bottom = 2.dp)
                                        ) {
                                            Text(
                                                text = "Peak",
                                                style = MaterialTheme.typography.labelSmall.copy(
                                                    fontSize = 9.sp,
                                                    fontWeight = FontWeight.Bold
                                                ),
                                                color = Color.White,
                                                modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                            )
                                        }
                                    }

                                    Text(
                                        text = CurrencyFormatter.formatCompact(trend.currentMonthAmount),
                                        style = MaterialTheme.typography.labelSmall.copy(
                                            fontWeight = if (trend.isPeak) FontWeight.Bold else FontWeight.Medium
                                        ),
                                        color = if (trend.isPeak) PrimaryGreen else OnSurfaceVariant,
                                        modifier = Modifier.padding(bottom = 4.dp)
                                    )

                                    // Paired bars
                                    Row(
                                        verticalAlignment = Alignment.Bottom,
                                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                                    ) {
                                        // Sept bar
                                        Box(
                                            modifier = Modifier
                                                .width(10.dp)
                                                .height(prevHeight)
                                                .clip(RoundedCornerShape(topStart = 4.dp, topEnd = 4.dp))
                                                .background(SurfaceContainerHigh)
                                        )

                                        // Oct bar
                                        Box(
                                            modifier = Modifier
                                                .width(14.dp)
                                                .height(curHeight)
                                                .clip(RoundedCornerShape(topStart = 4.dp, topEnd = 4.dp))
                                                .background(PrimaryGreen)
                                        )
                                    }

                                    Text(
                                        text = trend.weekLabel,
                                        style = MaterialTheme.typography.labelSmall.copy(
                                            fontWeight = if (trend.isPeak) FontWeight.Bold else FontWeight.Medium
                                        ),
                                        color = if (trend.isPeak) PrimaryGreen else OnSurfaceVariant,
                                        modifier = Modifier.padding(top = 6.dp)
                                    )
                                }
                            }
                        }

                        Spacer(modifier = Modifier.height(10.dp))

                        // Weekly footer
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "Weekly Average: ${CurrencyFormatter.format(uiState.weeklyAverage)}",
                                style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.SemiBold),
                                color = OnSurface
                            )

                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(
                                    imageVector = Icons.Rounded.ShowChart,
                                    contentDescription = null,
                                    tint = PrimaryGreen,
                                    modifier = Modifier.size(16.dp)
                                )
                                Spacer(modifier = Modifier.width(3.dp))
                                Text(
                                    text = "Stable pace",
                                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
                                    color = PrimaryGreen
                                )
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))

                // Smart Financial Insights Banner
                Surface(
                    shape = RoundedCornerShape(20.dp),
                    color = PrimaryFixed.copy(alpha = 0.4f),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.padding(16.dp),
                        verticalAlignment = Alignment.Top
                    ) {
                        Box(
                            modifier = Modifier
                                .size(36.dp)
                                .clip(CircleShape)
                                .background(PrimaryContainer),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Lightbulb,
                                contentDescription = null,
                                tint = Color.White,
                                modifier = Modifier.size(20.dp)
                            )
                        }

                        Spacer(modifier = Modifier.width(12.dp))

                        Column {
                            Text(
                                text = "Spending Insight",
                                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                                color = OnSurface
                            )
                            Text(
                                text = uiState.insightText,
                                style = MaterialTheme.typography.bodySmall,
                                color = OnSurfaceVariant,
                                modifier = Modifier.padding(top = 2.dp)
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))

                // Spending by Category Section (Donut Chart + Progress Breakdown)
                Surface(
                    shape = RoundedCornerShape(20.dp),
                    color = SurfaceContainerLowest,
                    shadowElevation = 2.dp,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(18.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column {
                                Text(
                                    text = "Category Breakdown",
                                    style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
                                    color = OnSurface
                                )
                                Text(
                                    text = "${uiState.categoryStats.count { it.spent > 0 }} active budget categories",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = OnSurfaceVariant
                                )
                            }

                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                modifier = Modifier
                                    .clip(RoundedCornerShape(8.dp))
                                    .clickable { onGoToBudgets() }
                                    .padding(4.dp)
                                    .testTag("analytics_go_to_budgets")
                            ) {
                                Text(
                                    text = "Budgets",
                                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                    color = PrimaryGreen
                                )
                                Spacer(modifier = Modifier.width(2.dp))
                                Icon(
                                    imageVector = Icons.AutoMirrored.Rounded.ArrowForward,
                                    contentDescription = null,
                                    tint = PrimaryGreen,
                                    modifier = Modifier.size(14.dp)
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(14.dp))

                        // Donut Chart + Spotlight Box
                        Surface(
                            shape = RoundedCornerShape(16.dp),
                            color = SurfaceContainerLow,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                modifier = Modifier.padding(16.dp),
                                horizontalArrangement = Arrangement.SpaceAround,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                // Canvas Donut Chart
                                Box(
                                    modifier = Modifier.size(110.dp),
                                    contentAlignment = Alignment.Center
                                ) {
                                    val nonZeroStats = uiState.categoryStats.filter { it.spent > 0 }
                                    val totalNonZero = nonZeroStats.sumOf { it.spent }.coerceAtLeast(1.0)

                                    Canvas(modifier = Modifier.fillMaxSize()) {
                                        val strokeWidth = 14.dp.toPx()
                                        val arcSize = size.width - strokeWidth
                                        val offset = strokeWidth / 2f

                                        // Background track
                                        drawArc(
                                            color = Color(0xFFECEEF0),
                                            startAngle = 0f,
                                            sweepAngle = 360f,
                                            useCenter = false,
                                            topLeft = Offset(offset, offset),
                                            size = Size(arcSize, arcSize),
                                            style = Stroke(width = strokeWidth)
                                        )

                                        // Colored Slices
                                        var startAngle = -90f
                                        nonZeroStats.forEach { stat ->
                                            val sweep = ((stat.spent / totalNonZero) * 360f).toFloat()
                                            drawArc(
                                                color = stat.category.color,
                                                startAngle = startAngle,
                                                sweepAngle = sweep - 2f, // Small gap
                                                useCenter = false,
                                                topLeft = Offset(offset, offset),
                                                size = Size(arcSize, arcSize),
                                                style = Stroke(width = strokeWidth, cap = StrokeCap.Round)
                                            )
                                            startAngle += sweep
                                        }
                                    }

                                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                        val topShare = uiState.topCategory?.shareOfTotal ?: 32
                                        Text(
                                            text = "$topShare%",
                                            style = MaterialTheme.typography.titleLarge.copy(
                                                fontWeight = FontWeight.Bold,
                                                fontSize = 18.sp
                                            ),
                                            color = OnSurface
                                        )
                                        Text(
                                            text = "TOP SHARE",
                                            style = MaterialTheme.typography.labelSmall.copy(fontSize = 9.sp),
                                            color = OnSurfaceVariant
                                        )
                                    }
                                }

                                // Largest Expense Spotlight
                                Column {
                                    Text(
                                        text = "LARGEST EXPENSE",
                                        style = MaterialTheme.typography.labelSmall.copy(
                                            fontSize = 10.sp,
                                            letterSpacing = 0.5.sp
                                        ),
                                        color = OnSurfaceVariant
                                    )
                                    Text(
                                        text = uiState.topCategory?.category?.name ?: "Food & Dining",
                                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                                        color = OnSurface
                                    )
                                    Text(
                                        text = CurrencyFormatter.format(uiState.topCategory?.spent ?: 698.0),
                                        style = MaterialTheme.typography.headlineSmall.copy(fontWeight = FontWeight.Bold),
                                        color = PrimaryGreen
                                    )
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        modifier = Modifier.padding(top = 2.dp)
                                    ) {
                                        Box(
                                            modifier = Modifier
                                                .size(6.dp)
                                                .clip(CircleShape)
                                                .background(ErrorRed)
                                        )
                                        Spacer(modifier = Modifier.width(4.dp))
                                        Text(
                                            text = "${uiState.topCategory?.percentageUsed ?: 93}% of limit used",
                                            style = MaterialTheme.typography.labelSmall.copy(fontSize = 11.sp),
                                            color = ErrorRed
                                        )
                                    }
                                }
                            }
                        }

                        Spacer(modifier = Modifier.height(16.dp))

                        // Category Progress List
                        Column(
                            verticalArrangement = Arrangement.spacedBy(14.dp)
                        ) {
                            uiState.categoryStats.filter { it.spent > 0 }.forEach { stat ->
                                Column(modifier = Modifier.fillMaxWidth()) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Row(verticalAlignment = Alignment.CenterVertically) {
                                            Box(
                                                modifier = Modifier
                                                    .size(36.dp)
                                                    .clip(RoundedCornerShape(10.dp))
                                                    .background(stat.category.containerColor),
                                                contentAlignment = Alignment.Center
                                            ) {
                                                Icon(
                                                    imageVector = stat.category.icon,
                                                    contentDescription = null,
                                                    tint = stat.category.color,
                                                    modifier = Modifier.size(20.dp)
                                                )
                                            }

                                            Spacer(modifier = Modifier.width(10.dp))

                                            Column {
                                                Row(verticalAlignment = Alignment.CenterVertically) {
                                                    Text(
                                                        text = stat.category.name,
                                                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.SemiBold),
                                                        color = OnSurface
                                                    )
                                                    Spacer(modifier = Modifier.width(6.dp))
                                                    Text(
                                                        text = "${stat.shareOfTotal}%",
                                                        style = MaterialTheme.typography.labelSmall,
                                                        color = OnSurfaceVariant
                                                    )
                                                }
                                                Text(
                                                    text = "Budget ${CurrencyFormatter.format(stat.budget)}",
                                                    style = MaterialTheme.typography.bodySmall,
                                                    color = OnSurfaceVariant
                                                )
                                            }
                                        }

                                        Column(horizontalAlignment = Alignment.End) {
                                            Text(
                                                text = CurrencyFormatter.format(stat.spent),
                                                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                                                color = OnSurface
                                            )
                                            Text(
                                                text = "${stat.percentageUsed}% used",
                                                style = MaterialTheme.typography.labelSmall.copy(
                                                    fontWeight = FontWeight.SemiBold,
                                                    color = if (stat.percentageUsed >= 90) ErrorRed else PrimaryGreen
                                                )
                                            )
                                        }
                                    }

                                    // Colored linear progress bar
                                    val barAnim by animateFloatAsState(
                                        targetValue = (stat.percentageUsed / 100f).coerceIn(0f, 1f),
                                        animationSpec = tween(600, easing = FastOutSlowInEasing),
                                        label = "cat_bar"
                                    )
                                    Box(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(top = 8.dp)
                                            .height(6.dp)
                                            .clip(CircleShape)
                                            .background(SurfaceContainer)
                                    ) {
                                        Box(
                                            modifier = Modifier
                                                .fillMaxWidth(barAnim)
                                                .height(6.dp)
                                                .clip(CircleShape)
                                                .background(stat.category.color)
                                        )
                                    }
                                }
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))

                // Download Monthly Report Button
                Button(
                    onClick = onDownloadReport,
                    shape = RoundedCornerShape(16.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = SecondaryContainer,
                        contentColor = SecondarySlate
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(52.dp)
                        .testTag("download_monthly_report_button")
                ) {
                    Icon(
                        imageVector = Icons.Rounded.FileDownload,
                        contentDescription = null,
                        modifier = Modifier.size(20.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "Download ${uiState.monthName} Report (PDF / CSV)",
                        style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold)
                    )
                }

                Spacer(modifier = Modifier.height(70.dp))
            }
        }
    }
}
