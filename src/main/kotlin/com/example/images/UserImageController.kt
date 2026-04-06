package com.example.images

import org.springframework.beans.factory.annotation.Value
import org.springframework.core.io.ByteArrayResource
import org.springframework.http.MediaType
import org.springframework.http.ResponseEntity
import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.PathVariable
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.RestController
import java.nio.file.Files
import java.nio.file.Path
import java.nio.file.Paths
import kotlin.io.encoding.Base64

@RestController
@RequestMapping("/users")
class UserImageController(
    private val repo: UserImageRepository,
    @Value("\${app.image-cache-dir:build/user-image-cache}") cacheDir: String
) {
    private val cacheDir: Path = Paths.get(cacheDir)
    private val cacheKeyEncoder = Base64.UrlSafe.withPadding(Base64.PaddingOption.ABSENT_OPTIONAL)

    init {
        Files.createDirectories(this.cacheDir)
    }

    @GetMapping("/{username}/image", produces = [MediaType.IMAGE_PNG_VALUE])
    fun image(@PathVariable username: String): ResponseEntity<ByteArrayResource> {
        val file = cacheDir.resolve(cacheKeyEncoder.encode(username.toByteArray()) + ".png")
        val bytes = if (Files.exists(file)) Files.readAllBytes(file) else repo.findByUsername(username)?.also {
            Files.write(file, it)
        } ?: return notFound()
        return png(bytes)
    }

    private fun png(bytes: ByteArray): ResponseEntity<ByteArrayResource> =
        ResponseEntity
            .ok()
            .contentType(MediaType.IMAGE_PNG)
            .body(ByteArrayResource(bytes))

    private fun notFound(): ResponseEntity<ByteArrayResource> = ResponseEntity.notFound().build()
}

interface UserImageRepository {
    fun findByUsername(username: String): ByteArray?
}
