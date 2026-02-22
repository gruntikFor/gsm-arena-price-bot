package org.example.gsmArena.callback

import com.pengrad.telegrambot.TelegramBot
import com.pengrad.telegrambot.model.Message
import org.example.gsmArena.LOGGER
import org.example.gsmArena.service.DataRetrievingService
import org.example.gsmArena.service.SiteService
import org.example.gsmArena.service.UserService
import org.example.gsmArena.timer.PeriodicTimer
import org.springframework.stereotype.Service

@Service
class CommandsCallBack(
    val dataRetrievingService: DataRetrievingService,
    val periodicTimer: PeriodicTimer,
    val siteService: SiteService,
    val userService: UserService
) {

    fun run(message: Message?, bot: TelegramBot) {
        if (message != null) {
            val chatId = message.chat().id()
            val text = message.text().replace("\\s+".toRegex(), " ")
            LOGGER.info("\nChat id: $chatId Text: $text")

            when {
                text == "/start" || text == "/info" -> dataRetrievingService.getAdsData(chatId, bot)
                text == "/stop" -> periodicTimer.stop(chatId, bot)
                text == "/clear" -> siteService.clear(chatId, bot)
                text == "/user-info" -> userService.getUser(chatId, bot)
                text.startsWith("/timer") -> periodicTimer.newTimer(chatId, bot, text)
                text.startsWith("/add_site") -> siteService.addSite(chatId, bot, text)
                text.startsWith("/ads") -> siteService.sites(chatId, bot)
                else -> siteService.help(chatId, bot)
            }
        }
    }
}