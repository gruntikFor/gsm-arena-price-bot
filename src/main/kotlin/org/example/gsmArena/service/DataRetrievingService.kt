package org.example.gsmArena.service

import com.pengrad.telegrambot.TelegramBot
import com.pengrad.telegrambot.model.request.ParseMode
import com.pengrad.telegrambot.request.SendMessage
import org.example.gsmArena.LOGGER
import org.example.gsmArena.db.Database
import org.example.gsmArena.model.Data
import org.example.gsmArena.utils.simpleGet
import org.springframework.beans.factory.annotation.Qualifier
import org.springframework.stereotype.Service

@Service
class DataRetrievingService(
    @Qualifier("mongoDB") val database: Database,
    val userService: UserService
) {

    fun getAdsData(chatId: Long, bot: TelegramBot) {
        LOGGER.info("get price from sites")
        userService.addUser(chatId, bot)

        try {
            val listData = database.getSites(chatId)
                .map { simpleGet(it.url, it.selector) }
                .toMutableList()

            var prettyMessage: String

            if (listData.isEmpty()) {
                prettyMessage = "Nothing to send. Empty sites list or getting error while retrieving ads prices"
            } else {
                prettyMessage = prettyMessage(listData)
            }

            val request = SendMessage(chatId, prettyMessage)
                .parseMode(ParseMode.Markdown)

            val execute = bot.execute(request)

            if (!execute.isOk) {
                LOGGER.error("ALERT ALERT - telegram error message: ${execute.description()}")
            }

            LOGGER.info("Send:\n$prettyMessage")

        } catch (e: Exception) {
            val text = "Sorry, I couldn't retrieve the gsm arena data."
            LOGGER.error(e.stackTraceToString())
            LOGGER.error(text)
            val response = SendMessage(chatId, text)
            bot.execute(response)
        }
    }

    fun prettyMessage(filteredItems: MutableList<Data>): String {
        return filteredItems.mapIndexed { index, it ->
            if (it.error) {
                String.format("%d. ❌site: %s\nselector: `${it.selector}`", index + 1, it.urlString)
            } else {
                String.format("%d. [%s](%s) %s: %s ", index + 1, it.host, it.urlString, it.adTitle, it.price)
            }
        }.toList().joinToString("\n")
    }
}
