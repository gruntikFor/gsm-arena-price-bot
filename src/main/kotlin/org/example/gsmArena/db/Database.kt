package org.example.gsmArena.db

import org.example.gsmArena.model.SiteData

interface Database {
    fun addSite(chatId: Long, site: SiteData)
    fun getSites(): List<SiteData>
    fun clear(chatId: Long)
}