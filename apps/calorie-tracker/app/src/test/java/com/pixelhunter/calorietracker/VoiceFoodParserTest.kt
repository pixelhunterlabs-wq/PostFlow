package com.pixelhunter.calorietracker

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class VoiceFoodParserTest {
    @Test
    fun parsesMultipleTurkishFoodsWithGrams() {
        val result = parseVoiceFoods("150 gram tavuk, 200 gram pilav ve 1 bardak ayran")
        assertEquals(3, result.size)
        assertEquals("Tavuk göğsü, pişmiş", result[0].food.name)
        assertEquals(150.0, result[0].grams, 0.01)
        assertEquals("Pirinç pilavı, pişmiş", result[1].food.name)
        assertEquals(200.0, result[1].grams, 0.01)
        assertEquals("Ayran", result[2].food.name)
        assertEquals(200.0, result[2].grams, 0.01)
    }

    @Test
    fun convertsEggCountToApproximateGrams() {
        val result = parseVoiceFoods("2 adet yumurta")
        assertEquals(1, result.size)
        assertEquals(100.0, result.first().grams, 0.01)
    }

    @Test
    fun ignoresUnknownFood() {
        assertTrue(parseVoiceFoods("bir şeyler yedim").isEmpty())
    }

    @Test fun recognizesNewCatalogFoodsAndHouseholdSpoons() {
        val items = parseVoiceFoods("2 yemek kaşığı pırasa yemeği ve 1 bardak ayran")
        assertEquals(2, items.size)
        assertEquals("Pırasa yemeği", items[0].food.name)
        assertTrue(items[0].grams > 0.0)
        assertEquals("Ayran", items[1].food.name)
        assertEquals(200.0, items[1].grams, 0.01)
    }

    @Test fun supportsTurkishSpokenNumbersAndDessertSpoon() {
        val items = parseVoiceFoods("iki tatlı kaşığı bal")
        assertEquals(1, items.size)
        assertEquals("Bal", items[0].food.name)
        assertEquals(28.4, items[0].grams, 0.01)
    }

    @Test fun supportsDecimalAmountsInGrams() {
        val items = parseVoiceFoods("47,5 gram beyaz peynir")
        assertEquals(1, items.size)
        assertEquals(47.5, items[0].grams, 0.01)
    }

    @Test fun separatesThreeFoodsWithoutPunctuation() {
        val items = parseVoiceFoods("150 gram tavuk 2 yemek kaşığı pilav ve 1 bardak ayran")
        assertEquals(3, items.size)
        assertEquals("Tavuk göğsü, pişmiş", items[0].food.name)
        assertEquals("Pirinç pilavı, pişmiş", items[1].food.name)
        assertEquals("Ayran", items[2].food.name)
        assertTrue(items[1].grams > 0)
    }

    @Test fun editedGramsRecalculateCaloriesAndNeverBecomeInfinity() {
        val item = parseVoiceFoods("2 yemek kaşığı pilav").single()
        val changed = scaleVoiceFood(item, 75.0)
        assertEquals(75.0, changed.grams, 0.001)
        assertEquals(changed.food.calories100g * .75, changed.calories, 0.001)
        assertTrue(changed.calories.isFinite())
        assertTrue(isValidVoiceFood(changed))
        assertTrue(!isValidVoiceFood(changed.copy(calories = Double.POSITIVE_INFINITY)))
        assertTrue(!isValidVoiceFood(changed.copy(grams = Double.NaN)))
    }

    @Test fun scalesEditedVoiceResult() {
        val pilav = parseVoiceFoods("1 tabak pilav").single()
        val edited = scaleVoiceFood(pilav, 150.0)
        assertEquals(150.0, edited.grams, 0.01)
        assertEquals(pilav.calories * .75, edited.calories, .01)
    }
}
