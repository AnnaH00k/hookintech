package tech.hookin.hookintech

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue
import tech.hookin.hookintech.content.LifeContent
import tech.hookin.hookintech.content.Visions
import tech.hookin.hookintech.visions.ExplodedScene
import tech.hookin.hookintech.visions.Models

class ModelsTest {
    private val models = listOf(Models.bungalow, Models.farm)

    @Test
    fun everyPartIsThere() {
        for (model in models) for (part in 0 until model.parts) assertTrue(model.blocks.any { it.part == part })
    }

    @Test
    fun everyPartHasItsWords() {
        assertEquals(LifeContent.features.size, Models.bungalow.parts)
        assertEquals(Visions.farm.size, Models.farm.parts)
    }

    @Test
    fun everyBoxHasAllItsNumbers() {
        for (model in models) assertEquals(model.blocks.size * ExplodedScene.FLOATS, ExplodedScene.blockData(model).size)
    }
}
