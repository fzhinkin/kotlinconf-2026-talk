package com.example.images

import org.springframework.core.io.ByteArrayResource
import org.springframework.http.MediaType
import org.springframework.http.ResponseEntity
import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.PathVariable
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.RestController
import java.util.Base64
import java.nio.file.Files
import java.nio.file.Path
import java.nio.file.Paths

@RestController
@RequestMapping("/users")
class UserImageController(private val repo: UserImageRepository) {
    private val cacheDir: Path = Paths.get(System.getProperty("java.io.tmpdir"), "user-image-cache")

    @GetMapping("/{username}/image", produces = [MediaType.IMAGE_PNG_VALUE])
    fun image(@PathVariable username: String): ResponseEntity<ByteArrayResource> {
        val file = cacheDir.resolve(Base64.getUrlEncoder().withoutPadding().encodeToString(username.toByteArray()) + ".png")
        val bytes = if (Files.exists(file)) Files.readAllBytes(file) else repo.findByUsername(username)?.also {
            Files.createDirectories(cacheDir); Files.write(file, it)
        } ?: return ResponseEntity.notFound().build()
        return ResponseEntity
            .ok()
            .contentType(MediaType.IMAGE_PNG)
            .body(ByteArrayResource(bytes))
    }
}

interface UserImageRepository {
    fun findByUsername(username: String): ByteArray?
}
