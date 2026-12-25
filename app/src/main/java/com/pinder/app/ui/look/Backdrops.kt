package com.pinder.app.ui.look

import androidx.compose.material3.ColorScheme
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.PathOperation
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.unit.dp
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin
import kotlin.random.Random

/** What is behind the screens. Pale, because texts are over it. */
internal fun DrawScope.drawBackdrop(look: Look, colors: ColorScheme) {
    val first = colors.primary
    val second = colors.secondary
    val soft = colors.primaryContainer
    when (look) {
        // Only the main screen has hearts, see CloserLook.kt
        Look.CLOSER -> {}
        Look.LINE -> lines(first, second, soft)
        Look.BOOTH -> curtain(first)
        Look.LETTERS -> letter(first, second)
        Look.BOUQUET -> flowers(first, second)
        Look.CINEMA -> marquee(second, first)
        Look.TABLE -> tablecloth(first)
        Look.STARS -> constellations(first, second)
        Look.POSTER -> {
            drawCircle(first.copy(alpha = 0.16f), size.width * 0.72f, Offset(size.width * 0.95f, size.height * 0.16f))
            drawRect(second.copy(alpha = 0.06f), Offset(0f, size.height * 0.62f), Size(size.width * 0.4f, size.height))
        }
        Look.WINDOWS -> windows(second, soft)
        Look.SNAPSHOTS -> tiles(first)
        Look.PETALS -> petals(first, second)
        Look.MANGA -> halftone(colors.onBackground)
        Look.NOVEL -> clouds(first, soft)
        Look.MAGIC -> nightOfMagic(first, second, soft)
        Look.PILOT -> cockpit(first, second)
        Look.DECK -> rays(first, second)
        Look.STICKERS -> dots(first, second, soft)
        Look.CITY -> sunset(first, second, soft)
        Look.FESTIVAL -> festival(first, second)
        Look.QUEST -> pixels(first, Color(0xFF4FA8E8))
    }
}

/** The same places every time, so that nothing jumps when the screen is drawn again. */
private inline fun DrawScope.scatter(count: Int, seed: Int, draw: Random.(Offset) -> Unit) {
    val random = Random(seed)
    repeat(count) { random.draw(Offset(random.nextFloat() * size.width, random.nextFloat() * size.height)) }
}

private fun around(center: Offset, radius: Float) = Rect(center, radius)

private fun DrawScope.shape(color: Color, build: Path.() -> Unit) = drawPath(Path().apply(build), color)

private fun DrawScope.lines(first: Color, second: Color, third: Color) {
    val w = size.width
    val h = size.height
    val stroke = Stroke(12.dp.toPx(), cap = StrokeCap.Round, join = StrokeJoin.Round)
    fun line(color: Color, points: List<Offset>) = drawPath(Path().apply {
        points.forEachIndexed { index, point -> if (index == 0) moveTo(point.x * w, point.y * h) else lineTo(point.x * w, point.y * h) }
    }, color, style = stroke)
    line(first.copy(alpha = 0.13f), listOf(Offset(-0.1f, 0.14f), Offset(0.36f, 0.14f), Offset(0.78f, 0.36f), Offset(0.78f, 1.1f)))
    line(second.copy(alpha = 0.13f), listOf(Offset(1.1f, 0.08f), Offset(0.62f, 0.08f), Offset(0.14f, 0.34f), Offset(0.14f, 0.8f), Offset(0.4f, 0.93f), Offset(1.1f, 0.93f)))
    line(third.copy(alpha = 0.7f), listOf(Offset(-0.1f, 0.6f), Offset(0.5f, 0.6f), Offset(1.1f, 0.74f)))
    for ((x, y) in listOf(0.78f to 0.52f, 0.14f to 0.5f, 0.78f to 0.8f, 0.5f to 0.6f)) {
        drawCircle(Color.White, 11.dp.toPx(), Offset(x * w, y * h), alpha = 0.6f)
        drawCircle(first.copy(alpha = 0.22f), 11.dp.toPx(), Offset(x * w, y * h), style = Stroke(4.dp.toPx()))
    }
}

