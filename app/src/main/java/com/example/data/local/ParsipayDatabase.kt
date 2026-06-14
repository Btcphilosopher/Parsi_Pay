package com.example.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import com.example.data.model.Contact
import com.example.data.model.Setting
import com.example.data.model.Transaction

@Database(entities = [Transaction::class, Contact::class, Setting::class], version = 1, exportSchema = false)
abstract class ParsipayDatabase : RoomDatabase() {
    abstract fun transactionDao(): TransactionDao
    abstract fun contactDao(): ContactDao
    abstract fun settingDao(): SettingDao

    companion object {
        @Volatile
        private var INSTANCE: ParsipayDatabase? = null

        fun getDatabase(context: Context): ParsipayDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    ParsipayDatabase::class.java,
                    "parsipay_database"
                )
                .fallbackToDestructiveMigration()
                .build()
                INSTANCE = instance
                instance
            }
        }
    }
}
