package com.example.ui.theme

import androidx.compose.ui.graphics.Color

// Warm Playful Charcoal + Glowing Pastel Blob Character Palette
// Directly inspired by the soft dark bento reference & pastel character onboarding
val CharcoalCanvas = Color(0xFF19191C)      // Warm cozy deep charcoal background (alive, never dead flat black)
val CharcoalSurface = Color(0xFF242428)     // Elevated dark card / floating nav capsule
val CharcoalSurfaceHigh = Color(0xFF2E2E34) // Hover / chip container on dark
val CharcoalHairline = Color(0xFF3A3A42)    // Soft subtle divider on dark
val CharcoalInk = Color(0xFF1B1B1F)         // Crisp dark ink on white & pastel cards
val WarmWhite = Color(0xFFFFFFFF)           // Crisp white calendar, streak & contrast cards
val WarmOffWhite = Color(0xFFFAF8F6)        // Cozy Auth bottom sheet surface
val AuthSkyTint = Color(0xFFEBF6FF)         // Cheerful pastel icy blue auth backdrop
val MutedSlate = Color(0xFF71717A)          // Secondary text on light cards
val MutedMist = Color(0xFFA7A7B2)           // Secondary text on dark charcoal

// Glowing Buddy Character Gradients
val BuddyLavenderTop = Color(0xFF8B6CF7)
val BuddyLavenderMid = Color(0xFFC5B4FF)
val BuddyLavenderGlow = Color(0xFFF3EEFF)

val BuddyBlueTop = Color(0xFF1C6BFF)
val BuddyBlueBottom = Color(0xFF66A5FF)

val BuddyPinkTop = Color(0xFFFF5CA8)
val BuddyPinkMid = Color(0xFFFFB2D8)
val BuddyPinkGlow = Color(0xFFFFECF5)

val BuddyOrangeTop = Color(0xFFFF7F24)
val BuddyOrangeMid = Color(0xFFFFBC75)
val BuddyOrangeGlow = Color(0xFFFFF1E3)

val BuddyMintTop = Color(0xFF18BA71)
val BuddyMintLight = Color(0xFF6CE8AD)

val BuddyYellowTop = Color(0xFFFFCD2E)
val BuddyYellowLight = Color(0xFFFFEF9E)

val BuddySkyTop = Color(0xFF2AA2FF)
val BuddySkyLight = Color(0xFF91CEFF)

val BuddyCoralTop = Color(0xFFFF6E6E)
val BuddyCoralLight = Color(0xFFFFB6B6)

// Inline highlight pill tokens for expressive serif greetings
val PillPeach = Color(0xFFF8BA93)
val PillLavender = Color(0xFFE2C6FF)
val PillMint = Color(0xFFA9F0CB)
val PillSky = Color(0xFFB5DCFF)
val PillPink = Color(0xFFFFC1E0)
val PillYellow = Color(0xFFFFE98F)

// Error semantic
val ErrorCrimson = Color(0xFFE5385A)
val ErrorContainerLight = Color(0xFFFFE5EB)

// 3D Terrain Diorama stage (warm twilight indigo-charcoal with vivid glow)
val SkyStageTop = Color(0xFF181826)
val SkyStageBottom = Color(0xFF2A2438)
val MeadowTop = BuddyMintLight
val MeadowSide = BuddyMintTop
val SoilTop = Color(0xFF423C52)
val SoilDeep = Color(0xFF272333)

// Backward-compatible Brutal* / Collins* aliases mapped to the warm playful palette
// so every import stays compile-safe while adopting the joyful vibe automatically
val BrutalBlack = CharcoalInk
val BrutalWhite = WarmWhite
val BrutalCream = WarmOffWhite
val BrutalMutedInk = MutedSlate
val BrutalBorder = CharcoalHairline
val BrutalDarkSurface = CharcoalSurface
val BrutalMauve = BuddyPinkTop
val BrutalViolet = BuddyLavenderTop
val BrutalVioletDeep = Color(0xFF6A48E5)
val BrutalMagenta = BuddyPinkTop
val BrutalMagentaDeep = Color(0xFFE03D8C)
val BrutalLime = BuddyMintLight
val BrutalOlive = BuddyMintTop
val BrutalAmber = BuddyOrangeTop
val BrutalAmberDeep = Color(0xFFE06510)
val BrutalAcidSoft = PillMint
val BrutalBlush = PillPink
val BrutalLavender = PillLavender
val BrutalPeach = PillPeach

val CollinsCanvas = CharcoalCanvas
val CollinsSurface = CharcoalSurface
val CollinsPaper = WarmWhite
val CollinsInk = CharcoalInk
val CollinsMutedInk = MutedSlate
val CollinsSubtleInk = MutedMist
val CollinsHairline = CharcoalHairline
val CollinsLime = BuddyMintLight
val CollinsLimeMuted = PillMint
val CollinsLimeDeep = BuddyMintTop
val CharcoalVoid = CharcoalCanvas
val GraphiteCard = CharcoalSurface
val SlateRaised = CharcoalSurfaceHigh
val DeepBevel = CharcoalInk
val SteelLine = CharcoalHairline
val FrostWhite = WarmWhite
val CoolSlate = MutedMist
val DimSlate = CharcoalHairline
val ElectricCyan = BuddySkyTop
val CyanBevel = BuddyBlueTop
val CyanSoft = PillSky
val CoralPulse = BuddyOrangeTop
val CoralDeep = Color(0xFFD95E0E)
val CoralGlowBg = PillPeach
val TrophyGold = BuddyYellowTop
val GoldBevel = Color(0xFFD4A008)
val GoldSoft = PillYellow
val SignalMint = BuddyMintTop
val MintDeep = Color(0xFF0E8F54)
val MintGlowBg = PillMint
val VioletPulse = BuddyLavenderTop
val VioletDeep = Color(0xFF6443DB)
val VioletSoft = PillLavender
val SkyCream = WarmOffWhite
val CreamWarm = WarmOffWhite
val CloudWhite = WarmWhite
val CardRim = CharcoalHairline
val CardBevel = CharcoalInk
val BerryInk = CharcoalInk
val MutedPlum = MutedSlate
val SoftPlum = MutedMist
val CoralPop = BuddyOrangeTop
val CoralBevel = BuddyOrangeTop
val CoralSoft = PillPeach
val SkyPop = BuddySkyTop
val SkyBevel = BuddyBlueTop
val SkySoft = PillSky
val MintPop = BuddyMintTop
val MintBevel = BuddyMintTop
val MintSoft = PillMint
val SunnyPop = BuddyYellowTop
val SunnyBevel = BuddyYellowTop
val SunnySoft = PillYellow
val GrapePop = BuddyLavenderTop
val GrapeBevel = BuddyLavenderTop
val GrapeSoft = PillLavender
val CanvasBlack = CharcoalCanvas
val SurfaceLabs = CharcoalSurface
val SurfaceElevated = CharcoalSurfaceHigh
val SurfaceInput = CharcoalSurfaceHigh
val InkWhite = WarmWhite
val InkMuted = MutedMist
val InkDim = CharcoalInk
val InkSubtle = MutedSlate
val BorderSubtle = CharcoalHairline
val BorderOutline = CharcoalHairline
val ContentBlue = BuddyBlueTop
val ContentBlueDim = PillSky
val ContentSlate = MutedMist
val ErrorContainerDark = ErrorContainerLight