private fun DrawScope.curtain(color: Color) {
    val fold = 22.dp.toPx()
    var x = 0f
    while (x < size.width) {
        drawRect(Brush.horizontalGradient(listOf(color.copy(alpha = 0.14f), color.copy(alpha = 0.03f)), x, x + fold), Offset(x, 0f), Size(fold, size.height))
        x += fold
    }
}

private fun DrawScope.letter(first: Color, second: Color) {
    val gap = 34.dp.toPx()
    var y = gap * 2
    while (y < size.height) {
        drawLine(first.copy(alpha = 0.10f), Offset(0f, y), Offset(size.width, y), 1.dp.toPx())
        y += gap
    }
    // The edge of an air mail envelope
    val part = 18.dp.toPx()
    val edge = 7.dp.toPx()
    var isFirst = true
    var x = -part
    while (x < size.width) {
        val color = (if (isFirst) first else second).copy(alpha = 0.55f)
        for (top in listOf(0f, size.height - edge)) shape(color) {
            moveTo(x + edge, top)
            lineTo(x + edge + part * 0.6f, top)
            lineTo(x + part * 0.6f, top + edge)
            lineTo(x, top + edge)
            close()
        }
        isFirst = !isFirst
        x += part
    }
}

private fun DrawScope.flowers(green: Color, pink: Color) {
    fun flower(x: Float, y: Float, dp: Int, color: Color) {
        val center = Offset(size.width * x, size.height * y)
        shape(color.copy(alpha = 0.16f)) { addFlower(around(center, dp.dp.toPx()), 6) }
        drawCircle(color.copy(alpha = 0.25f), dp.dp.toPx() * 0.2f, center)
    }
    fun leaf(x: Float, y: Float, angle: Float) {
        val center = Offset(size.width * x, size.height * y)
        rotate(angle, center) { drawOval(green.copy(alpha = 0.13f), center - Offset(44.dp.toPx(), 14.dp.toPx()), Size(88.dp.toPx(), 28.dp.toPx())) }
    }
    leaf(0.16f, 0.04f, 25f)
    leaf(0.02f, 0.13f, 75f)
    leaf(0.86f, 0.95f, 25f)
    leaf(0.98f, 0.86f, 75f)
    leaf(0.95f, 0.45f, -50f)
    flower(0.02f, 0.04f, 64, pink)
    flower(0.98f, 0.96f, 72, pink)
    flower(0.72f, 0.99f, 34, green)
    flower(0.04f, 0.62f, 30, pink)
}

private fun DrawScope.marquee(gold: Color, red: Color) {
    for (side in listOf(0.15f, 0.85f)) shape(gold.copy(alpha = 0.09f)) {
        moveTo(size.width * side, size.height)
        lineTo(size.width * (1 - side) - size.width * 0.32f, 0f)
        lineTo(size.width * (1 - side) + size.width * 0.32f, 0f)
        close()
    }
    val gap = 18.dp.toPx()
    var x = gap / 2
    while (x < size.width) {
        for (y in listOf(5.dp.toPx(), size.height - 5.dp.toPx())) {
            drawCircle(gold.copy(alpha = 0.25f), 5.dp.toPx(), Offset(x, y))
            drawCircle(gold.copy(alpha = 0.8f), 2.5.dp.toPx(), Offset(x, y))
        }
        x += gap
    }
    drawRect(Brush.verticalGradient(listOf(red.copy(alpha = 0.10f), Color.Transparent)))
}

private fun DrawScope.tablecloth(color: Color) {
    val check = 26.dp.toPx()
    val pale = color.copy(alpha = 0.055f)
    var x = 0f
    while (x < size.width) {
        drawRect(pale, Offset(x, 0f), Size(check, size.height))
        x += check * 2
    }
    var y = 0f
    while (y < size.height) {
        drawRect(pale, Offset(0f, y), Size(size.width, check))
        y += check * 2
    }
}

