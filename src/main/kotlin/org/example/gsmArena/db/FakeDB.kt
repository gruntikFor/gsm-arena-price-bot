package org.example.gsmArena.db

import org.example.gsmArena.model.SiteData
import org.springframework.stereotype.Service

@Service
class FakeDB : Database {

    private var sites: ArrayList<SiteData> = ArrayList();

    override fun addSite(site: SiteData) {
        this.sites.add(site)
    }

    override fun getSites(): Collection<SiteData> {
        return this.sites
    }
}