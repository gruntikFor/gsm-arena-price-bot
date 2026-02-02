package org.example.gsmArena.configuration

import org.springframework.stereotype.Component
import java.io.FileInputStream
import java.util.*

@Component
class Configuration {

    var telegramToken: String = "no_token"
    var chatId: Long = 0L
    var url1: String = "url1"
    var url2: String = "url1"

    constructor() {
        val properties = Properties()
        properties.load(FileInputStream("service.properties"))

        telegramToken = properties["telegram.bot.token"] as String
        chatId = (properties["chat.id"] as String).toLong()
        url1 = properties["ads.url1"] as String
        url2 = properties["ads.url2"] as String
    }
}