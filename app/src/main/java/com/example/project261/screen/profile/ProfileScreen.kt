package com.example.project261.screen.profile

import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Email
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Phone
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import coil.compose.AsyncImage
import coil.request.ImageRequest
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.UserProfileChangeRequest
import com.google.firebase.database.FirebaseDatabase
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import okhttp3.MediaType.Companion.toMediaTypeOrNull
import okhttp3.MultipartBody
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody
import org.json.JSONObject

// ─── Colors ───────────────────────────────────────────────
private val Orange    = Color(0xFFFFA500)
private val OrangeDim = Color(0xFFCC8400)
private val BgDark    = Color(0xFF1C1C1C)
private val CardDark  = Color(0xFF2A2A2A)
private val CardLight = Color(0xFF333333)
private val TextWhite = Color(0xFFFFFFFF)
private val TextGray  = Color(0xFF9E9E9E)
private val DangerRed = Color(0xFFE53935)

// ─── Cloudinary Config ─────────────────────────────────────
// TODO: Apna Cloudinary cloud name aur upload preset yahan daalein
// ProfileScreen.kt ke andar ye lines dhundo aur replace karo:
private const val CLOUDINARY_CLOUD_NAME    = "dwf0pwdgn"
private const val CLOUDINARY_UPLOAD_PRESET = "foodApp"  // unsigned preset name

// Cloudinary pe image upload karne ka function (OkHttp use karta hai)
suspend fun uploadToCloudinary(
    context: android.content.Context,
    imageUri: Uri
): String? = withContext(Dispatchers.IO) {
    try {
        val inputStream = context.contentResolver.openInputStream(imageUri) ?: return@withContext null
        val bytes = inputStream.readBytes()
        inputStream.close()

        val requestBody = MultipartBody.Builder()
            .setType(MultipartBody.FORM)
            .addFormDataPart(
                "file",
                "profile_image.jpg",
                bytes.toRequestBody("image/jpeg".toMediaTypeOrNull())
            )
            .addFormDataPart("upload_preset", CLOUDINARY_UPLOAD_PRESET)
            .build()

        val request = Request.Builder()
            .url("https://api.cloudinary.com/v1_1/$CLOUDINARY_CLOUD_NAME/image/upload")
            .post(requestBody)
            .build()

        val client = OkHttpClient()
        val response = client.newCall(request).execute()

        if (response.isSuccessful) {
            val json = JSONObject(response.body?.string() ?: "")
            json.getString("secure_url")  // Cloudinary se secure HTTPS URL
        } else {
            null
        }
    } catch (e: Exception) {
        e.printStackTrace()
        null
    }
}

