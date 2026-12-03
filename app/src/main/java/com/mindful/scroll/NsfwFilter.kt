package com.mindful.scroll

import android.content.Context
import android.graphics.Bitmap
import org.tensorflow.lite.Interpreter
import java.io.FileInputStream
import java.nio.ByteBuffer
import java.nio.ByteOrder
import java.nio.channels.FileChannel

/**
 * On-device AI image check. Expects assets/nsfw.tflite with float input
 * [1,224,224,3] scaled 0..1 and output [drawings, hentai, neutral, porn, sexy].
 */
class NsfwFilter private constructor(private val model: Interpreter) {

    fun isUnsafe(screen: Bitmap, strictness: Int): Boolean {
        val size = 224
        val small = Bitmap.createScaledBitmap(screen, size, size, true)
        val pixels = IntArray(size * size)
        small.getPixels(pixels, 0, size, 0, 0, size, size)
        val input = ByteBuffer.allocateDirect(size * size * 3 * 4).order(ByteOrder.nativeOrder())
        for (c in pixels) {
            input.putFloat((c shr 16 and 255) / 255f)
            input.putFloat((c shr 8 and 255) / 255f)
            input.putFloat((c and 255) / 255f)
        }
        input.rewind()
        val out = Array(1) { FloatArray(5) }
        model.run(input, out)
        val score = out[0][1] + out[0][3] + out[0][4] // hentai + porn + sexy
        // strictness 1..9: higher number blocks more
        return score > 1f - strictness / 10f
    }

    fun close() = model.close()

    companion object {
        /** Returns null if the model file is missing or has the wrong shape. */
        fun load(context: Context): NsfwFilter? = try {
            val fd = context.assets.openFd("nsfw.tflite")
            val buffer = FileInputStream(fd.fileDescriptor).use {
                it.channel.map(FileChannel.MapMode.READ_ONLY, fd.startOffset, fd.declaredLength)
            }
            val interpreter = Interpreter(buffer)
            val inOk = interpreter.getInputTensor(0).shape().contentEquals(intArrayOf(1, 224, 224, 3))
            val outOk = interpreter.getOutputTensor(0).shape().contentEquals(intArrayOf(1, 5))
            if (inOk && outOk) NsfwFilter(interpreter) else null
        } catch (e: Exception) {
            null
        }
    }
}
