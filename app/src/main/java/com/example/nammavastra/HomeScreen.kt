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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

// ─── Theme colours ───────────────────────────────────────────────────────────
private val Maroon     = Color(0xFF8B0000)
private val MaroonDeep = Color(0xFF3B0000)
private val Gold       = Color(0xFFD4A017)
private val GoldLight  = Color(0xFFFFD54F)
private val Cream      = Color(0xFFFFFBF2)
private val CardBg     = Color(0xFFF7F0E6)
private val TextDark   = Color(0xFF2C1A0E)
private val TextMuted  = Color(0xFF7A6652)

@Composable
fun HomeScreen(
    onTrendClick   : () -> Unit,
    onGalleryClick : () -> Unit,
    onMaterialClick: () -> Unit,
    onStoryClick   : () -> Unit
) {
    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(Cream)
    ) {
        // ── Hero banner ───────────────────────────────────────────────────────
        item {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(
                        Brush.verticalGradient(listOf(MaroonDeep, Maroon, Color(0xFFAD1457)))
                    )
            ) {
                Column(modifier = Modifier.padding(start = 24.dp, end = 24.dp, top = 48.dp, bottom = 32.dp)) {

                    // Label pill
                    Surface(
                        shape  = RoundedCornerShape(20.dp),
                        color  = Gold.copy(alpha = 0.18f)
                    ) {
                        Text(
                            "HANDCRAFTED IN NORTH KARNATAKA",
                            color       = GoldLight,
                            fontSize    = 11.sp,
                            fontWeight  = FontWeight.Bold,
                            letterSpacing = 1.5.sp,
                            modifier    = Modifier.padding(horizontal = 12.dp, vertical = 5.dp)
                        )
                    }

                    Spacer(Modifier.height(20.dp))

                    // Main headline — two separate lines to avoid overlap
                    Text(
                        text       = "Loom Fresh",
                        color      = Color.White,
                        fontSize   = 40.sp,
                        fontWeight = FontWeight.Bold,
                        lineHeight = 46.sp
                    )
                    Text(
                        text       = "Heritage",
                        color      = Gold,
                        fontSize   = 40.sp,
                        fontWeight = FontWeight.Bold,
                        lineHeight = 46.sp
                    )

                    Spacer(Modifier.height(16.dp))

                    Text(
                        text       = "Direct from the weavers of Ilkal and Molakalmuru.\nModern colors meeting timeless traditions.",
                        color      = Color.White.copy(alpha = 0.82f),
                        fontSize   = 14.sp,
                        lineHeight = 22.sp
                    )

                    Spacer(Modifier.height(28.dp))

                    // CTA buttons
                    Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                        Button(
                            onClick = onGalleryClick,
                            colors  = ButtonDefaults.buttonColors(containerColor = GoldLight),
                            shape   = RoundedCornerShape(30.dp),
                            modifier = Modifier.height(46.dp)
                        ) {
                            Text("Browse Gallery", color = MaroonDeep, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                        }
                        OutlinedButton(
                            onClick = onTrendClick,
                            shape   = RoundedCornerShape(30.dp),
                            modifier = Modifier.height(46.dp),
                            colors  = ButtonDefaults.outlinedButtonColors(contentColor = Color.White)
                        ) {
                            Text("View Trends", fontSize = 14.sp)
                        }
                    }
                }
            }
        }

        // ── Tagline strip ─────────────────────────────────────────────────────
        item {
            Spacer(Modifier.height(30.dp))
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    "🧵",
                    fontSize = 32.sp,
                    textAlign = TextAlign.Center
                )
                Spacer(Modifier.height(8.dp))
                Text(
                    "Empowering Every Loom",
                    fontSize    = 24.sp,
                    fontWeight  = FontWeight.Bold,
                    color       = Maroon,
                    textAlign   = TextAlign.Center
                )
                Spacer(Modifier.height(6.dp))
                Text(
                    "Digitizing the thread between the weaver and the urban world.",
                    fontSize  = 14.sp,
                    color     = TextMuted,
                    lineHeight = 22.sp,
                    textAlign = TextAlign.Center
                )
            }
            Spacer(Modifier.height(28.dp))
        }

        // ── Feature cards ─────────────────────────────────────────────────────
        item {
            Column(modifier = Modifier.padding(horizontal = 16.dp)) {

                HomeFeatureCard(
                    emoji       = "✨",
                    title       = "City Fashion Trends",
                    description = "AI-curated color palettes and styles trending in urban boutiques. Know what to weave next.",
                    buttonLabel = "Explore Trends",
                    onClick     = onTrendClick
                )
                Spacer(Modifier.height(14.dp))

                HomeFeatureCard(
                    emoji       = "🪡",
                    title       = "Digital Saree Catalog",
                    description = "Showcase your loom-fresh sarees online. Let urban buyers discover and contact you directly.",
                    buttonLabel = "Open Catalog",
                    onClick     = onGalleryClick
                )
                Spacer(Modifier.height(14.dp))

                HomeFeatureCard(
                    emoji       = "💰",
                    title       = "Fair Price Calculator",
                    description = "Calculate a fair retail price for your sarees based on materials, labour, and artisan margin.",
                    buttonLabel = "Calculate Price",
                    onClick     = onMaterialClick
                )
                Spacer(Modifier.height(14.dp))

                HomeFeatureCard(
                    emoji       = "📖",
                    title       = "Our Story",
                    description = "Know the heritage of Ilkal and Molakalmuru weaving. Where tradition meets the digital age.",
                    buttonLabel = "Read Story",
                    onClick     = onStoryClick
                )

                Spacer(Modifier.height(36.dp))
            }
        }

        // ── Footer strip ──────────────────────────────────────────────────────
        item {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(Brush.horizontalGradient(listOf(MaroonDeep, Maroon)))
                    .padding(24.dp)
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally,
                    modifier = Modifier.fillMaxWidth()) {
                    Text("NammaVastra", color = Gold, fontSize = 20.sp, fontWeight = FontWeight.Bold)
                    Spacer(Modifier.height(4.dp))
                    Text("From loom to living room.", color = Color.White.copy(alpha = 0.7f), fontSize = 13.sp)
                }
            }
        }
    }
}

