package com.example.project261.screen.owner

import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.ShoppingCart
import androidx.compose.material3.Badge
import androidx.compose.material3.BadgedBox
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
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
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import coil.compose.AsyncImage
import coil.request.ImageRequest
import com.google.firebase.database.DataSnapshot
import com.google.firebase.database.DatabaseError
import com.google.firebase.database.FirebaseDatabase
import com.google.firebase.database.ValueEventListener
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
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

// ── Cloudinary Config ─────────────────────────────────────
private const val CLOUDINARY_CLOUD_NAME    = "dwf0pwdgn"
private const val CLOUDINARY_UPLOAD_PRESET = "foodApp"

suspend fun uploadImageToCloudinary(
    context: android.content.Context,
    imageUri: Uri
): String? = withContext(Dispatchers.IO) {
    try {
        val bytes = context.contentResolver.openInputStream(imageUri)?.readBytes() ?: return@withContext null
        val body = MultipartBody.Builder().setType(MultipartBody.FORM)
            .addFormDataPart("file", "food.jpg", bytes.toRequestBody("image/jpeg".toMediaTypeOrNull()))
            .addFormDataPart("upload_preset", CLOUDINARY_UPLOAD_PRESET)
            .build()
        val req = Request.Builder()
            .url("https://api.cloudinary.com/v1_1/$CLOUDINARY_CLOUD_NAME/image/upload")
            .post(body).build()
        val resp = OkHttpClient().newCall(req).execute()
        if (resp.isSuccessful) JSONObject(resp.body?.string() ?: "").getString("secure_url") else null
    } catch (e: Exception) { null }
}

data class FoodItem(
    val id: String = "", val title: String = "", val price: Double = 0.0,
    val categoryId: String = "", val picUrl: String = "", val description: String = ""
)
data class Category(val id: String = "", val name: String = "")

// ── Owner Order Model ─────────────────────────────────────
data class OwnerOrderModel(
    val id: String = "",
    val userId: String = "",
    val totalPrice: Double = 0.0,
    val status: String = "pending",
    val timestamp: Long = 0L,
    val itemCount: Int = 0
)

// ── Colors ────────────────────────────────────────────────
private val Orange   = Color(0xFFFFA500)
private val BgDark   = Color(0xFF1C1C1C)
private val CardDark = Color(0xFF2A2A2A)

