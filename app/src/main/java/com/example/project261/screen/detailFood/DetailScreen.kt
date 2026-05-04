package com.example.project261.screen.detailFood

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.colorResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.project261.MainViewModel
import com.example.project261.R
import com.example.project261.domain.FoodModel
import com.uilover.project261.Helper.ManagmentCart

@Composable
fun DetailScreen(
    item: FoodModel,
    onBackClick: () -> Unit,
    onAddToCartClick: () -> Unit,
    viewModel: MainViewModel,
    onOpenDetail: (FoodModel) -> Unit,
    managmentCart: ManagmentCart
) {
    var numberInCart by remember { mutableIntStateOf(item.numberInCart) }

    BackHandler(enabled = true) {
        viewModel.selectFood(null)
        onBackClick()
    }

    // ✅ Box: scrollable content on top, footer pinned at bottom
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(colorResource(R.color.black2))
    ) {
        // Scrollable content — padding bottom = footer height (60dp) + its own 16dp padding = ~92dp
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(bottom = 92.dp)
        ) {
            HeaderSection(
                item = item,
                onBackClick = {
                    viewModel.selectFood(null)
                    onBackClick()
                }
            )

            TitleNumberRow(
                item = item,
                numberInCart = numberInCart,
                onIncrement = {
                    numberInCart++
                    item.numberInCart = numberInCart
                },
                onDecrement = {
                    if (numberInCart > 1) {
                        numberInCart--
                        item.numberInCart = numberInCart
                    }
                }
            )

            Text(
                text = "$${item.price}",
                fontSize = 22.sp,
                fontWeight = FontWeight.Bold,
                color = Color.White,
                modifier = Modifier.padding(horizontal = 16.dp)
            )

            RowDetail(item)
            DescriptionSection(item.description)
            RecommendedList(
                viewModel = viewModel,
                onItemClick = onOpenDetail
            )
        }

        // ✅ Footer always visible at bottom, never cuts content
        FooterSection(
            onAddToCartClick = {
                managmentCart.insertItem(item)
                onAddToCartClick()
            },
            totalPrice = (item.price * numberInCart),
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .fillMaxWidth()
                .navigationBarsPadding()  // handles gesture nav bar
        )
    }
}