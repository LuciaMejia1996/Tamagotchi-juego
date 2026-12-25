package com.example.ui.pixel

import androidx.compose.foundation.Canvas
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.graphics.drawscope.DrawScope
import com.example.model.FoodItem
import com.example.model.FurnitureItem
import com.example.model.JumpRunnerState
import com.example.model.PetMood
import com.example.model.PetSpecies
import com.example.model.RoomTheme
import com.example.model.StarGameState
import com.example.ui.theme.LcdInkDark
import com.example.ui.theme.LcdInkMid
import com.example.ui.theme.LcdInkSoft
import com.example.ui.theme.LcdNightBottom
import com.example.ui.theme.LcdNightInk
import com.example.ui.theme.LcdNightSoft
import com.example.ui.theme.LcdNightTop
import kotlin.math.abs
import kotlin.math.ceil
import kotlin.math.cos
import kotlin.math.floor
import kotlin.math.sin

fun DrawScope.drawPixelMatrix(
    matrix: List<String>,
    palette: SpritePalette,
    topLeft: Offset,
    pixelSize: Float,
    flipX: Boolean = false,
    silhouetteColor: Color? = null,
    tintAlpha: Float = 1f,
    isBlinking: Boolean = false,
    isSickStyle: Boolean = false
) {
    val rows = matrix.size
    if (rows == 0) return
    val cols = matrix[0].length
    for (r in 0 until rows) {
        val row = matrix[r]
        for (c in row.indices) {
            val ch = row[c]
            if (ch == '.' || ch == ' ') continue
            val drawCol = if (flipX) (cols - 1 - c) else c
            val color = if (silhouetteColor != null) {
                silhouetteColor.copy(alpha = tintAlpha)
            } else {
                val base = when (ch) {
                    'K' -> palette.outline
                    'B' -> if (isSickStyle) blendColor(palette.body, Color(0xFF9FB892), 0.48f) else palette.body
                    'L' -> if (isSickStyle) blendColor(palette.light, Color(0xFFC2D4B8), 0.45f) else palette.light
                    'D' -> if (isSickStyle) blendColor(palette.dark, Color(0xFF6B8064), 0.45f) else palette.dark
                    'A' -> palette.accent
                    'G' -> palette.gold
                    'C' -> if (isSickStyle) Color(0xFF96AA94) else palette.cheek
                    'W' -> palette.white
                    'E' -> if (isBlinking || isSickStyle) {
                        if (isSickStyle) blendColor(palette.body, Color(0xFF9FB892), 0.48f) else palette.body
                    } else palette.eye
                    else -> continue
                }
                base.copy(alpha = tintAlpha)
            }
            val x = floor(topLeft.x + drawCol * pixelSize)
            val y = floor(topLeft.y + r * pixelSize)
            val s = ceil(pixelSize) + 0.5f
            drawRect(color = color, topLeft = Offset(x, y), size = Size(s, s))
        }
    }

    // Classic Tamagotchi sick X X eyes & droopy frown drawn right over the face
    if (isSickStyle && silhouetteColor == null) {
        var minEyeR = rows
        var maxEyeR = 0
        val eyeCols = mutableListOf<Int>()
        for (r in 0 until rows) {
            for (c in matrix[r].indices) {
                if (matrix[r][c] == 'E') {
                    val drawCol = if (flipX) (cols - 1 - c) else c
                    if (r < minEyeR) minEyeR = r
                    if (r > maxEyeR) maxEyeR = r
                    eyeCols.add(drawCol)
                }
            }
        }
        if (eyeCols.isNotEmpty()) {
            val midR = (minEyeR + maxEyeR) / 2f
            val midCol = cols / 2f
            val leftCols = eyeCols.filter { it < midCol }
            val rightCols = eyeCols.filter { it >= midCol }
            val ink = Color(0xFF2B241E)
            fun drawXEye(group: List<Int>) {
                if (group.isEmpty()) return
                val cx = topLeft.x + (group.average().toFloat() + 0.5f) * pixelSize
                val cy = topLeft.y + (midR + 0.5f) * pixelSize
                val d = pixelSize * 0.9f
                val t = (pixelSize * 0.7f).coerceAtLeast(3f)
                drawRect(ink, Offset(cx - d, cy - d), Size(t, t))
                drawRect(ink, Offset(cx + d - t, cy - d), Size(t, t))
                drawRect(ink, Offset(cx - t / 2f, cy - t / 2f), Size(t, t))
                drawRect(ink, Offset(cx - d, cy + d - t), Size(t, t))
                drawRect(ink, Offset(cx + d - t, cy + d - t), Size(t, t))
            }
            drawXEye(leftCols)
            drawXEye(rightCols)
        }
    }
}

