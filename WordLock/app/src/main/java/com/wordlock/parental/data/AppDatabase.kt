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

            override fun onOpen(db: SupportSQLiteDatabase) {
                super.onOpen(db)
                INSTANCE?.let { database ->
                    CoroutineScope(Dispatchers.IO).launch {
                        populatePresetWords(database.wordDao())
                    }
                }
            }
        }

        suspend fun populatePresetWords(wordDao: WordDao) {
            val presets = listOf(
                // Age 4-6: Easy words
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
                WordEntity(word = "Knee", syllableBreakdown = "knee", pronunciationGuide = "NEE", ageGroup = "4-6 Years", difficulty = "Easy"),
                WordEntity(word = "Girl", syllableBreakdown = "girl", pronunciationGuide = "GURL", ageGroup = "4-6 Years", difficulty = "Easy"),
                WordEntity(word = "Curl", syllableBreakdown = "curl", pronunciationGuide = "KURL", ageGroup = "4-6 Years", difficulty = "Easy"),
                WordEntity(word = "World", syllableBreakdown = "world", pronunciationGuide = "WURLD", ageGroup = "4-6 Years", difficulty = "Easy"),
                WordEntity(word = "Thumb", syllableBreakdown = "thumb", pronunciationGuide = "THUM", ageGroup = "4-6 Years", difficulty = "Easy"),
                WordEntity(word = "Knife", syllableBreakdown = "knife", pronunciationGuide = "NYF", ageGroup = "4-6 Years", difficulty = "Easy"),
                WordEntity(word = "Ghost", syllableBreakdown = "ghost", pronunciationGuide = "GOHST", ageGroup = "4-6 Years", difficulty = "Easy"),
                WordEntity(word = "Hour", syllableBreakdown = "hour", pronunciationGuide = "OW-ur", ageGroup = "4-6 Years", difficulty = "Easy"),
                WordEntity(word = "Pearl", syllableBreakdown = "pearl", pronunciationGuide = "PURL", ageGroup = "4-6 Years", difficulty = "Easy"),
                WordEntity(word = "Sixth", syllableBreakdown = "sixth", pronunciationGuide = "SIKSTH", ageGroup = "4-6 Years", difficulty = "Easy"),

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
                WordEntity(word = "Biscuit", syllableBreakdown = "bis-cuit", pronunciationGuide = "BIS-kit", ageGroup = "7-9 Years", difficulty = "Medium"),
                WordEntity(word = "Chocolate", syllableBreakdown = "choc-o-late", pronunciationGuide = "CHOK-lit", ageGroup = "7-9 Years", difficulty = "Medium"),
                WordEntity(word = "Wednesday", syllableBreakdown = "wednes-day", pronunciationGuide = "WENZ-day", ageGroup = "7-9 Years", difficulty = "Medium"),
                WordEntity(word = "Island", syllableBreakdown = "is-land", pronunciationGuide = "EYE-lund", ageGroup = "7-9 Years", difficulty = "Medium"),
                WordEntity(word = "Sword", syllableBreakdown = "sword", pronunciationGuide = "SORD", ageGroup = "7-9 Years", difficulty = "Medium"),
                WordEntity(word = "Listen", syllableBreakdown = "lis-ten", pronunciationGuide = "LIS-un", ageGroup = "7-9 Years", difficulty = "Medium"),
                WordEntity(word = "Answer", syllableBreakdown = "an-swer", pronunciationGuide = "AN-sur", ageGroup = "7-9 Years", difficulty = "Medium"),
                WordEntity(word = "Honest", syllableBreakdown = "hon-est", pronunciationGuide = "ON-ist", ageGroup = "7-9 Years", difficulty = "Medium"),
                WordEntity(word = "Autumn", syllableBreakdown = "au-tumn", pronunciationGuide = "AW-tum", ageGroup = "7-9 Years", difficulty = "Medium"),
                WordEntity(word = "Muscle", syllableBreakdown = "mus-cle", pronunciationGuide = "MUS-ul", ageGroup = "7-9 Years", difficulty = "Medium"),
                WordEntity(word = "Scissors", syllableBreakdown = "scis-sors", pronunciationGuide = "SIZ-urz", ageGroup = "7-9 Years", difficulty = "Medium"),
                WordEntity(word = "Science", syllableBreakdown = "sci-ence", pronunciationGuide = "SY-uns", ageGroup = "7-9 Years", difficulty = "Medium"),
                WordEntity(word = "Stomach", syllableBreakdown = "stom-ach", pronunciationGuide = "STUM-uk", ageGroup = "7-9 Years", difficulty = "Medium"),
                WordEntity(word = "Ache", syllableBreakdown = "ache", pronunciationGuide = "AYK", ageGroup = "7-9 Years", difficulty = "Medium"),
                WordEntity(word = "Cough", syllableBreakdown = "cough", pronunciationGuide = "KAWF", ageGroup = "7-9 Years", difficulty = "Medium"),
                WordEntity(word = "Tough", syllableBreakdown = "tough", pronunciationGuide = "TUF", ageGroup = "7-9 Years", difficulty = "Medium"),
                WordEntity(word = "Through", syllableBreakdown = "through", pronunciationGuide = "THROO", ageGroup = "7-9 Years", difficulty = "Medium"),
                WordEntity(word = "Though", syllableBreakdown = "though", pronunciationGuide = "THOH", ageGroup = "7-9 Years", difficulty = "Medium"),
                WordEntity(word = "Thought", syllableBreakdown = "thought", pronunciationGuide = "THAWT", ageGroup = "7-9 Years", difficulty = "Medium"),
                WordEntity(word = "Height", syllableBreakdown = "height", pronunciationGuide = "HYT", ageGroup = "7-9 Years", difficulty = "Medium"),
                WordEntity(word = "Weight", syllableBreakdown = "weight", pronunciationGuide = "WAYT", ageGroup = "7-9 Years", difficulty = "Medium"),
                WordEntity(word = "Clothes", syllableBreakdown = "clothes", pronunciationGuide = "KLOHZ", ageGroup = "7-9 Years", difficulty = "Medium"),
                WordEntity(word = "Months", syllableBreakdown = "months", pronunciationGuide = "MUNTHS", ageGroup = "7-9 Years", difficulty = "Medium"),
                WordEntity(word = "Twelfth", syllableBreakdown = "twelfth", pronunciationGuide = "TWELFTH", ageGroup = "7-9 Years", difficulty = "Medium"),
                WordEntity(word = "Library", syllableBreakdown = "li-brar-y", pronunciationGuide = "LY-brer-ee", ageGroup = "7-9 Years", difficulty = "Medium"),
                WordEntity(word = "Favorite", syllableBreakdown = "fa-vor-ite", pronunciationGuide = "FAY-vur-it", ageGroup = "7-9 Years", difficulty = "Medium"),
                WordEntity(word = "Recipe", syllableBreakdown = "rec-i-pe", pronunciationGuide = "RES-uh-pee", ageGroup = "7-9 Years", difficulty = "Medium"),

                // Age 10-12: Hard words
                WordEntity(word = "Beautiful", syllableBreakdown = "beau-ti-ful", pronunciationGuide = "BYOO-tuh-ful", ageGroup = "10-12 Years", difficulty = "Hard"),
                WordEntity(word = "Important", syllableBreakdown = "im-por-tant", pronunciationGuide = "im-PAWR-tunt", ageGroup = "10-12 Years", difficulty = "Hard"),
                WordEntity(word = "Experience", syllableBreakdown = "ex-pe-ri-ence", pronunciationGuide = "ik-SPEER-ee-uns", ageGroup = "10-12 Years", difficulty = "Hard"),
                WordEntity(word = "Adventure", syllableBreakdown = "ad-ven-ture", pronunciationGuide = "ad-VEN-chur", ageGroup = "10-12 Years", difficulty = "Hard"),
                WordEntity(word = "Knowledge", syllableBreakdown = "knowl-edge", pronunciationGuide = "NOL-ij", ageGroup = "10-12 Years", difficulty = "Hard"),
                WordEntity(word = "Discovery", syllableBreakdown = "dis-cov-er-y", pronunciationGuide = "dih-SKUV-ur-ee", ageGroup = "10-12 Years", difficulty = "Hard"),
                WordEntity(word = "Creative", syllableBreakdown = "cre-a-tive", pronunciationGuide = "kree-AY-tiv", ageGroup = "10-12 Years", difficulty = "Hard"),
                WordEntity(word = "Brilliant", syllableBreakdown = "bril-liant", pronunciationGuide = "BRIL-yunt", ageGroup = "10-12 Years", difficulty = "Hard"),
                WordEntity(word = "Receipt", syllableBreakdown = "re-ceipt", pronunciationGuide = "rih-SEET", ageGroup = "10-12 Years", difficulty = "Hard"),
                WordEntity(word = "Debt", syllableBreakdown = "debt", pronunciationGuide = "DET", ageGroup = "10-12 Years", difficulty = "Hard"),
                WordEntity(word = "Salmon", syllableBreakdown = "salm-on", pronunciationGuide = "SAM-un", ageGroup = "10-12 Years", difficulty = "Hard"),
                WordEntity(word = "Plumber", syllableBreakdown = "plumb-er", pronunciationGuide = "PLUM-ur", ageGroup = "10-12 Years", difficulty = "Hard"),
                WordEntity(word = "Column", syllableBreakdown = "col-umn", pronunciationGuide = "KOL-um", ageGroup = "10-12 Years", difficulty = "Hard"),
                WordEntity(word = "Vehicle", syllableBreakdown = "ve-hi-cle", pronunciationGuide = "VEE-ih-kul", ageGroup = "10-12 Years", difficulty = "Hard"),
                WordEntity(word = "Chaos", syllableBreakdown = "cha-os", pronunciationGuide = "KAY-os", ageGroup = "10-12 Years", difficulty = "Hard"),
                WordEntity(word = "Choir", syllableBreakdown = "choir", pronunciationGuide = "KWY-ur", ageGroup = "10-12 Years", difficulty = "Hard"),
                WordEntity(word = "Thorough", syllableBreakdown = "thor-ough", pronunciationGuide = "THUR-oh", ageGroup = "10-12 Years", difficulty = "Hard"),
                WordEntity(word = "Drought", syllableBreakdown = "drought", pronunciationGuide = "DROWT", ageGroup = "10-12 Years", difficulty = "Hard"),
                WordEntity(word = "Suite", syllableBreakdown = "suite", pronunciationGuide = "SWEET", ageGroup = "10-12 Years", difficulty = "Hard"),
                WordEntity(word = "Ballet", syllableBreakdown = "bal-let", pronunciationGuide = "ba-LAY", ageGroup = "10-12 Years", difficulty = "Hard"),
                WordEntity(word = "Buffet", syllableBreakdown = "buf-fet", pronunciationGuide = "buh-FAY", ageGroup = "10-12 Years", difficulty = "Hard"),
                WordEntity(word = "Comfortable", syllableBreakdown = "com-fort-a-ble", pronunciationGuide = "KUMF-tur-bul", ageGroup = "10-12 Years", difficulty = "Hard"),
                WordEntity(word = "Vegetable", syllableBreakdown = "veg-e-ta-ble", pronunciationGuide = "VEJ-tuh-bul", ageGroup = "10-12 Years", difficulty = "Hard"),
                WordEntity(word = "Temperature", syllableBreakdown = "tem-per-a-ture", pronunciationGuide = "TEM-pur-uh-chur", ageGroup = "10-12 Years", difficulty = "Hard"),
                WordEntity(word = "Interesting", syllableBreakdown = "in-ter-est-ing", pronunciationGuide = "IN-tris-ting", ageGroup = "10-12 Years", difficulty = "Hard"),
                WordEntity(word = "Literally", syllableBreakdown = "lit-er-al-ly", pronunciationGuide = "LIT-ur-uh-lee", ageGroup = "10-12 Years", difficulty = "Hard"),
                WordEntity(word = "February", syllableBreakdown = "Feb-ru-ar-y", pronunciationGuide = "FEB-roo-er-ee", ageGroup = "10-12 Years", difficulty = "Hard"),
                WordEntity(word = "Jewelry", syllableBreakdown = "jew-el-ry", pronunciationGuide = "JOO-ul-ree", ageGroup = "10-12 Years", difficulty = "Hard"),
                WordEntity(word = "Rural", syllableBreakdown = "ru-ral", pronunciationGuide = "ROOR-ul", ageGroup = "10-12 Years", difficulty = "Hard"),
                WordEntity(word = "Squirrel", syllableBreakdown = "squir-rel", pronunciationGuide = "SKWUR-ul", ageGroup = "10-12 Years", difficulty = "Hard"),
                WordEntity(word = "Brewery", syllableBreakdown = "brew-er-y", pronunciationGuide = "BROO-ur-ee", ageGroup = "10-12 Years", difficulty = "Hard"),
                WordEntity(word = "Strengths", syllableBreakdown = "strengths", pronunciationGuide = "STRENGTHS", ageGroup = "10-12 Years", difficulty = "Hard"),
                WordEntity(word = "Determine", syllableBreakdown = "de-ter-mine", pronunciationGuide = "dih-TUR-min", ageGroup = "10-12 Years", difficulty = "Hard"),
                WordEntity(word = "Examine", syllableBreakdown = "ex-am-ine", pronunciationGuide = "ig-ZAM-in", ageGroup = "10-12 Years", difficulty = "Hard"),
                WordEntity(word = "Discipline", syllableBreakdown = "dis-ci-pline", pronunciationGuide = "DIS-uh-plin", ageGroup = "10-12 Years", difficulty = "Hard"),
                WordEntity(word = "Genuine", syllableBreakdown = "gen-u-ine", pronunciationGuide = "JEN-yoo-in", ageGroup = "10-12 Years", difficulty = "Hard"),
                WordEntity(word = "Separate", syllableBreakdown = "sep-a-rate", pronunciationGuide = "SEP-uh-rayt", ageGroup = "10-12 Years", difficulty = "Hard"),
                WordEntity(word = "Restaurant", syllableBreakdown = "res-tau-rant", pronunciationGuide = "RES-tuh-ront", ageGroup = "10-12 Years", difficulty = "Hard"),
                WordEntity(word = "Business", syllableBreakdown = "busi-ness", pronunciationGuide = "BIZ-nis", ageGroup = "10-12 Years", difficulty = "Hard"),
                WordEntity(word = "Marriage", syllableBreakdown = "mar-riage", pronunciationGuide = "MAR-ij", ageGroup = "10-12 Years", difficulty = "Hard"),
                WordEntity(word = "Carriage", syllableBreakdown = "car-riage", pronunciationGuide = "KAR-ij", ageGroup = "10-12 Years", difficulty = "Hard"),
                WordEntity(word = "Queue", syllableBreakdown = "queue", pronunciationGuide = "KYOO", ageGroup = "10-12 Years", difficulty = "Hard"),
                WordEntity(word = "Gauge", syllableBreakdown = "gauge", pronunciationGuide = "GAYJ", ageGroup = "10-12 Years", difficulty = "Hard"),

                // Age 13+: Very Hard words
                WordEntity(word = "Fundamentally", syllableBreakdown = "fun-da-men-tal-ly", pronunciationGuide = "fun-duh-MEN-tuh-lee", ageGroup = "13+ Years", difficulty = "Hard"),
                WordEntity(word = "Impressively", syllableBreakdown = "im-pres-sive-ly", pronunciationGuide = "im-PRES-iv-lee", ageGroup = "13+ Years", difficulty = "Hard"),
                WordEntity(word = "Habitual", syllableBreakdown = "ha-bit-u-al", pronunciationGuide = "huh-BICH-oo-ul", ageGroup = "13+ Years", difficulty = "Hard"),
                WordEntity(word = "Spectators", syllableBreakdown = "spec-ta-tors", pronunciationGuide = "SPEK-tay-turz", ageGroup = "13+ Years", difficulty = "Hard"),
                WordEntity(word = "Proposition", syllableBreakdown = "prop-o-si-tion", pronunciationGuide = "prop-uh-ZISH-un", ageGroup = "13+ Years", difficulty = "Hard"),
                WordEntity(word = "Staunchest", syllableBreakdown = "staunch-est", pronunciationGuide = "STAWN-chest", ageGroup = "13+ Years", difficulty = "Hard"),
                WordEntity(word = "Absurdity", syllableBreakdown = "ab-sur-di-ty", pronunciationGuide = "ub-SUR-duh-tee", ageGroup = "13+ Years", difficulty = "Hard"),
                WordEntity(word = "Appointment", syllableBreakdown = "ap-point-ment", pronunciationGuide = "uh-POINT-munt", ageGroup = "13+ Years", difficulty = "Hard"),
                WordEntity(word = "Subtle", syllableBreakdown = "sub-tle", pronunciationGuide = "SUT-ul", ageGroup = "13+ Years", difficulty = "Hard"),
                WordEntity(word = "Archive", syllableBreakdown = "ar-chive", pronunciationGuide = "AR-kyv", ageGroup = "13+ Years", difficulty = "Hard"),
                WordEntity(word = "Debris", syllableBreakdown = "de-bris", pronunciationGuide = "duh-BREE", ageGroup = "13+ Years", difficulty = "Hard"),
                WordEntity(word = "Gourmet", syllableBreakdown = "gour-met", pronunciationGuide = "gor-MAY", ageGroup = "13+ Years", difficulty = "Hard"),
                WordEntity(word = "Rapport", syllableBreakdown = "rap-port", pronunciationGuide = "ra-POR", ageGroup = "13+ Years", difficulty = "Hard"),
                WordEntity(word = "Niche", syllableBreakdown = "niche", pronunciationGuide = "NEESH", ageGroup = "13+ Years", difficulty = "Hard"),
                WordEntity(word = "Cliché", syllableBreakdown = "cli-ché", pronunciationGuide = "klee-SHAY", ageGroup = "13+ Years", difficulty = "Hard"),
                WordEntity(word = "Genre", syllableBreakdown = "gen-re", pronunciationGuide = "ZHON-ruh", ageGroup = "13+ Years", difficulty = "Hard"),
                WordEntity(word = "Lingerie", syllableBreakdown = "lin-ge-rie", pronunciationGuide = "lon-zhuh-RAY", ageGroup = "13+ Years", difficulty = "Hard"),
                WordEntity(word = "Colonel", syllableBreakdown = "colo-nel", pronunciationGuide = "KUR-nul", ageGroup = "13+ Years", difficulty = "Hard"),
                WordEntity(word = "Lieutenant", syllableBreakdown = "lieu-ten-ant", pronunciationGuide = "loo-TEN-unt", ageGroup = "13+ Years", difficulty = "Hard"),
                WordEntity(word = "Epitome", syllableBreakdown = "e-pit-o-me", pronunciationGuide = "ih-PIT-uh-mee", ageGroup = "13+ Years", difficulty = "Hard"),
                WordEntity(word = "Hyperbole", syllableBreakdown = "hy-per-bo-le", pronunciationGuide = "hy-PUR-buh-lee", ageGroup = "13+ Years", difficulty = "Hard"),
                WordEntity(word = "Catastrophe", syllableBreakdown = "ca-tas-tro-phe", pronunciationGuide = "kuh-TAS-truh-fee", ageGroup = "13+ Years", difficulty = "Hard"),
                WordEntity(word = "Apostrophe", syllableBreakdown = "a-pos-tro-phe", pronunciationGuide = "uh-POS-truh-fee", ageGroup = "13+ Years", difficulty = "Hard"),
                WordEntity(word = "Conscientious", syllableBreakdown = "con-sci-en-tious", pronunciationGuide = "kon-shee-EN-shus", ageGroup = "13+ Years", difficulty = "Hard"),
                WordEntity(word = "Pronunciation", syllableBreakdown = "pro-nun-ci-a-tion", pronunciationGuide = "pruh-nun-see-AY-shun", ageGroup = "13+ Years", difficulty = "Hard"),
                WordEntity(word = "Mischievous", syllableBreakdown = "mis-chie-vous", pronunciationGuide = "MIS-chuh-vus", ageGroup = "13+ Years", difficulty = "Hard"),
                WordEntity(word = "Entrepreneurship", syllableBreakdown = "en-tre-pre-neur-ship", pronunciationGuide = "on-truh-pruh-NUR-ship", ageGroup = "13+ Years", difficulty = "Hard"),
                WordEntity(word = "Idiosyncrasy", syllableBreakdown = "id-i-o-syn-cra-sy", pronunciationGuide = "id-ee-oh-SING-kruh-see", ageGroup = "13+ Years", difficulty = "Hard"),
                WordEntity(word = "Hierarchy", syllableBreakdown = "hi-er-ar-chy", pronunciationGuide = "HY-uh-rar-kee", ageGroup = "13+ Years", difficulty = "Hard"),
                WordEntity(word = "Miscellaneous", syllableBreakdown = "mis-cel-la-ne-ous", pronunciationGuide = "mis-uh-LAY-nee-us", ageGroup = "13+ Years", difficulty = "Hard"),
                WordEntity(word = "Worcestershire", syllableBreakdown = "Worces-ter-shire", pronunciationGuide = "WUS-tur-shur", ageGroup = "13+ Years", difficulty = "Hard")
            )
            val existing = wordDao.getAllWordNames().map { it.lowercase() }.toSet()
            val missing = presets.filter { it.word.lowercase() !in existing }
            if (missing.isNotEmpty()) {
                wordDao.insertWords(missing)
            }
        }
    }
}
