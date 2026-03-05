package org.example.gsmArena.utils

import com.pengrad.telegrambot.TelegramBot
import com.pengrad.telegrambot.model.request.ParseMode
import com.pengrad.telegrambot.request.SendMessage
import org.example.gsmArena.LOGGER
import org.example.gsmArena.service.UserService

const val PRICE_MAX_LENGTH = 10

private const val MESSAGE_MAX_LENGTH = 1000
private val INVALID_PREFIXES = listOf("ftp", "file")

fun sendMessage(bot: TelegramBot, chatId: Long, message: String) {
    val request = SendMessage(chatId, message)
        .parseMode(ParseMode.Markdown)

    val execute = bot.execute(request)

    if (!execute.isOk) {
        LOGGER.error("ALERT telegram error -" + execute.description())
    }

    LOGGER.info("ChatId: $chatId Send:\n$message")
}

fun validateMessageLength(bot: TelegramBot, chatId: Long, message: String): Boolean {
    if (message.length > MESSAGE_MAX_LENGTH) {
        sendMessage(bot, chatId, "Max message length is $MESSAGE_MAX_LENGTH")
        return false
    }
    return true
}

fun validateUrl(bot: TelegramBot, chatId: Long, url: String): Boolean {
    INVALID_PREFIXES.firstOrNull { url.startsWith(it) }?.let {
        sendMessage(bot, chatId, "Invalid URL")
        return false
    }

    return true
}

fun skipMessage(userService: UserService, bot: TelegramBot, chatId: Long, text: String): Boolean {
    return !validateMessageLength(bot, chatId, text) ||
            userService.isUserBanned(chatId) ||
            userService.skipNoAdminTestMode(chatId)
}
