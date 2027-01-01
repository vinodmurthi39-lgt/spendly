package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectTapGestures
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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AccountBalance
import androidx.compose.material.icons.rounded.AddCircle
import androidx.compose.material.icons.rounded.ArrowDownward
import androidx.compose.material.icons.rounded.FileDownload
import androidx.compose.material.icons.rounded.TrendingDown
import androidx.compose.material.icons.rounded.Tune
import androidx.compose.material.icons.rounded.Verified
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.BudgetEntity
import com.example.data.model.ExpenseEntity
import com.example.data.model.SpendlyCategory
import com.example.ui.components.SpendlyTopBar
import com.example.util.CurrencyFormatter
import com.example.ui.theme.ErrorRed
import com.example.ui.theme.OnPrimary
import com.example.ui.theme.OnSurface
import com.example.ui.theme.OnSurfaceVariant
import com.example.ui.theme.PrimaryFixed
import com.example.ui.theme.PrimaryFixedDim
import com.example.ui.theme.PrimaryGreen
import com.example.ui.theme.SecondaryContainer
import com.example.ui.theme.SecondaryFixed
import com.example.ui.theme.SecondarySlate
import com.example.ui.theme.SurfaceBg
import com.example.ui.theme.SurfaceContainer
import com.example.ui.theme.SurfaceContainerHigh
import com.example.ui.theme.SurfaceContainerLow
import com.example.ui.theme.SurfaceContainerLowest
import com.example.ui.viewmodel.DashboardUiState
import java.text.SimpleDateFormat
import java.util.Locale

@Composable
fun DashboardScreen(
    uiState: DashboardUiState,
    budget: BudgetEntity,
    onAddExpenseClick: () -> Unit,
    onSetBudgetClick: () -> Unit,
    onSeeAllTransactionsClick: () -> Unit,
    onTransactionClick: (ExpenseEntity) -> Unit,
    onToggleWeeklyOverview: (Boolean) -> Unit,
    onExportClick: () -> Unit,
    onNotificationClick: () -> Unit,
    onProfileClick: () -> Unit
) {
    val context = LocalContext.current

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
                    .padding(horizontal = 20.dp, vertical = 12.dp)
                    .padding(bottom = 80.dp) // Extra clearance for floating bottom nav
            ) {
                // Greeting Header
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(bottom = 16.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text(
                            text = "Good morning, ${budget.userName}",
                            style = MaterialTheme.typography.headlineMedium.copy(
                                fontWeight = FontWeight.Bold,
                                fontSize = 22.sp
                            ),
                            color = OnSurface
                        )
                        Text(
                            text = "Here is your financial summary for ${uiState.currentMonthName}",
                            style = MaterialTheme.typography.bodySmall,
                            color = OnSurfaceVariant
                        )
                    }

                    // Live Sync Badge
                    Surface(
                        shape = RoundedCornerShape(20.dp),
                        color = SecondaryFixed,
                        modifier = Modifier.padding(start = 8.dp)
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(7.dp)
                                    .clip(CircleShape)
                                    .background(PrimaryGreen)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = "LIVE SYNC",
                                style = MaterialTheme.typography.labelSmall.copy(
                                    fontWeight = FontWeight.Bold,
                                    letterSpacing = 0.5.sp
                                ),
                                color = PrimaryGreen
                            )
                        }
                    }
                }

                // Total Available Balance Hero Card
                AvailableBalanceHeroCard(
                    uiState = uiState,
                    onAddExpenseClick = onAddExpenseClick,
                    onSetBudgetClick = onSetBudgetClick,
                    onExportClick = onExportClick
                )

                Spacer(modifier = Modifier.height(20.dp))

                // Spending Overview Card (Chart + Daily Average)
                SpendingOverviewCard(
                    uiState = uiState,
                    onToggleWeekly = onToggleWeeklyOverview
                )

                Spacer(modifier = Modifier.height(20.dp))

                // Categories Quick Carousel
                CategoriesSection(
                    categoryStats = uiState.categoryStats,
                    onCategoryClick = { onSeeAllTransactionsClick() }
                )

                Spacer(modifier = Modifier.height(20.dp))

                // Recent Transactions
                RecentTransactionsSection(
                    recentTransactions = uiState.recentTransactions,
                    onSeeAllClick = onSeeAllTransactionsClick,
                    onItemClick = onTransactionClick
                )
            }
        }
    }
}

