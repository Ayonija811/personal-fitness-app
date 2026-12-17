package com.ayonija.fitness

interface Platform {
    val name: String
}

expect fun getPlatform(): Platform
