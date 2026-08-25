package com.example.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "bookmarks")
data class BookmarkEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val type: String, // "QURAN_AYAH", "HADITH", "DUA", "NAMAZ"
    val referenceId: String, // e.g. "1:1", "hadith_1", "dua_1"
    val title: String, // Surah name / Dua title / Hadith topic
    val subtitle: String, // "আয়াত ১" / "সহীহ বুখারী"
    val arabicText: String,
    val banglaText: String,
    val note: String = "",
    val category: String = "সাধারণ",
    val timestamp: Long = System.currentTimeMillis()
)

@Entity(tableName = "last_read")
data class LastReadEntity(
    @PrimaryKey
    val id: Int = 1,
    val surahNumber: Int,
    val ayahNumber: Int,
    val surahNameBangla: String,
    val surahNameArabic: String,
    val timestamp: Long = System.currentTimeMillis()
)

@Entity(tableName = "tasbih_record")
data class TasbihRecordEntity(
    @PrimaryKey
    val zikrId: String,
    val count: Int,
    val totalCount: Int,
    val target: Int
)
