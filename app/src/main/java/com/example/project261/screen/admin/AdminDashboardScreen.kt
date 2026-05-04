package com.example.project261.screen.admin

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.ShoppingCart
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.database.*

// ── Colors ────────────────────────────────────────────────
private val Orange     = Color(0xFFFFA500)
private val BgDark     = Color(0xFF1C1C1C)
private val CardDark   = Color(0xFF2A2A2A)
private val RedColor   = Color(0xFFE53935)
private val GreenColor = Color(0xFF4CAF50)
private val BlueColor  = Color(0xFF64B5F6)

// ── Data classes ──────────────────────────────────────────
data class UserModel(
    val uid: String      = "",
    val email: String    = "",
    val role: String     = "user",
    val name: String     = "",
    val blocked: Boolean = false
)

data class FoodAdminModel(
    val id: String         = "",
    val title: String      = "",
    val price: Double      = 0.0,
    val categoryId: String = "",
    val blocked: Boolean   = false
)

// ── Admin Dashboard ───────────────────────────────────────
@Composable
fun AdminDashboardScreen(onLogout: () -> Unit) {
    val db             = FirebaseDatabase.getInstance().reference
    var selectedTab    by remember { mutableIntStateOf(0) }
    var users          by remember { mutableStateOf<List<UserModel>>(emptyList()) }
    var foods          by remember { mutableStateOf<List<FoodAdminModel>>(emptyList()) }
    var isLoadingUsers by remember { mutableStateOf(true) }
    var isLoadingFoods by remember { mutableStateOf(true) }

    LaunchedEffect(Unit) {
        db.child("users").addValueEventListener(object : ValueEventListener {
            override fun onDataChange(snapshot: DataSnapshot) {
                users = snapshot.children.mapNotNull { child ->
                    UserModel(
                        uid     = child.key ?: "",
                        email   = child.child("email").getValue(String::class.java) ?: "",
                        role    = child.child("role").getValue(String::class.java) ?: "user",
                        name    = child.child("name").getValue(String::class.java) ?: "",
                        blocked = child.child("blocked").getValue(Boolean::class.java) ?: false
                    )
                }
                isLoadingUsers = false
            }
            override fun onCancelled(error: DatabaseError) { isLoadingUsers = false }
        })

        db.child("Foods").addValueEventListener(object : ValueEventListener {
            override fun onDataChange(snapshot: DataSnapshot) {
                foods = snapshot.children.mapNotNull { child ->
                    FoodAdminModel(
                        id         = child.key ?: "",
                        title      = child.child("Title").getValue(String::class.java) ?: "",
                        price      = child.child("Price").getValue(Double::class.java) ?: 0.0,
                        categoryId = child.child("CategoryId").getValue(String::class.java) ?: "",
                        blocked    = child.child("blocked").getValue(Boolean::class.java) ?: false
                    )
                }
                isLoadingFoods = false
            }
            override fun onCancelled(error: DatabaseError) { isLoadingFoods = false }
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
                Text("Admin Dashboard", color = Color.White, fontSize = 20.sp, fontWeight = FontWeight.Bold)
                TextButton(onClick = {
                    FirebaseAuth.getInstance().signOut()
                    onLogout()
                }) { Text("Logout", color = Orange) }
            }
        },
        bottomBar = {
            NavigationBar(containerColor = Color(0xFF2A2A2A)) {
                // Person — core ✓
                NavigationBarItem(
                    selected = selectedTab == 0,
                    onClick  = { selectedTab = 0 },
                    icon     = { Icon(Icons.Default.Person, contentDescription = "Users") },
                    label    = { Text("Users") },
                    colors   = navColors()
                )
                // ShoppingCart — core ✓
                NavigationBarItem(
                    selected = selectedTab == 1,
                    onClick  = { selectedTab = 1 },
                    icon     = { Icon(Icons.Default.ShoppingCart, contentDescription = "Foods") },
                    label    = { Text("Foods") },
                    colors   = navColors()
                )
            }
        }
    ) { padding ->
        when (selectedTab) {
            0 -> UsersTab(
                users         = users,
                isLoading     = isLoadingUsers,
                padding       = padding,
                onToggleBlock = { user ->
                    db.child("users").child(user.uid).child("blocked").setValue(!user.blocked)
                }
            )
            1 -> FoodsAdminTab(
                foods         = foods,
                isLoading     = isLoadingFoods,
                padding       = padding,
                onToggleBlock = { food ->
                    db.child("Foods").child(food.id).child("blocked").setValue(!food.blocked)
                }
            )
        }
    }
}

