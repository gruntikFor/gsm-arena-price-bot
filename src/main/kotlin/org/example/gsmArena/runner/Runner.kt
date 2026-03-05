package org.example.gsmArena.runner

import com.pengrad.telegrambot.TelegramBot
import com.pengrad.telegrambot.UpdatesListener
import org.example.gsmArena.LOGGER
import org.example.gsmArena.callback.CommandsCallBack
import org.example.gsmArena.configuration.Configuration
import org.example.gsmArena.timer.PeriodicTimer
import org.springframework.stereotype.Service
import kotlin.concurrent.thread

@Service
class Runner(
    val configuration: Configuration,
    val periodicTimer: PeriodicTimer,
    val commandsCallBack: CommandsCallBack
) {

    fun run() {
        val bot = TelegramBot(configuration.telegramToken)

        thread {
            periodicTimer.startAll(bot = bot)
        }

        LOGGER.info("start service")

        bot.setUpdatesListener { updates ->
            updates.forEach { update ->
                commandsCallBack.run(update.message(), bot)
            }

            UpdatesListener.CONFIRMED_UPDATES_ALL
        }

        Thread.currentThread().join()
    }
}
