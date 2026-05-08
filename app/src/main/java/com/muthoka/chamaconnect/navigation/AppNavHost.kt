package com.muthoka.chamaconnect.navigation



import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.NavType
import androidx.navigation.navArgument
import com.muthoka.chamaconnect.ui.theme.screens.dashboard.DashboardScreen
import com.muthoka.chamaconnect.ui.theme.screens.createchama.CreateChamaScreen
import com.muthoka.chamaconnect.ui.theme.screens.home.HomeScreen
import com.muthoka.chamaconnect.ui.theme.screens.login.LoginScreen
import com.muthoka.chamaconnect.ui.theme.screens.splash.SplashScreen

@Composable
fun AppNavHost(modifier: Modifier = Modifier,
               navController: NavHostController = rememberNavController(),
               startDestination: String=ROUTE_SPLASH
) {
    NavHost(
        modifier = modifier, navController = navController,
        startDestination = startDestination
    ) {
        composable(ROUTE_SPLASH) {
            SplashScreen(navController)
        }
        composable(ROUTE_HOME) {
            HomeScreen(navController)
        }
        composable(ROUTE_CREATECHAMA) {
            CreateChamaScreen(navController)

        }
        composable(ROUTE_LOGIN) {
            LoginScreen(navController)
        }
        composable(
            ROUTE_DASHBOARD,
            arguments = listOf(
                navArgument("chamaName") { type = NavType.StringType },
                navArgument("userPhone") { type = NavType.StringType }
            )
        ) { backStackEntry ->
            val chamaName = backStackEntry.arguments?.getString("chamaName") ?: ""
            val userPhone = backStackEntry.arguments?.getString("userPhone") ?: ""
            DashboardScreen(navController, chamaName, userPhone)
        }
    }
}