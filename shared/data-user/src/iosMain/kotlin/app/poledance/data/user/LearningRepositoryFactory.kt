package app.poledance.data.user

import app.cash.sqldelight.driver.native.NativeSqliteDriver
import app.poledance.data.user.db.UserDatabase

/** Repozytorium na pliku user.db w katalogu aplikacji; starszy schemat przechodzi migracje. */
fun createLearningRepository(): LearningRepository =
    LearningRepository(NativeSqliteDriver(UserDatabase.Schema, USER_DATABASE_NAME))
