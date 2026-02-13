package org.example.gsmArena.db

import com.mongodb.client.model.Filters
import com.mongodb.kotlin.client.MongoCollection
import org.example.gsmArena.model.SiteData

class MongoDB(val mongoCollection: MongoCollection<SiteData>) : Database {

    override fun addSite(chatId: Long, site: SiteData) {
        mongoCollection.insertOne(site)
    }

    override fun getSites(): List<SiteData> {
        return mongoCollection.find().toList()
    }

    override fun clear(chatId: Long) {
        val filter = Filters.eq("chatId", chatId)
        mongoCollection.deleteMany(filter)
    }
}