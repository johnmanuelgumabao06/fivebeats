package com.example.fivebeats.data

import com.example.fivebeats.data.local.dao.ProjectDao
import com.example.fivebeats.data.local.dao.ScheduleEventDao
import com.example.fivebeats.data.local.dao.ScriptDao
import com.example.fivebeats.data.local.dao.UserDao
import com.example.fivebeats.data.local.entity.ExperienceEntity
import com.example.fivebeats.data.local.entity.ProjectEntity
import com.example.fivebeats.data.local.entity.ScheduleEventEntity
import com.example.fivebeats.data.local.entity.ScriptEntity
import com.example.fivebeats.data.local.entity.UserEntity
import kotlinx.coroutines.flow.Flow

class AppRepository(
    private val userDao: UserDao,
    private val projectDao: ProjectDao,
    private val scriptDao: ScriptDao,
    private val scheduleEventDao: ScheduleEventDao      // ← new
) {

    // ── User / Profile ────────────────────────────────────────────────────────

    val userFlow: Flow<UserEntity?> = userDao.observeUser()
    val experiencesFlow: Flow<List<ExperienceEntity>> = userDao.observeExperiences()

    suspend fun saveProfile(user: UserEntity) {
        userDao.insertUser(user)
        userDao.updateUser(user)
    }

    suspend fun saveExperiences(experiences: List<ExperienceEntity>) {
        userDao.replaceExperiences(experiences)
    }

    // ── Projects ──────────────────────────────────────────────────────────────

    val projectsFlow: Flow<List<ProjectEntity>> = projectDao.observeAll()

    fun searchProjects(query: String): Flow<List<ProjectEntity>> =
        projectDao.search(query)

    suspend fun addProject(project: ProjectEntity): Long =
        projectDao.insert(project)

    suspend fun updateProject(project: ProjectEntity) =
        projectDao.update(project)

    suspend fun deleteProject(project: ProjectEntity) =
        projectDao.delete(project)

    // ── Scripts ───────────────────────────────────────────────────────────────

    fun scriptsFlow(projectId: Long): Flow<List<ScriptEntity>> =
        scriptDao.observeByProject(projectId)

    suspend fun addScript(script: ScriptEntity): Long =
        scriptDao.insert(script)

    suspend fun deleteScript(script: ScriptEntity) =
        scriptDao.delete(script)

    // ── Schedule Events ───────────────────────────────────────────────────────

    fun scheduleEventsForDay(year: Int, month: Int, day: Int): Flow<List<ScheduleEventEntity>> =
        scheduleEventDao.observeForDay(year, month, day)

    /**
     * Live stream of all events between [fromYmd] and [toYmd] (inclusive),
     * both expressed as YYYYMMDD integers (month is 1-based here).
     */
    fun scheduleEventsUpcoming(fromYmd: Int, toYmd: Int): Flow<List<ScheduleEventEntity>> =
        scheduleEventDao.observeUpcoming(fromYmd, toYmd)

    suspend fun addScheduleEvent(event: ScheduleEventEntity): Long =
        scheduleEventDao.insert(event)

    suspend fun updateScheduleEvent(event: ScheduleEventEntity) =
        scheduleEventDao.update(event)

    suspend fun deleteScheduleEvent(event: ScheduleEventEntity) =
        scheduleEventDao.delete(event)
}