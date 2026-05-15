package com.example.nammavastra

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.nammavastra.model.TrendItem

// ─── Theme ───────────────────────────────────────────────────────────────────
private val TMaroon  = Color(0xFF8B0000)
private val TGold    = Color(0xFFD4A017)
private val TGoldLt  = Color(0xFFFFD54F)
private val TCream   = Color(0xFFFFFBF2)
private val TMuted   = Color(0xFF7A6652)

@Composable
fun TrendBoardScreen(onBack: () -> Unit) {

    val allTrends = listOf(
        TrendItem("Earthy Minimalist Revival",
            "Warm organic tones like terracotta and sage are popular among urban buyers.",
            listOf(Color(0xFF9E4A43), Color(0xFF9BA17B), Color(0xFFF5F3D7), Color(0xFF4B2F17), Color(0xFFD9B98C))),
        TrendItem("Cosmopolitan Dusk",
            "A mix of charcoal, lavender and copper gives sarees a modern boutique look.",
            listOf(Color(0xFF2F3E46), Color(0xFF9478B8), Color(0xFFE8E7FF), Color(0xFFC9782D), Color(0xFF171717))),
        TrendItem("Neoteric Heritage Pop",
            "Traditional colors are mixed with bold modern shades for festive sarees.",
            listOf(Color(0xFFFFC107), Color(0xFF008B84), Color(0xFFFF7043), Color.White, Color(0xFF2F5555))),
        TrendItem("Neo-Ilkal Pastel Earth",
            "Soft muted tones make traditional Ilkal sarees suitable for professional wear.",
            listOf(Color(0xFFC98B8B), Color(0xFF8FA399), Color(0xFFF3F0E8), Color(0xFF555555), Color(0xFFD8B22F))),
        TrendItem("Molakalmuru Midnight Jewel",
            "Deep jewel tones and metallic accents give Molakalmuru sarees a rich look.",
            listOf(Color(0xFF00524F), Color(0xFF1A237E), Color(0xFFC5772E), Color(0xFFFFD95A), Color(0xFF1B1464))),
        TrendItem("Bauhaus Studio Pop",
            "Bold color blocks attract creative urban buyers and younger customers.",
            listOf(Color(0xFFE96B56), Color(0xFF0088A8), Color(0xFF7A8C99), Color(0xFFE0A91A), Color(0xFFFFF9C4))),
        TrendItem("Festival Gold Heritage",
            "Gold, maroon and cream shades are suitable for festival and wedding sarees.",
            listOf(Color(0xFFB8860B), Color(0xFF800000), Color(0xFFFFF8DC), Color(0xFF3B2F2F), Color(0xFFD4AF37))),
        TrendItem("Urban Cotton Calm",
            "Soft blue, beige and grey colors are preferred for daily cotton saree wear.",
            listOf(Color(0xFF6A8CAF), Color(0xFFD8CAB8), Color(0xFFB0B7C3), Color(0xFFF5F5F5), Color(0xFF334E68))),
        TrendItem("Royal Silk Contrast",
            "Bright royal colors with contrast borders give a rich traditional look.",
            listOf(Color(0xFF4B0082), Color(0xFFFFD700), Color(0xFFB22222), Color(0xFF006400), Color(0xFFFFF5E1))),
        TrendItem("Pastel Wedding Bloom",
            "Pastel pink, peach and cream palettes are trending for soft wedding collections.",
            listOf(Color(0xFFFFC0CB), Color(0xFFFFDAB9), Color(0xFFFFFDD0), Color(0xFFD8BFD8), Color(0xFFB76E79))),
        TrendItem("Monsoon Handloom Mood",
            "Deep green, cloudy grey and blue shades create a calm monsoon-inspired saree style.",
            listOf(Color(0xFF2E8B57), Color(0xFF708090), Color(0xFF4682B4), Color(0xFFE6E6FA), Color(0xFF1B3A4B))),
        TrendItem("Boutique Black Accent",
            "Black accents with muted gold and cream create a premium boutique finish.",
            listOf(Color(0xFF111111), Color(0xFFC9A227), Color(0xFFF7E7CE), Color(0xFF8B0000), Color(0xFF696969)))
    )

    var trends by remember { mutableStateOf(allTrends.shuffled().take(3)) }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(TCream)
            .padding(horizontal = 18.dp)
    ) {
        // ── Header ────────────────────────────────────────────────────────────
        item {
            Spacer(Modifier.height(20.dp))
            Surface(
                shape = RoundedCornerShape(12.dp),
                color = TMaroon.copy(alpha = 0.10f)
            ) {
                Text(
                    "✤  AI POWERED INSIGHTS",
                    color    = TMaroon,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 1.5.sp,
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                )
            }
            Spacer(Modifier.height(10.dp))
            Text("City Fashion", fontSize = 34.sp, fontWeight = FontWeight.Bold, color = TMaroon)
            Text("Trends", fontSize = 34.sp, fontWeight = FontWeight.Bold, color = TGold)
            Spacer(Modifier.height(10.dp))
            Text(
                "What's trending in urban boutiques right now. Use these color palettes to create sarees that city buyers love.",
                fontSize = 14.sp, color = TMuted, lineHeight = 22.sp
            )
            Spacer(Modifier.height(18.dp))
            Button(
                onClick = { trends = allTrends.shuffled().take(3) },
                colors  = ButtonDefaults.buttonColors(containerColor = TGoldLt),
                shape   = RoundedCornerShape(30.dp)
            ) {
                Text("↻  Refresh Trends", color = TMaroon, fontWeight = FontWeight.Bold)
            }
            Spacer(Modifier.height(22.dp))
        }

        // ── Trend cards ───────────────────────────────────────────────────────
        items(trends) { trend ->
            TrendCard(trend)
            Spacer(Modifier.height(16.dp))
        }

        // ── Weaver wisdom quote ───────────────────────────────────────────────
        item {
            Spacer(Modifier.height(8.dp))
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape    = RoundedCornerShape(24.dp),
                colors   = CardDefaults.cardColors(containerColor = TMaroon)
            ) {
                Column(modifier = Modifier.padding(24.dp)) {
                    Text("🧵  Weaver's Wisdom", color = TGoldLt, fontSize = 16.sp,
                        fontWeight = FontWeight.Bold)
                    Spacer(Modifier.height(12.dp))
                    Text(
                        "\"Traditional combinations are timeless, but modern palettes are the door to the city market.\"",
                        color = Color.White, fontSize = 15.sp, lineHeight = 24.sp
                    )
                    Spacer(Modifier.height(14.dp))
                    Text("Malakalmuru Kendre", color = TGold, fontSize = 14.sp,
                        fontWeight = FontWeight.SemiBold)
                    Text("Master Weaver, 40+ Years Experience", color = Color.White.copy(alpha = 0.7f),
                        fontSize = 12.sp)
                }
            }
            Spacer(Modifier.height(24.dp))
            OutlinedButton(
                onClick = onBack,
                shape   = RoundedCornerShape(30.dp),
                modifier = Modifier.fillMaxWidth()
            ) { Text("← Back") }
            Spacer(Modifier.height(32.dp))
        }
    }
}

