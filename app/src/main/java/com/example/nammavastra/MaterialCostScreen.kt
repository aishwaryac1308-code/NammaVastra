package com.example.nammavastra

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlin.math.ceil

// ─── Theme ───────────────────────────────────────────────────────────────────
private val PMaroon  = Color(0xFF8B0000)
private val PGold    = Color(0xFFD4A017)
private val PCream   = Color(0xFFFFFBF2)
private val PMuted   = Color(0xFF7A6652)
private val PGreen   = Color(0xFF2E7D32)
private val PCardBg  = Color(0xFFF7F0E6)

@Composable
fun MaterialCostScreen(onBack: () -> Unit) {

    // ── Inputs ────────────────────────────────────────────────────────────────
    var materialCostText by remember { mutableStateOf("") }
    var labourCostText   by remember { mutableStateOf("") }
    var extraCostText    by remember { mutableStateOf("") }
    var profitPctText    by remember { mutableStateOf("") }
    var discountPctText  by remember { mutableStateOf("") }

    // ── Parse ─────────────────────────────────────────────────────────────────
    val materialCost = materialCostText.toFloatOrNull() ?: 0f
    val labourCost   = labourCostText.toFloatOrNull()   ?: 0f
    val extraCost    = extraCostText.toFloatOrNull()    ?: 0f
    val profitPct    = profitPctText.toFloatOrNull()    ?: 0f
    val discountPct  = discountPctText.toFloatOrNull()  ?: 0f

    // ── Validation ────────────────────────────────────────────────────────────
    val isProfitValid   = profitPct   in 0f..200f
    val isDiscountValid = discountPct in 0f..100f
    val hasAnyInput     = materialCost > 0f || labourCost > 0f || extraCost > 0f

    // ── Calculation ───────────────────────────────────────────────────────────
    val totalCost        = materialCost + labourCost + extraCost
    val profitAmount     = if (isProfitValid) totalCost * (profitPct / 100f) else 0f
    val priceBeforeDisc  = totalCost + profitAmount
    val discountAmount   = if (isDiscountValid) priceBeforeDisc * (discountPct / 100f) else 0f
    val finalPrice       = ceil(priceBeforeDisc - discountAmount).toInt()

    val canCalculate = hasAnyInput && isProfitValid && isDiscountValid

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(PCream)
            .padding(horizontal = 18.dp)
    ) {
        // ── Header ────────────────────────────────────────────────────────────
        item {
            Spacer(Modifier.height(20.dp))
            Text("Fair Price", fontSize = 34.sp, fontWeight = FontWeight.Bold, color = PMaroon)
            Text("Calculator", fontSize = 34.sp, fontWeight = FontWeight.Bold, color = PGold)
            Spacer(Modifier.height(8.dp))
            Text(
                "Enter your costs and profit margin to calculate a fair retail price for your saree.",
                fontSize = 14.sp, color = PMuted, lineHeight = 22.sp
            )
            Spacer(Modifier.height(24.dp))
        }

        // ── Input card ────────────────────────────────────────────────────────
        item {
            Card(
                modifier  = Modifier.fillMaxWidth(),
                shape     = RoundedCornerShape(28.dp),
                elevation = CardDefaults.cardElevation(4.dp),
                colors    = CardDefaults.cardColors(containerColor = Color.White)
            ) {
                Column(modifier = Modifier.padding(24.dp)) {
                    Text("📦  Cost Inputs", fontSize = 20.sp, fontWeight = FontWeight.Bold,
                        color = PMaroon)
                    Spacer(Modifier.height(4.dp))
                    Text("Enter values in Indian Rupees (₹)",
                        fontSize = 12.sp, color = PMuted)
                    Spacer(Modifier.height(18.dp))

                    CalcTextField(
                        value       = materialCostText,
                        onValueChange = { materialCostText = it.filter { c -> c.isDigit() || c == '.' } },
                        label       = "Material Cost (₹)",
                        placeholder = "e.g. 1500"
                    )
                    Spacer(Modifier.height(12.dp))
                    CalcTextField(
                        value       = labourCostText,
                        onValueChange = { labourCostText = it.filter { c -> c.isDigit() || c == '.' } },
                        label       = "Labour Cost (₹)",
                        placeholder = "e.g. 800"
                    )
                    Spacer(Modifier.height(12.dp))
                    CalcTextField(
                        value       = extraCostText,
                        onValueChange = { extraCostText = it.filter { c -> c.isDigit() || c == '.' } },
                        label       = "Extra / Overhead Cost (₹)",
                        placeholder = "e.g. 200  (transport, packaging)"
                    )
                    Spacer(Modifier.height(18.dp))

                    Divider(color = Color(0xFFEEE8D5))
                    Spacer(Modifier.height(18.dp))

                    Text("📈  Profit & Offer", fontSize = 18.sp,
                        fontWeight = FontWeight.Bold, color = PMaroon)
                    Spacer(Modifier.height(14.dp))

                    CalcTextField(
                        value       = profitPctText,
                        onValueChange = { profitPctText = it.filter { c -> c.isDigit() || c == '.' } },
                        label       = "Profit Margin (%)",
                        placeholder = "e.g. 35",
                        isError     = profitPctText.isNotEmpty() && !isProfitValid
                    )
                    if (profitPctText.isNotEmpty() && !isProfitValid) {
                        Spacer(Modifier.height(4.dp))
                        Text("Profit must be between 0% and 200%", color = Color.Red, fontSize = 12.sp)
                    }
                    Spacer(Modifier.height(12.dp))

                    CalcTextField(
                        value       = discountPctText,
                        onValueChange = { discountPctText = it.filter { c -> c.isDigit() || c == '.' } },
                        label       = "Offer / Discount (%)  ← type 0 if none",
                        placeholder = "e.g. 10",
                        isError     = discountPctText.isNotEmpty() && !isDiscountValid
                    )
                    if (discountPctText.isNotEmpty() && !isDiscountValid) {
                        Spacer(Modifier.height(4.dp))
                        Text("Discount must be between 0% and 100%", color = Color.Red, fontSize = 12.sp)
                    }
                }
            }
            Spacer(Modifier.height(24.dp))
        }

        // ── Suggested price card ──────────────────────────────────────────────
        item {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(
                        Brush.horizontalGradient(listOf(PMaroon, Color(0xFFAD1457))),
                        RoundedCornerShape(28.dp)
                    )
                    .padding(28.dp)
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally,
                    modifier = Modifier.fillMaxWidth()) {
                    Text("SUGGESTED RETAIL PRICE", color = PGold, fontSize = 11.sp,
                        fontWeight = FontWeight.Bold, letterSpacing = 1.5.sp)
                    Spacer(Modifier.height(12.dp))
                    Text(
                        text = if (canCalculate) "₹$finalPrice" else "—",
                        fontSize   = 52.sp,
                        fontWeight = FontWeight.Bold,
                        color      = Color.White
                    )
                    Spacer(Modifier.height(8.dp))
                    Text(
                        text = if (canCalculate)
                            "Includes ${profitPct.toInt()}% profit margin" +
                                    if (discountPct > 0f) " with ${discountPct.toInt()}% offer applied" else ""
                        else "Fill in the cost fields above to calculate",
                        fontSize = 13.sp,
                        color    = Color.White.copy(alpha = 0.8f)
                    )
                }
            }
            Spacer(Modifier.height(24.dp))
        }

        // ── Cost breakdown card ───────────────────────────────────────────────
        if (canCalculate) {
            item {
                Card(
                    modifier  = Modifier.fillMaxWidth(),
                    shape     = RoundedCornerShape(28.dp),
                    elevation = CardDefaults.cardElevation(4.dp),
                    colors    = CardDefaults.cardColors(containerColor = PCardBg)
                ) {
                    Column(modifier = Modifier.padding(24.dp)) {
                        Text("Cost Breakdown", fontSize = 20.sp,
                            fontWeight = FontWeight.Bold, color = PMaroon)
                        Spacer(Modifier.height(16.dp))

                        if (materialCost > 0f)
                            CostRow("Material Cost",  "₹${materialCost.toInt()}")
                        if (labourCost > 0f)
                            CostRow("Labour Cost",    "₹${labourCost.toInt()}")
                        if (extraCost > 0f)
                            CostRow("Extra / Overhead", "₹${extraCost.toInt()}")

                        Divider(modifier = Modifier.padding(vertical = 10.dp),
                            color = Color(0xFFD4C5B0))

                        CostRow("Total Cost",        "₹${totalCost.toInt()}")
                        CostRow("Profit (${profitPct.toInt()}%)",
                            "₹${profitAmount.toInt()}")
                        if (discountPct > 0f)
                            CostRow("Discount (${discountPct.toInt()}%)",
                                "- ₹${discountAmount.toInt()}")

                        Divider(modifier = Modifier.padding(vertical = 10.dp),
                            color = Color(0xFFD4C5B0))

                        // Final row
                        Row(
                            modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text("Final Price", fontSize = 18.sp,
                                fontWeight = FontWeight.Bold, color = PGreen)
                            Text("₹$finalPrice", fontSize = 18.sp,
                                fontWeight = FontWeight.Bold, color = PGreen)
                        }

                        Spacer(Modifier.height(12.dp))
                        Surface(shape = RoundedCornerShape(10.dp), color = Color(0xFFFFF8E1)) {
                            Text(
                                "💡 This price ensures you recover all costs and earn a fair artisan margin.",
                                fontSize = 12.sp, color = PMuted,
                                modifier = Modifier.padding(10.dp), lineHeight = 18.sp
                            )
                        }
                    }
                }
                Spacer(Modifier.height(24.dp))
            }
        }

        // ── Back button ───────────────────────────────────────────────────────
        item {
            OutlinedButton(
                onClick  = onBack,
                modifier = Modifier.fillMaxWidth(),
                shape    = RoundedCornerShape(30.dp)
            ) { Text("← Back") }
            Spacer(Modifier.height(32.dp))
        }
    }
}

