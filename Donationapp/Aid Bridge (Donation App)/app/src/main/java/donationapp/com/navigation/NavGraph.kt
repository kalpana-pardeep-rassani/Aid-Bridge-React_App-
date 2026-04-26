package donationapp.com.navigation

import androidx.compose.runtime.Composable
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import donationapp.com.viewmodel.MainViewModel
import donationapp.com.ui.screens.*

sealed class Screen(val route: String) {
    object Splash : Screen("splash")
    object Login : Screen("login")
    object DonorDashboard : Screen("donor_dashboard")
    object BeneficiaryDashboard : Screen("beneficiary_dashboard")
    object ShopkeeperDashboard : Screen("shopkeeper_dashboard")
    object AdminDashboard : Screen("admin_dashboard")
}

@Composable
fun NavGraph(navController: NavHostController, viewModel: MainViewModel) {
    NavHost(navController = navController, startDestination = Screen.Splash.route) {
        composable(Screen.Splash.route) {
            SplashScreen(navController)
        }
        composable(Screen.Login.route) {
            LoginScreen(navController, viewModel)
        }
        composable(Screen.DonorDashboard.route) {
            DonorDashboard(navController, viewModel)
        }
        composable(Screen.BeneficiaryDashboard.route) {
            BeneficiaryDashboard(navController, viewModel)
        }
        composable(Screen.ShopkeeperDashboard.route) {
            ShopkeeperDashboard(navController, viewModel)
        }
        composable(Screen.AdminDashboard.route) {
            AdminDashboard(navController, viewModel)
        }
    }
}
