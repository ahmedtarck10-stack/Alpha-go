package com.example.service

import android.content.Context
import com.example.data.model.Prep2Badge
import com.example.data.model.Prep2ChallengeType
import com.example.data.model.Prep2GameQuestion
import com.example.data.model.Prep2GameWorld

/**
 * Curriculum-grounded content for the Prep 2 History interactive game
 * («مغامرة تاريخ الحضارات» - الصف الثاني الإعدادي، الترم الأول - التاريخ فقط).
 * Every question and page hint maps 1:1 to `social_studies_prep2_t1.json`.
 */
object Prep2GameContentProvider {

    val worlds: List<Prep2GameWorld> = listOf(
        Prep2GameWorld(
            worldId = "world_1",
            worldNumber = 1,
            titleAr = "حضارات العراق وفينيقيا",
            titleEn = "Mesopotamia & Phoenicia",
            subtitleAr = "الوحدة الثانية: بلاد ما بين النهرين والمدن الفينيقية",
            subtitleEn = "Unit 2: Ancient Mesopotamia & Phoenicia",
            bookUnitLabelAr = "التاريخ • الشرق الأدنى",
            bookUnitLabelEn = "History • Near East",
            folderIds = listOf("prep2_ss_f04_u2_l1"),
            accentHex = 0xFFFFD18AL
        ),
        Prep2GameWorld(
            worldId = "world_2",
            worldNumber = 2,
            titleAr = "اليمن القديم والشرق الأقصى",
            titleEn = "Ancient Yemen, India & China",
            subtitleAr = "الوحدة الثانية: معين وسبأ وحمير والهند والصين",
            subtitleEn = "Unit 2: Yemen Kingdoms, India & China",
            bookUnitLabelAr = "التاريخ • اليمن وآسيا",
            bookUnitLabelEn = "History • Yemen & Far East",
            folderIds = listOf(
                "prep2_ss_f05_u2_l2",
                "prep2_ss_f06_u2_l3"
            ),
            accentHex = 0xFF4DD0E1L
        ),
        Prep2GameWorld(
            worldId = "world_3",
            worldNumber = 3,
            titleAr = "أمجاد الحضارة الإسلامية",
            titleEn = "Islamic Civilization & Scholars",
            subtitleAr = "الوحدة الثانية: نظم الحكم والإدارة والعلوم الإسلامية",
            subtitleEn = "Unit 2: Islamic Governance, Science & Egypt's Role",
            bookUnitLabelAr = "التاريخ • الحضارة الإسلامية",
            bookUnitLabelEn = "History • Islamic Era",
            folderIds = listOf("prep2_ss_f07_u2_l4"),
            accentHex = 0xFF34D399L
        ),
        Prep2GameWorld(
            worldId = "world_4",
            worldNumber = 4,
            titleAr = "من أثينا إلى الإسكندرية",
            titleEn = "Greece, Rome & Coptic Egypt",
            subtitleAr = "الوحدة الرابعة: اليونان والبطالمة والرومان والحقبة القبطية",
            subtitleEn = "Unit 4: Greece, Ptolemies, Rome & Coptic Era",
            bookUnitLabelAr = "التاريخ • الوحدة 4",
            bookUnitLabelEn = "History • Unit 4",
            folderIds = listOf("prep2_ss_f11_u4_l1", "prep2_ss_f12_u4_l2"),
            accentHex = 0xFFF472B6L
        )
    )

