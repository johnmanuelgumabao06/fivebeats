package com.example.fivebeats.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase
import com.example.fivebeats.data.local.dao.FinanceDao
import com.example.fivebeats.data.local.dao.LocationItemDao
import com.example.fivebeats.data.local.dao.LogisticsItemDao
import com.example.fivebeats.data.local.dao.ProjectDao
import com.example.fivebeats.data.local.dao.ScheduleEventDao
import com.example.fivebeats.data.local.dao.ScriptDao
import com.example.fivebeats.data.local.dao.UserDao
import com.example.fivebeats.data.local.entity.ExperienceEntity
import com.example.fivebeats.data.local.entity.ExpenseItemEntity
import com.example.fivebeats.data.local.entity.FundItemEntity
import com.example.fivebeats.data.local.entity.LocationItemEntity
import com.example.fivebeats.data.local.entity.LogisticsItemEntity
import com.example.fivebeats.data.local.entity.ProjectEntity
import com.example.fivebeats.data.local.entity.ScheduleEventEntity
import com.example.fivebeats.data.local.entity.ScriptEntity
import com.example.fivebeats.data.local.entity.UserEntity
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

@Database(
    entities = [
        UserEntity::class,
        ExperienceEntity::class,
        ProjectEntity::class,
        ScriptEntity::class,
        ScheduleEventEntity::class,
        LogisticsItemEntity::class,
        FundItemEntity::class,
        ExpenseItemEntity::class,
        LocationItemEntity::class
    ],
    version = 7,          // bumped from 6 → 7
    exportSchema = false
)
abstract class AppDatabase : RoomDatabase() {

    abstract fun userDao(): UserDao
    abstract fun projectDao(): ProjectDao
    abstract fun scriptDao(): ScriptDao
    abstract fun scheduleEventDao(): ScheduleEventDao
    abstract fun logisticsItemDao(): LogisticsItemDao
    abstract fun financeDao(): FinanceDao
    abstract fun locationItemDao(): LocationItemDao