@Composable
private fun navColors() = NavigationBarItemDefaults.colors(
    selectedIconColor   = Orange,
    selectedTextColor   = Orange,
    unselectedIconColor = Color.Gray,
    unselectedTextColor = Color.Gray,
    indicatorColor      = Color(0xFF2A2A2A)
)

// ── Section Header ────────────────────────────────────────
@Composable
fun SectionHeader(title: String, color: Color) {
    Text(
        text       = title,
        color      = color,
        fontSize   = 14.sp,
        fontWeight = FontWeight.Bold,
        modifier   = Modifier.padding(vertical = 4.dp)
    )
}

// ── Users Tab ─────────────────────────────────────────────
@Composable
fun UsersTab(
    users: List<UserModel>,
    isLoading: Boolean,
    padding: PaddingValues,
    onToggleBlock: (UserModel) -> Unit
) {
    if (isLoading) {
        Box(Modifier.fillMaxSize().padding(padding), contentAlignment = Alignment.Center) {
            CircularProgressIndicator(color = Orange)
        }
        return
    }

    val owners      = users.filter { it.role == "owner" }
    val normalUsers = users.filter { it.role != "owner" && it.role != "admin" }

    LazyColumn(
        modifier            = Modifier.fillMaxSize().padding(padding).padding(horizontal = 16.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp),
        contentPadding      = PaddingValues(vertical = 8.dp)
    ) {
        if (owners.isNotEmpty()) {
            item { SectionHeader("Restaurant Owners (${owners.size})", Orange) }
            items(owners) { user ->
                UserCard(user = user, onToggleBlock = { onToggleBlock(user) })
            }
        }
        if (normalUsers.isNotEmpty()) {
            item {
                Spacer(Modifier.height(8.dp))
                SectionHeader("Users (${normalUsers.size})", BlueColor)
            }
            items(normalUsers) { user ->
                UserCard(user = user, onToggleBlock = { onToggleBlock(user) })
            }
        }
        if (users.isEmpty()) {
            item {
                Box(Modifier.fillMaxWidth().padding(top = 60.dp), contentAlignment = Alignment.Center) {
                    Text("Koi user nahi mila", color = Color.Gray)
                }
            }
        }
    }
}

// ── User Card ─────────────────────────────────────────────
@Composable
fun UserCard(user: UserModel, onToggleBlock: () -> Unit) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape    = RoundedCornerShape(12.dp),
        colors   = CardDefaults.cardColors(
            containerColor = if (user.blocked) Color(0xFF3A1A1A) else CardDark
        )
    ) {
        Row(modifier = Modifier.padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
            Box(
                modifier = Modifier.size(44.dp).clip(CircleShape)
                    .background(if (user.role == "owner") Orange.copy(alpha = 0.2f) else Color(0xFF1E3A5F)),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text       = (user.name.firstOrNull() ?: user.email.firstOrNull() ?: '?').uppercaseChar().toString(),
                    color      = if (user.role == "owner") Orange else BlueColor,
                    fontSize   = 18.sp,
                    fontWeight = FontWeight.Bold
                )
            }
            Spacer(Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(user.name.ifEmpty { "No name" }, color = Color.White, fontWeight = FontWeight.SemiBold, fontSize = 14.sp)
                Text(user.email, color = Color.Gray, fontSize = 12.sp)
                Row(verticalAlignment = Alignment.CenterVertically) {
                    RoleBadge(role = user.role)
                    if (user.blocked) {
                        Spacer(Modifier.width(6.dp))
                        StatusBadge(text = "BLOCKED", color = RedColor)
                    }
                }
            }

            IconButton(onClick = onToggleBlock) {
                Icon(
                    imageVector        = if (user.blocked) Icons.Default.CheckCircle else Icons.Default.Close,
                    contentDescription = if (user.blocked) "Unblock" else "Block",
                    tint               = if (user.blocked) GreenColor else RedColor
                )
            }
        }
    }
}

