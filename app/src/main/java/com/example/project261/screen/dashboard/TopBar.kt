package com.example.project261.screen.dashboard

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.material3.TextField
import androidx.compose.material3.TextFieldDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.colorResource
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import coil.request.ImageRequest
import com.example.project261.R
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.database.FirebaseDatabase

private val Orange   = Color(0xFFFFA500)
private val CardDark = Color(0xFF2A2A2A)

@Composable
fun TopBar(
    searchText: String,
    onSearchChange: (String) -> Unit
) {
    val context = LocalContext.current
    val user    = FirebaseAuth.getInstance().currentUser

    // ── Fetch latest photoUrl and displayName from Firebase DB ──
    var photoUrl    by remember { mutableStateOf(user?.photoUrl?.toString() ?: "") }
    var displayName by remember { mutableStateOf(user?.displayName ?: "") }

    LaunchedEffect(user?.uid) {
        user?.uid?.let { uid ->
            FirebaseDatabase.getInstance().reference
                .child("users").child(uid).get()
                .addOnSuccessListener { snap ->
                    val dbPhoto = snap.child("photoUrl").getValue(String::class.java)
                    val dbName  = snap.child("name").getValue(String::class.java)
                    if (!dbPhoto.isNullOrEmpty()) photoUrl    = dbPhoto
                    if (!dbName.isNullOrEmpty())  displayName = dbName
                }
        }
    }

    Row(
        modifier = Modifier
            .padding(top = 48.dp)
            .padding(horizontal = 16.dp)
            .fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically
    ) {
        // ── Profile Avatar ───────────────────────────────────
        if (photoUrl.isNotEmpty()) {
            // Show uploaded photo
            AsyncImage(
                model = ImageRequest.Builder(context)
                    .data(photoUrl)
                    .crossfade(true)
                    .build(),
                contentDescription = "Profile",
                contentScale = ContentScale.Crop,
                modifier = Modifier
                    .size(45.dp)
                    .clip(CircleShape)
                    .clickable {}
            )
        } else {
            // Show first letter of name as fallback
            val firstLetter = displayName.trim().firstOrNull()?.uppercaseChar()?.toString() ?: "?"
            Box(
                modifier = Modifier
                    .size(45.dp)
                    .clip(CircleShape)
                    .background(Orange)
                    .clickable {},
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text       = firstLetter,
                    color      = Color.White,
                    fontSize   = 18.sp,
                    fontWeight = FontWeight.Bold
                )
            }
        }

        TextField(
            value = searchText,
            onValueChange = onSearchChange,
            label = {
                Text(
                    text       = "What would you like to eat?",
                    fontSize   = 10.sp,
                    fontStyle  = FontStyle.Italic,
                    fontWeight = FontWeight.SemiBold,
                    color      = Color.White
                )
            },
            trailingIcon = {
                Image(
                    painter           = painterResource(R.drawable.search),
                    contentDescription = null,
                    modifier           = Modifier.size(20.dp)
                )
            },
            shape  = RoundedCornerShape(25.dp),
            colors = TextFieldDefaults.colors(
                focusedContainerColor   = colorResource(R.color.black3),
                unfocusedContainerColor = colorResource(R.color.black3),
                focusedIndicatorColor   = Color.Transparent,
                unfocusedIndicatorColor = Color.Transparent,
                focusedTextColor        = Color.White,
                unfocusedTextColor      = Color.White
            ),
            modifier = Modifier
                .weight(1f)
                .padding(horizontal = 12.dp)
                .height(45.dp)
                .background(colorResource(R.color.black3), CircleShape)
        )

        Image(
            painter           = painterResource(R.drawable.bell_icon),
            contentDescription = null,
            modifier           = Modifier.clickable {}
        )
    }
}