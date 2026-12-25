package com.example.ui.pixel

import androidx.compose.ui.graphics.Color
import com.example.model.FoodItem
import com.example.model.FurnitureItem
import com.example.model.PetSpecies

/**
 * Handcrafted 16x16 retro pixel art sprite matrices.
 * Legend:
 * '.' = transparent
 * 'K' = dark outline
 * 'B' = primary body
 * 'L' = highlight / light body
 * 'D' = shadow / secondary body
 * 'A' = accent (wings, leaves, crown, spikes, ears)
 * 'G' = secondary accent (gold, crescent, sprout tip, scarf)
 * 'C' = rosy cheek / mouth interior
 * 'W' = white / eye glint / belly
 * 'E' = eye pixel (dynamically swapped for blink / X-sick / happy / sleep!)
 */
data class SpritePalette(
    val outline: Color,
    val body: Color,
    val light: Color,
    val dark: Color,
    val accent: Color,
    val gold: Color,
    val cheek: Color,
    val white: Color,
    val eye: Color
)

data class SpriteFrameSet(
    val frame0: List<String>,
    val frame1: List<String>,
    val palette: SpritePalette
)

object PixelSprites {

    private val inkOutline = Color(0xFF1E2A20)

    private val EGG_F0 = listOf(
        "................",
        "......KKKK......",
        "....KKWWWWKK....",
        "...KWLLLLLLWK...",
        "..KWLLAAALLLWK..",
        "..KWLLAAALLLWK..",
        ".KWWWLLLLLLWWWK.",
        ".KWWWWWWWWAAWWK.",
        ".KWWBBWWWWAAWWK.",
        ".KWWBBWWWWWWWWK.",
        ".KWDDDDDDDDDDWK.",
        "..KWDDDDDDDDWK..",
        "..KWWDDDDDDWWK..",
        "...KKWWWWWWKK...",
        ".....KKKKKK.....",
        "................"
    )

    private val EGG_F1 = listOf(
        "................",
        "......KKKK......",
        "....KKWWWWKK....",
        "...KWLLLLLLWK...",
        "..KWLLAAALLLWK..",
        "..KWLLAAALLLWK..",
        ".KWWWLLLLLLWWWK.",
        ".KWWKWWWWKAAWWK.",
        ".KWWBKWWKAAWWWK.",
        ".KWWBBWWKWWWWWK.",
        ".KWDDDDKDDDDDWK.",
        "..KWDDDDDDDDWK..",
        "..KWWDDDDDDWWK..",
        "...KKWWWWWWKK...",
        ".....KKKKKK.....",
        "................"
    )

    private val PIPO_F0 = listOf(
        "................",
        ".......AA.......",
        "......AGGA......",
        ".......AA.......",
        ".....KKKKKK.....",
        "...KKBBBBBBKK...",
        "..KBBLBBBBLLBK..",
        ".KBBBBBBBBBBBBK.",
        ".KBBEEBBBBEEBBK.",
        ".KBBCBBBBBBCBBK.",
        ".KBBBBKKKKBBBBK.",
        ".KBBBDDDDDDBBBK.",
        "..KKDDDDDDDDKK..",
        "...KDDKKKKDDK...",
        "...KKK....KKK...",
        "................"
    )

    private val PIPO_F1 = listOf(
        "................",
        "........AA......",
        ".......AGGA.....",
        ".......AA.......",
        "................",
        ".....KKKKKK.....",
        "...KKBBBBBBKK...",
        "..KBBLBBBBLLBK..",
        ".KBBBBBBBBBBBBK.",
        ".KBBEEBBBBEEBBK.",
        ".KBBCBBBBBBCBBK.",
        ".KBBBBKKKKBBBBK.",
        ".KBBBDDDDDDBBBK.",
        "..KKDDDDDDDDKK..",
        "..KKK.KKKK.KKK..",
        "................"
    )

    private val SOLI_F0 = listOf(
        ".....K....K.....",
        "....KAK..KAK....",
        "...KAGAKKAGAK...",
        "....KKKAAKKK....",
        "....KBBBBBBK....",
        "..KKBBLBBLBBKK..",
        ".KBBBBBBBBBBBBK.",
        ".KBBEWBBBBWEBBK.",
        ".KBBEEBBBBEEBBK.",
        ".KBBCBBKKBBCBBK.",
        ".KBBWWWWWWWWBBK.",
        "..KDDWWWWWWDDK..",
        "..KDDDDDDDDDDK..",
        "...KDDKKKKDDK...",
        "...KKK....KKK...",
        "................"
    )

