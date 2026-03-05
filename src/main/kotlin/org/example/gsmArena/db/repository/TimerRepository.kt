package org.example.gsmArena.db.repository

import com.mongodb.client.model.Filters
import com.mongodb.client.model.ReplaceOptions
import com.mongodb.kotlin.client.MongoCollection
import org.example.gsmArena.db.inter.Timer
import org.example.gsmArena.model.SiteData
import org.example.gsmArena.model.TimerData
import org.example.gsmArena.timer.DEFAULT_PERIOD
import org.springframework.stereotype.Repository

@Repository
class TimerRepository(val timerCollection: MongoCollection<TimerData>) : Timer {

    private val chatIdFilterFunction = { chatId: Long -> Filters.eq(SiteData::chatId.name, chatId) }

    override fun addTimer(chatId: Long, timer: TimerData) {
        val filter = chatIdFilterFunction.invoke(chatId)
        val findTimers = timerCollection.find(filter).toList()
        val findTimer = findTimers.firstOrNull()

        if (findTimer == null) {
            timerCollection.insertOne(timer)
        } else {
            findTimer.minutes = timer.minutes
            findTimer.enabled = timer.enabled
            timerCollection.replaceOne(filter, findTimer, ReplaceOptions().upsert(true))
        }
    }

    override fun stopTimer(chatId: Long) {
        val filter = chatIdFilterFunction.invoke(chatId)
        val findTimer = timerCollection.find(filter).toList().firstOrNull()

        if (findTimer == null) {
            timerCollection.insertOne(
                TimerData(chatId, DEFAULT_PERIOD.inWholeMinutes.toInt(), false)
            )
        } else {
            findTimer.enabled = false
            timerCollection.replaceOne(filter, findTimer, ReplaceOptions().upsert(true))
        }
    }

    override fun getTimer(chatId: Long): TimerData? {
        val filter = chatIdFilterFunction.invoke(chatId)
        return timerCollection.find(filter).firstOrNull()
    }

    override fun getTimers(): List<TimerData> {
        return timerCollection.find().toList()
    }
}
