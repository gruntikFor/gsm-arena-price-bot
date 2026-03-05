package org.example.gsmArena.db.repository

import com.mongodb.client.model.Filters
import com.mongodb.kotlin.client.MongoCollection
import org.example.gsmArena.configuration.Configuration
import org.example.gsmArena.db.inter.User
import org.example.gsmArena.model.SiteData
import org.example.gsmArena.model.UserData
import org.springframework.stereotype.Repository

@Repository
class UserRepository(
    val configuration: Configuration,
    val userCollection: MongoCollection<UserData>
) : User {

    private val chatIdFilterFunction = { chatId: Long -> Filters.eq(SiteData::chatId.name, chatId) }

    override fun addUser(chatId: Long, user: UserData) {
        val filter = chatIdFilterFunction.invoke(chatId)

        if (userCollection.find(filter).toList().firstOrNull() == null) {
            userCollection.insertOne(user)
        }
    }

    override fun getUser(chatId: Long): UserData? {
        val filter = chatIdFilterFunction.invoke(chatId)
        return userCollection.find(filter).firstOrNull()
    }

    override fun isUserBanned(chatId: Long): Boolean {
        val filter = chatIdFilterFunction.invoke(chatId)
        return userCollection.find(filter).firstOrNull()?.banned ?: false
    }

    override fun isTestMode(chatId: Long): Boolean {
        if (!configuration.testMode) return true

        val chatFilter = chatIdFilterFunction.invoke(chatId)
        val adminFilter = Filters.eq(UserData::admin.name, true)
        val andFilter = Filters.and(chatFilter, adminFilter)

        val adminUser = userCollection.find(andFilter).firstOrNull()

        return adminUser != null
    }
}
