package rs.edu.raf.rma.navigation

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import org.koin.compose.koinInject
import org.koin.compose.viewmodel.koinViewModel
import rs.edu.raf.rma.auth.ui.AUTH_ROUTE
import rs.edu.raf.rma.auth.ui.authNavGraph
import rs.edu.raf.rma.core.auth.AuthStore
import rs.edu.raf.rma.core.auth.model.AuthState
import rs.edu.raf.rma.splash.BootState
import rs.edu.raf.rma.splash.SplashScreen
import rs.edu.raf.rma.splash.SplashViewModel

private const val HOME_ROUTE = "home"

@Composable
fun AppNavigation() {
    val splashViewModel: SplashViewModel = koinViewModel()
    val bootState by splashViewModel.bootState.collectAsState()

    val authStore: AuthStore = koinInject()
    val authState by authStore.authState.collectAsState()

    when (bootState) {
        BootState.Loading -> SplashScreen()
        is BootState.Failed -> SplashScreen()
        BootState.Success -> {
            when (authState) {
                AuthState.Loading -> SplashScreen()
                AuthState.Unauthenticated -> AuthFlow()
                is AuthState.Authenticated -> MainFlow()
            }
        }
    }
}

@Composable
private fun AuthFlow() {
    val navController = rememberNavController()
    NavHost(navController = navController, startDestination = AUTH_ROUTE) {
        authNavGraph(
            navController = navController,
            onAuthSuccess = { /* AuthStore.authState update triggers recompose to MainFlow */ },
        )
    }
}

@Composable
private fun MainFlow() {
    val navController = rememberNavController()
    NavHost(navController = navController, startDestination = HOME_ROUTE) {
        composable(HOME_ROUTE) {
            // Placeholder — biće zamenjeno glavnom navigacijom sa tabovima
            Box(
                modifier = Modifier.fillMaxSize(),
                contentAlignment = Alignment.Center,
            ) {
                Text("Home — coming soon")
            }
        }
    }
}
