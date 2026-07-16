package com.example.ui

data class QuizQuestion(
    val questionText: String,
    val options: List<String>,
    val correctOption: String,
    val audioClue: String,
    val visualClue: String
)

object QuizData {
    val level1Questions = listOf(
        QuizQuestion(
            questionText = "ما هو الحرف الذي يبدأ به صوت كلمة 'أَسَد'؟",
            options = listOf("بَـ", "أَ", "تَـ"),
            correctOption = "أَ",
            audioClue = "أَ - سَ - دْ",
            visualClue = "🦁 أسد شجاع"
        ),
        QuizQuestion(
            questionText = "أيّ من الحروف التالية ينطق مع حركة الضّمّة 'بُـ'؟",
            options = listOf("بَـ", "بِـ", "بُـ"),
            correctOption = "بُـ",
            audioClue = "بُـ - بُـ - بُـ",
            visualClue = "🦉 بومة ذكية"
        ),
        QuizQuestion(
            questionText = "ما هو الحرف الأول في كلمة 'تُفَّاحَة'؟",
            options = listOf("ب", "ت", "ث"),
            correctOption = "ت",
            audioClue = "تُـ - فَّ - ا - حَ - ة",
            visualClue = "🍎 تفاحة لذيذة"
        ),
        QuizQuestion(
            questionText = "كيف يُكتب حرف الجيم في أول الكلمة كما في 'جَمَل'؟",
            options = listOf("ج", "ـجـ", "جـ"),
            correctOption = "جـ",
            audioClue = "جَـ - مَ - لْ",
            visualClue = "🐪 جمل صبور"
        ),
        QuizQuestion(
            questionText = "ما هي الكلمة التي تبدأ بصوت الكسرة لحرف الراء 'رِ'؟",
            options = listOf("رُمَّان", "رِيشَة", "رَجُل"),
            correctOption = "رِيشَة",
            audioClue = "رِ - ي - شَ - ة",
            visualClue = "🪶 ريشة خفيفة"
        )
    )

    val level2Questions = listOf(
        QuizQuestion(
            questionText = "رتّب الأحرف المبعثرة (جَ - زَ - رَ) لتكوين كلمة مفيدة:",
            options = listOf("زَرَج", "جَزَر", "رَجَز"),
            correctOption = "جَزَر",
            audioClue = "جَـ - زَ - رٌ",
            visualClue = "🥕 جزر يقوي النظر"
        ),
        QuizQuestion(
            questionText = "ما هي الكلمة الصحيحة التي تعبّر عن أداة الكتابة هذه؟",
            options = listOf("كِتَابٌ", "قَلَمٌ", "مَكْتَبٌ"),
            correctOption = "قَلَمٌ",
            audioClue = "قَـ - لَ - مٌ",
            visualClue = "✏️ قلم الرصاص السحري"
        ),
        QuizQuestion(
            questionText = "رتّب الحروف التالية لتصنع مكان عيشنا الدافئ (بَ - يْ - تِ):",
            options = listOf("بَيْت", "يَتِب", "تَيْب"),
            correctOption = "بَيْت",
            audioClue = "بَـ - يْ - تٌ",
            visualClue = "🏡 بيت جميل وصغير"
        ),
        QuizQuestion(
            questionText = "من هو ملك الغابة القوي الذي يبدأ بحرف الألف؟",
            options = listOf("نَمِرٌ", "أَسَدٌ", "فِيلٌ"),
            correctOption = "أَسَدٌ",
            audioClue = "أَ - سَ - دٌ",
            visualClue = "👑 ملك الغابة الرهيب"
        ),
        QuizQuestion(
            questionText = "أحرف كلمة 'كَتَبَ' بالترتيب الصحيح هي:",
            options = listOf("ك - ت - ب", "ك - ت - م", "ق - ت - ب"),
            correctOption = "ك - ت - ب",
            audioClue = "كَـ - تَـ - بَ",
            visualClue = "📚 يقرأ ويكتب بنشاط"
        )
    )

    val level3Questions = listOf(
        QuizQuestion(
            questionText = "أكمل الجملة السحرية التالية: أَنَا أُحِبُّ ______ .",
            options = listOf("الْكُرَةُ", "أَبِي وَأُمِّي", "الْمَكْتَبُ"),
            correctOption = "أَبِي وَأُمِّي",
            audioClue = "أَنَا أُحِبُّ أَبِي وَأُمِّي",
            visualClue = "❤️ عائلة سعيدة ومحبة"
        ),
        QuizQuestion(
            questionText = "رتّب الكلمات لتكوين جملة صحيحة: (الْوَلَدُ - كِتَاباً - يَقْرَأُ):",
            options = listOf("يَقْرَأُ الْوَلَدُ كِتَاباً", "كِتَاباً يَقْرَأُ الْوَلَدُ", "الْوَلَدُ كِتَاباً يَقْرَأُ"),
            correctOption = "يَقْرَأُ الْوَلَدُ كِتَاباً",
            audioClue = "يَقْرَأُ الْوَلَدُ كِتَاباً",
            visualClue = "📖 طفل ذكي يحب القراءة"
        ),
        QuizQuestion(
            questionText = "أي جملة تدل على لعب هذا الحيوان اللطيف؟",
            options = listOf("الْقِطُّ يَلْعَبُ بِالْكُرَةِ", "الْقِطُّ يَنَامُ فِي السَّرِيرِ", "الْقِطُّ يَأْكُلُ السَّمَكَ"),
            correctOption = "الْقِطُّ يَلْعَبُ بِالْكُرَةِ",
            audioClue = "الْقِطُّ يَلْعَبُ بِالْكُرَةِ",
            visualClue = "🐱 قطة مشاكسة تلعب"
        ),
        QuizQuestion(
            questionText = "أكمل الجملة التالية: الْكِتَابُ ______ الْمَكْتَبِ.",
            options = listOf("تَحْتَ", "فَوْقَ", "فِي"),
            correctOption = "فَوْقَ",
            audioClue = "الْكِتَابُ فَوْقَ الْمَكْتَبِ",
            visualClue = "📙 كتاب موضوع في مكانه"
        ),
        QuizQuestion(
            questionText = "أي جملة تدل على النشاط والذهاب للتعلم في الصباح؟",
            options = listOf("أَذْهَبُ إِلَى الْمَدْرَسَةِ صَبَاحاً", "أَذْهَبُ إِلَى النَّوْمِ مُبَكِّراً", "أَذْهَبُ إِلَى الْحَدِيقَةِ لِلَّعِبِ"),
            correctOption = "أَذْهَبُ إِلَى الْمَدْرَسَةِ صَبَاحاً",
            audioClue = "أَذْهَبُ إِلَى الْمَدْرَسَةِ صَبَاحاً",
            visualClue = "🎒 تلميذ نشيط بحقيبة زاهية"
        )
    )
}