    val badgesCatalog: List<Prep2Badge> = listOf(
        Prep2Badge(
            id = "badge_first_star",
            titleAr = "نجمة البداية",
            titleEn = "First Star",
            descriptionAr = "حصلت على أول نجمة في مغامرة تاريخ تانية إعدادي",
            descriptionEn = "Earned your first star in Prep 2 History Adventure",
            emoji = "🌟"
        ),
        Prep2Badge(
            id = "badge_eurasia_geographer",
            titleAr = "مؤرخ الشرق الأدنى",
            titleEn = "Near East Historian",
            descriptionAr = "أتممت تحدي حضارات العراق وفينيقيا",
            descriptionEn = "Completed World 1 (Mesopotamia & Phoenicia)",
            emoji = "🏛️"
        ),
        Prep2Badge(
            id = "badge_silk_road_scholar",
            titleAr = "عالم طريق الحرير",
            titleEn = "Silk Road Scholar",
            descriptionAr = "أتممت تحدي اليمن القديم والهند والصين",
            descriptionEn = "Completed World 2 (Yemen, India & China)",
            emoji = "📜"
        ),
        Prep2Badge(
            id = "badge_eco_protector",
            titleAr = "باحث الحضارة الإسلامية",
            titleEn = "Islamic Era Scholar",
            descriptionAr = "أتممت تحدي الحضارة الإسلامية وعلمائها",
            descriptionEn = "Completed World 3 (Islamic Civilization)",
            emoji = "🕌"
        ),
        Prep2Badge(
            id = "badge_alexandria_historian",
            titleAr = "مؤرخ الإسكندرية",
            titleEn = "Alexandria Historian",
            descriptionAr = "أتممت تحدي الوحدة الرابعة (اليونان والرومان والقبطية)",
            descriptionEn = "Completed World 4 (Greece, Rome & Coptic Egypt)",
            emoji = "🏺"
        ),
        Prep2Badge(
            id = "badge_streak_master",
            titleAr = "شعلة الذكاء (5 متتالية)",
            titleEn = "5-Streak Master",
            descriptionAr = "أجبت 5 أسئلة متتالية إجابة صحيحة",
            descriptionEn = "Answered 5 questions correctly in a row",
            emoji = "🔥"
        ),
        Prep2Badge(
            id = "badge_eurasia_champion",
            titleAr = "بطل تاريخ تانية إعدادي",
            titleEn = "Prep 2 History Champion",
            descriptionAr = "جمعت 9 نجوم أو أكثر عبر عوالم التاريخ الأربعة",
            descriptionEn = "Collected 9+ stars across the 4 History worlds",
            emoji = "👑"
        )
    )

