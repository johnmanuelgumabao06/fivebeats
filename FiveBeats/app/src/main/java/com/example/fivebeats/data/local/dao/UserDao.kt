package com.example.fivebeats.data.local.dao

import androidx.room.*
import com.example.fivebeats.data.local.entity.ExperienceEntity
import com.example.fivebeats.data.local.entity.UserEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface UserDao {

    // ── User profile ─────────────────────────────────────────────────────────

    @Query("SELECT * FROM user_profile WHERE id = 1 LIMIT 1")
    fun observeUser(): Flow<UserEntity?>

    @Query("SELECT * FROM user_profile WHERE id = 1 LIMIT 1")
    suspend fun getUser(): UserEntity?

    /** Insert on first launch; ignore if row already exists. */
    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertUser(user: UserEntity)

    /** Full profile update. */
    @Update
    suspend fun updateUser(user: UserEntity)

    // ── Experience ────────────────────────────────────────────────────────────

    @Query("SELECT * FROM experience WHERE userId = 1 ORDER BY id ASC")
    fun observeExperiences(): Flow<List<ExperienceEntity>>

    @Query("SELECT * FROM experience WHERE userId = 1 ORDER BY id ASC")
    suspend fun getExperiences(): List<ExperienceEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertExperience(experience: ExperienceEntity): Long

    @Update
    suspend fun updateExperience(experience: ExperienceEntity)

    @Delete
    suspend fun deleteExperience(experience: ExperienceEntity)

    @Query("DELETE FROM experience WHERE userId = 1")
    suspend fun deleteAllExperiences()

    /** Replace all experiences for user in one transaction. */
    @Transaction
    suspend fun replaceExperiences(experiences: List<ExperienceEntity>) {
        deleteAllExperiences()
        experiences.forEach { insertExperience(it) }
    }
}
