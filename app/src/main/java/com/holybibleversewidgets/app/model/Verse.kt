package com.holybibleversewidgets.app.model

import androidx.annotation.DrawableRes
import com.holybibleversewidgets.app.R

enum class VerseTopic(val displayName: String) {
    PEACE("Peace"),
    STRENGTH("Strength"),
    HOPE("Hope"),
    FAITH("Faith"),
    GUIDANCE("Guidance"),
    COMFORT("Comfort"),
    GRATITUDE("Gratitude"),
    COURAGE("Courage")
}

data class Verse(
    val id: Int,
    val reference: String,
    val book: String,
    val text: String,
    val topic: VerseTopic
)

enum class TextSizeOption(val label: String, val verseFontSp: Float, val lineHeightSp: Float) {
    SMALL("Small", 17f, 26f),
    MEDIUM("Medium", 21f, 32f),
    LARGE("Large", 25f, 38f)
}

enum class WallpaperAspectRatio(
    val label: String,
    val shortLabel: String,
    val widthPx: Int,
    val heightPx: Int
) {
    PHONE_9_16("Phone (HD)", "Phone", 1080, 1920),
    SQUARE_1_1("Square (1:1)", "1:1", 1440, 1440),
    TABLET_16_10("Tablet (2K)", "Tablet", 2560, 1600),
    PC_16_9("PC (2K)", "PC 2K", 2560, 1440)
}

enum class WallpaperBackground(
    val label: String,
    @DrawableRes val drawableRes: Int?,
    val placeTextUpper: Boolean,
    @DrawableRes val wideDrawableRes: Int? = null
) {
    JESUS_SHEPHERD("Good Shepherd", R.drawable.wp_jesus_shepherd, true, R.drawable.wp_jesus_shepherd_wide),
    JESUS_LIGHT("Sacred Light", R.drawable.wp_jesus_light, true, R.drawable.wp_jesus_light_wide),
    ANCIENT_PAPYRUS("Ancient Papyrus", R.drawable.wp_ancient_papyrus, true),
    ANCIENT_JERUSALEM("Ancient Jerusalem", R.drawable.wp_ancient_jerusalem, true, R.drawable.wp_ancient_jerusalem_wide),
    ANCIENT_TEMPLE("Temple Pillars", R.drawable.wp_ancient_temple, true, R.drawable.wp_ancient_temple_wide),
    ANCIENT_JUDEA("Judean Cliffs", R.drawable.wp_ancient_judea, true),
    ANCIENT_LANTERN("Oil Lamp & Scrolls", R.drawable.wp_ancient_lantern, true),
    ANCIENT_COURTYARD("Stone Courtyard", R.drawable.wp_ancient_courtyard, true),
    SCENIC_SUNRISE("Golden Sunrise", R.drawable.wp_scenic_sunrise, false),
    SCENIC_WATERS("Still Waters Dawn", R.drawable.wp_scenic_waters, false),
    SCENIC_NIGHT("Starry Sanctuary", R.drawable.wp_scenic_night, true),
    ART_CEDARS("Golden Cedars", R.drawable.wp_art_cedars, true),
    ART_DESERT_STARS("Desert Stars", R.drawable.wp_art_desert_stars, true),
    ART_OLIVE_HILLS("Olive Hills", R.drawable.wp_art_olive_hills, true),
    ART_MOUNTAIN_LIGHT("Mountain Rays", R.drawable.wp_art_mountain_light, true),
    ART_VALLEY_STREAM("Valley Stream", R.drawable.wp_art_valley_stream, true),
    ART_OCEAN_DAWN("Ocean Dawn", R.drawable.wp_art_ocean_dawn, false),
    ART_AUTUMN_PATH("Autumn Path", R.drawable.wp_art_autumn_path, false),
    ART_WATERFALL_MIST("Emerald Falls", R.drawable.wp_art_waterfall_mist, true),
    ART_WHEAT_FIELD("Golden Harvest", R.drawable.wp_art_wheat_field, true),
    ART_SNOWY_SANCTUARY("Alpine Glow", R.drawable.wp_art_snowy_sanctuary, true),
    ART_STONE_ARCH("Sanctuary Arch", R.drawable.wp_art_stone_arch, true),
    ART_MEADOW_CLOUDS("Meadow Clouds", R.drawable.wp_art_meadow_clouds, true),
    THEME_GRADIENT("Theme Gradient", null, false)
}

enum class WallpaperPattern {
    DOUBLE_FRAME,
    BOTANICAL_ARC,
    SUNBURST_TOP,
    CORNER_FLOURISH,
    MINIMAL_RULE,
    ARCHED_SANCTUARY
}

data class ReadyMadeWallpaper(
    val id: Int,
    val title: String,
    val verseId: Int,
    val pattern: WallpaperPattern,
    val background: WallpaperBackground = WallpaperBackground.JESUS_SHEPHERD
)

enum class WidgetStyleCategory(val label: String) {
    ALL("All"),
    ANCIENT("Ancient Times"),
    SCENIC("Scenic"),
    CLASSIC("Classic")
}

