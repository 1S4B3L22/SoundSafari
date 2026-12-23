package com.example

import com.example.data.SafariContent
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class ExampleUnitTest {
    @Test
    fun curriculum_isCompleteAndConsistent() {
        assertEquals(6, SafariContent.characters.size)
        assertEquals(5, SafariContent.vowels.size)
        assertEquals(19, SafariContent.consonants.size)
        assertEquals(11, SafariContent.safariLevels.size)

        SafariContent.vowels.forEach { lesson ->
            assertTrue(lesson.correctQuizIndex in lesson.quizChoices.indices)
            assertEquals(3, lesson.examples.size)
        }
        SafariContent.consonants.forEach { lesson ->
            assertTrue(lesson.correctQuizIndex in lesson.quizChoices.indices)
            assertEquals(3, lesson.examples.size)
        }
        SafariContent.listeningStages.forEach { stage ->
            assertTrue(stage.correctIndex in stage.items.indices)
        }
        assertEquals(20, SafariContent.soundHuntTargets.size)
        assertEquals(15, SafariContent.cvcPuzzles.size)
        SafariContent.soundHuntTargets.forEach { target ->
            assertTrue(target.correctIndex in target.items.indices)
        }
        SafariContent.cvcPuzzles.forEach { puzzle ->
            assertEquals(3, puzzle.letters.size)
            assertEquals(puzzle.word, puzzle.letters.joinToString(""))
        }
    }
}
