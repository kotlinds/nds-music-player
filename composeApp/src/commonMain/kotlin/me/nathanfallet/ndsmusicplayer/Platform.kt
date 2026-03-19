package me.nathanfallet.ndsmusicplayer

interface Platform {
    val name: String
}

expect fun getPlatform(): Platform