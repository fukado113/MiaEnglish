package com.mia.sunnyenglish.domain

/**
 * Three developmental stages for MiA (from age 4 to 10):
 * - STAGE_4_5: Pre-reader, icon-first UI, lenient pronunciation threshold (>=50%)
 * - STAGE_6_7: Early reader, displays Phonics + Vietnamese meaning, threshold (>=70%)
 * - STAGE_8_10: Independent reader, displays full example sentence & sentence speaking, threshold (>=85%)
 */
enum class AgeStage(
    val code: Int,
    val labelVi: String,
    val passThreshold: Int
) {
    STAGE_4_5(1, "Chặng 1 (4–5 tuổi)", 50),
    STAGE_6_7(2, "Chặng 2 (6–7 tuổi)", 70),
    STAGE_8_10(3, "Chặng 3 (8–10 tuổi)", 85);

    companion object {
        fun fromCode(code: Int): AgeStage = entries.firstOrNull { it.code == code } ?: STAGE_4_5
    }
}
