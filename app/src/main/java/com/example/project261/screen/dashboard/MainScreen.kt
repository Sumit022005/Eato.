package com.example.project261.screen.dashboard

import com.example.project261.MainViewModel
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.grid.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.livedata.observeAsState
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.colorResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.project261.R
import com.example.project261.domain.FoodModel
import com.example.project261.screen.wishlist.WishlistScreen

@Composable
fun MainScreen(
    viewModel: MainViewModel,
    onOpenItems: (id: String, title: String) -> Unit,
    onOpenDetail: (FoodModel) -> Unit,
    onOpenProfile: () -> Unit = {},
    onOpenCart: () -> Unit = {},
    onOpenOrder: () -> Unit = {}
) {
    val categories by viewModel.categories.observeAsState(emptyList())
    val bestFood   by viewModel.bestFood.observeAsState(emptyList())

    val showCategoryLoading = categories.isEmpty()
    val showBestFoodLoading = bestFood.isEmpty()

    var searchText    by rememberSaveable { mutableStateOf("") }
    // ✅ Track which tab is active (0=Home, 1=Cart, 2=Favorite, 3=Order, 4=Profile)
    var selectedTab   by rememberSaveable { mutableIntStateOf(0) }

    Scaffold(
        bottomBar = {
            MyBottomBar(
                selectedTab   = selectedTab,
                onTabSelected = { tab -> selectedTab = tab },
                onOpenCart    = onOpenCart,
                onOpenOrder   = onOpenOrder,
                onOpenProfile = onOpenProfile
            )
        }
    ) { paddingValues ->

        // ✅ Show WishlistScreen when Favorite tab selected
        if (selectedTab == 2) {
            WishlistScreen(
                onOpenDetail = { food ->
                    onOpenDetail(food)
                }
            )
            return@Scaffold
        }

        // Home tab content
        LazyVerticalGrid(
            columns             = GridCells.Fixed(2),
            modifier            = Modifier
                .fillMaxSize()
                .background(colorResource(R.color.black2))
                .padding(paddingValues),
            contentPadding      = PaddingValues(8.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalArrangement   = Arrangement.spacedBy(12.dp)
        ) {
            item(span = { GridItemSpan(2) }) {
                TopBar(
                    searchText     = searchText,
                    onSearchChange = { searchText = it }
                )
            }

            item(span = { GridItemSpan(2) }) {
                CategorySection(
                    categories          = categories,
                    showCategoryLoading = showCategoryLoading,
                    onCategoryClick     = { cat -> onOpenItems(cat.id.toString(), cat.name) }
                )
            }

            item(span = { GridItemSpan(2) }) {
                Text(
                    text       = "Food for you",
                    color      = colorResource(R.color.white),
                    fontSize   = 16.sp,
                    fontWeight = FontWeight.Bold,
                    modifier   = Modifier.padding(start = 16.dp, top = 8.dp)
                )
            }

            if (showBestFoodLoading) {
                item(span = { GridItemSpan(2) }) {
                    Box(
                        modifier         = Modifier.fillMaxWidth().height(200.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        CircularProgressIndicator(color = colorResource(R.color.orange))
                    }
                }
            } else {
                items(bestFood) { food ->
                    FoodItemCardGrid(
                        item    = food,
                        onClick = { onOpenDetail(food) }
                    )
                }
            }
        }
    }
}