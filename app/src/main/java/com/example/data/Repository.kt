package com.example.data

import android.util.Log
import com.example.api.*
import com.squareup.moshi.Moshi
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.withContext

class GameRepository(
    private val childProgressDao: ChildProgressDao,
    private val levelActivityDao: LevelActivityDao,
    private val moshi: Moshi = RetrofitClient.moshiInstance
) {
    val progressFlow: Flow<ChildProgress?> = childProgressDao.getProgressFlow()
    val activitiesFlow: Flow<List<LevelActivity>> = levelActivityDao.getAllActivitiesFlow()

    suspend fun getOrCreateProgress(): ChildProgress = withContext(Dispatchers.IO) {
        var progress = childProgressDao.getProgress()
        if (progress == null) {
            progress = ChildProgress()
            childProgressDao.insertOrUpdateProgress(progress)
        }
        progress
    }

    suspend fun saveProgress(progress: ChildProgress) = withContext(Dispatchers.IO) {
        childProgressDao.insertOrUpdateProgress(progress)
    }

    suspend fun addActivity(activity: LevelActivity) = withContext(Dispatchers.IO) {
        levelActivityDao.insertActivity(activity)
    }

    suspend fun clearActivities() = withContext(Dispatchers.IO) {
        levelActivityDao.clearActivities()
    }

    /**
     * Call Gemini API to analyze the child's progress and generate a highly personalized,
     * fun Arabic reading challenge featuring their favorite characters and aligned with their learning stage.
     */
    suspend fun generateAiChallenge(
        apiKey: String,
        selectedCharacter: String
    ): AiChallengeResponse = withContext(Dispatchers.IO) {
        // Fallback challenge just in case of any error or missing API key
        val localFallback = getLocalFallbackChallenge(selectedCharacter)

        if (apiKey.isBlank() || apiKey == "MY_GEMINI_API_KEY") {
            Log.e("GameRepository", "Gemini API key is blank or placeholder, using offline local fallback.")
            return@withContext localFallback
        }

        val currentProgress = childProgressDao.getProgress() ?: ChildProgress()
        val recentActivities = levelActivityDao.getAllActivities().take(10)

        // Construct history context
        val activitiesContext = if (recentActivities.isEmpty()) {
            "لم يقم الطفل بأي تحديات سابقة بعد. هذه هي البداية!"
        } else {
            recentActivities.joinToString("\n") { act ->
                "- التحدي: ${act.activityName}، المستوى: ${act.levelIndex}، النتيجة: ${if (act.isCorrect) "صحيحة" else "خاطئة"}"
            }
        }

        val levelDescription = when (currentProgress.currentLevel) {
            1 -> "المستوى 1: الحروف الهجائية وأصواتها وحركاتها الفتحة والضمة والكسرة."
            2 -> "المستوى 2: تركيب ونطق الكلمات الثلاثية والرباعية البسيطة."
            else -> "المستوى 3: قراءة الجمل البسيطة والممتعة."
        }

        val systemPrompt = """
            أنت مصمم مناهج تعليمية ذكي ومعلم لغة عربية خبير للأطفال بعمر 6 سنوات.
            تقوم بتحليل مستوى تقدم الطفل في قراءة الحروف والكلمات العربية، وتصميم تحدٍ تفاعلي مخصص وممتع له بأسلوب شخصيته المفضلة لكي يتشجع ويزداد تعلقه بالقراءة.
            
            الشخصية المفضلة المختارة حالياً: $selectedCharacter
            ملاحظة عن الشخصيات وأسلوب كلامها:
            - "مون نايت" (Marvel's Moon Knight): بطل خارق غامض يحمي الضعفاء، يتحدث بشجاعة وقوة ويدعو الطفل ليكون بطلاً معه ("بطل الضوء").
            - "مايكل جاكسون" (Michael Jackson): ملك البوب، يتحدث بإيقاع ونشاط وحماس وحركات راقصة شهيرة مثل (أووو!، هيا بنا!، امشِ على القمر!).
            - "ماريو" (Super Mario) أو "سونيك": بطل ألعاب الفيديو المغامر، يتحدث بنشاط وتحدي وقفزات وجمع للعملات الذهبية والنجوم لمواجهة الأشرار.
            
            يجب أن تكون النتيجة بتنسيق JSON حصراً وصالحاً ومطابقاً للنموذج التالي بدون أي علامات نصية إضافية أو اختصارات خارج كود الـ JSON:
            {
              "characterName": "اسم الشخصية باللغة العربية",
              "characterGreeting": "رسالة تشجيعية حماسية ومضحكة بصوت وبأسلوب الشخصية المفضلة المختارة باللغة العربية تشجعه على بدء التحدي",
              "targetWordOrPhrase": "الحرف أو الكلمة أو الجملة العربية المستهدفة للطفل لقراءتها، مع تشكيل الحروف لكي يسهل نطقها",
              "soundGuidingText": "إرشادات تهجئة مبسطة للطفل لنطق الأحرف معاً، مثل (بَـ - رَ - كَـ) أو (مَ - ا - رِ - ي - و)",
              "levelType": ${currentProgress.currentLevel},
              "questionPrompt": "السؤال أو التوجيه بلهجة تفاعلية حماسية (مثال: اقرأ هذه الكلمة السحرية ليقفز ماريو فوق العقبة!)",
              "rewardDetails": "مكافأة خيالية مضحكة من الشخصية للطفل عند النجاح (مثال: ستحصل على رقصة قمرية مميزة معي مع 20 نجمة!)"
            }
        """.trimIndent()

        val userPrompt = """
            معلومات الطفل:
            - الاسم: ${currentProgress.name} (عمره 6 سنوات)
            - عدد النجوم الحالية: ${currentProgress.stars}
            - المستوى التعليمي الحالي: $levelDescription
            
            سجل المحاولات الأخيرة للطفل لتحليل نقاط القوة والضعف:
            $activitiesContext
            
            الرجاء توليد التحدي المخصص الفوري للطفل الآن، مع مراعاة أن يناسب عمره (6 سنوات) ومستواه الحالي بدقة عالية. اجعله ممتعاً ومرحاً جداً!
        """.trimIndent()

        val request = GenerateContentRequest(
            contents = listOf(
                Content(parts = listOf(Part(text = "$systemPrompt\n\n$userPrompt")))
            ),
            generationConfig = GenerationConfig(
                responseMimeType = "application/json",
                temperature = 0.8f
            )
        )

        try {
            val response = RetrofitClient.service.generateContent(apiKey, request)
            val jsonText = response.candidates?.firstOrNull()?.content?.parts?.firstOrNull()?.text
            if (!jsonText.isNullOrBlank()) {
                val adapter = moshi.adapter(AiChallengeResponse::class.java)
                val parsed = adapter.fromJson(jsonText)
                if (parsed != null) {
                    return@withContext parsed
                }
            }
            Log.e("GameRepository", "Failed to parse JSON response from Gemini, text was: $jsonText")
            localFallback
        } catch (e: Exception) {
            Log.e("GameRepository", "Error fetching AI challenge from Gemini", e)
            localFallback
        }
    }

    private fun getLocalFallbackChallenge(character: String): AiChallengeResponse {
        return when (character) {
            "مون نايت" -> AiChallengeResponse(
                characterName = "مون نايت",
                characterGreeting = "أهلاً بك يا بطل الضوء الشجاع! أنا فارس الليل مون نايت. قوى الهلال تحميك! هل أنت مستعد لتحدي القراءة السري لتكشف لنا الأسرار؟",
                targetWordOrPhrase = "قَمَرٌ جَمِيلٌ",
                soundGuidingText = "قَـ - مَـ - رٌ --- جَـ - مِـ - يـ - لٌ",
                levelType = 2,
                questionPrompt = "ساعد مون نايت في قراءة هذه الكلمة السرية المضيئة بضوء القمر لشحن قواه!",
                rewardDetails = "ستحصل على وسام فارس الهلال الذهبي و 15 نجمة براقة!"
            )
            "مايكل جاكسون" -> AiChallengeResponse(
                characterName = "مايكل جاكسون",
                characterGreeting = "أووو! (Hee-Hee!) أهلاً بك يا صديقي الصغير مودي الموهوب! حركاتي الراقصة وموسيقاي جاهزة للاحتفال بقراءتك الرائعة! هيا نقرأ معاً!",
                targetWordOrPhrase = "نَجْمٌ يَلْمَعُ",
                soundGuidingText = "نَـ - جْـ - مٌ --- يَـ - لْـ - مَـ - عُ",
                levelType = 2,
                questionPrompt = "اقرأ الكلمة لكي يقوم مايكل جاكسون بحركته الشهيرة (Moonwalk) لمسافة 5 أمتار!",
                rewardDetails = "رقصة قمرية سحرية مخصصة لك من ملك البوب و 20 نجمة حماسية!"
            )
            else -> AiChallengeResponse(
                characterName = "سوبر ماريو",
                characterGreeting = "إتس مي، ماريو! يا هووو! أهلاً بصديقي المغامر مودي! نحتاج إلى قوتك البطلة ومساعدتك في قراءة الكلمة لإنقاذ الأميرة من التنين باوزر!",
                targetWordOrPhrase = "قَفْزَةٌ عَالِيَةٌ",
                soundGuidingText = "قَـ - فْـ - زَ - ةٌ --- عَـ - ا - لِـ - يَـ - ةٌ",
                levelType = 2,
                questionPrompt = "ساعد ماريو في قراءة الكلمة لكي يقفز قفزة خارقة ويدمر قلعة باوزر!",
                rewardDetails = "صندوق ذهبي سري يحتوي على فطر النمو العملاق و 25 نجمة ذهبية!"
            )
        }
    }
}
