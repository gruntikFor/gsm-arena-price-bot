package org.example.gsmArena.db.inter

import org.example.gsmArena.model.TimerData

interface Timer {
    fun addTimer(chatId: Long, timer: TimerData)
    fun stopTimer(chatId: Long)
    fun getTimers(): List<TimerData>
    fun getTimer(chatId: Long): TimerData?
}