    private val SOLI_F1 = listOf(
        "....K......K....",
        "...KAK....KAK...",
        "..KAGAK..KAGAK..",
        "...KKKKAAKKKK...",
        "................",
        "....KBBBBBBK....",
        "..KKBBLBBLBBKK..",
        ".KBBBBBBBBBBBBK.",
        ".KBBEWBBBBWEBBK.",
        ".KBBEEBBBBEEBBK.",
        ".KBBCBBKKBBCBBK.",
        ".KBBWWWWWWWWBBK.",
        "..KDDWWWWWWDDK..",
        "..KKDDDDDDDDKK..",
        "..KKK.KKKK.KKK..",
        "................"
    )

    private val MOCHI_F0 = listOf(
        "...KKK....KKK...",
        "..KAAK....KAAK..",
        "..KACAK..KACAK..",
        "..KLLLK..KLLLK..",
        "...KKBBBBBBKK...",
        "..KBBLBBBBLLBK..",
        ".KBBBBBBBBBBBBK.",
        ".KBBEEBBBBEEBBK.",
        ".KBBCBBKKBBCBBK.",
        ".KBBWWWWWWWWBBK.",
        ".KBBWWWWWWWWBBK.",
        "..KDDWWWWWWDDK..",
        "..KDDDDDDDDDDK..",
        "...KDDKKKKDDK...",
        "...KKK....KKK...",
        "................"
    )

    private val MOCHI_F1 = listOf(
        "..KKK......KKK..",
        ".KACAK....KACAK.",
        "..KLLK....KLLK..",
        "...KKKK..KKKK...",
        "...KKBBBBBBKK...",
        "..KBBLBBBBLLBK..",
        ".KBBBBBBBBBBBBK.",
        ".KBBEEBBBBEEBBK.",
        ".KBBCBBKKBBCBBK.",
        ".KBBWWWWWWWWBBK.",
        ".KBBWWWWWWWWBBK.",
        "..KDDWWWWWWDDK..",
        "..KKDDDDDDDDKK..",
        "...KKK.KK.KKK...",
        "................",
        "................"
    )

    private val NUBI_F0 = listOf(
        "................",
        "....KKKKKKK.....",
        "..KKLLLLLLLKK...",
        ".KLLBBBBBBBLLK..",
        "KLLBBBBBBBBBLLK.",
        "KBBBBBBBBBBBBBK.",
        "KBBEWBBBBWEEBBK.",
        "KBBEEBBBBEEBBBK.",
        "KBBCBBBBBBBCBBK.",
        "KBBBBWWKKWWBBBK.",
        ".KBBDDDDDDDDBK..",
        "..KDDDDDDDDDK...",
        "..KKDDKKKKDDK...",
        "...KKK....KKK...",
        "................",
        "................"
    )

    private val NUBI_F1 = listOf(
        "................",
        "................",
        "....KKKKKKK.....",
        "..KKLLLLLLLKK...",
        ".KLLBBBBBBBLLK..",
        "KLLBBBBBBBBBLLK.",
        "KBBBBBBBBBBBBBK.",
        "KBBEWBBBBWEEBBK.",
        "KBBEEBBBBEEBBBK.",
        "KBBCBBBBBBBCBBK.",
        "KBBBBWWKKWWBBBK.",
        ".KBBDDDDDDDDBK..",
        "..KDDDDDDDDDK...",
        "..KKK.KKKK.KKK..",
        "................",
        "................"
    )

    private val AURELIO_F0 = listOf(
        "..K...K..K...K..",
        ".KGK.KAKKAK.KGK.",
        ".KGGKGGGGGGKGGK.",
        "..KKKBBBBBBKKK..",
        ".KKABBLBBLBBAKK.",
        "KAAABBBBBBBBAAAK",
        "KAAKBEWBBWEBKAAK",
        ".KKKBEEBBEEBKKK.",
        "..KKBCBBBBBCBK..",
        "..KDBWWKKWWBDK..",
        "..KDDWWWWWWDDK..",
        ".KKDDWWWWWWDDKK.",
        ".KDDKDDDDDDKDDK.",
        "..KKKDDKKDDKKK..",
        "...KKK....KKK...",
        "................"
    )

