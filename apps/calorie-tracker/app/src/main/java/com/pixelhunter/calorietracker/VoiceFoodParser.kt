package com.pixelhunter.calorietracker

import java.util.Locale

data class ParsedVoiceFood(
    val food: CatalogFood,
    val grams: Double,
    val originalSegment: String,
    val portionNote: String? = null,
    val needsPortionReview: Boolean = false,
    val calories: Double = food.calories100g * grams / 100.0,
    val protein: Double = food.protein100g * grams / 100.0,
    val carbs: Double = food.carbs100g * grams / 100.0,
    val fat: Double = food.fat100g * grams / 100.0
)

fun scaleVoiceFood(item: ParsedVoiceFood, grams: Double): ParsedVoiceFood {
    require(grams.isFinite() && grams > 0.0 && grams <= 10_000.0) { "Geçersiz gram miktarı" }
    // Recalculate directly from the catalog's per-100g numbers. Repeated edits
    // must never divide by a previous, possibly zero or invalid, user value.
    val ratio = grams / 100.0
    return item.copy(
        grams = grams,
        calories = item.food.calories100g * ratio,
        protein = item.food.protein100g * ratio,
        carbs = item.food.carbs100g * ratio,
        fat = item.food.fat100g * ratio
    )
}
fun isValidVoiceFood(item: ParsedVoiceFood): Boolean =
    item.food.name.isNotBlank() &&
        item.grams.isFinite() && item.grams > 0 && item.grams <= 10_000 &&
        listOf(item.calories, item.protein, item.carbs, item.fat).all { it.isFinite() && it >= 0 && it <= 100_000 }

object VoicePortionSupport {
    fun grams(food: CatalogFood, unit: String?, amount: Double?): Pair<Double, String?>? {
        val n = amount ?: 1.0
        if (unit in setOf("gram", "gr", "g")) return n to null
        if (unit in setOf("kilogram", "kg")) return n * 1000 to null
        val name = food.name.lowercase(Locale.forLanguageTag("tr-TR"))
        // Turkish household convention: a glass of ayran/süt is about 200 g.
        // Preserve existing voice portions for these common drinks.
        if (unit in setOf("bardak", "su bardağı") && (name == "ayran" || name.startsWith("süt"))) {
            return n * 200.0 to "$n $unit ≈ ${(n * 200).toInt()} g"
        }
        val householdUnit = when (unit) {
            "kahve kaşığı" -> FoodMeasureUnit.COFFEE_SPOON
            "çay kaşığı" -> FoodMeasureUnit.TEA_SPOON
            "tatlı kaşığı" -> FoodMeasureUnit.DESSERT_SPOON
            "yemek kaşığı", "kaşık" -> FoodMeasureUnit.TABLE_SPOON
            "çorba kaşığı" -> FoodMeasureUnit.SOUP_SPOON
            "servis kaşığı" -> FoodMeasureUnit.SERVING_SPOON
            "çay bardağı" -> FoodMeasureUnit.TEA_GLASS
            "ajda çay bardağı" -> FoodMeasureUnit.AJDA_GLASS
            "su bardağı", "bardak" -> FoodMeasureUnit.WATER_GLASS
            "büyük bardak" -> FoodMeasureUnit.LARGE_GLASS
            "kupa" -> FoodMeasureUnit.MUG
            "fincan" -> FoodMeasureUnit.COFFEE_CUP
            "kepçe" -> FoodMeasureUnit.LADLE
            "kase" -> FoodMeasureUnit.BOWL
            else -> null
        }
        if (householdUnit != null) {
            val weight = FoodPortionCalculator.grams(food, householdUnit, n) ?: return null
            return weight to "$n $unit ≈ ${"%.1f".format(Locale.forLanguageTag("tr-TR"), weight)} g (tahmini)"
        }
        val each = when {
            unit in setOf("tabak", "porsiyon") && ("pilav" in name || "makarna" in name) -> 200.0
            unit == "kase" && "pilav" in name -> 180.0
            unit == "kase" && "çorba" in name -> 250.0
            unit == "kase" && "yoğurt" in name -> 200.0
            unit in setOf("bardak", "su bardağı") && ("ayran" in name || "süt" in name) -> 200.0
            unit == "dilim" && "ekmek" in name -> 25.0
            unit in setOf("adet", "tane") && "yumurta" in name -> 50.0
            unit in setOf("adet", "tane") && "elma" in name -> 150.0
            unit in setOf("adet", "tane") && "muz" in name -> 120.0
            else -> return null
        }
        return n * each to "${n.toInt()} $unit ≈ ${(n * each).toInt()} g"
    }
}

