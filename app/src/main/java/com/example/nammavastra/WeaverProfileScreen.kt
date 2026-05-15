package com.example.nammavastra

import android.graphics.Bitmap
import android.graphics.BitmapFactory
import java.io.ByteArrayOutputStream
import kotlin.math.min
import android.util.Base64
import android.content.Intent
import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.*
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.foundation.text.KeyboardOptions
import com.google.android.gms.auth.api.signin.GoogleSignIn
import com.google.android.gms.auth.api.signin.GoogleSignInOptions
import com.google.android.gms.common.api.ApiException
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.GoogleAuthProvider
import com.google.firebase.firestore.FirebaseFirestore

// ─── Colours ─────────────────────────────────────────────────────────────────
private val Maroon     = Color(0xFF8B0000)
private val MaroonDark = Color(0xFF3B0000)
private val Gold       = Color(0xFFD4A017)
private val Cream      = Color(0xFFFFFBF2)
private val CardWhite  = Color(0xFFFFFFFF)
private val TextGray   = Color(0xFF6B7280)
private val GreenWA    = Color(0xFF25D366)

// ─── Saree photo validation: reject very-wide landscape (ratio > 1.8) ────────
private fun isSareePhotoAcceptable(bitmap: Bitmap): Boolean =
    (bitmap.width.toFloat() / bitmap.height.toFloat()) <= 1.8f

// Compress saree images before saving to Firestore.
// Without this, 2-3 camera photos can cross Firestore document size limit and the post will not save.
private fun bitmapToSmallBase64(bitmap: Bitmap, maxSide: Int = 850, quality: Int = 65): String {
    val width = bitmap.width
    val height = bitmap.height

    val scale = min(1f, maxSide.toFloat() / maxOf(width, height).toFloat())
    val finalBitmap = if (scale < 1f) {
        Bitmap.createScaledBitmap(
            bitmap,
            (width * scale).toInt().coerceAtLeast(1),
            (height * scale).toInt().coerceAtLeast(1),
            true
        )
    } else bitmap

    val output = ByteArrayOutputStream()
    finalBitmap.compress(Bitmap.CompressFormat.JPEG, quality, output)
    return Base64.encodeToString(output.toByteArray(), Base64.NO_WRAP)
}

// ─── Data model ──────────────────────────────────────────────────────────────
data class SareePost(
    val id          : String       = "",
    val productId   : String       = "",   // unique product code shown to weaver and buyer
    val ownerEmail  : String       = "",
    val name        : String       = "",
    val price       : String       = "",
    val material    : String       = "",
    val color       : String       = "",   // saree colour for search
    val offer       : String       = "",
    val whatsapp    : String       = "",
    val images      : List<String> = emptyList(),   // up to 3 base64
    val imageBase64 : String       = "",             // first image, gallery compat
    val isSoldOut   : Boolean      = false
)

