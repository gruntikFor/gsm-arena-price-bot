package org.example.gsmArena.service

import org.example.gsmArena.model.Data
import org.springframework.data.redis.core.RedisTemplate
import org.springframework.stereotype.Service
import org.springframework.util.DigestUtils
import java.util.*

private const val SITE_DATA_KEY_PREFIX = "site_data:"

@Service
class RedisDataService(private val redisTemplate: RedisTemplate<String, Data>) {

    fun saveData(data: Data, ttl: Long = 600) {
        val key = calculateSiteKey(data.urlString, data.selector)
        redisTemplate.opsForValue().set(key, data, java.time.Duration.ofSeconds(ttl))
    }

    fun getData(url: String, selector: String): Data? {
        val key = calculateSiteKey(url, selector)
        return redisTemplate.opsForValue().get(key)
    }

    fun calculateSiteKey(url: String, selector: String): String {
        return SITE_DATA_KEY_PREFIX + calculateHash(url, selector)
    }

    fun calculateHash(url: String, selector: String): String {
        val md5Digest = DigestUtils.md5Digest((url + selector).toByteArray())
        val encodeToString = Base64.getEncoder().encodeToString(md5Digest)
        return encodeToString
    }
}
