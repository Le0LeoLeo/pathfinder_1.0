package com.macau.university.chatbot

import android.app.Application
import dagger.hilt.android.HiltAndroidApp

/**
 * Application class for Macau University Chatbot
 * Annotated with @HiltAndroidApp to enable Hilt dependency injection
 */
@HiltAndroidApp
class MacauUniversityChatbotApplication : Application() {
    
    override fun onCreate() {
        super.onCreate()
        // Application initialization can be done here if needed
    }
}

