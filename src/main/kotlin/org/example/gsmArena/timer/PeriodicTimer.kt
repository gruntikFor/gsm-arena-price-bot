package org.example.gsmArena.timer

import com.pengrad.telegrambot.TelegramBot
import com.pengrad.telegrambot.request.SendMessage
import org.example.gsmArena.LOGGER
import org.example.gsmArena.configuration.Configuration
import org.example.gsmArena.service.DataRetrievingService
import org.springframework.stereotype.Service
import java.time.ZoneOffset
import java.time.ZonedDateTime
import java.time.format.DateTimeFormatter
import kotlin.time.Duration
import kotlin.time.Duration.Companion.minutes

var DEFAULT_PERIOD: Duration = 30.minutes

@Service
class PeriodicTimer(val config: Configuration, val dataRetrievingService: DataRetrievingService) {

    var period: Duration = DEFAULT_PERIOD
    lateinit var bot: TelegramBot

    private var isRunning = false
    private var thread: Thread? = null

    fun start(period: Duration = DEFAULT_PERIOD, bot: TelegramBot) {
        this.bot = bot
        this.period = period

        //add all timers
        //check condition
        //show only when enabled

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

    private fun stop() {
        isRunning = false
        thread?.interrupt()
    }

    fun stop(chatId: Long?, bot: TelegramBot) {
        stop()
        bot.execute(SendMessage(chatId, "Stop scheduler"))
        LOGGER.info("stop schedule")
    }

    fun newTimer(chatId: Long?, bot: TelegramBot, text: String) {
        val parts = text.split(" ")

        if (parts.size == 2) {
            try {
                val num1 = parts[1].toInt()

                stop()
                start(num1.minutes, bot)

                bot.execute(SendMessage(chatId, "Schedule set to $num1 minutes"))
            } catch (_: NumberFormatException) {
                bot.execute(SendMessage(chatId, "Please enter a number"))
            }
        } else {
            stop()
            start(DEFAULT_PERIOD, bot)

            bot.execute(SendMessage(chatId, "Schedule set to 30 minutes"))
        }
    }

    private fun onTimerTick() {
        val dateTimePlus3 = ZonedDateTime.now(ZoneOffset.ofHours(3))

        if (dateTimePlus3.hour in 9..23) {
            dataRetrievingService.getAdsData(config.chatId, bot)
        } else {
            val formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss")
            LOGGER.info("I'm sleeping: ${dateTimePlus3.format(formatter)}")
        }
    }
}