// ═════════════════════════════════════════════════════════════════════════════
// ROOT SCREEN
// ═════════════════════════════════════════════════════════════════════════════
@Composable
fun WeaverProfileScreen(onBack: () -> Unit) {
    val auth      = FirebaseAuth.getInstance()
    val firestore = FirebaseFirestore.getInstance()
    val context   = LocalContext.current

    var page            by remember { mutableStateOf("main") }
    var userEmail       by remember { mutableStateOf(auth.currentUser?.email ?: "") }
    var userName        by remember { mutableStateOf(auth.currentUser?.displayName ?: "") }
    var location        by remember { mutableStateOf("") }
    var phone           by remember { mutableStateOf("") }
    var bio             by remember { mutableStateOf("") }
    var email           by remember { mutableStateOf("") }
    var password        by remember { mutableStateOf("") }
    var fullName        by remember { mutableStateOf("") }
    var confirmPassword by remember { mutableStateOf("") }
    var agreeTerms      by remember { mutableStateOf(false) }
    var status          by remember { mutableStateOf("") }
    var isLoggedIn      by remember { mutableStateOf(auth.currentUser != null) }

    val imagePicker = rememberLauncherForActivityResult(ActivityResultContracts.GetContent()) { uri ->
        uri?.let {
            val bytes = context.contentResolver.openInputStream(it)?.readBytes()
            if (bytes != null) UserSession.profileImage = Base64.encodeToString(bytes, Base64.DEFAULT)
        }
    }

    fun loadProfile() {
        if (userEmail.isBlank()) return
        firestore.collection("weaverProfiles").document(userEmail).get()
            .addOnSuccessListener { doc ->
                userName                 = doc.getString("name")         ?: userName
                location                 = doc.getString("location")     ?: ""
                phone                    = doc.getString("phone")        ?: ""
                bio                      = doc.getString("bio")          ?: ""
                UserSession.weaverName   = userName
                UserSession.profileImage = doc.getString("profileImage") ?: ""
            }
    }

    fun saveProfile() {
        val cleanPhone = phone.filter(Char::isDigit)
        when {
            userEmail.isBlank()       -> { status = "User email not found"; return }
            userName.trim().isBlank() -> { status = "Please enter display name"; return }
            location.trim().isBlank() -> { status = "Please enter location"; return }
            cleanPhone.isBlank()      -> { status = "Please enter phone number"; return }
            bio.trim().isBlank()      -> { status = "Please enter artisan bio"; return }
        }
        firestore.collection("weaverProfiles").document(userEmail)
            .set(hashMapOf(
                "email"        to userEmail,
                "name"         to userName.trim(),
                "location"     to location.trim(),
                "phone"        to cleanPhone,
                "bio"          to bio.trim(),
                "profileImage" to UserSession.profileImage
            ))
            .addOnSuccessListener { UserSession.weaverName = userName.trim(); status = "Profile saved ✓" }
            .addOnFailureListener { status = it.message ?: "Save failed" }
    }

    LaunchedEffect(isLoggedIn) { if (isLoggedIn) { page = "profile"; loadProfile() } }

    val googleLauncher = rememberLauncherForActivityResult(ActivityResultContracts.StartActivityForResult()) { result ->
        val task = GoogleSignIn.getSignedInAccountFromIntent(result.data)
        try {
            val account    = task.getResult(ApiException::class.java)
            val credential = GoogleAuthProvider.getCredential(account.idToken, null)
            auth.signInWithCredential(credential)
                .addOnSuccessListener {
                    userEmail  = auth.currentUser?.email ?: ""
                    userName   = auth.currentUser?.displayName ?: "Weaver"
                    isLoggedIn = true; status = "Google login successful"; loadProfile()
                }
                .addOnFailureListener { status = it.message ?: "Google login failed" }
        } catch (e: Exception) { status = "Google login cancelled" }
    }

    fun startGoogleLogin() {
        val gso = GoogleSignInOptions.Builder(GoogleSignInOptions.DEFAULT_SIGN_IN)
            .requestIdToken(context.getString(R.string.default_web_client_id))
            .requestEmail().requestProfile().build()
        val client = GoogleSignIn.getClient(context, gso)
        client.signOut().addOnCompleteListener { googleLauncher.launch(client.signInIntent) }
    }

    when {
        !isLoggedIn && page == "main"     -> JoinMainCard(
            onGoogleClick = { startGoogleLogin() },
            onEmailClick  = { page = "signin";   status = "" },
            onRegisterClick = { page = "register"; status = "" },
            onBack = onBack, status = status
        )
        !isLoggedIn && page == "signin"   -> SignInCard(
            email = email, password = password, status = status,
            onEmailChange    = { email    = it },
            onPasswordChange = { password = it },
            onGoogleClick    = { startGoogleLogin() },
            onForgotPassword = {
                if (email.isBlank()) status = "Enter your email first"
                else auth.sendPasswordResetEmail(email.trim())
                    .addOnSuccessListener { status = "Reset email sent — check Inbox or Spam." }
                    .addOnFailureListener { status = it.message ?: "Failed to send reset email" }
            },
            onSignIn = {
                if (email.isBlank() || password.isBlank()) status = "Enter email and password"
                else auth.signInWithEmailAndPassword(email.trim(), password)
                    .addOnSuccessListener {
                        userEmail  = auth.currentUser?.email ?: ""
                        userName   = userEmail.substringBefore("@")
                        isLoggedIn = true; page = "profile"; loadProfile()
                    }
                    .addOnFailureListener { status = it.message ?: "Login failed" }
            },
            onRegisterClick = { page = "register"; status = "" },
            onBack          = { page = "main";     status = "" }
        )
        !isLoggedIn && page == "register" -> RegisterCard(
            fullName = fullName, email = email, phone = phone,
            password = password, confirmPassword = confirmPassword,
            agreeTerms = agreeTerms, status = status,
            onFullNameChange        = { fullName        = it },
            onEmailChange           = { email           = it },
            onPhoneChange           = { phone           = it.filter(Char::isDigit).take(10) },
            onPasswordChange        = { password        = it },
            onConfirmPasswordChange = { confirmPassword  = it },
            onAgreeChange           = { agreeTerms      = it },
            onRegister = {
                when {
                    fullName.isBlank()          -> status = "Enter full name"
                    email.isBlank()             -> status = "Enter email"
                    phone.length != 10          -> status = "Enter 10-digit phone number"
                    password.length < 6         -> status = "Password must be ≥ 6 characters"
                    password != confirmPassword -> status = "Passwords do not match"
                    !agreeTerms                 -> status = "Please agree to terms"
                    else -> firestore.collection("weaverProfiles")
                        .whereEqualTo("phone", phone).get()
                        .addOnSuccessListener { res ->
                            if (!res.isEmpty) status = "Phone number already registered"
                            else auth.createUserWithEmailAndPassword(email.trim(), password)
                                .addOnSuccessListener {
                                    userEmail = auth.currentUser?.email ?: ""
                                    userName  = fullName; location = ""; bio = ""
                                    isLoggedIn = true; page = "profile"
                                    UserSession.weaverName = userName
                                    status = "Account created. Please complete your profile."
                                }
                                .addOnFailureListener { status = it.message ?: "Registration failed" }
                        }
                        .addOnFailureListener { status = it.message ?: "Phone check failed" }
                }
            },
            onSignInClick = { page = "signin"; status = "" },
            onBack        = { page = "main";   status = "" }
        )
        else -> ProfilePage(
            userName = userName, userEmail = userEmail,
            location = location, phone = phone, bio = bio,
            profileImage = UserSession.profileImage, status = status,
            onNameChange     = { userName = it },
            onLocationChange = { location = it },
            onPhoneChange    = { phone    = it.filter(Char::isDigit).take(10) },
            onBioChange      = { bio      = it },
            onPickImage      = { imagePicker.launch("image/*") },
            onRemoveImage    = { UserSession.profileImage = ""; status = "Photo removed. Click Save." },
            onSave           = { saveProfile() },
            onSignOut        = {
                auth.signOut()
                UserSession.weaverName = ""; UserSession.profileImage = ""
                userEmail = ""; userName = ""; email = ""; password = ""
                fullName = ""; confirmPassword = ""; phone = ""
                location = ""; bio = ""; isLoggedIn = false; page = "main"; status = ""
            },
            onBack = onBack
        )
    }
}

// ═════════════════════════════════════════════════════════════════════════════
// JOIN / MAIN CARD
// ═════════════════════════════════════════════════════════════════════════════
@Composable
fun JoinMainCard(
    onGoogleClick: () -> Unit, onEmailClick: () -> Unit,
    onRegisterClick: () -> Unit, onBack: () -> Unit, status: String
) {
    Box(modifier = Modifier.fillMaxSize()
        .background(Brush.verticalGradient(listOf(Maroon, MaroonDark)))) {
        Column(
            modifier = Modifier.fillMaxSize().padding(28.dp),
            verticalArrangement = Arrangement.Center,
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text("🧵", fontSize = 56.sp)
            Spacer(Modifier.height(8.dp))
            Text("NammaVastra", fontSize = 32.sp, fontWeight = FontWeight.Bold, color = Gold)
            Text("Weaver Portal", fontSize = 16.sp, color = Color.White.copy(alpha = 0.7f))
            Spacer(Modifier.height(36.dp))
            Card(modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(28.dp),
                colors = CardDefaults.cardColors(containerColor = CardWhite),
                elevation = CardDefaults.cardElevation(12.dp)) {
                Column(modifier = Modifier.padding(28.dp)) {
                    Text("Join as Weaver", fontSize = 24.sp, fontWeight = FontWeight.Bold, color = Maroon)
                    Text("Sell your sarees directly to buyers.", color = TextGray, fontSize = 14.sp)
                    Spacer(Modifier.height(24.dp))
                    Button(onClick = onGoogleClick,
                        modifier = Modifier.fillMaxWidth().height(52.dp),
                        shape = RoundedCornerShape(14.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF1A73E8))
                    ) { Text("G   Continue with Google", fontWeight = FontWeight.SemiBold) }
                    Spacer(Modifier.height(14.dp))
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Divider(modifier = Modifier.weight(1f))
                        Text("  or  ", color = TextGray, fontSize = 13.sp)
                        Divider(modifier = Modifier.weight(1f))
                    }
                    Spacer(Modifier.height(14.dp))
                    OutlinedButton(onClick = onEmailClick,
                        modifier = Modifier.fillMaxWidth().height(52.dp),
                        shape = RoundedCornerShape(14.dp)
                    ) { Text("Sign in with Email", fontWeight = FontWeight.SemiBold) }
                    Spacer(Modifier.height(18.dp))
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.Center) {
                        Text("New here? ", color = TextGray)
                        Text("Create account", color = Maroon, fontWeight = FontWeight.Bold,
                            modifier = Modifier.clickable { onRegisterClick() })
                    }
                    if (status.isNotBlank()) {
                        Spacer(Modifier.height(10.dp))
                        Text(status, color = Color.Red, fontSize = 13.sp)
                    }
                }
            }
            Spacer(Modifier.height(18.dp))
            TextButton(onClick = onBack) { Text("← Back", color = Color.White.copy(alpha = 0.7f)) }
        }
    }
}

