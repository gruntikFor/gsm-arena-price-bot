package org.example.gsmArena.callback

import com.pengrad.telegrambot.TelegramBot
import com.pengrad.telegrambot.model.Message
import com.pengrad.telegrambot.request.SendMessage
import org.example.gsmArena.service.getAdsData

fun commandsCallBack(message: Message?, bot: TelegramBot) {
    if (message != null) {
        val chatId = message.chat().id()
        val text = message.text()

        if (text == "/start") {
            getAdsData(chatId, bot)
        } else if (text == "/info") {
            getAdsData(chatId, bot)
        } else if (text == "/stop") {
//            stop(chatId, bot)
        } else if (text.startsWith("/timer")) {
//            timer(chatId, bot, text)
        } else {
            val response = SendMessage(chatId, "Sorry, I don't understand that command.")
            bot.execute(response)
        }
    }
}