package org.example.gsmArena.service

import com.pengrad.telegrambot.TelegramBot
import com.pengrad.telegrambot.request.SendMessage
import org.example.gsmArena.db.Database
import org.example.gsmArena.model.SiteData
import org.example.gsmArena.utils.sendMessage
import org.example.gsmArena.utils.simpleGet
import org.example.gsmArena.utils.validateUrl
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

                if (!validateUrl(bot, chatId, url)) return

                val retrieveData = simpleGet(url, replacesSelector)

                if (!retrieveData.error) {
                    val siteData = SiteData(
                        chatId = chatId,
                        title = "no title",
                        url = retrieveData.urlString,
                        selector = replacesSelector,
                        show = true
                    )

                    database.addSite(chatId, siteData)
                    database.getSites(chatId)

                    bot.execute(SendMessage(chatId, "New site added for notification"))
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

        sendMessage(bot, chatId, prettyMessage)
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
            /add_site or /add - add site for price watching. Example: /add_site https://5element.by/products/850465-monitor-aoc-q27b3cf2 .p-price__actual
            /ads - show price information
        """.trimIndent()

        bot.execute(SendMessage(chatId, prettyMessage))
    }

    //todo add replacer for X
    fun prettyAdsMessage(filteredItems: Collection<SiteData>): String {
        return filteredItems.mapIndexed { index, it ->
            if (!it.show) {
                String.format(
                    "%d. ❌*site:*\n `%s` \n" +
                            "*selector:*\n`%s`\n",
                    index + 1, it.url, it.selector
                )
            } else {
                String.format(
                    "%d. *site:*\n `%s` \n" +
                            "*selector:*\n`%s`\n",
                    index + 1, it.url, it.selector
                )
            }
        }.toList().joinToString("\n")
    }

    fun clear(chatId: Long, bot: TelegramBot) {
        database.clear(chatId)
        bot.execute(SendMessage(chatId, "All ads deleted"))
    }

    fun validateDeleteId(bot: TelegramBot, chatId: Long, id: String): Boolean {
        try {
            val toInt = id.toInt()

            if (toInt in 0..9999) return true
        } catch (_: Exception) {
            sendMessage(bot, chatId, "Invalid id: $id")
        }
        return false
    }

    fun deleteById(chatId: Long, bot: TelegramBot, text: String) {
        val parts = text.split(" ", limit = 3)

        if (parts.size == 2) {
            try {
                val idString = parts[1]

                if (!validateDeleteId(bot, chatId, idString)) return

                val sites = database.getSites(chatId)
                if (sites.isEmpty()) return

                val site = sites[(idString.toInt() - 1)]

                database.deleteById(site.uuid)
                bot.execute(SendMessage(chatId, "Ad with id $idString deleted"))
            } catch (_: Exception) {
                sendMessage(bot, chatId, "Invalid id")
            }
        }
    }
}
