package com.example.restoria

import android.net.Uri
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import com.example.restoria.ui.model.MaskStroke
import com.example.restoria.ui.components.Tab
import com.example.restoria.ui.screens.CameraScreen
import com.example.restoria.ui.screens.DamageMaskScreen
import com.example.restoria.ui.screens.GalleryScreen
import com.example.restoria.ui.screens.HomeScreen
import com.example.restoria.ui.screens.LoginScreen
import com.example.restoria.ui.screens.PhotoDetailsScreen
import com.example.restoria.ui.screens.PhotoDetailsViewScreen
import com.example.restoria.ui.screens.ProcessingScreen
import com.example.restoria.ui.screens.RegisterScreen
import com.example.restoria.ui.screens.RestorationOptionsScreen
import com.example.restoria.ui.screens.ResultScreen
import com.example.restoria.ui.screens.SavedScreen
import com.example.restoria.ui.screens.SplashScreen
import com.example.restoria.ui.screens.rememberFakeProgress
import com.example.restoria.ui.theme.RestoriaTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            RestoriaTheme {
                var screen by remember { mutableStateOf("splash") }
                var selectedPhoto by remember { mutableStateOf<Uri?>(null) }
                var maskStrokes by remember { mutableStateOf<List<MaskStroke>>(emptyList()) }

                val onTabClick: (Tab) -> Unit = { tab ->
                    when (tab) {
                        Tab.HOME -> screen = "home"
                        Tab.GALLERY -> screen = "gallery"
                        else -> {}
                    }
                }

                BackHandler(enabled = screen == "camera" || screen == "gallery") {
                    screen = "home"
                }
                BackHandler(enabled = screen == "mask") {
                    screen = "gallery"
                }
                BackHandler(enabled = screen == "options") {
                    screen = "mask"
                }
                BackHandler(enabled = screen == "processing") {
                    screen = "options"
                }
                BackHandler(enabled = screen == "result") {
                    screen = "options"
                }
                BackHandler(enabled = screen == "details") {
                    screen = "result"
                }
                BackHandler(enabled = screen == "saved") {
                    screen = "home"
                }
                BackHandler(enabled = screen == "photoView") {
                    screen = "saved"
                }

                when (screen) {
                    "splash" -> SplashScreen(onFinished = { screen = "home" })
                    "login" -> LoginScreen(onRegisterClick = { screen = "register" })
                    "register" -> RegisterScreen(
                        onBackClick = { screen = "login" },
                        onLoginClick = { screen = "login" }
                    )
                    "home" -> HomeScreen(
                        onPickPhotoClick = { screen = "gallery" },
                        onCameraClick = { screen = "camera" },
                        onTabClick = onTabClick,
                        onSeeAllClick = { screen = "gallery" }
                    )
                    "gallery" -> GalleryScreen(
                        onTabClick = onTabClick,
                        onCameraClick = { screen = "camera" },
                        onRestoreClick = { uris ->
                            selectedPhoto = uris.firstOrNull()
                            maskStrokes = emptyList()
                            screen = "mask"
                        }
                    )
                    "camera" -> CameraScreen(
                        onCloseClick = { screen = "home" }
                    )
                    "mask" -> DamageMaskScreen(
                        photoUri = selectedPhoto,
                        onBackClick = { screen = "gallery" },
                        onSkipClick = {
                            maskStrokes = emptyList()
                            screen = "options"
                        },
                        onNextClick = { strokes ->
                            maskStrokes = strokes
                            screen = "options"
                        }
                    )
                    "options" -> RestorationOptionsScreen(
                        photoUri = selectedPhoto,
                        onBackClick = { screen = "mask" },
                        onRestoreClick = { screen = "processing" }
                    )
                    "processing" -> {
                        val progress by rememberFakeProgress()
                        ProcessingScreen(
                            progress = progress,
                            photoUri = selectedPhoto,
                            onCancelClick = { screen = "options" },
                            onFinished = { screen = "result" }
                        )
                    }
                    "result" -> ResultScreen(
                        photoUri = selectedPhoto,
                        onBackClick = { screen = "options" },
                        onRetryClick = { screen = "options" },
                        onSaveClick = { screen = "details" }
                    )
                    "details" -> PhotoDetailsScreen(
                        photoUri = selectedPhoto,
                        onBackClick = { screen = "result" },
                        onSaveClick = { screen = "saved" }
                    )
                    "saved" -> SavedScreen(
                        photoUri = selectedPhoto,
                        onNextPhotoClick = {
                            selectedPhoto = null
                            maskStrokes = emptyList()
                            screen = "gallery"
                        },
                        onDoneClick = {
                            selectedPhoto = null
                            maskStrokes = emptyList()
                            screen = "home"
                        }
                    )
                    "photoView" -> PhotoDetailsViewScreen(
                        photoUri = selectedPhoto,
                        onBackClick = { screen = "saved" },
                        onBeforeAfterClick = { screen = "result" },
                        onShareClick = {}
                    )
                }
            }
        }
    }
}