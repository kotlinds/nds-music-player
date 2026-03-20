package me.nathanfallet.ndsmusicplayer

import android.app.Application
import me.nathanfallet.ndsmusicplayer.di.appModule
import org.koin.android.ext.koin.androidContext
import org.koin.core.context.startKoin

class NdsApplication : Application() {
    override fun onCreate() {
        super.onCreate()
        startKoin {
            androidContext(this@NdsApplication)
            modules(appModule)
        }
    }
}
