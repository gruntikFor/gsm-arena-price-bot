package org.example.gsmArena.db

import org.example.gsmArena.model.SiteData

interface Database {
    fun addSite(site: SiteData)
    fun getSites(): Collection<SiteData>
}