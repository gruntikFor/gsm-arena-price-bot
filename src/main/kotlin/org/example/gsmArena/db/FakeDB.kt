package org.example.gsmArena.db

import com.mongodb.kotlin.client.MongoCollection
import org.example.gsmArena.model.SiteData

class FakeDB(val mongoCollection: MongoCollection<SiteData>) : Database {

    private var sites: ArrayList<SiteData> = ArrayList();

    override fun addSite(chatId: Long, site: SiteData) {
        this.sites.add(site)
    }

    override fun getSites(): List<SiteData> {
        return this.sites
    }

    override fun clear(chatId: Long) {
        sites.clear()
    }
}