package com.example.data.model

import android.content.Context
import org.json.JSONObject

data class CharacterAnimationEntry(
    val glbIndex: Int,
    val id: String,
    val labelEn: String,
    val labelAr: String,
    val category: String,
    val categoryLabelEn: String,
    val categoryLabelAr: String,
    val state: String,
    val facialExpression: String,
    val handPose: String,
    val allowDuringAcademic: Boolean,
    val defaultDuration: Float,
    val loop: Boolean
)

data class AnimationCategoryInfo(
    val code: String,
    val labelEn: String,
    val labelAr: String
)

data class FacialExpressionProfile(
    val id: String,
    val label: String,
    val labelAr: String,
    val smile: Float,
    val frown: Float,
    val cheekSquint: Float,
    val browLift: Float,
    val mouthRestOpen: Float,
    val mouthRestO: Float,
    val noseTwitch: Float,
    val earPerk: Float,
    val winkRight: Float,
    val eyeGazeX: Float,
    val eyeGazeY: Float
)

data class CharacterAnimationCatalog(
    val totalCount: Int,
    val categories: List<AnimationCategoryInfo>,
    val facialExpressions: List<FacialExpressionProfile>,
    val animations: List<CharacterAnimationEntry>
) {
    private val byId = animations.associateBy { it.id }
    private val exprById = facialExpressions.associateBy { it.id }

    fun findById(id: String): CharacterAnimationEntry? = byId[id]

    fun findByGlbIndex(index: Int): CharacterAnimationEntry? =
        animations.firstOrNull { it.glbIndex == index }

    fun findExpression(id: String): FacialExpressionProfile? = exprById[id]

    fun pickAnimationForText(text: String): CharacterAnimationEntry? {
        val lower = text.lowercase()
        val targetId = when {
            lower.contains("شقلبة") || lower.contains("backflip") -> "Backflip_Enhanced"
            lower.contains("رقص") || lower.contains("dance") -> "Dance_Victory"
            lower.contains("قرد") || lower.contains("monkey") -> "Happy_Monkey"
            lower.contains("أحسنت") || lower.contains("ممتاز") || lower.contains("برافو") ||
                lower.contains("correct") || lower.contains("great") || lower.contains("bravo") -> "Celebrate_Correct_Answer"
            lower.contains("صفق") || lower.contains("clap") -> "Happy_Clap"
            lower.contains("أهلا") || lower.contains("مرحبا") || lower.contains("سلام") ||
                lower.contains("hello") || lower.contains("welcome") -> "Wave_Hello"
            lower.contains("وداع") || lower.contains("باي") || lower.contains("bye") -> "Wave_Goodbye"
            lower.contains("فكر") || lower.contains("لماذا") || lower.contains("think") -> "Think_HandOnChin"
            lower.contains("اسمع") || lower.contains("listen") -> "Listen_Attentive"
            lower.contains("سؤال") || lower.contains("ما هو") || lower.contains("question") -> "Ask_Student"
            lower.contains("خطوة") || lower.contains("أولاً") || lower.contains("ثانياً") ||
                lower.contains("step") -> "Explain_StepByStep"
            lower.contains("قصة") || lower.contains("تاريخ") || lower.contains("story") -> "Explain_Storytelling"
            lower.contains("ملخص") || lower.contains("خلاصة") || lower.contains("summary") -> "Explain_Summarize"
            lower.contains("تحية") || lower.contains("salute") -> "Salute"
            lower.contains("بطل") || lower.contains("hero") -> "Hero_Confident"
            else -> "Present_Lesson"
        }
        return findById(targetId) ?: animations.firstOrNull()
    }

    companion object {
        @Volatile
        private var cached: CharacterAnimationCatalog? = null

        fun loadFromAssets(context: Context): CharacterAnimationCatalog {
            cached?.let { return it }
            return synchronized(this) {
                cached?.let { return it }
                val jsonText = context.assets.open("models/character_animations.json")
                    .bufferedReader(Charsets.UTF_8)
                    .use { it.readText() }
                parseJson(jsonText).also { cached = it }
            }
        }

        fun parseJson(jsonText: String): CharacterAnimationCatalog {
            val root = JSONObject(jsonText)
            val catArr = root.getJSONArray("categories")
            val categories = buildList(catArr.length()) {
                for (i in 0 until catArr.length()) {
                    val obj = catArr.getJSONObject(i)
                    add(
                        AnimationCategoryInfo(
                            code = obj.getString("code"),
                            labelEn = obj.getString("labelEn"),
                            labelAr = obj.getString("labelAr")
                        )
                    )
                }
            }

            val exprArr = root.getJSONArray("facialExpressions")
            val expressions = buildList(exprArr.length()) {
                for (i in 0 until exprArr.length()) {
                    val obj = exprArr.getJSONObject(i)
                    add(
                        FacialExpressionProfile(
                            id = obj.getString("id"),
                            label = obj.getString("label"),
                            labelAr = obj.getString("labelAr"),
                            smile = obj.getDouble("smile").toFloat(),
                            frown = obj.getDouble("frown").toFloat(),
                            cheekSquint = obj.getDouble("cheekSquint").toFloat(),
                            browLift = obj.getDouble("browLift").toFloat(),
                            mouthRestOpen = obj.getDouble("mouthRestOpen").toFloat(),
                            mouthRestO = obj.getDouble("mouthRestO").toFloat(),
                            noseTwitch = obj.getDouble("noseTwitch").toFloat(),
                            earPerk = obj.getDouble("earPerk").toFloat(),
                            winkRight = obj.getDouble("winkRight").toFloat(),
                            eyeGazeX = obj.getDouble("eyeGazeX").toFloat(),
                            eyeGazeY = obj.getDouble("eyeGazeY").toFloat()
                        )
                    )
                }
            }

            val animArr = root.getJSONArray("animations")
            val animations = buildList(animArr.length()) {
                for (i in 0 until animArr.length()) {
                    val obj = animArr.getJSONObject(i)
                    add(
                        CharacterAnimationEntry(
                            glbIndex = obj.getInt("glbIndex"),
                            id = obj.getString("id"),
                            labelEn = obj.getString("labelEn"),
                            labelAr = obj.getString("labelAr"),
                            category = obj.getString("category"),
                            categoryLabelEn = obj.getString("categoryLabelEn"),
                            categoryLabelAr = obj.getString("categoryLabelAr"),
                            state = obj.getString("state"),
                            facialExpression = obj.getString("facialExpression"),
                            handPose = obj.getString("handPose"),
                            allowDuringAcademic = obj.getBoolean("allowDuringAcademic"),
                            defaultDuration = obj.getDouble("defaultDuration").toFloat(),
                            loop = obj.getBoolean("loop")
                        )
                    )
                }
            }

            return CharacterAnimationCatalog(
                totalCount = root.optInt("totalCount", animations.size),
                categories = categories,
                facialExpressions = expressions,
                animations = animations
            )
        }
    }
}
