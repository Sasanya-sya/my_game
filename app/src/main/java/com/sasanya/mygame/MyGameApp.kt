package com.sasanya.mygame

import android.app.Application
import com.sasanya.mygame.di.AppContainer

class MyGameApp : Application() {
    lateinit var container: AppContainer
        private set

    override fun onCreate() {
        super.onCreate()
        container = AppContainer(this)
    }
}
