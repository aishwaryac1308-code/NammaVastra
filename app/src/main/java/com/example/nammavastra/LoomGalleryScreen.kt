package com.example.nammavastra

import android.content.Context
import android.content.Intent
import android.graphics.BitmapFactory
import android.net.Uri
import android.util.Base64
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectTransformGestures
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.KeyboardArrowLeft
import androidx.compose.material.icons.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.launch

// ─── Colours (local, matching weaver portal palette) ────────────────────────
private val GalleryMaroon   = Color(0xFF8B0000)
private val GalleryGold     = Color(0xFFD4A017)
private val GalleryCream    = Color(0xFFFFFBF2)
private val GalleryGray     = Color(0xFF6B7280)
private val GalleryGreen    = Color(0xFF2E7D32)
private val GalleryWhatsApp = Color(0xFF25D366)

// This model is only for gallery screen.
// It supports both old single imageBase64 and new images list from Firestore.
data class GallerySareeItem(
    val id: String = "",
    val productId: String = "",   // unique product ID to separate same-name sarees
    val color: String = "",       // saree colour for search
    val imageBase64: String = "",
    val imagesBase64: List<String> = emptyList(),
    val name: String = "",
    val price: String = "",
    val heritage: String = "",
    val whatsapp: String = "",
    val offer: String = "",
    val isSoldOut: Boolean = false,
    val ownerEmail: String = ""
)

// ═══════════════════════════════════════════════════════════════════════════
// ROOT COMPOSABLE
// ═══════════════════════════════════════════════════════════════════════════
@Composable
fun LoomGalleryScreen(onBack: () -> Unit) {
    val context   = LocalContext.current
    val firestore = FirebaseFirestore.getInstance()

    var sarees     by remember { mutableStateOf(listOf<GallerySareeItem>()) }
    var isLoading  by remember { mutableStateOf(true) }
    var searchText by remember { mutableStateOf("") }

    // Full screen image viewer states
    var fullScreenImages by remember { mutableStateOf<List<String>>(emptyList()) }
    var fullScreenStartIndex by remember { mutableStateOf(0) }

    fun convertDocumentsToSarees(result: com.google.firebase.firestore.QuerySnapshot): List<GallerySareeItem> {
        return result.documents.mapNotNull { doc ->

            @Suppress("UNCHECKED_CAST")
            val imagesFromWeaverProfile = (doc.get("images") as? List<String>) ?: emptyList()

            @Suppress("UNCHECKED_CAST")
            val oldImagesBase64 = (doc.get("imagesBase64") as? List<String>) ?: emptyList()

            val singleImage = doc.getString("imageBase64") ?: ""

            val images = when {
                imagesFromWeaverProfile.isNotEmpty() -> imagesFromWeaverProfile
                oldImagesBase64.isNotEmpty()        -> oldImagesBase64
                singleImage.isNotBlank()            -> listOf(singleImage)
                else                                -> emptyList()
            }.filter { it.isNotBlank() }

            if (images.isEmpty()) return@mapNotNull null

            GallerySareeItem(
                id           = doc.id,
                productId    = doc.getString("productId") ?: doc.id,
                color        = doc.getString("color") ?: "",
                imageBase64  = images.firstOrNull() ?: "",
                imagesBase64 = images,
                name         = doc.getString("name") ?: "",
                price        = doc.getString("price") ?: "",
                heritage     = doc.getString("material") ?: doc.getString("heritage") ?: "",
                whatsapp     = doc.getString("whatsapp") ?: "",
                offer        = doc.getString("offer") ?: "",
                isSoldOut    = doc.getBoolean("isSoldOut") ?: false,
                ownerEmail   = doc.getString("ownerEmail") ?: ""
            )
        }
    }

    // Manual refresh
    fun loadSarees() {
        isLoading = true
        firestore.collection("sarees")
            .get()
            .addOnSuccessListener { result ->
                sarees = convertDocumentsToSarees(result)
                isLoading = false
            }
            .addOnFailureListener {
                isLoading = false
            }
    }

    // Real-time listener: when weaver posts / edits / deletes, gallery updates automatically.
    DisposableEffect(Unit) {
        isLoading = true

        val registration = firestore.collection("sarees")
            .addSnapshotListener { result, error ->
                if (error != null) {
                    isLoading = false
                    return@addSnapshotListener
                }

                if (result != null) {
                    sarees = convertDocumentsToSarees(result)
                    isLoading = false
                }
            }

        onDispose {
            registration.remove()
        }
    }

    val filteredSarees = remember(sarees, searchText) {
        val rawQuery = searchText.trim().lowercase()

        if (rawQuery.isBlank()) {
            sarees
        } else {
            val ignoreWords = setOf(
                "saree", "sarees", "show", "me", "please", "want", "need",
                "for", "with", "and", "or", "in", "of", "the", "a", "an",
                "colour", "color", "type", "item", "items", "product", "products"
            )

            val queryWords = rawQuery
                .replace(",", " ")
                .replace("-", " ")
                .replace("_", " ")
                .split(" ")
                .map { it.trim() }
                .filter { it.isNotBlank() }
                .filter { it !in ignoreWords }

            // If user types only common words like "saree", show all items.
            if (queryWords.isEmpty()) {
                sarees
            } else {
                sarees.filter { item ->
                    val productCode = item.productId.ifBlank { item.id }.lowercase()

                    val searchableText = listOf(
                        productCode,
                        item.id.lowercase(),
                        item.name.lowercase(),
                        item.color.lowercase(),
                        item.heritage.lowercase(),
                        item.price.lowercase(),
                        item.offer.lowercase(),
                        item.ownerEmail.lowercase()
                    ).joinToString(" ")

                    // Flipkart-like simple search:
                    // "red saree" searches red, "silk saree" searches silk,
                    // "NV123 saree" searches NV123. Extra words are ignored.
                    queryWords.any { word ->
                        searchableText.contains(word)
                    }
                }
            }
        }
    }

    CustomerGallery(
        sarees       = filteredSarees,
        totalCount   = sarees.size,
        isLoading    = isLoading,
        searchText   = searchText,
        onSearchTextChange = { searchText = it },
        context      = context,
        onBack       = onBack,
        onRefresh    = { loadSarees() },
        onOpenFullScreen = { images, index ->
            fullScreenImages = images
            fullScreenStartIndex = index
        }
    )

    if (fullScreenImages.isNotEmpty()) {
        FullScreenImageViewer(
            images = fullScreenImages,
            startIndex = fullScreenStartIndex,
            onClose = {
                fullScreenImages = emptyList()
                fullScreenStartIndex = 0
            }
        )
    }
}

