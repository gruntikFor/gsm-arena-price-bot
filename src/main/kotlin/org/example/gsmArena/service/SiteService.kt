package org.example.gsmArena.service

import com.pengrad.telegrambot.TelegramBot
import com.pengrad.telegrambot.model.request.ParseMode
import com.pengrad.telegrambot.request.SendMessage
import org.example.gsmArena.LOGGER
import org.example.gsmArena.db.Database
import org.example.gsmArena.model.SiteData
import org.example.gsmArena.utils.simpleGet
import org.springframework.beans.factory.annotation.Qualifier
import org.springframework.stereotype.Service

@Service
class SiteService(@Qualifier("mongoDB") val database: Database) {

    fun addSite(chatId: Long, bot: TelegramBot, text: String) {
        val parts = text.split(" ", limit = 3)

        if (parts.size == 3) {
            try {
                val replacesSelector = parts[2].replace("\\s+".toRegex(), "")

                val url = parts[1]
                val retrieveData = simpleGet(url, replacesSelector)

                if (!retrieveData.error) {
                    val siteData = SiteData(
                        chatId = chatId,
                        title = "no title",
                        url = url,
                        selector = replacesSelector,
                        show = true
                    )

                    database.addSite(chatId, siteData)
                    database.getSites(chatId)

                    bot.execute(SendMessage(chatId, "New site added for $chatId"))
                } else {
                    bot.execute(SendMessage(chatId, "Error getting price from site. Site not added"))
                }
            } catch (_: NumberFormatException) {
                bot.execute(SendMessage(chatId, "Please enter a number"))
            }
        } else {
            bot.execute(
                SendMessage(
                    chatId, "Wrong message format. " +
                            "Please enter in format: /add_site http://vk.com/item .selectorClass"
                )
            )
        }
    }

    fun sites(chatId: Long, bot: TelegramBot) {
        val prettyMessage = prettyAdsMessage(database.getSites(chatId))
            .ifEmpty { "Ads list is empty" }

        val request = SendMessage(chatId, prettyMessage)
            .parseMode(ParseMode.Markdown)

        val execute = bot.execute(request)

        if (!execute.isOk) {
            LOGGER.error(execute.description())
        }
    }

    fun help(chatId: Long, bot: TelegramBot) {
        val prettyMessage = """
            Unknown command
            Available commands:
            /start - start timer
            /stop - stop notification timer
            /info - show price info
            /clear - clear sites
            /timer - set timer
            /add_site - add site for price watching. Example: /add_site https://5element.by/products/850465-monitor-aoc-q27b3cf2 .p-price__actual
            /ads - show price information
        """.trimIndent()

        bot.execute(SendMessage(chatId, prettyMessage))
    }

    fun prettyAdsMessage(filteredItems: Collection<SiteData>): String {
        return filteredItems.mapIndexed { index, it ->
            String.format("%d. site: %s `${it.selector}`", index + 1, it.url)
        }.toList().joinToString("\n")
    }

    fun clear(chatId: Long, bot: TelegramBot) {
        database.clear(chatId)
        bot.execute(SendMessage(chatId, "All ads deleted"))
    }
}
