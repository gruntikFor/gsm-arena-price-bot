package org.example.gsmArena.db

import org.example.gsmArena.model.SiteData

class FakeDB : Database {

    private var sites: HashMap<Long, ArrayList<SiteData>> = HashMap()

    override fun addSite(chatId: Long, site: SiteData) {
        if (this.sites[chatId].isNullOrEmpty()) {
            this.sites[chatId] = arrayListOf(site)
        } else {
            this.sites[chatId]?.add(site)
        }
    }

    override fun getSites(chatId: Long): List<SiteData> {
        return this.sites[chatId] ?: ArrayList()
    }

    override fun clear(chatId: Long) {
        sites[chatId]?.clear()
    }
}