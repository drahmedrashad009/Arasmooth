package com.example.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "child_progress")
data class ChildProgress(
    @PrimaryKey val id: Int = 1,
    val name: String = "مودي",
    val stars: Int = 0,
    val currentLevel: Int = 1, // 1 = الحروف, 2 = الكلمات, 3 = الجمل
    val unlockedCharacters: String = "ماريو,مون نايت,مايكل جاكسون", // Comma separated list of names
    val streakDays: Int = 1,
    val selectedCharacter: String = "ماريو",
    val completedChallengesCount: Int = 0
)

@Entity(tableName = "level_activity")
data class LevelActivity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val levelIndex: Int, // 1, 2, 3
    val activityName: String,
    val isCorrect: Boolean,
    val timestamp: Long = System.currentTimeMillis(),
    val feedback: String = ""
)
