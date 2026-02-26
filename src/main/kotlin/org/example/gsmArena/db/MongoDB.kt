package org.example.gsmArena.db

import com.mongodb.client.model.Filters
import com.mongodb.client.model.ReplaceOptions
import com.mongodb.kotlin.client.MongoCollection
import org.bson.conversions.Bson
import org.example.gsmArena.model.SiteData
import org.example.gsmArena.model.TimerData
import org.example.gsmArena.model.UserData
import org.example.gsmArena.timer.DEFAULT_PERIOD
import java.util.UUID

class MongoDB(
    val mongoCollection: MongoCollection<SiteData>,
    val timerCollection: MongoCollection<TimerData>,
    val userCollection: MongoCollection<UserData>
) : Database {

    private val filterFunction = { chatId: Long -> Filters.eq("chatId", chatId) }

    override fun addSite(chatId: Long, site: SiteData) {
        val upsert = ReplaceOptions().upsert(true)
        val filter = Filters.eq("url", site.url)
        mongoCollection.replaceOne(filter, site, upsert)
    }

    override fun getSites(chatId: Long): List<SiteData> {
        val filter: Bson = Filters.eq("chatId", chatId)
        return mongoCollection.find(filter).toList()
    }

    override fun clear(chatId: Long) {
        val filter = filterFunction.invoke(chatId)
        mongoCollection.deleteMany(filter)
    }

    override fun deleteById(id: UUID) {
        val filter = Filters.eq("uuid", id)
        mongoCollection.deleteOne(filter)
    }

    override fun addTimer(chatId: Long, timer: TimerData) {
        val filter = Filters.eq("chatId", chatId)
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
        val filter = Filters.eq("chatId", chatId)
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
        val filter: Bson = Filters.eq("chatId", chatId)
        return timerCollection.find(filter).firstOrNull()
    }

    override fun getTimers(): List<TimerData> {
        return timerCollection.find().toList()
    }

    override fun addUser(chatId: Long, user: UserData) {
        val upsert = ReplaceOptions().upsert(true)
        val filter = Filters.eq("chatId", user.chatId)
        userCollection.replaceOne(filter, user, upsert)
    }

    override fun getUser(chatId: Long): UserData? {
        val filter: Bson = Filters.eq("chatId", chatId)
        return userCollection.find(filter).firstOrNull()
    }
}