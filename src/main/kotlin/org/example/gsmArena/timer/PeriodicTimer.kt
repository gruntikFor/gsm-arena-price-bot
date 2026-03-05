package org.example.gsmArena.timer

import com.pengrad.telegrambot.TelegramBot
import com.pengrad.telegrambot.request.SendMessage
import org.example.gsmArena.LOGGER
import org.example.gsmArena.db.repository.TimerRepository
import org.example.gsmArena.model.TimerData
import org.example.gsmArena.service.DataRetrievingService
import org.springframework.stereotype.Service
import java.time.ZoneOffset
import java.time.ZonedDateTime
import java.time.format.DateTimeFormatter
import kotlin.time.Duration
import kotlin.time.Duration.Companion.minutes

var DEFAULT_PERIOD: Duration = 30.minutes
var DEFAULT_TIMEZONE_HOUR = 3

@Service
class PeriodicTimer(
    val dataRetrievingService: DataRetrievingService,
    val timerRepository: TimerRepository
) {

    lateinit var bot: TelegramBot

    private var running: MutableMap<Long, Boolean> = HashMap()
    private var threads: MutableMap<Long, Thread?> = HashMap()

    fun startAll(bot: TelegramBot, period: Duration = DEFAULT_PERIOD) {
        this.bot = bot

        timerRepository.getTimers().forEach {
            runner(it, period)
        }
    }

    fun start(bot: TelegramBot, chatId: Long, period: Duration = DEFAULT_PERIOD) {
        this.bot = bot

        timerRepository.getTimer(chatId)?.let {
            runner(it, period)
        }
    }

    private fun stop(chatId: Long) {
        running[chatId] = false
        threads[chatId]?.interrupt()
    }

    fun stop(chatId: Long, bot: TelegramBot) {
        timerRepository.stopTimer(chatId)
        stop(chatId)
        bot.execute(SendMessage(chatId, "Stop scheduler"))
        LOGGER.info("stop schedule")
    }

    fun newTimer(chatId: Long, bot: TelegramBot, text: String) {
        val parts = text.split(" ")

        if (parts.size == 2) {
            try {
                val num1 = parts[1].toInt()

                if (!validateNumber(num1)) {
                    stop(chatId)
                    start(bot, chatId, DEFAULT_PERIOD)

                    bot.execute(
                        SendMessage(
                            chatId,
                            "Invalid value. Schedule set to 30 minutes. Valid values from 1 to 1440 minutes"
                        )
                    )
                } else {
                    timerRepository.addTimer(chatId, TimerData(chatId, num1, true))

                    stop(chatId)
                    start(bot, chatId, num1.minutes)

                    bot.execute(SendMessage(chatId, "Schedule set to $num1 minutes"))
                }
            } catch (_: NumberFormatException) {
                bot.execute(SendMessage(chatId, "Please enter a number"))
            }
        } else {
            stop(chatId)
            start(bot, chatId, DEFAULT_PERIOD)

            bot.execute(SendMessage(chatId, "Invalid value. Schedule set to 30 minutes"))
        }
    }

    fun validateNumber(minutes: Int): Boolean {
        return minutes in 1..1440
    }

    fun runner(timer: TimerData, period: Duration) {
        if (timer.enabled) {
            running[timer.chatId] = true
            threads[timer.chatId] = Thread {
                while (running[timer.chatId] == true) {
                    onTimerTick(timer.chatId)
                    Thread.sleep(period.inWholeMilliseconds)
                }
            }
            threads[timer.chatId]?.start()
        }
    }

    private fun onTimerTick(chatId: Long) {
        val dateTimePlus3 = ZonedDateTime.now(ZoneOffset.ofHours(DEFAULT_TIMEZONE_HOUR))

        if (dateTimePlus3.hour in 9..23) {
            dataRetrievingService.getAdsData(chatId, bot)
        } else {
            val formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss")
            LOGGER.info("I'm sleeping: ${dateTimePlus3.format(formatter)}")
        }
    }
}
