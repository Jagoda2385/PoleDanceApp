package app.poledance.data.user

import android.content.Context
import app.cash.sqldelight.driver.android.AndroidSqliteDriver
import app.poledance.data.user.db.UserDatabase

/** Repozytorium na pliku user.db w prywatnym katalogu aplikacji; starszy schemat przechodzi migracje. */
fun createLearningRepository(context: Context): LearningRepository =
    LearningRepository(AndroidSqliteDriver(UserDatabase.Schema, context, USER_DATABASE_NAME))
