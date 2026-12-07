package com.example.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Transaction
import kotlinx.coroutines.flow.Flow

@Dao
interface SentenceDao {
  @Query("SELECT * FROM sentences ORDER BY displayNumber ASC, id ASC")
  fun observeAllSentences(): Flow<List<SentenceEntity>>

  @Query("SELECT COUNT(*) FROM sentences")
  suspend fun getCount(): Int

  @Insert(onConflict = OnConflictStrategy.REPLACE)
  suspend fun insertAll(sentences: List<SentenceEntity>)

  @Query("DELETE FROM sentences WHERE id = :id")
  suspend fun deleteById(id: Int)

  @Query("DELETE FROM sentences")
  suspend fun deleteAll()

  @Transaction
  suspend fun replaceAll(sentences: List<SentenceEntity>) {
    deleteAll()
    insertAll(sentences)
  }
}

@Dao
interface LeitnerDao {
  @Query("SELECT * FROM leitner_cards")
  fun observeAllCards(): Flow<List<LeitnerCardEntity>>

  @Query("SELECT * FROM leitner_cards WHERE sentenceId = :sentenceId LIMIT 1")
  suspend fun getCard(sentenceId: Int): LeitnerCardEntity?

  @Insert(onConflict = OnConflictStrategy.REPLACE)
  suspend fun upsertCard(card: LeitnerCardEntity)

  @Query(
    "UPDATE leitner_cards SET isRemoved = 0, boxLevel = 0, nextReviewAtMillis = 0 WHERE sentenceId = :sentenceId"
  )
  suspend fun restoreCard(sentenceId: Int)

  @Query("DELETE FROM leitner_cards WHERE sentenceId = :sentenceId")
  suspend fun deleteBySentenceId(sentenceId: Int)

  @Query("DELETE FROM leitner_cards")
  suspend fun clearAll()
}
