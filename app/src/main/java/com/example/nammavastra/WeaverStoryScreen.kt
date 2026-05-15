package com.example.nammavastra

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

// ─── Theme ───────────────────────────────────────────────────────────────────
private val SMaroon  = Color(0xFF8B0000)
private val SMaroonD = Color(0xFF3B0000)
private val SGold    = Color(0xFFD4A017)
private val SGoldLt  = Color(0xFFFFD54F)
private val SCream   = Color(0xFFFFFBF2)
private val SMuted   = Color(0xFF7A6652)
private val SBlue    = Color(0xFF40546B)
private val SCardBg  = Color(0xFFF7F0E6)

@Composable
fun WeaverStoryScreen(onBack: () -> Unit) {
    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(SCream)
    ) {

        // ── Hero banner ───────────────────────────────────────────────────────
        item {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(Brush.verticalGradient(listOf(SMaroonD, SMaroon)))
                    .padding(start = 28.dp, end = 28.dp, top = 56.dp, bottom = 40.dp),
                contentAlignment = Alignment.BottomStart
            ) {
                Column {
                    Surface(
                        shape = RoundedCornerShape(20.dp),
                        color = SGold.copy(alpha = 0.18f)
                    ) {
                        Text(
                            "LEGACY OF NORTH KARNATAKA",
                            color      = SGoldLt,
                            fontSize   = 11.sp,
                            fontWeight = FontWeight.Bold,
                            letterSpacing = 1.5.sp,
                            modifier   = Modifier.padding(horizontal = 12.dp, vertical = 5.dp)
                        )
                    }
                    Spacer(Modifier.height(18.dp))
                    Text(
                        "Threaded",
                        fontSize   = 44.sp,
                        fontWeight = FontWeight.Bold,
                        color      = Color.White
                    )
                    Text(
                        "Integrity.",
                        fontSize   = 44.sp,
                        fontWeight = FontWeight.Bold,
                        color      = SGold
                    )
                    Spacer(Modifier.height(14.dp))
                    Text(
                        "A movement to bring the art of Ilkal and Molakalmuru weavers into the digital age.",
                        color      = Color.White.copy(alpha = 0.80f),
                        fontSize   = 14.sp,
                        lineHeight = 22.sp
                    )
                }
            }
        }

        // ── Opening quote ─────────────────────────────────────────────────────
        item {
            Spacer(Modifier.height(28.dp))
            Card(
                modifier  = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp),
                shape     = RoundedCornerShape(24.dp),
                colors    = CardDefaults.cardColors(containerColor = Color(0xFFFFF8E1)),
                elevation = CardDefaults.cardElevation(3.dp)
            ) {
                Column(modifier = Modifier.padding(22.dp)) {
                    Text("❝", fontSize = 36.sp, color = SGold)
                    Spacer(Modifier.height(6.dp))
                    Text(
                        "Each Ilkal saree is not just a garment; it is a map of our ancestors' patience, where every Ashta Naga knot tells a story of survival.",
                        fontSize   = 16.sp,
                        fontStyle  = FontStyle.Italic,
                        color      = SMaroon,
                        lineHeight = 26.sp
                    )
                    Spacer(Modifier.height(10.dp))
                    Text("— A weaver of Ilkal, Bagalkot", fontSize = 12.sp, color = SMuted)
                }
            }
            Spacer(Modifier.height(28.dp))
        }

        // ── Section: Ilkal ────────────────────────────────────────────────────
        item {
            StorySection(
                emoji = "🏛️",
                title = "The Ilkal Tradition",
                body  = "The Ilkal saree, with its distinctive Tope Teni silk border and cotton body, originated from the town of Ilkal in Bagalkot district, Karnataka. For centuries, weaver families have passed down the art of creating these sarees through generations.\n\nThe Ashta Naga border pattern, the iconic contrast body, and the unique joining technique make every Ilkal saree a one-of-a-kind creation. No machine can replicate the warmth and identity woven into every thread."
            )
        }

        // ── Visual accent: Ilkal stats ────────────────────────────────────────
        item {
            Spacer(Modifier.height(8.dp))
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                StatChip(modifier = Modifier.weight(1f), emoji = "🪡", label = "Craft Age", value = "400+ yrs")
                StatChip(modifier = Modifier.weight(1f), emoji = "👨‍👩‍👧", label = "Weaver Families", value = "5000+")
                StatChip(modifier = Modifier.weight(1f), emoji = "🎨", label = "Pattern Types", value = "Ashta Naga")
            }
            Spacer(Modifier.height(24.dp))
        }

        // ── Section: Molakalmuru ──────────────────────────────────────────────
        item {
            StorySection(
                emoji = "✨",
                title = "The Molakalmuru Silk",
                body  = "In Chitradurga district, the town of Molakalmuru is home to a silk-weaving tradition that dates back over three centuries. Molakalmuru sarees are celebrated for their Butti (small woven motifs) inspired by temple architecture, peacocks, and nature.\n\nThe softness of the silk and the richness of color make these sarees a favourite for weddings and cultural ceremonies across Karnataka and beyond."
            )
        }

        // ── Visual accent: Molakalmuru stats ──────────────────────────────────
        item {
            Spacer(Modifier.height(8.dp))
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                StatChip(modifier = Modifier.weight(1f), emoji = "🏔️", label = "Location", value = "Chitradurga")
                StatChip(modifier = Modifier.weight(1f), emoji = "🌿", label = "Motif Style", value = "Butti")
                StatChip(modifier = Modifier.weight(1f), emoji = "🪞", label = "Known For", value = "Pure Silk")
            }
            Spacer(Modifier.height(28.dp))
        }

        // ── Section: The Problem ──────────────────────────────────────────────
        item {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp)
                    .clip(RoundedCornerShape(24.dp))
                    .background(Color(0xFF171717))
                    .padding(24.dp)
            ) {
                Column {
                    Text("⚠️  The Hidden Gap", fontSize = 18.sp,
                        fontWeight = FontWeight.Bold, color = SGoldLt)
                    Spacer(Modifier.height(12.dp))
                    Text(
                        "Ilkal and Molakalmuru weavers create world-class sarees — but they only sell to wholesalers who take a huge cut. The weaver often earns less than 30% of the final price their saree is sold for in a city shop.\n\nThey also have no way to know what colors and styles are trending in cities, so they keep making the same traditional patterns that are slow to sell in urban markets.",
                        color      = Color.White.copy(alpha = 0.85f),
                        fontSize   = 14.sp,
                        lineHeight = 22.sp
                    )
                }
            }
            Spacer(Modifier.height(28.dp))
        }

        // ── Section: Our Solution ─────────────────────────────────────────────
        item {
            StorySection(
                emoji = "💡",
                title = "How Namma Vastra Helps",
                body  = "Namma Vastra was born from a simple realization: our weavers are world-class creators, yet they remain invisible to the cities that wear their labour.\n\nWe are building a bridge — directly from the loom to the urban buyer — so that weavers can:\n\n• See what color trends are popular in cities.\n• Showcase their sarees in a digital catalog.\n• Receive direct WhatsApp enquiries from buyers.\n• Calculate a fair retail price and earn a proper margin.\n\nNamma Vastra removes the middleman and puts the power back in the weaver's hands."
            )
        }

        // ── Our features recap ────────────────────────────────────────────────
        item {
            Spacer(Modifier.height(8.dp))
            Column(
                modifier = Modifier.padding(horizontal = 20.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                MiniFeatureRow("🎨", "Trend Board",       "City fashion color palettes updated regularly.")
                MiniFeatureRow("🪡", "Loom Fresh Catalog","Upload and sell your sarees directly to buyers.")
                MiniFeatureRow("💰", "Price Calculator",  "Know the fair market price for every saree you weave.")
                MiniFeatureRow("📖", "Weaver's Story",    "Preserving the heritage of Ilkal and Molakalmuru online.")
            }
            Spacer(Modifier.height(28.dp))
        }

        // ── Impact section ────────────────────────────────────────────────────
        item {
            Card(
                modifier  = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp),
                shape     = RoundedCornerShape(24.dp),
                colors    = CardDefaults.cardColors(containerColor = Color(0xFFFFF8E1)),
                elevation = CardDefaults.cardElevation(3.dp)
            ) {
                Column(modifier = Modifier.padding(24.dp)) {
                    Text("🌟  Our Impact Goals", fontSize = 18.sp,
                        fontWeight = FontWeight.Bold, color = SMaroon)
                    Spacer(Modifier.height(14.dp))
                    ImpactRow("📈", "Artisanal Income",    "Increasing the profit margin for the actual creator.")
                    ImpactRow("🏛️", "Handloom Revival",   "Keeping traditional weaving alive by making it fashionable.")
                    ImpactRow("🌐", "Digital Market",     "Moving the loom directly into the global marketplace.")
                    Spacer(Modifier.height(6.dp))
                    Text(
                        "Supporting Namma Vastra means ensuring that the next generation of weavers sees a future in their craft.",
                        fontSize   = 13.sp,
                        color      = SMuted,
                        lineHeight = 20.sp,
                        fontStyle  = FontStyle.Italic
                    )
                }
            }
            Spacer(Modifier.height(28.dp))
        }

        // ── Footer strip ──────────────────────────────────────────────────────
        item {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(Brush.horizontalGradient(listOf(SMaroonD, SMaroon)))
                    .padding(28.dp)
            ) {
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text("🧵  Namma Vastra", color = SGold, fontSize = 22.sp,
                        fontWeight = FontWeight.Bold)
                    Spacer(Modifier.height(6.dp))
                    Text(
                        "Reviving the heritage of Ilkal and Molakalmuru weavers\nthrough modern digital connectivity.",
                        color     = Color.White.copy(alpha = 0.80f),
                        fontSize  = 13.sp,
                        textAlign = TextAlign.Center,
                        lineHeight = 20.sp
                    )
                    Spacer(Modifier.height(20.dp))
                    Text("OUR ROOTS", color = SGoldLt, fontSize = 11.sp,
                        fontWeight = FontWeight.Bold, letterSpacing = 1.sp)
                    Spacer(Modifier.height(10.dp))
                    listOf(
                        "Ilkal Traditional Motifs",
                        "Molakalmuru Silk Heritage",
                        "Ashta Naga Weave Patterns",
                        "Handloom Digital Marketplace"
                    ).forEach { root ->
                        Text("• $root", color = Color.White, fontSize = 13.sp,
                            modifier = Modifier.padding(vertical = 2.dp))
                    }
                    Spacer(Modifier.height(24.dp))
                    OutlinedButton(
                        onClick  = onBack,
                        shape    = RoundedCornerShape(30.dp),
                        colors   = ButtonDefaults.outlinedButtonColors(contentColor = Color.White),
                        modifier = Modifier.fillMaxWidth()
                    ) { Text("← Back", fontWeight = FontWeight.SemiBold) }
                }
            }
        }
    }
}

