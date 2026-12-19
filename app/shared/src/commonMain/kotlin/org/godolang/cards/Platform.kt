package org.godolang.cards

interface Platform {
    val name: String
}

expect fun getPlatform(): Platform