    private val AURELIO_F1 = listOf(
        "......K..K......",
        ".K...KAKKAK...K.",
        "KGK.KGGGGGGK.KGK",
        ".KKKKBBBBBBKKKK.",
        "KAAABBLBBLBBAAAK",
        "KAAKBBBBBBBBKAAK",
        ".KKKBEWBBWEBKKK.",
        "..KKBEEBBEEBKK..",
        "..KKBCBBBBBCBK..",
        "..KDBWWKKWWBDK..",
        "..KDDWWWWWWDDK..",
        "..KDDWWWWWWDDK..",
        "..KDDKDDDDKDDK..",
        "..KK.KDDDDK.KK..",
        "...KKK....KKK...",
        "................"
    )

    private val ASTRO_F0 = listOf(
        "....KKKKKKKK....",
        "..KKWWWWWWWWKK..",
        ".KWLLGGGGGGLLWK.",
        ".KWKBBBBBBBBKWK.",
        ".KWKBEWBBWEBKWK.",
        ".KWKBEEBBEEBKWK.",
        ".KWKBCBBBBBCKWK.",
        ".KWKBBKKKKBBKWK.",
        "..KKWWWWWWWWKK..",
        "..KAAAAAAAAAAK..",
        ".KAGAAWWWWAAAGK.",
        ".KDDKWWWWWWKDDK.",
        "..KKKDDDDDDKKK..",
        "...KDDKKKKDDK...",
        "...KKK....KKK...",
        "................"
    )

    private val ASTRO_F1 = listOf(
        "....KKKKKKKK....",
        "..KKWWWWWWWWKK..",
        ".KWLLGGGGGGLLWK.",
        ".KWKBBBBBBBBKWK.",
        ".KWKBEWBBWEBKWK.",
        ".KWKBEEBBEEBKWK.",
        ".KWKBCBBBBBCKWK.",
        ".KWKBBKKKKBBKWK.",
        "..KKWWWWWWWWKK..",
        ".KAGAAAAAAAAAGK.",
        "..KAAAWWWWAAAK..",
        "..KDDWWWWWWDDK..",
        "..KKDDDDDDDDKK..",
        "..KKK.KKKK.KKK..",
        "................",
        "................"
    )

    private val KITSU_F0 = listOf(
        "..KKK......KKK..",
        ".KAAK..KK..KAAK.",
        ".KAGK.KBBK.KGAK.",
        "..KKBBBBBBBBKK..",
        "..KBBLBBBBLLBK..",
        ".KBBEWBBBBWEBBK.",
        ".KBBEEBBBBEEBBK.",
        ".KBBCBBKKBBCBBK.",
        "KGGKBBBBBBBBKGGK",
        "KGGKDDWWWWDDKGGK",
        ".KKKDDWWWWDDKKK.",
        "..KDDDDDDDDDDK..",
        "..KKDDKKKKDDKK..",
        "...KKK....KKK...",
        "................",
        "................"
    )

    private val KITSU_F1 = listOf(
        "..KKK......KKK..",
        ".KAGK..KK..KGAK.",
        ".KAAK.KBBK.KAAK.",
        "..KKBBBBBBBBKK..",
        "..KBBLBBBBLLBK..",
        ".KBBEWBBBBWEBBK.",
        ".KBBEEBBBBEEBBK.",
        ".KBBCBBKKBBCBBK.",
        ".KKKBBBBBBBBKKK.",
        "KGGKDDWWWWDDKGGK",
        "KGGKDDWWWWDDKGGK",
        "..KDDDDDDDDDDK..",
        "..KKK.KKKK.KKK..",
        "................",
        "................",
        "................"
    )

    private val BAMBU_F0 = listOf(
        "...KKK....KKK...",
        "..KLLLK..KLLLK..",
        "..KLLBK..KBLLK..",
        "...KKBBBBBBKK...",
        "..KBBBBBBBBBBK..",
        ".KBBEWBBBBWEBBK.",
        ".KBBEEBBBBEEBBK.",
        ".KBBCBBKKBBCBBK.",
        ".KAAAAAAAAAAAAK.",
        ".KAGAAWWWWAAAGK.",
        "..KBBWWWWWWBBK..",
        "..KDDWWWWWWDDK..",
        ".KDDKDDDDDDKDDK.",
        ".KKK.KDDDDK.KKK.",
        ".....KK..KK.....",
        "................"
    )

    private val BAMBU_F1 = listOf(
        "...KKK....KKK...",
        "..KLLLK..KLLLK..",
        "..KLLBK..KBLLK..",
        "...KKBBBBBBKK...",
        "..KBBBBBBBBBBK..",
        ".KBBEWBBBBWEBBK.",
        ".KBBEEBBBBEEBBK.",
        ".KBBCBBKKBBCBBK.",
        ".KAGAAAAAAAAAGK.",
        ".KAAAAWWWWAAAAK.",
        "..KBBWWWWWWBBK..",
        ".KDDKWWWWWWKDDK.",
        ".KKKDDDDDDDDKKK.",
        "...KKK.KK.KKK...",
        "................",
        "................"
    )