// ─── Helper composables ───────────────────────────────────────────────────────
@Composable
private fun CalcTextField(
    value        : String,
    onValueChange: (String) -> Unit,
    label        : String,
    placeholder  : String,
    isError      : Boolean = false
) {
    OutlinedTextField(
        value           = value,
        onValueChange   = onValueChange,
        label           = { Text(label) },
        placeholder     = { Text(placeholder, color = Color(0xFFBBAA99)) },
        isError         = isError,
        singleLine      = true,
        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
        shape           = RoundedCornerShape(14.dp),
        modifier        = Modifier.fillMaxWidth()
    )
}

@Composable
fun CostRow(label: String, value: String) {
    Row(
        modifier = Modifier.fillMaxWidth().padding(vertical = 5.dp),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(label, fontSize = 14.sp, color = PMuted)
        Text(value, fontSize = 14.sp, fontWeight = FontWeight.SemiBold, color = Color(0xFF2C1A0E))
    }
}

// Keep old overloads so existing calls still compile
@Composable
fun CostRow(label: String, value: Int) { CostRow(label, "₹$value") }

@Composable
fun CostRowText(label: String, value: String) { CostRow(label, value) }

@Composable
fun CostRowBold(label: String, value: Int) {
    Row(
        modifier = Modifier.fillMaxWidth().padding(vertical = 6.dp),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(label, fontSize = 18.sp, fontWeight = FontWeight.Bold, color = PMaroon)
        Text("₹$value", fontSize = 18.sp, fontWeight = FontWeight.Bold, color = PMaroon)
    }
}