private fun DrawScope.constellations(line: Color, star: Color) {
    drawRect(Brush.verticalGradient(listOf(line.copy(alpha = 0.16f), Color.Transparent, star.copy(alpha = 0.08f))))
    scatter(70, 7) { place -> drawCircle(line.copy(alpha = 0.2f + nextFloat() * 0.4f), (0.6f + nextFloat() * 1.4f).dp.toPx(), place) }
    val places = listOf(0.08f to 0.2f, 0.24f to 0.09f, 0.46f to 0.13f, 0.66f to 0.05f, 0.9f to 0.12f).map { (x, y) -> Offset(x * size.width, y * size.height) }
    val lower = listOf(0.1f to 0.88f, 0.34f to 0.94f, 0.58f to 0.86f, 0.92f to 0.93f).map { (x, y) -> Offset(x * size.width, y * size.height) }
    for (group in listOf(places, lower)) {
        group.zipWithNext { from, to -> drawLine(line.copy(alpha = 0.3f), from, to, 1.dp.toPx()) }
        for (place in group) shape(star.copy(alpha = 0.7f)) { addStar(around(place, 6.dp.toPx()), 4, 0.3f) }
    }
}

private fun DrawScope.windows(frame: Color, light: Color) {
    val width = size.width / 6
    val height = width * 1.35f
    val random = Random(5)
    var y = height * 0.2f
    while (y < size.height) {
        for (column in 0 until 6) {
            val place = Offset(column * width + width * 0.2f, y)
            val window = Size(width * 0.6f, height * 0.62f)
            if (random.nextFloat() < 0.35f) drawRect(light.copy(alpha = 0.75f), place, window)
            drawRect(frame.copy(alpha = 0.13f), place, window, style = Stroke(1.5.dp.toPx()))
            drawLine(frame.copy(alpha = 0.13f), place + Offset(window.width / 2, 0f), place + Offset(window.width / 2, window.height), 1.5.dp.toPx())
        }
        y += height
    }
}

private fun DrawScope.tiles(color: Color) {
    val tile = 56.dp.toPx()
    var x = 0f
    while (x < size.width) {
        drawLine(color.copy(alpha = 0.12f), Offset(x, 0f), Offset(x, size.height), 2.dp.toPx())
        x += tile
    }
    var y = 0f
    while (y < size.height) {
        drawLine(color.copy(alpha = 0.12f), Offset(0f, y), Offset(size.width, y), 2.dp.toPx())
        y += tile
    }
}

private fun DrawScope.petals(pink: Color, violet: Color) {
    drawRect(Brush.linearGradient(listOf(pink.copy(alpha = 0.16f), Color.Transparent, violet.copy(alpha = 0.14f))))
    scatter(26, 3) { place ->
        val long = (10 + nextInt(12)).dp.toPx()
        rotate(nextFloat() * 360, place) { drawOval(pink.copy(alpha = 0.24f), place, Size(long, long * 0.6f)) }
    }
    scatter(12, 9) { place -> shape(violet.copy(alpha = 0.35f)) { addStar(around(place, (4 + nextInt(6)).dp.toPx()), 4, 0.18f) } }
}

private fun DrawScope.halftone(ink: Color) {
    val gap = 9.dp.toPx()
    val rows = (size.height * 0.34f / gap).toInt()
    for (row in 0..rows) {
        val radius = gap * 0.42f * (1 - row / rows.toFloat())
        var x = if (row % 2 == 0) 0f else gap / 2
        while (x < size.width) {
            drawCircle(ink.copy(alpha = 0.22f), radius, Offset(x, row * gap * 0.86f))
            x += gap
        }
    }
    // Lines of speed from the corner
    val corner = Offset(size.width, size.height)
    for (step in 0..18) {
        val angle = PI + PI / 2 * step / 18
        val from = size.width * (0.62f + 0.12f * (step % 3))
        val to = size.height
        drawLine(ink.copy(alpha = 0.16f), corner + Offset((from * cos(angle)).toFloat(), (from * sin(angle)).toFloat()),
                corner + Offset((to * cos(angle)).toFloat(), (to * sin(angle)).toFloat()), (1 + step % 3).dp.toPx())
    }
}

