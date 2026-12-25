package com.pinder.app.ui.look

import androidx.compose.foundation.shape.GenericShape
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.RoundRect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Outline
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathOperation
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.LayoutDirection
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.min
import kotlin.math.roundToInt
import kotlin.math.sin

/** Shapes which are not in Material. All of them fill the place they get. */
object LookShapes {
    val Heart: Shape = GenericShape { size, _ -> addHeart(Rect(Offset.Zero, size)) }

    val Star: Shape = GenericShape { size, _ -> addStar(Rect(Offset.Zero, size), points = 5, inner = 0.48f) }

    /** Four thin rays. */
    val Sparkle: Shape = GenericShape { size, _ -> addStar(Rect(Offset.Zero, size), points = 4, inner = 0.3f) }

    val Flower: Shape = GenericShape { size, _ -> addFlower(Rect(Offset.Zero, size), petals = 5) }

    /** A circle with a wavy edge. */
    val Scallop: Shape = GenericShape { size, _ ->
        val steps = 144
        for (step in 0 until steps) {
            val angle = 2 * PI * step / steps
            val radius = 0.955 + 0.045 * cos(angle * 12)
            val x = (size.width / 2 * (1 + radius * cos(angle))).toFloat()
            val y = (size.height / 2 * (1 + radius * sin(angle))).toFloat()
            if (step == 0) moveTo(x, y) else lineTo(x, y)
        }
        close()
    }

    /** A window or a door with a round top. */
    val Arch: Shape = GenericShape { size, _ ->
        val radius = min(size.width / 2, size.height)
        moveTo(0f, size.height)
        lineTo(0f, radius)
        arcTo(Rect(0f, 0f, size.width, radius * 2), 180f, 180f, false)
        lineTo(size.width, size.height)
        close()
    }

    /** A paper lantern: straight at the ends and round in the middle. */
    val Lantern: Shape = GenericShape { size, _ ->
        val side = size.width * 0.12f
        moveTo(side, 0f)
        lineTo(size.width - side, 0f)
        cubicTo(size.width * 1.03f, size.height * 0.2f, size.width * 1.03f, size.height * 0.8f, size.width - side, size.height)
        lineTo(side, size.height)
        cubicTo(-size.width * 0.03f, size.height * 0.8f, -size.width * 0.03f, size.height * 0.2f, side, 0f)
        close()
    }

    /** @param tooth the size of one hole at the edge */
    fun stamp(tooth: Dp): Shape = SizedShape { size, density ->
        val wanted = with(density) { tooth.toPx() }
        Path().apply {
            addRect(Rect(Offset.Zero, size))
            val holes = Path()
            val columns = (size.width / wanted / 2).roundToInt().coerceAtLeast(3)
            val rows = (size.height / wanted / 2).roundToInt().coerceAtLeast(3)
            val radius = wanted * 0.5f
            for (column in 0..columns) for (y in listOf(0f, size.height)) holes.addOval(Rect(Offset(size.width * column / columns, y), radius))
            for (row in 0..rows) for (x in listOf(0f, size.width)) holes.addOval(Rect(Offset(x, size.height * row / rows), radius))
            op(this, holes, PathOperation.Difference)
        }
    }

    /** @param at the height of the notches, from 0 to 1 */
    fun ticket(notch: Dp, at: Float): Shape = SizedShape { size, density ->
        val radius = with(density) { notch.toPx() }
        Path().apply {
            addRoundRect(RoundRect(Rect(Offset.Zero, size), CornerRadius(radius * 0.8f)))
            val holes = Path()
            for (x in listOf(0f, size.width)) holes.addOval(Rect(Offset(x, size.height * at), radius))
            op(this, holes, PathOperation.Difference)
        }
    }

    /** Corners made of steps, like in old games. */
    fun pixel(step: Dp): Shape = SizedShape { size, density ->
        val s = min(with(density) { step.toPx() }, min(size.width, size.height) / 5)
        Path().apply {
            val corner = listOf(2f to 0f, 2f to 1f, 1f to 1f, 1f to 2f, 0f to 2f)
            moveTo(2 * s, 0f)
            for ((x, y) in corner) lineTo(size.width - x * s, y * s)
            for ((x, y) in corner.asReversed()) lineTo(size.width - x * s, size.height - y * s)
            for ((x, y) in corner) lineTo(x * s, size.height - y * s)
            for ((x, y) in corner.asReversed()) lineTo(x * s, y * s)
            close()
        }
    }

    /** A leaning rectangle. @param by how much the top is moved to the right */
    fun slanted(by: Dp): Shape = SizedShape { size, density ->
        val move = with(density) { by.toPx() }
        Path().apply {
            moveTo(move, 0f)
            lineTo(size.width, 0f)
            lineTo(size.width - move, size.height)
            lineTo(0f, size.height)
            close()
        }
    }
}

private class SizedShape(private val draw: (Size, Density) -> Path) : Shape {
    override fun createOutline(size: Size, layoutDirection: LayoutDirection, density: Density) =
            Outline.Generic(draw(size, density))
}

fun Path.addHeart(place: Rect) {
    fun x(part: Float) = place.left + place.width * part
    fun y(part: Float) = place.top + place.height * part
    moveTo(x(0.5f), y(0.98f))
    cubicTo(x(0.36f), y(0.82f), x(0f), y(0.64f), x(0f), y(0.32f))
    cubicTo(x(0f), y(0.12f), x(0.14f), y(0.02f), x(0.28f), y(0.02f))
    cubicTo(x(0.38f), y(0.02f), x(0.46f), y(0.08f), x(0.5f), y(0.2f))
    cubicTo(x(0.54f), y(0.08f), x(0.62f), y(0.02f), x(0.72f), y(0.02f))
    cubicTo(x(0.86f), y(0.02f), x(1f), y(0.12f), x(1f), y(0.32f))
    cubicTo(x(1f), y(0.64f), x(0.64f), y(0.82f), x(0.5f), y(0.98f))
    close()
}

/** @param inner the distance of the inner corners from the middle, from 0 to 1 */
fun Path.addStar(place: Rect, points: Int, inner: Float) {
    for (corner in 0 until points * 2) {
        val radius = if (corner % 2 == 0) 1f else inner
        val angle = PI * corner / points - PI / 2
        val x = (place.center.x + place.width / 2 * radius * cos(angle)).toFloat()
        val y = (place.center.y + place.height / 2 * radius * sin(angle)).toFloat()
        if (corner == 0) moveTo(x, y) else lineTo(x, y)
    }
    close()
}

fun Path.addFlower(place: Rect, petals: Int) {
    val radius = place.minDimension * 0.27f
    for (petal in 0 until petals) {
        val angle = 2 * PI * petal / petals - PI / 2
        addOval(Rect(Offset((place.center.x + place.width * 0.23f * cos(angle)).toFloat(), (place.center.y + place.height * 0.23f * sin(angle)).toFloat()), radius))
    }
}
