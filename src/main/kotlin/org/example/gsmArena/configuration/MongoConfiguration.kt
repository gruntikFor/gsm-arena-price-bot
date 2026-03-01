package org.example.gsmArena.configuration

import com.mongodb.ConnectionString
import com.mongodb.MongoClientSettings
import com.mongodb.kotlin.client.MongoClient
import com.mongodb.kotlin.client.MongoCollection
import org.bson.UuidRepresentation
import org.bson.codecs.configuration.CodecRegistries
import org.bson.codecs.pojo.PojoCodecProvider
import org.example.gsmArena.db.Database
import org.example.gsmArena.db.FakeDB
import org.example.gsmArena.db.MongoDB
import org.example.gsmArena.model.SiteData
import org.example.gsmArena.model.TimerData
import org.example.gsmArena.model.UserData
import org.springframework.beans.factory.annotation.Value
import org.springframework.context.annotation.Bean
import org.springframework.context.annotation.Configuration

@Configuration
class MongoConfiguration {

    @Bean("mongoDB")
    fun mongoDB(
        configuration: org.example.gsmArena.configuration.Configuration,
        siteCollection: MongoCollection<SiteData>,
        timerCollection: MongoCollection<TimerData>,
        userCollection: MongoCollection<UserData>
    ): Database {
        return MongoDB(configuration, siteCollection, timerCollection, userCollection)
    }

    @Bean("fakeDB")
    fun fakeDB(): Database {
        return FakeDB()
    }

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