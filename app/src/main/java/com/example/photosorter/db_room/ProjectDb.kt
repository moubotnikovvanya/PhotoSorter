package com.example.photosorter.db_room

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.TypeConverters

@Database(
    entities = [
        ButtonSettings::class
    ],
    version = 1,
    exportSchema = true
)
@TypeConverters(Converters::class)
abstract class ProjectDb: RoomDatabase() {
    abstract fun getDao(): DaoDb
    companion object{
        fun getDB(@Application context: Context): ProjectDb{
            return Room.databaseBuilder(
                context.applicationContext,
                ProjectDb::class.java,
                "project.db"
            ).build();
        }
    }
}
annotation class Application