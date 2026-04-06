package com.example.images

import org.springframework.beans.factory.annotation.Value
import org.springframework.core.io.ByteArrayResource
import org.springframework.http.MediaType
import org.springframework.http.ResponseEntity
import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.PathVariable
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.RestController
import java.nio.file.FileAlreadyExistsException
import java.nio.file.Files
import java.nio.file.NoSuchFileException
import java.nio.file.Path
import java.nio.file.Paths
import java.nio.file.StandardCopyOption.ATOMIC_MOVE
import kotlin.io.encoding.Base64
import kotlin.io.path.createTempFile
import kotlin.io.path.exists
import kotlin.io.path.moveTo
import kotlin.io.path.name
import kotlin.io.path.readBytes
import kotlin.io.path.writeBytes

@RestController
@RequestMapping("/users")
class UserImageController(
    private val repo: UserImageRepository,
    @Value($$"${app.image-cache-dir}") cacheDirParameter: String)
{
    private val cacheDir: Path = Paths.get(cacheDirParameter).apply(Files::createDirectories)
    private val cacheKeyEncoder = Base64.UrlSafe.withPadding(Base64.PaddingOption.ABSENT_OPTIONAL)

    @GetMapping("/{username}/image", produces = [MediaType.IMAGE_PNG_VALUE])
    fun image(@PathVariable username: String): ResponseEntity<ByteArrayResource> {
        val file = cacheDir.resolve(cacheKeyEncoder.encode(username.toByteArray()) + ".png")
        try {
            return pngResponse(file.readBytes())
        } catch (_: NoSuchFileException) {}
        val imageBytes = repo.findByUsername(username) ?: return notFoundResponse()
        createTempFile(directory = cacheDir, prefix = file.name, suffix = ".png").let { tempFile ->
            tempFile.writeBytes(imageBytes)
            try {
                tempFile.moveTo(file, ATOMIC_MOVE)
            } catch (_: FileAlreadyExistsException) {}
        }
        return pngResponse(imageBytes)
    }

    private fun pngResponse(bytes: ByteArray): ResponseEntity<ByteArrayResource> =
        ResponseEntity
            .ok()
            .contentType(MediaType.IMAGE_PNG)
            .body(ByteArrayResource(bytes))

    private fun notFoundResponse(): ResponseEntity<ByteArrayResource> = ResponseEntity.notFound().build()
}

interface UserImageRepository {
    fun findByUsername(username: String): ByteArray?
}
