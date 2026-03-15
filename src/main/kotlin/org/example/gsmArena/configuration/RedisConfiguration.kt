package org.example.gsmArena.configuration

import com.fasterxml.jackson.module.kotlin.jacksonObjectMapper
import org.example.gsmArena.model.Data
import org.springframework.context.annotation.Bean
import org.springframework.context.annotation.Configuration
import org.springframework.data.redis.connection.RedisConnectionFactory
import org.springframework.data.redis.core.RedisTemplate
import org.springframework.data.redis.serializer.Jackson2JsonRedisSerializer
import org.springframework.data.redis.serializer.StringRedisSerializer

@Configuration
class RedisConfiguration {

    @Bean
    fun redisTemplate(connectionFactory: RedisConnectionFactory): RedisTemplate<String, Data> {
        val template = RedisTemplate<String, Data>()
        template.connectionFactory = connectionFactory
        template.keySerializer = StringRedisSerializer()

        val serializer = Jackson2JsonRedisSerializer(jacksonObjectMapper(), Data::class.java)

        template.valueSerializer = serializer
        template.hashKeySerializer = StringRedisSerializer()
        template.hashValueSerializer = serializer

        template.afterPropertiesSet()
        return template
    }
}
