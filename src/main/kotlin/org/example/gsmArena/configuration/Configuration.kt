package org.example.gsmArena.configuration

import org.springframework.beans.factory.annotation.Value
import org.springframework.stereotype.Component
import java.io.FileInputStream
import java.util.*

@Component
class Configuration {

    var telegramToken: String = "no_token"

    @Value("\${test-mode:false}")
    var testMode: Boolean = false

    constructor() {
        val properties = Properties()
        properties.load(FileInputStream("service.properties"))

        telegramToken = properties["telegram.bot.token"] as String
    }
}
