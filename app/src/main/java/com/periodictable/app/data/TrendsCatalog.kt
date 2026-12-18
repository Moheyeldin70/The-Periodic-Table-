package com.periodictable.app.data

import com.periodictable.app.model.ElementData

enum class TrendMetric(
    val titleEn: String,
    val titleAr: String,
    val unit: String,
    val acrossPeriodEn: String,
    val acrossPeriodAr: String,
    val downGroupEn: String,
    val downGroupAr: String,
    val exceptionsEn: String,
    val exceptionsAr: String,
) {
    ATOMIC_RADIUS(
        titleEn = "Atomic Radius (Covalent)",
        titleAr = "نصف القطر الذري (التساهمي)",
        unit = "pm",
        acrossPeriodEn = "Generally decreases from left to right across a period because additional protons increase effective nuclear charge (Z_eff) while electrons enter the same principal shell.",
        acrossPeriodAr = "يتناقص عموماً من اليسار إلى اليمين عبر الدورة لأن زيادة البروتونات ترفع الشحنة النووية الفعالة بينما تضاف الإلكترونات في نفس مستوى الطاقة الرئيسي.",
        downGroupEn = "Increases down a group as each new period adds a higher principal quantum shell (n), placing valence electrons farther from the nucleus with greater inner-shell shielding.",
        downGroupAr = "يزداد بالاتجاه لأسفل في المجموعة لأن كل دورة جديدة تضيف غلاف طاقة رئيسياً أبعد عن النواة مع زيادة حجب الإلكترونات الداخلية.",
        exceptionsEn = "In d-block transition series, radii contract gently early in the series and level off/slightly expand toward Group 12 due to d-electron shielding. Lanthanide contraction compresses Period 6 5d metals.",
        exceptionsAr = "في العناصر الانتقالية تتناقص الأنصاف تدريجياً ثم تستقر قرب المجموعة 12، ويؤدي انكماش اللانثانيدات إلى تقارب أنصاف أقطار الدورتين 5 و6.",
    ),
    IONIZATION_ENERGY(
        titleEn = "1st Ionization Energy",
        titleAr = "طاقة التأين الأولى",
        unit = "kJ/mol",
        acrossPeriodEn = "Generally increases across a period as rising effective nuclear charge binds valence electrons more tightly, peaking at each noble gas.",
        acrossPeriodAr = "تزداد عموماً عبر الدورة نتيجة ارتفاع الشحنة النووية الفعالة وجذب النواة لإلكترونات التكافؤ بقوة أكبر، وتبلغ ذروتها عند الغازات النبيلة.",
        downGroupEn = "Decreases down a group because valence electrons occupy larger orbitals farther from the nucleus and experience stronger inner-shell shielding.",
        downGroupAr = "تتناقص بالاتجاه لأسفل في المجموعة بسبب زيادة المسافة بين إلكترون التكافؤ والنواة وزيادة تأثير الحجب الإلكتروني.",
        exceptionsEn = "Classic subshell dips occur at Group 13 (e.g., B < Be because 2p is higher energy than filled 2s) and Group 16 (e.g., O < N due to electron-electron repulsion in a paired p orbital).",
        exceptionsAr = "تظهر استثناءات كمومية واضحة عند المجموعة 13 (البورون أقل من البريليوم لأن المدار 2p أعلى طاقة) والمجموعة 16 (الأكسجين أقل من النيتروجين بسبب تنافر الإلكترون المزدوج).",
    ),
    ELECTRONEGATIVITY(
        titleEn = "Electronegativity (Pauling)",
        titleAr = "السالبية الكهربية (باولنغ)",
        unit = "Pauling",
        acrossPeriodEn = "Increases across a period (excluding unreactive light noble gases) as nuclear attraction for bonding electrons grows with smaller radius and higher Z_eff.",
        acrossPeriodAr = "تزداد عبر الدورة (باستثناء الغازات النبيلة الخاملة) لازدياد جذب النواة لإلكترونات الرابطة مع صغر نصف القطر وزيادة الشحنة الفعالة.",
        downGroupEn = "Decreases down a group because larger atomic radius weakens the nucleus's pull on shared bonding electrons. Fluorine (3.98) is the highest.",
        downGroupAr = "تتناقص بالاتجاه لأسفل في المجموعة لأن كبر حجم الذرة يضعف جذب النواة لإلكترونات الرابطة المشتركة؛ ويُعد الفلور (3.98) الأعلى.",
        exceptionsEn = "Helium, Neon, Argon, and superheavy elements with insufficient chemical bonding measurements have no standard Pauling value (shown as unavailable).",
        exceptionsAr = "الغازات النبيلة الخفيفة (He, Ne, Ar) والعناصر فائقة الثقل التي لا تملك قياسات روابط كافية لا تملك قيماً قياسية على مقياس باولنغ.",
    ),
    ELECTRON_AFFINITY(
        titleEn = "Electron Affinity",
        titleAr = "الألفة الإلكترونية",
        unit = "kJ/mol",
        acrossPeriodEn = "Exothermic electron attachment generally becomes larger (more energy released) toward the halogens (Group 17), which achieve a stable octet upon gaining one electron.",
        acrossPeriodAr = "تزداد الطاقة المنطلقة عند اكتساب إلكترون عموماً نحو الهالوجينات (المجموعة 17) التي تصل إلى تركيب ثماني مستقر باكتساب إلكترون واحد.",
        downGroupEn = "Trends weaker down most main groups, though Chlorine (348.6 kJ/mol) slightly exceeds Fluorine (328.0 kJ/mol) because F's tiny 2p shell has strong inter-electron repulsion.",
        downGroupAr = "تضعف غالباً للأسفل، إلا أن الكلور (348.6) يتفوق قليلاً على الفلور (328.0) لأن صغر حجم المدار 2p في الفلور يزيد التنافر الإلكتروني.",
        exceptionsEn = "Noble gases, Group 2 alkaline earths (Be, Mg), Mn, Zn, Cd, Hg, and N have filled or half-filled subshells, making gas-phase electron attachment endothermic (no stable anion).",
        exceptionsAr = "الغازات النبيلة وفلزات المجموعة الثانية (Be, Mg) والنيتروجين والمنغنيز والزنك ذات مدارات ممتلئة أو نصف ممتلئة، لذا لا تكوّن أنيوناً غازياً مستقراً.",
    ),
    METALLIC_CHARACTER(
        titleEn = "Metallic Character (Educational Index)",
        titleAr = "الصفة الفلزية (مؤشر تعليمي)",
        unit = "index",
        acrossPeriodEn = "Decreases across a period from reactive alkali metals (Group 1) through metalloids to insulating nonmetals and noble gases on the right.",
        acrossPeriodAr = "تتناقص عبر الدورة من الفلزات القلوية النشطة يساراً مروراً بأشباه الفلزات إلى اللافلزات والغازات النبيلة يميناً.",
        downGroupEn = "Increases down a group as outer electrons are held more loosely and ionization energy drops (notice Group 14: C nonmetal -> Si/Ge metalloids -> Sn/Pb metals).",
        downGroupAr = "تزداد للأسفل في المجموعة لأن إلكترونات التكافؤ تصبح أسهل فقداً (كما في المجموعة 14: كربون لافلز -> سيليكون شبه فلز -> قصدير ورصاص فلزات).",
        exceptionsEn = "Note: Metallic character is a composite chemical behavior (low ionization energy, delocalized bonding, basic oxides), visualized here as an educational 0–100 index rather than a single SI constant.",
        exceptionsAr = "ملاحظة: الصفة الفلزية سلوك مركب (انخفاض طاقة التأين والروابط الفلزية)، وتمثّل هنا كمؤشر تعليمي (0–100) وليس ثابتاً فيزيائياً مفرداً.",
    ),
    REACTIVITY(
        titleEn = "Reactivity Pattern (Educational Index)",
        titleAr = "النشاط الكيميائي (مؤشر تعليمي)",
        unit = "index",
        acrossPeriodEn = "Bimodal trend: high for Group 1 metals (electron donors), lower in the center (covalent/metallic networks), rising again at Group 17 halogens (electron acceptors), and dropping to near-zero at Group 18.",
        acrossPeriodAr = "اتجاه ثنائي القمة: نشاط مرتفع للفلزات القلوية يساراً (فقد إلكترون) وللهالوجينات في المجموعة 17 (اكتساب إلكترون)، وينخفض في الوسط وإلى أدنى حد في الغازات النبيلة.",
        downGroupEn = "Opposite vertical directions! Alkali metals (Li -> Cs) become MORE reactive down Group 1 (easier electron loss), while Halogens (F -> I) become LESS reactive down Group 17 (weaker attraction for incoming electrons).",
        downGroupAr = "اتجاهان متعاكسان! يزداد نشاط الفلزات القلوية بالاتجاه لأسفل (لسهولة فقد الإلكترون)، بينما يتناقص نشاط الهالوجينات بالاتجاه لأسفل (لضعف جذب الإلكترون الجديد).",
        exceptionsEn = "Note: Chemical reactivity depends on reaction partners and conditions (air, water, acids). This comparative educational score distinguishes Group 1/2 electron-loss vs Group 16/17 electron-gain extremes.",
        exceptionsAr = "ملاحظة: يعتمد التفاعل الفعلي على الوسط والمادة المتفاعلة؛ يوضّح هذا المؤشر التعليمي الفروق بين شدة الفقد والاكتساب الإلكتروني.",
    );

    fun title(lang: String): String = if (lang == "ar") titleAr else titleEn
    fun acrossPeriod(lang: String): String = if (lang == "ar") acrossPeriodAr else acrossPeriodEn
    fun downGroup(lang: String): String = if (lang == "ar") downGroupAr else downGroupEn
    fun exceptions(lang: String): String = if (lang == "ar") exceptionsAr else exceptionsEn
}