// ═════════════════════════════════════════════════════════════════════════════
// SIGN IN CARD
// ═════════════════════════════════════════════════════════════════════════════
@Composable
fun SignInCard(
    email: String, password: String, status: String,
    onEmailChange: (String) -> Unit, onPasswordChange: (String) -> Unit,
    onGoogleClick: () -> Unit, onForgotPassword: () -> Unit,
    onSignIn: () -> Unit, onRegisterClick: () -> Unit, onBack: () -> Unit
) {
    Box(modifier = Modifier.fillMaxSize()
        .background(Brush.verticalGradient(listOf(Maroon, MaroonDark)))) {
        LazyColumn(modifier = Modifier.fillMaxSize().padding(24.dp),
            verticalArrangement = Arrangement.Center,
            horizontalAlignment = Alignment.CenterHorizontally) {
            item {
                Text("🧵", fontSize = 48.sp)
                Text("Welcome Back", fontSize = 28.sp, fontWeight = FontWeight.Bold, color = Gold)
                Text("Sign in to your weaver account", color = Color.White.copy(.6f), fontSize = 14.sp)
                Spacer(Modifier.height(28.dp))
                Card(modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(28.dp),
                    colors = CardDefaults.cardColors(containerColor = CardWhite),
                    elevation = CardDefaults.cardElevation(12.dp)) {
                    Column(modifier = Modifier.padding(28.dp)) {
                        OutlinedTextField(value = email, onValueChange = onEmailChange,
                            label = { Text("Email Address") }, singleLine = true,
                            modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(14.dp))
                        Spacer(Modifier.height(14.dp))
                        OutlinedTextField(value = password, onValueChange = onPasswordChange,
                            label = { Text("Password") },
                            visualTransformation = PasswordVisualTransformation(),
                            singleLine = true, modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(14.dp))
                        Spacer(Modifier.height(8.dp))
                        Text("Forgot Password?", color = Maroon, fontSize = 13.sp,
                            fontWeight = FontWeight.SemiBold,
                            modifier = Modifier.clickable { onForgotPassword() })
                        Spacer(Modifier.height(22.dp))
                        Button(onClick = onSignIn,
                            modifier = Modifier.fillMaxWidth().height(56.dp),
                            shape = RoundedCornerShape(50.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = Maroon)
                        ) { Text("Log In", fontSize = 18.sp, fontWeight = FontWeight.Bold) }
                        if (status.isNotBlank()) {
                            Spacer(Modifier.height(14.dp))
                            Text(status, color = Color.Red, fontSize = 13.sp)
                        }
                        Spacer(Modifier.height(20.dp))
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.Center) {
                            Text("New user? ", color = TextGray)
                            Text("Register", color = Maroon, fontWeight = FontWeight.Bold,
                                modifier = Modifier.clickable { onRegisterClick() })
                        }
                    }
                }
                Spacer(Modifier.height(16.dp))
                TextButton(onClick = onBack) { Text("← Back", color = Color.White.copy(.7f)) }
            }
        }
    }
}

// ═════════════════════════════════════════════════════════════════════════════
// REGISTER CARD
// ═════════════════════════════════════════════════════════════════════════════
@Composable
fun RegisterCard(
    fullName: String, email: String, phone: String,
    password: String, confirmPassword: String,
    agreeTerms: Boolean, status: String,
    onFullNameChange: (String) -> Unit, onEmailChange: (String) -> Unit,
    onPhoneChange: (String) -> Unit, onPasswordChange: (String) -> Unit,
    onConfirmPasswordChange: (String) -> Unit, onAgreeChange: (Boolean) -> Unit,
    onRegister: () -> Unit, onSignInClick: () -> Unit, onBack: () -> Unit
) {
    Box(modifier = Modifier.fillMaxSize()
        .background(Brush.verticalGradient(listOf(Maroon, MaroonDark)))) {
        LazyColumn(modifier = Modifier.fillMaxSize().padding(24.dp)) {
            item {
                Spacer(Modifier.height(32.dp))
                Text("🧵", fontSize = 48.sp)
                Text("Create Account", fontSize = 28.sp, fontWeight = FontWeight.Bold, color = Gold)
                Text("Join the weaver community", color = Color.White.copy(.6f), fontSize = 14.sp)
                Spacer(Modifier.height(22.dp))
                Card(modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(28.dp),
                    colors = CardDefaults.cardColors(containerColor = CardWhite),
                    elevation = CardDefaults.cardElevation(12.dp)) {
                    Column(modifier = Modifier.padding(28.dp)) {
                        OutlinedTextField(value = fullName, onValueChange = onFullNameChange,
                            label = { Text("Full Name") }, singleLine = true,
                            modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(14.dp))
                        Spacer(Modifier.height(12.dp))
                        OutlinedTextField(value = email, onValueChange = onEmailChange,
                            label = { Text("Email Address") }, singleLine = true,
                            modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(14.dp))
                        Spacer(Modifier.height(12.dp))
                        OutlinedTextField(value = phone,
                            onValueChange = { onPhoneChange(it.filter(Char::isDigit).take(10)) },
                            label = { Text("Phone Number (10 digits)") }, singleLine = true,
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(14.dp))
                        Spacer(Modifier.height(12.dp))
                        OutlinedTextField(value = password, onValueChange = onPasswordChange,
                            label = { Text("Password") },
                            visualTransformation = PasswordVisualTransformation(),
                            singleLine = true, modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(14.dp))
                        Spacer(Modifier.height(12.dp))
                        OutlinedTextField(value = confirmPassword, onValueChange = onConfirmPasswordChange,
                            label = { Text("Confirm Password") },
                            visualTransformation = PasswordVisualTransformation(),
                            singleLine = true, modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(14.dp))
                        Spacer(Modifier.height(10.dp))
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Checkbox(checked = agreeTerms, onCheckedChange = onAgreeChange,
                                colors = CheckboxDefaults.colors(checkedColor = Maroon))
                            Text("I agree to the Terms & Conditions", fontSize = 13.sp)
                        }
                        Spacer(Modifier.height(18.dp))
                        Button(onClick = onRegister,
                            modifier = Modifier.fillMaxWidth().height(56.dp),
                            shape = RoundedCornerShape(50.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = Maroon)
                        ) { Text("Register", fontSize = 18.sp, fontWeight = FontWeight.Bold) }
                        if (status.isNotBlank()) {
                            Spacer(Modifier.height(10.dp))
                            Text(status, color = Color.Red, fontSize = 13.sp)
                        }
                        Spacer(Modifier.height(18.dp))
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.Center) {
                            Text("Already have an account? ", color = TextGray)
                            Text("Sign In", color = Maroon, fontWeight = FontWeight.Bold,
                                modifier = Modifier.clickable { onSignInClick() })
                        }
                    }
                }
                Spacer(Modifier.height(16.dp))
                TextButton(onClick = onBack) { Text("← Back", color = Color.White.copy(.7f)) }
                Spacer(Modifier.height(32.dp))
            }
        }
    }
}

