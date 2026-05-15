package com.tuchat.server.utils
import org.mindrot.jbcrypt.BCrypt
import java.util.UUID
object Security {
    fun hashPassword(p: String) = BCrypt.hashpw(p, BCrypt.gensalt())
    fun verifyPassword(p: String, h: String) = BCrypt.checkpw(p, h)
    fun generateToken() = UUID.randomUUID().toString()
    fun isValidUsername(u: String) = u.length in 3..30 && u.matches(Regex("^[a-zA-Z0-9_]+$"))
}
