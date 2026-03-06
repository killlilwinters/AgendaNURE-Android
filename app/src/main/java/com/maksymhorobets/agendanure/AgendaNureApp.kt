package com.maksymhorobets.agendanure

import android.app.Application
import com.maksymhorobets.agendanure.di.appModule
import org.koin.android.ext.koin.androidContext
import org.koin.android.ext.koin.androidLogger
import org.koin.core.context.startKoin

class AgendaNureApp : Application() {
    override fun onCreate() {
        super.onCreate()
        
        startKoin {
            androidLogger()
            androidContext(this@AgendaNureApp)
            modules(appModule)
        }
    }
}
