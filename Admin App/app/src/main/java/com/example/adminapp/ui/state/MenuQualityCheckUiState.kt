package com.example.adminapp.ui.state

data class MenuQualityCheckUiState(
    // Only values (not labels)
    val categoryChecked: String = "YES", // default YES
    val spellingsChecked: String = "NO",
    val imagesRelevanceChecked: String = "NO",
    val imageQualityChecked: String = "NO",

    val itemNameChecked: String = "NO",
    val priceChecked: String = "NO",
    val quantityChecked: String = "NO",
    val descriptionChecked: String = "NO",

    val isLoading: Boolean = false,
    val isSuccess: Boolean = false,
    val errorMessage: String? = null
)
/*
data class MenuQualityCheckUiState(
    val checklist: Map<String, Boolean> = mapOf(
        "Category Checked" to true,
        "Spellings Checked" to false,
        "Items Images Relevance Checked" to false,
        "Image Quality Checked" to false
    ),
    val mandatory: Map<String, Boolean> = mapOf(
        "Item Name" to false,
        "Price" to false,
        "Quantity" to false,
        "Description of the Item (Ingredients)" to false
    ),
    val isLoading: Boolean = false,
    val isSuccess: Boolean = false,
    val errorMessage: String? = null
)*/