data class TrendPoint(
    val element: ElementData,
    val value: Double?,
    val statusNote: String? = null,
)

object TrendsCatalog {
    fun valueFor(element: ElementData, metric: TrendMetric): Double? {
        return when (metric) {
            TrendMetric.ATOMIC_RADIUS -> element.ext?.atomicRadiusPm?.toDouble()
            TrendMetric.IONIZATION_ENERGY -> element.ext?.firstIonizationKjMol
            TrendMetric.ELECTRONEGATIVITY -> CompareAnalyzer.parseNumericValue(element.electronegativity)
            TrendMetric.ELECTRON_AFFINITY -> element.ext?.electronAffinityKjMol
            TrendMetric.METALLIC_CHARACTER -> computeMetallicIndex(element)
            TrendMetric.REACTIVITY -> computeReactivityIndex(element)
        }
    }

    fun periodSeries(elements: List<ElementData>, period: Int, metric: TrendMetric): List<TrendPoint> {
        return elements
            .filter { it.period == period }
            .sortedBy { it.number }
            .map { el -> TrendPoint(el, valueFor(el, metric)) }
    }

    fun groupSeries(elements: List<ElementData>, group: Int, metric: TrendMetric): List<TrendPoint> {
        return elements
            .filter { it.group == group && it.period in 1..7 && it.gridRow <= 7 }
            .sortedBy { it.period }
            .map { el -> TrendPoint(el, valueFor(el, metric)) }
    }

