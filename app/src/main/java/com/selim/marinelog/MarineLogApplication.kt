package com.selim.marinelog

import android.app.Application
import com.selim.marinelog.di.AppContainer

class MarineLogApplication : Application() {

    lateinit var container: AppContainer
        private set

    override fun onCreate() {
        super.onCreate()
        container = AppContainer(this)
    }
}