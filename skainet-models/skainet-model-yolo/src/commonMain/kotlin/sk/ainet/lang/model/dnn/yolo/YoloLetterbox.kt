package Yolo

import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.RectF
import androidx.core.graphics.createBitmap
import androidx.core.graphics.scale

data class ScaleValues(val scale: Float,
                       val paddingX: Int,
                       val paddingY: Int,
                       val letterboxedHeight: Int,
                       val letterboxedWidth: Int)

class Letterbox {
    private val DEFAULT_HEIGHT = 640
    private val DEFAULT_WIDTH = 640
    private val DEFAULT_PADDING_COLOR = Color.rgb(114,114,114)

    fun getScaleValues(
        bitmap: Bitmap,
        neededWidth: Int = DEFAULT_WIDTH,
        neededHeight: Int = DEFAULT_HEIGHT): ScaleValues{

        val originHeight = bitmap.height
        val originWidth = bitmap.width

        val scaleFactor = minOf(
            neededWidth.toFloat() / originWidth,
            neededHeight.toFloat() / originHeight
        )

        val newHeight = (originHeight * scaleFactor).toInt()
        val newWidth = (originWidth * scaleFactor).toInt()
        val paddingY = (neededHeight - newHeight) / 2
        val paddingX = (neededWidth - newWidth) / 2

        val letterboxValues = ScaleValues(scaleFactor,paddingX, paddingY, newHeight, newWidth)
        return letterboxValues
    }

    fun applyLetterboxing(bitmap: Bitmap, imgWidth: Int, imgHeight: Int, scaleFactor: ScaleValues) :Bitmap {

        val paddingColor = DEFAULT_PADDING_COLOR
        val scaledBitmap = bitmap.scale(scaleFactor.letterboxedWidth, scaleFactor.letterboxedHeight, false)

        val bitmapBorders = createBitmap(imgWidth,imgHeight, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(bitmapBorders)
        canvas.drawColor(paddingColor)
        canvas.drawBitmap(scaledBitmap,scaleFactor.paddingX.toFloat(),scaleFactor.paddingY.toFloat(), null)

        return bitmapBorders
    }

// Postprocessing -> scale model output to original image size
    fun rescaleBoundingBox(
        boundingBoxX: Float,
        boundingBoxY: Float,
        boundingBoxWidth: Float,
        boundingBoxHeight: Float,
        scaleFactor: ScaleValues): RectF {

        val x = (boundingBoxX - scaleFactor.paddingX) / scaleFactor.scale
        val y = (boundingBoxY - scaleFactor.paddingY) / scaleFactor.scale
        val width = boundingBoxWidth / scaleFactor.scale
        val height = boundingBoxHeight / scaleFactor.scale

        val left = (x - width / 2)
        val top = (y - height / 2)
        val right = (x + width / 2)
        val bottom = (y + height / 2)

        val rect = RectF(left, top, right, bottom)

        return rect
    }

}