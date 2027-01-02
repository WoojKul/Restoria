package com.example.restoria.navigation

import android.net.Uri
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.geometry.Offset
import androidx.lifecycle.ViewModel
import com.example.restoria.ui.components.MaskStroke
import com.example.restoria.ui.components.PhotoInfo

class SessionState : ViewModel() {
    var selectedPhoto by mutableStateOf<Uri?>(null)
    var corners by mutableStateOf<List<Offset>>(emptyList())
    var maskStrokes by mutableStateOf<List<MaskStroke>>(emptyList())
    var photoInfo by mutableStateOf(PhotoInfo())

    fun startWith(uri: Uri?) {
        selectedPhoto = uri
        corners = emptyList()
        maskStrokes = emptyList()
        photoInfo = PhotoInfo()
    }

    fun reset() {
        selectedPhoto = null
        corners = emptyList()
        maskStrokes = emptyList()
        photoInfo = PhotoInfo()
    }
}