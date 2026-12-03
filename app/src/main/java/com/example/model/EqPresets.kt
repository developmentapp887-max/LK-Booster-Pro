package com.example.model

enum class EqPresetIcon {
    FLAT,
    BASS,
    SUB,
    ROCK,
    POP,
    HIPHOP,
    JAZZ,
    CLASSICAL,
    PIANO,
    VOCAL,
    DANCE,
    ACOUSTIC,
    CUSTOM
}

data class EqPresetDefinition(
    val name: String,
    val icon: EqPresetIcon,
    // 5-band normalized curve [-1.0 .. +1.0] mapped smoothly across any hardware band count
    val curve: List<Float>,
    val suggestedBass: Int = 0,
    val suggestedSurround: Int = 0
)

object EqPresetCatalog {
    val allPresets: List<EqPresetDefinition> = listOf(
        EqPresetDefinition("Normal", EqPresetIcon.FLAT, listOf(0f, 0f, 0f, 0f, 0f), 0, 0),
        EqPresetDefinition("Flat", EqPresetIcon.FLAT, listOf(0f, 0f, 0f, 0f, 0f), 0, 0),
        EqPresetDefinition("Bass", EqPresetIcon.BASS, listOf(0.85f, 0.55f, 0.05f, -0.1f, -0.15f), 80, 15),
        EqPresetDefinition("Balanced", EqPresetIcon.FLAT, listOf(0.2f, 0.1f, 0.15f, 0.15f, 0.25f), 25, 25),
        EqPresetDefinition("Sub Deep", EqPresetIcon.SUB, listOf(1.0f, 0.7f, 0.1f, 0f, 0.1f), 95, 20),
        EqPresetDefinition("Bass Cut", EqPresetIcon.BASS, listOf(-0.75f, -0.45f, 0.1f, 0.25f, 0.35f), 0, 10),
        EqPresetDefinition("Vocal", EqPresetIcon.VOCAL, listOf(-0.25f, -0.1f, 0.65f, 0.55f, 0.15f), 10, 20),
        EqPresetDefinition("Rock", EqPresetIcon.ROCK, listOf(0.65f, 0.3f, -0.15f, 0.35f, 0.7f), 55, 35),
        EqPresetDefinition("Heavy Metal", EqPresetIcon.ROCK, listOf(0.75f, 0.25f, 0.15f, 0.6f, 0.85f), 65, 30),
        EqPresetDefinition("Pop", EqPresetIcon.POP, listOf(-0.15f, 0.35f, 0.6f, 0.45f, 0.2f), 30, 30),
        EqPresetDefinition("Anime", EqPresetIcon.POP, listOf(0.3f, 0.2f, 0.45f, 0.55f, 0.65f), 35, 45),
        EqPresetDefinition("Hip Hop", EqPresetIcon.HIPHOP, listOf(0.9f, 0.55f, 0.05f, 0.2f, 0.45f), 85, 25),
        EqPresetDefinition("R&B", EqPresetIcon.HIPHOP, listOf(0.7f, 0.45f, -0.1f, 0.25f, 0.4f), 70, 35),
        EqPresetDefinition("Jazz", EqPresetIcon.JAZZ, listOf(0.45f, 0.25f, -0.15f, 0.3f, 0.5f), 30, 40),
        EqPresetDefinition("Blues", EqPresetIcon.JAZZ, listOf(0.4f, 0.35f, 0.2f, 0.1f, 0.35f), 35, 25),
        EqPresetDefinition("Classical", EqPresetIcon.CLASSICAL, listOf(0.55f, 0.35f, -0.1f, 0.35f, 0.6f), 20, 45),
        EqPresetDefinition("Piano", EqPresetIcon.PIANO, listOf(0.25f, 0.3f, 0.4f, 0.35f, 0.5f), 15, 30),
        EqPresetDefinition("Country", EqPresetIcon.ACOUSTIC, listOf(0.25f, 0.15f, 0.35f, 0.4f, 0.3f), 20, 20),
        EqPresetDefinition("Folk", EqPresetIcon.ACOUSTIC, listOf(0.2f, 0.15f, 0.3f, 0.35f, 0.45f), 15, 20),
        EqPresetDefinition("Acoustic", EqPresetIcon.ACOUSTIC, listOf(0.4f, 0.2f, 0.35f, 0.45f, 0.5f), 25, 30),
        EqPresetDefinition("Latin", EqPresetIcon.DANCE, listOf(0.55f, 0.2f, -0.1f, 0.25f, 0.55f), 50, 35),
        EqPresetDefinition("Dance", EqPresetIcon.DANCE, listOf(0.8f, 0.5f, 0.1f, 0.3f, 0.65f), 75, 50),
        EqPresetDefinition("Electronic", EqPresetIcon.DANCE, listOf(0.85f, 0.45f, 0.05f, 0.35f, 0.75f), 80, 55)
    )

    fun mapCurveToBandCount(curve: List<Float>, bandCount: Int, minMb: Int, maxMb: Int): List<Int> {
        if (bandCount <= 0) return emptyList()
        if (curve.isEmpty()) return List(bandCount) { 0 }
        return (0 until bandCount).map { idx ->
            val pos = if (bandCount == 1) 0f else idx.toFloat() / (bandCount - 1).toFloat()
            val scaled = pos * (curve.size - 1)
            val lowIdx = scaled.toInt().coerceIn(0, curve.lastIndex)
            val highIdx = (lowIdx + 1).coerceIn(0, curve.lastIndex)
            val frac = scaled - lowIdx
            val norm = curve[lowIdx] * (1f - frac) + curve[highIdx] * frac
            val targetMb = if (norm >= 0f) {
                (norm * maxMb).toInt()
            } else {
                (-norm * minMb).toInt()
            }
            targetMb.coerceIn(minMb, maxMb)
        }
    }
}
