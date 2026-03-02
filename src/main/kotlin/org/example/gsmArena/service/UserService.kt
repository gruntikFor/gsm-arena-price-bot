package org.example.gsmArena.service

import com.pengrad.telegrambot.TelegramBot
import com.pengrad.telegrambot.request.SendMessage
import org.example.gsmArena.LOGGER
import org.example.gsmArena.db.repository.UserRepository
import org.example.gsmArena.model.UserData
import org.springframework.stereotype.Service

@Service
class UserService(val userRepository: UserRepository) {

    fun addUser(chatId: Long, bot: TelegramBot) {
        userRepository.addUser(chatId, UserData(chatId, false))
    }

    fun getUser(chatId: Long, bot: TelegramBot) {
        val user = userRepository.getUser(chatId)

        if (user != null) {
            bot.execute(SendMessage(chatId, "User id: ${user.chatId}, banned: ${user.banned}"))
        } else {
            bot.execute(SendMessage(chatId, "User not found in database"))
        }
    }

    fun isUserBanned(chatId: Long, bot: TelegramBot): Boolean {
        val banned = userRepository.isUserBanned(chatId)

        if (banned) {
            LOGGER.warn("User banned: $chatId")
        }

        return banned
    }

    fun skipNoAdminTestMode(chatId: Long, bot: TelegramBot): Boolean {
        val skipMessage = !userRepository.isTestMode(chatId)

        if (skipMessage) {
            LOGGER.warn("You in a test mode. You are note admin or test mode is disabled. Send message only and env test-mode=true for admin with id: $chatId")
        }

        return skipMessage
    }
}
