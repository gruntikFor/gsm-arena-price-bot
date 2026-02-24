package org.example.gsmArena.utils

import org.example.gsmArena.LOGGER
import org.example.gsmArena.model.Data
import org.jsoup.Jsoup
import java.io.BufferedReader
import java.io.InputStreamReader
import java.net.HttpURLConnection
import java.net.URL

private const val POST = "POST"
private const val GET = "GET"

fun simplePost(url: String, pair: Pair<String, String>): Int {
    val connection = URL(url).openConnection() as HttpURLConnection
    connection.requestMethod = POST
    connection.setRequestProperty(pair.first, pair.second)

    return connection.responseCode
}

fun isValidContentType(contentType: String): Boolean =
    contentType.contains(Regex("text/(html|plain)|application/(json|xml)"))

fun simpleGet(urlString: String, priceSelector: String): Data {
    val url = URL(urlString)

    try {
        val connection = url.openConnection() as HttpURLConnection
        connection.requestMethod = GET

        val responseCode = connection.responseCode
        LOGGER.info(connection.responseMessage)

        if (responseCode == HttpURLConnection.HTTP_OK) {
            val contentType = connection.contentType

            if (!isValidContentType(contentType))
                return Data(url.host, urlString = urlString, adTitle = "Wrong content type ", error = true)

            val inputReader = BufferedReader(InputStreamReader(connection.inputStream))
            val html = inputReader.use { it.readText() }

            val parse = Jsoup.parse(html)
            val title = parse.title()

            val select = parse.select(priceSelector).ifEmpty {
                throw RuntimeException("No prices from $urlString and $priceSelector")
            }

            val price = select[0].text()
            return Data(url.host, urlString, title, price)
        }
    } catch (e: Exception) {
        LOGGER.error(e.stackTraceToString())
        LOGGER.error("Cannot get data from URL $urlString")
    }

    return Data(url.host, urlString = urlString, selector = priceSelector, error = true)
}

