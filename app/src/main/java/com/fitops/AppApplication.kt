package com.fitops

import android.app.Application
import com.fitops.data.local.db.AppDatabase
import com.fitops.utils.DatabaseInitializer

class AppApplication : Application() {
    override fun onCreate() {
        super.onCreate()
        DatabaseInitializer.getDatabase(applicationContext)
    }
}
