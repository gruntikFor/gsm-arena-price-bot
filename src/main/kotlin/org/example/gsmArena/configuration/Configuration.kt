package org.example.gsmArena.configuration

import org.springframework.stereotype.Component
import java.io.FileInputStream
import java.util.*

@Component
class Configuration {

    var telegramToken: String = "no_token"
    var chatId: Long = 0L

    constructor() {
        val properties = Properties()
        properties.load(FileInputStream("service.properties"))

        telegramToken = properties["telegram.bot.token"] as String
        chatId = (properties["chat.id"] as String).toLong()
    }
}