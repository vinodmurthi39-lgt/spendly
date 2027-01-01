package com.example.ui.screens

import androidx.compose.foundation.background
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
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AccountBalanceWallet
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Savings
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableDoubleStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.BudgetEntity
import com.example.data.model.SpendlyCategory
import com.example.ui.components.SpendlyTopBar
import com.example.util.CurrencyFormatter
import com.example.ui.theme.OnPrimary
import com.example.ui.theme.OnSurface
import com.example.ui.theme.OnSurfaceVariant
import com.example.ui.theme.OutlineColor
import com.example.ui.theme.PrimaryContainer
import com.example.ui.theme.PrimaryFixed
import com.example.ui.theme.PrimaryGreen
import com.example.ui.theme.SecondaryContainer
import com.example.ui.theme.SecondarySlate
import com.example.ui.theme.SurfaceBg
import com.example.ui.theme.SurfaceContainer
import com.example.ui.theme.SurfaceContainerLow
import com.example.ui.theme.SurfaceContainerLowest
import java.util.Locale

@Composable
fun BudgetsScreen(
    currentBudget: BudgetEntity,
    onSaveBudget: (BudgetEntity) -> Unit,
    onNotificationClick: () -> Unit,
    onProfileClick: () -> Unit
) {
    var totalBudget by remember(currentBudget) { mutableDoubleStateOf(currentBudget.totalBudget) }
    var baseBalance by remember(currentBudget) { mutableDoubleStateOf(currentBudget.initialBalance) }
    var diningBudget by remember(currentBudget) { mutableDoubleStateOf(currentBudget.diningBudget) }
    var groceriesBudget by remember(currentBudget) { mutableDoubleStateOf(currentBudget.groceriesBudget) }
    var shoppingBudget by remember(currentBudget) { mutableDoubleStateOf(currentBudget.shoppingBudget) }
    var transportBudget by remember(currentBudget) { mutableDoubleStateOf(currentBudget.transportBudget) }
    var entertainmentBudget by remember(currentBudget) { mutableDoubleStateOf(currentBudget.entertainmentBudget) }
    var billsBudget by remember(currentBudget) { mutableDoubleStateOf(currentBudget.billsBudget) }
    var healthBudget by remember(currentBudget) { mutableDoubleStateOf(currentBudget.healthBudget) }
    var othersBudget by remember(currentBudget) { mutableDoubleStateOf(currentBudget.othersBudget) }

    var isSavedBannerVisible by remember { mutableStateOf(false) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(SurfaceBg)
    ) {
        SpendlyTopBar(
            title = "Budget Planner",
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
                    .padding(bottom = 90.dp)
            ) {
                // Header Banner
                Surface(
                    shape = RoundedCornerShape(24.dp),
                    color = PrimaryGreen,
                    shadowElevation = 4.dp,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(20.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "MONTHLY BUDGET CEILING",
                                style = MaterialTheme.typography.labelSmall.copy(
                                    fontWeight = FontWeight.Bold,
                                    letterSpacing = 1.sp
                                ),
                                color = PrimaryFixed
                            )
                            Icon(
                                imageVector = Icons.Rounded.AccountBalanceWallet,
                                contentDescription = null,
                                tint = PrimaryFixed,
                                modifier = Modifier.size(24.dp)
                            )
                        }

                        Text(
                            text = CurrencyFormatter.format(totalBudget),
                            style = MaterialTheme.typography.displayMedium.copy(
                                fontWeight = FontWeight.Bold,
                                fontSize = 34.sp
                            ),
                            color = OnPrimary,
                            modifier = Modifier.padding(top = 4.dp)
                        )

                        Text(
                            text = "Target budget for all active categories this month",
                            style = MaterialTheme.typography.bodySmall,
                            color = Color.White.copy(alpha = 0.8f),
                            modifier = Modifier.padding(top = 2.dp)
                        )

                        Spacer(modifier = Modifier.height(14.dp))

                        Slider(
                            value = totalBudget.toFloat(),
                            onValueChange = { totalBudget = it.toDouble() },
                            valueRange = 500f..10000f,
                            steps = 37,
                            colors = SliderDefaults.colors(
                                thumbColor = Color.White,
                                activeTrackColor = PrimaryFixed,
                                inactiveTrackColor = Color.White.copy(alpha = 0.3f)
                            ),
                            modifier = Modifier.testTag("budget_slider")
                        )
                    }
                }

                Spacer(modifier = Modifier.height(20.dp))

                // Base Balance Settings Card
                Surface(
                    shape = RoundedCornerShape(20.dp),
                    color = SurfaceContainerLowest,
                    shadowElevation = 1.dp,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(18.dp)) {
                        Text(
                            text = "Base Account Balance",
                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                            color = OnSurface
                        )
                        Text(
                            text = "Used as the starting anchor for your Total Available Balance calculation.",
                            style = MaterialTheme.typography.bodySmall,
                            color = OnSurfaceVariant,
                            modifier = Modifier.padding(top = 2.dp, bottom = 10.dp)
                        )

                        OutlinedTextField(
                            value = String.format(Locale.US, "%.2f", baseBalance),
                            onValueChange = { input ->
                                val clean = input.filter { it.isDigit() || it == '.' }
                                baseBalance = clean.toDoubleOrNull() ?: baseBalance
                            },
                            singleLine = true,
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                            leadingIcon = { Text("₹", fontWeight = FontWeight.Bold, color = PrimaryGreen) },
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("base_balance_input"),
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedBorderColor = PrimaryGreen,
                                unfocusedBorderColor = OutlineColor.copy(alpha = 0.3f)
                            )
                        )
                    }
                }

                Spacer(modifier = Modifier.height(20.dp))

                // Category Budgets Header
                Text(
                    text = "Category Budget Targets",
                    style = MaterialTheme.typography.headlineSmall.copy(fontWeight = FontWeight.Bold),
                    color = OnSurface,
                    modifier = Modifier.padding(bottom = 12.dp)
                )

                // List of Category Budgets with Sliders
                val categoryPairs = listOf(
                    Triple(SpendlyCategory.fromName("Dining"), diningBudget) { v: Double -> diningBudget = v },
                    Triple(SpendlyCategory.fromName("Groceries"), groceriesBudget) { v: Double -> groceriesBudget = v },
                    Triple(SpendlyCategory.fromName("Shopping"), shoppingBudget) { v: Double -> shoppingBudget = v },
                    Triple(SpendlyCategory.fromName("Transport"), transportBudget) { v: Double -> transportBudget = v },
                    Triple(SpendlyCategory.fromName("Leisure"), entertainmentBudget) { v: Double -> entertainmentBudget = v },
                    Triple(SpendlyCategory.fromName("Bills"), billsBudget) { v: Double -> billsBudget = v },
                    Triple(SpendlyCategory.fromName("Health"), healthBudget) { v: Double -> healthBudget = v },
                    Triple(SpendlyCategory.fromName("Others"), othersBudget) { v: Double -> othersBudget = v }
                )

                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    categoryPairs.forEach { (cat, currentVal, setter) ->
                        Surface(
                            shape = RoundedCornerShape(18.dp),
                            color = SurfaceContainerLowest,
                            shadowElevation = 1.dp,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(modifier = Modifier.padding(14.dp)) {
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
                                                .background(cat.containerColor),
                                            contentAlignment = Alignment.Center
                                        ) {
                                            Icon(
                                                imageVector = cat.icon,
                                                contentDescription = null,
                                                tint = cat.color,
                                                modifier = Modifier.size(20.dp)
                                            )
                                        }
                                        Spacer(modifier = Modifier.width(10.dp))
                                        Text(
                                            text = cat.name,
                                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.SemiBold),
                                            color = OnSurface
                                        )
                                    }

                                    Text(
                                        text = CurrencyFormatter.formatCompact(currentVal),
                                        style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
                                        color = PrimaryGreen
                                    )
                                }

                                Slider(
                                    value = currentVal.toFloat(),
                                    onValueChange = { setter(it.toDouble()) },
                                    valueRange = 50f..2000f,
                                    steps = 38,
                                    colors = SliderDefaults.colors(
                                        thumbColor = cat.color,
                                        activeTrackColor = cat.color,
                                        inactiveTrackColor = SurfaceContainer
                                    ),
                                    modifier = Modifier.padding(top = 4.dp)
                                )
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(20.dp))

                // Save All Changes CTA Button
                Button(
                    onClick = {
                        onSaveBudget(
                            currentBudget.copy(
                                totalBudget = totalBudget,
                                initialBalance = baseBalance,
                                diningBudget = diningBudget,
                                groceriesBudget = groceriesBudget,
                                shoppingBudget = shoppingBudget,
                                transportBudget = transportBudget,
                                entertainmentBudget = entertainmentBudget,
                                billsBudget = billsBudget,
                                healthBudget = healthBudget,
                                othersBudget = othersBudget
                            )
                        )
                        isSavedBannerVisible = true
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(52.dp)
                        .testTag("save_all_budgets_button"),
                    shape = RoundedCornerShape(16.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = PrimaryGreen)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.CheckCircle,
                        contentDescription = null,
                        tint = Color.White,
                        modifier = Modifier.size(20.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = if (isSavedBannerVisible) "Budgets Saved Successfully!" else "Save All Budget Targets",
                        style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                        color = Color.White
                    )
                }

                Spacer(modifier = Modifier.height(70.dp))
            }
        }
    }
}
