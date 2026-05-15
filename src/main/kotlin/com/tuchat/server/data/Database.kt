package com.tuchat.server.data
import org.jetbrains.exposed.dao.id.IntIdTable
import org.jetbrains.exposed.sql.Database
import org.jetbrains.exposed.sql.SchemaUtils
import org.jetbrains.exposed.sql.transactions.transaction
object Users : IntIdTable() { val username = varchar("username", 30).uniqueIndex(); val passwordHash = varchar("password_hash", 255) }
fun initDatabase() { Database.connect("jdbc:postgresql://dpg-d83g4l6q1p3s738qae5g-a/chat_globalbeta?user=chat_globalbeta_user&password=XiFvbZN6DxmvmjoJ4sYOFnZw0He6isZv", driver = "org.postgresql.Driver"); transaction { SchemaUtils.create(Users) } }