private fun blendColor(a: Color, b: Color, ratio: Float): Color = Color(
    red = a.red * (1f - ratio) + b.red * ratio,
    green = a.green * (1f - ratio) + b.green * ratio,
    blue = a.blue * (1f - ratio) + b.blue * ratio,
    alpha = 1f
)

@Composable
fun PixelSpeciesIcon(
    species: PetSpecies,
    modifier: Modifier = Modifier,
    frame: Int = 0,
    silhouette: Boolean = false,
    silhouetteColor: Color = LcdInkDark.copy(alpha = 0.65f)
) {
    Canvas(modifier = modifier) {
        val frameSet = PixelSprites.getFrameSet(species)
        val matrix = if (frame % 2 == 0) frameSet.frame0 else frameSet.frame1
        val grid = matrix.size.toFloat()
        val px = minOf(size.width, size.height) / grid
        val startX = (size.width - grid * px) / 2f
        val startY = (size.height - grid * px) / 2f
        drawPixelMatrix(
            matrix = matrix,
            palette = frameSet.palette,
            topLeft = Offset(startX, startY),
            pixelSize = px,
            silhouetteColor = if (silhouette) silhouetteColor else null
        )
    }
}

@Composable
fun PixelPropIcon(
    matrix: List<String>,
    modifier: Modifier = Modifier,
    palette: SpritePalette = DefaultPropPalette
) {
    Canvas(modifier = modifier) {
        val rows = matrix.size.toFloat()
        val cols = matrix.first().length.toFloat()
        val px = minOf(size.width / cols, size.height / rows)
        val startX = (size.width - cols * px) / 2f
        val startY = (size.height - rows * px) / 2f
        drawPixelMatrix(
            matrix = matrix,
            palette = palette,
            topLeft = Offset(startX, startY),
            pixelSize = px
        )
    }
}

val DefaultPropPalette = SpritePalette(
    outline = Color(0xFF262B22),
    body = Color(0xFF9C6D3F),
    light = Color(0xFFFFD885),
    dark = Color(0xFF6B4828),
    accent = Color(0xFF4CA85D),
    gold = Color(0xFFF5C43D),
    cheek = Color(0xFFE75A5A),
    white = Color(0xFFFAF6EB),
    eye = Color(0xFF1F261F)
)

