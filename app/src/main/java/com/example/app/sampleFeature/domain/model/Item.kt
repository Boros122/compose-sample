package com.example.app.sampleFeature.domain.model

data class Item(
    val id: String,
    val name: String,
    val isFavorite: Boolean,
    val height: Int? = null,
    val weight: Int? = null,
)
