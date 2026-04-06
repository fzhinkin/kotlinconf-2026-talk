package com.example.images

import org.springframework.stereotype.Repository

@Repository
class InMemoryUserImageRepository : UserImageRepository {
    private val images = mapOf(
        "ada" to byteArrayOf(0x47, 0x49, 0x46, 0x38),
        "grace" to byteArrayOf(0x89.toByte(), 0x50, 0x4E, 0x47)
    )

    override fun findByUsername(username: String): ByteArray? = images[username]
}