    val allQuestions: List<Prep2GameQuestion> = listOf(
        // -------------------- WORLD 1 (Mesopotamia & Phoenicia) --------------------
        Prep2GameQuestion(
            id = "p2g_w1_q1",
            worldId = "world_1",
            challengeType = Prep2ChallengeType.MULTIPLE_CHOICE,
            questionAr = "من القائد الذي أسس الدولة الأكادية ونجح في توحيد مدن بلاد العراق القديم لأول مرة؟",
            questionEn = "Which ruler founded the Akkadian Empire and first united Mesopotamia?",
            optionsAr = listOf("سرجون الأول", "حمورابي", "نبوخذنصر الثاني", "بطليموس الأول"),
            optionsEn = listOf("Sargon I", "Hammurabi", "Nebuchadnezzar II", "Ptolemy I"),
            correctIndex = 0,
            explanationAr = "استطاع الملك سرجون الأول توحيد بلاد العراق القديم تحت حكم الدولة الأكادية وعاصمتها أكد.",
            explanationEn = "King Sargon I united Mesopotamia under the Akkadian state.",
            bookPageRange = "ص 28 - 29",
            ragHintChunkId = "prep2_ss_c09_mesopotamia_states"
        ),
        Prep2GameQuestion(
            id = "p2g_w1_q2",
            worldId = "world_1",
            challengeType = Prep2ChallengeType.TRUE_FALSE,
            questionAr = "صواب أم خطأ: عُرفت الكتابة في بلاد العراق القديم بالكتابة «المسمارية» وكانت تُكتب على ألواح الطين.",
            questionEn = "True or False: Mesopotamian script was called Cuneiform and written on clay tablets.",
            optionsAr = listOf("صواب ✅", "خطأ ❌"),
            optionsEn = listOf("True ✅", "False ❌"),
            correctIndex = 0,
            explanationAr = "صواب؛ استخدم السومريون والبابليون الكتابة المسمارية على ألواح الطين اللين بأقلام تشبه المسمار.",
            explanationEn = "True! Cuneiform ('wedge-shaped') was pressed into clay tablets.",
            bookPageRange = "ص 30 - 31",
            ragHintChunkId = "prep2_ss_c10_mesopotamia_culture_egypt"
        ),
        Prep2GameQuestion(
            id = "p2g_w1_q3",
            worldId = "world_1",
            challengeType = Prep2ChallengeType.MULTIPLE_CHOICE,
            questionAr = "ما اسم المعابد المدرجة الضخمة التي شيدها العراقيون القدماء للعبادة وتتويج الملوك؟",
            questionEn = "What were the terraced temples built in ancient Mesopotamia called?",
            optionsAr = listOf("الزقورات", "الأهرامات", "المسلات", "الأكروبوليس"),
            optionsEn = listOf("Ziggurats", "Pyramids", "Obelisks", "Acropolis"),
            correctIndex = 0,
            explanationAr = "الزقورات هي المعابد المدرجة في بلاد ما بين النهرين، وقد تأثرت العمارة العراقية والمصرية ببعضها.",
            explanationEn = "Ziggurats were the monumental stepped temples of Mesopotamia.",
            bookPageRange = "ص 30 - 31",
            ragHintChunkId = "prep2_ss_c10_mesopotamia_culture_egypt"
        ),
        Prep2GameQuestion(
            id = "p2g_w1_q4",
            worldId = "world_1",
            challengeType = Prep2ChallengeType.MULTIPLE_CHOICE,
            questionAr = "من الملك الكلداني (البابلي الثاني) الذي أنشأ حدائق بابل المعلقة إحدى عجائب الدنيا السبع القديمة؟",
            questionEn = "Which Chaldean king built the Hanging Gardens of Babylon?",
            optionsAr = listOf("نبوخذنصر الثاني", "سرجون الأول", "حمورابي", "سنفرو"),
            optionsEn = listOf("Nebuchadnezzar II", "Sargon I", "Hammurabi", "Sneferu"),
            correctIndex = 0,
            explanationAr = "شيّد الملك نبوخذنصر الثاني حدائق بابل المعلقة وبوابة عشتار في الدولة البابلية الحديثة.",
            explanationEn = "Nebuchadnezzar II built the Hanging Gardens of Babylon.",
            bookPageRange = "ص 29 - 30",
            ragHintChunkId = "prep2_ss_c09_mesopotamia_states"
        ),
        Prep2GameQuestion(
            id = "p2g_w1_q5",
            worldId = "world_1",
            challengeType = Prep2ChallengeType.TRUE_FALSE,
            questionAr = "صواب أم خطأ: استورد الملك المصري سنفرو 40 سفينة محملة بخشب الأرز من فينيقيا لبناء السفن والمعابد.",
            questionEn = "True or False: Egyptian King Sneferu imported 40 ships of cedar wood from Phoenicia.",
            optionsAr = listOf("صواب ✅", "خطأ ❌"),
            optionsEn = listOf("True ✅", "False ❌"),
            correctIndex = 0,
            explanationAr = "صواب؛ كانت العلاقات التجارية بين مصر وفينيقيا قوية منذ عصر الدولة القديمة لاستيراد خشب الأرز.",
            explanationEn = "True! Sneferu imported cedar wood from Phoenicia.",
            bookPageRange = "ص 32 - 34",
            ragHintChunkId = "prep2_ss_c11_phoenicia_civilization"
        ),
        Prep2GameQuestion(
            id = "p2g_w1_q6",
            worldId = "world_1",
            challengeType = Prep2ChallengeType.TIMELINE_MATCH,
            questionAr = "ما أعظم هدية ثقافية قدّمها الفينيقيون للعالم القديم لتسهيل الكتابة والتجارة؟",
            questionEn = "What was Phoenicia's greatest cultural gift to the ancient world?",
            optionsAr = listOf(
                "ابتكار أول أبجدية مكونة من 22 حرفاً",
                "اختراع البوصلة المغناطيسية",
                "بناء سور الصين العظيم",
                "سك العملة الرومانية"
            ),
            optionsEn = listOf(
                "Inventing the 22-letter alphabet",
                "Inventing the magnetic compass",
                "Building the Great Wall of China",
                "Minting Roman coins"
            ),
            correctIndex = 0,
            explanationAr = "ابتكر الفينيقيون أبجدية من 22 حرفاً انتقلت إلى الإغريق ثم الرومان وبنيت عليها الكتابات الحديثة.",
            explanationEn = "The 22-letter Phoenician alphabet became the ancestor of modern alphabets.",
            bookPageRange = "ص 33 - 34",
            ragHintChunkId = "prep2_ss_c11_phoenicia_civilization"
        ),

        // -------------------- WORLD 2 (Ancient Yemen, India & China) --------------------
        Prep2GameQuestion(
            id = "p2g_w2_q1",
            worldId = "world_2",
            challengeType = Prep2ChallengeType.MULTIPLE_CHOICE,
            questionAr = "من الملك البابلي الذي أصدر مجموعة قوانين منقوشة على حجر أسود ضمت 282 مادة لإقرار العدل في العراق القديم؟",
            questionEn = "Which Babylonian king issued a 282-law code carved on black stone in Mesopotamia?",
            optionsAr = listOf("سرجون الأول", "حمورابي", "نبوخذنصر الثاني", "آشوربانيبال"),
            optionsEn = listOf("Sargon I", "Hammurabi", "Nebuchadnezzar II", "Ashurbanipal"),
            correctIndex = 1,
            explanationAr = "أصدر الملك حمورابي (ملك الدولة البابلية الأولى) قوانينه الـ 282 التي عاقبت الفاسدين وحمت الضعفاء.",
            explanationEn = "King Hammurabi of Old Babylon issued his famous 282-article legal code.",
            bookPageRange = "ص 29 - 30",
            ragHintChunkId = "prep2_ss_c09_mesopotamia_states"
        ),
        Prep2GameQuestion(
            id = "p2g_w2_q2",
            worldId = "world_2",
            challengeType = Prep2ChallengeType.MULTIPLE_CHOICE,
            questionAr = "ما اسم عاصمة مملكة «معين» في بلاد اليمن القديم التي اشتهرت بالتجارة والقوافل؟",
            questionEn = "What was the capital of the ancient Kingdom of Ma'in in Yemen?",
            optionsAr = listOf("قرناو", "بابل", "أثينا", "منف"),
            optionsEn = listOf("Qarnaw", "Babylon", "Athens", "Memphis"),
            correctIndex = 0,
            explanationAr = "كانت قرناو عاصمة مملكة معين، بينما كانت مأرب عاصمة سبأ، وظفار عاصمة حمير.",
            explanationEn = "Qarnaw was the capital of Ma'in, while Marib led Saba and Zafar led Himyar.",
            bookPageRange = "ص 36 - 37",
            ragHintChunkId = "prep2_ss_c12_yemen_main"
        ),
        Prep2GameQuestion(
            id = "p2g_w2_q3",
            worldId = "world_2",
            challengeType = Prep2ChallengeType.TRUE_FALSE,
            questionAr = "صواب أم خطأ: عاصمة مملكة سبأ الأولى كانت صرواح ثم انتقلت إلى مأرب حيث شُيّد سد مأرب العظيم.",
            questionEn = "True or False: The Kingdom of Saba's early capital was Sirwah before moving to Marib where the Great Dam stood.",
            optionsAr = listOf("صواب ✅", "خطأ ❌"),
            optionsEn = listOf("True ✅", "False ❌"),
            correctIndex = 0,
            explanationAr = "صواب؛ شيد السبئيون سد مأرب لحجز مياه السيول وتنظيم الزراعة، بينما كانت قرناو عاصمة معين وظفار عاصمة حمير.",
            explanationEn = "True! Saba moved from Sirwah to Marib and built the Great Dam of Marib.",
            bookPageRange = "ص 38 - 39",
            ragHintChunkId = "prep2_ss_c13_yemen_saba_himyar"
        ),
        Prep2GameQuestion(
            id = "p2g_w2_q4",
            worldId = "world_2",
            challengeType = Prep2ChallengeType.MULTIPLE_CHOICE,
            questionAr = "ما المدينة الأثرية الشهيرة في حضارة وادي السند بالهند التي اشتهرت بالشوارع المتعامدة وشبكة الصرف الصحي المتطورة؟",
            questionEn = "Which Indus Valley city was famous for grid streets and advanced drainage systems?",
            optionsAr = listOf("موهينجو دارو", "أوروك", "ظفار", "قرطاج"),
            optionsEn = listOf("Mohenjo-daro", "Uruk", "Zafar", "Carthage"),
            correctIndex = 0,
            explanationAr = "مدينتا هارابا وموهينجو دارو في وادي السند بالهند اشتهرتا بالتخطيط الهندسي الدقيق وشبكات الصرف الصحي.",
            explanationEn = "Mohenjo-daro and Harappa featured planned grid streets and sanitation.",
            bookPageRange = "ص 42 - 43",
            ragHintChunkId = "prep2_ss_c15_india_civilization"
        ),
        Prep2GameQuestion(
            id = "p2g_w2_q5",
            worldId = "world_2",
            challengeType = Prep2ChallengeType.TIMELINE_MATCH,
            questionAr = "في أي أسرة حاكمة في الصين القديمة تم توحيد البلاد والبدء في ربط «سور الصين العظيم» لحماية الحدود الشمالية؟",
            questionEn = "Under which Chinese dynasty was China unified and the Great Wall connected?",
            optionsAr = listOf("أسرة تشين (تشين شي هوانج)", "أسرة شانج", "أسرة هان", "مملكة معين"),
            optionsEn = listOf("Qin Dynasty (Qin Shi Huang)", "Shang Dynasty", "Han Dynasty", "Kingdom of Ma'in"),
            correctIndex = 0,
            explanationAr = "وحّد الإمبراطور «تشين شي هوانج» الصين في عهد أسرة تشين وربط أجزاء سور الصين العظيم، ثم ازدهر طريق الحرير في أسرة هان.",
            explanationEn = "Emperor Qin Shi Huang unified China under the Qin Dynasty and linked the Great Wall.",
            bookPageRange = "ص 44 - 45",
            ragHintChunkId = "prep2_ss_c16_china_civilization"
        ),
        Prep2GameQuestion(
            id = "p2g_w2_q6",
            worldId = "world_2",
            challengeType = Prep2ChallengeType.MULTIPLE_CHOICE,
            questionAr = "ما الخط الذي كتبت به ممالك اليمن القديم (معين وسبأ وحمير) نقوشها التاريخية؟",
            questionEn = "What script did the ancient kingdoms of Yemen use in their historical inscriptions?",
            optionsAr = listOf("خط المسند", "الكتابة المسمارية", "الهيروغليفية", "اللاتينية"),
            optionsEn = listOf("Musnad script", "Cuneiform", "Hieroglyphics", "Latin"),
            correctIndex = 0,
            explanationAr = "استخدم أهل اليمن القديم خط المسند، وكانت مصر القديمة على صلة تجارية باليمن في تجارة البخور والعطور.",
            explanationEn = "Ancient Yemen used the South Arabian Musnad script.",
            bookPageRange = "ص 40 - 41",
            ragHintChunkId = "prep2_ss_c14_yemen_achievements_egypt"
        ),

        // -------------------- WORLD 3 (Islamic Civilization) --------------------
        Prep2GameQuestion(
            id = "p2g_w3_q1",
            worldId = "world_3",
            challengeType = Prep2ChallengeType.MULTIPLE_CHOICE,
            questionAr = "من العالم المسلم الذي وضع أسس علم البصريات وشرح كيفية الإبصار وانكسار الضوء في كتاب «المناظر»؟",
            questionEn = "Which Muslim scholar founded modern optics and explained vision in 'Kitab al-Manazir'?",
            optionsAr = listOf("الحسن بن الهيثم", "الخوارزمي", "ابن سينا", "الإدريسي"),
            optionsEn = listOf("Ibn al-Haytham", "Al-Khwarizmi", "Ibn Sina", "Al-Idrisi"),
            correctIndex = 0,
            explanationAr = "الحسن بن الهيثم أبدع في علم البصريات وكتاب المناظر (وزار مصر)، بينما أسس الخوارزمي الجبر وكتب ابن سينا القانون في الطب.",
            explanationEn = "Ibn al-Haytham authored the Book of Optics (Kitab al-Manazir).",
            bookPageRange = "ص 50 - 52",
            ragHintChunkId = "prep2_ss_c19_islamic_science_architecture"
        ),
        Prep2GameQuestion(
            id = "p2g_w3_q2",
            worldId = "world_3",
            challengeType = Prep2ChallengeType.MULTIPLE_CHOICE,
            questionAr = "في عهد أي خليفة أُنشئت الدواوين (مثل ديوان الجند وديوان الخراج) ونظام الحسبة لأول مرة في الدولة الإسلامية؟",
            questionEn = "Under which Caliph were the administrative Diwans first established in the Islamic state?",
            optionsAr = listOf("عمر بن الخطاب", "هارون الرشيد", "صلاح الدين الأيوبي", "المعز لدين الله"),
            optionsEn = listOf("Umar ibn al-Khattab", "Harun al-Rashid", "Saladin", "Al-Mu'izz"),
            correctIndex = 0,
            explanationAr = "أنشأ الخليفة عمر بن الخطاب رضي الله عنه الدواوين (ديوان الجند والخراج والعطاء) لتنظيم شؤون الدولة المتسعة.",
            explanationEn = "Caliph Umar ibn al-Khattab established the Diwans to organize administration.",
            bookPageRange = "ص 48 - 49",
            ragHintChunkId = "prep2_ss_c18_islamic_foundations_admin"
        ),
        Prep2GameQuestion(
            id = "p2g_w3_q3",
            worldId = "world_3",
            challengeType = Prep2ChallengeType.MULTIPLE_CHOICE,
            questionAr = "ما النظام الاقتصادي والإداري الذي استُحدث لمراقبة الأسواق والموازين ومنع الغش في الحضارة الإسلامية؟",
            questionEn = "Which Islamic civic office supervised markets, weights, and prevented fraud?",
            optionsAr = listOf("نظام الحسبة", "نظام الإقطاع", "البرلمان", "المراقبة الثنائية"),
            optionsEn = listOf("Hisbah", "Feudalism", "Parliament", "Dual Control"),
            correctIndex = 0,
            explanationAr = "نظام الحسبة تولى مراقبة الأسواق والموازين والآداب العامة في المدن الإسلامية.",
            explanationEn = "The Hisbah office monitored markets, weights, and public ethics.",
            bookPageRange = "ص 48 - 49",
            ragHintChunkId = "prep2_ss_c18_islamic_foundations_admin"
        ),
        Prep2GameQuestion(
            id = "p2g_w3_q4",
            worldId = "world_3",
            challengeType = Prep2ChallengeType.TRUE_FALSE,
            questionAr = "صواب أم خطأ: أسهم الجامع الأزهر في القاهرة ودار الحكمة في بغداد في نقل علوم الحضارة الإسلامية إلى أوروبا.",
            questionEn = "True or False: Al-Azhar in Cairo and the House of Wisdom in Baghdad helped transmit Islamic science to Europe.",
            optionsAr = listOf("صواب ✅", "خطأ ❌"),
            optionsEn = listOf("True ✅", "False ❌"),
            correctIndex = 0,
            explanationAr = "صواب؛ لعبت مصر عبر الأزهر الشريف ومدارسها دوراً محورياً في حفظ العلوم الإسلامية ونقلها عبر الأندلس وصقلية والشام إلى أوروبا.",
            explanationEn = "True! Egypt's Al-Azhar and Baghdad's House of Wisdom bridged Islamic scholarship to Europe.",
            bookPageRange = "ص 52 - 53",
            ragHintChunkId = "prep2_ss_c20_islamic_egypt_europe_bridge"
        ),
        Prep2GameQuestion(
            id = "p2g_w3_q5",
            worldId = "world_3",
            challengeType = Prep2ChallengeType.MULTIPLE_CHOICE,
            questionAr = "من العالم المسلم الذي أسس علم «الجبر» واشتُق اسم الخوارزميات (Algorithms) من اسمه؟",
            questionEn = "Which Muslim scholar founded Algebra and inspired the term 'Algorithm'?",
            optionsAr = listOf("محمد بن موسى الخوارزمي", "ابن النفيس", "الزهراوي", "ابن بطوطة"),
            optionsEn = listOf("Al-Khwarizmi", "Ibn al-Nafis", "Al-Zahrawi", "Ibn Battuta"),
            correctIndex = 0,
            explanationAr = "ألف الخوارزمي كتاب «الجبر والمقابلة» ووضع أسس الحساب والجبر الحديثة.",
            explanationEn = "Al-Khwarizmi founded Algebra and gave his name to algorithms.",
            bookPageRange = "ص 50 - 51",
            ragHintChunkId = "prep2_ss_c19_islamic_science_architecture"
        ),
        Prep2GameQuestion(
            id = "p2g_w3_q6",
            worldId = "world_3",
            challengeType = Prep2ChallengeType.TRUE_FALSE,
            questionAr = "صواب أم خطأ: من أهم المعابر التي انتقلت عبرها الحضارة الإسلامية إلى أوروبا الأندلس وجزيرة صقلية وموانئ مصر والشام.",
            questionEn = "True or False: Al-Andalus, Sicily, Egypt, and the Levant were major bridges transferring Islamic science to Europe.",
            optionsAr = listOf("صواب ✅", "خطأ ❌"),
            optionsEn = listOf("True ✅", "False ❌"),
            correctIndex = 0,
            explanationAr = "صواب؛ انتقلت مؤلفات الطب والفلك والرياضيات المترجمة إلى اللاتينية من تلك المراكز نحو جامعات أوروبا.",
            explanationEn = "True! Translated works spread to European universities through Al-Andalus, Sicily, and Egypt.",
            bookPageRange = "ص 52 - 53",
            ragHintChunkId = "prep2_ss_c20_islamic_egypt_europe_bridge"
        ),

        // -------------------- WORLD 4 (Unit 4) --------------------
        Prep2GameQuestion(
            id = "p2g_w4_q1",
            worldId = "world_4",
            challengeType = Prep2ChallengeType.MULTIPLE_CHOICE,
            questionAr = "ما المدينة اليونانية التي تميّزت بالنظام الديمقراطي والاهتمام بالفلسفة والعلوم والمسرح؟",
            questionEn = "Which Greek city-state was famous for democracy, philosophy, science, and theater?",
            optionsAr = listOf("أثينا", "إسبرطة", "نينوى", "قرناو"),
            optionsEn = listOf("Athens", "Sparta", "Nineveh", "Qarnaw"),
            correctIndex = 0,
            explanationAr = "قدمت أثينا أول نظام ديمقراطي وبزغ فيها سقراط وأفلاطون وأرسطو، بينما ركزت إسبرطة على التربية العسكرية.",
            explanationEn = "Athens pioneered democracy and philosophy, while Sparta focused on military discipline.",
            bookPageRange = "ص 82 - 84",
            ragHintChunkId = "prep2_ss_c30_greece_crete_sparta_athens"
        ),
        Prep2GameQuestion(
            id = "p2g_w4_q2",
            worldId = "world_4",
            challengeType = Prep2ChallengeType.MULTIPLE_CHOICE,
            questionAr = "من القائد اليوناني (المقدوني) الذي أسس مدينة الإسكندرية بمصر وتأسست بعد وفاته دولة البطالمة؟",
            questionEn = "Which leader founded the city of Alexandria in Egypt, followed by the Ptolemaic dynasty?",
            optionsAr = listOf("الإسكندر الأكبر", "أغسطس", "يوليوس قيصر", "دقلديانوس"),
            optionsEn = listOf("Alexander the Great", "Augustus", "Julius Caesar", "Diocletian"),
            correctIndex = 0,
            explanationAr = "دخل الإسكندر الأكبر مصر عام 332 ق.م، وزار معبد آمون بسيوة وأسس الإسكندرية، وبعده حكم البطالمة وبنوا مكتبة الإسكندرية والمنارة.",
            explanationEn = "Alexander the Great entered Egypt in 332 BCE and founded Alexandria.",
            bookPageRange = "ص 85 - 87",
            ragHintChunkId = "prep2_ss_c32_alexander_ptolemies_egypt"
        ),
        Prep2GameQuestion(
            id = "p2g_w4_q3",
            worldId = "world_4",
            challengeType = Prep2ChallengeType.TIMELINE_MATCH,
            questionAr = "ما المعركة البحرية الفاصلة عام 31 ق.م التي انتصر فيها أكتافيوس على أنطونيوس وكليوباترا السابعة فأصبحت مصر ولاية رومانية؟",
            questionEn = "Which 31 BCE naval battle ended Ptolemaic rule and made Egypt a Roman province?",
            optionsAr = listOf("معركة أكتيوم البحرية", "معركة قادش", "معركة مجدو", "معركة اليرموك"),
            optionsEn = listOf("Battle of Actium", "Battle of Kadesh", "Battle of Megiddo", "Battle of Yarmouk"),
            correctIndex = 0,
            explanationAr = "هزم أكتافيوس (أغسطس لاحقاً) أسطول أنطونيوس وكليوباترا السابعة في معركة أكتيوم البحرية 31 ق.م، وانتهى حكم البطالمة عام 30 ق.م.",
            explanationEn = "Octavian defeated Antony and Cleopatra VII at the Battle of Actium in 31 BCE.",
            bookPageRange = "ص 88 - 89",
            ragHintChunkId = "prep2_ss_c33_roman_empire_actium"
        ),
        Prep2GameQuestion(
            id = "p2g_w4_q4",
            worldId = "world_4",
            challengeType = Prep2ChallengeType.MULTIPLE_CHOICE,
            questionAr = "لماذا حظيت مصر بمكانة استثنائية لدى الإمبراطورية الرومانية حتى سمّاها الرومان «مخزن الغلال»؟",
            questionEn = "Why did the Roman Empire call Egypt the 'Granary of Rome'?",
            optionsAr = listOf(
                "لأنها كانت تمد روما بكميات ضخمة من القمح والغلال",
                "لأنها كانت تصنع الحديد فقط",
                "لأنها كانت تقع شمال جبال الألب",
                "لأنها منعت الملاحة في البحر المتوسط"
            ),
            optionsEn = listOf(
                "Because Egypt supplied Rome with massive wheat harvests",
                "Because Egypt only produced iron",
                "Because Egypt lay north of the Alps",
                "Because Egypt halted Mediterranean shipping"
            ),
            correctIndex = 0,
            explanationAr = "أشرف الإمبراطور الروماني مباشرة على مصر لأنها كانت تمد روما بالقمح وبها طريق التجارة عبر الإسكندرية.",
            explanationEn = "Egypt's fertile Nile valley supplied Rome's vital wheat shipments.",
            bookPageRange = "ص 90 - 91",
            ragHintChunkId = "prep2_ss_c34_roman_egypt_monuments"
        ),
        Prep2GameQuestion(
            id = "p2g_w4_q5",
            worldId = "world_4",
            challengeType = Prep2ChallengeType.MULTIPLE_CHOICE,
            questionAr = "من الإمبراطور الروماني الذي أصدر «مرسوم ميلان» عام 313م ليعلن التسامح الديني وإنهاء اضطهاد المسيحيين؟",
            questionEn = "Which Roman Emperor issued the Edict of Milan (313 CE) ending Christian persecution?",
            optionsAr = listOf("قسطنطين الأول", "دقلديانوس", "نيرون", "أكتافيوس"),
            optionsEn = listOf("Constantine I", "Diocletian", "Nero", "Octavian"),
            correctIndex = 0,
            explanationAr = "أصدر قسطنطين مرسوم ميلان 313م بعد عصر الشهداء الذي بدأه الإمبراطور دقلديانوس (284م - بداية التقويم القبطي).",
            explanationEn = "Constantine issued the Edict of Milan in 313 CE following Diocletian's Era of Martyrs.",
            bookPageRange = "ص 91 - 92",
            ragHintChunkId = "prep2_ss_c35_coptic_era_egypt"
        ),
        Prep2GameQuestion(
            id = "p2g_w4_q6",
            worldId = "world_4",
            challengeType = Prep2ChallengeType.TRUE_FALSE,
            questionAr = "صواب أم خطأ: نشأت «الرهبنة» في العالم من صحاري مصر على يد القديس الأنبا أنطونيوس، ومن أبرز الآثار القبطية الكنيسة المعلقة.",
            questionEn = "True or False: Monasticism originated in Egypt's deserts with Saint Anthony, and the Hanging Church is a famous Coptic monument.",
            optionsAr = listOf("صواب ✅", "خطأ ❌"),
            optionsEn = listOf("True ✅", "False ❌"),
            correctIndex = 0,
            explanationAr = "صواب؛ أسس الأنبا أنطونيوس رهبنة التوحد وأسس الأنبا باخوميوس رهبنة الجماعة، ومن الآثار القبطية الكنيسة المعلقة ودير المحرق ووادي النطرون.",
            explanationEn = "True! St. Anthony pioneered monasticism in Egypt; the Hanging Church is an iconic Coptic landmark.",
            bookPageRange = "ص 92 - 93",
            ragHintChunkId = "prep2_ss_c35_coptic_era_egypt"
        )
    )

    fun getQuestionsForWorld(worldId: String): List<Prep2GameQuestion> =
        allQuestions.filter { it.worldId == worldId }

    fun getHintSnippet(context: Context, chunkId: String): String {
        val chunk = BundledCurriculumRagProvider
            .getAllCurriculumChunks(context, BundledCurriculumRagProvider.PREP2_SOCIAL_STUDIES_BOOK_ID)
            .firstOrNull { it.chunkId == chunkId }
            ?: return ""
        return "📖 ${chunk.folderTitle} (ص ${chunk.formattedPageNumber()}):\n${chunk.content.take(360)}..."
    }
}
