package com.example.varsitylegae.navigation

import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.varsitylegae.ui.AppViewModelProvider
import androidx.navigation.NavType
import androidx.navigation.navArgument
import com.example.varsitylegae.ui.screens.AddPropertyScreen
import com.example.varsitylegae.ui.screens.AuthViewModel
import com.example.varsitylegae.ui.screens.CameraCaptureScreen
import com.example.varsitylegae.ui.screens.HomeScreen
import com.example.varsitylegae.ui.screens.HomeViewModel
import com.example.varsitylegae.ui.screens.LoginScreen
import com.example.varsitylegae.ui.screens.MapScreen
import com.example.varsitylegae.ui.screens.MyListingsScreen
import com.example.varsitylegae.ui.screens.ProfileScreen
import com.example.varsitylegae.ui.screens.PropertyDetailScreen
import com.example.varsitylegae.ui.screens.RegisterScreen
import com.example.varsitylegae.ui.screens.SavedPropertiesScreen

@Composable
fun NavGraph(navController: NavHostController) {
    val authViewModel: AuthViewModel = viewModel(factory = AppViewModelProvider.Factory)
    val isAuthenticated by authViewModel.isAuthenticated.collectAsStateWithLifecycle()

    NavHost(
        navController = navController,
        startDestination = Screen.Home.route
    ) {
        composable(route = Screen.Home.route) {
            LaunchedEffect(isAuthenticated) {
                if (!isAuthenticated) {
                    navController.navigate(Screen.Login.route) {
                        popUpTo(Screen.Home.route) { inclusive = true }
                    }
                }
            }
            if (isAuthenticated) {
                HomeScreen(
                    viewModel = viewModel<HomeViewModel>(factory = AppViewModelProvider.Factory),
                    onNavigateToAddProperty = { navController.navigate(Screen.AddProperty.route) },
                    onNavigateToMap = { navController.navigate(Screen.Map.route) },
                    onNavigateToProfile = { navController.navigate(Screen.Profile.route) },
                    onPropertyClick = { propertyId ->
                        navController.navigate(Screen.PropertyDetail.createRoute(propertyId))
                    }
                )
            }
        }
        composable(route = Screen.Login.route) {
            LoginScreen(
                uiState = authViewModel.uiState,
                onLoginClick = { email, password ->
                    authViewModel.login(email, password)
                },
                onNavigateToRegister = {
                    authViewModel.resetUiState()
                    navController.navigate(Screen.Register.route)
                }
            )
            LaunchedEffect(isAuthenticated) {
                if (isAuthenticated) {
                    navController.navigate(Screen.Home.route) {
                        popUpTo(Screen.Login.route) { inclusive = true }
                    }
                }
            }
        }
        composable(route = Screen.Register.route) {
            RegisterScreen(
                uiState = authViewModel.uiState,
                onRegisterClick = { name, surname, school, email, password, role ->
                    authViewModel.register(name, surname, school, email, password, role)
                },
                onNavigateToLogin = {
                    authViewModel.resetUiState()
                    navController.navigate(Screen.Login.route)
                }
            )
            LaunchedEffect(isAuthenticated) {
                if (isAuthenticated) {
                    navController.navigate(Screen.Home.route) {
                        popUpTo(Screen.Register.route) { inclusive = true }
                    }
                }
            }
        }
        composable(
            route = Screen.PropertyDetail.route,
            arguments = listOf(navArgument("propertyId") { type = NavType.IntType })
        ) {
            PropertyDetailScreen(
                onNavigateBack = { navController.popBackStack() }
            )
        }
        composable(route = Screen.AddProperty.route) {
            val viewModel: HomeViewModel = viewModel(factory = AppViewModelProvider.Factory)
            AddPropertyScreen(
                onNavigateBack = { navController.popBackStack() },
                onSaveClick = { property ->
                    viewModel.addProperty(property)
                },
                onOpenCamera = { navController.navigate(Screen.CameraCapture.route) },
                navController = navController
            )
        }
        composable(route = Screen.CameraCapture.route) {
            CameraCaptureScreen(
                onImageCaptured = { uri ->
                    navController.previousBackStackEntry
                        ?.savedStateHandle
                        ?.set("capturedImageUri", uri.toString())
                    navController.popBackStack()
                },
                onError = { /* Handle error */ }
            )
        }
        composable(route = Screen.Profile.route) {
            ProfileScreen(
                onNavigateToSaved = { navController.navigate(Screen.SavedProperties.route) },
                onNavigateToMyListings = { navController.navigate(Screen.MyListings.route) },
                onLogout = {
                    authViewModel.logout()
                    navController.navigate(Screen.Login.route) {
                        popUpTo(0) { inclusive = true }
                    }
                }
            )
        }
        composable(route = Screen.Map.route) {
            MapScreen(
                onNavigateBack = { navController.popBackStack() },
                onPropertyClick = { propertyId ->
                    navController.navigate(Screen.PropertyDetail.createRoute(propertyId))
                }
            )
        }
        composable(route = Screen.SavedProperties.route) {
            SavedPropertiesScreen(
                onNavigateBack = { navController.popBackStack() },
                onPropertyClick = { propertyId ->
                    navController.navigate(Screen.PropertyDetail.createRoute(propertyId))
                }
            )
        }
        composable(
            route = Screen.MyListings.route,
            deepLinks = listOf(
                androidx.navigation.navDeepLink { uriPattern = "varsitylegae://mylistings" }
            )
        ) {
            MyListingsScreen(
                viewModel = viewModel(factory = AppViewModelProvider.Factory),
                onNavigateBack = { navController.popBackStack() },
                onPropertyClick = { propertyId ->
                    navController.navigate(Screen.PropertyDetail.createRoute(propertyId))
                },
                onEditProperty = { propertyId ->
                    navController.navigate(Screen.EditProperty.createRoute(propertyId))
                }
            )
        }
        composable(
            route = Screen.EditProperty.route,
            arguments = listOf(navArgument("propertyId") { type = NavType.IntType })
        ) { backStackEntry ->
            val propertyId = backStackEntry.arguments?.getInt("propertyId") ?: 0
            val homeViewModel: HomeViewModel = viewModel(factory = AppViewModelProvider.Factory)
            val property by homeViewModel.getPropertyById(propertyId).collectAsStateWithLifecycle(initialValue = null)

            if (property != null) {
                AddPropertyScreen(
                    onNavigateBack = { navController.popBackStack() },
                    onSaveClick = { updatedProperty ->
                        homeViewModel.updateProperty(updatedProperty)
                    },
                    onOpenCamera = { navController.navigate(Screen.CameraCapture.route) },
                    navController = navController,
                    propertyToEdit = property
                )
            }
        }
    }
}