@Composable
fun OwnerDashboardScreen(
    onLogout: () -> Unit,
    onOpenProfile: () -> Unit = {}
) {
    val db         = FirebaseDatabase.getInstance().reference
    var foods      by remember { mutableStateOf<List<FoodItem>>(emptyList()) }
    var categories by remember { mutableStateOf<List<Category>>(emptyList()) }
    var allOrders  by remember { mutableStateOf<List<OwnerOrderModel>>(emptyList()) }
    var showAddDialog by remember { mutableStateOf(false) }
    var editingFood   by remember { mutableStateOf<FoodItem?>(null) }
    // 0 = Foods, 1 = Orders, 2 = Profile
    var selectedTab   by remember { mutableStateOf(0) }

    // Pending orders count for badge
    val pendingCount = allOrders.count { it.status == "pending" }

    LaunchedEffect(Unit) {
        // Load categories
        db.child("Category").addValueEventListener(object : ValueEventListener {
            override fun onDataChange(snapshot: DataSnapshot) {
                categories = snapshot.children.mapNotNull { child ->
                    val name = child.child("name").getValue(String::class.java) ?: return@mapNotNull null
                    Category(id = child.key ?: "", name = name)
                }
            }
            override fun onCancelled(error: DatabaseError) {}
        })

        // Load foods
        db.child("Foods").addValueEventListener(object : ValueEventListener {
            override fun onDataChange(snapshot: DataSnapshot) {
                foods = snapshot.children.mapNotNull { child ->
                    FoodItem(
                        id          = child.key ?: "",
                        title       = child.child("Title").getValue(String::class.java) ?: "",
                        price       = child.child("Price").getValue(Double::class.java) ?: 0.0,
                        categoryId  = child.child("CategoryId").getValue(String::class.java) ?: "",
                        picUrl      = child.child("ImagePath").getValue(String::class.java) ?: "",
                        description = child.child("Description").getValue(String::class.java) ?: ""
                    )
                }
            }
            override fun onCancelled(error: DatabaseError) {}
        })

        // Load ALL users' orders — loop through orders/{userId}/{orderId}
        db.child("orders").addValueEventListener(object : ValueEventListener {
            override fun onDataChange(snapshot: DataSnapshot) {
                val list = mutableListOf<OwnerOrderModel>()
                for (userSnap in snapshot.children) {
                    val userId = userSnap.key ?: continue
                    for (orderSnap in userSnap.children) {
                        val totalPrice = orderSnap.child("totalPrice").getValue(Double::class.java) ?: 0.0
                        val status     = orderSnap.child("status").getValue(String::class.java) ?: "pending"
                        val timestamp  = orderSnap.child("timestamp").getValue(Long::class.java) ?: 0L
                        val itemCount  = orderSnap.child("items").childrenCount.toInt()
                        list.add(
                            OwnerOrderModel(
                                id         = orderSnap.key ?: "",
                                userId     = userId,
                                totalPrice = totalPrice,
                                status     = status,
                                timestamp  = timestamp,
                                itemCount  = itemCount
                            )
                        )
                    }
                }
                allOrders = list.sortedByDescending { it.timestamp }
            }
            override fun onCancelled(error: DatabaseError) {}
        })
    }

    Scaffold(
        containerColor = BgDark,
        topBar = {
            Row(
                modifier = Modifier.fillMaxWidth().padding(16.dp).statusBarsPadding(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text("Owner Dashboard", color = Color.White, fontSize = 20.sp, fontWeight = FontWeight.Bold)
                TextButton(onClick = onLogout) { Text("Logout", color = Orange) }
            }
        },
        bottomBar = {
            OwnerBottomBar(
                selectedTab   = selectedTab,
                pendingCount  = pendingCount,
                onTabSelected = { tab ->
                    if (tab == 2) onOpenProfile() else selectedTab = tab
                }
            )
        },
        floatingActionButton = {
            // FAB only on Foods tab
            if (selectedTab == 0) {
                FloatingActionButton(onClick = { showAddDialog = true }, containerColor = Orange) {
                    Icon(Icons.Default.Add, contentDescription = "Add Food", tint = Color.White)
                }
            }
        }
    ) { padding ->
        when (selectedTab) {
            // ── Foods Tab ──────────────────────────────
            0 -> {
                if (foods.isEmpty()) {
                    Box(Modifier.fillMaxSize().padding(padding), contentAlignment = Alignment.Center) {
                        Text("Koi food nahi hai. + se add karo!", color = Color.Gray)
                    }
                } else {
                    LazyColumn(
                        modifier = Modifier.fillMaxSize().padding(padding).padding(horizontal = 16.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp),
                        contentPadding = PaddingValues(vertical = 8.dp)
                    ) {
                        items(foods) { food ->
                            val catName = categories.find { it.id == food.categoryId }?.name ?: food.categoryId
                            FoodCard(
                                food         = food,
                                categoryName = catName,
                                onEdit       = { editingFood = food },
                                onDelete     = { db.child("Foods").child(food.id).removeValue() }
                            )
                        }
                    }
                }
            }

            // ── Orders Tab ─────────────────────────────
            1 -> {
                OwnerOrdersTab(
                    orders    = allOrders,
                    padding   = padding,
                    onMarkComplete = { order ->
                        // Firebase mein status update karo — user ke order path mein
                        db.child("orders")
                            .child(order.userId)
                            .child(order.id)
                            .child("status")
                            .setValue("completed")
                    }
                )
            }
        }
    }

    if (showAddDialog) {
        FoodDialog(categories = categories, onDismiss = { showAddDialog = false },
            onSave = { title, price, catId, imageUrl, desc ->
                val ref = db.child("Foods").push()
                val map = HashMap<String, Any>()
                map["Title"] = title; map["Price"] = price.toDoubleOrNull() ?: 0.0
                map["CategoryId"] = catId; map["ImagePath"] = imageUrl
                map["Description"] = desc; map["BestFood"] = false
                ref.setValue(map)
                showAddDialog = false
            })
    }

    editingFood?.let { food ->
        FoodDialog(categories = categories, existing = food, onDismiss = { editingFood = null },
            onSave = { title, price, catId, imageUrl, desc ->
                val map = HashMap<String, Any>()
                map["Title"] = title; map["Price"] = price.toDoubleOrNull() ?: 0.0
                map["CategoryId"] = catId; map["ImagePath"] = imageUrl; map["Description"] = desc
                db.child("Foods").child(food.id).updateChildren(map)
                editingFood = null
            })
    }
}

// ── Owner Orders Tab ──────────────────────────────────────
@Composable
fun OwnerOrdersTab(
    orders: List<OwnerOrderModel>,
    padding: PaddingValues,
    onMarkComplete: (OwnerOrderModel) -> Unit
) {
    if (orders.isEmpty()) {
        Box(Modifier.fillMaxSize().padding(padding), contentAlignment = Alignment.Center) {
            Text("Koi order nahi aaya abhi tak", color = Color.Gray, fontSize = 16.sp)
        }
        return
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize().padding(padding).padding(horizontal = 16.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp),
        contentPadding = PaddingValues(vertical = 8.dp)
    ) {
        items(orders) { order ->
            OwnerOrderCard(order = order, onMarkComplete = { onMarkComplete(order) })
        }
    }
}

// ── Owner Order Card ──────────────────────────────────────
@Composable
fun OwnerOrderCard(order: OwnerOrderModel, onMarkComplete: () -> Unit) {
    val dateStr = SimpleDateFormat("dd MMM yyyy, hh:mm a", Locale.getDefault())
        .format(Date(order.timestamp))

    val statusColor = when (order.status) {
        "pending"   -> Color(0xFFFFA500)
        "completed" -> Color(0xFF4CAF50)
        "confirmed" -> Color(0xFF2196F3)
        else        -> Color.Gray
    }

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape    = RoundedCornerShape(12.dp),
        colors   = CardDefaults.cardColors(containerColor = CardDark)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    "${order.itemCount} item(s)",
                    color = Color.White, fontWeight = FontWeight.Bold, fontSize = 15.sp
                )
                Text(
                    order.status.replaceFirstChar { it.uppercase() },
                    color = statusColor, fontSize = 13.sp, fontWeight = FontWeight.SemiBold
                )
            }
            Spacer(Modifier.height(4.dp))
            Text(
                "Total: ₹${"%.2f".format(order.totalPrice)}",
                color = Orange, fontSize = 14.sp, fontWeight = FontWeight.Medium
            )
            Spacer(Modifier.height(2.dp))
            Text(dateStr, color = Color.Gray, fontSize = 12.sp)
            Spacer(Modifier.height(2.dp))
            // User ID short form dikhao (optional — aap naam bhi fetch kar sakte hain)
            Text(
                "User: ...${order.userId.takeLast(6)}",
                color = Color.Gray, fontSize = 11.sp
            )

            // Mark as Complete button — sirf pending orders pe dikhao
            if (order.status == "pending") {
                Spacer(Modifier.height(10.dp))
                Button(
                    onClick = onMarkComplete,
                    modifier = Modifier.fillMaxWidth(),
                    shape    = RoundedCornerShape(10.dp),
                    colors   = ButtonDefaults.buttonColors(containerColor = Color(0xFF4CAF50))
                ) {
                    Text("✓  Mark as Complete", color = Color.White, fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}

// ── Owner Bottom Bar ──────────────────────────────────────
@Composable
fun OwnerBottomBar(
    selectedTab: Int,
    pendingCount: Int,
    onTabSelected: (Int) -> Unit
) {
    NavigationBar(containerColor = Color(0xFF2A2A2A)) {

        // Foods — index 0
        NavigationBarItem(
            selected = selectedTab == 0,
            onClick  = { onTabSelected(0) },
            icon     = { Icon(Icons.Default.Home, contentDescription = "Foods") },
            label    = { Text("Foods") },
            colors   = NavigationBarItemDefaults.colors(
                selectedIconColor   = Orange,
                selectedTextColor   = Orange,
                unselectedIconColor = Color.Gray,
                unselectedTextColor = Color.Gray,
                indicatorColor      = Color(0xFF2A2A2A)
            )
        )

        // Orders — index 1 (beech mein)
        NavigationBarItem(
            selected = selectedTab == 1,
            onClick  = { onTabSelected(1) },
            icon     = {
                BadgedBox(
                    badge = {
                        if (pendingCount > 0) {
                            Badge(containerColor = Color.Red) {
                                Text("$pendingCount", color = Color.White, fontSize = 10.sp)
                            }
                        }
                    }
                ) {
                    Icon(Icons.Default.ShoppingCart, contentDescription = "Orders")
                }
            },
            label    = { Text("Orders") },
            colors   = NavigationBarItemDefaults.colors(
                selectedIconColor   = Orange,
                selectedTextColor   = Orange,
                unselectedIconColor = Color.Gray,
                unselectedTextColor = Color.Gray,
                indicatorColor      = Color(0xFF2A2A2A)
            )
        )

        // Profile — index 2
        NavigationBarItem(
            selected = selectedTab == 2,
            onClick  = { onTabSelected(2) },
            icon     = { Icon(Icons.Default.Person, contentDescription = "Profile") },
            label    = { Text("Profile") },
            colors   = NavigationBarItemDefaults.colors(
                selectedIconColor   = Orange,
                selectedTextColor   = Orange,
                unselectedIconColor = Color.Gray,
                unselectedTextColor = Color.Gray,
                indicatorColor      = Color(0xFF2A2A2A)
            )
        )
    }
}

// ── Food Card ─────────────────────────────────────────────
@Composable
fun FoodCard(food: FoodItem, categoryName: String, onEdit: () -> Unit, onDelete: () -> Unit) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape    = RoundedCornerShape(12.dp),
        colors   = CardDefaults.cardColors(containerColor = CardDark)
    ) {
        Row(modifier = Modifier.padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
            if (food.picUrl.isNotEmpty()) {
                AsyncImage(
                    model = ImageRequest.Builder(LocalContext.current).data(food.picUrl).crossfade(true).build(),
                    contentDescription = food.title, contentScale = ContentScale.Crop,
                    modifier = Modifier.size(56.dp).clip(RoundedCornerShape(8.dp))
                )
                Spacer(Modifier.width(12.dp))
            }
            Column(modifier = Modifier.weight(1f)) {
                Text(food.title, color = Color.White, fontWeight = FontWeight.Bold, fontSize = 15.sp)
                Text("₹${food.price}", color = Orange, fontSize = 13.sp)
                Text("Category: $categoryName", color = Color.Gray, fontSize = 12.sp)
            }
            IconButton(onClick = onEdit)   { Icon(Icons.Default.Edit, contentDescription = "Edit", tint = Orange) }
            IconButton(onClick = onDelete) { Icon(Icons.Default.Delete, contentDescription = "Delete", tint = Color.Red) }
        }
    }
}