// ─── Feature Card ─────────────────────────────────────────────────────────────
@Composable
fun HomeFeatureCard(
    emoji       : String,
    title       : String,
    description : String,
    buttonLabel : String,
    onClick     : () -> Unit
) {
    Card(
        modifier  = Modifier.fillMaxWidth(),
        shape     = RoundedCornerShape(22.dp),
        elevation = CardDefaults.cardElevation(4.dp),
        colors    = CardDefaults.cardColors(containerColor = CardBg)
    ) {
        Column(modifier = Modifier.padding(22.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(emoji, fontSize = 26.sp)
                Spacer(Modifier.width(10.dp))
                Text(title, fontSize = 18.sp, fontWeight = FontWeight.Bold, color = TextDark)
            }
            Spacer(Modifier.height(10.dp))
            Text(description, fontSize = 14.sp, color = TextMuted, lineHeight = 22.sp)
            Spacer(Modifier.height(14.dp))
            TextButton(
                onClick = onClick,
                colors  = ButtonDefaults.textButtonColors(contentColor = Maroon)
            ) {
                Text("$buttonLabel →", fontWeight = FontWeight.SemiBold, fontSize = 13.sp)
            }
        }
    }
}

// ─── Keep old FeatureCard for backward compatibility if used elsewhere ────────
@Composable
fun FeatureCard(
    title       : String,
    description : String,
    onClick     : () -> Unit
) {
    HomeFeatureCard(
        emoji       = "✦",
        title       = title,
        description = description,
        buttonLabel = "EXPLORE",
        onClick     = onClick
    )
}