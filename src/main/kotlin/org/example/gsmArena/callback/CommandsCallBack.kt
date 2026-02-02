package org.example.gsmArena.callback

import com.pengrad.telegrambot.TelegramBot
import com.pengrad.telegrambot.model.Message
import com.pengrad.telegrambot.request.SendMessage
import org.example.gsmArena.service.DataRetrieving
import org.example.gsmArena.timer.PeriodicTimer
import org.springframework.stereotype.Service

@Service
class CommandsCallBack(val dataRetrieving: DataRetrieving, val periodicTimer: PeriodicTimer) {

    fun run(message: Message?, bot: TelegramBot) {
        if (message != null) {
            val chatId = message.chat().id()
            val text = message.text()

            if (text == "/start") {
                dataRetrieving.getAdsData(chatId, bot)
            } else if (text == "/info") {
                dataRetrieving.getAdsData(chatId, bot)
            } else if (text == "/stop") {
                periodicTimer.stop(chatId, bot)
            } else if (text.startsWith("/timer")) {
                periodicTimer.newTimer(chatId, bot, text)
            } else {
                val response = SendMessage(chatId, "Sorry, I don't understand that command.")
                bot.execute(response)
            }
        }
    }
}