// ─── Helper composables ───────────────────────────────────────────────────────

@Composable
private fun StorySection(emoji: String, title: String, body: String) {
    Column(modifier = Modifier.padding(horizontal = 20.dp)) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(emoji, fontSize = 26.sp)
            Spacer(Modifier.width(10.dp))
            Text(title, fontSize = 22.sp, fontWeight = FontWeight.Bold, color = SMaroon)
        }
        Spacer(Modifier.height(12.dp))
        Text(body, fontSize = 14.sp, color = SBlue, lineHeight = 24.sp)
        Spacer(Modifier.height(24.dp))
    }
}

@Composable
private fun StatChip(modifier: Modifier, emoji: String, label: String, value: String) {
    Card(
        modifier  = modifier,
        shape     = RoundedCornerShape(16.dp),
        colors    = CardDefaults.cardColors(containerColor = SCardBg),
        elevation = CardDefaults.cardElevation(2.dp)
    ) {
        Column(
            modifier = Modifier.padding(12.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(emoji, fontSize = 22.sp, textAlign = TextAlign.Center)
            Spacer(Modifier.height(4.dp))
            Text(value, fontSize = 13.sp, fontWeight = FontWeight.Bold,
                color = SMaroon, textAlign = TextAlign.Center)
            Text(label, fontSize = 10.sp, color = SMuted, textAlign = TextAlign.Center)
        }
    }
}

@Composable
private fun MiniFeatureRow(emoji: String, title: String, desc: String) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .background(SCardBg)
            .padding(14.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(emoji, fontSize = 24.sp)
        Spacer(Modifier.width(12.dp))
        Column {
            Text(title, fontSize = 14.sp, fontWeight = FontWeight.Bold, color = SMaroon)
            Text(desc, fontSize = 12.sp, color = SMuted, lineHeight = 18.sp)
        }
    }
}

