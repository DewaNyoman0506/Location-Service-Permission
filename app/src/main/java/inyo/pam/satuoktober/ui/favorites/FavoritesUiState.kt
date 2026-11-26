package inyo.pam.satuoktober.ui.favorites

import inyo.pam.satuoktober.data.local.FavoriteStudentEntity

data class FavoritesUiState(
    val favorites: List<FavoriteStudentEntity> = emptyList(),
    val isLoading: Boolean = false,
    val errorMessage: String? = null
)
