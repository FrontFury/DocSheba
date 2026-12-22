package com.example.docsheba.ui.views

import android.content.Context
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.Path
import android.graphics.RectF
import android.graphics.Typeface
import android.util.AttributeSet
import android.view.MotionEvent
import android.view.View

class BodyMapView @JvmOverloads constructor(
    context: Context,
    attrs: AttributeSet? = null,
    defStyleAttr: Int = 0
) : View(context, attrs, defStyleAttr) {

    data class Landmark(
        val label: String,
        val side: String, // "L" or "R"
        val labelY: Float,
        val targetX: Float,
        val targetY: Float,
        val partGroup: String
    )

    var gender: String = "male"
        set(value) {
            field = value
            invalidate()
        }

    var selectedPart: String = "chest"
        set(value) {
            field = value
            invalidate()
        }

    var onPartSelectedListener: ((String) -> Unit)? = null

    // Reference SVG ViewBox dimension: 420 wide x 540 high
    private val refWidth = 420f
    private val refHeight = 540f

    private val tealColor = Color.parseColor("#0F766E")
    private val mintBorderColor = Color.parseColor("#802DD4BF")
    private val regionOverlayFill = Color.parseColor("#332DD4BF") // Light mint green with 20% opacity
    private val mutedGrayColor = Color.parseColor("#94A3B8")
    private val lineGrayColor = Color.parseColor("#CBD5E1")
    private val textColorDefault = Color.parseColor("#64748B")

    private val paintRegionFill = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = regionOverlayFill
        style = Paint.Style.FILL
    }

    private val paintRegionBorder = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = mintBorderColor
        style = Paint.Style.STROKE
        strokeWidth = 3f
    }

    private val paintSilhouette = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = Color.parseColor("#F1F5F9")
        style = Paint.Style.FILL
    }

    private val paintSilhouetteStroke = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = Color.parseColor("#CBD5E1")
        style = Paint.Style.STROKE
        strokeWidth = 2f
    }

    private val paintLineActive = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = tealColor
        style = Paint.Style.STROKE
        strokeWidth = 3.5f
        strokeCap = Paint.Cap.ROUND
    }

    private val paintLineInactive = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = lineGrayColor
        style = Paint.Style.STROKE
        strokeWidth = 1.2f
    }

    private val paintDotOuterActive = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = tealColor
        style = Paint.Style.FILL
    }

    private val paintDotInnerActive = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = Color.WHITE
        style = Paint.Style.FILL
    }

    private val paintDotInactive = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = mutedGrayColor
        style = Paint.Style.FILL
    }

    private val paintTextActive = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = tealColor
        textSize = 13.5f
        typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
    }

    private val paintTextInactive = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = textColorDefault
        textSize = 11.5f
        typeface = Typeface.DEFAULT
    }

    // Exact landmark definitions with spacious vertical Y positioning
    private val landmarks = listOf(
        Landmark("Eye", "L", 32f, 202f, 36f, "head"),
        Landmark("Nose", "L", 56f, 210f, 46f, "head"),
        Landmark("Throat", "L", 88f, 210f, 76f, "head"),
        Landmark("Arm", "L", 140f, 152f, 145f, "arms"),
        Landmark("Liver", "L", 180f, 192f, 175f, "abdomen"),
        Landmark("Spine", "L", 210f, 210f, 195f, "abdomen"),
        Landmark("Lower Back", "L", 245f, 202f, 242f, "pelvis"),
        Landmark("Thigh", "L", 320f, 190f, 320f, "legs"),
        Landmark("Skin", "L", 410f, 188f, 410f, "legs"),
        Landmark("Foot", "L", 480f, 188f, 485f, "legs"),

        Landmark("Brain", "R", 28f, 212f, 30f, "head"),
        Landmark("Ear", "R", 52f, 230f, 44f, "head"),
        Landmark("Teeth", "R", 76f, 210f, 60f, "head"),
        Landmark("Heart", "R", 120f, 222f, 125f, "chest"),
        Landmark("Lungs", "R", 144f, 236f, 135f, "chest"),
        Landmark("Elbow", "R", 180f, 270f, 182f, "arms"),
        Landmark("Kidneys", "R", 208f, 226f, 198f, "abdomen"),
        Landmark("Stomach", "R", 232f, 220f, 212f, "abdomen"),
        Landmark("Hip", "R", 264f, 238f, 252f, "pelvis"),
        Landmark("Knee", "R", 370f, 225f, 370f, "legs"),
        Landmark("Ankle", "R", 470f, 224f, 470f, "legs")
    )

    override fun onDraw(canvas: Canvas) {
        super.onDraw(canvas)

        val scale = kotlin.math.min(width / refWidth, height / refHeight)
        val offsetX = (width - refWidth * scale) / 2f
        val offsetY = (height - refHeight * scale) / 2f

        canvas.save()
        canvas.translate(offsetX, offsetY)
        canvas.scale(scale, scale)

        // 1. Draw Silhouette Base Outline
        drawSilhouette(canvas)

        // 2. Draw Highlight Region Overlay for selectedPart
        drawRegionHighlight(canvas)

        // 3. Draw Pointer Lines, Target Dots, and Text Labels
        drawLandmarks(canvas)

        canvas.restore()
    }

    private fun drawSilhouette(canvas: Canvas) {
        val bodyPath = Path().apply {
            moveTo(210f, 10f)
            cubicTo(198f, 10f, 188f, 22f, 188f, 38f)
            cubicTo(188f, 50f, 194f, 60f, 200f, 66f)
            cubicTo(201f, 72f, 201f, 76f, 201f, 80f)
            cubicTo(198f, 84f, 184f, 84f, 166f, 92f)
            cubicTo(154f, 95f, 147f, 106f, 147f, 120f)
            cubicTo(145f, 140f, 143f, 158f, 141f, 172f)
            cubicTo(138f, 195f, 132f, 220f, 128f, 240f)
            cubicTo(124f, 252f, 120f, 266f, 128f, 278f)
            cubicTo(136f, 272f, 139f, 260f, 142f, 248f)
            cubicTo(146f, 228f, 152f, 200f, 156f, 180f)
            cubicTo(158f, 164f, 160f, 146f, 166f, 128f)
            cubicTo(168f, 148f, 174f, 168f, 178f, 190f)
            cubicTo(178f, 206f, 172f, 224f, 170f, 244f)
            cubicTo(168f, 266f, 166f, 292f, 168f, 320f)
            cubicTo(169f, 340f, 172f, 352f, 172f, 368f)
            cubicTo(168f, 385f, 170f, 405f, 178f, 420f)
            cubicTo(182f, 440f, 182f, 460f, 182f, 472f)
            cubicTo(178f, 484f, 172f, 492f, 174f, 498f)
            cubicTo(188f, 504f, 200f, 502f, 202f, 496f)
            cubicTo(202f, 486f, 200f, 476f, 200f, 468f)
            cubicTo(200f, 440f, 202f, 410f, 204f, 385f)
            cubicTo(206f, 365f, 208f, 340f, 208f, 320f)
            cubicTo(208f, 300f, 210f, 280f, 210f, 262f)

            // Right side mirror
            cubicTo(210f, 280f, 212f, 300f, 212f, 320f)
            cubicTo(212f, 340f, 214f, 365f, 216f, 385f)
            cubicTo(218f, 410f, 220f, 440f, 220f, 468f)
            cubicTo(220f, 476f, 218f, 486f, 218f, 496f)
            cubicTo(220f, 502f, 232f, 504f, 246f, 498f)
            cubicTo(248f, 492f, 242f, 484f, 238f, 472f)
            cubicTo(238f, 460f, 238f, 440f, 242f, 420f)
            cubicTo(250f, 405f, 252f, 385f, 248f, 368f)
            cubicTo(248f, 352f, 251f, 340f, 252f, 320f)
            cubicTo(254f, 292f, 252f, 266f, 250f, 244f)
            cubicTo(248f, 224f, 242f, 206f, 242f, 190f)
            cubicTo(246f, 168f, 252f, 148f, 254f, 128f)
            cubicTo(260f, 146f, 262f, 164f, 264f, 180f)
            cubicTo(268f, 200f, 274f, 228f, 278f, 248f)
            cubicTo(281f, 260f, 284f, 272f, 292f, 278f)
            cubicTo(300f, 266f, 296f, 252f, 292f, 240f)
            cubicTo(288f, 220f, 282f, 195f, 279f, 172f)
            cubicTo(277f, 158f, 275f, 140f, 273f, 120f)
            cubicTo(273f, 106f, 266f, 95f, 254f, 92f)
            cubicTo(236f, 84f, 222f, 84f, 219f, 80f)
            cubicTo(219f, 76f, 219f, 72f, 220f, 66f)
            cubicTo(226f, 60f, 232f, 50f, 232f, 38f)
            cubicTo(232f, 22f, 222f, 10f, 210f, 10f)
            close()
        }

        canvas.drawPath(bodyPath, paintSilhouette)
        canvas.drawPath(bodyPath, paintSilhouetteStroke)
    }

    private fun drawRegionHighlight(canvas: Canvas) {
        val rect = RectF()
        var radius = 20f

        when (selectedPart.lowercase()) {
            "head" -> {
                rect.set(184f, 12f, 236f, 74f)
                radius = 26f
            }
            "chest" -> {
                rect.set(168f, 92f, 252f, 154f)
            }
            "abdomen" -> {
                rect.set(166f, 154f, 254f, 224f)
            }
            "pelvis" -> {
                rect.set(164f, 224f, 256f, 278f)
            }
            "arms" -> {
                val leftArm = RectF(116f, 92f, 160f, 270f)
                val rightArm = RectF(260f, 92f, 304f, 270f)
                canvas.drawRoundRect(leftArm, 18f, 18f, paintRegionFill)
                canvas.drawRoundRect(leftArm, 18f, 18f, paintRegionBorder)
                canvas.drawRoundRect(rightArm, 18f, 18f, paintRegionFill)
                canvas.drawRoundRect(rightArm, 18f, 18f, paintRegionBorder)
                return
            }
            "legs" -> {
                rect.set(164f, 278f, 256f, 500f)
                radius = 22f
            }
        }

        if (!rect.isEmpty) {
            canvas.drawRoundRect(rect, radius, radius, paintRegionFill)
            canvas.drawRoundRect(rect, radius, radius, paintRegionBorder)
        }
    }

    private fun drawLandmarks(canvas: Canvas) {
        val currentPart = selectedPart.lowercase()

        for (item in landmarks) {
            val isSelected = isLandmarkSelected(item.partGroup, currentPart)

            val lx = if (item.side == "L") 85f else 335f
            val tx = if (item.side == "L") 80f else 340f
            val ly = item.labelY

            // 1. Line pointer from side margin to target dot on body
            val linePaint = if (isSelected) paintLineActive else paintLineInactive
            canvas.drawLine(lx, ly, item.targetX, item.targetY, linePaint)

            // 2. Target Dot on body
            if (isSelected) {
                // Outer Teal Circle
                canvas.drawCircle(item.targetX, item.targetY, 8.5f, paintDotOuterActive)
                // Inner White Core
                canvas.drawCircle(item.targetX, item.targetY, 3.5f, paintDotInnerActive)
            } else {
                canvas.drawCircle(item.targetX, item.targetY, 3.5f, paintDotInactive)
            }

            // 3. Side Text Label
            val textPaint = if (isSelected) paintTextActive else paintTextInactive
            if (item.side == "L") {
                textPaint.textAlign = Paint.Align.RIGHT
            } else {
                textPaint.textAlign = Paint.Align.LEFT
            }

            canvas.drawText(item.label, tx, ly + 4f, textPaint)
        }
    }

    private fun isLandmarkSelected(group: String, currentSelected: String): Boolean {
        if (group == currentSelected) return true
        if (currentSelected == "head" && group == "neck") return true
        if (currentSelected == "legs" && (group == "thigh" || group == "knee" || group == "foot")) return true
        if (currentSelected == "arms" && (group == "arm" || group == "elbow")) return true
        return false
    }

    override fun performClick(): Boolean {
        super.performClick()
        return true
    }

    override fun onTouchEvent(event: MotionEvent): Boolean {
        if (event.action == MotionEvent.ACTION_UP) {
            performClick()

            val scale = kotlin.math.min(width / refWidth, height / refHeight)
            val offsetX = (width - refWidth * scale) / 2f
            val offsetY = (height - refHeight * scale) / 2f

            val touchX = (event.x - offsetX) / scale
            val touchY = (event.y - offsetY) / scale

            // Check if touch is near any landmark label or target
            for (item in landmarks) {
                val lx = if (item.side == "L") 80f else 340f
                val ly = item.labelY
                val distTarget = kotlin.math.hypot((touchX - item.targetX).toDouble(), (touchY - item.targetY).toDouble())
                val distLabel = kotlin.math.hypot((touchX - lx).toDouble(), (touchY - ly).toDouble())

                if (distTarget < 30 || distLabel < 35) {
                    val targetPart = when (item.partGroup) {
                        "arm", "elbow" -> "arms"
                        "thigh", "knee", "foot" -> "legs"
                        "neck" -> "head"
                        else -> item.partGroup
                    }
                    selectedPart = targetPart
                    onPartSelectedListener?.invoke(targetPart)
                    return true
                }
            }

            // Touch directly on body region
            if (touchY in 0f..75f) {
                selectedPart = "head"
                onPartSelectedListener?.invoke("head")
                return true
            } else if (touchY in 76f..152f) {
                selectedPart = "chest"
                onPartSelectedListener?.invoke("chest")
                return true
            } else if (touchY in 153f..224f) {
                selectedPart = "abdomen"
                onPartSelectedListener?.invoke("abdomen")
                return true
            } else if (touchY in 225f..278f) {
                selectedPart = "pelvis"
                onPartSelectedListener?.invoke("pelvis")
                return true
            } else if (touchY > 278f) {
                selectedPart = "legs"
                onPartSelectedListener?.invoke("legs")
                return true
            }
        }
        return true
    }
}