// ═══════════════════════════════════════════════════════════════════════════
// GALLERY LAYOUT
// ═══════════════════════════════════════════════════════════════════════════
@Composable
fun CustomerGallery(
    sarees       : List<GallerySareeItem>,
    totalCount   : Int,
    isLoading    : Boolean,
    searchText   : String,
    onSearchTextChange: (String) -> Unit,
    context      : Context,
    onBack       : () -> Unit,
    onRefresh    : () -> Unit,
    onOpenFullScreen: (List<String>, Int) -> Unit
) {
    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(GalleryCream)
            .padding(horizontal = 14.dp)
    ) {
        // ── Header ─────────────────────────────────────────────────────────
        item {
            Spacer(Modifier.height(16.dp))

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(24.dp))
                    .background(
                        Brush.horizontalGradient(
                            listOf(GalleryMaroon, Color(0xFFAD1457))
                        )
                    )
                    .padding(vertical = 22.dp, horizontal = 20.dp)
            ) {
                Column {
                    Text(
                        "🧵 Loom Fresh Catalog",
                        fontSize = 24.sp,
                        fontWeight = FontWeight.Bold,
                        color = GalleryGold
                    )

                    Spacer(Modifier.height(4.dp))

                    Text(
                        "Browse sarees directly from our weavers.",
                        color = Color.White.copy(alpha = 0.75f),
                        fontSize = 14.sp
                    )
                }
            }

            Spacer(Modifier.height(14.dp))
        }

        // ── Search Bar like Flipkart style ──────────────────────────────────
        item {
            OutlinedTextField(
                value = searchText,
                onValueChange = onSearchTextChange,
                modifier = Modifier
                    .fillMaxWidth()
                    .shadow(3.dp, RoundedCornerShape(22.dp))
                    .background(Color.White, RoundedCornerShape(22.dp)),
                placeholder = {
                    Text(
                        "Search saree, ID, colour, material...",
                        color = GalleryGray,
                        fontSize = 14.sp
                    )
                },
                leadingIcon = {
                    Icon(
                        Icons.Default.Search,
                        contentDescription = "Search",
                        tint = GalleryMaroon
                    )
                },
                trailingIcon = {
                    if (searchText.isNotBlank()) {
                        IconButton(onClick = { onSearchTextChange("") }) {
                            Icon(
                                Icons.Default.Close,
                                contentDescription = "Clear search",
                                tint = GalleryGray
                            )
                        }
                    }
                },
                singleLine = true,
                shape = RoundedCornerShape(22.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = GalleryMaroon,
                    unfocusedBorderColor = Color.Transparent,
                    focusedContainerColor = Color.White,
                    unfocusedContainerColor = Color.White
                )
            )

            Spacer(Modifier.height(8.dp))

            if (searchText.isNotBlank()) {
                Text(
                    "${sarees.size} result(s) found for \"$searchText\"",
                    color = GalleryGray,
                    fontSize = 12.sp,
                    modifier = Modifier.padding(start = 4.dp)
                )
            } else {
                Text(
                    "$totalCount saree(s) available",
                    color = GalleryGray,
                    fontSize = 12.sp,
                    modifier = Modifier.padding(start = 4.dp)
                )
            }

            Spacer(Modifier.height(14.dp))
        }

        // ── Loading ─────────────────────────────────────────────────────────
        if (isLoading) {
            item {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 80.dp),
                    contentAlignment = Alignment.Center
                ) {
                    CircularProgressIndicator(color = GalleryMaroon)
                }
            }

            return@LazyColumn
        }

        // ── Empty state ─────────────────────────────────────────────────────
        if (sarees.isEmpty()) {
            item {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 60.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text("🪡", fontSize = 48.sp)

                        Spacer(Modifier.height(12.dp))

                        Text(
                            if (searchText.isBlank()) "No sarees listed yet."
                            else "No matching sarees found.",
                            color = GalleryGray,
                            fontSize = 16.sp
                        )

                        Spacer(Modifier.height(8.dp))

                        Text(
                            if (searchText.isBlank()) "Check back soon!"
                            else "Try searching by name, colour or material.",
                            color = GalleryGray,
                            fontSize = 13.sp
                        )

                        Spacer(Modifier.height(20.dp))

                        Button(
                            onClick = {
                                if (searchText.isNotBlank()) onSearchTextChange("")
                                else onRefresh()
                            },
                            colors = ButtonDefaults.buttonColors(
                                containerColor = GalleryMaroon
                            ),
                            shape = RoundedCornerShape(30.dp)
                        ) {
                            Text(if (searchText.isNotBlank()) "Clear Search" else "Refresh")
                        }
                    }
                }
            }
        } else {
            // ── 2-column grid ───────────────────────────────────────────────
            items(sarees.chunked(2)) { rowItems ->
                Row(modifier = Modifier.fillMaxWidth()) {
                    rowItems.forEach { saree ->
                        CustomerCard(
                            saree    = saree,
                            context  = context,
                            modifier = Modifier.weight(1f),
                            onOpenFullScreen = onOpenFullScreen
                        )
                    }

                    if (rowItems.size == 1) {
                        Spacer(modifier = Modifier.weight(1f))
                    }
                }
            }
        }

        // ── Footer ──────────────────────────────────────────────────────────
        item {
            Spacer(Modifier.height(24.dp))

            Button(
                onClick = onBack,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(50.dp),
                shape  = RoundedCornerShape(30.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = GalleryMaroon
                )
            ) {
                Text("← Back", fontWeight = FontWeight.SemiBold)
            }

            Spacer(Modifier.height(32.dp))
        }
    }
}

