package com.example.project261.screen.order

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.database.*
import java.text.SimpleDateFormat
import java.util.*

private val Orange   = Color(0xFFFFA500)
private val BgDark   = Color(0xFF1C1C1C)
private val CardDark = Color(0xFF2A2A2A)

data class OrderModel(
    val id: String = "",
    val totalPrice: Double = 0.0,
    val status: String = "pending",
    val timestamp: Long = 0L,
    val itemCount: Int = 0
)

@Composable
fun OrderScreen() {
    val uid    = FirebaseAuth.getInstance().currentUser?.uid
    var orders by remember { mutableStateOf<List<OrderModel>>(emptyList()) }
    var loading by remember { mutableStateOf(true) }

    LaunchedEffect(uid) {
        if (uid == null) { loading = false; return@LaunchedEffect }
        FirebaseDatabase.getInstance().reference
            .child("orders").child(uid)
            .addValueEventListener(object : ValueEventListener {
                override fun onDataChange(snapshot: DataSnapshot) {
                    val list = mutableListOf<OrderModel>()
                    for (child in snapshot.children) {
                        val totalPrice = child.child("totalPrice").getValue(Double::class.java) ?: 0.0
                        val status     = child.child("status").getValue(String::class.java) ?: "pending"
                        val timestamp  = child.child("timestamp").getValue(Long::class.java) ?: 0L
                        val itemCount  = child.child("items").childrenCount.toInt()
                        list.add(OrderModel(child.key ?: "", totalPrice, status, timestamp, itemCount))
                    }
                    orders  = list.sortedByDescending { it.timestamp }
                    loading = false
                }
                override fun onCancelled(error: DatabaseError) { loading = false }
            })
    }

    Column(
        modifier = Modifier.fillMaxSize().background(BgDark).statusBarsPadding()
    ) {
        Text("My Orders", color = Color.White, fontSize = 22.sp,
            fontWeight = FontWeight.Bold, modifier = Modifier.padding(16.dp))

        when {
            loading -> Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                CircularProgressIndicator(color = Orange)
            }
            orders.isEmpty() -> Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                Text("Koi order nahi hai abhi tak", color = Color.Gray, fontSize = 16.sp)
            }
            else -> LazyColumn(
                modifier = Modifier.fillMaxSize().padding(horizontal = 16.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp),
                contentPadding = PaddingValues(vertical = 8.dp)
            ) {
                items(orders) { order ->
                    OrderCard(order)
                }
            }
        }
    }
}

@Composable
fun OrderCard(order: OrderModel) {
    val dateStr = SimpleDateFormat("dd MMM yyyy, hh:mm a", Locale.getDefault())
        .format(Date(order.timestamp))

    val statusColor = when (order.status) {
        "pending"   -> Color(0xFFFFA500)
        "confirmed" -> Color(0xFF4CAF50)
        "delivered" -> Color(0xFF2196F3)
        else        -> Color.Gray
    }

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(containerColor = CardDark)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text("${order.itemCount} item(s)", color = Color.White,
                    fontWeight = FontWeight.Bold, fontSize = 15.sp)
                Text(
                    order.status.replaceFirstChar { it.uppercase() },
                    color = statusColor, fontSize = 13.sp, fontWeight = FontWeight.SemiBold
                )
            }
            Spacer(Modifier.height(6.dp))
            Text("Total: ₹${"%.2f".format(order.totalPrice)}", color = Orange,
                fontSize = 14.sp, fontWeight = FontWeight.Medium)
            Spacer(Modifier.height(4.dp))
            Text(dateStr, color = Color.Gray, fontSize = 12.sp)
        }
    }
}