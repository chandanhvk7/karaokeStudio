package com.example.karaokestudio

import android.app.Application
import dagger.hilt.android.HiltAndroidApp

@HiltAndroidApp
class KaraokeApp : Application(){
    override fun onCreate() {
        super.onCreate()
    }
}