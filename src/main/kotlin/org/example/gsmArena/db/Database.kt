package org.example.gsmArena.db

import org.example.gsmArena.model.SiteData
import org.example.gsmArena.model.TimerData
import org.example.gsmArena.model.UserData
import java.util.*

interface Database {
    fun addSite(chatId: Long, site: SiteData)
    fun getSites(chatId: Long): List<SiteData>
    fun clear(chatId: Long)
    fun addTimer(chatId: Long, timer: TimerData)
    fun stopTimer(chatId: Long): Unit = throw RuntimeException("Not implemented yet")
    fun getTimers(): List<TimerData> = throw RuntimeException("Not implemented yet")
    fun getTimer(chatId: Long): TimerData? = throw RuntimeException("Not implemented yet")
    fun addUser(chatId: Long, user: UserData): Unit = throw RuntimeException("Not implemented yet")
    fun getUser(chatId: Long): UserData? = throw RuntimeException("Not implemented yet")
    fun deleteById(id: UUID): Unit = throw RuntimeException("Not implemented yet")
    fun isUserBanned(chatId: Long): Boolean = throw RuntimeException("Not implemented yet")
    fun isTestMode(chatId: Long): Boolean = throw RuntimeException("Not implemented yet")
    fun hideErrorSite(uuid: UUID): Unit = throw RuntimeException("Not implemented yet")
}