    private val PINGU_F0 = listOf(
        "................",
        ".....KKKKKK.....",
        "...KKBBBBBBKK...",
        "..KBBLBBBBLLBK..",
        ".KBBBBBBBBBBBBK.",
        ".KBBEEBBBBEEBBK.",
        ".KBBBWGGGGWBBBK.",
        ".KBBBBGGGGBBBBK.",
        ".KAAAAAAAAAAAAK.",
        "KDDKWWGAAAWWKDDK",
        "KDDKWWWWWWWWKDDK",
        ".KKKWWWWWWWWKKK.",
        "..KDDDDDDDDDDK..",
        "...KGGK..KGGK...",
        "...KKK....KKK...",
        "................"
    )

    private val PINGU_F1 = listOf(
        "................",
        ".....KKKKKK.....",
        "...KKBBBBBBKK...",
        "..KBBLBBBBLLBK..",
        ".KBBBBBBBBBBBBK.",
        ".KBBEEBBBBEEBBK.",
        ".KBBBWGGGGWBBBK.",
        ".KBBBBGGGGBBBBK.",
        ".KAAAAAAAAAAAAK.",
        ".KKKWWAAAGWWKKK.",
        "KDDKWWWWWWWWKDDK",
        ".KKKWWWWWWWWKKK.",
        "..KDDDDDDDDDDK..",
        "..KKGK.KK.KGKK..",
        "................",
        "................"
    )

    private val NOCTULO_F0 = listOf(
        "..KK......KK....",
        ".KBBK.KK.KBBK...",
        ".KBBKKGGKKBBK...",
        "..KBBBBBBBBK....",
        ".KBBGGBBGGBBK...",
        ".KBBEWBBWEBBK...",
        ".KBBEEBBEEBBK...",
        ".KBBBGGGGGGPK...",
        "KAAKBWWWWBKAAK..",
        "KAAKWWBBWWKAAK..",
        ".KKKWWBBWWKKK...",
        "..KDDWWWWDDK....",
        "..KDDDDDDDDK....",
        "...KGK..KGK.....",
        "...KKK..KKK.....",
        "................"
    ).map { it.replace('P', 'G') }

    private val NOCTULO_F1 = listOf(
        "..KK......KK....",
        ".KBBK.KK.KBBK...",
        ".KBBKKGGKKBBK...",
        "..KBBBBBBBBK....",
        ".KBBGGBBGGBBK...",
        ".KBBEWBBWEBBK...",
        ".KBBEEBBEEBBK...",
        ".KBBBGGGGGGPK...",
        ".KKKBWWWWBKKK...",
        "KAAKWWBBWWKAAK..",
        "KAAKWWBBWWKAAK..",
        ".KKKDDWWDDKKK...",
        "..KDDDDDDDDK....",
        "...KGK..KGK.....",
        "...KKK..KKK.....",
        "................"
    ).map { it.replace('P', 'G') }

    private val CHISPA_F0 = listOf(
        ".....K.K.K......",
        "....KAKAKAK.....",
        "...KAAAAAAAK....",
        "...KBBBBBBBBK...",
        "..KBBLBBBBBBK...",
        "..KBBBBBBBBBBK..",
        ".KBBEEBBBBEEBBK.",
        ".KBBEWBBBBWEBBK.",
        ".KBBBBKKKKBBBBK.",
        "..KBBWKWKWKBBK..",
        "..KDDWWWWWWDDK..",
        ".KKDDDDDDDDDDKK.",
        ".KDDKDDDDDDKDDK.",
        "..KK.KDDDDK.KK..",
        "...KKK....KKK...",
        "................"
    )

    private val CHISPA_F1 = listOf(
        "......K.K.K.....",
        ".....KAKAKAK....",
        "....KAAAAAAAK...",
        "...KBBBBBBBBK...",
        "..KBBLBBBBBBK...",
        "..KBBBBBBBBBBK..",
        ".KBBEEBBBBEEBBK.",
        ".KBBEWBBBBWEBBK.",
        ".KBBBBKKKKBBBBK.",
        "..KBBWKWKWKBBK..",
        "..KDDWWWWWWDDK..",
        "..KDDDDDDDDDDK..",
        ".KDDKDDDDDDKDDK.",
        ".KKK.KDDDDK.KKK.",
        ".....KK..KK.....",
        "................"
    )

