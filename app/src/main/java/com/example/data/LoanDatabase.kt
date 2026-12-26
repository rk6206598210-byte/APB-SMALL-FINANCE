package com.example.data

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase

@Database(
    entities = [
        LoanApplication::class,
        LoanPayment::class,
        PaymentConfig::class,
        ExistingLoan::class,
    ],
    version = 7,
    exportSchema = false,
)
abstract class LoanDatabase : RoomDatabase() {
    abstract fun loanApplicationDao(): LoanApplicationDao
    abstract fun loanPaymentDao(): LoanPaymentDao
    abstract fun existingLoanDao(): ExistingLoanDao

    companion object {
        val MIGRATION_1_2 = object : Migration(1, 2) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL(
                    "ALTER TABLE loan_applications ADD COLUMN panNumber TEXT NOT NULL DEFAULT ''",
                )
            }
        }

        val MIGRATION_2_3 = object : Migration(2, 3) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL(
                    "ALTER TABLE loan_applications ADD COLUMN loanCategory TEXT NOT NULL DEFAULT 'Personal Loan'",
                )
                db.execSQL(
                    "ALTER TABLE loan_applications ADD COLUMN groupName TEXT NOT NULL DEFAULT ''",
                )
                db.execSQL(
                    "ALTER TABLE loan_applications ADD COLUMN groupMemberCount INTEGER NOT NULL DEFAULT 1",
                )
            }
        }

        val MIGRATION_3_4 = object : Migration(3, 4) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS `loan_payments` (
                        `id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                        `txnRef` TEXT NOT NULL,
                        `applicationRef` TEXT NOT NULL,
                        `receiverUpiId` TEXT NOT NULL,
                        `receiverName` TEXT NOT NULL,
                        `amount` INTEGER NOT NULL,
                        `purpose` TEXT NOT NULL,
                        `note` TEXT NOT NULL,
                        `status` TEXT NOT NULL,
                        `upiResponseRef` TEXT NOT NULL,
                        `createdAtMillis` INTEGER NOT NULL
                    )
                    """.trimIndent(),
                )
                db.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS `payment_config` (
                        `id` INTEGER PRIMARY KEY NOT NULL,
                        `receiverUpiId` TEXT NOT NULL,
                        `receiverName` TEXT NOT NULL
                    )
                    """.trimIndent(),
                )
            }
        }

        val MIGRATION_4_5 = object : Migration(4, 5) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL(
                    "ALTER TABLE loan_applications ADD COLUMN cibilScore INTEGER",
                )
                db.execSQL(
                    "ALTER TABLE loan_applications ADD COLUMN cibilCheckedAtMillis INTEGER NOT NULL DEFAULT 0",
                )
                db.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS `existing_loans` (
                        `id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                        `applicationId` INTEGER NOT NULL,
                        `bankName` TEXT NOT NULL,
                        `loanType` TEXT NOT NULL,
                        `remainingBalance` INTEGER NOT NULL,
                        `monthlyEmi` INTEGER NOT NULL,
                        `isActive` INTEGER NOT NULL,
                        `addedAtMillis` INTEGER NOT NULL,
                        FOREIGN KEY(`applicationId`) REFERENCES `loan_applications`(`id`) ON UPDATE NO ACTION ON DELETE CASCADE
                    )
                    """.trimIndent(),
                )
                db.execSQL(
                    "CREATE INDEX IF NOT EXISTS `index_existing_loans_applicationId` ON `existing_loans` (`applicationId`)",
                )
            }
        }

        val MIGRATION_5_6 = object : Migration(5, 6) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL(
                    "ALTER TABLE loan_applications ADD COLUMN selfiePath TEXT NOT NULL DEFAULT ''",
                )
            }
        }

        val MIGRATION_6_7 = object : Migration(6, 7) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL(
                    "ALTER TABLE loan_applications ADD COLUMN businessName TEXT NOT NULL DEFAULT ''",
                )
                db.execSQL(
                    "ALTER TABLE loan_applications ADD COLUMN businessType TEXT NOT NULL DEFAULT ''",
                )
                db.execSQL(
                    "ALTER TABLE loan_applications ADD COLUMN gstOrUdyamNumber TEXT NOT NULL DEFAULT ''",
                )
            }
        }

        @Volatile
        private var INSTANCE: LoanDatabase? = null

        fun getInstance(context: Context): LoanDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    LoanDatabase::class.java,
                    "loan_saathi_database",
                )
                    .addMigrations(
                        MIGRATION_1_2,
                        MIGRATION_2_3,
                        MIGRATION_3_4,
                        MIGRATION_4_5,
                        MIGRATION_5_6,
                        MIGRATION_6_7,
                    )
                    .build()
                INSTANCE = instance
                instance
            }
        }
    }
}
