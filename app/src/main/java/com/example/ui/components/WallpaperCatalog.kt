package com.example.ui.components

import androidx.annotation.DrawableRes
import com.example.R
import com.example.data.model.AppWallpaper

@DrawableRes
fun AppWallpaper.resolveDrawableRes(): Int? = when (this) {
    AppWallpaper.DEFAULT -> null
    AppWallpaper.NATURE_ALPINE -> R.drawable.img_wp_nature_1798276229707
    AppWallpaper.SPACE_NEBULA -> R.drawable.img_wp_space_1798276229355
    AppWallpaper.BEACH_LAGOON -> R.drawable.img_wp_beach_1798276229958
    AppWallpaper.OCEAN_WAVES -> R.drawable.img_wp_ocean_1798276231514
    AppWallpaper.ANIME_INFINITE -> R.drawable.img_wp_anime_infinite_1798276230965
    AppWallpaper.ANIME_SHADOW -> R.drawable.img_wp_anime_shadow_1798276230583
}