// ═══════════════════════════════════════════════════════════════════════════
// CUSTOMER CARD
// Shows photo, name, heritage/material, price, offer, WhatsApp button only.
// NO edit / delete / sold-out toggle shown to buyers.
// ═══════════════════════════════════════════════════════════════════════════
@OptIn(ExperimentalFoundationApi::class)
@Composable
fun CustomerCard(
    saree    : GallerySareeItem,
    context  : Context,
    modifier : Modifier = Modifier,
    onOpenFullScreen: (List<String>, Int) -> Unit
) {
    val images = saree.imagesBase64.ifEmpty {
        listOfNotNull(saree.imageBase64.takeIf { it.isNotBlank() })
    }

    Card(
        modifier  = modifier
            .padding(6.dp)
            .shadow(4.dp, RoundedCornerShape(20.dp)),
        shape     = RoundedCornerShape(20.dp),
        elevation = CardDefaults.cardElevation(0.dp),
        colors    = CardDefaults.cardColors(containerColor = Color.White)
    ) {
        Column {
            // ── Image section with swipe support and dots ───────────────────
            Box {
                if (images.isNotEmpty()) {
                    val pagerState = rememberPagerState(
                        pageCount = { images.size }
                    )

                    HorizontalPager(
                        state = pagerState,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(180.dp)
                            .clip(
                                RoundedCornerShape(
                                    topStart = 20.dp,
                                    topEnd = 20.dp
                                )
                            )
                            .background(Color.White)
                    ) { page ->

                        val bitmap = remember(images[page]) {
                            runCatching {
                                val imageBytes = Base64.decode(images[page], Base64.DEFAULT)
                                BitmapFactory.decodeByteArray(imageBytes, 0, imageBytes.size)
                            }.getOrNull()
                        }

                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .clickable {
                                    onOpenFullScreen(images, page)
                                },
                            contentAlignment = Alignment.Center
                        ) {
                            if (bitmap != null) {
                                Image(
                                    bitmap = bitmap.asImageBitmap(),
                                    contentDescription = saree.name,
                                    modifier = Modifier
                                        .fillMaxSize()
                                        .background(Color.White),
                                    contentScale = ContentScale.Fit
                                )
                            } else {
                                Box(
                                    modifier = Modifier
                                        .fillMaxSize()
                                        .background(Color(0xFFEEE8D5)),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text("🧵", fontSize = 40.sp)
                                }
                            }
                        }
                    }

                    // Flipkart-style dots at bottom.
                    if (images.size > 1) {
                        Row(
                            modifier = Modifier
                                .align(Alignment.BottomCenter)
                                .padding(bottom = 8.dp),
                            horizontalArrangement = Arrangement.spacedBy(5.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            repeat(images.size) { index ->
                                Box(
                                    modifier = Modifier
                                        .size(
                                            if (pagerState.currentPage == index)
                                                8.dp
                                            else
                                                6.dp
                                        )
                                        .clip(CircleShape)
                                        .background(
                                            if (pagerState.currentPage == index)
                                                GalleryMaroon
                                            else
                                                Color.LightGray.copy(alpha = 0.85f)
                                        )
                                )
                            }
                        }
                    }
                } else {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(180.dp)
                            .background(Color(0xFFEEE8D5))
                            .clip(
                                RoundedCornerShape(
                                    topStart = 20.dp,
                                    topEnd = 20.dp
                                )
                            ),
                        contentAlignment = Alignment.Center
                    ) {
                        Text("🧵", fontSize = 40.sp)
                    }
                }

                // Sold Out overlay
                if (saree.isSoldOut) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(180.dp)
                            .clip(
                                RoundedCornerShape(
                                    topStart = 20.dp,
                                    topEnd = 20.dp
                                )
                            )
                            .background(Color.Black.copy(alpha = 0.50f)),
                        contentAlignment = Alignment.Center
                    ) {
                        Surface(
                            shape = RoundedCornerShape(8.dp),
                            color = Color.Red
                        ) {
                            Text(
                                "SOLD OUT",
                                color = Color.White,
                                fontWeight = FontWeight.Bold,
                                fontSize = 13.sp,
                                modifier = Modifier.padding(
                                    horizontal = 10.dp,
                                    vertical = 5.dp
                                )
                            )
                        }
                    }
                }

                // Offer badge
                if (saree.offer.isNotBlank() && saree.offer != "0") {
                    Surface(
                        modifier = Modifier
                            .padding(8.dp)
                            .align(Alignment.TopStart),
                        shape = RoundedCornerShape(8.dp),
                        color = GalleryGold
                    ) {
                        Text(
                            "${saree.offer}% OFF",
                            color = Color.White,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.padding(
                                horizontal = 7.dp,
                                vertical = 3.dp
                            )
                        )
                    }
                }
            }

            // ── Info section ─────────────────────────────────────────────────
            Column(modifier = Modifier.padding(10.dp)) {
                Text(
                    text = "ID: ${saree.productId.ifBlank { saree.id }}",
                    fontSize = 11.sp,
                    color = GalleryGray,
                    fontWeight = FontWeight.SemiBold,
                    maxLines = 1
                )

                Spacer(Modifier.height(3.dp))

                if (saree.color.isNotBlank()) {
                    Text(
                        text = "Colour: ${saree.color}",
                        fontSize = 11.sp,
                        color = GalleryGray,
                        maxLines = 1
                    )

                    Spacer(Modifier.height(3.dp))
                }

                Text(
                    saree.name,
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Bold,
                    color = GalleryMaroon,
                    maxLines = 1
                )

                if (saree.heritage.isNotBlank()) {
                    Text(
                        saree.heritage,
                        fontSize = 11.sp,
                        color = GalleryGray,
                        maxLines = 1
                    )
                }

                Spacer(Modifier.height(6.dp))

                Text(
                    "₹${saree.price}",
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold,
                    color = GalleryGreen
                )

                Spacer(Modifier.height(8.dp))

                // WhatsApp button — disabled when sold out
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(30.dp))
                        .background(
                            if (saree.isSoldOut)
                                GalleryGray.copy(alpha = 0.4f)
                            else
                                GalleryWhatsApp
                        )
                        .clickable(enabled = !saree.isSoldOut) {
                            val msg = "Hi! I'm interested in your ${saree.name} (Product ID: ${saree.productId.ifBlank { saree.id }}) from Namma Vastra."

                            val cleanNumber = saree.whatsapp
                                .replace("+", "")
                                .replace(" ", "")

                            val finalNumber = when {
                                cleanNumber.startsWith("91") && cleanNumber.length >= 12 -> cleanNumber
                                cleanNumber.length == 10 -> "91$cleanNumber"
                                else -> cleanNumber
                            }

                            val url = "https://wa.me/$finalNumber?text=${Uri.encode(msg)}"

                            context.startActivity(
                                Intent(Intent.ACTION_VIEW, Uri.parse(url))
                            )
                        }
                        .padding(vertical = 8.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.Center
                    ) {
                        WhatsAppIcon()

                        Spacer(Modifier.width(5.dp))

                        Text(
                            if (saree.isSoldOut) "Sold Out" else "Enquire",
                            color = Color.White,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                }
            }
        }
    }
}

