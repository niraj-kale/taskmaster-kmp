package com.taskmaster.data.database

import app.cash.sqldelight.db.SqlDriver
import app.cash.sqldelight.driver.native.NativeSqliteDriver
import com.taskmaster.db.TaskMasterDatabase

actual class DatabaseDriverFactory {
    actual fun createDriver(): SqlDriver {
        return NativeSqliteDriver(TaskMasterDatabase.Schema, "taskmaster.db")
    }
}