    companion object {

        @Volatile
        private var INSTANCE: AppDatabase? = null

        // ── Migration 1 → 2: add the script table ─────────────────────────────
        private val MIGRATION_1_2 = object : Migration(1, 2) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS `script` (
                        `id`             INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                        `projectId`      INTEGER NOT NULL,
                        `fileName`       TEXT    NOT NULL,
                        `filePath`       TEXT    NOT NULL,
                        `fileSizeBytes`  INTEGER NOT NULL DEFAULT 0,
                        `uploadedAt`     INTEGER NOT NULL,
                        FOREIGN KEY(`projectId`) REFERENCES `project`(`id`)
                            ON DELETE CASCADE
                    )
                    """.trimIndent()
                )
                db.execSQL(
                    "CREATE INDEX IF NOT EXISTS `index_script_projectId` ON `script` (`projectId`)"
                )
            }
        }

        // ── Migration 2 → 3: add the schedule_event table ─────────────────────
        private val MIGRATION_2_3 = object : Migration(2, 3) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS `schedule_event` (
                        `id`              INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                        `title`           TEXT    NOT NULL,
                        `description`     TEXT    NOT NULL,
                        `year`            INTEGER NOT NULL,
                        `month`           INTEGER NOT NULL,
                        `dayOfMonth`      INTEGER NOT NULL,
                        `startHour`       INTEGER NOT NULL,
                        `startMinute`     INTEGER NOT NULL,
                        `endHour`         INTEGER NOT NULL,
                        `endMinute`       INTEGER NOT NULL,
                        `accentColorHex`  TEXT    NOT NULL
                    )
                    """.trimIndent()
                )
            }
        }

        // ── Migration 3 → 4: add the logistics_item table ─────────────────────
        private val MIGRATION_3_4 = object : Migration(3, 4) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS `logistics_item` (
                        `id`            INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                        `projectId`     INTEGER NOT NULL,
                        `quantity`      TEXT    NOT NULL,
                        `unit`          TEXT    NOT NULL,
                        `name`          TEXT    NOT NULL,
                        `category`      TEXT    NOT NULL,
                        `originType`    TEXT    NOT NULL,
                        `originSource`  TEXT    NOT NULL,
                        FOREIGN KEY(`projectId`) REFERENCES `project`(`id`)
                            ON DELETE CASCADE
                    )
                    """.trimIndent()
                )
                db.execSQL(
                    "CREATE INDEX IF NOT EXISTS `index_logistics_item_projectId` ON `logistics_item` (`projectId`)"
                )
            }
        }

        // ── Migration 4 → 5: add fund_item and expense_item tables ────────────
        private val MIGRATION_4_5 = object : Migration(4, 5) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS `fund_item` (
                        `id`            INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                        `projectId`     INTEGER NOT NULL,
                        `amountFrom`    TEXT    NOT NULL,
                        `amount`        TEXT    NOT NULL,
                        `dateReceived`  TEXT    NOT NULL,
                        FOREIGN KEY(`projectId`) REFERENCES `project`(`id`)
                            ON DELETE CASCADE
                    )
                    """.trimIndent()
                )
                db.execSQL(
                    "CREATE INDEX IF NOT EXISTS `index_fund_item_projectId` ON `fund_item` (`projectId`)"
                )

                db.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS `expense_item` (
                        `id`            INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                        `projectId`     INTEGER NOT NULL,
                        `name`          TEXT    NOT NULL,
                        `unit`          TEXT    NOT NULL,
                        `costPerUnit`   TEXT    NOT NULL,
                        `quantity`      TEXT    NOT NULL,
                        `batchCost`     TEXT    NOT NULL,
                        `dateBought`    TEXT    NOT NULL,
                        FOREIGN KEY(`projectId`) REFERENCES `project`(`id`)
                            ON DELETE CASCADE
                    )
                    """.trimIndent()
                )
                db.execSQL(
                    "CREATE INDEX IF NOT EXISTS `index_expense_item_projectId` ON `expense_item` (`projectId`)"
                )
            }
        }

        // ── Migration 5 → 6: add location_item table ──────────────────────────
        private val MIGRATION_5_6 = object : Migration(5, 6) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS `location_item` (
                        `id`                INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                        `projectId`         INTEGER NOT NULL,
                        `houseStreet`       TEXT    NOT NULL,
                        `barangay`          TEXT    NOT NULL,
                        `cityMunicipality`  TEXT    NOT NULL,
                        `province`          TEXT    NOT NULL,
                        `region`            TEXT    NOT NULL,
                        `zipCode`           TEXT    NOT NULL,
                        `contactPerson`     TEXT    NOT NULL,
                        `contactNumber`     TEXT    NOT NULL,
                        `description`       TEXT    NOT NULL,
                        `imageUris`         TEXT    NOT NULL,
                        `accentColor`       TEXT    NOT NULL,
                        FOREIGN KEY(`projectId`) REFERENCES `project`(`id`)
                            ON DELETE CASCADE
                    )
                    """.trimIndent()
                )
                db.execSQL(
                    "CREATE INDEX IF NOT EXISTS `index_location_item_projectId` ON `location_item` (`projectId`)"
                )
            }
        }

        // ── Migration 6 → 7: fix schedule_event column defaults ───────────────
        //
        // The original MIGRATION_2_3 was applied when the ScheduleEventEntity
        // Kotlin fields had default values (e.g. accentColorHex = "#FF5722",
        // description = "", endHour = -1, endMinute = -1).  SQLite recorded
        // those Kotlin defaults as SQL DEFAULT clauses, so the on-disk schema
        // no longer matches what Room expects (no DEFAULT on any column).
        //
        // This migration rebuilds the table without DEFAULT clauses so the
        // Room schema hash matches and the IllegalStateException is resolved.
        // Existing rows are preserved via the INSERT … SELECT pattern.
        private val MIGRATION_6_7 = object : Migration(6, 7) {
            override fun migrate(db: SupportSQLiteDatabase) {
                // 1. Create replacement table with correct schema (no DEFAULTs)
                db.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS `schedule_event_new` (
                        `id`             INTEGER NOT NULL PRIMARY KEY AUTOINCREMENT,
                        `title`          TEXT    NOT NULL,
                        `description`    TEXT    NOT NULL,
                        `year`           INTEGER NOT NULL,
                        `month`          INTEGER NOT NULL,
                        `dayOfMonth`     INTEGER NOT NULL,
                        `startHour`      INTEGER NOT NULL,
                        `startMinute`    INTEGER NOT NULL,
                        `endHour`        INTEGER NOT NULL,
                        `endMinute`      INTEGER NOT NULL,
                        `accentColorHex` TEXT    NOT NULL
                    )
                    """.trimIndent()
                )

                // 2. Copy all existing rows across
                db.execSQL(
                    """
                    INSERT INTO `schedule_event_new`
                        (`id`, `title`, `description`, `year`, `month`, `dayOfMonth`,
                         `startHour`, `startMinute`, `endHour`, `endMinute`, `accentColorHex`)
                    SELECT
                        `id`, `title`, `description`, `year`, `month`, `dayOfMonth`,
                        `startHour`, `startMinute`, `endHour`, `endMinute`, `accentColorHex`
                    FROM `schedule_event`
                    """.trimIndent()
                )

                // 3. Drop old table and rename new one
                db.execSQL("DROP TABLE `schedule_event`")
                db.execSQL("ALTER TABLE `schedule_event_new` RENAME TO `schedule_event`")
            }
        }

        fun getInstance(context: Context): AppDatabase {
            return INSTANCE ?: synchronized(this) {
                Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    "fivebeats.db"
                )
                    .addMigrations(
                        MIGRATION_1_2,
                        MIGRATION_2_3,
                        MIGRATION_3_4,
                        MIGRATION_4_5,
                        MIGRATION_5_6,
                        MIGRATION_6_7   // ← fixes the schedule_event schema mismatch
                    )
                    .addCallback(object : Callback() {
                        override fun onCreate(db: SupportSQLiteDatabase) {
                            super.onCreate(db)
                            CoroutineScope(Dispatchers.IO).launch {
                                INSTANCE?.userDao()?.insertUser(UserEntity())
                            }
                        }
                    })
                    .build()
                    .also { INSTANCE = it }
            }
        }
    }
}