// ═══════════════════════════════════════════════════════════════════════════
// FULL SCREEN IMAGE VIEWER
// Important fix:
// This is now inside Dialog(usePlatformDefaultWidth = false).
// So it will cover the full phone screen instead of opening inside the card/page.
// ═══════════════════════════════════════════════════════════════════════════
@OptIn(ExperimentalFoundationApi::class)
@Composable
fun FullScreenImageViewer(
    images: List<String>,
    startIndex: Int,
    onClose: () -> Unit
) {
    Dialog(
        onDismissRequest = onClose,
        properties = DialogProperties(
            usePlatformDefaultWidth = false,
            decorFitsSystemWindows = false
        )
    ) {
        val pagerState = rememberPagerState(
            initialPage = startIndex.coerceIn(0, images.lastIndex),
            pageCount = { images.size }
        )

        val scope = rememberCoroutineScope()

        var scale by remember { mutableStateOf(1f) }
        var offsetX by remember { mutableStateOf(0f) }
        var offsetY by remember { mutableStateOf(0f) }

        // Reset zoom whenever page changes.
        LaunchedEffect(pagerState) {
            snapshotFlow { pagerState.currentPage }.collect {
                scale = 1f
                offsetX = 0f
                offsetY = 0f
            }
        }

        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(Color.Black)
        ) {
            HorizontalPager(
                state = pagerState,
                userScrollEnabled = scale <= 1.02f,
                modifier = Modifier.fillMaxSize()
            ) { page ->

                val bitmap = remember(images[page]) {
                    runCatching {
                        val imageBytes = Base64.decode(images[page], Base64.DEFAULT)
                        BitmapFactory.decodeByteArray(imageBytes, 0, imageBytes.size)
                    }.getOrNull()
                }

                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .pointerInput(page) {
                            detectTransformGestures { _, pan, zoom, _ ->
                                val newScale = (scale * zoom).coerceIn(1f, 5f)

                                if (newScale <= 1.02f) {
                                    scale = 1f
                                    offsetX = 0f
                                    offsetY = 0f
                                } else {
                                    scale = newScale
                                    offsetX += pan.x
                                    offsetY += pan.y
                                }
                            }
                        },
                    contentAlignment = Alignment.Center
                ) {
                    if (bitmap != null) {
                        Image(
                            bitmap = bitmap.asImageBitmap(),
                            contentDescription = "Full screen saree photo",
                            modifier = Modifier
                                .fillMaxSize()
                                .graphicsLayer(
                                    scaleX = scale,
                                    scaleY = scale,
                                    translationX = offsetX,
                                    translationY = offsetY
                                ),
                            contentScale = ContentScale.Fit
                        )
                    } else {
                        Text(
                            "Image not available",
                            color = Color.White,
                            fontSize = 16.sp
                        )
                    }
                }
            }

            // Close button
            IconButton(
                onClick = onClose,
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .padding(18.dp)
                    .background(Color.Black.copy(alpha = 0.45f), CircleShape)
            ) {
                Icon(
                    Icons.Default.Close,
                    contentDescription = "Close",
                    tint = Color.White
                )
            }

            // Photo count
            Surface(
                modifier = Modifier
                    .align(Alignment.TopCenter)
                    .padding(top = 24.dp),
                color = Color.Black.copy(alpha = 0.45f),
                shape = RoundedCornerShape(20.dp)
            ) {
                Text(
                    "${pagerState.currentPage + 1} / ${images.size}",
                    color = Color.White,
                    fontSize = 13.sp,
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                )
            }

            // Left arrow: works even after zoom in.
            if (images.size > 1 && pagerState.currentPage > 0) {
                IconButton(
                    onClick = {
                        scope.launch {
                            scale = 1f
                            offsetX = 0f
                            offsetY = 0f
                            pagerState.animateScrollToPage(pagerState.currentPage - 1)
                        }
                    },
                    modifier = Modifier
                        .align(Alignment.CenterStart)
                        .padding(start = 12.dp)
                        .size(48.dp)
                        .background(Color.Black.copy(alpha = 0.45f), CircleShape)
                ) {
                    Icon(
                        Icons.Default.KeyboardArrowLeft,
                        contentDescription = "Previous photo",
                        tint = Color.White,
                        modifier = Modifier.size(34.dp)
                    )
                }
            }

            // Right arrow: works even after zoom in.
            if (images.size > 1 && pagerState.currentPage < images.lastIndex) {
                IconButton(
                    onClick = {
                        scope.launch {
                            scale = 1f
                            offsetX = 0f
                            offsetY = 0f
                            pagerState.animateScrollToPage(pagerState.currentPage + 1)
                        }
                    },
                    modifier = Modifier
                        .align(Alignment.CenterEnd)
                        .padding(end = 12.dp)
                        .size(48.dp)
                        .background(Color.Black.copy(alpha = 0.45f), CircleShape)
                ) {
                    Icon(
                        Icons.Default.KeyboardArrowRight,
                        contentDescription = "Next photo",
                        tint = Color.White,
                        modifier = Modifier.size(34.dp)
                    )
                }
            }

            // Dots indicator
            if (images.size > 1) {
                Row(
                    modifier = Modifier
                        .align(Alignment.BottomCenter)
                        .padding(bottom = 28.dp),
                    horizontalArrangement = Arrangement.spacedBy(7.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    repeat(images.size) { index ->
                        Box(
                            modifier = Modifier
                                .size(if (pagerState.currentPage == index) 10.dp else 7.dp)
                                .clip(CircleShape)
                                .background(
                                    if (pagerState.currentPage == index)
                                        Color.White
                                    else
                                        Color.White.copy(alpha = 0.45f)
                                )
                        )
                    }
                }
            }
        }
    }
}

