package ir.mahdi.mahdibags.model.db

import androidx.room.Database
import androidx.room.RoomDatabase
import ir.mahdi.mahdibags.model.data.Product

@Database(entities = [Product::class], version = 2, exportSchema = false)
abstract class AppDatabase : RoomDatabase() {
    abstract fun productDao(): ProductDao
}