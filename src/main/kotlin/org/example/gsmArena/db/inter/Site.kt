package org.example.gsmArena.db.inter

import org.example.gsmArena.model.SiteData
import java.util.*

interface Site {
    fun addSite(chatId: Long, site: SiteData)
    fun getSites(chatId: Long): List<SiteData>
    fun clear(chatId: Long)
    fun deleteById(id: UUID)
    fun hideErrorSite(uuid: UUID)
}
