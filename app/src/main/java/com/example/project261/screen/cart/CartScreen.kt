package com.example.project261.screen.cart

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import coil.request.ImageRequest
import com.example.project261.domain.FoodModel
import com.uilover.project261.Helper.ManagmentCart
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.database.FirebaseDatabase

private val Orange   = Color(0xFFFFA500)
private val BgDark   = Color(0xFF1C1C1C)
private val CardDark = Color(0xFF2A2A2A)

@Composable
fun CartScreen(onOrderPlaced: () -> Unit) {
    val context       = LocalContext.current
    val managmentCart = remember { ManagmentCart(context) }

    // Fix: convert to List<FoodModel> to avoid mutable collection warning
    var cartItems    by remember { mutableStateOf<List<FoodModel>>(managmentCart.getListCart()) }
    var showDialog   by remember { mutableStateOf(false) }
    var orderSuccess by remember { mutableStateOf(false) }

    val totalPrice = cartItems.sumOf { it.price * it.numberInCart }

    if (orderSuccess) {
        Box(
            modifier = Modifier.fillMaxSize().background(BgDark),
            contentAlignment = Alignment.Center
        ) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text("✓", fontSize = 64.sp, color = Orange)
                Spacer(Modifier.height(12.dp))
                Text("Order place ho gaya!", color = Color.White,
                    fontSize = 20.sp, fontWeight = FontWeight.Bold)
            }
        }
        return
    }

    Column(
        modifier = Modifier.fillMaxSize().background(BgDark).statusBarsPadding()
    ) {
        Text(
            "My Cart",
            color = Color.White, fontSize = 22.sp, fontWeight = FontWeight.Bold,
            modifier = Modifier.padding(16.dp)
        )

        if (cartItems.isEmpty()) {
            Box(Modifier.weight(1f).fillMaxWidth(), contentAlignment = Alignment.Center) {
                Text("Cart khali hai", color = Color.Gray, fontSize = 16.sp)
            }
        } else {
            LazyColumn(
                modifier = Modifier.weight(1f).padding(horizontal = 16.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp),
                contentPadding = PaddingValues(vertical = 8.dp)
            ) {
                itemsIndexed(cartItems) { index, item ->
                    CartItemCard(
                        item = item,
                        onDelete = {
                            val list = managmentCart.getListCart()
                            list.removeAt(index)
                            com.example.project261.Helper.TinyDB(context)
                                .putListObject("CartList", list)
                            // Reassign a new list so State detects the change
                            cartItems = managmentCart.getListCart().toList()
                        }
                    )
                }
            }

            Card(
                modifier = Modifier.fillMaxWidth().padding(16.dp),
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = CardDark)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text("Total", color = Color.Gray, fontSize = 16.sp)
                        Text("₹${"%.2f".format(totalPrice)}", color = Orange,
                            fontSize = 18.sp, fontWeight = FontWeight.Bold)
                    }
                    Spacer(Modifier.height(12.dp))
                    Button(
                        onClick = { showDialog = true },
                        modifier = Modifier.fillMaxWidth().height(52.dp),
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = Orange)
                    ) {
                        Text("Place Order", color = Color.White,
                            fontSize = 16.sp, fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
    }

    if (showDialog) {
        AlertDialog(
            onDismissRequest = { showDialog = false },
            containerColor = CardDark,
            title = { Text("Order Confirm karein?", color = Color.White, fontWeight = FontWeight.Bold) },
            text  = {
                Text(
                    "Total: ₹${"%.2f".format(totalPrice)}\n${cartItems.size} item(s)",
                    color = Color.Gray
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        placeOrder(cartItems, totalPrice)   // removed unused 'context'
                        com.example.project261.Helper.TinyDB(context)
                            .putListObject("CartList", ArrayList<FoodModel>())
                        cartItems = emptyList()
                        showDialog = false
                        orderSuccess = true
                        onOrderPlaced()
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = Orange)
                ) { Text("Confirm", color = Color.White) }
            },
            dismissButton = {
                TextButton(onClick = { showDialog = false }) {
                    Text("Cancel", color = Color.Gray)
                }
            }
        )
    }
}

@Composable
fun CartItemCard(item: FoodModel, onDelete: () -> Unit) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(containerColor = CardDark)
    ) {
        Row(
            modifier = Modifier.padding(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            AsyncImage(
                model = ImageRequest.Builder(LocalContext.current)
                    // ✅ Fix: replace picUrl with the correct field name from your FoodModel
                    .data(item.imagePath).crossfade(true).build(),
                contentDescription = item.title,
                contentScale = ContentScale.Crop,
                modifier = Modifier.size(60.dp).clip(RoundedCornerShape(10.dp))
            )
            Spacer(Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(item.title, color = Color.White,
                    fontWeight = FontWeight.Bold, fontSize = 15.sp)
                Text("Qty: ${item.numberInCart}", color = Color.Gray, fontSize = 13.sp)
                Text("₹${"%.2f".format(item.price * item.numberInCart)}",
                    color = Orange, fontSize = 14.sp, fontWeight = FontWeight.SemiBold)
            }
            IconButton(onClick = onDelete) {
                Icon(Icons.Default.Delete, contentDescription = "Delete",
                    tint = Color.Red, modifier = Modifier.size(22.dp))
            }
        }
    }
}

fun placeOrder(
    cartItems: List<FoodModel>,   // changed ArrayList → List
    totalPrice: Double
    // removed unused 'context' parameter
) {
    val uid = FirebaseAuth.getInstance().currentUser?.uid ?: return
    val db  = FirebaseDatabase.getInstance().reference

    val orderItems = cartItems.map { food ->
        mapOf(
            "title"    to food.title,
            "price"    to food.price,
            "quantity" to food.numberInCart,
            // ✅ Fix: replace picUrl with the correct field name from your FoodModel
            "picUrl"   to food.imagePath
        )
    }

    val order = hashMapOf<String, Any>(
        "userId"     to uid,
        "items"      to orderItems,
        "totalPrice" to totalPrice,
        "status"     to "pending",
        "timestamp"  to System.currentTimeMillis()
    )

    db.child("orders").child(uid).push().setValue(order)
}