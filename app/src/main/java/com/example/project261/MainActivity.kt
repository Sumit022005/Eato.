package com.example.project261

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.livedata.observeAsState
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavBackStackEntry
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.project261.screen.ItemsList.ItemsListScreen
import com.example.project261.screen.admin.AdminDashboardScreen
import com.example.project261.screen.auth.AuthViewModel
import com.example.project261.screen.auth.LoginScreen
import com.example.project261.screen.auth.RegisterScreen
import com.example.project261.screen.cart.CartScreen
import com.example.project261.screen.dashboard.MainScreen
import com.example.project261.screen.detailFood.DetailScreen
import com.example.project261.screen.order.OrderScreen
import com.example.project261.screen.owner.OwnerDashboardScreen
import com.example.project261.screen.profile.ProfileScreen
import com.example.project261.ui.theme.navigation.Screen
import com.uilover.project261.Helper.ManagmentCart

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent { AppNavHost() }
    }
}

@Composable
fun AppNavHost() {
    val navController = rememberNavController()
    val vm: MainViewModel = viewModel()
    val authViewModel: AuthViewModel = viewModel()

    NavHost(navController = navController, startDestination = Screen.Login.route) {

        composable(Screen.Login.route) {
            LoginScreen(
                authViewModel        = authViewModel,
                onNavigateToRegister = { navController.navigate(Screen.Register.route) },
                onLoginSuccess       = { role ->
                    val dest = when (role) {
                        "owner" -> Screen.OwnerDashboard.route
                        "admin" -> Screen.AdminDashboard.route
                        else    -> Screen.Home.route
                    }
                    navController.navigate(dest) {
                        popUpTo(Screen.Login.route) { this.inclusive = true }
                    }
                }
            )
        }

        composable(Screen.Register.route) {
            RegisterScreen(
                authViewModel     = authViewModel,
                onNavigateToLogin = { navController.popBackStack() },
                onRegisterSuccess = { role ->
                    val dest = when (role) {
                        "owner" -> Screen.OwnerDashboard.route
                        "admin" -> Screen.AdminDashboard.route
                        else    -> Screen.Home.route
                    }
                    navController.navigate(dest) {
                        popUpTo(Screen.Login.route) { this.inclusive = true }
                    }
                }
            )
        }

        composable(Screen.OwnerDashboard.route) {
            OwnerDashboardScreen(
                onLogout = {
                    authViewModel.logout()
                    navController.navigate(Screen.Login.route) {
                        popUpTo(0) { this.inclusive = true }
                    }
                },
                onOpenProfile = { navController.navigate(Screen.Profile.route) }
            )
        }

        composable(Screen.AdminDashboard.route) {
            AdminDashboardScreen(
                onLogout = {
                    authViewModel.logout()
                    navController.navigate(Screen.Login.route) {
                        popUpTo(0) { this.inclusive = true }
                    }
                }
            )
        }

        composable(Screen.Home.route) {
            MainScreen(
                viewModel     = vm,
                onOpenItems   = { id, title ->
                    navController.navigate(Screen.Items.createRoute(id, title))
                },
                onOpenDetail  = { food ->
                    vm.selectFood(food)
                    navController.navigate(Screen.Detail.route)
                },
                onOpenProfile = { navController.navigate(Screen.Profile.route) },
                onOpenCart    = { navController.navigate(Screen.Cart.route) },
                onOpenOrder   = { navController.navigate(Screen.Order.route) }
            )
        }

        composable(
            route     = Screen.Items.route,
            arguments = listOf(
                navArgument("id")    { type = NavType.StringType },
                navArgument("title") { type = NavType.StringType }
            )
        ) { backStackEntry: NavBackStackEntry ->
            val id    = backStackEntry.arguments?.getString("id")    ?: ""
            val title = backStackEntry.arguments?.getString("title") ?: ""
            ItemsListScreen(
                viewModel    = vm, id = id, title = title,
                onBackClick  = { navController.popBackStack() },
                onOpenDetail = { foodModel ->
                    vm.selectFood(foodModel)
                    navController.navigate(Screen.Detail.route)
                }
            )
        }

        composable(Screen.Detail.route) {
            val food by vm.selectedFood.observeAsState()
            if (food == null) return@composable
            DetailScreen(
                item             = food!!,
                onBackClick      = { navController.navigateUp() },
                onAddToCartClick = {},
                viewModel        = vm,
                onOpenDetail     = { nextFood ->
                    vm.selectFood(nextFood)
                    navController.navigate(Screen.Detail.route)
                },
                managmentCart = ManagmentCart(LocalContext.current)
            )
        }

        composable(Screen.Profile.route) {
            ProfileScreen(
                onLogout = {
                    authViewModel.logout()
                    navController.navigate(Screen.Login.route) {
                        popUpTo(0) { this.inclusive = true }
                    }
                }
            )
        }

        composable(Screen.Cart.route) {
            CartScreen(
                onOrderPlaced = {
                    navController.navigate(Screen.Order.route) {
                        popUpTo(Screen.Cart.route) { this.inclusive = true }
                    }
                }
            )
        }

        composable(Screen.Order.route) {
            OrderScreen()
        }
    }
}