// ═══════════════════════════════════════════════════════════════════════════
// WHATSAPP ICON  (hand-drawn with Canvas — no external dep)
// ═══════════════════════════════════════════════════════════════════════════
@Composable
fun WhatsAppIcon() {
    Canvas(modifier = Modifier.size(20.dp)) {
        val white  = Color.White
        val stroke = Stroke(width = 2.4.dp.toPx(), cap = StrokeCap.Round)

        drawCircle(
            color = white,
            radius = size.minDimension * 0.38f,
            center = Offset(size.width * 0.52f, size.height * 0.48f),
            style = stroke
        )

        drawLine(
            color = white,
            start = Offset(size.width * 0.30f, size.height * 0.72f),
            end = Offset(size.width * 0.20f, size.height * 0.90f),
            strokeWidth = 2.4.dp.toPx(),
            cap = StrokeCap.Round
        )

        drawLine(
            color = white,
            start = Offset(size.width * 0.20f, size.height * 0.90f),
            end = Offset(size.width * 0.40f, size.height * 0.80f),
            strokeWidth = 2.4.dp.toPx(),
            cap = StrokeCap.Round
        )

        drawLine(
            color = white,
            start = Offset(size.width * 0.40f, size.height * 0.37f),
            end = Offset(size.width * 0.52f, size.height * 0.58f),
            strokeWidth = 3.0.dp.toPx(),
            cap = StrokeCap.Round
        )

        drawLine(
            color = white,
            start = Offset(size.width * 0.52f, size.height * 0.58f),
            end = Offset(size.width * 0.67f, size.height * 0.48f),
            strokeWidth = 3.0.dp.toPx(),
            cap = StrokeCap.Round
        )
    }
}



