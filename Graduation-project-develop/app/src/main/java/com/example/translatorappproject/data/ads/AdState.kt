package com.example.translatorappproject.data.ads

sealed interface AdState {
    data object Idle : AdState
    data object Loading : AdState
    data object Earned : AdState
    data object Dismissed : AdState
    data class Failed(val message: String? = null) : AdState
}
