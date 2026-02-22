package org.example.gsmArena.service

import com.pengrad.telegrambot.TelegramBot
import com.pengrad.telegrambot.request.SendMessage
import org.example.gsmArena.db.Database
import org.example.gsmArena.model.UserData
import org.springframework.beans.factory.annotation.Qualifier
import org.springframework.stereotype.Service

@Service
class UserService(@Qualifier("mongoDB") val database: Database) {

    fun addUser(chatId: Long, bot: TelegramBot) {
        database.addUser(chatId, UserData(chatId, false))
    }

    fun getUser(chatId: Long, bot: TelegramBot) {
        val user = database.getUser(chatId)

        if (user != null) {
            bot.execute(SendMessage(chatId, "User id: ${user.chatId}, banned: ${user.banned}"))
        } else {
            bot.execute(SendMessage(chatId, "User not found in database"))
        }
    }
}
