package com.nbapulse.app

import android.app.Application
import com.nbapulse.app.core.di.AppContainer

class NbaPulseApplication : Application() {
    override fun onCreate() {
        super.onCreate()
        // Nada más arrancar dejo preparadas la base, la red y el repositorio.
        AppContainer.init(this)
    }
}