private val voiceAliases = linkedMapOf(
    "tavuk" to "Tavuk göğsü, pişmiş",
    "tavuk göğsü" to "Tavuk göğsü, pişmiş",
    "yumurta" to "Yumurta",
    "pirinç" to "Pirinç pilavı, pişmiş",
    "pirinç pilavı" to "Pirinç pilavı, pişmiş",
    "pilav" to "Pirinç pilavı, pişmiş",
    "bulgur" to "Bulgur pilavı, pişmiş",
    "bulgur pilavı" to "Bulgur pilavı, pişmiş",
    "mercimek" to "Mercimek çorbası",
    "mercimek çorbası" to "Mercimek çorbası",
    "menemen" to "Menemen",
    "simit" to "Simit",
    "ekmek" to "Beyaz ekmek",
    "tam buğday ekmeği" to "Tam buğday ekmeği",
    "poğaça" to "Poğaça",
    "börek" to "Su böreği",
    "lahmacun" to "Lahmacun",
    "et döner" to "Et döner",
    "tavuk döner" to "Tavuk döner",
    "döner" to "Tavuk döner",
    "adana" to "Adana kebap",
    "kebap" to "Adana kebap",
    "köfte" to "Köfte",
    "yoğurt" to "Yoğurt",
    "ayran" to "Ayran",
    "beyaz peynir" to "Beyaz peynir",
    "kaşar" to "Kaşar peyniri",
    "yulaf" to "Yulaf ezmesi",
    "muz" to "Muz",
    "elma" to "Elma",
    "portakal" to "Portakal",
    "avokado" to "Avokado",
    "patates" to "Patates, haşlanmış",
    "makarna" to "Makarna, pişmiş",
    "nohut" to "Nohut, pişmiş",
    "kuru fasulye" to "Kuru fasulye, pişmiş",
    "cici bebe" to "Cici Bebe bisküvi"
)

fun parseVoiceFoods(transcript: String): List<ParsedVoiceFood> {
    val normalized = transcript.lowercase(Locale.forLanguageTag("tr-TR"))
        .replace(" gramlık ", " gram ")
        .replace(" gr ", " gram ")
    // Android speech often omits punctuation: "150 gram tavuk 2 yemek kaşığı pilav".
    // Split before the next measured quantity, but not inside numbers like 47,5.
    val separated = normalized.replace(
        Regex("(?<=[a-zA-ZçğıöşüÇĞİÖŞÜ])\\s+(?=\\d+(?:[.,]\\d+)?\\s+(?:gram|gr|g|kg|kilogram|yemek kaşığı|tatlı kaşığı|çay kaşığı|kaşık|su bardağı|çay bardağı|bardak|adet|tane|tabak|kase|dilim|porsiyon)\\b)"),
        ", "
    )
    val segments = separated.split(Regex("\\s*(?:(?<!\\d),(?!\\d)|;|\\bve\\b|\\bile\\b|\\bsonra\\b)\\s*"))
        .map { it.trim() }
        .filter { it.isNotBlank() }

    val foodNames = TurkishFoodCatalog.foods
        .sortedByDescending { it.name.length }
    val ignored = setOf("bir", "bu", "ve", "ile")
    return segments.mapNotNull { segment ->
        val segmentNormalized = FoodCatalogSearch.normalize(segment)
        val preferred = foodNames.firstOrNull { food ->
            val name = FoodCatalogSearch.normalize(food.name)
            name.length >= 3 && name !in ignored &&
                Regex("(^|\\s)" + Regex.escape(name) + "(?=\\s|$)").containsMatchIn(segmentNormalized)
        }
        val alias = voiceAliases.keys.filter { segment.contains(it) }.maxByOrNull { it.length }
        val fallback = alias?.let { key ->
            val targetName = voiceAliases.getValue(key)
            TurkishFoodCatalog.foods.firstOrNull { it.name == targetName }
        }
        val food = preferred ?: fallback ?: return@mapNotNull null
        val numeric = Regex("(\\d+(?:[.,]\\d+)?)").find(segment)?.groupValues?.getOrNull(1)
            ?.replace(',', '.')?.toDoubleOrNull()
        val number = numeric ?: listOf(
            "bir buçuk" to 1.5, "yarım" to 0.5, "bir" to 1.0,
            "iki" to 2.0, "üç" to 3.0, "dört" to 4.0, "beş" to 5.0,
            "altı" to 6.0, "yedi" to 7.0, "sekiz" to 8.0,
            "dokuz" to 9.0, "on" to 10.0
        ).firstOrNull { (word, _) -> Regex("(^|\\s)" + Regex.escape(word) + "(?=\\s)").containsMatchIn(segment) }?.second
        val unit = Regex("\\b(ajda çay bardağı|büyük bardak|su bardağı|çay bardağı|kahve kaşığı|tatlı kaşığı|yemek kaşığı|çorba kaşığı|servis kaşığı|çay kaşığı|kilogram|porsiyon|bardak|fincan|kepçe|kaşık|tabak|kase|dilim|adet|tane|gram|gr|kg|g|kupa)\\b").find(segment)?.value
        val converted = VoicePortionSupport.grams(food, unit, number)
        val grams = when {
            converted != null -> converted.first
            number != null && unit == null -> 100.0
            food.name == "Yumurta" -> 50.0
            food.name == "Simit" -> 100.0
            food.name == "Lahmacun" -> 120.0
            food.name == "Ayran" -> 200.0
            else -> 100.0
        }.coerceIn(1.0, 2000.0)
        ParsedVoiceFood(food, grams, segment, converted?.second, number != null && unit != null && converted == null)
    }
}