    private val SABIO_F0 = listOf(
        "...K..K..K..K...",
        "...KGKGKKGKGK...",
        "...KGGGGGGGGK...",
        "...KGGAGGGGGK...",
        "...KKBBBBBBKK...",
        "..KBBLBBBBLLBK..",
        ".KBBBBBBBBBBBBK.",
        ".KBBEWBBBBWEBBK.",
        ".KBBCBBKKBBCBBK.",
        ".KBBWWWWWWWWBBK.",
        ".KWWWWWWWWWWWWK.",
        "..KWWWWWWWWWWK..",
        "..KAAWWWWWWAAK..",
        "...KKDDDDDDKK...",
        "...KKK....KKK...",
        "................"
    )

    private val SABIO_F1 = listOf(
        "...K..K..K..K...",
        "...KGKGKKGKGK...",
        "...KGGGGGGGGK...",
        "...KGGAAGGAGK...",
        "...KKBBBBBBKK...",
        "..KBBLBBBBLLBK..",
        ".KBBBBBBBBBBBBK.",
        ".KBBEWBBBBWEBBK.",
        ".KBBCBBKKBBCBBK.",
        ".KBBWWWWWWWWBBK.",
        ".KWWWWWWWWWWWWK.",
        "..KWWWWWWWWWWK..",
        ".KAAAWWWWWWAAAK.",
        "...KKDDDDDDKK...",
        "..KKK.KKKK.KKK..",
        "................"
    )

    val ANGEL_MEMORIAL = listOf(
        ".....GGGGGG.....",
        "....G......G....",
        ".....GGGGGG.....",
        "................",
        ".KK..KKKKKK..KK.",
        "KWWKKBBBBBBKKWWK",
        "KWWKBBBBBBBBKWWK",
        ".KKKBBEEBEEBKKK.",
        "...KBBBBBBBBK...",
        "...KBWWWWWWBK...",
        "....KWWWWWWK....",
        "....KWWWWWWK....",
        ".....KWWWWK.....",
        "......KKKK......",
        "................",
        "................"
    )

    val POOP_SPRITE = listOf(
        "........",
        "...KK...",
        "..KDDK..",
        ".KBBBBK.",
        "KBLBBBBK",
        "KBBBBBBK",
        ".KKKKKK.",
        "........"
    )

    // FOODS (8!)
    val ONIGIRI_SPRITE = listOf(
        "........",
        "...KK...",
        "..KWWK..",
        ".KWWWWK.",
        "KWWKKWWK",
        "KWKKKKWK",
        "KKKKKKKK",
        "........"
    )

    val APPLE_SPRITE = listOf(
        "....KK..",
        "...KAK..",
        ".KKGGKK.",
        "KCCLLCCK",
        "KCCCCCCK",
        "KCCDDCCK",
        ".KDDDDK.",
        "..KKKK.."
    )

    val RAMEN_SPRITE = listOf(
        ".G.G.G..",
        "..KGGK..",
        "KGGGGGGK",
        "KBBBBBBK",
        "KCCCCCCK",
        ".KCCCCK.",
        "..KKKK..",
        "........"
    )

    val SUSHI_SPRITE = listOf(
        "........",
        ".KKKKKK.",
        "KCCLLCCK",
        "KCCCCCCK",
        "KWWWWWWK",
        "KWWKKWWK",
        ".KKKKKK.",
        "........"
    )

    val TACO_SPRITE = listOf(
        "........",
        "..KKKK..",
        ".KAGCAK.",
        "KGGLLGGK",
        "KGGGGGGK",
        "KLLDDLLK",
        ".KKKKKK.",
        "........"
    )

    val STRAWBERRY_SPRITE = listOf(
        "..KAAK..",
        ".KAAAAC.",
        "KCCGGCCK",
        "KCCCCCCK",
        "KCGCCCGK",
        ".KCCCCK.",
        "..KCCK..",
        "...KK..."
    )

    val MATCHA_SPRITE = listOf(
        "..KKKK..",
        ".KAAAAK.",
        "KAAWWAAK",
        "KAAAAAAK",
        ".KLLLLK.",
        ".KLLDDK.",
        "..KDDK..",
        "...KK..."
    )

    val CAKE_SPRITE = listOf(
        "...KK...",
        "..KCCK..",
        ".KWWWWK.",
        "KWWWWWWK",
        "KGGGGGGK",
        "KCCCCCCK",
        "KKKKKKKK",
        "........"
    )