@Composable
private fun AvailableBalanceHeroCard(
    uiState: DashboardUiState,
    onAddExpenseClick: () -> Unit,
    onSetBudgetClick: () -> Unit,
    onExportClick: () -> Unit
) {
    val progressAnim by animateFloatAsState(
        targetValue = (uiState.percentBudgetUsed / 100f).coerceIn(0f, 1f),
        animationSpec = tween(700, easing = FastOutSlowInEasing),
        label = "hero_progress"
    )

    Surface(
        shape = RoundedCornerShape(24.dp),
        color = PrimaryGreen,
        modifier = Modifier
            .fillMaxWidth()
            .shadow(
                elevation = 12.dp,
                shape = RoundedCornerShape(24.dp),
                spotColor = PrimaryGreen.copy(alpha = 0.35f)
            )
            .testTag("available_balance_hero_card")
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .padding(20.dp)
        ) {
            Column(modifier = Modifier.fillMaxWidth()) {
                // Top row: Label + Bank Icon
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.Top
                ) {
                    Column {
                        Text(
                            text = "TOTAL AVAILABLE BALANCE",
                            style = MaterialTheme.typography.labelMedium.copy(
                                fontWeight = FontWeight.SemiBold,
                                letterSpacing = 0.8.sp
                            ),
                            color = PrimaryFixedDim
                        )
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.padding(top = 2.dp)
                        ) {
                            Text(
                                text = CurrencyFormatter.format(uiState.totalAvailableBalance),
                                style = MaterialTheme.typography.displayMedium.copy(
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 32.sp
                                ),
                                color = OnPrimary
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Icon(
                                imageVector = Icons.Rounded.Verified,
                                contentDescription = "Secured and verified",
                                tint = PrimaryFixed,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                    }

                    // Bank icon pill
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = Color.White.copy(alpha = 0.12f)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.AccountBalance,
                            contentDescription = null,
                            tint = PrimaryFixed,
                            modifier = Modifier
                                .padding(8.dp)
                                .size(20.dp)
                        )
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))

                // Stats 2-column tiles
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    // Tile 1: Monthly Spent
                    Surface(
                        shape = RoundedCornerShape(16.dp),
                        color = Color.White.copy(alpha = 0.12f),
                        modifier = Modifier.weight(1f)
                    ) {
                        Column(modifier = Modifier.padding(12.dp)) {
                            Text(
                                text = "Monthly Spent",
                                style = MaterialTheme.typography.labelSmall,
                                color = Color.White.copy(alpha = 0.8f)
                            )
                            Text(
                                text = CurrencyFormatter.format(uiState.monthlySpent),
                                style = MaterialTheme.typography.titleLarge.copy(
                                    fontWeight = FontWeight.Bold,
                                    color = Color.White
                                ),
                                modifier = Modifier.padding(top = 2.dp)
                            )
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                modifier = Modifier.padding(top = 6.dp)
                            ) {
                                Surface(
                                    shape = RoundedCornerShape(10.dp),
                                    color = PrimaryFixedDim.copy(alpha = 0.25f)
                                ) {
                                    Row(
                                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Icon(
                                            imageVector = Icons.Rounded.TrendingDown,
                                            contentDescription = null,
                                            tint = PrimaryFixed,
                                            modifier = Modifier.size(12.dp)
                                        )
                                        Text(
                                            text = "-4.2%",
                                            style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp),
                                            color = PrimaryFixed,
                                            modifier = Modifier.padding(start = 2.dp)
                                        )
                                    }
                                }
                                Spacer(modifier = Modifier.width(4.dp))
                                Text(
                                    text = "vs Sep",
                                    style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp),
                                    color = Color.White.copy(alpha = 0.7f)
                                )
                            }
                        }
                    }

                    // Tile 2: Remaining
                    Surface(
                        shape = RoundedCornerShape(16.dp),
                        color = Color.White.copy(alpha = 0.12f),
                        modifier = Modifier.weight(1f)
                    ) {
                        Column(modifier = Modifier.padding(12.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text(
                                    text = "Remaining",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = Color.White.copy(alpha = 0.8f)
                                )
                                Text(
                                    text = "${uiState.percentBudgetUsed}% used",
                                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                    color = PrimaryFixed
                                )
                            }
                            Text(
                                text = CurrencyFormatter.format(uiState.remainingBudget),
                                style = MaterialTheme.typography.titleLarge.copy(
                                    fontWeight = FontWeight.Bold,
                                    color = Color.White
                                ),
                                modifier = Modifier.padding(top = 2.dp)
                            )
                            // Mini progress bar
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(top = 8.dp)
                                    .height(6.dp)
                                    .clip(CircleShape)
                                    .background(Color.White.copy(alpha = 0.2f))
                            ) {
                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth(progressAnim)
                                        .height(6.dp)
                                        .clip(CircleShape)
                                        .background(PrimaryFixed)
                                )
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))

                // Action buttons row
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Button(
                        onClick = onAddExpenseClick,
                        shape = RoundedCornerShape(14.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = PrimaryFixed,
                            contentColor = PrimaryGreen
                        ),
                        modifier = Modifier
                            .weight(1.3f)
                            .height(44.dp)
                            .testTag("hero_add_expense_button")
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.AddCircle,
                            contentDescription = null,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = "Add Expense",
                            style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold)
                        )
                    }

                    Button(
                        onClick = onSetBudgetClick,
                        shape = RoundedCornerShape(14.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = Color.White.copy(alpha = 0.15f),
                            contentColor = Color.White
                        ),
                        modifier = Modifier
                            .weight(1.2f)
                            .height(44.dp)
                            .testTag("hero_set_budget_button")
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Tune,
                            contentDescription = null,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = "Set Budget",
                            style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.SemiBold)
                        )
                    }

                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = Color.White.copy(alpha = 0.15f),
                        onClick = onExportClick,
                        modifier = Modifier
                            .size(44.dp)
                            .testTag("hero_export_button")
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = Icons.Rounded.FileDownload,
                                contentDescription = "Export Ledger",
                                tint = Color.White,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun SpendingOverviewCard(
    uiState: DashboardUiState,
    onToggleWeekly: (Boolean) -> Unit
) {
    var selectedDayIndex by remember { mutableIntStateOf(4) } // Default highlight Friday ($210)

    Column(modifier = Modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = 8.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "Spending Overview",
                style = MaterialTheme.typography.headlineSmall.copy(fontWeight = FontWeight.Bold),
                color = OnSurface
            )

            // Weekly / Monthly Toggle Pill
            Surface(
                shape = RoundedCornerShape(20.dp),
                color = SurfaceContainer
            ) {
                Row(modifier = Modifier.padding(2.dp)) {
                    Surface(
                        shape = RoundedCornerShape(18.dp),
                        color = if (uiState.isWeeklyOverview) SurfaceContainerLowest else Color.Transparent,
                        shadowElevation = if (uiState.isWeeklyOverview) 1.dp else 0.dp,
                        onClick = { onToggleWeekly(true) },
                        modifier = Modifier.testTag("toggle_weekly_overview")
                    ) {
                        Text(
                            text = "Weekly",
                            style = MaterialTheme.typography.labelSmall.copy(
                                fontWeight = if (uiState.isWeeklyOverview) FontWeight.Bold else FontWeight.Medium
                            ),
                            color = if (uiState.isWeeklyOverview) OnSurface else OnSurfaceVariant,
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                        )
                    }

                    Surface(
                        shape = RoundedCornerShape(18.dp),
                        color = if (!uiState.isWeeklyOverview) SurfaceContainerLowest else Color.Transparent,
                        shadowElevation = if (!uiState.isWeeklyOverview) 1.dp else 0.dp,
                        onClick = { onToggleWeekly(false) },
                        modifier = Modifier.testTag("toggle_monthly_overview")
                    ) {
                        Text(
                            text = "Monthly",
                            style = MaterialTheme.typography.labelSmall.copy(
                                fontWeight = if (!uiState.isWeeklyOverview) FontWeight.Bold else FontWeight.Medium
                            ),
                            color = if (!uiState.isWeeklyOverview) OnSurface else OnSurfaceVariant,
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                        )
                    }
                }
            }
        }

        Surface(
            shape = RoundedCornerShape(20.dp),
            color = SurfaceContainerLowest,
            modifier = Modifier
                .fillMaxWidth()
                .shadow(2.dp, RoundedCornerShape(20.dp), ambientColor = Color.Black.copy(alpha = 0.04f))
        ) {
            Column(modifier = Modifier.padding(18.dp)) {
                // Header metrics inside card
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text(
                            text = "Daily Average",
                            style = MaterialTheme.typography.bodySmall,
                            color = OnSurfaceVariant
                        )
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.padding(top = 2.dp)
                        ) {
                            Text(
                                text = CurrencyFormatter.format(uiState.dailyAverage),
                                style = MaterialTheme.typography.headlineSmall.copy(fontWeight = FontWeight.Bold),
                                color = OnSurface
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Surface(
                                shape = RoundedCornerShape(12.dp),
                                color = SurfaceContainer
                            ) {
                                Text(
                                    text = "Target ₹100",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = OnSurfaceVariant,
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                                )
                            }
                        }
                    }

                    // Legend
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Box(
                                modifier = Modifier
                                    .size(8.dp)
                                    .clip(RoundedCornerShape(2.dp))
                                    .background(PrimaryGreen)
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(
                                text = "Spend",
                                style = MaterialTheme.typography.labelSmall.copy(fontSize = 11.sp),
                                color = OnSurfaceVariant
                            )
                        }
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Box(
                                modifier = Modifier
                                    .size(width = 10.dp, height = 2.dp)
                                    .background(SecondarySlate)
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(
                                text = "Avg",
                                style = MaterialTheme.typography.labelSmall.copy(fontSize = 11.sp),
                                color = OnSurfaceVariant
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))

                // Interactive Custom Chart (Bars + Smooth Gradient Curve + Tooltip)
                val points = uiState.dailySpendPoints.ifEmpty {
                    listOf("Mon", "Tue", "Wed", "Thu", "Fri", "Sat", "Sun").mapIndexed { idx, d ->
                        com.example.ui.viewmodel.DailySpendPoint(
                            d,
                            idx,
                            listOf(35.0, 95.0, 25.0, 75.0, 210.0, 85.0, 40.0)[idx],
                            idx == 4
                        )
                    }
                }

                val maxAmt = (points.maxOfOrNull { it.amount } ?: 210.0).coerceAtLeast(100.0)

                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(160.dp)
                ) {
                    Canvas(
                        modifier = Modifier
                            .fillMaxSize()
                            .pointerInput(Unit) {
                                detectTapGestures { offset ->
                                    val colWidth = size.width / points.size
                                    val tappedIndex = (offset.x / colWidth).toInt().coerceIn(0, points.size - 1)
                                    selectedDayIndex = tappedIndex
                                }
                            }
                    ) {
                        val width = size.width
                        val height = size.height
                        val count = points.size
                        val colWidth = width / count

                        // Draw dashed target average line at $100
                        val targetY = height - (100f / maxAmt.toFloat()) * (height * 0.75f)
                        drawLine(
                            color = SecondarySlate.copy(alpha = 0.35f),
                            start = Offset(0f, targetY),
                            end = Offset(width, targetY),
                            strokeWidth = 2f
                        )

                        // Draw background vertical bars
                        points.forEachIndexed { i, p ->
                            val barHeight = ((p.amount / maxAmt) * (height * 0.75f)).toFloat().coerceAtLeast(10f)
                            val barWidth = 18.dp.toPx()
                            val barX = i * colWidth + (colWidth - barWidth) / 2
                            val barY = height - barHeight - 20.dp.toPx()

                            val barColor = if (i == selectedDayIndex) PrimaryFixed else SurfaceContainer
                            drawRoundRect(
                                color = barColor,
                                topLeft = Offset(barX, barY),
                                size = Size(barWidth, barHeight),
                                cornerRadius = CornerRadius(6.dp.toPx(), 6.dp.toPx())
                            )
                        }

                        // Build smooth bezier curve
                        val path = Path()
                        val fillPath = Path()

                        val coords = points.mapIndexed { i, p ->
                            val x = i * colWidth + colWidth / 2
                            val barHeight = ((p.amount / maxAmt) * (height * 0.75f)).toFloat().coerceAtLeast(10f)
                            val y = height - barHeight - 20.dp.toPx()
                            Offset(x, y)
                        }

                        if (coords.isNotEmpty()) {
                            path.moveTo(coords[0].x, coords[0].y)
                            fillPath.moveTo(coords[0].x, height - 16.dp.toPx())
                            fillPath.lineTo(coords[0].x, coords[0].y)

                            for (i in 0 until coords.size - 1) {
                                val p1 = coords[i]
                                val p2 = coords[i + 1]
                                val cx = (p1.x + p2.x) / 2
                                path.cubicTo(cx, p1.y, cx, p2.y, p2.x, p2.y)
                                fillPath.cubicTo(cx, p1.y, cx, p2.y, p2.x, p2.y)
                            }

                            fillPath.lineTo(coords.last().x, height - 16.dp.toPx())
                            fillPath.close()

                            // Fill gradient
                            drawPath(
                                path = fillPath,
                                brush = Brush.verticalGradient(
                                    colors = listOf(
                                        PrimaryGreen.copy(alpha = 0.25f),
                                        PrimaryGreen.copy(alpha = 0.0f)
                                    ),
                                    startY = 0f,
                                    endY = height
                                )
                            )

                            // Stroke line
                            drawPath(
                                path = path,
                                color = PrimaryGreen,
                                style = Stroke(width = 3.dp.toPx(), cap = StrokeCap.Round)
                            )

                            // Dots
                            coords.forEachIndexed { i, c ->
                                val isSelected = i == selectedDayIndex
                                val dotRadius = if (isSelected) 6.dp.toPx() else 4.dp.toPx()
                                drawCircle(
                                    color = if (isSelected) PrimaryGreen else SurfaceContainerLowest,
                                    radius = dotRadius,
                                    center = c
                                )
                                drawCircle(
                                    color = PrimaryGreen,
                                    radius = dotRadius,
                                    center = c,
                                    style = Stroke(width = 2.dp.toPx())
                                )
                            }
                        }
                    }

                    // Floating Tooltip above selected point
                    if (selectedDayIndex in points.indices) {
                        val selPoint = points[selectedDayIndex]
                        Box(
                            modifier = Modifier
                                .align(Alignment.TopCenter)
                                .padding(top = 2.dp)
                        ) {
                            Surface(
                                shape = RoundedCornerShape(8.dp),
                                color = MaterialTheme.colorScheme.inverseSurface,
                                shadowElevation = 4.dp
                            ) {
                                Text(
                                    text = "${selPoint.dayLabel}: ${CurrencyFormatter.formatCompact(selPoint.amount)}",
                                    style = MaterialTheme.typography.labelSmall.copy(
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 11.sp
                                    ),
                                    color = MaterialTheme.colorScheme.inverseOnSurface,
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                                )
                            }
                        }
                    }
                }

                // X-axis Day labels
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 4.dp),
                    horizontalArrangement = Arrangement.SpaceAround
                ) {
                    points.forEachIndexed { i, p ->
                        val isSelected = i == selectedDayIndex
                        Text(
                            text = p.dayLabel,
                            style = MaterialTheme.typography.labelSmall.copy(
                                fontSize = 11.sp,
                                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium
                            ),
                            color = if (isSelected) PrimaryGreen else OnSurfaceVariant,
                            modifier = Modifier.clickable { selectedDayIndex = i }
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun CategoriesSection(
    categoryStats: List<com.example.ui.viewmodel.CategorySpendStat>,
    onCategoryClick: () -> Unit
) {
    Column(modifier = Modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = 10.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "Categories",
                style = MaterialTheme.typography.headlineSmall.copy(fontWeight = FontWeight.Bold),
                color = OnSurface
            )
            Text(
                text = "${categoryStats.count { it.spent > 0 }} Active",
                style = MaterialTheme.typography.labelSmall,
                color = PrimaryGreen
            )
        }

        LazyRow(
            horizontalArrangement = Arrangement.spacedBy(10.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            items(categoryStats.take(6)) { stat ->
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = SurfaceContainerLowest,
                    shadowElevation = 1.dp,
                    onClick = onCategoryClick,
                    modifier = Modifier.testTag("dashboard_category_${stat.category.name.lowercase()}")
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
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
                            Text(
                                text = stat.category.name,
                                style = MaterialTheme.typography.labelSmall,
                                color = OnSurfaceVariant
                            )
                            Text(
                                text = CurrencyFormatter.formatCompact(stat.spent),
                                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                                color = OnSurface
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun RecentTransactionsSection(
    recentTransactions: List<ExpenseEntity>,
    onSeeAllClick: () -> Unit,
    onItemClick: (ExpenseEntity) -> Unit
) {
    val timeFormat = SimpleDateFormat("h:mm a", Locale.getDefault())
    val dateFormat = SimpleDateFormat("MMM d", Locale.getDefault())

    Column(modifier = Modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = 10.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "Recent Transactions",
                style = MaterialTheme.typography.headlineSmall.copy(fontWeight = FontWeight.Bold),
                color = OnSurface
            )
            Text(
                text = "See all",
                style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                color = PrimaryGreen,
                modifier = Modifier
                    .clickable { onSeeAllClick() }
                    .testTag("dashboard_see_all_transactions")
            )
        }

        Surface(
            shape = RoundedCornerShape(20.dp),
            color = SurfaceContainerLowest,
            shadowElevation = 2.dp,
            modifier = Modifier.fillMaxWidth()
        ) {
            if (recentTransactions.isEmpty()) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(28.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "No recent transactions yet.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = OnSurfaceVariant
                    )
                }
            } else {
                Column(
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                ) {
                    recentTransactions.forEachIndexed { index, item ->
                        val category = SpendlyCategory.fromName(item.category)
                        val isIncome = item.type == "INCOME"

                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(12.dp))
                                .clickable { onItemClick(item) }
                                .padding(vertical = 10.dp, horizontal = 6.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            // Category Icon
                            Box(
                                modifier = Modifier
                                    .size(44.dp)
                                    .clip(RoundedCornerShape(12.dp))
                                    .background(category.containerColor),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = category.icon,
                                    contentDescription = category.name,
                                    tint = category.color,
                                    modifier = Modifier.size(22.dp)
                                )
                            }

                            Spacer(modifier = Modifier.width(12.dp))

                            // Merchant + Category/Date
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = item.title,
                                    style = MaterialTheme.typography.titleLarge.copy(
                                        fontSize = 15.sp,
                                        fontWeight = FontWeight.SemiBold
                                    ),
                                    color = OnSurface,
                                    maxLines = 1
                                )
                                Text(
                                    text = "${item.category} • ${dateFormat.format(item.dateMillis)}, ${timeFormat.format(item.dateMillis)}",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = OnSurfaceVariant,
                                    maxLines = 1
                                )
                            }

                            // Amount + Payment method
                            Column(horizontalAlignment = Alignment.End) {
                                Text(
                                    text = "${if (isIncome) "+" else "-"}${CurrencyFormatter.format(item.amount)}",
                                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                                    color = if (isIncome) PrimaryGreen else OnSurface
                                )
                                Text(
                                    text = item.paymentMethod,
                                    style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp),
                                    color = PrimaryGreen
                                )
                            }
                        }

                        if (index < recentTransactions.size - 1) {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(1.dp)
                                    .background(SurfaceContainerLow)
                            )
                        }
                    }
                }
            }
        }
    }
}