enum class WidgetStyle(
    val id: String,
    val label: String,
    @DrawableRes val drawableRes: Int?,
    val category: WidgetStyleCategory
) {
    JESUS_SHEPHERD("jesus_shepherd", "Good Shepherd", R.drawable.wp_jesus_shepherd, WidgetStyleCategory.SCENIC),
    JESUS_LIGHT("jesus_light", "Sacred Light", R.drawable.wp_jesus_light, WidgetStyleCategory.SCENIC),
    ANCIENT_PAPYRUS("ancient_papyrus", "Ancient Papyrus", R.drawable.wp_ancient_papyrus, WidgetStyleCategory.ANCIENT),
    ANCIENT_JERUSALEM("ancient_jerusalem", "Ancient Jerusalem", R.drawable.wp_ancient_jerusalem, WidgetStyleCategory.ANCIENT),
    ANCIENT_TEMPLE("ancient_temple", "Temple Pillars", R.drawable.wp_ancient_temple, WidgetStyleCategory.ANCIENT),
    ANCIENT_JUDEA("ancient_judea", "Judean Cliffs", R.drawable.wp_ancient_judea, WidgetStyleCategory.ANCIENT),
    ANCIENT_LANTERN("ancient_lantern", "Oil Lamp & Scrolls", R.drawable.wp_ancient_lantern, WidgetStyleCategory.ANCIENT),
    ANCIENT_COURTYARD("ancient_courtyard", "Stone Courtyard", R.drawable.wp_ancient_courtyard, WidgetStyleCategory.ANCIENT),
    ART_STONE_ARCH("art_stone_arch", "Sanctuary Arch", R.drawable.wp_art_stone_arch, WidgetStyleCategory.ANCIENT),
    ROYAL_PARCHMENT("royal_parchment", "Royal Parchment", null, WidgetStyleCategory.ANCIENT),
    SCENIC_SUNRISE("scenic_sunrise", "Golden Sunrise", R.drawable.wp_scenic_sunrise, WidgetStyleCategory.SCENIC),
    SCENIC_WATERS("scenic_waters", "Still Waters Dawn", R.drawable.wp_scenic_waters, WidgetStyleCategory.SCENIC),
    SCENIC_NIGHT("scenic_night", "Starry Sanctuary", R.drawable.wp_scenic_night, WidgetStyleCategory.SCENIC),
    ART_CEDARS("art_cedars", "Golden Cedars", R.drawable.wp_art_cedars, WidgetStyleCategory.SCENIC),
    ART_DESERT_STARS("art_desert_stars", "Desert Stars", R.drawable.wp_art_desert_stars, WidgetStyleCategory.SCENIC),
    ART_OLIVE_HILLS("art_olive_hills", "Olive Hills", R.drawable.wp_art_olive_hills, WidgetStyleCategory.SCENIC),
    ART_MOUNTAIN_LIGHT("art_mountain_light", "Mountain Rays", R.drawable.wp_art_mountain_light, WidgetStyleCategory.SCENIC),
    ART_VALLEY_STREAM("art_valley_stream", "Valley Stream", R.drawable.wp_art_valley_stream, WidgetStyleCategory.SCENIC),
    ART_OCEAN_DAWN("art_ocean_dawn", "Ocean Dawn", R.drawable.wp_art_ocean_dawn, WidgetStyleCategory.SCENIC),
    ART_AUTUMN_PATH("art_autumn_path", "Autumn Path", R.drawable.wp_art_autumn_path, WidgetStyleCategory.SCENIC),
    ART_WATERFALL_MIST("art_waterfall_mist", "Emerald Falls", R.drawable.wp_art_waterfall_mist, WidgetStyleCategory.SCENIC),
    ART_WHEAT_FIELD("art_wheat_field", "Golden Harvest", R.drawable.wp_art_wheat_field, WidgetStyleCategory.SCENIC),
    ART_SNOWY_SANCTUARY("art_snowy_sanctuary", "Alpine Glow", R.drawable.wp_art_snowy_sanctuary, WidgetStyleCategory.SCENIC),
    ART_MEADOW_CLOUDS("art_meadow_clouds", "Meadow Clouds", R.drawable.wp_art_meadow_clouds, WidgetStyleCategory.SCENIC),
    GLASS_SANCTUARY("glass_sanctuary", "Glass Sanctuary", null, WidgetStyleCategory.CLASSIC),
    MINIMAL_EDITORIAL("minimal_editorial", "Minimal Editorial", null, WidgetStyleCategory.CLASSIC),
    SACRED_NIGHT_GOLD("sacred_night_gold", "Sacred Night Gold", null, WidgetStyleCategory.CLASSIC),
    CLASSIC_THEME("classic_theme", "Classic Theme", null, WidgetStyleCategory.CLASSIC);

    companion object {
        fun fromId(id: String?): WidgetStyle =
            entries.firstOrNull { it.id == id } ?: JESUS_SHEPHERD
    }
}

enum class VerseFontStyle(val id: String, val label: String) {
    CLASSIC_SERIF("serif", "Classic Serif"),
    POETIC_ITALIC("italic", "Poetic Italic"),
    MODERN_SANS("modern", "Modern Sans"),
    EDITORIAL_BOLD("bold", "Editorial Bold");

    companion object {
        fun fromId(id: String?): VerseFontStyle =
            entries.firstOrNull { it.id == id } ?: CLASSIC_SERIF
    }
}
