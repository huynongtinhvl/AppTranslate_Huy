package com.example.translatorappproject.utils

import android.graphics.Bitmap
import android.graphics.BitmapFactory
import androidx.core.graphics.scale
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File
import java.io.FileOutputStream

object ImageUtil {

    private const val MAX_DIMENSION = 1024
    private const val RESIZED_IMAGES_DIR = "resized_images"

    // resize nếu cần, trả path mới (hoặc original nếu k cần)
    suspend fun resizeImageIfNeeded(imagePath: String, cacheDir: File): String =
        withContext(Dispatchers.IO) {
            val file = File(imagePath)
            if (!file.exists()) {
                return@withContext imagePath
            }

            // decode bounds only để check size
            val options = BitmapFactory.Options().apply {
                inJustDecodeBounds = true
            }
            BitmapFactory.decodeFile(imagePath, options)

            val originalWidth = options.outWidth
            val originalHeight = options.outHeight

            if (originalWidth <= MAX_DIMENSION && originalHeight <= MAX_DIMENSION) {
                return@withContext imagePath
            }

            // tính scale giữ aspect ratio
            val scaleFactor = calculateScaleFactor(originalWidth, originalHeight)
            val targetWidth = (originalWidth * scaleFactor).toInt()
            val targetHeight = (originalHeight * scaleFactor).toInt()

            // decode vs inSampleSize để tiết kiệm mem
            val sampleSize =
                calculateSampleSize(originalWidth, originalHeight, targetWidth, targetHeight)
            val decodeOptions = BitmapFactory.Options().apply {
                inSampleSize = sampleSize
            }
            val sampledBitmap = BitmapFactory.decodeFile(imagePath, decodeOptions)
                ?: return@withContext imagePath

            val resizedBitmap = sampledBitmap.scale(targetWidth, targetHeight)

            if (sampledBitmap != resizedBitmap) {
                sampledBitmap.recycle()
            }

            val resizedFile = createResizedFile(file, cacheDir)
            val compressFormat = getCompressFormat(imagePath)
            FileOutputStream(resizedFile).use { outputStream ->
                resizedBitmap.compress(compressFormat, 90, outputStream)
            }
            resizedBitmap.recycle()

            resizedFile.absolutePath
        }

    suspend fun resizeImagesIfNeeded(imagePaths: List<String>, cacheDir: File): List<String> =
        imagePaths.map { resizeImageIfNeeded(it, cacheDir) }

    // xóa cache sau khi upload xong
    fun clearResizedImagesCache(cacheDir: File) {
        val resizedDir = File(cacheDir, RESIZED_IMAGES_DIR)
        if (resizedDir.exists()) {
            resizedDir.listFiles()?.forEach { it.delete() }
        }
    }

    private fun calculateScaleFactor(width: Int, height: Int): Float {
        val maxDimension = maxOf(width, height)
        return MAX_DIMENSION.toFloat() / maxDimension.toFloat()
    }

    private fun calculateSampleSize(
        originalWidth: Int,
        originalHeight: Int,
        targetWidth: Int,
        targetHeight: Int
    ): Int {
        var sampleSize = 1
        while (originalWidth / (sampleSize * 2) >= targetWidth &&
            originalHeight / (sampleSize * 2) >= targetHeight
        ) {
            sampleSize *= 2
        }
        return sampleSize
    }

    private fun createResizedFile(originalFile: File, cacheDir: File): File {
        val resizedDir = File(cacheDir, RESIZED_IMAGES_DIR).apply {
            if (!exists()) mkdirs()
        }
        val extension = originalFile.extension.ifEmpty { "jpg" }
        val baseName = originalFile.nameWithoutExtension
        val timestamp = System.currentTimeMillis()
        return File(resizedDir, "${baseName}_${timestamp}_resized.$extension")
    }

    private fun getCompressFormat(imagePath: String): Bitmap.CompressFormat {
        return when {
            imagePath.endsWith(".png", ignoreCase = true) -> Bitmap.CompressFormat.PNG
            else -> Bitmap.CompressFormat.JPEG
        }
    }
}