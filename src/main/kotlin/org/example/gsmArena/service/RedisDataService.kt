package org.example.gsmArena.service

import org.apache.commons.codec.binary.Hex
import org.example.gsmArena.model.Data
import org.springframework.data.redis.core.RedisTemplate
import org.springframework.stereotype.Service
import org.springframework.util.DigestUtils
import java.util.*

@Service
class RedisDataService(private val redisTemplate: RedisTemplate<String, Data>) {

    companion object {
        private const val SITE_DATA_KEY_PREFIX = "site_data:"
    }

    fun saveData(value: Data, ttl: Long = 60) {
        val key = SITE_DATA_KEY_PREFIX + value.uuid
        val md5Digest = DigestUtils.md5Digest(value.urlString.toByteArray())
        val encodeToString = Base64.getEncoder().encodeToString(md5Digest)
        println(encodeToString)
        redisTemplate.opsForValue().set(key, value, java.time.Duration.ofSeconds(ttl))
    }

    fun saveDataByUrlAndSelector(value: Data, ttl: Long = 60) {
        val key = SITE_DATA_KEY_PREFIX + value.uuid
//        val encodeHexString = Hex.encodeHexString(value.urlString.toByteArray())
//        println(encodeHexString)

        redisTemplate.opsForValue().set(key, value, java.time.Duration.ofSeconds(ttl))
    }

    fun getData(key: UUID): Data? {
        val key = SITE_DATA_KEY_PREFIX + key
        val data = redisTemplate.opsForValue().get(key)
        return data
    }
}