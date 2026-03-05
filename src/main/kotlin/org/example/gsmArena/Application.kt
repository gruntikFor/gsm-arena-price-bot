package org.example.gsmArena

import org.example.gsmArena.runner.Runner
import org.slf4j.LoggerFactory
import org.springframework.boot.CommandLineRunner
import org.springframework.boot.autoconfigure.SpringBootApplication
import org.springframework.boot.runApplication

val LOGGER = LoggerFactory.getLogger("gsm-arena-bot")

@SpringBootApplication
class Application(val runner: Runner) : CommandLineRunner {

    override fun run(vararg args: String) {
        runner.run()
    }
}

fun main(args: Array<String>) {
    runApplication<Application>(*args)
}
