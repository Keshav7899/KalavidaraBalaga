package com.example.kalavidarabala

data class Troupe(
    val id: String = "",
    val name: String = "",
    val artForm: String = "",
    val district: String = "",
    val leadContact: String = "",
    val groupPhotoUrl: String = "",
    val equipment: List<String> = emptyList(),
    val portfolioPhotos: List<String> = emptyList(),
    val serviceArea: String = ""
)