@Composable
fun ProfileScreen(onLogout: () -> Unit) {
    val context = LocalContext.current
    val auth    = FirebaseAuth.getInstance()
    val db      = FirebaseDatabase.getInstance().reference
    val user    = auth.currentUser

    // ── State ──────────────────────────────────────────────
    var displayName      by remember { mutableStateOf(user?.displayName ?: "") }
    var email            by remember { mutableStateOf(user?.email ?: "") }
    var phone            by remember { mutableStateOf("") }
    var photoUrl         by remember { mutableStateOf(user?.photoUrl?.toString() ?: "") }
    var selectedImageUri by remember { mutableStateOf<Uri?>(null) }

    var showEditDialog   by remember { mutableStateOf(false) }
    var showLogoutDialog by remember { mutableStateOf(false) }
    var isUploading      by remember { mutableStateOf(false) }
    var uploadSuccess    by remember { mutableStateOf<Boolean?>(null) }

    // Fetch extra profile data from Realtime DB
    LaunchedEffect(user?.uid) {
        user?.uid?.let { uid ->
            db.child("users").child(uid).get().addOnSuccessListener { snap ->
                phone = snap.child("phone").getValue(String::class.java) ?: ""
                val dbName = snap.child("name").getValue(String::class.java)
                if (!dbName.isNullOrEmpty()) displayName = dbName
                val dbPhoto = snap.child("photoUrl").getValue(String::class.java)
                if (!dbPhoto.isNullOrEmpty()) photoUrl = dbPhoto
            }
        }
    }

    // Image picker
    val imagePickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.GetContent()
    ) { uri: Uri? ->
        uri?.let { selectedImageUri = it }
    }

    // ── UI ────────────────────────────────────────────────
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(BgDark)
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .statusBarsPadding()
                .navigationBarsPadding(),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Spacer(Modifier.height(24.dp))

            // ── Header ──────────────────────────────────
            Text(
                text = "My Profile",
                color = TextWhite,
                fontSize = 22.sp,
                fontWeight = FontWeight.Bold,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 24.dp)
            )

            Spacer(Modifier.height(32.dp))

            // ── Avatar Section ───────────────────────────
            Box(contentAlignment = Alignment.BottomEnd) {
                Box(
                    modifier = Modifier
                        .size(110.dp)
                        .clip(CircleShape)
                        .background(Brush.linearGradient(listOf(Orange, OrangeDim)))
                        .padding(3.dp)
                ) {
                    val imageModel = selectedImageUri ?: photoUrl.takeIf { it.isNotEmpty() }
                    if (imageModel != null) {
                        AsyncImage(
                            model = ImageRequest.Builder(context)
                                .data(imageModel)
                                .crossfade(true)
                                .build(),
                            contentDescription = "Profile Photo",
                            contentScale = ContentScale.Crop,
                            modifier = Modifier
                                .fillMaxSize()
                                .clip(CircleShape)
                        )
                    } else {
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .clip(CircleShape)
                                .background(CardDark),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Default.Person,
                                contentDescription = null,
                                tint = TextGray,
                                modifier = Modifier.size(52.dp)
                            )
                        }
                    }
                }

                // Camera button
                Box(
                    modifier = Modifier
                        .size(32.dp)
                        .clip(CircleShape)
                        .background(Orange)
                        .clickable { imagePickerLauncher.launch("image/*") },
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        painter = painterResource(id = android.R.drawable.ic_menu_camera),
                        contentDescription = "Change Photo",
                        tint = Color.White,
                        modifier = Modifier.size(17.dp)
                    )
                }
            }

            Spacer(Modifier.height(12.dp))

            Text(
                text = displayName.ifEmpty { "Your Name" },
                color = TextWhite,
                fontSize = 20.sp,
                fontWeight = FontWeight.Bold
            )
            Text(
                text = email,
                color = TextGray,
                fontSize = 13.sp
            )

            // Show "image selected" hint
            if (selectedImageUri != null) {
                Spacer(Modifier.height(4.dp))
                Text(
                    text = "📷 Nai photo select ki — Save karo update karne ke liye",
                    color = Orange,
                    fontSize = 11.sp,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.padding(horizontal = 24.dp)
                )
            }

            Spacer(Modifier.height(28.dp))

            // ── Info Card ──────────────────────────────
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp),
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = CardDark)
            ) {
                Column(modifier = Modifier.padding(20.dp)) {
                    ProfileInfoRow(
                        icon  = Icons.Default.Person,
                        label = "Full Name",
                        value = displayName.ifEmpty { "Not set" }
                    )
                    HorizontalDivider(
                        color    = CardLight,
                        modifier = Modifier.padding(vertical = 12.dp)
                    )
                    ProfileInfoRow(
                        icon  = Icons.Default.Email,
                        label = "Email",
                        value = email.ifEmpty { "Not set" }
                    )
                    if (phone.isNotEmpty()) {
                        HorizontalDivider(
                            color    = CardLight,
                            modifier = Modifier.padding(vertical = 12.dp)
                        )
                        ProfileInfoRow(
                            icon  = Icons.Default.Phone,
                            label = "Phone",
                            value = phone
                        )
                    }
                }
            }

            Spacer(Modifier.height(24.dp))

            // ── Update Profile Button ──────────────────
            Button(
                onClick = { showEditDialog = true },
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp)
                    .height(52.dp),
                shape  = RoundedCornerShape(14.dp),
                colors = ButtonDefaults.buttonColors(containerColor = Orange)
            ) {
                Icon(Icons.Default.Edit, contentDescription = null, tint = Color.White)
                Spacer(Modifier.width(8.dp))
                Text(
                    "Update Profile",
                    color      = Color.White,
                    fontWeight = FontWeight.SemiBold,
                    fontSize   = 16.sp
                )
            }

            Spacer(Modifier.height(12.dp))

            // ── Logout Button ─────────────────────────
            OutlinedButton(
                onClick  = { showLogoutDialog = true },
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp)
                    .height(52.dp),
                shape  = RoundedCornerShape(14.dp),
                border = androidx.compose.foundation.BorderStroke(1.5.dp, DangerRed),
                colors = ButtonDefaults.outlinedButtonColors(contentColor = DangerRed)
            ) {
                Icon(
                    painter           = painterResource(id = android.R.drawable.ic_menu_close_clear_cancel),
                    contentDescription = null,
                    tint               = DangerRed,
                    modifier           = Modifier.size(20.dp)
                )
                Spacer(Modifier.width(8.dp))
                Text(
                    "Logout",
                    color      = DangerRed,
                    fontWeight = FontWeight.SemiBold,
                    fontSize   = 16.sp
                )
            }

            // Upload success/error feedback
            uploadSuccess?.let { success ->
                Spacer(Modifier.height(12.dp))
                Text(
                    text  = if (success) "✓ Profile update ho gaya!" else "✗ Update fail hua. Dobara try karo.",
                    color = if (success) Color(0xFF4CAF50) else DangerRed,
                    fontSize    = 13.sp,
                    textAlign   = TextAlign.Center
                )
            }

            Spacer(Modifier.height(32.dp))
        }

        // Loading overlay
        if (isUploading) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Color.Black.copy(alpha = 0.5f)),
                contentAlignment = Alignment.Center
            ) {
                Card(
                    shape  = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = CardDark)
                ) {
                    Column(
                        modifier            = Modifier.padding(32.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        CircularProgressIndicator(color = Orange)
                        Spacer(Modifier.height(12.dp))
                        Text("Profile update ho raha hai...", color = TextWhite, fontSize = 14.sp)
                    }
                }
            }
        }
    }

    // ── Edit Dialog ──────────────────────────────────────
    if (showEditDialog) {
        EditProfileDialog(
            currentName  = displayName,
            currentPhone = phone,
            onDismiss    = { showEditDialog = false },
            onSave       = { newName, newPhone ->
                showEditDialog = false
                isUploading    = true
                uploadSuccess  = null

                val uid = user?.uid ?: run { isUploading = false; return@EditProfileDialog }

                // DB mein save karne ka function
                fun saveToDb(newPhotoUrl: String? = null) {
                    val updates = HashMap<String, Any>()
                    updates["name"]  = newName
                    updates["phone"] = newPhone
                    updates["email"] = (user.email ?: "")
                    newPhotoUrl?.let { updates["photoUrl"] = it }

                    db.child("users").child(uid).updateChildren(updates)
                        .addOnSuccessListener {
                            val profileUpdates = UserProfileChangeRequest.Builder()
                                .setDisplayName(newName)
                                .build()
                            user.updateProfile(profileUpdates)
                            displayName   = newName
                            phone         = newPhone
                            isUploading   = false
                            uploadSuccess = true
                        }
                        .addOnFailureListener {
                            isUploading   = false
                            uploadSuccess = false
                        }
                }

                val imgUri = selectedImageUri
                if (imgUri != null) {
                    // Cloudinary pe upload karo coroutine mein
                    CoroutineScope(Dispatchers.Main).launch {
                        val uploadedUrl = uploadToCloudinary(context, imgUri)
                        if (uploadedUrl != null) {
                            photoUrl         = uploadedUrl
                            selectedImageUri = null
                            saveToDb(uploadedUrl)
                        } else {
                            isUploading   = false
                            uploadSuccess = false
                        }
                    }
                } else {
                    saveToDb()
                }
            }
        )
    }

    // ── Logout Confirm Dialog ────────────────────────────
    if (showLogoutDialog) {
        AlertDialog(
            onDismissRequest = { showLogoutDialog = false },
            containerColor   = CardDark,
            title = { Text("Logout", color = TextWhite, fontWeight = FontWeight.Bold) },
            text  = { Text("Kya aap logout karna chahte hain?", color = TextGray) },
            confirmButton = {
                Button(
                    onClick = {
                        FirebaseAuth.getInstance().signOut()
                        showLogoutDialog = false
                        onLogout()
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = DangerRed)
                ) { Text("Logout", color = Color.White) }
            },
            dismissButton = {
                TextButton(onClick = { showLogoutDialog = false }) {
                    Text("Cancel", color = TextGray)
                }
            }
        )
    }
}

