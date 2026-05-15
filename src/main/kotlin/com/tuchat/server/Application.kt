package com.tuchat.server
import com.tuchat.server.data.initDatabase
import com.tuchat.server.plugins.configureRouting
import com.tuchat.server.plugins.configureWebSockets
import io.ktor.serialization.kotlinx.json.*
import io.ktor.server.application.*
import io.ktor.server.engine.*
import io.ktor.server.netty.*
import io.ktor.server.plugins.contentnegotiation.*
import io.ktor.server.routing.*
import java.io.File
fun main() { embeddedServer(Netty, port=8080, host="0.0.0.0", module=Application::module).start(wait=true) }
fun Application.module() {
    val uploadDir = File("uploads")
    if(!uploadDir.exists()) uploadDir.mkdirs()
    initDatabase()
    install(ContentNegotiation) { json() }
    routing { static("/uploads") { files(uploadDir) } }
    configureRouting()
    configureWebSockets()
}
