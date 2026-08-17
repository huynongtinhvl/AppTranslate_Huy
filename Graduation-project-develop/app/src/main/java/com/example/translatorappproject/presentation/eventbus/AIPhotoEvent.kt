package com.example.translatorappproject.presentation.eventbus

import com.example.translatorappproject.utils.toast.ToastVariant

sealed interface AIPhotoEvent {
    sealed interface Global : AIPhotoEvent {
        data class ShowToast(
            val message: Int,
            val variant: ToastVariant
        ) : Global
    }

    sealed interface HomeScreenEvent : AIPhotoEvent {
        data object GoTapHome : HomeScreenEvent
    }

    sealed interface HasPromptScreenEvent : AIPhotoEvent {
        data object ClearData : HasPromptScreenEvent
    }

    sealed interface HasAdBottomSheetEvent : AIPhotoEvent {
        data class ShowBottomSheet(val isShow: Boolean): HasAdBottomSheetEvent
    }
}
