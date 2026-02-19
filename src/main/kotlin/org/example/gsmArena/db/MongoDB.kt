package org.example.gsmArena.db

import com.mongodb.client.model.Filters
import com.mongodb.client.model.ReplaceOptions
import com.mongodb.kotlin.client.MongoCollection
import org.example.gsmArena.model.SiteData

class MongoDB(val mongoCollection: MongoCollection<SiteData>) : Database {

    override fun addSite(chatId: Long, site: SiteData) {
        val upsert = ReplaceOptions().upsert(true)
        val filter = Filters.eq("url", site.url)
        mongoCollection.replaceOne(filter, site, upsert)
    }

    override fun getSites(chatId: Long): List<SiteData> {
        val filter = Filters.eq("chatId", chatId)
        return mongoCollection.find(filter).toList()
    }

    override fun clear(chatId: Long) {
        val filter = Filters.eq("chatId", chatId)
        mongoCollection.deleteMany(filter)
    }
}