private fun DrawScope.clouds(sky: Color, cloud: Color) {
    drawRect(Brush.verticalGradient(listOf(sky.copy(alpha = 0.32f), cloud.copy(alpha = 0.35f), Color.Transparent)))
    fun cloud(x: Float, y: Float, scale: Float) {
        val unit = 26.dp.toPx() * scale
        val center = Offset(size.width * x, size.height * y)
        for ((dx, dy, radius) in listOf(Triple(-1.7f, 0.2f, 0.8f), Triple(-0.7f, -0.3f, 1.2f), Triple(0.6f, -0.1f, 1f), Triple(1.6f, 0.3f, 0.7f))) {
            drawCircle(Color.White.copy(alpha = 0.22f), unit * radius, center + Offset(dx * unit, dy * unit))
        }
    }
    cloud(0.2f, 0.1f, 1.3f)
    cloud(0.86f, 0.2f, 1f)
    cloud(0.1f, 0.45f, 0.8f)
    cloud(0.8f, 0.62f, 1.4f)
}

private fun DrawScope.nightOfMagic(pink: Color, gold: Color, soft: Color) {
    drawRect(Brush.linearGradient(listOf(pink.copy(alpha = 0.26f), soft.copy(alpha = 0.3f), pink.copy(alpha = 0.12f))))
    val moon = Offset(size.width * 0.82f, size.height * 0.2f)
    val crescent = Path().apply { addOval(around(moon, 46.dp.toPx())) }
    val shade = Path().apply { addOval(around(moon + Offset(-20.dp.toPx(), -10.dp.toPx()), 42.dp.toPx())) }
    drawPath(Path.combine(PathOperation.Difference, crescent, shade), gold.copy(alpha = 0.4f))
    scatter(22, 12) { place -> shape(gold.copy(alpha = 0.15f + nextFloat() * 0.25f)) { addStar(around(place, (4 + nextInt(9)).dp.toPx()), 5, 0.48f) } }
}

private fun DrawScope.cockpit(line: Color, mark: Color) {
    val gap = 32.dp.toPx()
    var x = 0f
    while (x < size.width) {
        drawLine(line.copy(alpha = 0.09f), Offset(x, 0f), Offset(x, size.height), 1.dp.toPx())
        x += gap
    }
    var y = 0f
    while (y < size.height) {
        drawLine(line.copy(alpha = 0.09f), Offset(0f, y), Offset(size.width, y), 1.dp.toPx())
        y += gap
    }
    val center = Offset(size.width / 2, size.height * 0.42f)
    for (radius in listOf(0.3f, 0.46f, 0.62f)) drawCircle(line.copy(alpha = 0.12f), size.width * radius, center,
            style = Stroke(1.5.dp.toPx(), pathEffect = PathEffect.dashPathEffect(floatArrayOf(14.dp.toPx(), 9.dp.toPx()))))
    for (row in 1..9) {
        val at = size.height * row / 10
        val long = (if (row % 3 == 0) 16 else 8).dp.toPx()
        drawLine(mark.copy(alpha = 0.5f), Offset(0f, at), Offset(long, at), 2.dp.toPx())
        drawLine(mark.copy(alpha = 0.5f), Offset(size.width - long, at), Offset(size.width, at), 2.dp.toPx())
    }
}

private fun DrawScope.rays(first: Color, second: Color) {
    val center = Offset(size.width / 2, size.height * 0.4f)
    val far = size.height
    for (ray in 0 until 24 step 2) {
        val from = 2 * PI * ray / 24
        val to = 2 * PI * (ray + 1) / 24
        shape((if (ray % 4 == 0) first else second).copy(alpha = 0.10f)) {
            moveTo(center.x, center.y)
            lineTo((center.x + far * cos(from)).toFloat(), (center.y + far * sin(from)).toFloat())
            lineTo((center.x + far * cos(to)).toFloat(), (center.y + far * sin(to)).toFloat())
            close()
        }
    }
}

