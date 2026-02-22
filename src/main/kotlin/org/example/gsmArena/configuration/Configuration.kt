package org.example.gsmArena.configuration

import org.springframework.stereotype.Component
import java.io.FileInputStream
import java.util.*

@Component
class Configuration {

    var telegramToken: String = "no_token"

    constructor() {
        val properties = Properties()
        properties.load(FileInputStream("service.properties"))

        telegramToken = properties["telegram.bot.token"] as String
    }
}