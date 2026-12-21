package com.wordlock.parental.data

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.sqlite.db.SupportSQLiteDatabase
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

@Database(entities = [WordEntity::class, UsageLogEntity::class], version = 1, exportSchema = false)
abstract class AppDatabase : RoomDatabase() {
    abstract fun wordDao(): WordDao
    abstract fun usageLogDao(): UsageLogDao

    companion object {
        @Volatile
        private var INSTANCE: AppDatabase? = null

        fun getDatabase(context: Context): AppDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    "word_lock_database"
                )
                    .addCallback(DatabaseCallback())
                    .build()
                INSTANCE = instance
                instance
            }
        }

        private class DatabaseCallback : RoomDatabase.Callback() {
            override fun onCreate(db: SupportSQLiteDatabase) {
                super.onCreate(db)
                INSTANCE?.let { database ->
                    CoroutineScope(Dispatchers.IO).launch {
                        populatePresetWords(database.wordDao())
                    }
                }
            }
        }

        suspend fun populatePresetWords(wordDao: WordDao) {
            val presets = listOf(
                // Age 4-6: Easy 3-4 letter words
                WordEntity(word = "Cat", syllableBreakdown = "cat", pronunciationGuide = "KAT", ageGroup = "4-6 Years", difficulty = "Easy"),
                WordEntity(word = "Dog", syllableBreakdown = "dog", pronunciationGuide = "DAWG", ageGroup = "4-6 Years", difficulty = "Easy"),
                WordEntity(word = "Sun", syllableBreakdown = "sun", pronunciationGuide = "SUHN", ageGroup = "4-6 Years", difficulty = "Easy"),
                WordEntity(word = "Ball", syllableBreakdown = "ball", pronunciationGuide = "BAWL", ageGroup = "4-6 Years", difficulty = "Easy"),
                WordEntity(word = "Apple", syllableBreakdown = "ap-ple", pronunciationGuide = "AP-ul", ageGroup = "4-6 Years", difficulty = "Easy"),
                WordEntity(word = "Fish", syllableBreakdown = "fish", pronunciationGuide = "FISH", ageGroup = "4-6 Years", difficulty = "Easy"),
                WordEntity(word = "Tree", syllableBreakdown = "tree", pronunciationGuide = "TREE", ageGroup = "4-6 Years", difficulty = "Easy"),
                WordEntity(word = "Star", syllableBreakdown = "star", pronunciationGuide = "STAHR", ageGroup = "4-6 Years", difficulty = "Easy"),
                WordEntity(word = "Moon", syllableBreakdown = "moon", pronunciationGuide = "MOON", ageGroup = "4-6 Years", difficulty = "Easy"),
                WordEntity(word = "Bird", syllableBreakdown = "bird", pronunciationGuide = "BURD", ageGroup = "4-6 Years", difficulty = "Easy"),
                WordEntity(word = "Book", syllableBreakdown = "book", pronunciationGuide = "BUUK", ageGroup = "4-6 Years", difficulty = "Easy"),
                WordEntity(word = "Milk", syllableBreakdown = "milk", pronunciationGuide = "MILK", ageGroup = "4-6 Years", difficulty = "Easy"),

                // Age 7-9: Medium words
                WordEntity(word = "School", syllableBreakdown = "school", pronunciationGuide = "SKOOL", ageGroup = "7-9 Years", difficulty = "Medium"),
                WordEntity(word = "Garden", syllableBreakdown = "gar-den", pronunciationGuide = "GAHR-dun", ageGroup = "7-9 Years", difficulty = "Medium"),
                WordEntity(word = "Happy", syllableBreakdown = "hap-py", pronunciationGuide = "HAP-ee", ageGroup = "7-9 Years", difficulty = "Medium"),
                WordEntity(word = "Brave", syllableBreakdown = "brave", pronunciationGuide = "BRAYV", ageGroup = "7-9 Years", difficulty = "Medium"),
                WordEntity(word = "Monkey", syllableBreakdown = "mon-key", pronunciationGuide = "MUNG-kee", ageGroup = "7-9 Years", difficulty = "Medium"),
                WordEntity(word = "Rainbow", syllableBreakdown = "rain-bow", pronunciationGuide = "RAYN-boh", ageGroup = "7-9 Years", difficulty = "Medium"),
                WordEntity(word = "Friend", syllableBreakdown = "friend", pronunciationGuide = "FREND", ageGroup = "7-9 Years", difficulty = "Medium"),
                WordEntity(word = "Castle", syllableBreakdown = "cas-tle", pronunciationGuide = "KAS-ul", ageGroup = "7-9 Years", difficulty = "Medium"),
                WordEntity(word = "Planet", syllableBreakdown = "plan-et", pronunciationGuide = "PLAN-it", ageGroup = "7-9 Years", difficulty = "Medium"),
                WordEntity(word = "Wonder", syllableBreakdown = "won-der", pronunciationGuide = "WUN-dur", ageGroup = "7-9 Years", difficulty = "Medium"),

                // Age 10-12: Hard words
                WordEntity(word = "Beautiful", syllableBreakdown = "beau-ti-ful", pronunciationGuide = "BYOO-tuh-ful", ageGroup = "10-12 Years", difficulty = "Hard"),
                WordEntity(word = "Important", syllableBreakdown = "im-por-tant", pronunciationGuide = "im-PAWR-tunt", ageGroup = "10-12 Years", difficulty = "Hard"),
                WordEntity(word = "Experience", syllableBreakdown = "ex-pe-ri-ence", pronunciationGuide = "ik-SPEER-ee-uns", ageGroup = "10-12 Years", difficulty = "Hard"),
                WordEntity(word = "Adventure", syllableBreakdown = "ad-ven-ture", pronunciationGuide = "ad-VEN-chur", ageGroup = "10-12 Years", difficulty = "Hard"),
                WordEntity(word = "Knowledge", syllableBreakdown = "knowl-edge", pronunciationGuide = "NOL-ij", ageGroup = "10-12 Years", difficulty = "Hard"),
                WordEntity(word = "Discovery", syllableBreakdown = "dis-cov-er-y", pronunciationGuide = "dih-SKUV-ur-ee", ageGroup = "10-12 Years", difficulty = "Hard"),
                WordEntity(word = "Creative", syllableBreakdown = "cre-a-tive", pronunciationGuide = "kree-AY-tiv", ageGroup = "10-12 Years", difficulty = "Hard"),
                WordEntity(word = "Brilliant", syllableBreakdown = "bril-liant", pronunciationGuide = "BRIL-yunt", ageGroup = "10-12 Years", difficulty = "Hard"),

                // Age 13+: Very Hard words
                WordEntity(word = "Fundamentally", syllableBreakdown = "fun-da-men-tal-ly", pronunciationGuide = "fun-duh-MEN-tuh-lee", ageGroup = "13+ Years", difficulty = "Hard"),
                WordEntity(word = "Impressively", syllableBreakdown = "im-pres-sive-ly", pronunciationGuide = "im-PRES-iv-lee", ageGroup = "13+ Years", difficulty = "Hard"),
                WordEntity(word = "Habitual", syllableBreakdown = "ha-bit-u-al", pronunciationGuide = "huh-BICH-oo-ul", ageGroup = "13+ Years", difficulty = "Hard"),
                WordEntity(word = "Spectators", syllableBreakdown = "spec-ta-tors", pronunciationGuide = "SPEK-tay-turz", ageGroup = "13+ Years", difficulty = "Hard"),
                WordEntity(word = "Proposition", syllableBreakdown = "prop-o-si-tion", pronunciationGuide = "prop-uh-ZISH-un", ageGroup = "13+ Years", difficulty = "Hard"),
                WordEntity(word = "Staunchest", syllableBreakdown = "staunch-est", pronunciationGuide = "STAWN-chest", ageGroup = "13+ Years", difficulty = "Hard"),
                WordEntity(word = "Absurdity", syllableBreakdown = "ab-sur-di-ty", pronunciationGuide = "ub-SUR-duh-tee", ageGroup = "13+ Years", difficulty = "Hard"),
                WordEntity(word = "Appointment", syllableBreakdown = "ap-point-ment", pronunciationGuide = "uh-POINT-munt", ageGroup = "13+ Years", difficulty = "Hard")
            )
            wordDao.insertWords(presets)
        }
    }
}
