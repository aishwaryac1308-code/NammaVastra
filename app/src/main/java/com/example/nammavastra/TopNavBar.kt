package com.example.nammavastra

import android.graphics.BitmapFactory
import android.util.Base64
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.google.firebase.auth.FirebaseAuth

@Composable
fun TopNavBar(
    current: String,
    onHome: () -> Unit,
    onTrends: () -> Unit,
    onGallery: () -> Unit,
    onCalculator: () -> Unit,
    onStory: () -> Unit,
    onWeaver: () -> Unit
) {
    val user = FirebaseAuth.getInstance().currentUser
    val profileImage = UserSession.profileImage

    val initial = when {
        UserSession.weaverName.isNotBlank() -> UserSession.weaverName.take(1)
        user != null -> "A"
        else -> ""
    }

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .background(Color.White)
            .horizontalScroll(rememberScrollState())
            .padding(horizontal = 12.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Surface(
            modifier = Modifier.size(42.dp),
            shape = CircleShape,
            color = Color(0xFF990000)
        ) {
            Box(contentAlignment = Alignment.Center) {
                Text("NV", color = Color.White, fontSize = 15.sp)
            }
        }

        Spacer(Modifier.width(8.dp))

        Text("Namma Vastra", color = Color(0xFF990000), fontSize = 20.sp)

        Spacer(Modifier.width(16.dp))

        NavItem("Home", current == "home", onHome)
        NavItem("Trends", current == "trend", onTrends)
        NavItem("Gallery", current == "gallery", onGallery)
        NavItem("Calculator", current == "material", onCalculator)
        NavItem("Our Story", current == "story", onStory)

        Spacer(Modifier.width(8.dp))

        if (profileImage.isNotBlank()) {
            val imageBytes = Base64.decode(profileImage, Base64.DEFAULT)
            val bitmap = BitmapFactory.decodeByteArray(imageBytes, 0, imageBytes.size)

            Button(
                onClick = onWeaver,
                colors = ButtonDefaults.buttonColors(containerColor = Color.Transparent),
                shape = CircleShape,
                modifier = Modifier.size(44.dp),
                contentPadding = PaddingValues(0.dp)
            ) {
                if (bitmap != null) {
                    Image(
                        bitmap = bitmap.asImageBitmap(),
                        contentDescription = "Profile Photo",
                        modifier = Modifier
                            .fillMaxSize()
                            .clip(CircleShape),
                        contentScale = ContentScale.Crop
                    )
                }
            }
        } else if (initial.isNotBlank()) {
            Button(
                onClick = onWeaver,
                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF7B1FA2)),
                shape = CircleShape,
                modifier = Modifier.size(44.dp),
                contentPadding = PaddingValues(0.dp)
            ) {
                Text(initial.uppercase(), fontSize = 18.sp)
            }
        } else {
            Button(
                onClick = onWeaver,
                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF990000)),
                shape = RoundedCornerShape(30.dp)
            ) {
                Text("Join as Weaver", fontSize = 12.sp)
            }
        }
    }
}

@Composable
fun NavItem(text: String, selected: Boolean, onClick: () -> Unit) {
    TextButton(onClick = onClick) {
        Text(
            text = text,
            color = if (selected) Color(0xFF990000) else Color.Gray,
            fontSize = 13.sp
        )
    }
}