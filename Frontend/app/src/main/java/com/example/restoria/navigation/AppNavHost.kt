package com.example.restoria.navigation

import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.example.restoria.auth.AuthViewModel
import com.example.restoria.ui.components.Tab
import com.example.restoria.ui.screens.AboutScreen
import com.example.restoria.ui.screens.CameraScreen
import com.example.restoria.ui.screens.DamageMaskScreen
import com.example.restoria.ui.screens.GalleryScreen
import com.example.restoria.ui.screens.HistoryScreen
import com.example.restoria.ui.screens.HomeScreen
import com.example.restoria.ui.screens.LoginScreen
import com.example.restoria.ui.screens.PhotoDetailsScreen
import com.example.restoria.ui.screens.PhotoDetailsViewScreen
import com.example.restoria.ui.screens.ProcessingScreen
import com.example.restoria.ui.screens.ProfileScreen
import com.example.restoria.ui.screens.RegisterScreen
import com.example.restoria.ui.screens.RestorationOptionsScreen
import com.example.restoria.ui.screens.ResultScreen
import com.example.restoria.ui.screens.SavedScreen
import com.example.restoria.ui.screens.SplashScreen
import com.example.restoria.ui.screens.rememberFakeProgress
import com.example.restoria.ui.screens.CornerAdjustScreen

private fun NavHostController.goToTab(tab: Tab) {
    val route = when (tab) {
        Tab.HOME -> Routes.HOME
        Tab.GALLERY -> Routes.GALLERY
        Tab.HISTORY -> Routes.HISTORY
        Tab.PROFILE -> Routes.PROFILE
    }
    navigate(route) {
        popUpTo(Routes.HOME) { saveState = false }
        launchSingleTop = true
    }
}

private fun NavHostController.backToHome() {
    navigate(Routes.HOME) {
        popUpTo(Routes.HOME) { inclusive = true }
        launchSingleTop = true
    }
}

