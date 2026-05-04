package com.example.project261.ui.theme.navigation

sealed class Screen(val route: String) {
    object Login          : Screen("login")
    object Register       : Screen("register")
    object Home           : Screen("home")
    object Detail         : Screen("detail")
    object OwnerDashboard : Screen("owner_dashboard")
    object AdminDashboard : Screen("admin_dashboard")
    object Profile        : Screen("profile")
    object Cart           : Screen("cart")
    object Order          : Screen("order")

    object Items : Screen("items/{id}/{title}") {
        fun createRoute(id: String, title: String): String {
            return "items/$id/${java.net.URLEncoder.encode(title, Charsets.UTF_8.name())}"
        }
    }
}