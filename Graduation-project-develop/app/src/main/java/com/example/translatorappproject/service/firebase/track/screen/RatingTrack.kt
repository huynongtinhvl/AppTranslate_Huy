package com.example.translatorappproject.service.firebase.track.screen

import android.os.Bundle
import com.example.translatorappproject.AIPhotoVideoMakerApplication
import com.google.firebase.analytics.FirebaseAnalytics

object RatingTrack {

    private val analytics: FirebaseAnalytics
        get() = FirebaseAnalytics.getInstance(AIPhotoVideoMakerApplication.instance)

    fun trackJoinedRatingEvent() {
        analytics.logEvent("joined_rating_event", null)
    }

    fun trackStarRating(starValue: Int) {
        val bundle = Bundle().apply {
            putInt("star_value", starValue)
        }
        analytics.logEvent("star_rating", bundle)
    }

    fun trackRatedEvent() {
        analytics.logEvent("rated_event", null)
    }
}
