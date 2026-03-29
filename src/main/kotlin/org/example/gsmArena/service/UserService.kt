package org.example.gsmArena.service

import com.pengrad.telegrambot.TelegramBot
import com.pengrad.telegrambot.request.SendMessage
import org.example.gsmArena.LOGGER
import org.example.gsmArena.db.repository.UserRepository
import org.example.gsmArena.model.UserData
import org.springframework.stereotype.Service

@Service
class UserService(val userRepository: UserRepository) {

    fun addUser(chatId: Long) {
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

    fun isUserBanned(chatId: Long): Boolean {
        val banned = userRepository.isUserBanned(chatId)

        if (banned) {
            LOGGER.warn("User banned: $chatId")
        }

        return banned
    }

    fun skipNoAdminTestMode(chatId: Long): Boolean {

        if(1==1) return false;

        val skipMessage = !userRepository.isTestMode(chatId)

        if (skipMessage) {
            LOGGER.warn(
                "You in a test mode. You are not an admin or test mode is disabled. " +
                        "Send message only and env test-mode=true for admin with id: $chatId"
            )
        }

        return skipMessage
    }
}