// ─── Trend Card ───────────────────────────────────────────────────────────────
@Composable
fun TrendCard(trend: TrendItem) {
    var selectedColor by remember { mutableStateOf("") }

    Card(
        modifier  = Modifier.fillMaxWidth(),
        shape     = RoundedCornerShape(22.dp),
        elevation = CardDefaults.cardElevation(4.dp),
        colors    = CardDefaults.cardColors(containerColor = Color.White)
    ) {
        Column(modifier = Modifier.padding(22.dp)) {

            Text(trend.title, fontSize = 20.sp, fontWeight = FontWeight.Bold, color = TMaroon)
            Spacer(Modifier.height(8.dp))
            Text(trend.description, fontSize = 14.sp, color = TMuted, lineHeight = 22.sp)
            Spacer(Modifier.height(20.dp))

            // Palette label
            Text("COLOR PALETTE", fontSize = 10.sp, color = TMuted,
                fontWeight = FontWeight.Bold, letterSpacing = 1.sp)
            Spacer(Modifier.height(12.dp))

            // Color swatches
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                trend.colors.forEach { color ->
                    val hex = color.toHexCode()
                    val isSelected = selectedColor == hex
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Box(
                            modifier = Modifier
                                .size(48.dp)
                                .clip(CircleShape)
                                .background(color)
                                .then(
                                    if (isSelected) Modifier.border(3.dp, TMaroon, CircleShape)
                                    else Modifier
                                )
                                .clickable { selectedColor = if (isSelected) "" else hex }
                        )
                        if (isSelected) {
                            Spacer(Modifier.height(4.dp))
                            Text(hex, fontSize = 8.sp, color = TMuted,
                                textAlign = TextAlign.Center)
                        }
                    }
                }
            }

            // Tip for weaver
            Spacer(Modifier.height(16.dp))
            Surface(
                shape = RoundedCornerShape(10.dp),
                color = Color(0xFFFFF8E1)
            ) {
                Text(
                    "💡 Tap a color to see its hex code and use it as a reference for your next saree.",
                    fontSize = 12.sp,
                    color    = TMuted,
                    modifier = Modifier.padding(10.dp),
                    lineHeight = 18.sp
                )
            }
        }
    }
}

fun Color.toHexCode(): String {
    val r = (red   * 255).toInt()
    val g = (green * 255).toInt()
    val b = (blue  * 255).toInt()
    return "#%02X%02X%02X".format(r, g, b)
}