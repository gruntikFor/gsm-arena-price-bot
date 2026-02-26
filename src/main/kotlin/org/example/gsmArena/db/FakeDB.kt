package org.example.gsmArena.db

import org.example.gsmArena.model.SiteData
import org.example.gsmArena.model.TimerData
import org.example.gsmArena.model.UserData

class FakeDB : Database {

    private var sites: HashMap<Long, ArrayList<SiteData>> = HashMap()
    private var timers: HashMap<Long, ArrayList<TimerData>> = HashMap()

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

    override fun addTimer(chatId: Long, timer: TimerData) {
        if (this.timers[chatId].isNullOrEmpty()) {
            this.timers[chatId] = arrayListOf(timer)
        } else {
            this.timers[chatId]?.add(timer)
        }
    }

    override fun stopTimer(chatId: Long) {
        TODO("Not yet implemented")
    }

    override fun getTimers(): List<TimerData> {
        TODO("Not yet implemented")
    }

    override fun getTimer(chatId: Long): TimerData? {
        TODO("Not yet implemented")
    }

    override fun addUser(chatId: Long, user: UserData) {
        TODO("Not yet implemented")
    }

    override fun getUser(chatId: Long): UserData? {
        TODO("Not yet implemented")
    }

    override fun deleteById(id: String) {
        TODO("Not yet implemented")
    }
}