    // FURNITURE (6 crisp 10x10 pixel art sprites!)
    val PLANT_SPRITE = listOf(
        "..K..KK...",
        ".KAKKAAK..",
        "KAAKKAAAK.",
        ".KKKAKKK..",
        "...KAK....",
        "..KKKKK...",
        ".KCCCCCK..",
        ".KCCDCCK..",
        "..KDDDK...",
        "..KKKKK..."
    )

    val CUSHION_SPRITE = listOf(
        "..........",
        "..........",
        "..........",
        "..KKKKKK..",
        ".KCCLLCCK.",
        "KCCWWWWCCK",
        "KCCCCCCDDK",
        "KDDDDDDDDK",
        ".KKKKKKKK.",
        ".........."
    )

    val LAMP_SPRITE = listOf(
        "...KKKK...",
        "..KGGGGK..",
        ".KGGLLGGK.",
        "KGGGGGGGGK",
        ".KKKKKKKK.",
        "....KK....",
        "....KK....",
        "...KDDK...",
        "..KDDDDK..",
        "..KKKKKK.."
    )

    val BOOKSHELF_SPRITE = listOf(
        ".KKKKKKKK.",
        "KCCAGGBBAK",
        "KCCAGGBBAK",
        "KKKKKKKKKK",
        "KGGCCAAWWK",
        "KGGCCAAWWK",
        "KKKKKKKKKK",
        "KDDAAWWCCK",
        "KDDDDDDDDK",
        "KKKKKKKKKK"
    )

    val ARCADE_SPRITE = listOf(
        "..KKKKKK..",
        ".KCCCCCCK.",
        ".KGGGGGGK.",
        ".KWWGGWWK.",
        ".KWWGGWWK.",
        ".KKKKKKKK.",
        "KDDGKKADDK",
        "KDDDDDDDDK",
        "KDDDDDDDDK",
        ".KKKKKKKK."
    )

    val AQUARIUM_SPRITE = listOf(
        ".KKKKKKKK.",
        "KWWWWWWWWK",
        "KWWGGGGWWK",
        "KWWGAAAWWK",
        "KWWGGGGWWK",
        "KWWLLWWLLK",
        "KWWLLWWLLK",
        "KDDDDDDDDK",
        ".KKKKKKKK.",
        ".........."
    )

    // UI & STATUS PROPS
    val HEART_SPRITE = listOf(
        "........",
        ".KK..KK.",
        "KCCKKCCK",
        "KCCCCCCK",
        ".KCCCCK.",
        "..KCCK..",
        "...KK...",
        "........"
    )

    val STAR_SPRITE = listOf(
        "...KK...",
        "...GG...",
        ".KKGGKK.",
        "KGGGGGGK",
        ".KGGGGK.",
        ".KG..GK.",
        ".K....K.",
        "........"
    )

    val COIN_SPRITE = listOf(
        "..KKKK..",
        ".KGGGGK.",
        "KGLLGGGK",
        "KGLGGDDK",
        "KGLLGDDK",
        "KGGDDDGK",
        ".KGGGGK.",
        "..KKKK.."
    )

    val BOLT_SPRITE = listOf(
        "...KKK..",
        "..KGGK..",
        ".KGGGK..",
        "KGGGGGGK",
        "..KGGGK.",
        "..KGGK..",
        ".KGGK...",
        ".KKK...."
    )

    val ROCK_SPRITE = listOf(
        "........",
        "..KKKK..",
        ".KDDDDK.",
        "KDBBBDDK",
        "KDDDDDDK",
        ".KKKKKK.",
        "........",
        "........"
    )

    val MEDICINE_SPRITE = listOf(
        "........",
        "..KKKK..",
        ".KWWWWK.",
        "KWKCCKWK",
        "KWCCCCWK",
        "KWKCCKWK",
        ".KWWWWK.",
        "..KKKK.."
    )

    val SKULL_SPRITE = listOf(
        "..KKKK..",
        ".KWWWWK.",
        "KWKWWKWK",
        "KWWWWWWK",
        ".KWWWWK.",
        ".KWKWKK.",
        "..KKKK..",
        "........"
    )

    val THERMOMETER_SPRITE = listOf(
        "...KK...",
        "..KWWK..",
        "..KWCK..",
        "..KWCK..",
        ".KWCCWK.",
        ".KCCCCK.",
        ".KCCCCK.",
        "..KKKK.."
    )

