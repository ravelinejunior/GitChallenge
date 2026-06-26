package com.raveline.gitclonemindera.ui.navigation

import androidx.compose.runtime.Composable
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.raveline.gitclonemindera.ui.details.DetailsScreen
import com.raveline.gitclonemindera.ui.repositories.RepositoriesScreen
import com.raveline.gitclonemindera.ui.splash.SplashScreen

@Composable
fun GithubNavGraph(
    navController: NavHostController = rememberNavController(),
) {
    NavHost(navController = navController, startDestination = Destination.Splash) {

        composable<Destination.Splash> {
            SplashScreen(
                onTimeout = {
                    navController.navigate(Destination.Repositories) {
                        popUpTo(Destination.Splash) { inclusive = true }
                    }
                },
            )
        }

        composable<Destination.Repositories> {
            RepositoriesScreen(
                onRepositoryClick = { repoId ->
                    navController.navigate(Destination.Details(repoId))
                },
            )
        }

        composable<Destination.Details> {
            DetailsScreen(onBack = { navController.popBackStack() })
        }
    }
}
