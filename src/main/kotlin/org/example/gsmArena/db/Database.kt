package org.example.gsmArena.db

import org.example.gsmArena.model.SiteData
import org.example.gsmArena.model.TimerData

interface Database {
    fun addSite(chatId: Long, site: SiteData)
    fun getSites(chatId: Long): List<SiteData>
    fun clear(chatId: Long)
    fun addTimer(chatId: Long, timer: TimerData)
    fun stopTimer(chatId: Long)
    fun getTimers(): List<TimerData>
    fun getTimer(chatId: Long): TimerData?
}