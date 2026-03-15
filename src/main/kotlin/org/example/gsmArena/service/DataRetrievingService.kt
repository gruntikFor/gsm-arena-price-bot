package org.example.gsmArena.service

import com.fasterxml.jackson.databind.ObjectMapper
import com.fasterxml.jackson.module.kotlin.jacksonObjectMapper
import com.pengrad.telegrambot.TelegramBot
import com.pengrad.telegrambot.request.SendMessage
import org.example.gsmArena.LOGGER
import org.example.gsmArena.db.repository.SiteRepository
import org.example.gsmArena.model.Data
import org.example.gsmArena.utils.PRICE_MAX_LENGTH
import org.example.gsmArena.utils.sendMessage
import org.example.gsmArena.utils.simpleGet
import org.redisson.Redisson
import org.redisson.api.RedissonClient
import org.redisson.codec.JsonJacksonCodec
import org.redisson.config.Config
import org.springframework.data.redis.core.StringRedisTemplate
import org.springframework.stereotype.Service
import java.util.Locale

@Service
class DataRetrievingService(
    val siteRepository: SiteRepository,
    val userService: UserService,
    private val redisDataService: RedisDataService
) {

    fun getAdsData(chatId: Long, bot: TelegramBot) {
        LOGGER.info("get price from sites")
        userService.addUser(chatId)

        try {
            val listData = siteRepository.getSites(chatId)
                .filter { it.show }
                .map { simpleGet(redisDataService, it.url, it.selector, it.uuid) }
                .onEachIndexed { index, data -> data.id = index + 1 }
                .toMutableList()

            listData
                .filter { it.error }
                .forEach { siteRepository.hideErrorSite(uuid = it.uuid) }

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
                    Locale.ENGLISH,
                    "%d. ❌error getting data from site:\n %s\nselector: `%s`",
                    it.id,
                    it.urlString,
                    it.selector
                )
            } else {
                String.format(
                    Locale.ENGLISH,
                    "%d. [%s](%s) %s: %s ",
                    it.id, it.host, it.urlString, it.adTitle, it.price.take(PRICE_MAX_LENGTH)
                )
            }
        }.toList().joinToString("\n")
    }
}