// ── Food Dialog ───────────────────────────────────────────
@Composable
fun FoodDialog(
    categories: List<Category>, existing: FoodItem? = null,
    onDismiss: () -> Unit,
    onSave: (title: String, price: String, catId: String, imageUrl: String, desc: String) -> Unit
) {
    val context = LocalContext.current
    var title            by remember { mutableStateOf(existing?.title ?: "") }
    var price            by remember { mutableStateOf(existing?.price?.toString() ?: "") }
    var desc             by remember { mutableStateOf(existing?.description ?: "") }
    var selectedCatId    by remember { mutableStateOf(existing?.categoryId ?: categories.firstOrNull()?.id ?: "") }
    var uploadedImageUrl by remember { mutableStateOf(existing?.picUrl ?: "") }
    var selectedUri      by remember { mutableStateOf<Uri?>(null) }
    var isUploading      by remember { mutableStateOf(false) }
    var uploadError      by remember { mutableStateOf("") }
    var dropdownExpanded by remember { mutableStateOf(false) }

    val imagePickerLauncher = rememberLauncherForActivityResult(ActivityResultContracts.GetContent()) { uri: Uri? ->
        uri?.let {
            selectedUri = it; uploadError = ""; isUploading = true
            CoroutineScope(Dispatchers.Main).launch {
                val url = uploadImageToCloudinary(context, it)
                uploadedImageUrl = url ?: ""
                uploadError      = if (url == null) "Upload fail hua. Dobara try karo." else ""
                isUploading      = false
            }
        }
    }

    Dialog(onDismissRequest = onDismiss) {
        Card(shape = RoundedCornerShape(20.dp), colors = CardDefaults.cardColors(containerColor = CardDark)) {
            Column(modifier = Modifier.padding(20.dp).fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Text(if (existing == null) "Add Food" else "Edit Food",
                    color = Color.White, fontSize = 18.sp, fontWeight = FontWeight.Bold)

                OutlinedTextField(value = title, onValueChange = { title = it },
                    label = { Text("Title", color = Color.Gray) }, singleLine = true,
                    modifier = Modifier.fillMaxWidth(), colors = fieldColors())

                OutlinedTextField(value = price, onValueChange = { price = it },
                    label = { Text("Price", color = Color.Gray) }, singleLine = true,
                    modifier = Modifier.fillMaxWidth(), colors = fieldColors())

                OutlinedTextField(value = desc, onValueChange = { desc = it },
                    label = { Text("Description", color = Color.Gray) },
                    modifier = Modifier.fillMaxWidth(), colors = fieldColors())

                // Image Upload
                Text("Food Image", color = Color.Gray, fontSize = 12.sp)
                if (selectedUri != null || uploadedImageUrl.isNotEmpty()) {
                    Box(Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
                        AsyncImage(
                            model = ImageRequest.Builder(context).data(selectedUri ?: uploadedImageUrl).crossfade(true).build(),
                            contentDescription = null, contentScale = ContentScale.Crop,
                            modifier = Modifier.fillMaxWidth().height(140.dp).clip(RoundedCornerShape(10.dp))
                        )
                        if (isUploading) {
                            Box(Modifier.fillMaxWidth().height(140.dp).clip(RoundedCornerShape(10.dp))
                                .background(Color.Black.copy(alpha = 0.6f)), contentAlignment = Alignment.Center) {
                                CircularProgressIndicator(color = Orange)
                            }
                        }
                    }
                    TextButton(onClick = { imagePickerLauncher.launch("image/*") }, modifier = Modifier.align(Alignment.CenterHorizontally)) {
                        Text("Change Image", color = Orange)
                    }
                } else {
                    Box(
                        modifier = Modifier.fillMaxWidth().height(100.dp)
                            .clip(RoundedCornerShape(10.dp))
                            .border(1.5.dp, Orange, RoundedCornerShape(10.dp))
                            .clickable { imagePickerLauncher.launch("image/*") },
                        contentAlignment = Alignment.Center
                    ) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Icon(painterResource(android.R.drawable.ic_menu_camera), null, tint = Orange, modifier = Modifier.size(32.dp))
                            Spacer(Modifier.height(6.dp))
                            Text("Image upload karo", color = Orange, fontSize = 13.sp)
                        }
                    }
                }
                if (uploadError.isNotEmpty()) Text(uploadError, color = Color.Red, fontSize = 12.sp)
                if (uploadedImageUrl.isNotEmpty() && !isUploading) Text("✓ Image ready", color = Color(0xFF4CAF50), fontSize = 12.sp)

                // Category Dropdown
                Text("Category", color = Color.Gray, fontSize = 12.sp)
                Box(modifier = Modifier.fillMaxWidth()) {
                    OutlinedTextField(
                        value = categories.find { it.id == selectedCatId }?.name ?: if (categories.isEmpty()) "Loading..." else "Select",
                        onValueChange = {}, readOnly = true, enabled = false,
                        modifier = Modifier.fillMaxWidth(),
                        label = { Text("Category", color = Color.Gray) },
                        trailingIcon = { Icon(painterResource(android.R.drawable.arrow_down_float), null, tint = Orange) },
                        colors = fieldColors()
                    )
                    Box(modifier = Modifier.matchParentSize().clickable { dropdownExpanded = true })
                    DropdownMenu(
                        expanded = dropdownExpanded, onDismissRequest = { dropdownExpanded = false },
                        modifier = Modifier.background(CardDark)
                    ) {
                        if (categories.isEmpty()) {
                            DropdownMenuItem(text = { Text("Loading...", color = Color.Gray) }, onClick = {})
                        } else {
                            categories.forEach { cat ->
                                DropdownMenuItem(
                                    text    = { Text(cat.name, color = Color.White) },
                                    onClick = { selectedCatId = cat.id; dropdownExpanded = false }
                                )
                            }
                        }
                    }
                }

                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    TextButton(onClick = onDismiss, modifier = Modifier.weight(1f)) { Text("Cancel", color = Color.Gray) }
                    Button(
                        onClick  = { if (!isUploading && title.isNotBlank()) onSave(title, price, selectedCatId, uploadedImageUrl, desc) },
                        modifier = Modifier.weight(1f),
                        enabled  = title.isNotBlank() && !isUploading,
                        colors   = ButtonDefaults.buttonColors(containerColor = Orange)
                    ) { Text("Save", color = Color.White, fontWeight = FontWeight.Bold) }
                }
            }
        }
    }
}

@Composable
private fun fieldColors() = OutlinedTextFieldDefaults.colors(
    focusedBorderColor   = Orange, unfocusedBorderColor = Color.Gray,
    focusedTextColor     = Color.White, unfocusedTextColor = Color.White,
    disabledTextColor    = Color.White, disabledBorderColor = Color.Gray,
    cursorColor          = Orange
)