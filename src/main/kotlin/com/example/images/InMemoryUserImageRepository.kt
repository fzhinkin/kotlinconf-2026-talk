package com.example.images

import org.springframework.stereotype.Repository
import java.awt.BasicStroke
import java.awt.Color
import java.awt.Font
import java.awt.GradientPaint
import java.awt.RenderingHints
import java.awt.geom.Ellipse2D
import java.awt.geom.Path2D
import java.awt.image.BufferedImage
import java.io.ByteArrayOutputStream
import javax.imageio.ImageIO

@Repository
class InMemoryUserImageRepository : UserImageRepository {
    private val images = mapOf(
        "Filipp" to pngFor("Filipp", Color(255, 199, 95), Color(245, 122, 122)),
        "FiRipp" to pngFor("FiRipp", Color(124, 200, 255), Color(118, 124, 255))
    )

    override fun findByUsername(username: String): ByteArray? = images[username]

    private fun pngFor(username: String, left: Color, right: Color): ByteArray {
        val image = BufferedImage(640, 360, BufferedImage.TYPE_INT_ARGB)
        val g = image.createGraphics()
        g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON)
        g.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON)

        g.paint = GradientPaint(0f, 0f, left, image.width.toFloat(), image.height.toFloat(), right)
        g.fillRect(0, 0, image.width, image.height)

        g.color = Color(255, 255, 255, 70)
        g.fillOval(420, 30, 170, 170)
        g.fillOval(40, 220, 130, 130)

        drawCat(g)

        g.color = Color.WHITE
        g.font = Font("SansSerif", Font.BOLD, 42)
        g.drawString(username, 210, 290)
        g.dispose()

        return ByteArrayOutputStream().use {
            ImageIO.write(image, "png", it)
            it.toByteArray()
        }
    }

    private fun drawCat(g: java.awt.Graphics2D) {
        val faceX = 70.0
        val faceY = 80.0
        val faceSize = 220.0

        val leftEar = Path2D.Double().apply {
            moveTo(faceX + 45, faceY + 45)
            lineTo(faceX + 85, faceY - 5)
            lineTo(faceX + 120, faceY + 70)
            closePath()
        }
        val rightEar = Path2D.Double().apply {
            moveTo(faceX + 175, faceY + 70)
            lineTo(faceX + 210, faceY - 5)
            lineTo(faceX + 250, faceY + 45)
            closePath()
        }

        g.color = Color(53, 39, 33)
        g.fill(leftEar)
        g.fill(rightEar)
        g.fill(Ellipse2D.Double(faceX, faceY + 35, faceSize, faceSize))

        g.color = Color(255, 223, 176)
        g.fill(Path2D.Double(leftEar).apply { transform(java.awt.geom.AffineTransform.getScaleInstance(0.55, 0.55)) })
        g.fill(Path2D.Double(rightEar).apply {
            transform(java.awt.geom.AffineTransform.getTranslateInstance(-55.0, 0.0))
            transform(java.awt.geom.AffineTransform.getScaleInstance(0.55, 0.55))
            transform(java.awt.geom.AffineTransform.getTranslateInstance(130.0, 20.0))
        })
        g.fill(Ellipse2D.Double(faceX + 36, faceY + 80, 148.0, 110.0))

        g.color = Color.WHITE
        g.fill(Ellipse2D.Double(faceX + 55, faceY + 105, 46.0, 56.0))
        g.fill(Ellipse2D.Double(faceX + 145, faceY + 105, 46.0, 56.0))

        g.color = Color(34, 34, 34)
        g.fill(Ellipse2D.Double(faceX + 71, faceY + 126, 16.0, 22.0))
        g.fill(Ellipse2D.Double(faceX + 161, faceY + 126, 16.0, 22.0))

        g.color = Color(255, 182, 193)
        g.fillOval((faceX + 111).toInt(), (faceY + 154).toInt(), 28, 20)

        g.color = Color.WHITE
        g.stroke = BasicStroke(3f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND)
        g.drawLine((faceX + 70).toInt(), (faceY + 168).toInt(), (faceX + 20).toInt(), (faceY + 154).toInt())
        g.drawLine((faceX + 70).toInt(), (faceY + 178).toInt(), (faceX + 14).toInt(), (faceY + 182).toInt())
        g.drawLine((faceX + 190).toInt(), (faceY + 168).toInt(), (faceX + 240).toInt(), (faceY + 154).toInt())
        g.drawLine((faceX + 190).toInt(), (faceY + 178).toInt(), (faceX + 246).toInt(), (faceY + 182).toInt())
        g.drawArc((faceX + 107).toInt(), (faceY + 170).toInt(), 18, 16, 200, 140)
        g.drawArc((faceX + 127).toInt(), (faceY + 170).toInt(), 18, 16, 200, 140)
    }
}
