package org.example.gsmArena.callback

import com.pengrad.telegrambot.TelegramBot
import com.pengrad.telegrambot.model.Message
import org.example.gsmArena.LOGGER
import org.example.gsmArena.service.DataRetrievingService
import org.example.gsmArena.service.SiteService
import org.example.gsmArena.service.UserService
import org.example.gsmArena.timer.PeriodicTimer
import org.example.gsmArena.utils.validateMessageLength
import org.springframework.stereotype.Service
import java.util.Locale.getDefault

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

            //todo move to one method
            if (!validateMessageLength(bot, chatId, text)) return
            if (userService.isUserBanned(chatId, bot)) return
            if (userService.skipNoAdminTestMode(chatId, bot)) return

            val parts = text.split(" ")
            val command = parts[0].lowercase(getDefault())

            when {
                command == "/start" || text == "/info" -> dataRetrievingService.getAdsData(chatId, bot)
                command == "/stop" -> periodicTimer.stop(chatId, bot)
                command == "/clear" -> siteService.clear(chatId, bot)
                command.startsWith("/delete") -> siteService.deleteById(chatId, bot, text)
                command == "/user-info" -> userService.getUser(chatId, bot)
                command.startsWith("/timer") -> periodicTimer.newTimer(chatId, bot, text)
                command.startsWith("/add_site") || command.startsWith("/add")
                    -> siteService.addSite(chatId, bot, text)

                command.startsWith("/ads") -> siteService.sites(chatId, bot)
                else -> siteService.help(chatId, bot)
            }
        }
    }
}