// ─── Info Row ─────────────────────────────────────────────
@Composable
private fun ProfileInfoRow(
    icon:  ImageVector,
    label: String,
    value: String
) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Box(
            modifier = Modifier
                .size(38.dp)
                .clip(RoundedCornerShape(10.dp))
                .background(Color(0xFF3A3A3A)),
            contentAlignment = Alignment.Center
        ) {
            Icon(icon, contentDescription = null, tint = Orange, modifier = Modifier.size(20.dp))
        }
        Spacer(Modifier.width(14.dp))
        Column {
            Text(label, color = TextGray, fontSize = 11.sp)
            Text(value, color = TextWhite, fontSize = 14.sp, fontWeight = FontWeight.Medium)
        }
    }
}

// ─── Edit Dialog ──────────────────────────────────────────
@Composable
private fun EditProfileDialog(
    currentName:  String,
    currentPhone: String,
    onDismiss:    () -> Unit,
    onSave:       (name: String, phone: String) -> Unit
) {
    var name  by remember { mutableStateOf(currentName) }
    var phone by remember { mutableStateOf(currentPhone) }

    Dialog(onDismissRequest = onDismiss) {
        Card(
            shape  = RoundedCornerShape(20.dp),
            colors = CardDefaults.cardColors(containerColor = CardDark)
        ) {
            Column(
                modifier            = Modifier.padding(24.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                Text(
                    "Update Profile",
                    color      = TextWhite,
                    fontSize   = 18.sp,
                    fontWeight = FontWeight.Bold
                )

                OutlinedTextField(
                    value         = name,
                    onValueChange = { name = it },
                    label         = { Text("Full Name", color = TextGray) },
                    singleLine    = true,
                    modifier      = Modifier.fillMaxWidth(),
                    colors        = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor   = Orange,
                        unfocusedBorderColor = TextGray,
                        focusedTextColor     = TextWhite,
                        unfocusedTextColor   = TextWhite,
                        cursorColor          = Orange
                    )
                )

                OutlinedTextField(
                    value         = phone,
                    onValueChange = { phone = it },
                    label         = { Text("Phone Number", color = TextGray) },
                    singleLine    = true,
                    modifier      = Modifier.fillMaxWidth(),
                    colors        = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor   = Orange,
                        unfocusedBorderColor = TextGray,
                        focusedTextColor     = TextWhite,
                        unfocusedTextColor   = TextWhite,
                        cursorColor          = Orange
                    )
                )

                Row(
                    modifier              = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    TextButton(
                        onClick  = onDismiss,
                        modifier = Modifier.weight(1f)
                    ) {
                        Text("Cancel", color = TextGray)
                    }
                    Button(
                        onClick  = { onSave(name.trim(), phone.trim()) },
                        modifier = Modifier.weight(1f),
                        enabled  = name.isNotBlank(),
                        colors   = ButtonDefaults.buttonColors(containerColor = Orange)
                    ) {
                        Text("Save", color = Color.White, fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
    }
}