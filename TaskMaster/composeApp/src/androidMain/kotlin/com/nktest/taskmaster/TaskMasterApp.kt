package com.nktest.taskmaster

import android.app.Application
import androidx.work.Constraints
import androidx.work.ExistingPeriodicWorkPolicy
import androidx.work.NetworkType
import androidx.work.PeriodicWorkRequestBuilder
import androidx.work.WorkManager
import com.taskmaster.android.di.androidAuthModule
import com.taskmaster.android.di.androidCategoryModule
import com.taskmaster.android.di.androidDatabaseModule
import com.taskmaster.android.di.androidTaskModule
import com.taskmaster.android.work.SyncWorker
import com.taskmaster.core.di.appModule
import com.taskmaster.core.di.authModule
import com.taskmaster.core.di.categoryModule
import com.taskmaster.core.di.databaseModule
import com.taskmaster.core.di.syncModule
import com.taskmaster.core.di.taskModule
import org.koin.android.ext.koin.androidContext
import org.koin.core.context.startKoin
import java.util.concurrent.TimeUnit

class TaskMasterApp : Application() {
    override fun onCreate() {
        super.onCreate()

        startKoin {
            androidContext(this@TaskMasterApp)
            modules(
                appModule,
                authModule,
                androidDatabaseModule,
                databaseModule,
                taskModule,
                categoryModule,
                syncModule,
                androidAuthModule,
                androidCategoryModule,
                androidTaskModule
            )
        }

        setupSyncWorker()
    }

    private fun setupSyncWorker() {
        val constraints = Constraints.Builder()
            .setRequiredNetworkType(NetworkType.CONNECTED)
            .build()

        val syncRequest = PeriodicWorkRequestBuilder<SyncWorker>(15, TimeUnit.MINUTES)
            .setConstraints(constraints)
            .build()

        WorkManager.getInstance(this).enqueueUniquePeriodicWork(
            "SyncWorker",
            ExistingPeriodicWorkPolicy.KEEP,
            syncRequest
        )
    }
}