private fun DrawScope.dots(first: Color, second: Color, third: Color) {
    val gap = 34.dp.toPx()
    var row = 0
    while (row * gap < size.height) {
        var x = if (row % 2 == 0) 0f else gap / 2
        while (x < size.width + gap) {
            drawCircle(third.copy(alpha = 0.55f), 6.dp.toPx(), Offset(x, row * gap))
            x += gap
        }
        row++
    }
    scatter(14, 4) { place ->
        val color = (if (nextBoolean()) first else second).copy(alpha = 0.2f)
        rotate(nextInt(-30, 30).toFloat(), place) { shape(color) { addHeart(around(place, (7 + nextInt(7)).dp.toPx())) } }
    }
}

private fun DrawScope.sunset(pink: Color, blue: Color, orange: Color) {
    drawRect(Brush.verticalGradient(listOf(Color(0xFF8A6BFF).copy(alpha = 0.28f), pink.copy(alpha = 0.22f), orange.copy(alpha = 0.5f))))
    val radius = size.width * 0.34f
    val sun = Offset(size.width * 0.66f, size.height * 0.3f)
    drawCircle(Brush.verticalGradient(listOf(orange, pink.copy(alpha = 0.55f)), sun.y - radius, sun.y + radius), radius, sun, alpha = 0.6f)
    // The road
    val horizon = size.height * 0.72f
    for (step in -7..7) drawLine(blue.copy(alpha = 0.22f), Offset(size.width / 2 + step * size.width * 0.05f, horizon), Offset(size.width / 2 + step * size.width * 0.24f, size.height), 1.5.dp.toPx())
    for (step in 0..7) {
        val y = horizon + (size.height - horizon) * step * step / 49
        drawLine(blue.copy(alpha = 0.22f), Offset(0f, y), Offset(size.width, y), 1.5.dp.toPx())
    }
}

private fun DrawScope.festival(red: Color, blue: Color) {
    // Waves
    val radius = size.width / 9
    var row = 0
    while (size.height - row * radius * 0.5f > size.height * 0.74f) {
        var x = if (row % 2 == 0) 0f else radius
        while (x < size.width + radius) {
            for (ring in listOf(1f, 0.7f, 0.4f)) drawCircle(blue.copy(alpha = 0.13f), radius * ring, Offset(x, size.height - row * radius * 0.5f + radius * 0.4f), style = Stroke(1.5.dp.toPx()))
            x += radius * 2
        }
        row++
    }
    // Fireworks
    for ((x, y, dp) in listOf(Triple(0.16f, 0.12f, 54), Triple(0.84f, 0.2f, 72), Triple(0.5f, 0.06f, 36))) {
        val center = Offset(size.width * x, size.height * y)
        for (spark in 0 until 14) {
            val angle = 2 * PI * spark / 14
            val direction = Offset(cos(angle).toFloat(), sin(angle).toFloat())
            drawLine((if (spark % 2 == 0) red else blue).copy(alpha = 0.3f), center + direction * (dp * 0.35f).dp.toPx(), center + direction * dp.dp.toPx(), 2.5.dp.toPx(), StrokeCap.Round)
        }
    }
}

private fun DrawScope.pixels(green: Color, sky: Color) {
    val unit = 8.dp.toPx()
    drawRect(Brush.verticalGradient(listOf(sky.copy(alpha = 0.32f), Color.Transparent), endY = size.height * 0.5f))
    fun cloud(x: Float, y: Float) {
        val place = Offset(((size.width * x) / unit).toInt() * unit, size.height * y)
        drawRect(Color.White.copy(alpha = 0.35f), place + Offset(unit * 2, 0f), Size(unit * 5, unit))
        drawRect(Color.White.copy(alpha = 0.35f), place + Offset(unit, unit), Size(unit * 8, unit))
        drawRect(Color.White.copy(alpha = 0.35f), place + Offset(0f, unit * 2), Size(unit * 11, unit))
    }
    cloud(0.08f, 0.08f)
    cloud(0.62f, 0.15f)
    cloud(0.3f, 0.3f)
    // Grass
    var x = 0f
    val random = Random(2)
    while (x < size.width) {
        val high = (3 + random.nextInt(4)) * unit
        drawRect(green.copy(alpha = 0.16f), Offset(x, size.height - high), Size(unit * 2, high))
        x += unit * 2
    }
}
