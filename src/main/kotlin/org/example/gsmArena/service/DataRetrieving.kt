package org.example.gsmArena.service

import com.pengrad.telegrambot.TelegramBot
import com.pengrad.telegrambot.model.request.ParseMode
import com.pengrad.telegrambot.request.SendMessage
import org.example.gsmArena.LOGGER
import org.example.gsmArena.configuration.URL_1
import org.example.gsmArena.configuration.URL_2
import org.example.gsmArena.model.Data
import org.example.gsmArena.utils.simpleGet

fun getAdsData(chatId: Long, bot: TelegramBot) {
    LOGGER.info("get gsm arena data")

    try {
        val data1 = simpleGet(URL_1)
        val data2 = simpleGet(URL_2)

        val prettyMessage = prettyMessage(listOf(data1, data2))

        val request = SendMessage(chatId, prettyMessage)
            .parseMode(ParseMode.Markdown)

        val execute = bot.execute(request)

        if (!execute.isOk) {
            println("telegram error message: $execute")
        }

        LOGGER.info("Send:\n$prettyMessage")

    } catch (_: Exception) {
        val response = SendMessage(chatId, "Sorry, I couldn't retrieve the gsm arena data.")
        bot.execute(response)
    }
}

fun prettyMessage(filteredItems: List<Data>): String {
    return filteredItems.mapIndexed { index, it ->
        String.format("%d. %s: %s", index + 1, it.title, it.price)
    }.toList().joinToString("\n")
}
