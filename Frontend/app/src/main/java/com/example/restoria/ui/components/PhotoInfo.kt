package com.example.restoria.ui.components

data class PhotoInfo(
    val name: String = "",
    val year: String = "",
    val place: String = "",
    val people: List<String> = emptyList(),
    val description: String = "",
    val captionOn: Boolean = true,
    val caption: String = "",
    val restoredDate: String = ""
)