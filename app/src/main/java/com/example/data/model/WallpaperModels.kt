package com.example.data.model

enum class WallpaperCategory(val label: String) {
    ALL("All"),
    DEFAULT("Default"),
    NATURE("Nature"),
    OCEAN("Ocean"),
    SPACE("Space"),
    MOON("Moon"),
    BLACK_HOLE("Black Hole"),
    GALAXY("Galaxies"),
    MILKY_WAY("Milky Way"),
    BEACH("Beaches")
}

enum class WallpaperBaseArt {
    NONE,
    NATURE_ALPINE,
    NATURE_FOREST,
    NATURE_SAKURA,
    OCEAN_WAVES,
    OCEAN_BIOLUM,
    OCEAN_SUNSET,
    BEACH_LAGOON,
    BEACH_SUNSET,
    BEACH_PINK,
    BEACH_MOONLIGHT,
    SPACE_NEBULA,
    SPACE_SATURN,
    SPACE_GALAXY,
    MOON_SILVER,
    MOON_ECLIPSE,
    MOON_CRESCENT,
    BLACK_HOLE_GOLD,
    BLACK_HOLE_VIOLET,
    GALAXY_ANDROMEDA,
    GALAXY_CRIMSON,
    GALAXY_EMERALD,
    MILKYWAY_CORE,
    MILKYWAY_AURORA,
    MILKYWAY_DESERT
}

enum class WallpaperOverlayStyle {
    NONE,
    STARS,
    AURORA,
    CRESCENT_GLOW,
    EVENT_HORIZON,
    SUNBEAMS,
    PETALS,
    RIPPLES
}

