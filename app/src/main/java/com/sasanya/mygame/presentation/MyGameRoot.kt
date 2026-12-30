package com.sasanya.mygame.presentation

import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.sasanya.mygame.di.AppContainer
import com.sasanya.mygame.presentation.feed.FeedScreen
import com.sasanya.mygame.presentation.feed.FeedViewModel
import com.sasanya.mygame.presentation.mypets.MyPetsScreen
import com.sasanya.mygame.presentation.mypets.MyPetsViewModel
import com.sasanya.mygame.presentation.navigation.AppDestination
import com.sasanya.mygame.presentation.petedit.PetEditorScreen
import com.sasanya.mygame.presentation.petedit.PetEditorViewModel
import com.sasanya.mygame.presentation.profile.ProfileScreen
import com.sasanya.mygame.presentation.profile.ProfileViewModel
import com.sasanya.mygame.presentation.rating.RatingScreen
import com.sasanya.mygame.presentation.rating.RatingViewModel
import com.sasanya.mygame.presentation.registration.RegistrationScreen
import com.sasanya.mygame.presentation.registration.RegistrationViewModel

private const val CREATE_PET_ROUTE = "pet_create"
private const val PET_DETAIL_ROUTE = "pet_detail/{petId}"

@Composable
fun MyGameRoot(container: AppContainer) {
    val profile by container.observeProfileUseCase().collectAsStateWithLifecycle(initialValue = null)
    val currentProfile = profile
    if (currentProfile == null) {
        return
    }
    if (!currentProfile.registered) {
        val viewModel: RegistrationViewModel = viewModel(
            factory = RegistrationViewModel.factory(container),
        )
        RegistrationScreen(viewModel = viewModel)
        return
    }

    val navController = rememberNavController()
    val backStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = backStackEntry?.destination?.route
    val showBottomBar = currentRoute in AppDestination.entries.map { it.route }

    Scaffold(
        bottomBar = {
            if (showBottomBar) {
                NavigationBar {
                    AppDestination.entries.forEach { destination ->
                        NavigationBarItem(
                            selected = currentRoute == destination.route,
                            onClick = {
                                navController.navigate(destination.route) {
                                    popUpTo(navController.graph.findStartDestination().id) {
                                        saveState = true
                                    }
                                    launchSingleTop = true
                                    restoreState = true
                                }
                            },
                            icon = { Icon(destination.icon, contentDescription = destination.label) },
                            label = { Text(destination.label) },
                        )
                    }
                }
            }
        },
    ) { innerPadding ->
        NavHost(
            navController = navController,
            startDestination = AppDestination.Feed.route,
            modifier = Modifier.padding(innerPadding),
        ) {
            composable(AppDestination.Feed.route) {
                val viewModel: FeedViewModel = viewModel(
                    factory = FeedViewModel.factory(container),
                )
                FeedScreen(viewModel = viewModel)
            }
            composable(AppDestination.Rating.route) {
                val viewModel: RatingViewModel = viewModel(
                    factory = RatingViewModel.factory(container),
                )
                RatingScreen(viewModel = viewModel)
            }
            composable(AppDestination.MyPets.route) {
                val viewModel: MyPetsViewModel = viewModel(
                    factory = MyPetsViewModel.factory(container),
                )
                MyPetsScreen(
                    viewModel = viewModel,
                    onAddPet = { navController.navigate(CREATE_PET_ROUTE) },
                    onOpenPet = { petId -> navController.navigate("pet_detail/$petId") },
                )
            }
            composable(AppDestination.Profile.route) {
                val viewModel: ProfileViewModel = viewModel(
                    factory = ProfileViewModel.factory(container),
                )
                ProfileScreen(viewModel = viewModel)
            }
            composable(CREATE_PET_ROUTE) {
                val viewModel: PetEditorViewModel = viewModel(
                    factory = PetEditorViewModel.factory(container, petId = null),
                )
                PetEditorScreen(
                    viewModel = viewModel,
                    onBack = { navController.popBackStack() },
                )
            }
            composable(
                route = PET_DETAIL_ROUTE,
                arguments = listOf(navArgument("petId") { type = NavType.StringType }),
            ) { entry ->
                val petId = entry.arguments?.getString("petId")
                val viewModel: PetEditorViewModel = viewModel(
                    factory = PetEditorViewModel.factory(container, petId = petId),
                )
                PetEditorScreen(
                    viewModel = viewModel,
                    onBack = { navController.popBackStack() },
                )
            }
        }
    }
}
