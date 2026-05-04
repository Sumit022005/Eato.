package com.example.project261.screen.detailFood

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.constraintlayout.compose.ConstraintLayout
import coil.compose.rememberAsyncImagePainter
import com.example.project261.Helper.WishlistManager
import com.example.project261.R
import com.example.project261.domain.FoodModel

@Composable
fun HeaderSection(
    item: FoodModel,
    onBackClick: () -> Unit = {}
) {
    val context = LocalContext.current
    val wishlistManager = remember { WishlistManager(context) }

    // Check current wishlist state
    var isFavorite by remember { mutableStateOf(wishlistManager.isInWishlist(item)) }

    ConstraintLayout(
        modifier = Modifier
            .fillMaxWidth()
            .padding(bottom = 16.dp)
    ) {
        val (back, fav, mainImage, arc) = createRefs()

        Image(
            painter = rememberAsyncImagePainter(model = item.imagePath),
            contentDescription = null,
            contentScale = ContentScale.Crop,
            modifier = Modifier
                .fillMaxWidth()
                .height(400.dp)
                .clip(RoundedCornerShape(bottomStart = 30.dp, bottomEnd = 30.dp))
                .constrainAs(mainImage) {
                    top.linkTo(parent.top)
                    start.linkTo(parent.start)
                    end.linkTo(parent.end)
                }
        )

        BackButton(
            onBackClick, Modifier.constrainAs(back) {
                top.linkTo(parent.top)
                start.linkTo(parent.start)
            }
        )

        // ✅ Heart button - now toggles wishlist
        FavoriteButton(
            isFavorite = isFavorite,
            onClick = {
                isFavorite = wishlistManager.toggleWishlist(item)
            },
            modifier = Modifier.constrainAs(fav) {
                top.linkTo(parent.top)
                end.linkTo(parent.end)
            }
        )

        Image(
            painter = painterResource(R.drawable.arc),
            contentDescription = null,
            modifier = Modifier.constrainAs(arc) {
                bottom.linkTo(parent.bottom)
                start.linkTo(parent.start)
                end.linkTo(parent.end)
            }
        )
    }
}

@Composable
private fun BackButton(onClick: () -> Unit, modifier: Modifier = Modifier) {
    Image(
        painter = painterResource(R.drawable.back),
        contentDescription = "Back",
        modifier = modifier
            .padding(start = 16.dp, top = 48.dp)
            .clickable { onClick() }
    )
}

@Composable
private fun FavoriteButton(
    isFavorite: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Image(
        painter = painterResource(R.drawable.fav_icon),
        contentDescription = "Wishlist",
        // ✅ Red when favorited, white/default when not
        colorFilter = if (isFavorite) ColorFilter.tint(Color.Red) else null,
        modifier = modifier
            .padding(end = 16.dp, top = 48.dp)
            .size(36.dp)
            .clickable { onClick() }
    )
}

@Preview
@Composable
fun HeaderSectionPreview() {
    val item = FoodModel().apply {
        title = "Pizza"
        imagePath = ""
        price = 8.99
        star = 4.5
        timeValue = 15
    }
    HeaderSection(item)
}