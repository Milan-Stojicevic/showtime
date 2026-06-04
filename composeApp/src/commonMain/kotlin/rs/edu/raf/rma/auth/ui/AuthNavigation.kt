package rs.edu.raf.rma.auth.ui

import androidx.navigation.NavGraphBuilder
import androidx.navigation.NavHostController
import androidx.navigation.compose.composable
import rs.edu.raf.rma.auth.ui.login.LoginScreen
import rs.edu.raf.rma.auth.ui.register.RegisterScreen

const val AUTH_ROUTE = "auth/landing"
private const val LOGIN_ROUTE = "auth/login"
private const val REGISTER_ROUTE = "auth/register"

fun NavGraphBuilder.authNavGraph(
    navController: NavHostController,
    onAuthSuccess: () -> Unit,
) {
    composable(AUTH_ROUTE) {
        AuthLandingScreen(
            onLoginClick = { navController.navigate(LOGIN_ROUTE) },
            onRegisterClick = { navController.navigate(REGISTER_ROUTE) },
        )
    }
    composable(LOGIN_ROUTE) {
        LoginScreen(
            onLoginSuccess = onAuthSuccess,
            onNavigateBack = { navController.navigateUp() },
            onNavigateToRegister = {
                navController.navigate(REGISTER_ROUTE) {
                    popUpTo(LOGIN_ROUTE) { inclusive = true }
                }
            },
        )
    }
    composable(REGISTER_ROUTE) {
        RegisterScreen(
            onRegisterSuccess = onAuthSuccess,
            onNavigateBack = { navController.navigateUp() },
            onNavigateToLogin = {
                navController.navigate(LOGIN_ROUTE) {
                    popUpTo(REGISTER_ROUTE) { inclusive = true }
                }
            },
        )
    }
}