@Composable
fun RetroLcdStage(
    species: PetSpecies,
    mood: PetMood,
    roomTheme: RoomTheme,
    equippedFurniture: Set<String>,
    isSleeping: Boolean,
    isAlive: Boolean,
    isSick: Boolean,
    poopCount: Int,
    animTick: Int,
    petOffsetFraction: Float,
    facingRight: Boolean,
    activeFood: FoodItem?,
    eatingStep: Int,
    cleaningProgress: Float,
    evolutionFlash: Float,
    starGame: StarGameState?,
    runnerGame: JumpRunnerState?,
    dayTop: Color,
    dayBottom: Color,
    modifier: Modifier = Modifier
) {
    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height

        // 1. Room theme background
        val (topBg, botBg) = if (isSleeping) {
            LcdNightTop to LcdNightBottom
        } else when (roomTheme) {
            RoomTheme.MEADOW -> dayTop to dayBottom
            RoomTheme.PASTEL_ROOM -> Color(0xFFFFF0DC) to Color(0xFFF2D8B8)
            RoomTheme.SUNSET -> Color(0xFFFAD0B4) to Color(0xFFEB9F86)
            RoomTheme.COSMOS -> Color(0xFF2B2D52) to Color(0xFF1B1D3B)
        }
        drawRect(brush = Brush.verticalGradient(listOf(topBg, botBg)), size = size)

        val isDarkBackdrop = isSleeping || roomTheme == RoomTheme.COSMOS
        val fgInk = if (isDarkBackdrop) LcdNightInk else LcdInkDark
        val midInk = if (isDarkBackdrop) LcdNightSoft else LcdInkMid
        val softInk = if (isDarkBackdrop) LcdNightSoft.copy(alpha = 0.45f) else LcdInkSoft

        // 2. Subtle dot-matrix retro grid
        val gridStep = (w / 40f).coerceAtLeast(6f)
        val dotColor = if (isDarkBackdrop) Color(0x16B8E3B4) else Color(0x10263826)
        var gx = 0f
        while (gx < w) {
            drawLine(dotColor, Offset(gx, 0f), Offset(gx, h), strokeWidth = 1f)
            gx += gridStep
        }
        var gy = 0f
        while (gy < h) {
            drawLine(dotColor, Offset(0f, gy), Offset(w, gy), strokeWidth = 1f)
            gy += gridStep
        }

        // 3. Atmosphere details per theme
        val cloudDrift = ((animTick * 4) % (w.toInt() + 120)) - 60f
        if (isSleeping || roomTheme == RoomTheme.COSMOS) {
            drawCircle(
                color = Color(0xFFEAF5C9).copy(alpha = 0.85f),
                radius = w * 0.045f,
                center = Offset(w * 0.82f, h * 0.20f)
            )
            drawCircle(
                color = topBg,
                radius = w * 0.039f,
                center = Offset(w * 0.845f, h * 0.178f)
            )
            val stars = listOf(0.14f to 0.18f, 0.31f to 0.25f, 0.52f to 0.13f, 0.67f to 0.28f, 0.22f to 0.34f, 0.74f to 0.14f)
            stars.forEachIndexed { idx, (sx, sy) ->
                val twinkle = if ((animTick + idx) % 3 == 0) 0.95f else 0.35f
                drawRect(Color(0xFFFFF2B3).copy(alpha = twinkle), Offset(w * sx, h * sy), Size(5f, 5f))
            }
        } else if (roomTheme == RoomTheme.PASTEL_ROOM) {
            // Cozy window on the back wall
            val winW = w * 0.26f
            val winH = h * 0.28f
            val wx = w * 0.37f
            val wy = h * 0.16f
            drawRect(Color(0xFFBDE4FA), Offset(wx, wy), Size(winW, winH))
            drawRect(Color(0xFF9E7B56), Offset(wx, wy), Size(winW, 6f))
            drawRect(Color(0xFF9E7B56), Offset(wx, wy + winH - 6f), Size(winW, 6f))
            drawRect(Color(0xFF9E7B56), Offset(wx, wy), Size(6f, winH))
            drawRect(Color(0xFF9E7B56), Offset(wx + winW - 6f, wy), Size(6f, winH))
            drawRect(Color(0xFF9E7B56), Offset(wx + winW / 2f - 2f, wy), Size(4f, winH))
            drawRect(Color(0xFF9E7B56), Offset(wx, wy + winH / 2f - 2f), Size(winW, 4f))
        } else {
            val sunColor = if (roomTheme == RoomTheme.SUNSET) Color(0xAAFFE082) else Color(0x66F7CA44)
            drawRect(sunColor, Offset(w * 0.80f, h * 0.14f), Size(38f, 38f))
            drawRect(Color(0xBBFFF0A6), Offset(w * 0.80f + 9f, h * 0.14f + 9f), Size(20f, 20f))
            drawPixelCloud(Offset(cloudDrift, h * 0.18f), Color.White.copy(alpha = 0.45f))
            drawPixelCloud(Offset((cloudDrift + w * 0.55f) % (w + 80f) - 40f, h * 0.28f), Color.White.copy(alpha = 0.32f))
        }

        // 4. Floor horizon
        val horizonY = h * 0.78f
        val floorColor = when {
            isSleeping -> LcdNightSoft.copy(alpha = 0.30f)
            roomTheme == RoomTheme.PASTEL_ROOM -> Color(0xFFDAB98E)
            roomTheme == RoomTheme.SUNSET -> Color(0xFF9C5D49).copy(alpha = 0.48f)
            roomTheme == RoomTheme.COSMOS -> Color(0xFF3E4270).copy(alpha = 0.7f)
            else -> softInk.copy(alpha = 0.32f)
        }
        drawRect(floorColor, Offset(0f, horizonY), Size(w, h - horizonY))
        drawLine(midInk.copy(alpha = 0.55f), Offset(0f, horizonY), Offset(w, horizonY), strokeWidth = 3f)
        for (i in 0 until 9) {
            val gxPos = (w / 9f) * i + 14f
            drawRect(midInk.copy(alpha = 0.35f), Offset(gxPos, horizonY + 8f + (i % 2) * 8f), Size(8f, 4f))
        }

        // 5. Star Catcher Mini-Game Mode
        if (starGame != null) {
            val laneWidth = w / 5f
            starGame.items.forEach { item ->
                val cx = item.lane * laneWidth + laneWidth / 2f
                val cy = h * (0.12f + item.y * 0.68f)
                val sprite = if (item.isStar) PixelSprites.STAR_SPRITE else PixelSprites.ROCK_SPRITE
                val px = (w * 0.085f) / 8f
                drawPixelMatrix(sprite, DefaultPropPalette, Offset(cx - px * 4f, cy - px * 4f), px)
            }
            val petSet = PixelSprites.getFrameSet(species)
            val petMatrix = if (animTick % 2 == 0) petSet.frame0 else petSet.frame1
            val px = (minOf(w, h) * 0.34f) / 16f
            val petCenterX = starGame.petLane * laneWidth + laneWidth / 2f
            drawOval(fgInk.copy(alpha = 0.22f), Offset(petCenterX - px * 5.5f, horizonY - 4f), Size(px * 11f, 9f))
            drawPixelMatrix(petMatrix, petSet.palette, Offset(petCenterX - px * 8f, horizonY - px * 15f), px)
            if (starGame.lastCatchFlash != 0) {
                drawRect(if (starGame.lastCatchFlash > 0) Color(0x38FFE066) else Color(0x38D94343), size = size)
            }
            return@Canvas
        }

        // 6. Jump Runner Mini-Game Mode
        if (runnerGame != null) {
            val groundX = w * 0.22f
            val petSet = PixelSprites.getFrameSet(species)
            val petMatrix = if (animTick % 2 == 0) petSet.frame0 else petSet.frame1
            val px = (minOf(w, h) * 0.33f) / 16f
            val petJumpOffset = runnerGame.petY * h * 0.42f
            drawOval(
                fgInk.copy(alpha = (0.24f - runnerGame.petY * 0.14f).coerceAtLeast(0.08f)),
                Offset(groundX - px * 5f, horizonY - 4f),
                Size(px * 10f, 8f)
            )
            drawPixelMatrix(
                petMatrix, petSet.palette,
                Offset(groundX - px * 8f, horizonY - px * 15f - petJumpOffset),
                px, flipX = false
            )
            runnerGame.obstacles.forEach { ob ->
                val ox = w * ob.x
                val oy = if (ob.isCoin) horizonY - px * 17f else horizonY - px * 7.5f
                val sprite = if (ob.isCoin) PixelSprites.COIN_SPRITE else PixelSprites.ROCK_SPRITE
                val oPx = (minOf(w, h) * 0.14f) / 8f
                drawPixelMatrix(sprite, DefaultPropPalette, Offset(ox - oPx * 4f, oy), oPx)
            }
            if (runnerGame.hitFlash != 0) {
                drawRect(if (runnerGame.hitFlash > 0) Color(0x33FFE066) else Color(0x38D94343), size = size)
            }
            return@Canvas
        }

        // 7. Equipped Furniture rendered live in the room!
        val fPx = (minOf(w, h) * 0.22f) / 10f
        if (FurnitureItem.BOOKSHELF.id in equippedFurniture) {
            drawPixelMatrix(PixelSprites.BOOKSHELF_SPRITE, DefaultPropPalette, Offset(w * 0.04f, horizonY - fPx * 10f), fPx * 1.05f)
        }
        if (FurnitureItem.PLANT.id in equippedFurniture) {
            drawPixelMatrix(PixelSprites.PLANT_SPRITE, DefaultPropPalette, Offset(w * 0.18f, horizonY - fPx * 9.5f), fPx * 0.92f)
        }
        if (FurnitureItem.AQUARIUM.id in equippedFurniture) {
            val ax = w * 0.43f
            val ay = horizonY - fPx * 9.5f
            drawPixelMatrix(PixelSprites.AQUARIUM_SPRITE, DefaultPropPalette, Offset(ax, ay), fPx * 0.95f)
            // Animated tiny pixel fish inside aquarium
            val fishX = ax + fPx * (2.5f + sin(animTick * 0.5f) * 2f)
            drawRect(Color(0xFFFF884D), Offset(fishX, ay + fPx * 3.5f), Size(fPx * 1.6f, fPx * 1.1f))
        }
        if (FurnitureItem.ARCADE.id in equippedFurniture) {
            val ax = w * 0.77f
            val ay = horizonY - fPx * 10f
            drawPixelMatrix(PixelSprites.ARCADE_SPRITE, DefaultPropPalette, Offset(ax, ay), fPx * 1.05f)
            if (animTick % 2 == 0) {
                drawRect(Color(0xFF7BFF9F), Offset(ax + fPx * 3f, ay + fPx * 3.2f), Size(fPx * 2f, fPx * 2f))
            }
        }
        if (FurnitureItem.LAMP.id in equippedFurniture) {
            val lx = w * 0.67f
            val ly = horizonY - fPx * 9.2f
            if (isSleeping) {
                drawCircle(
                    color = Color(0x44FFE082),
                    radius = fPx * 9f,
                    center = Offset(lx + fPx * 5f, ly + fPx * 3f)
                )
            }
            drawPixelMatrix(PixelSprites.LAMP_SPRITE, DefaultPropPalette, Offset(lx, ly), fPx * 0.90f)
        }
        if (FurnitureItem.CUSHION.id in equippedFurniture) {
            drawPixelMatrix(PixelSprites.CUSHION_SPRITE, DefaultPropPalette, Offset(w * 0.60f, horizonY - fPx * 6.5f), fPx * 0.92f)
        }

        // 8. Deceased Memorial Scene
        val frameSizePx = minOf(w, h) * 0.45f
        val spritePixel = frameSizePx / 16f
        if (!isAlive) {
            drawPixelMatrix(
                PixelSprites.TOMBSTONE_SPRITE,
                SpritePalette(Color(0xFF28302A), Color(0xFF9AA39C), Color(0xFFD5DDD6), Color(0xFF6B736C), Color(0xFFE76F51), Color(0xFFF4B942), Color(0xFFED8E77), Color(0xFFF0F4F0), Color(0xFF28302A)),
                Offset((w - spritePixel * 16f) / 2f, horizonY - spritePixel * 14f),
                spritePixel
            )
            val floatY = sin(animTick * 0.45f) * 8f
            drawPixelMatrix(
                PixelSprites.ANGEL_MEMORIAL,
                SpritePalette(Color(0xFF334237), Color(0xFFEBF5ED), Color(0xFFFFFFFF), Color(0xFFC5D6C7), Color(0xFFF5D061), Color(0xFFF5C43D), Color(0xFFED9E9E), Color(0xFFFFFFFF), Color(0xFF2A362C)),
                Offset((w - spritePixel * 12f) / 2f, h * 0.14f + floatY),
                spritePixel * 0.75f,
                tintAlpha = 0.88f
            )
            return@Canvas
        }

        // 9. Poops on floor
        val poopPx = (minOf(w, h) * 0.12f) / 8f
        val poopSlots = listOf(0.11f, 0.83f, 0.24f, 0.70f)
        for (i in 0 until poopCount.coerceAtMost(4)) {
            val pxPos = w * poopSlots[i]
            val wobble = if ((animTick + i) % 2 == 0) 0f else -2f
            drawPixelMatrix(PixelSprites.POOP_SPRITE, DefaultPropPalette, Offset(pxPos, horizonY - poopPx * 6.5f + wobble), poopPx)
        }

        // 10. Pet Sprite with expressive animations & CLASSIC TAMAGOTCHI SICK STATE!
        val frameSet = PixelSprites.getFrameSet(species)
        val spriteMatrix = if (animTick % 2 == 0) frameSet.frame0 else frameSet.frame1
        val isBlinking = !isSleeping && !isSick && (animTick % 9 == 4)
        val sickPulse = isSick || mood == PetMood.CRITICAL

        val baseBounceY = when {
            isSleeping -> sin(animTick * 0.35f) * 2f
            mood == PetMood.PLAYING || mood == PetMood.HAPPY -> -abs(sin(animTick * 0.9f)) * 18f
            sickPulse -> 4f + sin(animTick * 2.5f) * 2f
            mood == PetMood.EATING -> -abs(sin(animTick * 1.4f)) * 8f
            else -> if (animTick % 2 == 0) 0f else -5f
        }
        val horizontalShake = if (sickPulse) {
            if (animTick % 2 == 0) -4f else 4f
        } else 0f

        val petCenterX = w * 0.5f + petOffsetFraction * (w * 0.20f) + horizontalShake
        val petTopY = horizonY - spritePixel * 14.2f + baseBounceY

        val shadowScale = (1f + baseBounceY / 60f).coerceIn(0.65f, 1.05f)
        val shadowW = spritePixel * 10.5f * shadowScale
        drawOval(fgInk.copy(alpha = 0.22f), Offset(petCenterX - shadowW / 2f, horizonY - 4f), Size(shadowW, 10f))

        drawPixelMatrix(
            matrix = spriteMatrix,
            palette = frameSet.palette,
            topLeft = Offset(petCenterX - spritePixel * 8f, petTopY),
            pixelSize = spritePixel,
            flipX = !facingRight,
            tintAlpha = if (evolutionFlash > 0.4f) 0.4f else 1f,
            isBlinking = isBlinking || isSleeping,
            isSickStyle = sickPulse
        )

        // 11. Classic Tamagotchi Sick / Alert Visuals (blinking skull + thermometer + sweat + warning brackets!)
        if (sickPulse && !isSleeping) {
            val skullPx = (minOf(w, h) * 0.145f) / 8f
            val pulseY = sin(animTick * 1.4f) * 5f
            if (animTick % 4 != 3) {
                drawPixelMatrix(
                    PixelSprites.SKULL_SPRITE,
                    DefaultPropPalette,
                    Offset(petCenterX + spritePixel * 6.0f, petTopY - 4f + pulseY),
                    skullPx
                )
            }
            // Classic pixel thermometer on the left side
            drawPixelMatrix(
                PixelSprites.THERMOMETER_SPRITE,
                DefaultPropPalette,
                Offset(petCenterX - spritePixel * 9.5f, petTopY + 10f - pulseY * 0.5f),
                skullPx * 0.9f
            )
            // Sweating pixel drop
            val sweatY = petTopY + 14f + (animTick % 3) * 6f
            drawRect(Color(0xFF66C7F4), Offset(petCenterX - spritePixel * 4.5f, sweatY), Size(6f, 8f))
            // Subtle pulsing red attention corner brackets inside LCD
            val bracketAlpha = if (animTick % 2 == 0) 0.72f else 0.22f
            val bc = Color(0xFFD94343).copy(alpha = bracketAlpha)
            val bl = 18f
            val bt = 4f
            drawRect(bc, Offset(6f, 6f), Size(bl, bt)); drawRect(bc, Offset(6f, 6f), Size(bt, bl))
            drawRect(bc, Offset(w - 6f - bl, 6f), Size(bl, bt)); drawRect(bc, Offset(w - 6f - bt, 6f), Size(bt, bl))
            drawRect(bc, Offset(6f, h - 6f - bt), Size(bl, bt)); drawRect(bc, Offset(6f, h - 6f - bl), Size(bt, bl))
            drawRect(bc, Offset(w - 6f - bl, h - 6f - bt), Size(bl, bt)); drawRect(bc, Offset(w - 6f - bt, h - 6f - bl), Size(bt, bl))
        } else if (isSleeping) {
            val zOff = (animTick % 4) * 7f
            drawPixelZ(Offset(petCenterX + spritePixel * 6.5f, petTopY + 12f - zOff), LcdNightInk, 4f)
            drawPixelZ(Offset(petCenterX + spritePixel * 9.0f, petTopY - 6f - zOff * 0.8f), LcdNightInk.copy(alpha = 0.7f), 5.5f)
        } else if (mood == PetMood.PLAYING || mood == PetMood.HAPPY) {
            if (animTick % 3 != 1) {
                val hPx = (minOf(w, h) * 0.11f) / 8f
                val rise = (animTick % 3) * 8f
                drawPixelMatrix(
                    PixelSprites.HEART_SPRITE, DefaultPropPalette,
                    Offset(petCenterX + spritePixel * 5.8f, petTopY - 8f - rise),
                    hPx
                )
            }
        } else if (mood == PetMood.HEALING) {
            val mPx = (minOf(w, h) * 0.13f) / 8f
            drawPixelMatrix(
                PixelSprites.MEDICINE_SPRITE, DefaultPropPalette,
                Offset(petCenterX - spritePixel * 10f, petTopY - 6f),
                mPx
            )
        }

        // 12. Eating Food Animation
        if (activeFood != null && eatingStep < 3) {
            val foodMatrix = PixelSprites.foodSprite(activeFood)
            val fPx = (minOf(w, h) * 0.18f) / 8f
            val biteScale = when (eatingStep) { 0 -> 1.0f; 1 -> 0.82f; else -> 0.62f }
            val drawPx = fPx * biteScale
            val fx = petCenterX - spritePixel * 10.5f + eatingStep * 10f
            val fy = horizonY - drawPx * 8f - sin(eatingStep * 1.4f) * 14f
            drawPixelMatrix(foodMatrix, DefaultPropPalette, Offset(fx, fy), drawPx)
        }

        // 13. Cleaning soap bubbles
        if (cleaningProgress > 0f) {
            val waveX = w * cleaningProgress
            drawRect(Color(0x99E0F7FF), Offset(waveX - 28f, 0f), Size(56f, h))
            for (b in 0..5) {
                val by = h * (0.18f + b * 0.13f)
                val bx = waveX + sin(cleaningProgress * 12f + b) * 20f
                drawCircle(Color.White.copy(alpha = 0.85f), 7f + (b % 3) * 4f, Offset(bx, by))
            }
        }

        // 14. Evolution flash burst
        if (evolutionFlash > 0f) {
            drawRect(Color.White.copy(alpha = evolutionFlash * 0.85f), size = size)
            val cx = w / 2f
            val cy = h * 0.48f
            for (i in 0 until 8) {
                val angle = (i * 45.0) * Math.PI / 180.0
                val dist = (1f - evolutionFlash) * w * 0.42f + 16f
                drawRect(
                    Color(0xFFF7CA44).copy(alpha = evolutionFlash),
                    Offset(cx + (cos(angle) * dist).toFloat() - 6f, cy + (sin(angle) * dist).toFloat() - 6f),
                    Size(12f, 12f)
                )
            }
        }
    }
}

private fun DrawScope.drawPixelCloud(topLeft: Offset, color: Color) {
    drawRect(color, topLeft, Size(28f, 10f))
    drawRect(color, Offset(topLeft.x + 8f, topLeft.y - 7f), Size(14f, 8f))
    drawRect(color, Offset(topLeft.x + 22f, topLeft.y + 3f), Size(12f, 7f))
}

private fun DrawScope.drawPixelZ(topLeft: Offset, color: Color, u: Float) {
    drawRect(color, topLeft, Size(u * 3f, u))
    drawRect(color, Offset(topLeft.x + u * 2f, topLeft.y + u), Size(u, u))
    drawRect(color, Offset(topLeft.x + u, topLeft.y + u * 2f), Size(u, u))
    drawRect(color, Offset(topLeft.x, topLeft.y + u * 3f), Size(u * 3f, u))
}
