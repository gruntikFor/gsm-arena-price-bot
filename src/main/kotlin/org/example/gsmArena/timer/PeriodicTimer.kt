package org.example.gsmArena.timer

import com.pengrad.telegrambot.TelegramBot
import org.example.gsmArena.LOGGER
import org.example.gsmArena.configuration.Configuration
import org.example.gsmArena.service.getAdsData
import org.springframework.stereotype.Service
import java.time.ZoneOffset
import java.time.ZonedDateTime
import java.time.format.DateTimeFormatter
import kotlin.time.Duration
import kotlin.time.Duration.Companion.hours

@Service
class PeriodicTimer(val config: Configuration) {

    var period: Duration = 1.hours
    lateinit var bot: TelegramBot

    private var isRunning = false
    private var thread: Thread? = null

    fun start(period: Duration, bot: TelegramBot) {
        this.period = period
        this.bot = bot

        if (!isRunning) {
            isRunning = true
            thread = Thread {
                while (isRunning) {
                    onTimerTick()
                    Thread.sleep(period.inWholeMilliseconds)
                }
            }
            thread?.start()
        }
    }

    fun stop() {
        isRunning = false
        thread?.interrupt()
    }

    private fun onTimerTick() {
        val dateTimePlus3 = getCurrentDataTime()

        if (dateTimePlus3.hour in 7..23) {
            getAdsData(config.chatId, bot)
        } else {
            val formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss")
            LOGGER.info("I'm sleeping: ${dateTimePlus3.format(formatter)}")
        }
    }

    private fun getCurrentDataTime(): ZonedDateTime {
        return ZonedDateTime.now(ZoneOffset.ofHours(3))
    }
}