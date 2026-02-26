package Yolo

public data class Rectangle(val left: Float,
                            val right: Float,
                            val top: Float,
                            val bottom: Float)
public data class ScaleValues(val scale: Float,
                       val paddingX: Int,
                       val paddingY: Int,
                       val letterboxedHeight: Int,
                       val letterboxedWidth: Int)


public class Letterbox {
    private val DEFAULT_HEIGHT = 640
    private val DEFAULT_WIDTH = 640

// Preprocessing step -> returns needed values for letterboxing
    public fun getScaleValues(
        originalHeight: Int,
        originalWidth: Int,
        neededWidth: Int = DEFAULT_WIDTH,
        neededHeight: Int = DEFAULT_HEIGHT): ScaleValues{

        val scaleFactor = minOf(
            neededWidth.toFloat() / originalWidth,
            neededHeight.toFloat() / originalHeight
        )

        val newHeight = (originalHeight * scaleFactor).toInt()
        val newWidth = (originalWidth * scaleFactor).toInt()
        val paddingY = (neededHeight - newHeight) / 2
        val paddingX = (neededWidth - newWidth) / 2

        val letterboxValues = ScaleValues(scaleFactor,paddingX, paddingY, newHeight, newWidth)
        return letterboxValues
    }

// Postprocessing -> scale model output to original image size
    public fun rescaleBoundingBox(
        boundingBoxX: Float,
        boundingBoxY: Float,
        boundingBoxWidth: Float,
        boundingBoxHeight: Float,
        scaleFactor: ScaleValues): Rectangle {

        val x = (boundingBoxX - scaleFactor.paddingX) / scaleFactor.scale
        val y = (boundingBoxY - scaleFactor.paddingY) / scaleFactor.scale
        val width = boundingBoxWidth / scaleFactor.scale
        val height = boundingBoxHeight / scaleFactor.scale

        val left =   (x - width / 2)
        val right =  (x + width / 2)
        val top =    (y - height / 2)
        val bottom = (y + height / 2)

        val rect = Rectangle(left, right, top, bottom)
        return rect
    }

}