@Composable
fun AppNavHost() {
    val nav = rememberNavController()
    val session: SessionState = viewModel()
    val auth: AuthViewModel = viewModel()
    val onTabClick: (Tab) -> Unit = { nav.goToTab(it) }
    val onCameraClick: () -> Unit = {
        nav.navigate(Routes.CAMERA) { launchSingleTop = true }
    }

    NavHost(navController = nav, startDestination = Routes.SPLASH) {

        composable(Routes.SPLASH) {
            SplashScreen(onFinished = {
                nav.navigate(Routes.LOGIN) {
                    popUpTo(Routes.SPLASH) { inclusive = true }
                }
            })
        }

        composable(Routes.LOGIN) {
            LoginScreen(
                state = auth.login,
                onEmailChange = auth::onLoginEmail,
                onPasswordChange = auth::onLoginPassword,
                onLoginClick = {
                    auth.submitLogin {
                        nav.navigate(Routes.HOME) {
                            popUpTo(Routes.LOGIN) { inclusive = true }
                        }
                    }
                },
                onRegisterClick = { nav.navigate(Routes.REGISTER) }
            )
        }

        composable(Routes.REGISTER) {
            RegisterScreen(
                state = auth.register,
                onNameChange = auth::onRegisterName,
                onEmailChange = auth::onRegisterEmail,
                onPasswordChange = auth::onRegisterPassword,
                onRepeatChange = auth::onRegisterRepeat,
                onAcceptedChange = auth::onRegisterAccepted,
                onBackClick = { nav.popBackStack() },
                onCreateAccountClick = {
                    auth.submitRegister {
                        nav.navigate(Routes.HOME) {
                            popUpTo(Routes.LOGIN) { inclusive = true }
                        }
                    }
                },
                onLoginClick = { nav.popBackStack() }
            )
        }

        composable(Routes.HOME) {
            HomeScreen(
                onPickPhotoClick = { nav.navigate(Routes.GALLERY) },
                onCameraClick = onCameraClick,
                onTabClick = onTabClick,
                onSeeAllClick = { nav.navigate(Routes.HISTORY) }
            )
        }

        composable(Routes.GALLERY) {
            GalleryScreen(
                onTabClick = onTabClick,
                onCameraClick = onCameraClick,
                onRestoreClick = { uris ->
                    session.startWith(uris.firstOrNull())
                    nav.navigate(Routes.MASK)
                }
            )
        }

        composable(Routes.HISTORY) {
            HistoryScreen(
                onTabClick = onTabClick,
                onCameraClick = onCameraClick
            )
        }

        composable(Routes.PROFILE) {
            ProfileScreen(
                onTabClick = onTabClick,
                onCameraClick = onCameraClick,
                onAboutClick = { nav.navigate(Routes.ABOUT) },
                onLogoutClick = {
                    auth.logout()
                    session.reset()
                    nav.navigate(Routes.LOGIN) {
                        popUpTo(0) { inclusive = true }
                    }
                }
            )
        }

        composable(Routes.ABOUT) {
            AboutScreen(onBackClick = { nav.popBackStack() })
        }

        composable(Routes.CAMERA) {
            CameraScreen(
                onCloseClick = { nav.popBackStack() },
                onPhotoTaken = { uri ->
                    session.startWith(uri)
                    nav.navigate(Routes.CORNERS) {
                        popUpTo(Routes.CAMERA) { inclusive = true }
                    }
                }
            )
        }

        composable(Routes.CORNERS) {
            CornerAdjustScreen(
                photoUri = session.selectedPhoto,
                onBackClick = {
                    nav.navigate(Routes.CAMERA) {
                        popUpTo(Routes.CORNERS) { inclusive = true }
                    }
                },
                onConfirm = { corners ->
                    session.corners = corners
                    nav.navigate(Routes.MASK)
                }
            )
        }

        composable(Routes.MASK) {
            DamageMaskScreen(
                photoUri = session.selectedPhoto,
                onBackClick = { nav.popBackStack() },
                onSkipClick = {
                    session.maskStrokes = emptyList()
                    nav.navigate(Routes.OPTIONS)
                },
                onNextClick = { strokes ->
                    session.maskStrokes = strokes
                    nav.navigate(Routes.OPTIONS)
                }
            )
        }

        composable(Routes.OPTIONS) {
            RestorationOptionsScreen(
                photoUri = session.selectedPhoto,
                onBackClick = { nav.popBackStack() },
                onRestoreClick = { nav.navigate(Routes.PROCESSING) }
            )
        }

        composable(Routes.PROCESSING) {
            val progressState = rememberFakeProgress()
            ProcessingScreen(
                progress = progressState.value,
                photoUri = session.selectedPhoto,
                onCancelClick = { nav.popBackStack() },
                onFinished = {
                    nav.navigate(Routes.RESULT) {
                        popUpTo(Routes.PROCESSING) { inclusive = true }
                    }
                }
            )
        }

        composable(Routes.RESULT) {
            ResultScreen(
                photoUri = session.selectedPhoto,
                onBackClick = { nav.popBackStack() },
                onRetryClick = {
                    nav.popBackStack(Routes.OPTIONS, inclusive = false)
                },
                onSaveClick = { nav.navigate(Routes.DETAILS) }
            )
        }

        composable(Routes.DETAILS) {
            PhotoDetailsScreen(
                photoUri = session.selectedPhoto,
                onBackClick = { nav.popBackStack() },
                onSaveClick = { info ->
                    session.photoInfo = info
                    nav.navigate(Routes.SAVED) {
                        popUpTo(Routes.MASK) { inclusive = true }
                    }
                }
            )
        }

        composable(Routes.SAVED) {
            SavedScreen(
                photoUri = session.selectedPhoto,
                onNextPhotoClick = {
                    session.reset()
                    nav.navigate(Routes.GALLERY) {
                        popUpTo(Routes.HOME) { inclusive = false }
                    }
                },
                onDoneClick = {
                    session.reset()
                    nav.backToHome()
                }
            )
        }

        composable(Routes.PHOTO_VIEW) {
            PhotoDetailsViewScreen(
                photoUri = session.selectedPhoto,
                info = session.photoInfo,
                onBackClick = { nav.popBackStack() },
                onBeforeAfterClick = { nav.navigate(Routes.RESULT) },
                onShareClick = {}
            )
        }
    }
}