    private fun computeMetallicIndex(el: ElementData): Double {
        val base = when (el.category) {
            "alkali-metal" -> 92.0
            "alkaline-earth" -> 78.0
            "lanthanide" -> 76.0
            "actinide" -> 74.0
            "transition-metal" -> 64.0
            "post-transition" -> 54.0
            "metalloid" -> 34.0
            "reactive-nonmetal" -> 12.0
            "noble-gas" -> 4.0
            else -> 40.0
        }
        val periodBoost = (el.period - 1) * 1.4
        val iePenalty = ((el.ext?.firstIonizationKjMol ?: 750.0) - 700.0) / 140.0
        return (base + periodBoost - iePenalty).coerceIn(2.0, 99.0)
    }

    private fun computeReactivityIndex(el: ElementData): Double {
        return when {
            el.category == "noble-gas" -> if (el.number in listOf(54, 86)) 12.0 else 4.0
            el.category == "alkali-metal" -> (72.0 + el.period * 4.0).coerceAtMost(98.0)
            el.category == "alkaline-earth" -> (56.0 + el.period * 4.2).coerceAtMost(86.0)
            el.group == 17 -> (98.0 - (el.period - 2) * 8.0).coerceIn(45.0, 99.0)
            el.group == 16 && el.period <= 3 -> (82.0 - (el.period - 2) * 12.0)
            el.number == 1 -> 74.0
            el.category == "transition-metal" -> when {
                el.number in listOf(78, 79, 77, 45, 46, 47) -> 18.0
                el.number in listOf(22, 24, 25, 26, 30) -> 52.0
                else -> 40.0
            }
            el.category == "lanthanide" || el.category == "actinide" -> 65.0
            el.category == "metalloid" -> 38.0
            else -> 42.0
        }
    }
}
