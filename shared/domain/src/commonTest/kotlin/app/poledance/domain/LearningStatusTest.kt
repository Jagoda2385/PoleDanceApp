package app.poledance.domain

import kotlin.test.Test
import kotlin.test.assertEquals

class LearningStatusTest {
    /** Kolejność przycisków na karcie, jak w makiecie: Chcę umieć, Uczę się, Umiem. */
    @Test
    fun statusesGoFromWantingToKnowing() {
        assertEquals(listOf(LearningStatus.WANT, LearningStatus.LEARNING, LearningStatus.KNOW), LearningStatus.entries)
    }
}
