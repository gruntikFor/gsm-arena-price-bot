package org.example.gsmArena.service

import com.pengrad.telegrambot.TelegramBot
import com.pengrad.telegrambot.request.SendMessage
import org.example.gsmArena.LOGGER
import org.example.gsmArena.db.Database
import org.example.gsmArena.model.Data
import org.example.gsmArena.utils.sendMessage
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
                .filter { it.show }
                .map { simpleGet(it.url, it.selector, it.uuid) }
                .onEachIndexed { index, data -> data.id = index + 1 }
                .toMutableList()

            listData
                .filter { it.error }
                .forEach { database.hideErrorSite(uuid = it.uuid) }

            val prettyMessage: String =
                if (listData.isEmpty()) {
                    "Nothing to send. Empty sites list or getting error while retrieving ads prices"
                } else {
                    prettyMessage(listData)
                }

            sendMessage(bot, chatId, prettyMessage)
        } catch (e: Exception) {
            val text = "Sorry, I couldn't retrieve the ads data."
            LOGGER.error(e.stackTraceToString())
            LOGGER.error(text)
            val response = SendMessage(chatId, text)
            bot.execute(response)
        }
    }

    fun prettyMessage(filteredItems: MutableList<Data>): String {
        return filteredItems.map {
            if (it.error) {
                String.format(
                    "%d. ❌error getting data from site:\n %s\nselector: `%s`",
                    it.id,
                    it.urlString,
                    it.selector
                )
            } else {
                String.format("%d. [%s](%s) %s: %s ", it.id, it.host, it.urlString, it.adTitle, it.price)
            }
        }.toList().joinToString("\n")
    }
}
