package com.tuchat.server.plugins
import com.tuchat.server.data.*
import com.tuchat.server.utils.Security
import io.ktor.http.*
import io.ktor.server.application.*
import io.ktor.server.request.*
import io.ktor.server.response.*
import io.ktor.server.routing.*
import org.jetbrains.exposed.sql.*
import org.jetbrains.exposed.sql.transactions.transaction
import java.util.concurrent.ConcurrentHashMap
val activeSessions = ConcurrentHashMap<String, Int>()
fun Application.configureRouting() {
    routing {
        post("/register") {
            val r = call.receive<RegisterRequest>()
            if (!Security.isValidUsername(r.username)) { call.respond(HttpStatusCode.BadRequest, AuthResponse("","",false)); return@post }
            if (transaction { Users.select { Users.username eq r.username }.empty().not() }) { call.respond(HttpStatusCode.Conflict, AuthResponse("","Existe",false)); return@post }
            val h = Security.hashPassword(r.password)
            val uid = transaction { Users.insert { it[username]=r.username; it[passwordHash]=h } get Users.id }
            val tok = Security.generateToken(); activeSessions[tok]=uid.value
            call.respond(HttpStatusCode.Created, AuthResponse(tok, r.username, true))
        }
        post("/login") {
            val r = call.receive<LoginRequest>()
            val u = transaction { Users.select { Users.username eq r.username }.singleOrNull() }
            if (u==null || !Security.verifyPassword(r.password, u[Users.passwordHash])) { call.respond(HttpStatusCode.Unauthorized, AuthResponse("","",false)); return@post }
            val tok = Security.generateToken(); activeSessions[tok]=u[Users.id].value
            call.respond(AuthResponse(tok, u[Users.username], true))
        }
        post("/upload") {
            try {
                val multipart = call.receiveMultipart()
                var fileName = ""
                val fileBytes = mutableListOf<Byte>()
                multipart.forEachPart { part ->
                    when (part) {
                        is PartData.FileItem -> {
                            fileName = part.originalFileName ?: "unknown"
                            part.streamProvider().use { fileBytes.addAll(it.readBytes().toList()) }
                        }
                        else -> {}
                    }
                    part.dispose()
                }
                if (fileBytes.isNotEmpty()) {
                    val safeName = fileName.replace("\\s".toRegex(), "_")
                    val uniqueName = "${System.currentTimeMillis()}_$safeName"
                    val file = java.io.File("uploads/$uniqueName")
                    file.writeBytes(fileBytes.toByteArray())
                    call.respond(mapOf("url" to "/uploads/$uniqueName", "size" to fileBytes.size))
                } else {
                    call.respond(HttpStatusCode.BadRequest, mapOf("error" to "No file"))
                }
            } catch (e: Exception) {
                call.respond(HttpStatusCode.InternalServerError, mapOf("error" to e.message))
            }
        }
    }
}
