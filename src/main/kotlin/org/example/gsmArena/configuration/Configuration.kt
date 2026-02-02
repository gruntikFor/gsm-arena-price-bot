package org.example.gsmArena.configuration

import org.springframework.stereotype.Component
import java.io.FileInputStream
import java.util.*

const val URL_1 = "https://gsmarena.by/catalog/apple-iphone-17-256gb.html"
const val URL_2 = "https://gsmarena.by/catalog/apple-iphone-16-pro-128gb.html"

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