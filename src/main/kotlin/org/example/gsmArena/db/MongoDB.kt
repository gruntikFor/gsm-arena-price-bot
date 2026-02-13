package org.example.gsmArena.db

import com.mongodb.kotlin.client.MongoCollection
import org.example.gsmArena.model.SiteData
import org.springframework.stereotype.Service

@Service("mongoDB")
class MongoDB(val mongoCollection: MongoCollection<SiteData>) : Database {

    override fun addSite(chatId: Long, site: SiteData) {
        mongoCollection.insertOne(site)
    }

    override fun getSites(): List<SiteData> {
        return mongoCollection.find().toList()
    }
}