// ═════════════════════════════════════════════════════════════════════════════
// PROFILE PAGE
// ═════════════════════════════════════════════════════════════════════════════
@Composable
fun ProfilePage(
    userName: String, userEmail: String, location: String,
    phone: String, bio: String, profileImage: String, status: String,
    onNameChange: (String) -> Unit, onLocationChange: (String) -> Unit,
    onPhoneChange: (String) -> Unit, onBioChange: (String) -> Unit,
    onPickImage: () -> Unit, onRemoveImage: () -> Unit,
    onSave: () -> Unit, onSignOut: () -> Unit, onBack: () -> Unit
) {
    val context   = LocalContext.current
    val firestore = FirebaseFirestore.getInstance()

    var editMode       by remember { mutableStateOf(false) }
    var showPostDialog by remember { mutableStateOf(false) }
    var editIndex      by remember { mutableStateOf(-1) }
    var localStatus    by remember { mutableStateOf("") }
    var photoError     by remember { mutableStateOf("") }

    var sareeName     by remember { mutableStateOf("") }
    var sareePrice    by remember { mutableStateOf("") }
    var sareeMaterial by remember { mutableStateOf("") }
    var sareeColor    by remember { mutableStateOf("") }
    var sareeOffer    by remember { mutableStateOf("") }
    var sareeWhatsapp by remember { mutableStateOf(phone) }
    val sareeImages   = remember { mutableStateListOf<String>() }
    val sareeList     = remember { mutableStateListOf<SareePost>() }

    // ── Load sarees ───────────────────────────────────────────────────────
    LaunchedEffect(userEmail) {
        if (userEmail.isBlank()) return@LaunchedEffect
        firestore.collection("sarees").whereEqualTo("ownerEmail", userEmail).get()
            .addOnSuccessListener { snap ->
                sareeList.clear()
                snap.documents.forEach { doc ->
                    @Suppress("UNCHECKED_CAST")
                    val imgsFromList = (doc.get("images") as? List<String>) ?: emptyList()
                    val firstImage = doc.getString("imageBase64") ?: ""
                    val imgs = if (imgsFromList.isNotEmpty()) imgsFromList else listOfNotNull(firstImage.takeIf { it.isNotBlank() })
                    sareeList.add(SareePost(
                        id          = doc.id,
                        productId   = doc.getString("productId") ?: "NV-${doc.id.take(6).uppercase()}",
                        ownerEmail  = doc.getString("ownerEmail") ?: userEmail,
                        name        = doc.getString("name")        ?: "",
                        price       = doc.getString("price")       ?: "",
                        material    = doc.getString("material") ?: doc.getString("heritage") ?: "",
                        color       = doc.getString("color")       ?: "",
                        offer       = doc.getString("offer")       ?: "",
                        whatsapp    = doc.getString("whatsapp")    ?: "",
                        images      = imgs,
                        imageBase64 = imgs.firstOrNull() ?: "",
                        isSoldOut   = doc.getBoolean("isSoldOut") ?: false
                    ))
                }
            }
    }

    fun saveSaree(
        saree: SareePost,
        docId: String? = null,
        onSuccess: (SareePost) -> Unit,
        onFailure: (String) -> Unit
    ) {
        val col = firestore.collection("sarees")

        // Create one unique document id first.
        // This helps even when two sarees have the same name.
        val finalDocId = docId?.takeIf { it.isNotBlank() } ?: col.document().id
        val finalProductId = saree.productId.ifBlank {
            "NV-${finalDocId.take(6).uppercase()}"
        }

        val data = hashMapOf(
            "productId"   to finalProductId,
            "ownerEmail"  to userEmail,
            "name"        to saree.name.trim(),
            "price"       to saree.price.trim(),
            "material"    to saree.material.trim(),
            "heritage"    to saree.material.trim(), // kept for old gallery compatibility
            "color"       to saree.color.trim(),
            "offer"       to saree.offer.trim(),
            "whatsapp"    to saree.whatsapp.filter(Char::isDigit),
            "images"      to saree.images,
            "imageBase64" to (saree.images.firstOrNull() ?: ""),
            "isSoldOut"   to saree.isSoldOut
        )

        col.document(finalDocId).set(data)
            .addOnSuccessListener {
                onSuccess(
                    saree.copy(
                        id = finalDocId,
                        productId = finalProductId,
                        ownerEmail = userEmail
                    )
                )
            }
            .addOnFailureListener { e ->
                onFailure(e.message ?: "Post failed. Try smaller photos or check internet.")
            }
    }

    fun deleteSaree(saree: SareePost, index: Int) {
        sareeList.removeAt(index)
        if (saree.id.isNotBlank()) firestore.collection("sarees").document(saree.id).delete()
    }

    fun toggleSold(saree: SareePost, index: Int) {
        val updated = saree.copy(isSoldOut = !saree.isSoldOut)
        sareeList[index] = updated
        if (saree.id.isNotBlank())
            firestore.collection("sarees").document(saree.id).update("isSoldOut", updated.isSoldOut)
    }

    // ── Multi-image picker: allows picking up to 3 at once ────────────────
    // Uses GetMultipleContents which lets user select multiple files at once
    val multiImagePicker = rememberLauncherForActivityResult(
        ActivityResultContracts.GetMultipleContents()
    ) { uris ->
        photoError = ""
        val remaining = 3 - sareeImages.size
        if (remaining <= 0) {
            photoError = "Maximum 3 photos allowed. Remove one first."
            return@rememberLauncherForActivityResult
        }
        var rejectedCount = 0
        val toAdd = uris.take(remaining)  // respect max-3 limit
        toAdd.forEach { uri ->
            val bytes = context.contentResolver.openInputStream(uri)?.readBytes()
            if (bytes == null) { rejectedCount++; return@forEach }
            val bmp = BitmapFactory.decodeByteArray(bytes, 0, bytes.size)
            if (bmp == null) { rejectedCount++; return@forEach }
            if (!isSareePhotoAcceptable(bmp)) { rejectedCount++; return@forEach }
            sareeImages.add(bitmapToSmallBase64(bmp))
        }
        if (uris.size > remaining)
            photoError = "Only $remaining more photo(s) allowed. Extra photos were ignored."
        else if (rejectedCount > 0)
            photoError = "$rejectedCount photo(s) rejected — please upload portrait saree photos only."
    }

    fun openPostDialogForNew() {
        editIndex = -1; sareeName = ""; sareePrice = ""; sareeMaterial = ""; sareeColor = ""
        sareeOffer = ""; sareeWhatsapp = phone.filter(Char::isDigit).take(10)
        sareeImages.clear(); localStatus = ""; photoError = ""
        showPostDialog = true
    }

    fun validatePostFields(): Boolean {
        val cleanWA = sareeWhatsapp.filter(Char::isDigit)
        return when {
            sareeImages.isEmpty()          -> { localStatus = "Please upload at least 1 saree photo"; false }
            sareeName.trim().isBlank()     -> { localStatus = "Please enter saree name";               false }
            sareePrice.trim().isBlank()    -> { localStatus = "Please enter price";                    false }
            !sareePrice.all(Char::isDigit) -> { localStatus = "Price should be numbers only";          false }
            sareeMaterial.trim().isBlank() -> { localStatus = "Please enter material";                 false }
            sareeColor.trim().isBlank()    -> { localStatus = "Please enter saree colour";             false }
            sareeOffer.trim().isBlank()    -> { localStatus = "Please enter offer (type 0 if none)";   false }
            !sareeOffer.all(Char::isDigit) -> { localStatus = "Offer should be numbers only";          false }
            cleanWA.length != 10           -> { localStatus = "WhatsApp number must be 10 digits";     false }
            else -> true
        }
    }

    // ── UI ────────────────────────────────────────────────────────────────
    LazyColumn(
        modifier = Modifier.fillMaxSize().background(Cream).padding(horizontal = 18.dp),
        verticalArrangement = Arrangement.spacedBy(18.dp)
    ) {
        item { Spacer(Modifier.height(8.dp)) }
        item {
            ProfileCard(userName = userName, location = location, phone = phone,
                profileImage = profileImage, onEdit = { editMode = true }, onSignOut = onSignOut)
        }
        item {
            Button(onClick = { openPostDialogForNew() },
                modifier = Modifier.fillMaxWidth().height(54.dp),
                shape = RoundedCornerShape(30.dp),
                colors = ButtonDefaults.buttonColors(containerColor = Maroon),
                elevation = ButtonDefaults.buttonElevation(6.dp)) {
                Icon(Icons.Default.Add, contentDescription = null, tint = Gold)
                Spacer(Modifier.width(8.dp))
                Text("Post New Saree", fontSize = 16.sp, fontWeight = FontWeight.Bold, color = Gold)
            }
        }
        item {
            AnimatedVisibility(visible = editMode) {
                Card(modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(26.dp),
                    colors = CardDefaults.cardColors(containerColor = CardWhite),
                    elevation = CardDefaults.cardElevation(6.dp)) {
                    Column(modifier = Modifier.padding(24.dp)) {
                        Text("Update Profile", fontSize = 22.sp, fontWeight = FontWeight.Bold, color = Maroon)
                        Spacer(Modifier.height(16.dp))
                        OutlinedTextField(value = userName, onValueChange = onNameChange,
                            label = { Text("Display Name") }, modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(14.dp), singleLine = true)
                        Spacer(Modifier.height(12.dp))
                        OutlinedTextField(value = location, onValueChange = onLocationChange,
                            label = { Text("Location") }, modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(14.dp), singleLine = true)
                        Spacer(Modifier.height(12.dp))
                        OutlinedTextField(value = phone,
                            onValueChange = { onPhoneChange(it.filter(Char::isDigit).take(10)) },
                            label = { Text("Phone / WhatsApp") },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(14.dp), singleLine = true)
                        Spacer(Modifier.height(12.dp))
                        OutlinedTextField(value = bio, onValueChange = onBioChange,
                            label = { Text("Artisan Bio") },
                            modifier = Modifier.fillMaxWidth().height(110.dp),
                            shape = RoundedCornerShape(14.dp))
                        Spacer(Modifier.height(14.dp))
                        OutlinedButton(onClick = onPickImage, modifier = Modifier.fillMaxWidth()) {
                            Text(if (profileImage.isBlank()) "Upload Profile Photo" else "Change Profile Photo")
                        }
                        if (profileImage.isNotBlank()) {
                            Spacer(Modifier.height(8.dp))
                            OutlinedButton(onClick = onRemoveImage, modifier = Modifier.fillMaxWidth()) {
                                Text("Remove Photo")
                            }
                        }
                        Spacer(Modifier.height(18.dp))
                        Button(onClick = {
                            val cp = phone.filter(Char::isDigit)
                            when {
                                userName.trim().isBlank() -> localStatus = "Please enter display name"
                                location.trim().isBlank() -> localStatus = "Please enter location"
                                cp.isBlank()              -> localStatus = "Please enter phone number"
                                bio.trim().isBlank()      -> localStatus = "Please enter artisan bio"
                                else -> { localStatus = ""; onSave(); editMode = false }
                            }
                        }, modifier = Modifier.fillMaxWidth().height(52.dp),
                            shape = RoundedCornerShape(30.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = Maroon)
                        ) { Text("Save Profile", fontWeight = FontWeight.Bold) }
                        val shown = if (localStatus.isNotBlank()) localStatus else status
                        if (shown.isNotBlank()) {
                            Spacer(Modifier.height(10.dp))
                            Text(shown, color = if (localStatus.isNotBlank()) Color.Red else TextGray, fontSize = 13.sp)
                        }
                    }
                }
            }
            AnimatedVisibility(visible = !editMode) {
                Card(modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(26.dp),
                    colors = CardDefaults.cardColors(containerColor = CardWhite),
                    elevation = CardDefaults.cardElevation(6.dp)) {
                    Column(modifier = Modifier.padding(22.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Default.Person, contentDescription = null, tint = Gold)
                            Spacer(Modifier.width(8.dp))
                            Text("Artisan Bio", fontSize = 20.sp, fontWeight = FontWeight.Bold, color = Maroon)
                        }
                        Spacer(Modifier.height(8.dp))
                        Text(if (bio.isBlank()) "No bio shared yet." else bio,
                            color = TextGray, fontSize = 15.sp, lineHeight = 22.sp)
                    }
                }
            }
        }
        item {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text("🧵", fontSize = 22.sp); Spacer(Modifier.width(6.dp))
                Text("My Listings", fontSize = 22.sp, fontWeight = FontWeight.Bold, color = Maroon)
                Spacer(Modifier.weight(1f))
                Surface(shape = RoundedCornerShape(20.dp), color = Maroon) {
                    Text("${sareeList.size}", color = Color.White, fontSize = 13.sp,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp))
                }
            }
        }
        if (sareeList.isEmpty()) {
            item {
                Card(modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(20.dp),
                    colors = CardDefaults.cardColors(containerColor = CardWhite)) {
                    Box(modifier = Modifier.fillMaxWidth().padding(32.dp),
                        contentAlignment = Alignment.Center) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Text("🪡", fontSize = 40.sp); Spacer(Modifier.height(8.dp))
                            Text("No sarees posted yet", color = TextGray, fontSize = 15.sp)
                            Text("Tap + Post New Saree to get started", color = TextGray, fontSize = 13.sp)
                        }
                    }
                }
            }
        } else {
            itemsIndexed(sareeList) { index, saree ->
                WeaverListingCard(saree = saree, isWeaverView = true,
                    onEdit = {
                        editIndex = index; sareeName = saree.name; sareePrice = saree.price
                        sareeMaterial = saree.material; sareeColor = saree.color; sareeOffer = saree.offer
                        sareeWhatsapp = saree.whatsapp
                        sareeImages.clear(); sareeImages.addAll(saree.images)
                        localStatus = ""; photoError = ""; showPostDialog = true
                    },
                    onDelete     = { deleteSaree(saree, index) },
                    onSoldToggle = { toggleSold(saree, index) }
                )
            }
        }
        item {
            Spacer(Modifier.height(8.dp))
            OutlinedButton(onClick = onBack, modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(30.dp)) { Text("← Back") }
            Spacer(Modifier.height(32.dp))
        }
    }

    // ── Post / Edit Dialog ────────────────────────────────────────────────
    if (showPostDialog) {
        AlertDialog(
            onDismissRequest = { showPostDialog = false },
            containerColor = Cream, shape = RoundedCornerShape(28.dp),
            title = {
                Text(if (editIndex >= 0) "✏️ Edit Saree" else "🧵 Post New Saree",
                    fontWeight = FontWeight.Bold, color = Maroon)
            },
            text = {
                LazyColumn(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    item {
                        // ── Photo header + counter ─────────────────────
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text("Saree Photos", fontWeight = FontWeight.SemiBold,
                                color = Maroon, fontSize = 15.sp)
                            Spacer(Modifier.width(8.dp))
                            Surface(shape = RoundedCornerShape(20.dp),
                                color = if (sareeImages.size < 3) Maroon else TextGray) {
                                Text("${sareeImages.size}/3", color = Color.White,
                                    fontSize = 12.sp, fontWeight = FontWeight.Bold,
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp))
                            }
                        }
                        Spacer(Modifier.height(4.dp))
                        Text("Select up to ${3 - sareeImages.size} more photo(s). Photos are compressed before saving.",
                            fontSize = 11.sp, color = TextGray)
                        Spacer(Modifier.height(8.dp))

                        // ── Pick button (multi-select, hidden when full) ──
                        if (sareeImages.size < 3) {
                            Button(onClick = { multiImagePicker.launch("image/*") },
                                modifier = Modifier.fillMaxWidth(),
                                shape = RoundedCornerShape(14.dp),
                                colors = ButtonDefaults.buttonColors(containerColor = Maroon)) {
                                Icon(Icons.Default.AddCircle, contentDescription = null, tint = Gold)
                                Spacer(Modifier.width(6.dp))
                                Text("Select Saree Photos (${3 - sareeImages.size} remaining)",
                                    color = Gold, fontWeight = FontWeight.SemiBold)
                            }
                        }

                        // ── Error card ────────────────────────────────────
                        if (photoError.isNotBlank()) {
                            Spacer(Modifier.height(6.dp))
                            Card(modifier = Modifier.fillMaxWidth(),
                                shape = RoundedCornerShape(10.dp),
                                colors = CardDefaults.cardColors(containerColor = Color(0xFFFFEBEE))) {
                                Row(modifier = Modifier.padding(10.dp),
                                    verticalAlignment = Alignment.CenterVertically) {
                                    Icon(Icons.Default.Warning, contentDescription = null,
                                        tint = Color.Red, modifier = Modifier.size(18.dp))
                                    Spacer(Modifier.width(8.dp))
                                    Text(photoError, color = Color.Red, fontSize = 12.sp, lineHeight = 17.sp)
                                }
                            }
                        }

                        // ── Thumbnail row ────────────────────────────────
                        if (sareeImages.isNotEmpty()) {
                            Spacer(Modifier.height(8.dp))
                            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                itemsIndexed(sareeImages) { idx, b64 ->
                                    val bytes = Base64.decode(b64, Base64.DEFAULT)
                                    val bmp   = BitmapFactory.decodeByteArray(bytes, 0, bytes.size)
                                    bmp?.let {
                                        Box(contentAlignment = Alignment.TopEnd) {
                                            Image(bitmap = it.asImageBitmap(),
                                                contentDescription = "Photo ${idx + 1}",
                                                modifier = Modifier.size(100.dp)
                                                    .clip(RoundedCornerShape(14.dp))
                                                    .background(Color.White),
                                                contentScale = ContentScale.Fit)
                                            IconButton(onClick = { sareeImages.removeAt(idx) },
                                                modifier = Modifier.size(26.dp)
                                                    .background(Color.Red, CircleShape)) {
                                                Icon(Icons.Default.Close, contentDescription = "Remove",
                                                    tint = Color.White, modifier = Modifier.size(15.dp))
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                    item {
                        OutlinedTextField(value = sareeName, onValueChange = { sareeName = it },
                            label = { Text("Saree Name") }, modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(14.dp), singleLine = true)
                        Spacer(Modifier.height(6.dp))
                        OutlinedTextField(value = sareePrice,
                            onValueChange = { sareePrice = it.filter(Char::isDigit) },
                            label = { Text("Price (₹)") },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(14.dp), singleLine = true)
                        Spacer(Modifier.height(6.dp))
                        OutlinedTextField(value = sareeMaterial, onValueChange = { sareeMaterial = it },
                            label = { Text("Material / Heritage") }, modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(14.dp), singleLine = true)
                        Spacer(Modifier.height(6.dp))
                        OutlinedTextField(value = sareeColor, onValueChange = { sareeColor = it },
                            label = { Text("Saree Colour (Red, Blue, Green...)") }, modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(14.dp), singleLine = true)
                        Spacer(Modifier.height(6.dp))
                        OutlinedTextField(value = sareeOffer,
                            onValueChange = { sareeOffer = it.filter(Char::isDigit).take(2) },
                            label = { Text("Offer % (type 0 if no offer)") },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(14.dp), singleLine = true)
                        Spacer(Modifier.height(6.dp))
                        OutlinedTextField(value = sareeWhatsapp,
                            onValueChange = { sareeWhatsapp = it.filter(Char::isDigit).take(10) },
                            label = { Text("WhatsApp Number") },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(14.dp), singleLine = true)
                        if (localStatus.isNotBlank()) {
                            Spacer(Modifier.height(8.dp))
                            Text(localStatus, color = Color.Red, fontSize = 13.sp)
                        }
                    }
                }
            },
            confirmButton = {
                Button(onClick = {
                    if (!validatePostFields()) return@Button
                    val newSaree = SareePost(
                        ownerEmail  = userEmail,
                        name        = sareeName.trim(), price    = sareePrice.trim(),
                        material    = sareeMaterial.trim(), color = sareeColor.trim(), offer = sareeOffer.trim(),
                        whatsapp    = sareeWhatsapp.filter(Char::isDigit),
                        images      = sareeImages.toList(),
                        imageBase64 = sareeImages.firstOrNull() ?: ""
                    )
                    if (editIndex >= 0) {
                        val old = sareeList[editIndex]
                        val upd = newSaree.copy(
                            id = old.id,
                            productId = old.productId,
                            isSoldOut = old.isSoldOut
                        )
                        localStatus = "Saving..."
                        saveSaree(
                            saree = upd,
                            docId = old.id,
                            onSuccess = { saved ->
                                sareeList[editIndex] = saved
                                showPostDialog = false
                                editIndex = -1
                                localStatus = ""
                            },
                            onFailure = { msg -> localStatus = msg }
                        )
                    } else {
                        localStatus = "Saving..."
                        saveSaree(
                            saree = newSaree,
                            onSuccess = { saved ->
                                sareeList.add(saved)
                                showPostDialog = false
                                editIndex = -1
                                localStatus = ""
                            },
                            onFailure = { msg -> localStatus = msg }
                        )
                    }
                }, colors = ButtonDefaults.buttonColors(containerColor = Maroon),
                    shape = RoundedCornerShape(30.dp)) {
                    Text(if (editIndex >= 0) "Update" else "Post", fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { showPostDialog = false; editIndex = -1; localStatus = "" }) {
                    Text("Cancel", color = TextGray)
                }
            }
        )
    }
}

// ═════════════════════════════════════════════════════════════════════════════
// WEAVER LISTING CARD
// ═════════════════════════════════════════════════════════════════════════════
@Composable
fun WeaverListingCard(
    saree        : SareePost,
    isWeaverView : Boolean       = false,
    onEdit       : (() -> Unit)? = null,
    onDelete     : (() -> Unit)? = null,
    onSoldToggle : (() -> Unit)? = null
) {
    val context = LocalContext.current
    val bitmaps = remember(saree.images) {
        saree.images.mapNotNull { b64 ->
            runCatching {
                val bytes = Base64.decode(b64, Base64.DEFAULT)
                BitmapFactory.decodeByteArray(bytes, 0, bytes.size)
            }.getOrNull()
        }
    }

    val imageListState = rememberLazyListState()
    val currentPhotoIndex by remember {
        derivedStateOf {
            if (bitmaps.isEmpty()) 0
            else imageListState.firstVisibleItemIndex.coerceIn(0, bitmaps.lastIndex)
        }
    }

    Card(modifier = Modifier.fillMaxWidth().shadow(4.dp, RoundedCornerShape(22.dp)),
        shape = RoundedCornerShape(22.dp),
        colors = CardDefaults.cardColors(containerColor = CardWhite)) {
        Column {
            if (bitmaps.isNotEmpty()) {
                Box {
                    if (bitmaps.size == 1) {
                        Image(bitmap = bitmaps[0].asImageBitmap(), contentDescription = "Saree photo",
                            modifier = Modifier.fillMaxWidth().height(240.dp)
                                .clip(RoundedCornerShape(topStart = 22.dp, topEnd = 22.dp))
                                .background(Color.White),
                            contentScale = ContentScale.Fit)
                    } else {
                        Box(
                            modifier = Modifier.fillMaxWidth().height(240.dp)
                                .clip(RoundedCornerShape(topStart = 22.dp, topEnd = 22.dp))
                                .background(Color.White)
                        ) {
                            LazyRow(
                                state = imageListState,
                                modifier = Modifier.fillMaxSize(),
                                contentPadding = PaddingValues(horizontal = 0.dp),
                                horizontalArrangement = Arrangement.spacedBy(0.dp)
                            ) {
                                itemsIndexed(bitmaps) { _, bmp ->
                                    Image(
                                        bitmap = bmp.asImageBitmap(),
                                        contentDescription = "Saree photo",
                                        modifier = Modifier.fillParentMaxWidth().fillMaxHeight()
                                            .background(Color.White),
                                        contentScale = ContentScale.Fit
                                    )
                                }
                            }

                            Row(
                                modifier = Modifier.align(Alignment.BottomCenter)
                                    .padding(bottom = 10.dp),
                                horizontalArrangement = Arrangement.spacedBy(6.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                repeat(bitmaps.size) { dotIndex ->
                                    Box(
                                        modifier = Modifier.size(if (dotIndex == currentPhotoIndex) 9.dp else 7.dp)
                                            .clip(CircleShape)
                                            .background(
                                                if (dotIndex == currentPhotoIndex) Maroon
                                                else Color.LightGray.copy(alpha = 0.85f)
                                            )
                                    )
                                }
                            }
                        }
                    }
                    if (saree.isSoldOut) {
                        Box(modifier = Modifier.matchParentSize()
                            .background(Color.Black.copy(alpha = 0.45f)),
                            contentAlignment = Alignment.Center) {
                            Surface(shape = RoundedCornerShape(8.dp), color = Color.Red) {
                                Text("SOLD OUT", color = Color.White,
                                    fontWeight = FontWeight.Bold, fontSize = 18.sp,
                                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 6.dp))
                            }
                        }
                    }
                    if (saree.offer.isNotBlank() && saree.offer != "0") {
                        Surface(modifier = Modifier.padding(10.dp).align(Alignment.TopStart),
                            shape = RoundedCornerShape(8.dp), color = Gold) {
                            Text("${saree.offer}% OFF", color = Color.White,
                                fontSize = 12.sp, fontWeight = FontWeight.Bold,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp))
                        }
                    }
                }
            }
            Column(modifier = Modifier.padding(16.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(saree.name.ifBlank { "Saree" }, fontSize = 18.sp,
                            fontWeight = FontWeight.Bold, color = Maroon)
                        Text(saree.material.ifBlank { "" }, fontSize = 13.sp, color = TextGray)
                        if (saree.color.isNotBlank()) {
                            Text("Colour: ${saree.color}", fontSize = 12.sp, color = TextGray)
                        }
                        Spacer(Modifier.height(3.dp))
                        Surface(shape = RoundedCornerShape(12.dp), color = Gold.copy(alpha = 0.18f)) {
                            Text(
                                text = "Product ID: ${saree.productId.ifBlank { saree.id.take(6).uppercase() }}",
                                fontSize = 11.sp,
                                color = Maroon,
                                fontWeight = FontWeight.SemiBold,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                            )
                        }
                    }
                    Text("₹${saree.price}", fontSize = 20.sp,
                        fontWeight = FontWeight.Bold, color = Color(0xFF2E7D32))
                }
                Spacer(Modifier.height(14.dp))
                Divider(color = Color(0xFFEEE8D5))
                Spacer(Modifier.height(10.dp))
                Button(onClick = {
                    val num = saree.whatsapp.filter(Char::isDigit)
                    val productCode = saree.productId.ifBlank { saree.id.take(6).uppercase() }
                    val msg = "Hi! I'm interested in your ${saree.name} (Product ID: $productCode) from Namma Vastra."
                    val uri = Uri.parse("https://wa.me/91$num?text=${Uri.encode(msg)}")
                    context.startActivity(Intent(Intent.ACTION_VIEW, uri))
                }, modifier = Modifier.fillMaxWidth().height(46.dp),
                    shape = RoundedCornerShape(30.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = GreenWA)) {
                    Text("💬 Contact on WhatsApp", fontWeight = FontWeight.SemiBold,
                        color = Color.White, fontSize = 14.sp)
                }
                if (isWeaverView) {
                    Spacer(Modifier.height(8.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedButton(onClick = { onEdit?.invoke() },
                            modifier = Modifier.weight(1f), shape = RoundedCornerShape(20.dp)) {
                            Icon(Icons.Default.Edit, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(4.dp)); Text("Edit", fontSize = 13.sp)
                        }
                        OutlinedButton(onClick = { onSoldToggle?.invoke() },
                            modifier = Modifier.weight(1f), shape = RoundedCornerShape(20.dp)) {
                            Text(if (saree.isSoldOut) "Available" else "Sold Out", fontSize = 13.sp,
                                color = if (saree.isSoldOut) Color(0xFF2E7D32) else Color.Red)
                        }
                        IconButton(onClick = { onDelete?.invoke() }) {
                            Icon(Icons.Default.Delete, contentDescription = "Delete", tint = Color.Red)
                        }
                    }
                }
            }
        }
    }
}

// ═════════════════════════════════════════════════════════════════════════════
// PROFILE CARD
// ═════════════════════════════════════════════════════════════════════════════
@Composable
fun ProfileCard(
    userName: String, location: String, phone: String,
    profileImage: String, onEdit: () -> Unit, onSignOut: () -> Unit
) {
    Card(modifier = Modifier.fillMaxWidth().shadow(8.dp, RoundedCornerShape(28.dp)),
        shape = RoundedCornerShape(28.dp),
        colors = CardDefaults.cardColors(containerColor = CardWhite)) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Box(modifier = Modifier.fillMaxWidth().height(118.dp)
                .background(Brush.horizontalGradient(listOf(Maroon, Color(0xFFAD1457))))) {
                Text("🧵 NammaVastra",
                    modifier = Modifier.align(Alignment.TopStart).padding(start = 18.dp, top = 16.dp),
                    color = Gold, fontWeight = FontWeight.Bold, fontSize = 17.sp)
            }
            Box(modifier = Modifier.offset(y = (-36).dp)) {
                Box(modifier = Modifier.size(96.dp)
                    .background(Brush.linearGradient(listOf(Gold, Color(0xFFFFF176))), CircleShape)
                    .padding(4.dp).clip(CircleShape).background(Color.White),
                    contentAlignment = Alignment.Center) {
                    if (profileImage.isNotBlank()) {
                        val bytes = Base64.decode(profileImage, Base64.DEFAULT)
                        val bmp   = BitmapFactory.decodeByteArray(bytes, 0, bytes.size)
                        bmp?.let {
                            Image(bitmap = it.asImageBitmap(), contentDescription = null,
                                modifier = Modifier.fillMaxSize().clip(CircleShape),
                                contentScale = ContentScale.Crop)
                        }
                    } else {
                        Text(userName.ifBlank { "W" }.take(1).uppercase(),
                            color = Maroon, fontSize = 36.sp, fontWeight = FontWeight.Bold)
                    }
                }
            }
            Column(modifier = Modifier.offset(y = (-28).dp).padding(horizontal = 20.dp),
                horizontalAlignment = Alignment.CenterHorizontally) {
                Text(userName.ifBlank { "Weaver" }, fontSize = 22.sp,
                    fontWeight = FontWeight.Bold, color = Maroon)
                Spacer(Modifier.height(4.dp))
                Surface(shape = RoundedCornerShape(20.dp), color = Gold.copy(alpha = 0.15f)) {
                    Text("ACTIVE WEAVER", fontSize = 11.sp, color = Gold, fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 3.dp))
                }
                Spacer(Modifier.height(12.dp))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Default.LocationOn, contentDescription = null, tint = Maroon, modifier = Modifier.size(16.dp))
                    Spacer(Modifier.width(4.dp))
                    Text(if (location.isBlank()) "Location not set" else location, fontSize = 14.sp, color = TextGray)
                }
                Spacer(Modifier.height(4.dp))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Default.Phone, contentDescription = null, tint = Maroon, modifier = Modifier.size(16.dp))
                    Spacer(Modifier.width(4.dp))
                    Text(if (phone.isBlank()) "Phone not set" else phone, fontSize = 14.sp, color = TextGray)
                }
                Spacer(Modifier.height(16.dp))
                Divider(color = Color(0xFFEEE8D5))
                Spacer(Modifier.height(10.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                    TextButton(onClick = onEdit) {
                        Icon(Icons.Default.Edit, contentDescription = null, tint = Maroon, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(4.dp))
                        Text("Edit Profile", color = Maroon, fontWeight = FontWeight.SemiBold)
                    }
                    TextButton(onClick = onSignOut) {
                        Icon(Icons.Default.ExitToApp, contentDescription = null, tint = TextGray, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(4.dp))
                        Text("Sign Out", color = TextGray)
                    }
                }
                Spacer(Modifier.height(6.dp))
            }
        }
    }
}

// Gallery buyer card (no edit/delete)
@Composable
fun GalleryListingCard(saree: SareePost) {
    WeaverListingCard(saree = saree, isWeaverView = false)
}

