package com.example.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "sentences")
data class SentenceEntity(
  @PrimaryKey(autoGenerate = true) val id: Int = 0,
  val displayNumber: Int,
  val categoryEn: String,
  val categoryFa: String,
  val englishText: String,
  val persianText: String,
  val sourceName: String,
)

@Entity(tableName = "leitner_cards")
data class LeitnerCardEntity(
  @PrimaryKey val sentenceId: Int,
  val boxLevel: Int = 0,
  val nextReviewAtMillis: Long = 0L,
  val lastReviewedAtMillis: Long = 0L,
  val reviewCount: Int = 0,
  val isRemoved: Boolean = false,
)
