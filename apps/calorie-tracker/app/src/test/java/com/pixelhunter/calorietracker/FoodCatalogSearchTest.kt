package com.pixelhunter.calorietracker

import org.junit.Test
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue

class FoodCatalogSearchTest {
    @Test fun normalizesTurkishCharacters() {
        assertEquals("tavuk gogsu", FoodCatalogSearch.normalize("Tavuk Göğsü"))
        assertEquals("cig kofte", FoodCatalogSearch.normalize("Çiğ Köfte"))
    }

    @Test fun matchesAliasesAndFuzzyTerms() {
        val foods = TurkishFoodCatalog.foods
        assertTrue(FoodCatalogSearch.search(foods, "baklawa").any { it.name == "Baklava" })
        assertTrue(FoodCatalogSearch.search(foods, "sutlac").any { it.name == "Sütlaç" })
        assertTrue(FoodCatalogSearch.search(foods, "kurufasulye").any { it.name == "Kuru fasulye" })
    }

    @Test fun expandedCatalogIncludesEveryMajorFoodGroup() {
        val foods = TurkishFoodCatalog.foods
        assertTrue("Expected at least 430 catalog foods", foods.size >= 430)
        listOf(
            "Kahvaltılıklar", "Ekmek ve Tahıllar", "Çorbalar", "Et ve Tavuk",
            "Balık ve Deniz Ürünleri", "Bakliyatlar", "Sebzeler", "Ev Yemekleri",
            "Meyveler", "Tatlılar", "Kuruyemişler", "İçecekler", "Atıştırmalıklar",
            "Soslar ve Yağlar", "Salatalar"
        ).forEach { category ->
            assertTrue("Missing category: $category", foods.any { it.category == category })
        }
        assertEquals(foods.size, foods.map { FoodCatalogSearch.normalize(it.name) }.distinct().size)
        assertTrue(FoodCatalogSearch.search(foods, "San sebastian").any { it.name == "San sebastian cheesecake" })
        assertTrue(FoodCatalogSearch.search(foods, "kuskus").any { it.name == "Kuskus pişmiş" })
    }

    @Test fun validatesOfflineNutritionAndPortions() {
        assertTrue(TurkishFoodCatalog.foods.all { it.calories100g in 0.0..900.0 && it.protein100g >= 0 && it.carbs100g >= 0 && it.fat100g >= 0 && it.defaultPortionGrams > 0 })
    }
}
