package com.l1kiiiiii.signzy

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.l1kiiiiii.signzy.presentation.accountdetail.AccountDetailScreen
import com.l1kiiiiii.signzy.presentation.accounts.AccountsScreen
import com.l1kiiiiii.signzy.presentation.camera.CameraScreen
import com.l1kiiiiii.signzy.presentation.common.Screen
import com.l1kiiiiii.signzy.presentation.common.ThemeViewModel
import com.l1kiiiiii.signzy.presentation.common.theme.SignzyTheme
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class MainActivity : ComponentActivity() {

    private val themeViewModel: ThemeViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            val isDarkThemePref by themeViewModel.isDarkTheme.collectAsState()
            val systemDarkTheme = isSystemInDarkTheme()
            val useDarkTheme = isDarkThemePref ?: systemDarkTheme

            SignzyTheme(darkTheme = useDarkTheme) {
                val navController = rememberNavController()
                NavHost(
                    navController = navController,
                    startDestination = Screen.Accounts.route
                ) {
                    composable(route = Screen.Accounts.route) {
                        AccountsScreen(
                            onNavigateToDetail = { customerId ->
                                navController.navigate(Screen.AccountDetail.createRoute(customerId))
                            },
                            themeViewModel = themeViewModel
                        )
                    }
                    composable(
                        route = Screen.AccountDetail.route,
                        arguments = listOf(
                            navArgument("customerId") { type = NavType.IntType }
                        )
                    ) {
                        AccountDetailScreen(
                            onBackClick = {
                                navController.popBackStack()
                            },
                            onNavigateToCamera = { customerId ->
                                navController.navigate(Screen.Camera.createRoute(customerId))
                            }
                        )
                    }
                    composable(
                        route = Screen.Camera.route,
                        arguments = listOf(
                            navArgument("customerId") { type = NavType.IntType }
                        )
                    ) {
                        CameraScreen(
                            onBackClick = {
                                navController.popBackStack()
                            },
                            onKycVerifiedSuccess = {
                                // Pop back to Accounts (and pop the intermediate details stack so that it refreshes completely)
                                navController.popBackStack(Screen.Accounts.route, false)
                            }
                        )
                    }
                }
            }
        }
    }
}