package com.example.project261.screen.dashboard

import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.res.colorResource
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.tooling.preview.Preview
import com.example.project261.R

data class BottomMenuItem(
    val label: String,
    val iconRes: Int        // ✅ Int resource ID instead of Painter
)

fun prepareBottomMenu(): List<BottomMenuItem> {
    return listOf(
        BottomMenuItem(label = "Home",     iconRes = R.drawable.btn_1),
        BottomMenuItem(label = "Cart",     iconRes = R.drawable.btn_2),
        BottomMenuItem(label = "Favorite", iconRes = R.drawable.btn_3),
        BottomMenuItem(label = "Order",    iconRes = R.drawable.btn_4),
        BottomMenuItem(label = "Profile",  iconRes = R.drawable.btn_5)
    )
}
@Composable
fun MyBottomBar(
    selectedTab: Int = 0,
    onTabSelected: (Int) -> Unit = {},
    onOpenCart: () -> Unit = {},
    onOpenOrder: () -> Unit = {},
    onOpenProfile: () -> Unit = {}
) {
    val navItems = listOf(
        Pair("Home",     R.drawable.btn_1),
        Pair("Cart",     R.drawable.btn_2),
        Pair("Favorite", R.drawable.btn_3),
        Pair("Order",    R.drawable.btn_4),
        Pair("Profile",  R.drawable.btn_5)
    )

    NavigationBar(containerColor = colorResource(R.color.black3)) {
        navItems.forEachIndexed { index, (label, icon) ->
            NavigationBarItem(
                selected = selectedTab == index,
                onClick  = {
                    onTabSelected(index)
                    when (index) {
                        1 -> onOpenCart()
                        3 -> onOpenOrder()
                        4 -> onOpenProfile()
                        else -> {}  // 0=Home, 2=Favorite handled by MainScreen
                    }
                },
                icon  = { Icon(painterResource(icon), contentDescription = label) },
                label = { Text(label) },
                colors = NavigationBarItemDefaults.colors(
                    selectedIconColor   = colorResource(R.color.orange),
                    selectedTextColor   = colorResource(R.color.orange),
                    unselectedIconColor = colorResource(R.color.white),
                    unselectedTextColor = colorResource(R.color.white),
                    indicatorColor      = colorResource(R.color.black3)
                )
            )
        }
    }
}