data class AppWallpaper(
    val id: String,
    val title: String,
    val subtitle: String,
    val category: WallpaperCategory,
    val accentHex: Long,
    val secondaryAccentHex: Long,
    val baseArt: WallpaperBaseArt,
    val hueShiftDeg: Float = 0f,
    val saturation: Float = 1.0f,
    val brightness: Float = 0f,
    val tintHex: Long = 0x00000000L,
    val tintAlpha: Float = 0f,
    val overlayStyle: WallpaperOverlayStyle = WallpaperOverlayStyle.NONE,
    val mirrorX: Boolean = false,
    val scale: Float = 1.0f,
    val isHeroOriginal: Boolean = false
) {
    companion object {
        val DEFAULT = AppWallpaper(
            id = "default",
            title = "Pure Frosted Glass",
            subtitle = "Soft white in Light • 3 dark levels in Dark",
            category = WallpaperCategory.DEFAULT,
            accentHex = 0xFF1D6CE5L,
            secondaryAccentHex = 0xFF0EA5E9L,
            baseArt = WallpaperBaseArt.NONE,
            isHeroOriginal = true
        )

        // ── 20 BEACH WALLPAPERS & THEMES ────────────────────────────────────────
        private val beachEntries: List<AppWallpaper> = listOf(
            beachItem("beach_lagoon", "Tropical Lagoon", WallpaperBaseArt.BEACH_LAGOON, 0xFF06B6D4, 0xFF2DD4BF, isHero = true, overlay = WallpaperOverlayStyle.SUNBEAMS),
            beachItem("beach_sunset", "Golden Palm Sunset", WallpaperBaseArt.BEACH_SUNSET, 0xFFF97316, 0xFFFBBF24, isHero = true, overlay = WallpaperOverlayStyle.SUNBEAMS),
            beachItem("beach_pink", "Pink Sand Cove", WallpaperBaseArt.BEACH_PINK, 0xFFEC4899, 0xFF2DD4BF, isHero = true, overlay = WallpaperOverlayStyle.RIPPLES),
            beachItem("beach_moonlight", "Moonlit Palm Shore", WallpaperBaseArt.BEACH_MOONLIGHT, 0xFF38BDF8, 0xFF818CF8, isHero = true, overlay = WallpaperOverlayStyle.STARS),
            beachItem("beach_turquoise_bay", "Turquoise Bay", WallpaperBaseArt.BEACH_LAGOON, 0xFF14B8A6, 0xFF67E8F9, hue = -14f, sat = 1.24f, tint = 0xFF0F766E, tintA = 0.16f, mirror = true, overlay = WallpaperOverlayStyle.RIPPLES),
            beachItem("beach_coral_sunset", "Coral Horizon", WallpaperBaseArt.BEACH_SUNSET, 0xFFFB7185, 0xFFF97316, hue = -22f, sat = 1.30f, tint = 0xFF9F1239, tintA = 0.20f, mirror = true, scale = 1.08f),
            beachItem("beach_maldives_azure", "Maldives Azure", WallpaperBaseArt.BEACH_PINK, 0xFF0EA5E9, 0xFF38BDF8, hue = -24f, sat = 1.22f, tint = 0xFF0369A1, tintA = 0.18f, mirror = true, scale = 1.12f),
            beachItem("beach_starry_cove", "Starlight Shore", WallpaperBaseArt.BEACH_MOONLIGHT, 0xFF6366F1, 0xFF38BDF8, hue = 18f, sat = 1.20f, bright = -6f, tint = 0xFF1E1B4B, tintA = 0.24f, mirror = true, overlay = WallpaperOverlayStyle.STARS),
            beachItem("beach_amber_palms", "Amber Palm Glow", WallpaperBaseArt.BEACH_SUNSET, 0xFFEAB308, 0xFFF59E0B, hue = 18f, sat = 1.32f, tint = 0xFF92400E, tintA = 0.20f, scale = 1.12f, overlay = WallpaperOverlayStyle.SUNBEAMS),
            beachItem("beach_emerald_island", "Emerald Atoll", WallpaperBaseArt.BEACH_LAGOON, 0xFF10B981, 0xFF34D399, hue = -36f, sat = 1.26f, tint = 0xFF065F46, tintA = 0.20f, scale = 1.10f),
            beachItem("beach_rose_sand", "Blush Coral Beach", WallpaperBaseArt.BEACH_PINK, 0xFFF43F5E, 0xFFF472B6, hue = 14f, sat = 1.28f, tint = 0xFF881337, tintA = 0.18f, overlay = WallpaperOverlayStyle.PETALS, scale = 1.08f),
            beachItem("beach_biolum_palms", "Bioluminescent Tide", WallpaperBaseArt.BEACH_MOONLIGHT, 0xFF06B6D4, 0xFF22D3EE, hue = -28f, sat = 1.36f, tint = 0xFF0C4A6E, tintA = 0.20f, scale = 1.12f, overlay = WallpaperOverlayStyle.RIPPLES),
            beachItem("beach_violet_dusk", "Violet Dusk Coast", WallpaperBaseArt.BEACH_SUNSET, 0xFF8B5CF6, 0xFFEC4899, hue = -54f, sat = 1.25f, bright = -8f, tint = 0xFF4C1D95, tintA = 0.26f, overlay = WallpaperOverlayStyle.CRESCENT_GLOW),
            beachItem("beach_bora_crystal", "Crystal Reef", WallpaperBaseArt.BEACH_LAGOON, 0xFF38BDF8, 0xFF93C5FD, hue = 12f, sat = 1.15f, bright = 6f, tint = 0xFF0284C7, tintA = 0.14f, mirror = true, scale = 1.15f),
            beachItem("beach_tropical_mint", "Mint Lagoon", WallpaperBaseArt.BEACH_PINK, 0xFF2DD4BF, 0xFF34D399, hue = -42f, sat = 1.20f, tint = 0xFF047857, tintA = 0.18f, scale = 1.14f),
            beachItem("beach_midnight_lagoon", "Midnight Surf Cove", WallpaperBaseArt.BEACH_MOONLIGHT, 0xFF94A3B8, 0xFF38BDF8, hue = 0f, sat = 0.50f, bright = -18f, tint = 0xFF020617, tintA = 0.34f, overlay = WallpaperOverlayStyle.CRESCENT_GLOW),
            beachItem("beach_peach_shore", "Peach Horizon", WallpaperBaseArt.BEACH_SUNSET, 0xFFFB923C, 0xFFFDA4AF, hue = -8f, sat = 1.20f, bright = 4f, tint = 0xFF9A3412, tintA = 0.14f, mirror = true, scale = 1.14f),
            beachItem("beach_sapphire_cove", "Sapphire Cove", WallpaperBaseArt.BEACH_LAGOON, 0xFF2563EB, 0xFF38BDF8, hue = 22f, sat = 1.24f, bright = -6f, tint = 0xFF1E3A8A, tintA = 0.22f, overlay = WallpaperOverlayStyle.RIPPLES),
            beachItem("beach_sunset_reef", "Sunset Coral Reef", WallpaperBaseArt.BEACH_PINK, 0xFFF97316, 0xFFEC4899, hue = 36f, sat = 1.28f, tint = 0xFF9A3412, tintA = 0.22f, mirror = true, overlay = WallpaperOverlayStyle.SUNBEAMS),
            beachItem("beach_aurora_coast", "Aurora Palm Bay", WallpaperBaseArt.BEACH_MOONLIGHT, 0xFF10B981, 0xFF2DD4BF, hue = -56f, sat = 1.26f, tint = 0xFF064E3B, tintA = 0.22f, overlay = WallpaperOverlayStyle.AURORA)
        )

        // ── 20 NATURE WALLPAPERS & THEMES ───────────────────────────────────────
        private val natureEntries: List<AppWallpaper> = listOf(
            natureItem("nature_alpine", "Alpine Sunrise", WallpaperBaseArt.NATURE_ALPINE, 0xFF3B82F6, 0xFFF59E0B, isHero = true, overlay = WallpaperOverlayStyle.SUNBEAMS),
            natureItem("nature_forest", "Emerald Waterfall", WallpaperBaseArt.NATURE_FOREST, 0xFF10B981, 0xFF34D399, isHero = true, overlay = WallpaperOverlayStyle.SUNBEAMS),
            natureItem("nature_sakura", "Sakura Peak", WallpaperBaseArt.NATURE_SAKURA, 0xFFEC4899, 0xFFF472B6, isHero = true, overlay = WallpaperOverlayStyle.PETALS),
            natureItem("nature_aurora_valley", "Aurora Valley", WallpaperBaseArt.NATURE_ALPINE, 0xFF14B8A6, 0xFF22D3EE, hue = -38f, sat = 1.25f, tint = 0xFF0D9488, tintA = 0.22f, overlay = WallpaperOverlayStyle.AURORA, mirror = true),
            natureItem("nature_amber_canyon", "Amber Canyon", WallpaperBaseArt.NATURE_ALPINE, 0xFFF97316, 0xFFFBBF24, hue = 42f, sat = 1.32f, bright = -6f, tint = 0xFFB45309, tintA = 0.22f, scale = 1.12f),
            natureItem("nature_jade_canopy", "Jade Canopy", WallpaperBaseArt.NATURE_FOREST, 0xFF059669, 0xFF84CC16, hue = 18f, sat = 1.28f, tint = 0xFF065F46, tintA = 0.20f, mirror = true, scale = 1.08f),
            natureItem("nature_misty_pine", "Misty Pine Ridge", WallpaperBaseArt.NATURE_FOREST, 0xFF0F766E, 0xFF64748B, hue = -22f, sat = 0.80f, bright = -12f, tint = 0xFF0F172A, tintA = 0.28f, overlay = WallpaperOverlayStyle.AURORA),
            natureItem("nature_cherry_dusk", "Cherry Dusk", WallpaperBaseArt.NATURE_SAKURA, 0xFFDB2777, 0xFFA855F7, hue = -18f, sat = 1.20f, bright = -14f, tint = 0xFF581C87, tintA = 0.26f, overlay = WallpaperOverlayStyle.PETALS, mirror = true),
            natureItem("nature_frost_glacier", "Frost Glacier", WallpaperBaseArt.NATURE_ALPINE, 0xFF38BDF8, 0xFF93C5FD, hue = -12f, sat = 0.90f, bright = 8f, tint = 0xFF0284C7, tintA = 0.18f, scale = 1.15f),
            natureItem("nature_autumn_maple", "Autumn Maple", WallpaperBaseArt.NATURE_FOREST, 0xFFDC2626, 0xFFF97316, hue = -115f, sat = 1.30f, tint = 0xFF9A3412, tintA = 0.25f, overlay = WallpaperOverlayStyle.PETALS),
            natureItem("nature_bamboo_zen", "Bamboo Zen", WallpaperBaseArt.NATURE_FOREST, 0xFF22C55E, 0xFF10B981, hue = 28f, sat = 1.15f, bright = -4f, tint = 0xFF14532D, tintA = 0.22f, scale = 1.16f),
            natureItem("nature_violet_meadow", "Lavender Highlands", WallpaperBaseArt.NATURE_SAKURA, 0xFF8B5CF6, 0xFFC084FC, hue = -42f, sat = 1.18f, tint = 0xFF5B21B6, tintA = 0.24f, scale = 1.12f),
            natureItem("nature_golden_savanna", "Golden Horizon", WallpaperBaseArt.NATURE_ALPINE, 0xFFEAB308, 0xFFF97316, hue = 58f, sat = 1.25f, tint = 0xFFCA8A04, tintA = 0.22f, mirror = true, overlay = WallpaperOverlayStyle.SUNBEAMS),
            natureItem("nature_rose_blossom", "Blossom Drift", WallpaperBaseArt.NATURE_SAKURA, 0xFFF43F5E, 0xFFFB7185, hue = 12f, sat = 1.22f, bright = 6f, tint = 0xFFBE123C, tintA = 0.16f, overlay = WallpaperOverlayStyle.PETALS, scale = 1.14f),
            natureItem("nature_emerald_falls", "Mossy Cascade", WallpaperBaseArt.NATURE_FOREST, 0xFF047857, 0xFF2DD4BF, hue = -14f, sat = 1.18f, bright = -16f, tint = 0xFF022C22, tintA = 0.24f, overlay = WallpaperOverlayStyle.SUNBEAMS),
            natureItem("nature_twilight_fuji", "Twilight Peak", WallpaperBaseArt.NATURE_SAKURA, 0xFF6366F1, 0xFF38BDF8, hue = -80f, sat = 1.15f, bright = -12f, tint = 0xFF1E1B4B, tintA = 0.30f, overlay = WallpaperOverlayStyle.STARS),
            natureItem("nature_nordic_fjords", "Nordic Fjords", WallpaperBaseArt.NATURE_ALPINE, 0xFF0284C7, 0xFF0EA5E9, hue = -18f, sat = 1.10f, bright = -10f, tint = 0xFF0C4A6E, tintA = 0.22f, mirror = true, scale = 1.08f),
            natureItem("nature_lotus_dawn", "Lotus Dawn", WallpaperBaseArt.NATURE_SAKURA, 0xFFF472B6, 0xFFFBBF24, hue = 24f, sat = 1.18f, bright = 4f, tint = 0xFF9D174D, tintA = 0.18f, overlay = WallpaperOverlayStyle.SUNBEAMS, mirror = true),
            natureItem("nature_fern_noir", "Rainforest Noir", WallpaperBaseArt.NATURE_FOREST, 0xFF16A34A, 0xFF22C55E, hue = 6f, sat = 0.88f, bright = -22f, tint = 0xFF052E16, tintA = 0.32f, mirror = true),
            natureItem("nature_crystal_summit", "Crystal Summit", WallpaperBaseArt.NATURE_ALPINE, 0xFF60A5FA, 0xFFE0F2FE, hue = 12f, sat = 0.78f, bright = 10f, tint = 0xFF1E40AF, tintA = 0.14f, overlay = WallpaperOverlayStyle.STARS)
        )

        // ── 20 OCEAN WALLPAPERS & THEMES ────────────────────────────────────────
        private val oceanEntries: List<AppWallpaper> = listOf(
            oceanItem("ocean_waves", "Sapphire Waves", WallpaperBaseArt.OCEAN_WAVES, 0xFF0EA5E9, 0xFF38BDF8, isHero = true, overlay = WallpaperOverlayStyle.RIPPLES),
            oceanItem("ocean_biolum", "Bioluminescent Shore", WallpaperBaseArt.OCEAN_BIOLUM, 0xFF06B6D4, 0xFF22D3EE, isHero = true, overlay = WallpaperOverlayStyle.RIPPLES),
            oceanItem("ocean_sunset", "Amber Cliff Swells", WallpaperBaseArt.OCEAN_SUNSET, 0xFFF97316, 0xFFFB923C, isHero = true, overlay = WallpaperOverlayStyle.SUNBEAMS),
            oceanItem("ocean_coral_reef", "Coral Lagoon", WallpaperBaseArt.OCEAN_WAVES, 0xFF14B8A6, 0xFFFB7185, hue = 14f, sat = 1.24f, tint = 0xFF0F766E, tintA = 0.16f, overlay = WallpaperOverlayStyle.RIPPLES),
            oceanItem("ocean_abyssal_blue", "Abyssal Trench", WallpaperBaseArt.OCEAN_WAVES, 0xFF1D4ED8, 0xFF3B82F6, hue = 14f, sat = 1.15f, bright = -20f, tint = 0xFF172554, tintA = 0.34f, mirror = true),
            oceanItem("ocean_electric_tide", "Electric Tide", WallpaperBaseArt.OCEAN_BIOLUM, 0xFF2563EB, 0xFF00E5FF, hue = -24f, sat = 1.35f, tint = 0xFF0C4A6E, tintA = 0.18f, mirror = true, overlay = WallpaperOverlayStyle.STARS),
            oceanItem("ocean_emerald_sea", "Emerald Surge", WallpaperBaseArt.OCEAN_WAVES, 0xFF10B981, 0xFF2DD4BF, hue = -42f, sat = 1.22f, tint = 0xFF065F46, tintA = 0.24f, scale = 1.12f),
            oceanItem("ocean_rose_horizon", "Rose Horizon", WallpaperBaseArt.OCEAN_SUNSET, 0xFFEC4899, 0xFFF43F5E, hue = -32f, sat = 1.25f, tint = 0xFF831843, tintA = 0.24f, mirror = true),
            oceanItem("ocean_indigo_surf", "Midnight Surf", WallpaperBaseArt.OCEAN_BIOLUM, 0xFF6366F1, 0xFF38BDF8, hue = 28f, sat = 1.20f, bright = -12f, tint = 0xFF1E1B4B, tintA = 0.28f, overlay = WallpaperOverlayStyle.CRESCENT_GLOW),
            oceanItem("ocean_arctic_drift", "Arctic Drift", WallpaperBaseArt.OCEAN_WAVES, 0xFF38BDF8, 0xFFE0F2FE, hue = -8f, sat = 0.72f, bright = 10f, tint = 0xFF0369A1, tintA = 0.14f, overlay = WallpaperOverlayStyle.RIPPLES, scale = 1.15f),
            oceanItem("ocean_golden_cove", "Golden Cove", WallpaperBaseArt.OCEAN_SUNSET, 0xFFEAB308, 0xFFF97316, hue = 18f, sat = 1.30f, tint = 0xFF92400E, tintA = 0.20f, overlay = WallpaperOverlayStyle.SUNBEAMS, scale = 1.10f),
            oceanItem("ocean_aqua_mirror", "Aqua Mirror", WallpaperBaseArt.OCEAN_BIOLUM, 0xFF06B6D4, 0xFF67E8F9, hue = -14f, sat = 1.18f, bright = 6f, tint = 0xFF0891B2, tintA = 0.18f, mirror = true, scale = 1.14f),
            oceanItem("ocean_violet_tides", "Violet Tides", WallpaperBaseArt.OCEAN_BIOLUM, 0xFF8B5CF6, 0xFFA855F7, hue = 58f, sat = 1.28f, tint = 0xFF4C1D95, tintA = 0.26f, overlay = WallpaperOverlayStyle.RIPPLES),
            oceanItem("ocean_cobalt_swell", "Cobalt Swell", WallpaperBaseArt.OCEAN_WAVES, 0xFF2563EB, 0xFF60A5FA, hue = 22f, sat = 1.28f, bright = -6f, tint = 0xFF1E3A8A, tintA = 0.22f, mirror = true, scale = 1.10f),
            oceanItem("ocean_storm_foam", "Storm Foam", WallpaperBaseArt.OCEAN_WAVES, 0xFF64748B, 0xFF38BDF8, hue = -16f, sat = 0.52f, bright = -14f, tint = 0xFF0F172A, tintA = 0.30f, overlay = WallpaperOverlayStyle.SUNBEAMS),
            oceanItem("ocean_crimson_dusk", "Crimson Reef", WallpaperBaseArt.OCEAN_SUNSET, 0xFFEF4444, 0xFFF97316, hue = -16f, sat = 1.32f, bright = -8f, tint = 0xFF7F1D1D, tintA = 0.26f, scale = 1.14f),
            oceanItem("ocean_neon_plankton", "Neon Plankton", WallpaperBaseArt.OCEAN_BIOLUM, 0xFF10B981, 0xFF06B6D4, hue = -48f, sat = 1.40f, tint = 0xFF064E3B, tintA = 0.20f, scale = 1.16f, overlay = WallpaperOverlayStyle.STARS),
            oceanItem("ocean_mint_shallows", "Mint Shallows", WallpaperBaseArt.OCEAN_SUNSET, 0xFF34D399, 0xFF2DD4BF, hue = -32f, sat = 1.18f, bright = 4f, tint = 0xFF047857, tintA = 0.16f, scale = 1.08f),
            oceanItem("ocean_pacific_pearl", "Pacific Pearl", WallpaperBaseArt.OCEAN_SUNSET, 0xFF818CF8, 0xFFF472B6, hue = -64f, sat = 1.05f, bright = 2f, tint = 0xFF312E81, tintA = 0.22f, mirror = true),
            oceanItem("ocean_obsidian_bay", "Obsidian Bay", WallpaperBaseArt.OCEAN_BIOLUM, 0xFF0EA5E9, 0xFF64748B, hue = 4f, sat = 0.72f, bright = -24f, tint = 0xFF020617, tintA = 0.38f, overlay = WallpaperOverlayStyle.RIPPLES)
        )

        // ── 20 SPACE WALLPAPERS & THEMES ────────────────────────────────────────
        private val spaceEntries: List<AppWallpaper> = listOf(
            spaceItem("space_nebula", "Cosmic Nebula", WallpaperBaseArt.SPACE_NEBULA, 0xFF8B5CF6, 0xFFEC4899, isHero = true, overlay = WallpaperOverlayStyle.STARS),
            spaceItem("space_saturn", "Ringed Saturn", WallpaperBaseArt.SPACE_SATURN, 0xFFF59E0B, 0xFF38BDF8, isHero = true, overlay = WallpaperOverlayStyle.STARS),
            spaceItem("space_galaxy", "Spiral Galaxy", WallpaperBaseArt.SPACE_GALAXY, 0xFF38BDF8, 0xFFA855F7, isHero = true, overlay = WallpaperOverlayStyle.STARS),
            spaceItem("space_andromeda", "Andromeda Core", WallpaperBaseArt.SPACE_GALAXY, 0xFF6366F1, 0xFFF472B6, hue = 26f, sat = 1.25f, tint = 0xFF312E81, tintA = 0.22f, mirror = true, overlay = WallpaperOverlayStyle.STARS),
            spaceItem("space_cyan_pulsar", "Cyan Pulsar", WallpaperBaseArt.SPACE_NEBULA, 0xFF06B6D4, 0xFF38BDF8, hue = -62f, sat = 1.32f, tint = 0xFF0C4A6E, tintA = 0.24f, mirror = true, scale = 1.10f),
            spaceItem("space_crimson_nova", "Crimson Supernova", WallpaperBaseArt.SPACE_NEBULA, 0xFFEF4444, 0xFFF97316, hue = 64f, sat = 1.35f, tint = 0xFF7F1D1D, tintA = 0.26f, overlay = WallpaperOverlayStyle.STARS),
            spaceItem("space_golden_rings", "Golden Rings", WallpaperBaseArt.SPACE_SATURN, 0xFFEAB308, 0xFFF97316, hue = 16f, sat = 1.28f, tint = 0xFF78350F, tintA = 0.20f, mirror = true, scale = 1.12f),
            spaceItem("space_emerald_comet", "Emerald Comet", WallpaperBaseArt.SPACE_GALAXY, 0xFF10B981, 0xFF2DD4BF, hue = -78f, sat = 1.25f, tint = 0xFF064E3B, tintA = 0.24f, overlay = WallpaperOverlayStyle.AURORA),
            spaceItem("space_deep_void", "Deep Starfield", WallpaperBaseArt.SPACE_GALAXY, 0xFF60A5FA, 0xFF94A3B8, hue = 0f, sat = 0.55f, bright = -24f, tint = 0xFF020617, tintA = 0.36f, overlay = WallpaperOverlayStyle.STARS),
            spaceItem("space_magenta_veil", "Magenta Veil", WallpaperBaseArt.SPACE_NEBULA, 0xFFD946EF, 0xFFF472B6, hue = 22f, sat = 1.30f, tint = 0xFF701A75, tintA = 0.24f, scale = 1.14f, overlay = WallpaperOverlayStyle.STARS),
            spaceItem("space_ice_saturn", "Cryo Saturn", WallpaperBaseArt.SPACE_SATURN, 0xFF38BDF8, 0xFF67E8F9, hue = -140f, sat = 1.15f, tint = 0xFF075985, tintA = 0.24f, scale = 1.10f),
            spaceItem("space_solar_flare", "Solar Flare", WallpaperBaseArt.SPACE_NEBULA, 0xFFF97316, 0xFFFACC15, hue = 84f, sat = 1.38f, bright = 4f, tint = 0xFF9A3412, tintA = 0.24f, mirror = true),
            spaceItem("space_sapphire_spiral", "Sapphire Spiral", WallpaperBaseArt.SPACE_GALAXY, 0xFF2563EB, 0xFF38BDF8, hue = -18f, sat = 1.26f, tint = 0xFF1E3A8A, tintA = 0.22f, scale = 1.16f),
            spaceItem("space_violet_saturn", "Obsidian Rings", WallpaperBaseArt.SPACE_SATURN, 0xFFA855F7, 0xFF818CF8, hue = -96f, sat = 1.18f, bright = -10f, tint = 0xFF3B0764, tintA = 0.28f, overlay = WallpaperOverlayStyle.STARS),
            spaceItem("space_rose_cluster", "Rose Star Cluster", WallpaperBaseArt.SPACE_GALAXY, 0xFFF43F5E, 0xFFFB7185, hue = 86f, sat = 1.25f, tint = 0xFF881337, tintA = 0.24f, mirror = true),
            spaceItem("space_aurora_cosmos", "Aurora Cosmos", WallpaperBaseArt.SPACE_NEBULA, 0xFF2DD4BF, 0xFF818CF8, hue = -84f, sat = 1.20f, tint = 0xFF115E59, tintA = 0.20f, overlay = WallpaperOverlayStyle.AURORA),
            spaceItem("space_amber_dust", "Amber Stardust", WallpaperBaseArt.SPACE_GALAXY, 0xFFF59E0B, 0xFFFBBF24, hue = 128f, sat = 1.22f, bright = -6f, tint = 0xFF78350F, tintA = 0.24f, scale = 1.12f),
            spaceItem("space_teal_orbit", "Teal Orbit", WallpaperBaseArt.SPACE_SATURN, 0xFF14B8A6, 0xFF38BDF8, hue = -168f, sat = 1.18f, tint = 0xFF134E4A, tintA = 0.24f, mirror = true),
            spaceItem("space_silver_milky", "Silver Milky Way", WallpaperBaseArt.SPACE_GALAXY, 0xFFCBD5E1, 0xFF60A5FA, hue = 0f, sat = 0.35f, bright = -4f, tint = 0xFF0F172A, tintA = 0.20f, overlay = WallpaperOverlayStyle.STARS),
            spaceItem("space_hyper_indigo", "Hyper Indigo", WallpaperBaseArt.SPACE_NEBULA, 0xFF4F46E5, 0xFF8B5CF6, hue = -18f, sat = 1.28f, bright = -12f, tint = 0xFF1E1B4B, tintA = 0.30f, overlay = WallpaperOverlayStyle.STARS, scale = 1.15f)
        )

        // ── 20 MOON WALLPAPERS & THEMES ─────────────────────────────────────────
        private val moonEntries: List<AppWallpaper> = listOf(
            moonItem("moon_silver", "Silver Supermoon", WallpaperBaseArt.MOON_SILVER, 0xFF93C5FD, 0xFFE2E8F0, isHero = true, overlay = WallpaperOverlayStyle.CRESCENT_GLOW),
            moonItem("moon_eclipse", "Crimson Blood Moon", WallpaperBaseArt.MOON_ECLIPSE, 0xFFEF4444, 0xFFF97316, isHero = true, overlay = WallpaperOverlayStyle.CRESCENT_GLOW),
            moonItem("moon_crescent", "Sapphire Crescent", WallpaperBaseArt.MOON_CRESCENT, 0xFF38BDF8, 0xFF818CF8, isHero = true, overlay = WallpaperOverlayStyle.STARS),
            moonItem("moon_blue_mist", "Blue Moon Mist", WallpaperBaseArt.MOON_SILVER, 0xFF3B82F6, 0xFF60A5FA, hue = -18f, sat = 1.25f, tint = 0xFF1D4ED8, tintA = 0.22f, mirror = true, overlay = WallpaperOverlayStyle.CRESCENT_GLOW),
            moonItem("moon_golden_harvest", "Harvest Moon", WallpaperBaseArt.MOON_SILVER, 0xFFF59E0B, 0xFFFCD34D, hue = 48f, sat = 1.32f, tint = 0xFFB45309, tintA = 0.24f, scale = 1.12f),
            moonItem("moon_violet_luna", "Violet Luna", WallpaperBaseArt.MOON_CRESCENT, 0xFF8B5CF6, 0xFFC084FC, hue = 42f, sat = 1.28f, tint = 0xFF5B21B6, tintA = 0.26f, mirror = true, overlay = WallpaperOverlayStyle.STARS),
            moonItem("moon_obsidian_eclipse", "Obsidian Eclipse", WallpaperBaseArt.MOON_ECLIPSE, 0xFF94A3B8, 0xFF38BDF8, hue = 0f, sat = 0.18f, bright = -18f, tint = 0xFF020617, tintA = 0.36f, overlay = WallpaperOverlayStyle.CRESCENT_GLOW),
            moonItem("moon_amber_corona", "Solar Corona Moon", WallpaperBaseArt.MOON_ECLIPSE, 0xFFF97316, 0xFFFACC15, hue = 22f, sat = 1.34f, tint = 0xFF9A3412, tintA = 0.20f, scale = 1.14f),
            moonItem("moon_pink_crescent", "Rose Crescent", WallpaperBaseArt.MOON_CRESCENT, 0xFFEC4899, 0xFFF472B6, hue = 96f, sat = 1.24f, tint = 0xFF831843, tintA = 0.24f, overlay = WallpaperOverlayStyle.PETALS),
            moonItem("moon_emerald_night", "Emerald Moonrise", WallpaperBaseArt.MOON_SILVER, 0xFF10B981, 0xFF2DD4BF, hue = -72f, sat = 1.22f, bright = -8f, tint = 0xFF065F46, tintA = 0.24f, overlay = WallpaperOverlayStyle.AURORA),
            moonItem("moon_frost_halo", "Arctic Moon Halo", WallpaperBaseArt.MOON_CRESCENT, 0xFF67E8F9, 0xFF38BDF8, hue = -24f, sat = 1.15f, bright = 6f, tint = 0xFF0369A1, tintA = 0.18f, scale = 1.15f),
            moonItem("moon_scarlet_shadow", "Scarlet Umbra", WallpaperBaseArt.MOON_ECLIPSE, 0xFFDC2626, 0xFFFB7185, hue = -8f, sat = 1.38f, bright = -12f, tint = 0xFF450A0A, tintA = 0.30f, mirror = true),
            moonItem("moon_indigo_peaks", "Indigo Moon Peaks", WallpaperBaseArt.MOON_SILVER, 0xFF6366F1, 0xFF818CF8, hue = 16f, sat = 1.18f, bright = -10f, tint = 0xFF1E1B4B, tintA = 0.26f, scale = 1.08f),
            moonItem("moon_teal_phase", "Teal Lunar Arc", WallpaperBaseArt.MOON_CRESCENT, 0xFF14B8A6, 0xFF22D3EE, hue = -46f, sat = 1.26f, tint = 0xFF115E59, tintA = 0.22f, mirror = true),
            moonItem("moon_ruby_clouds", "Ruby Cloud Eclipse", WallpaperBaseArt.MOON_ECLIPSE, 0xFFF43F5E, 0xFFFB7185, hue = -22f, sat = 1.28f, tint = 0xFF881337, tintA = 0.24f, scale = 1.10f),
            moonItem("moon_champagne_glow", "Champagne Moon", WallpaperBaseArt.MOON_SILVER, 0xFFEAB308, 0xFFFDE68A, hue = 36f, sat = 1.08f, bright = 6f, tint = 0xFF713F12, tintA = 0.18f, mirror = true),
            moonItem("moon_midnight_crescent", "Midnight Sliver", WallpaperBaseArt.MOON_CRESCENT, 0xFF60A5FA, 0xFF94A3B8, hue = -8f, sat = 0.72f, bright = -20f, tint = 0xFF020617, tintA = 0.34f, overlay = WallpaperOverlayStyle.STARS),
            moonItem("moon_magenta_eclipse", "Magenta Eclipse", WallpaperBaseArt.MOON_ECLIPSE, 0xFFD946EF, 0xFFF472B6, hue = -54f, sat = 1.25f, tint = 0xFF701A75, tintA = 0.26f, mirror = true),
            moonItem("moon_platinum_orb", "Platinum Full Moon", WallpaperBaseArt.MOON_SILVER, 0xFFE2E8F0, 0xFF94A3B8, hue = 0f, sat = 0.22f, bright = 4f, tint = 0xFF1E293B, tintA = 0.18f, overlay = WallpaperOverlayStyle.STARS),
            moonItem("moon_copper_dusk", "Copper Lunar Dusk", WallpaperBaseArt.MOON_ECLIPSE, 0xFFEA580C, 0xFFFBBF24, hue = 14f, sat = 1.22f, bright = -6f, tint = 0xFF7C2D12, tintA = 0.22f, overlay = WallpaperOverlayStyle.CRESCENT_GLOW)
        )

        // ── 20 BLACK HOLE WALLPAPERS & THEMES ───────────────────────────────────
        private val blackHoleEntries: List<AppWallpaper> = listOf(
            bhItem("bh_gargantua_gold", "Golden Singularity", WallpaperBaseArt.BLACK_HOLE_GOLD, 0xFFF59E0B, 0xFFFDE68A, isHero = true, overlay = WallpaperOverlayStyle.EVENT_HORIZON),
            bhItem("bh_violet_vortex", "Violet Event Horizon", WallpaperBaseArt.BLACK_HOLE_VIOLET, 0xFF8B5CF6, 0xFF22D3EE, isHero = true, overlay = WallpaperOverlayStyle.EVENT_HORIZON),
            bhItem("bh_crimson_abyss", "Crimson Abyss", WallpaperBaseArt.BLACK_HOLE_GOLD, 0xFFEF4444, 0xFFF97316, hue = -32f, sat = 1.38f, tint = 0xFF7F1D1D, tintA = 0.26f, mirror = true, overlay = WallpaperOverlayStyle.EVENT_HORIZON),
            bhItem("bh_cyan_quasar", "Cyan Quasar Ring", WallpaperBaseArt.BLACK_HOLE_VIOLET, 0xFF06B6D4, 0xFF38BDF8, hue = -36f, sat = 1.34f, tint = 0xFF0C4A6E, tintA = 0.22f, scale = 1.12f),
            bhItem("bh_silver_horizon", "Silver Horizon", WallpaperBaseArt.BLACK_HOLE_GOLD, 0xFFE2E8F0, 0xFF94A3B8, hue = 0f, sat = 0.10f, bright = -8f, tint = 0xFF09090B, tintA = 0.30f, overlay = WallpaperOverlayStyle.EVENT_HORIZON),
            bhItem("bh_emerald_warp", "Emerald Gravity", WallpaperBaseArt.BLACK_HOLE_VIOLET, 0xFF10B981, 0xFF2DD4BF, hue = -88f, sat = 1.30f, tint = 0xFF064E3B, tintA = 0.24f, mirror = true),
            bhItem("bh_rose_singularity", "Rose Singularity", WallpaperBaseArt.BLACK_HOLE_VIOLET, 0xFFEC4899, 0xFFF43F5E, hue = 62f, sat = 1.32f, tint = 0xFF831843, tintA = 0.24f, scale = 1.14f),
            bhItem("bh_amber_lensing", "Amber Lensing", WallpaperBaseArt.BLACK_HOLE_GOLD, 0xFFEA580C, 0xFFFACC15, hue = 12f, sat = 1.30f, bright = -6f, tint = 0xFF7C2D12, tintA = 0.22f, scale = 1.14f),
            bhItem("bh_cobalt_rift", "Cobalt Void Rift", WallpaperBaseArt.BLACK_HOLE_VIOLET, 0xFF2563EB, 0xFF60A5FA, hue = -14f, sat = 1.28f, bright = -10f, tint = 0xFF1E3A8A, tintA = 0.26f, overlay = WallpaperOverlayStyle.STARS),
            bhItem("bh_indigo_void", "Indigo Time Warp", WallpaperBaseArt.BLACK_HOLE_GOLD, 0xFF6366F1, 0xFF8B5CF6, hue = -152f, sat = 1.22f, bright = -10f, tint = 0xFF1E1B4B, tintA = 0.30f, mirror = true),
            bhItem("bh_magenta_disk", "Magenta Accretion", WallpaperBaseArt.BLACK_HOLE_VIOLET, 0xFFD946EF, 0xFFA855F7, hue = 42f, sat = 1.34f, tint = 0xFF701A75, tintA = 0.24f, scale = 1.10f),
            bhItem("bh_solar_void", "Solar Event Arc", WallpaperBaseArt.BLACK_HOLE_GOLD, 0xFFEAB308, 0xFFF97316, hue = 22f, sat = 1.35f, bright = 4f, tint = 0xFF92400E, tintA = 0.18f, overlay = WallpaperOverlayStyle.EVENT_HORIZON),
            bhItem("bh_obsidian_ring", "Obsidian Halo", WallpaperBaseArt.BLACK_HOLE_VIOLET, 0xFF94A3B8, 0xFF38BDF8, hue = 0f, sat = 0.18f, bright = -24f, tint = 0xFF000000, tintA = 0.40f, overlay = WallpaperOverlayStyle.EVENT_HORIZON),
            bhItem("bh_scarlet_photon", "Scarlet Photon Ring", WallpaperBaseArt.BLACK_HOLE_VIOLET, 0xFFDC2626, 0xFFFB7185, hue = 92f, sat = 1.35f, tint = 0xFF450A0A, tintA = 0.28f, mirror = true),
            bhItem("bh_teal_singularity", "Teal Wormhole", WallpaperBaseArt.BLACK_HOLE_GOLD, 0xFF14B8A6, 0xFF22D3EE, hue = -175f, sat = 1.25f, tint = 0xFF115E59, tintA = 0.26f, scale = 1.12f),
            bhItem("bh_purple_eclipse", "Hyperion Void", WallpaperBaseArt.BLACK_HOLE_GOLD, 0xFFA855F7, 0xFFEC4899, hue = -108f, sat = 1.28f, tint = 0xFF581C87, tintA = 0.28f, overlay = WallpaperOverlayStyle.STARS),
            bhItem("bh_ice_singularity", "Cryo Singularity", WallpaperBaseArt.BLACK_HOLE_VIOLET, 0xFF38BDF8, 0xFFE0F2FE, hue = -42f, sat = 0.90f, bright = 4f, tint = 0xFF075985, tintA = 0.20f, scale = 1.16f),
            bhItem("bh_blood_horizon", "Blood Horizon", WallpaperBaseArt.BLACK_HOLE_GOLD, 0xFFB91C1C, 0xFFF97316, hue = -44f, sat = 1.40f, bright = -14f, tint = 0xFF450A0A, tintA = 0.32f, mirror = true),
            bhItem("bh_electric_core", "Electric Core", WallpaperBaseArt.BLACK_HOLE_VIOLET, 0xFF0EA5E9, 0xFF818CF8, hue = -24f, sat = 1.38f, bright = -4f, tint = 0xFF0C4A6E, tintA = 0.22f, overlay = WallpaperOverlayStyle.STARS),
            bhItem("bh_noir_gravity", "Absolute Zero", WallpaperBaseArt.BLACK_HOLE_GOLD, 0xFFCBD5E1, 0xFF64748B, hue = 0f, sat = 0.05f, bright = -26f, tint = 0xFF020203, tintA = 0.44f, mirror = true)
        )

        // ── 20 GALAXY WALLPAPERS & THEMES (8K Ultra HD) ─────────────────────────
        private val galaxyEntries: List<AppWallpaper> = listOf(
            galaxyItem("galaxy_andromeda", "Andromeda Spiral", WallpaperBaseArt.GALAXY_ANDROMEDA, 0xFF38BDF8, 0xFF818CF8, isHero = true, overlay = WallpaperOverlayStyle.STARS),
            galaxyItem("galaxy_crimson", "Crimson Spiral", WallpaperBaseArt.GALAXY_CRIMSON, 0xFFEF4444, 0xFFF43F5E, isHero = true, overlay = WallpaperOverlayStyle.STARS),
            galaxyItem("galaxy_emerald", "Emerald Barred Spiral", WallpaperBaseArt.GALAXY_EMERALD, 0xFF10B981, 0xFF06B6D4, isHero = true, overlay = WallpaperOverlayStyle.STARS),
            galaxyItem("galaxy_sapphire_whirlpool", "Sapphire Whirlpool", WallpaperBaseArt.GALAXY_ANDROMEDA, 0xFF2563EB, 0xFF38BDF8, isHero = true, hue = -14f, sat = 1.24f, tint = 0xFF1E3A8A, tintA = 0.22f, overlay = WallpaperOverlayStyle.STARS),
            galaxyItem("galaxy_violet_core", "Violet Core", WallpaperBaseArt.GALAXY_ANDROMEDA, 0xFF8B5CF6, 0xFFC084FC, hue = 36f, sat = 1.30f, tint = 0xFF4C1D95, tintA = 0.24f, mirror = true, overlay = WallpaperOverlayStyle.STARS),
            galaxyItem("galaxy_rose_gold", "Rose Gold Spiral", WallpaperBaseArt.GALAXY_CRIMSON, 0xFFEC4899, 0xFFF59E0B, hue = 22f, sat = 1.28f, tint = 0xFF831843, tintA = 0.22f, mirror = true, scale = 1.10f),
            galaxyItem("galaxy_cyan_vortex", "Cyan Vortex", WallpaperBaseArt.GALAXY_EMERALD, 0xFF06B6D4, 0xFF38BDF8, hue = 18f, sat = 1.32f, tint = 0xFF0C4A6E, tintA = 0.20f, mirror = true, scale = 1.08f),
            galaxyItem("galaxy_amber_arms", "Golden Dust Arms", WallpaperBaseArt.GALAXY_ANDROMEDA, 0xFFF59E0B, 0xFFFACC15, hue = 135f, sat = 1.26f, tint = 0xFF78350F, tintA = 0.24f, scale = 1.12f),
            galaxyItem("galaxy_magenta_quasar", "Magenta Quasar", WallpaperBaseArt.GALAXY_CRIMSON, 0xFFD946EF, 0xFFA855F7, hue = -38f, sat = 1.32f, tint = 0xFF701A75, tintA = 0.26f, scale = 1.14f, overlay = WallpaperOverlayStyle.STARS),
            galaxyItem("galaxy_teal_nebula", "Teal Starburst", WallpaperBaseArt.GALAXY_EMERALD, 0xFF14B8A6, 0xFF34D399, hue = -22f, sat = 1.28f, tint = 0xFF115E59, tintA = 0.22f, scale = 1.12f),
            galaxyItem("galaxy_indigo_halo", "Indigo Halo", WallpaperBaseArt.GALAXY_ANDROMEDA, 0xFF6366F1, 0xFF38BDF8, hue = 16f, sat = 1.22f, bright = -10f, tint = 0xFF1E1B4B, tintA = 0.30f, scale = 1.14f, overlay = WallpaperOverlayStyle.CRESCENT_GLOW),
            galaxyItem("galaxy_scarlet_nova", "Scarlet Supercluster", WallpaperBaseArt.GALAXY_CRIMSON, 0xFFDC2626, 0xFFF97316, hue = 10f, sat = 1.38f, bright = -8f, tint = 0xFF450A0A, tintA = 0.30f, mirror = true),
            galaxyItem("galaxy_arctic_spiral", "Arctic Frost Spiral", WallpaperBaseArt.GALAXY_EMERALD, 0xFF67E8F9, 0xFF60A5FA, hue = 32f, sat = 0.92f, bright = 4f, tint = 0xFF0369A1, tintA = 0.18f, mirror = true, scale = 1.12f),
            galaxyItem("galaxy_obsidian_disk", "Obsidian Galaxy", WallpaperBaseArt.GALAXY_ANDROMEDA, 0xFF64748B, 0xFF38BDF8, hue = 0f, sat = 0.22f, bright = -22f, tint = 0xFF020617, tintA = 0.36f, overlay = WallpaperOverlayStyle.STARS),
            galaxyItem("galaxy_solar_flare", "Solar Flare Disk", WallpaperBaseArt.GALAXY_CRIMSON, 0xFFF97316, 0xFFFBBF24, hue = 36f, sat = 1.34f, tint = 0xFF9A3412, tintA = 0.22f, scale = 1.08f),
            galaxyItem("galaxy_jade_cosmos", "Jade Cosmos", WallpaperBaseArt.GALAXY_EMERALD, 0xFF22C55E, 0xFF10B981, hue = -42f, sat = 1.30f, bright = -6f, tint = 0xFF064E3B, tintA = 0.26f, scale = 1.16f),
            galaxyItem("galaxy_sombrero_blue", "Cobalt Sombrero", WallpaperBaseArt.GALAXY_EMERALD, 0xFF0EA5E9, 0xFF6366F1, hue = 22f, sat = 1.24f, bright = -8f, tint = 0xFF1E3A8A, tintA = 0.26f, mirror = true, overlay = WallpaperOverlayStyle.EVENT_HORIZON),
            galaxyItem("galaxy_plum_spiral", "Plum Stardust", WallpaperBaseArt.GALAXY_CRIMSON, 0xFFA855F7, 0xFFEC4899, hue = -62f, sat = 1.24f, bright = -10f, tint = 0xFF581C87, tintA = 0.28f, mirror = true),
            galaxyItem("galaxy_electric_arms", "Electric Spiral", WallpaperBaseArt.GALAXY_EMERALD, 0xFF3B82F6, 0xFF00E5FF, hue = 48f, sat = 1.38f, tint = 0xFF172554, tintA = 0.24f, overlay = WallpaperOverlayStyle.STARS),
            galaxyItem("galaxy_deep_triangulum", "Triangulum Deep", WallpaperBaseArt.GALAXY_ANDROMEDA, 0xFF818CF8, 0xFFF472B6, hue = -26f, sat = 1.18f, bright = -12f, tint = 0xFF0F172A, tintA = 0.30f, mirror = true, scale = 1.15f)
        )

        // ── 20 MILKY WAY WALLPAPERS & THEMES (8K Ultra HD) ──────────────────────
        private val milkyWayEntries: List<AppWallpaper> = listOf(
            milkyWayItem("mw_golden_core", "Golden Core Reflection", WallpaperBaseArt.MILKYWAY_CORE, 0xFFF59E0B, 0xFF38BDF8, isHero = true, overlay = WallpaperOverlayStyle.STARS),
            milkyWayItem("mw_aurora_peaks", "Aurora Alpine Band", WallpaperBaseArt.MILKYWAY_AURORA, 0xFF14B8A6, 0xFF34D399, isHero = true, overlay = WallpaperOverlayStyle.AURORA),
            milkyWayItem("mw_canyon_arch", "Red Canyon Arch", WallpaperBaseArt.MILKYWAY_DESERT, 0xFFA855F7, 0xFFF97316, isHero = true, overlay = WallpaperOverlayStyle.STARS),
            milkyWayItem("mw_sapphire_rift", "Sapphire Dark Rift", WallpaperBaseArt.MILKYWAY_CORE, 0xFF3B82F6, 0xFF60A5FA, hue = -168f, sat = 1.18f, tint = 0xFF1E3A8A, tintA = 0.24f, mirror = true, overlay = WallpaperOverlayStyle.STARS),
            milkyWayItem("mw_emerald_ridge", "Emerald Ridge Glow", WallpaperBaseArt.MILKYWAY_AURORA, 0xFF10B981, 0xFF2DD4BF, hue = -18f, sat = 1.30f, tint = 0xFF065F46, tintA = 0.22f, mirror = true, scale = 1.08f),
            milkyWayItem("mw_violet_desert", "Amethyst Desert Sky", WallpaperBaseArt.MILKYWAY_DESERT, 0xFF8B5CF6, 0xFFC084FC, hue = -26f, sat = 1.28f, tint = 0xFF4C1D95, tintA = 0.26f, mirror = true, scale = 1.10f),
            milkyWayItem("mw_amber_mirror", "Amber Mirror Lake", WallpaperBaseArt.MILKYWAY_CORE, 0xFFEA580C, 0xFFFBBF24, hue = 14f, sat = 1.32f, tint = 0xFF7C2D12, tintA = 0.20f, scale = 1.12f),
            milkyWayItem("mw_cyan_glacier", "Cyan Glacier Sky", WallpaperBaseArt.MILKYWAY_AURORA, 0xFF06B6D4, 0xFF38BDF8, hue = 22f, sat = 1.24f, tint = 0xFF0C4A6E, tintA = 0.22f, scale = 1.12f, overlay = WallpaperOverlayStyle.STARS),
            milkyWayItem("mw_crimson_horizon", "Crimson Star Canyon", WallpaperBaseArt.MILKYWAY_DESERT, 0xFFEF4444, 0xFFF43F5E, hue = 32f, sat = 1.32f, bright = -6f, tint = 0xFF7F1D1D, tintA = 0.24f, scale = 1.14f),
            milkyWayItem("mw_obsidian_band", "Obsidian Galactic Band", WallpaperBaseArt.MILKYWAY_CORE, 0xFF64748B, 0xFF94A3B8, hue = 0f, sat = 0.20f, bright = -22f, tint = 0xFF020617, tintA = 0.36f, overlay = WallpaperOverlayStyle.STARS),
            milkyWayItem("mw_indigo_aurora", "Indigo Aurora Arc", WallpaperBaseArt.MILKYWAY_AURORA, 0xFF6366F1, 0xFF818CF8, hue = 58f, sat = 1.26f, bright = -8f, tint = 0xFF1E1B4B, tintA = 0.28f, mirror = true, overlay = WallpaperOverlayStyle.AURORA),
            milkyWayItem("mw_rose_dunes", "Rose Dusk Dunes", WallpaperBaseArt.MILKYWAY_DESERT, 0xFFEC4899, 0xFFFB7185, hue = -48f, sat = 1.25f, tint = 0xFF831843, tintA = 0.24f, overlay = WallpaperOverlayStyle.STARS),
            milkyWayItem("mw_copper_summit", "Copper Summit Band", WallpaperBaseArt.MILKYWAY_CORE, 0xFFF97316, 0xFFF59E0B, hue = 22f, sat = 1.26f, bright = -10f, tint = 0xFF78350F, tintA = 0.26f, mirror = true, scale = 1.10f),
            milkyWayItem("mw_mint_night", "Mint Polar Sky", WallpaperBaseArt.MILKYWAY_AURORA, 0xFF34D399, 0xFF67E8F9, hue = -36f, sat = 1.18f, bright = 2f, tint = 0xFF047857, tintA = 0.18f, scale = 1.14f),
            milkyWayItem("mw_gold_mesa", "Golden Mesa Stars", WallpaperBaseArt.MILKYWAY_DESERT, 0xFFEAB308, 0xFFF97316, hue = 68f, sat = 1.30f, tint = 0xFF92400E, tintA = 0.22f, mirror = true, scale = 1.08f),
            milkyWayItem("mw_teal_reflection", "Teal Star Reflection", WallpaperBaseArt.MILKYWAY_CORE, 0xFF0D9488, 0xFF22D3EE, hue = -124f, sat = 1.22f, tint = 0xFF134E4A, tintA = 0.24f, scale = 1.14f),
            milkyWayItem("mw_violet_aurora", "Violet Northern Band", WallpaperBaseArt.MILKYWAY_AURORA, 0xFFA855F7, 0xFFEC4899, hue = 96f, sat = 1.26f, bright = -6f, tint = 0xFF581C87, tintA = 0.26f, overlay = WallpaperOverlayStyle.AURORA),
            milkyWayItem("mw_midnight_mesa", "Midnight Mesa", WallpaperBaseArt.MILKYWAY_DESERT, 0xFF38BDF8, 0xFF6366F1, hue = -96f, sat = 1.15f, bright = -14f, tint = 0xFF020617, tintA = 0.34f, overlay = WallpaperOverlayStyle.CRESCENT_GLOW),
            milkyWayItem("mw_silver_arch", "Silver Galactic Arch", WallpaperBaseArt.MILKYWAY_CORE, 0xFF94A3B8, 0xFF60A5FA, hue = 0f, sat = 0.32f, bright = -6f, tint = 0xFF0F172A, tintA = 0.22f, mirror = true),
            milkyWayItem("mw_cobalt_aurora", "Cobalt Star Valley", WallpaperBaseArt.MILKYWAY_AURORA, 0xFF2563EB, 0xFF38BDF8, hue = 42f, sat = 1.32f, bright = -10f, tint = 0xFF172554, tintA = 0.28f, mirror = true, scale = 1.12f)
        )

        val entries: List<AppWallpaper> = buildList(161) {
            add(DEFAULT)
            addAll(natureEntries)
            addAll(oceanEntries)
            addAll(beachEntries)
            addAll(spaceEntries)
            addAll(moonEntries)
            addAll(blackHoleEntries)
            addAll(galaxyEntries)
            addAll(milkyWayEntries)
        }

        private val byIdMap: Map<String, AppWallpaper> = entries.associateBy { it.id }

        private val byCategoryMap: Map<WallpaperCategory, List<AppWallpaper>> =
            WallpaperCategory.entries.associateWith { cat ->
                if (cat == WallpaperCategory.ALL) entries
                else entries.filter { it.category == cat }
            }

        fun fromId(id: String?): AppWallpaper = byIdMap[id] ?: DEFAULT

        fun listForCategory(category: WallpaperCategory): List<AppWallpaper> =
            byCategoryMap[category] ?: entries

        fun countForCategory(category: WallpaperCategory): Int =
            listForCategory(category).size

        private fun natureItem(
            id: String,
            title: String,
            base: WallpaperBaseArt,
            accent: Long,
            secondary: Long,
            hue: Float = 0f,
            sat: Float = 1.0f,
            bright: Float = 0f,
            tint: Long = 0x00000000L,
            tintA: Float = 0f,
            overlay: WallpaperOverlayStyle = WallpaperOverlayStyle.NONE,
            mirror: Boolean = false,
            scale: Float = 1.0f,
            isHero: Boolean = false
        ) = AppWallpaper(
            id = id,
            title = title,
            subtitle = "Nature • 8K Ultra HD Theme",
            category = WallpaperCategory.NATURE,
            accentHex = accent,
            secondaryAccentHex = secondary,
            baseArt = base,
            hueShiftDeg = hue,
            saturation = sat,
            brightness = bright,
            tintHex = tint,
            tintAlpha = tintA,
            overlayStyle = overlay,
            mirrorX = mirror,
            scale = scale,
            isHeroOriginal = isHero
        )

        private fun oceanItem(
            id: String,
            title: String,
            base: WallpaperBaseArt,
            accent: Long,
            secondary: Long,
            hue: Float = 0f,
            sat: Float = 1.0f,
            bright: Float = 0f,
            tint: Long = 0x00000000L,
            tintA: Float = 0f,
            overlay: WallpaperOverlayStyle = WallpaperOverlayStyle.NONE,
            mirror: Boolean = false,
            scale: Float = 1.0f,
            isHero: Boolean = false
        ) = AppWallpaper(
            id = id,
            title = title,
            subtitle = "Ocean • 8K Ultra HD Theme",
            category = WallpaperCategory.OCEAN,
            accentHex = accent,
            secondaryAccentHex = secondary,
            baseArt = base,
            hueShiftDeg = hue,
            saturation = sat,
            brightness = bright,
            tintHex = tint,
            tintAlpha = tintA,
            overlayStyle = overlay,
            mirrorX = mirror,
            scale = scale,
            isHeroOriginal = isHero
        )

        private fun spaceItem(
            id: String,
            title: String,
            base: WallpaperBaseArt,
            accent: Long,
            secondary: Long,
            hue: Float = 0f,
            sat: Float = 1.0f,
            bright: Float = 0f,
            tint: Long = 0x00000000L,
            tintA: Float = 0f,
            overlay: WallpaperOverlayStyle = WallpaperOverlayStyle.NONE,
            mirror: Boolean = false,
            scale: Float = 1.0f,
            isHero: Boolean = false
        ) = AppWallpaper(
            id = id,
            title = title,
            subtitle = "Space • 8K Ultra HD Theme",
            category = WallpaperCategory.SPACE,
            accentHex = accent,
            secondaryAccentHex = secondary,
            baseArt = base,
            hueShiftDeg = hue,
            saturation = sat,
            brightness = bright,
            tintHex = tint,
            tintAlpha = tintA,
            overlayStyle = overlay,
            mirrorX = mirror,
            scale = scale,
            isHeroOriginal = isHero
        )

        private fun moonItem(
            id: String,
            title: String,
            base: WallpaperBaseArt,
            accent: Long,
            secondary: Long,
            hue: Float = 0f,
            sat: Float = 1.0f,
            bright: Float = 0f,
            tint: Long = 0x00000000L,
            tintA: Float = 0f,
            overlay: WallpaperOverlayStyle = WallpaperOverlayStyle.NONE,
            mirror: Boolean = false,
            scale: Float = 1.0f,
            isHero: Boolean = false
        ) = AppWallpaper(
            id = id,
            title = title,
            subtitle = "Moon • 8K Ultra HD Theme",
            category = WallpaperCategory.MOON,
            accentHex = accent,
            secondaryAccentHex = secondary,
            baseArt = base,
            hueShiftDeg = hue,
            saturation = sat,
            brightness = bright,
            tintHex = tint,
            tintAlpha = tintA,
            overlayStyle = overlay,
            mirrorX = mirror,
            scale = scale,
            isHeroOriginal = isHero
        )

        private fun bhItem(
            id: String,
            title: String,
            base: WallpaperBaseArt,
            accent: Long,
            secondary: Long,
            hue: Float = 0f,
            sat: Float = 1.0f,
            bright: Float = 0f,
            tint: Long = 0x00000000L,
            tintA: Float = 0f,
            overlay: WallpaperOverlayStyle = WallpaperOverlayStyle.NONE,
            mirror: Boolean = false,
            scale: Float = 1.0f,
            isHero: Boolean = false
        ) = AppWallpaper(
            id = id,
            title = title,
            subtitle = "Black Hole • 8K Ultra HD Theme",
            category = WallpaperCategory.BLACK_HOLE,
            accentHex = accent,
            secondaryAccentHex = secondary,
            baseArt = base,
            hueShiftDeg = hue,
            saturation = sat,
            brightness = bright,
            tintHex = tint,
            tintAlpha = tintA,
            overlayStyle = overlay,
            mirrorX = mirror,
            scale = scale,
            isHeroOriginal = isHero
        )

        private fun galaxyItem(
            id: String,
            title: String,
            base: WallpaperBaseArt,
            accent: Long,
            secondary: Long,
            hue: Float = 0f,
            sat: Float = 1.0f,
            bright: Float = 0f,
            tint: Long = 0x00000000L,
            tintA: Float = 0f,
            overlay: WallpaperOverlayStyle = WallpaperOverlayStyle.NONE,
            mirror: Boolean = false,
            scale: Float = 1.0f,
            isHero: Boolean = false
        ) = AppWallpaper(
            id = id,
            title = title,
            subtitle = "Galaxy • 8K Ultra HD Theme",
            category = WallpaperCategory.GALAXY,
            accentHex = accent,
            secondaryAccentHex = secondary,
            baseArt = base,
            hueShiftDeg = hue,
            saturation = sat,
            brightness = bright,
            tintHex = tint,
            tintAlpha = tintA,
            overlayStyle = overlay,
            mirrorX = mirror,
            scale = scale,
            isHeroOriginal = isHero
        )

        private fun milkyWayItem(
            id: String,
            title: String,
            base: WallpaperBaseArt,
            accent: Long,
            secondary: Long,
            hue: Float = 0f,
            sat: Float = 1.0f,
            bright: Float = 0f,
            tint: Long = 0x00000000L,
            tintA: Float = 0f,
            overlay: WallpaperOverlayStyle = WallpaperOverlayStyle.NONE,
            mirror: Boolean = false,
            scale: Float = 1.0f,
            isHero: Boolean = false
        ) = AppWallpaper(
            id = id,
            title = title,
            subtitle = "Milky Way • 8K Ultra HD Theme",
            category = WallpaperCategory.MILKY_WAY,
            accentHex = accent,
            secondaryAccentHex = secondary,
            baseArt = base,
            hueShiftDeg = hue,
            saturation = sat,
            brightness = bright,
            tintHex = tint,
            tintAlpha = tintA,
            overlayStyle = overlay,
            mirrorX = mirror,
            scale = scale,
            isHeroOriginal = isHero
        )

        private fun beachItem(
            id: String,
            title: String,
            base: WallpaperBaseArt,
            accent: Long,
            secondary: Long,
            hue: Float = 0f,
            sat: Float = 1.0f,
            bright: Float = 0f,
            tint: Long = 0x00000000L,
            tintA: Float = 0f,
            overlay: WallpaperOverlayStyle = WallpaperOverlayStyle.NONE,
            mirror: Boolean = false,
            scale: Float = 1.0f,
            isHero: Boolean = false
        ) = AppWallpaper(
            id = id,
            title = title,
            subtitle = "Beach • 8K Ultra HD Theme",
            category = WallpaperCategory.BEACH,
            accentHex = accent,
            secondaryAccentHex = secondary,
            baseArt = base,
            hueShiftDeg = hue,
            saturation = sat,
            brightness = bright,
            tintHex = tint,
            tintAlpha = tintA,
            overlayStyle = overlay,
            mirrorX = mirror,
            scale = scale,
            isHeroOriginal = isHero
        )
    }
}