    val TOMBSTONE_SPRITE = listOf(
        "................",
        ".....KKKKKK.....",
        "...KKLLLLLLKK...",
        "..KLLBBBBBBLLK..",
        "..KBBWWKKWWBBK..",
        "..KBBWWKKWWBBK..",
        "..KBBBBWWBBBBK..",
        "..KBBBBBBBBBBK..",
        "..KDDDDDDDDDDK..",
        "..KDDDDDDDDDDK..",
        ".KKDDDDDDDDDDKK.",
        "KGGGGDDDDDDGGGGK",
        "KGGAAKDDDDKAAAGG",
        "KKKKKKKKKKKKKKKK",
        "................",
        "................"
    )

    fun getFrameSet(species: PetSpecies): SpriteFrameSet = when (species) {
        PetSpecies.EGG -> SpriteFrameSet(
            frame0 = EGG_F0,
            frame1 = EGG_F1,
            palette = SpritePalette(
                outline = inkOutline, body = Color(0xFF7FD1AE), light = Color(0xFFFFFCF2),
                dark = Color(0xFFE7DEC7), accent = Color(0xFFE76F51), gold = Color(0xFFF4B942),
                cheek = Color(0xFFED8E77), white = Color(0xFFF8F1DF), eye = inkOutline
            )
        )
        PetSpecies.PIPO -> SpriteFrameSet(
            frame0 = PIPO_F0,
            frame1 = PIPO_F1,
            palette = SpritePalette(
                outline = inkOutline, body = Color(0xFF76D9A6), light = Color(0xFFB3F2D0),
                dark = Color(0xFF4FB382), accent = Color(0xFF4EA85B), gold = Color(0xFFF7CE46),
                cheek = Color(0xFFF28268), white = Color(0xFFFDFBF4), eye = inkOutline
            )
        )
        PetSpecies.SOLI -> SpriteFrameSet(
            frame0 = SOLI_F0,
            frame1 = SOLI_F1,
            palette = SpritePalette(
                outline = inkOutline, body = Color(0xFF7AD68C), light = Color(0xFFBCEEB4),
                dark = Color(0xFF4AA861), accent = Color(0xFF3E8E4B), gold = Color(0xFFF7CA44),
                cheek = Color(0xFFF07B68), white = Color(0xFFFAF6E6), eye = inkOutline
            )
        )
        PetSpecies.MOCHI -> SpriteFrameSet(
            frame0 = MOCHI_F0,
            frame1 = MOCHI_F1,
            palette = SpritePalette(
                outline = Color(0xFF4A2835), body = Color(0xFFF5C4D4), light = Color(0xFFFCE2EB),
                dark = Color(0xFFDB96AE), accent = Color(0xFFE8789B), gold = Color(0xFFF7D164),
                cheek = Color(0xFFF07090), white = Color(0xFFFFF8FA), eye = Color(0xFF3A1D28)
            )
        )
        PetSpecies.NUBI -> SpriteFrameSet(
            frame0 = NUBI_F0,
            frame1 = NUBI_F1,
            palette = SpritePalette(
                outline = Color(0xFF28374A), body = Color(0xFF9ACCE8), light = Color(0xFFD6EEFA),
                dark = Color(0xFF6DA6CB), accent = Color(0xFFF4C44E), gold = Color(0xFFF7DC7A),
                cheek = Color(0xFFF295A8), white = Color(0xFFF9FCFF), eye = Color(0xFF1E2A38)
            )
        )
        PetSpecies.AURELIO -> SpriteFrameSet(
            frame0 = AURELIO_F0,
            frame1 = AURELIO_F1,
            palette = SpritePalette(
                outline = Color(0xFF3D2812), body = Color(0xFFF4BA42), light = Color(0xFFFDE089),
                dark = Color(0xFFD48B22), accent = Color(0xFFE76F51), gold = Color(0xFFFFE98A),
                cheek = Color(0xFFEA5B47), white = Color(0xFFFFF8E1), eye = Color(0xFF2B1A0B)
            )
        )
        PetSpecies.ASTRO -> SpriteFrameSet(
            frame0 = ASTRO_F0,
            frame1 = ASTRO_F1,
            palette = SpritePalette(
                outline = Color(0xFF232C3F), body = Color(0xFFECEFF4), light = Color(0xFFFFFFFF),
                dark = Color(0xFFBDC6D4), accent = Color(0xFF4F87D4), gold = Color(0xFFF5C947),
                cheek = Color(0xFFF28CA2), white = Color(0xFF8CD3FF), eye = Color(0xFF182233)
            )
        )
        PetSpecies.KITSU -> SpriteFrameSet(
            frame0 = KITSU_F0,
            frame1 = KITSU_F1,
            palette = SpritePalette(
                outline = Color(0xFF1E3236), body = Color(0xFF5DC4B8), light = Color(0xFFA2E6DC),
                dark = Color(0xFF39948A), accent = Color(0xFFE86E58), gold = Color(0xFFF7CE54),
                cheek = Color(0xFFF28A78), white = Color(0xFFFFF8EE), eye = Color(0xFF17272B)
            )
        )
        PetSpecies.BAMBU -> SpriteFrameSet(
            frame0 = BAMBU_F0,
            frame1 = BAMBU_F1,
            palette = SpritePalette(
                outline = Color(0xFF1A2F22), body = Color(0xFF56BD87), light = Color(0xFF9EE4BC),
                dark = Color(0xFF358A5E), accent = Color(0xFFE8634F), gold = Color(0xFFF7CE46),
                cheek = Color(0xFFF39382), white = Color(0xFFFAF5E4), eye = Color(0xFF16241B)
            )
        )
        PetSpecies.PINGU -> SpriteFrameSet(
            frame0 = PINGU_F0,
            frame1 = PINGU_F1,
            palette = SpritePalette(
                outline = Color(0xFF1B2B3D), body = Color(0xFF4F7FA8), light = Color(0xFF89B4D6),
                dark = Color(0xFF32597A), accent = Color(0xFFE8644F), gold = Color(0xFFF5C642),
                cheek = Color(0xFFF296A4), white = Color(0xFFFAFBFD), eye = Color(0xFF14212E)
            )
        )
        PetSpecies.NOCTULO -> SpriteFrameSet(
            frame0 = NOCTULO_F0,
            frame1 = NOCTULO_F1,
            palette = SpritePalette(
                outline = Color(0xFF1F1C36), body = Color(0xFF6B69B3), light = Color(0xFF9B98D9),
                dark = Color(0xFF474587), accent = Color(0xFF4E4B94), gold = Color(0xFFF7D560),
                cheek = Color(0xFFEB89A6), white = Color(0xFFF5F1FA), eye = Color(0xFF181529)
            )
        )
        PetSpecies.CHISPA -> SpriteFrameSet(
            frame0 = CHISPA_F0,
            frame1 = CHISPA_F1,
            palette = SpritePalette(
                outline = Color(0xFF381920), body = Color(0xFFE86C58), light = Color(0xFFF59D8D),
                dark = Color(0xFFB84535), accent = Color(0xFFF5BA3B), gold = Color(0xFFFFDE6B),
                cheek = Color(0xFFFF9885), white = Color(0xFFFDF5E8), eye = Color(0xFF281014)
            )
        )
        PetSpecies.SABIO -> SpriteFrameSet(
            frame0 = SABIO_F0,
            frame1 = SABIO_F1,
            palette = SpritePalette(
                outline = Color(0xFF2B2418), body = Color(0xFFE8D5B0), light = Color(0xFFF7ECD5),
                dark = Color(0xFFBFA678), accent = Color(0xFFD9534F), gold = Color(0xFFF5C43D),
                cheek = Color(0xFFEA8D7C), white = Color(0xFFFFFFFF), eye = Color(0xFF241D12)
            )
        )
    }

    fun foodSprite(food: FoodItem): List<String> = when (food) {
        FoodItem.ONIGIRI -> ONIGIRI_SPRITE
        FoodItem.APPLE -> APPLE_SPRITE
        FoodItem.RAMEN -> RAMEN_SPRITE
        FoodItem.SUSHI -> SUSHI_SPRITE
        FoodItem.TACO -> TACO_SPRITE
        FoodItem.STRAWBERRY -> STRAWBERRY_SPRITE
        FoodItem.MATCHA -> MATCHA_SPRITE
        FoodItem.CAKE -> CAKE_SPRITE
    }

    fun furnitureSprite(item: FurnitureItem): List<String> = when (item) {
        FurnitureItem.PLANT -> PLANT_SPRITE
        FurnitureItem.CUSHION -> CUSHION_SPRITE
        FurnitureItem.LAMP -> LAMP_SPRITE
        FurnitureItem.BOOKSHELF -> BOOKSHELF_SPRITE
        FurnitureItem.ARCADE -> ARCADE_SPRITE
        FurnitureItem.AQUARIUM -> AQUARIUM_SPRITE
    }
}
