package org.alvaro.tresenraya

interface Platform {
    val name: String
}

expect fun getPlatform(): Platform