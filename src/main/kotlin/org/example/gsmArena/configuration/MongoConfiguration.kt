package org.example.gsmArena.configuration

import com.mongodb.ConnectionString
import com.mongodb.MongoClientSettings
import com.mongodb.kotlin.client.MongoClient
import org.bson.UuidRepresentation
import org.bson.codecs.configuration.CodecRegistries
import org.bson.codecs.pojo.PojoCodecProvider
import org.example.gsmArena.model.SiteData
import org.example.gsmArena.model.TimerData
import org.example.gsmArena.model.UserData
import org.springframework.beans.factory.annotation.Value
import org.springframework.context.annotation.Bean
import org.springframework.context.annotation.Configuration

@Configuration
class MongoConfiguration {

    @Value("\${spring.data.mongodb.uri}")
    private lateinit var mongoUrl: String

    @Value("\${spring.data.mongodb.database}")
    private lateinit var databaseName: String

    @Bean
    fun mongoClient(): MongoClient {
        val pojoCodecRegistry = CodecRegistries.fromProviders(
            PojoCodecProvider.builder()
                .automatic(true)
                .build()
        )

        val codecRegistry = CodecRegistries.fromRegistries(
            MongoClientSettings.getDefaultCodecRegistry(),
            pojoCodecRegistry
        )

        val connectionString = ConnectionString(mongoUrl)

        val settings = MongoClientSettings.builder()
            .uuidRepresentation(UuidRepresentation.STANDARD)
            .applyConnectionString(connectionString)
            .codecRegistry(codecRegistry)
            .build()

        return MongoClient.create(settings)
    }

    @Bean
    fun siteCollections(mongoClient: MongoClient) =
        mongoClient.getDatabase(databaseName).getCollection<SiteData>("site_data")

    @Bean
    fun timerCollections(mongoClient: MongoClient) =
        mongoClient.getDatabase(databaseName).getCollection<TimerData>("timer_data")

    @Bean
    fun userCollections(mongoClient: MongoClient) =
        mongoClient.getDatabase(databaseName).getCollection<UserData>("user_data")
}
