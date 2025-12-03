package com.example.openorders.data.model

import android.os.Parcelable
import kotlinx.parcelize.Parcelize

@Parcelize
data class ProductDetails(
    val productName: String = "",
    val brand: String = "",
    val model: String = "",
    val category: String = "",
    val color: String = "",
    val keySpecifications: String = "",
    val priceRange: String = "",
    val additionalNotes: String = "",
    val state: String = "",
    val district: String = "",
    val village: String = ""
) : Parcelable


