package com.example.project261.screen.wishlist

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
import com.example.project261.Helper.WishlistManager
import com.example.project261.domain.FoodModel

private val Orange   = Color(0xFFFFA500)
private val BgDark   = Color(0xFF1C1C1C)
private val CardDark = Color(0xFF2A2A2A)

@Composable
fun WishlistScreen(
    onOpenDetail: (FoodModel) -> Unit = {}
) {
    val context         = LocalContext.current
    val wishlistManager = remember { WishlistManager(context) }

    // Load wishlist - refresh whenever screen is shown
    var wishlistItems by remember { mutableStateOf(wishlistManager.getWishlist()) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(BgDark)
            .statusBarsPadding()
    ) {
        Text(
            "My Wishlist ❤️",
            color      = Color.White,
            fontSize   = 22.sp,
            fontWeight = FontWeight.Bold,
            modifier   = Modifier.padding(16.dp)
        )

        if (wishlistItems.isEmpty()) {
            Box(
                modifier           = Modifier.fillMaxSize(),
                contentAlignment   = Alignment.Center
            ) {
                Text(
                    "Koi favorite item nahi hai.\nHeart button dabao kisi item pe!",
                    color     = Color.Gray,
                    fontSize  = 15.sp,
                    textAlign = androidx.compose.ui.text.style.TextAlign.Center
                )
            }
        } else {
            LazyColumn(
                modifier        = Modifier.fillMaxSize().padding(horizontal = 16.dp),
                verticalArrangement   = Arrangement.spacedBy(10.dp),
                contentPadding  = PaddingValues(vertical = 8.dp)
            ) {
                itemsIndexed(wishlistItems) { index, food ->
                    WishlistItemCard(
                        food     = food,
                        onClick  = { onOpenDetail(food) },
                        onRemove = {
                            wishlistManager.removeFromWishlist(food)
                            wishlistItems = wishlistManager.getWishlist()
                        }
                    )
                }
            }
        }
    }
}

@Composable
fun WishlistItemCard(
    food: FoodModel,
    onClick: () -> Unit,
    onRemove: () -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape    = RoundedCornerShape(12.dp),
        colors   = CardDefaults.cardColors(containerColor = CardDark),
        onClick  = onClick
    ) {
        Row(
            modifier          = Modifier.padding(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            AsyncImage(
                model = ImageRequest.Builder(LocalContext.current)
                    .data(food.imagePath).crossfade(true).build(),
                contentDescription = food.title,
                contentScale       = ContentScale.Crop,
                modifier           = Modifier
                    .size(65.dp)
                    .clip(RoundedCornerShape(10.dp))
            )
            Spacer(Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    food.title,
                    color      = Color.White,
                    fontWeight = FontWeight.Bold,
                    fontSize   = 15.sp
                )
                Text(
                    "⭐ ${food.star}",
                    color    = Color.Gray,
                    fontSize = 13.sp
                )
                Text(
                    "$${food.price}",
                    color      = Orange,
                    fontSize   = 14.sp,
                    fontWeight = FontWeight.SemiBold
                )
            }
            // Remove from wishlist
            IconButton(onClick = onRemove) {
                Icon(
                    Icons.Default.Delete,
                    contentDescription = "Remove",
                    tint               = Color.Red,
                    modifier           = Modifier.size(22.dp)
                )
            }
        }
    }
}