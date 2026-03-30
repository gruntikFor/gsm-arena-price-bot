package org.example.gsmArena.db.repository

import com.mongodb.client.model.Filters
import com.mongodb.client.model.ReplaceOptions
import com.mongodb.client.model.Updates
import com.mongodb.kotlin.client.MongoCollection
import org.example.gsmArena.db.inter.Site
import org.example.gsmArena.model.SiteData
import org.springframework.stereotype.Repository
import java.util.*

@Repository
class SiteRepository(val siteCollection: MongoCollection<SiteData>) : Site {

    private val chatIdFilterFunction = { chatId: Long -> Filters.eq(SiteData::chatId.name, chatId) }

    override fun addSite(chatId: Long, site: SiteData) {
        val upsert = ReplaceOptions().upsert(true)
        val filterUrl = Filters.eq(SiteData::url.name, site.url)
        val filterSelector = Filters.eq(SiteData::selector.name, site.selector)
        val filter = Filters.and(filterUrl, filterSelector)
        siteCollection.replaceOne(filter, site, upsert)
    }

    override fun getSites(chatId: Long): List<SiteData> {
        val filter = chatIdFilterFunction.invoke(chatId)
        return siteCollection.find(filter).toList()
    }

    override fun clear(chatId: Long) {
        val filter = chatIdFilterFunction.invoke(chatId)
        siteCollection.deleteMany(filter)
    }

    override fun deleteById(id: UUID) {
        val filter = Filters.eq(SiteData::uuid.name, id)
        siteCollection.deleteOne(filter)
    }

    override fun hideErrorSite(uuid: UUID) {
        val filter = Filters.eq(SiteData::uuid.name, uuid)
        val find = siteCollection.find(filter).firstOrNull()

        if (find != null) {
            val update = Updates.set(SiteData::show.name, false)
            siteCollection.updateOne(filter, update)
        }
    }
}
