package fr.vlegall.tbm

import android.app.Application
import fr.vlegall.tbm.di.AppContainer
import fr.vlegall.tbm.di.DefaultAppContainer

class TBMApplication : Application() {
    lateinit var appContainer: AppContainer
        private set

    override fun onCreate() {
        super.onCreate()
        appContainer = DefaultAppContainer(applicationContext)
    }
}
