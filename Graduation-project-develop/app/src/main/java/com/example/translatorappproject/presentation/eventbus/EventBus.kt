package com.example.translatorappproject.presentation.eventbus

import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.filter
import kotlinx.coroutines.flow.mapNotNull

/**
 * Singleton EventBus for app-wide event communication.
 * Use [eventsOf] with reified type parameter to subscribe to specific event types.
 *
 * Usage:
 * ```
 * // Emit event
 * EventBus.emit(AIPhotoEvent.HasPromptScreenEvent.ClearData)
 *
 * // Subscribe to events
 * EventBus.eventsOf<AIPhotoEvent.HasPromptScreenEvent>()
 *     .onEach { event -> ... }
 *     .launchIn(viewModelScope)
 * ```
 */
object EventBus {
    private val _events = MutableSharedFlow<AIPhotoEvent>()
    val events = _events.asSharedFlow()

    suspend fun emit(event: AIPhotoEvent) {
        _events.emit(event)
    }

    inline fun <reified T : AIPhotoEvent> eventsOf(): Flow<T> = events.filter { it is T }.mapNotNull { it as? T }

}
