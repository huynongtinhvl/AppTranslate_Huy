package com.example.translatorappproject.utils.ext

import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import com.example.translatorappproject.domain.model.RecognizedTextBlock

// vẽ overlay dịch lên bitmap, đơn giản hoá (k có auto-size hay rotation)
fun Bitmap.annotateWithTranslation(
    blocks: List<RecognizedTextBlock>,
    translatedTexts: List<String>
): Bitmap {
    val output = this.copy(this.config ?: Bitmap.Config.ARGB_8888, true)
    val canvas = Canvas(output)

    val rectPaint = Paint().apply {
        color = Color.argb(220, 237, 237, 237)
        style = Paint.Style.FILL
        isAntiAlias = true
    }
    val textPaint = Paint().apply {
        color = Color.parseColor("#3C3C3C")
        textSize = 32f
        isAntiAlias = true
    }

    blocks.forEachIndexed { idx, block ->
        canvas.drawRect(block.boundingBox, rectPaint)
        val text = translatedTexts.getOrNull(idx) ?: ""
        if (text.isNotEmpty()) {
            canvas.drawText(
                text,
                block.boundingBox.left.toFloat(),
                block.boundingBox.top.toFloat() + 28f,
                textPaint
            )
        }
    }
    return output
}
