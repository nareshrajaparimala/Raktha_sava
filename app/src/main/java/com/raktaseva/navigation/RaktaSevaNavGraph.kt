package com.raktaseva.navigation

import androidx.compose.runtime.*
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.raktaseva.data.model.User
import com.raktaseva.data.model.UserRole
import com.raktaseva.ui.screens.*
import com.raktaseva.viewmodel.*

object Routes {
    const val LOGIN = "login"
    const val REGISTER = "register"
    const val DONOR_REGISTRATION = "donor_registration"
    const val HOME = "home"
    const val POST_REQUEST = "post_request"
    const val REQUEST_DETAIL = "request_detail/{requestId}"
    const val MY_REQUESTS = "my_requests"
    const val PROFILE = "profile"
}

@Composable
fun RaktaSevaNavGraph() {
    val navController = rememberNavController()

    val authViewModel: AuthViewModel = viewModel()
    val donorViewModel: DonorViewModel = viewModel()
    val requestViewModel: RequestViewModel = viewModel()

    val authState by authViewModel.authState.collectAsStateWithLifecycle()
    val donorState by donorViewModel.donorState.collectAsStateWithLifecycle()
    val requestState by requestViewModel.requestState.collectAsStateWithLifecycle()

    // Determine start destination
    val startDestination = if (authState.isLoggedIn) {
        LaunchedEffect(authState.currentUser?.id) {
            authState.currentUser?.let { user: User ->
                donorViewModel.loadDonorProfile(user.id)
                requestViewModel.loadActiveRequests()
            }
        }
        Routes.HOME
    } else {
        Routes.LOGIN
    }

    NavHost(navController = navController, startDestination = startDestination) {

        composable(Routes.LOGIN) {
            LoginScreen(
                onLogin = { email, password ->
                    authViewModel.login(email, password)
                },
                onNavigateToRegister = {
                    navController.navigate(Routes.REGISTER)
                },
                isLoading = authState.isLoading,
                error = authState.error
            )

            // Navigate on successful login
            LaunchedEffect(authState.isLoggedIn) {
                if (authState.isLoggedIn) {
                    authState.currentUser?.let { user: User ->
                        donorViewModel.loadDonorProfile(user.id)
                        requestViewModel.loadActiveRequests()
                    }
                    navController.navigate(Routes.HOME) {
                        popUpTo(Routes.LOGIN) { inclusive = true }
                    }
                }
            }
        }

        composable(Routes.REGISTER) {
            RegisterScreen(
                onRegister = { name, email, password, role ->
                    authViewModel.register(name, email, password, role)
                },
                onNavigateToLogin = {
                    navController.popBackStack()
                },
                isLoading = authState.isLoading,
                error = authState.error
            )

            LaunchedEffect(authState.isLoggedIn) {
                if (authState.isLoggedIn) {
                    val user = authState.currentUser
                    if (user != null && user.role == UserRole.DONOR) {
                        // Donors must complete donor registration
                        navController.navigate(Routes.DONOR_REGISTRATION) {
                            popUpTo(Routes.REGISTER) { inclusive = true }
                        }
                    } else {
                        // Hospitals skip donor registration, go straight to home
                        navController.navigate(Routes.HOME) {
                            popUpTo(Routes.REGISTER) { inclusive = true }
                        }
                    }
                }
            }
        }

        composable(Routes.DONOR_REGISTRATION) {
            val user = authState.currentUser
            if (user != null) {
                DonorRegistrationScreen(
                    userId = user.id,
                    userName = user.name,
                    onRegisterDonor = { donor ->
                        donorViewModel.registerDonor(donor)
                    },
                    isLoading = donorState.isLoading,
                    error = donorState.error
                )

                LaunchedEffect(donorState.registrationSuccess) {
                    if (donorState.registrationSuccess) {
                        donorViewModel.clearRegistrationSuccess()
                        requestViewModel.loadActiveRequests()
                        navController.navigate(Routes.HOME) {
                            popUpTo(0) { inclusive = true }
                        }
                    }
                }
            }
        }

        composable(Routes.HOME) {
            val user = authState.currentUser

            // If donor role and profile doesn't exist, redirect to donor registration
            LaunchedEffect(donorState.currentDonor, user) {
                if (user != null && user.role == UserRole.DONOR && donorState.currentDonor == null) {
                    // Use the viewmodel to check - avoid creating duplicate repo instances
                    donorViewModel.loadDonorProfile(user.id)
                }
            }

            // After loading, if still null and is donor, redirect
            LaunchedEffect(donorState.currentDonor) {
                val currentUser = authState.currentUser
                if (currentUser != null && currentUser.role == UserRole.DONOR) {
                    // Give time for loadDonorProfile to complete
                    kotlinx.coroutines.delay(500)
                    if (donorState.currentDonor == null) {
                        donorViewModel.loadDonorProfile(currentUser.id)
                        kotlinx.coroutines.delay(300)
                        if (donorState.currentDonor == null) {
                            navController.navigate(Routes.DONOR_REGISTRATION) {
                                popUpTo(Routes.HOME) { inclusive = true }
                            }
                        }
                    }
                }
            }

            HomeScreen(
                donor = donorState.currentDonor,
                activeRequests = requestState.activeRequests,
                isHospital = user?.role == UserRole.HOSPITAL,
                onPostRequest = {
                    navController.navigate(Routes.POST_REQUEST)
                },
                onRequestClick = { requestId ->
                    navController.navigate("request_detail/$requestId")
                },
                onMyRequests = {
                    user?.let { requestViewModel.loadMyRequests(it.id) }
                    navController.navigate(Routes.MY_REQUESTS)
                },
                onProfile = {
                    navController.navigate(Routes.PROFILE)
                },
                onLogout = {
                    authViewModel.logout()
                    navController.navigate(Routes.LOGIN) {
                        popUpTo(0) { inclusive = true }
                    }
                },
                onRefresh = {
                    requestViewModel.loadActiveRequests()
                    user?.let { donorViewModel.loadDonorProfile(it.id) }
                }
            )
        }

        composable(Routes.POST_REQUEST) {
            val user = authState.currentUser
            if (user != null) {
                PostRequestScreen(
                    userId = user.id,
                    onPost = { request ->
                        requestViewModel.postBloodRequest(request)
                    },
                    onBack = { navController.popBackStack() },
                    isLoading = requestState.isLoading,
                    error = requestState.error
                )

                LaunchedEffect(requestState.postSuccess) {
                    if (requestState.postSuccess) {
                        requestViewModel.clearPostSuccess()
                        navController.popBackStack()
                    }
                }
            }
        }

        composable(
            Routes.REQUEST_DETAIL,
            arguments = listOf(navArgument("requestId") { type = NavType.StringType })
        ) { backStackEntry ->
            val requestId = backStackEntry.arguments?.getString("requestId") ?: return@composable

            LaunchedEffect(requestId) {
                requestViewModel.loadRequestDetail(requestId)
            }

            RequestDetailScreen(
                request = requestState.selectedRequest,
                responses = requestState.responses,
                currentDonor = donorState.currentDonor,
                currentUser = authState.currentUser,
                onAccept = {
                    val donor = donorState.currentDonor
                    if (donor != null) {
                        requestViewModel.acceptRequest(requestId, donor)
                    }
                },
                onDecline = {
                    val donor = donorState.currentDonor
                    if (donor != null) {
                        requestViewModel.declineRequest(requestId, donor)
                    }
                },
                onCancel = {
                    requestViewModel.cancelRequest(requestId)
                    navController.popBackStack()
                },
                onBack = { navController.popBackStack() }
            )
        }

        composable(Routes.MY_REQUESTS) {
            MyRequestsScreen(
                requests = requestState.myRequests,
                onRequestClick = { requestId ->
                    navController.navigate("request_detail/$requestId")
                },
                onBack = { navController.popBackStack() }
            )
        }

        composable(Routes.PROFILE) {
            ProfileScreen(
                user = authState.currentUser,
                donor = donorState.currentDonor,
                onToggleAvailability = {
                    val donor = donorState.currentDonor
                    if (donor != null) {
                        donorViewModel.toggleAvailability(donor.id)
                    }
                },
                onMarkDonated = {
                    val donor = donorState.currentDonor
                    if (donor != null) {
                        donorViewModel.markDonated(donor.id)
                    }
                },
                onLogout = {
                    authViewModel.logout()
                    navController.navigate(Routes.LOGIN) {
                        popUpTo(0) { inclusive = true }
                    }
                },
                onBack = { navController.popBackStack() }
            )
        }
    }
}
