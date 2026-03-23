package com.sschoi.inmaeknote.util

import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.ColorMatrix
import android.graphics.ColorMatrixColorFilter
import android.graphics.Paint
import com.google.mlkit.vision.common.InputImage
import com.google.mlkit.vision.text.TextRecognition
import com.google.mlkit.vision.text.korean.KoreanTextRecognizerOptions

class OcrProcessor {
    private val recognizer = TextRecognition.getClient(KoreanTextRecognizerOptions.Builder().build())

    fun extractText(bitmap: Bitmap, onResult: (Map<String, String>) -> Unit) {
        val processedBitmap = preprocessBitmap(bitmap)
        val image = InputImage.fromBitmap(processedBitmap, 0)
        
        recognizer.process(image)
            .addOnSuccessListener { visionText ->
                val result = parseVisionText(visionText.text)
                onResult(result)
            }
            .addOnFailureListener {
                onResult(emptyMap())
            }
    }

    private fun preprocessBitmap(bitmap: Bitmap): Bitmap {
        val width = bitmap.width
        val height = bitmap.height
        val processed = Bitmap.createBitmap(width, height, bitmap.config)
        val canvas = Canvas(processed)
        val paint = Paint()

        // Grayscale and Contrast Enhancement
        val cm = ColorMatrix().apply {
            setSaturation(0f) 
            val contrast = 1.2f // Adjusted contrast
            val shift = -30f
            val matrix = floatArrayOf(
                contrast, 0f, 0f, 0f, shift,
                0f, contrast, 0f, 0f, shift,
                0f, 0f, contrast, 0f, shift,
                0f, 0f, 0f, 1f, 0f
            )
            postConcat(ColorMatrix(matrix))
        }
        
        paint.colorFilter = ColorMatrixColorFilter(cm)
        canvas.drawBitmap(bitmap, 0f, 0f, paint)
        return processed
    }

    private fun parseVisionText(text: String): Map<String, String> {
        val lines = text.lines().map { it.trim() }.filter { it.isNotEmpty() }
        val data = mutableMapOf<String, String>()
        
        // Improved regex
        val emailRegex = "[a-zA-Z0-9._-]+@[a-zA-Z0-9.-]+\\.[a-zA-Z]{2,}".toRegex()
        val phoneRegex = "(010|02|0[3-6][1-5])[- .]?\\d{3,4}[- .]?\\d{4}".toRegex()
        val amountRegex = "\\d{1,3}(,\\d{3})*원|\\d{4,9}원".toRegex()
        val dateRegex = "(\\d{4}년\\s?\\d{1,2}월\\s?\\d{1,2}일)|(\\d{4}[./-]\\d{1,2}[./-]\\d{1,2})".toRegex()

        data["raw"] = text
        
        val potentialNames = mutableListOf<String>()
        val potentialCompanies = mutableListOf<String>()

        lines.forEachIndexed { index, line ->
            if (emailRegex.containsMatchIn(line)) {
                data["email"] = emailRegex.find(line)?.value ?: ""
            }
            if (phoneRegex.containsMatchIn(line)) {
                val phone = phoneRegex.find(line)?.value ?: ""
                if (data["phone"] == null || phone.startsWith("010")) {
                    data["phone"] = phone
                }
            }
            if (amountRegex.containsMatchIn(line)) {
                data["amount"] = amountRegex.find(line)?.value?.replace("[,원]".toRegex(), "") ?: ""
            }
            if (dateRegex.containsMatchIn(line)) {
                data["date_text"] = dateRegex.find(line)?.value ?: ""
            }

            // Heuristics for name and company
            if (index < 5) {
                if (line.length in 2..4 && !line.any { it.isDigit() } && !line.contains(Regex("[@\\-.]"))) {
                    potentialNames.add(line)
                } else if (line.contains("주식회사") || line.contains("(주)") || (line.length > 4 && !line.any { it.isDigit() })) {
                    if (!line.contains("@") && !line.contains("-") && !line.contains("Tel")) {
                        potentialCompanies.add(line)
                    }
                }
            }
        }
        
        data["name"] = potentialNames.firstOrNull() ?: (lines.firstOrNull { it.length in 2..5 } ?: "")
        data["company"] = potentialCompanies.firstOrNull() ?: (lines.find { it.length > 5 && !it.contains("@") && !it.any { it.isDigit() } } ?: "")
        
        return data
    }
}
