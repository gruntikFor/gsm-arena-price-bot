package org.example.gsmArena.db.inter

import org.example.gsmArena.model.UserData

interface User {
    fun addUser(chatId: Long, user: UserData)
    fun getUser(chatId: Long): UserData?
    fun isUserBanned(chatId: Long): Boolean
    fun isTestMode(chatId: Long): Boolean
}