@Composable
private fun ImpactRow(emoji: String, title: String, desc: String) {
    Row(
        modifier = Modifier.fillMaxWidth().padding(vertical = 6.dp),
        verticalAlignment = Alignment.Top
    ) {
        Text(emoji, fontSize = 18.sp)
        Spacer(Modifier.width(10.dp))
        Column {
            Text(title, fontSize = 14.sp, fontWeight = FontWeight.Bold, color = SMaroon)
            Text(desc, fontSize = 13.sp, color = SMuted, lineHeight = 19.sp)
        }
    }
}

// ─── Keep old placeholder composables so compiler doesn't break ───────────────
@Composable
fun StoryImageBox(text: String) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(160.dp)
            .padding(horizontal = 20.dp, vertical = 8.dp)
            .background(Color(0xFFF7F3D7), RoundedCornerShape(24.dp)),
        contentAlignment = Alignment.Center
    ) {
        Text(text, color = SMaroon, fontSize = 16.sp, fontWeight = FontWeight.Medium)
    }
}

@Composable
fun SmallStoryImage(text: String, modifier: Modifier = Modifier) {
    Box(
        modifier = modifier
            .height(140.dp)
            .padding(6.dp)
            .background(Color(0xFFD8CAB8), RoundedCornerShape(18.dp)),
        contentAlignment = Alignment.Center
    ) {
        Text(text, color = Color(0xFF5A2A00), fontSize = 13.sp)
    }
}