// ── Foods Admin Tab ───────────────────────────────────────
@Composable
fun FoodsAdminTab(
    foods: List<FoodAdminModel>,
    isLoading: Boolean,
    padding: PaddingValues,
    onToggleBlock: (FoodAdminModel) -> Unit
) {
    if (isLoading) {
        Box(Modifier.fillMaxSize().padding(padding), contentAlignment = Alignment.Center) {
            CircularProgressIndicator(color = Orange)
        }
        return
    }
    if (foods.isEmpty()) {
        Box(Modifier.fillMaxSize().padding(padding), contentAlignment = Alignment.Center) {
            Text("Koi food item nahi hai", color = Color.Gray)
        }
        return
    }
    LazyColumn(
        modifier            = Modifier.fillMaxSize().padding(padding).padding(horizontal = 16.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp),
        contentPadding      = PaddingValues(vertical = 8.dp)
    ) {
        item { SectionHeader("All Food Items (${foods.size})", Orange) }
        items(foods) { food ->
            AdminFoodCard(food = food, onToggleBlock = { onToggleBlock(food) })
        }
    }
}

// ── Admin Food Card ───────────────────────────────────────
@Composable
fun AdminFoodCard(food: FoodAdminModel, onToggleBlock: () -> Unit) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape    = RoundedCornerShape(12.dp),
        colors   = CardDefaults.cardColors(
            containerColor = if (food.blocked) Color(0xFF3A1A1A) else CardDark
        )
    ) {
        Row(modifier = Modifier.padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
            Box(
                modifier = Modifier.size(44.dp).clip(CircleShape).background(Orange.copy(alpha = 0.15f)),
                contentAlignment = Alignment.Center
            ) {
                // Star — core ✓
                Icon(Icons.Default.Star, contentDescription = null, tint = Orange, modifier = Modifier.size(24.dp))
            }
            Spacer(Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text       = food.title,
                    color      = if (food.blocked) Color.Gray else Color.White,
                    fontWeight = FontWeight.SemiBold,
                    fontSize   = 14.sp
                )
                Text("₹${food.price}", color = Orange, fontSize = 12.sp)
                if (food.blocked) StatusBadge(text = "BLOCKED", color = RedColor)
            }
            IconButton(onClick = onToggleBlock) {
                Icon(
                    imageVector        = if (food.blocked) Icons.Default.CheckCircle else Icons.Default.Close,
                    contentDescription = if (food.blocked) "Unblock" else "Block",
                    tint               = if (food.blocked) GreenColor else RedColor
                )
            }
        }
    }
}

// ── Badges ────────────────────────────────────────────────
@Composable
private fun RoleBadge(role: String) {
    val bg    = if (role == "owner") Orange.copy(alpha = 0.2f) else Color(0xFF1E3A5F)
    val color = if (role == "owner") Orange else BlueColor
    Box(
        modifier = Modifier.clip(RoundedCornerShape(4.dp)).background(bg)
            .padding(horizontal = 6.dp, vertical = 2.dp)
    ) {
        Text(role.uppercase(), color = color, fontSize = 10.sp, fontWeight = FontWeight.Bold)
    }
}

@Composable
private fun StatusBadge(text: String, color: Color) {
    Box(
        modifier = Modifier.clip(RoundedCornerShape(4.dp)).background(color.copy(alpha = 0.2f))
            .padding(horizontal = 6.dp, vertical = 2.dp)
    ) {
        Text(text, color = color, fontSize = 10.sp, fontWeight = FontWeight.Bold)
    }
}