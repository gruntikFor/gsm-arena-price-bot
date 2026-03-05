package org.example.gsmArena.utils

import com.nfeld.jsonpathkt.JsonPath
import com.nfeld.jsonpathkt.kotlinx.resolveOrNull
import kotlinx.serialization.json.Json
import org.example.gsmArena.LOGGER
import org.example.gsmArena.model.Data
import org.jsoup.Jsoup
import java.net.HttpURLConnection
import java.net.URL
import java.util.*


private const val POST = "POST"
private const val GET = "GET"
private val VALID_PREFIXES = listOf("http", "https")

fun simplePost(url: String, pair: Pair<String, String>): Int {
    val connection = URL(url).openConnection() as HttpURLConnection
    connection.requestMethod = POST
    connection.setRequestProperty(pair.first, pair.second)

    return connection.responseCode
}

fun isValidContentType(contentType: String): Boolean =
    contentType.contains(Regex("text/(html|plain)|application/(json|xml)"))

fun addAbsentProtocol(urlString: String): URL {
    VALID_PREFIXES
        .firstOrNull { urlString.startsWith(it) }
        ?.let { return URL(urlString) }

    val urlWithoutLeadingSlashes = urlString.dropWhile { it == '/' }
    return URL("https://$urlWithoutLeadingSlashes")
}

fun simpleGet(urlString: String, priceSelector: String, uuid: UUID = UUID.randomUUID()): Data {
    val url = addAbsentProtocol(urlString)

    try {
        val response = Jsoup.connect(url.toString())
            .userAgent("Mozilla/5.0")
            .timeout(10000)
            .ignoreContentType(true)
            .execute()

        if (response.statusCode() == HttpURLConnection.HTTP_OK) {
            val contentType = response.contentType()

            if (contentType != null && !isValidContentType(contentType))
                return Data(
                    0,
                    url.host,
                    urlString = url.host,
                    adTitle = "Wrong content type ",
                    error = true,
                    uuid = uuid
                )

            if (contentType != null && contentType.contains("application/json")) {
                val json = Json.parseToJsonElement(response.body())

                val formatterPriceSelector = "$.$priceSelector"
                val path = JsonPath.compile(formatterPriceSelector)

                val resolveOrNull = json.resolveOrNull(path)
                LOGGER.info("json data: $resolveOrNull")

                if (resolveOrNull == null) {
                    throw RuntimeException("Cannot parse json")
                }

                return Data(
                    0,
                    url.host,
                    url.toURI().toString(),
                    "json no title",
                    resolveOrNull.toString().replace("\"", ""),
                    uuid = uuid
                )
            }

            val parse = response.parse()
            val title = parse.title()

            val select = parse.select(priceSelector).ifEmpty {
                throw RuntimeException("No prices from $urlString and $priceSelector")
            }

            val price = select[0].text()
            return Data(0, url.host, url.toURI().toString(), title, price, uuid = uuid)
        }
    } catch (e: Exception) {
        LOGGER.error(e.stackTraceToString())
        LOGGER.error("Cannot get data from URL $urlString")
    }

    return Data(0, url.host, urlString = urlString, selector = priceSelector, error = true, uuid = uuid)
}

