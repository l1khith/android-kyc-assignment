package com.l1kiiiiii.signzy.presentation.common

sealed class Screen(val route: String) {
    object Accounts : Screen("accounts")
    object AccountDetail : Screen("account_detail/{customerId}") {
        fun createRoute(customerId: Int) = "account_detail/$customerId"
    }
    object Camera : Screen("camera/{customerId}") {
        fun createRoute(customerId: Int) = "camera/$customerId"
    }
}
