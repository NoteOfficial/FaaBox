package com.tkofficial.faabox

import android.app.Application
import com.tkofficial.faabox.di.AppContainer

class FaaBoxApplication : Application() {
    lateinit var container: AppContainer
        private set

    @Volatile
    var skipSplashOnce: Boolean = false

    @Volatile
    var resumeRouteAfterRecreate: String? = null

    override fun onCreate() {
        super.onCreate()
        container = AppContainer(this)
    }
}
