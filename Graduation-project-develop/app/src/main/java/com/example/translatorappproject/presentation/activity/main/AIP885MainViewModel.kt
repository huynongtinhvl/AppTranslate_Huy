package com.example.translatorappproject.presentation.activity.main

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.translatorappproject.presentation.eventbus.AIPhotoEvent
import com.example.translatorappproject.presentation.eventbus.EventBus
import kotlinx.coroutines.launch

class MainViewModel : ViewModel() {

    fun emitEvent(event: AIPhotoEvent) {
        viewModelScope.launch {
            EventBus.emit(event)
        }
    }
}
