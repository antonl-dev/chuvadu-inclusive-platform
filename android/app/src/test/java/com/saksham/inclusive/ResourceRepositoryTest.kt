package com.saksham.inclusive

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class ResourceRepositoryTest {

    @Test
    fun allResourcesHaveRequiredFields() {
        assertTrue(ResourceRepository.allResources.size >= 10)
        for (item in ResourceRepository.allResources) {
            assertTrue(item.id.isNotBlank())
            assertTrue(item.title.isNotBlank())
            assertTrue(item.organisation.isNotBlank())
            assertTrue(item.summary.isNotBlank())
            assertTrue(item.needs.isNotEmpty())
        }
    }

    @Test
    fun filterByCategoryNeedQueryAndSaved() {
        val schemes = ResourceRepository.filter(category = Category.SCHEMES)
        assertTrue(schemes.isNotEmpty())
        assertTrue(schemes.all { it.category == Category.SCHEMES })

        val visual = ResourceRepository.filter(need = SupportNeed.VISUAL)
        assertTrue(visual.isNotEmpty())
        assertTrue(visual.all { SupportNeed.VISUAL in it.needs })

        val udid = ResourceRepository.filter(query = "UDID")
        assertTrue(udid.any { it.id == "sch-1" })

        val saved = ResourceRepository.filter(category = Category.SAVED, savedIds = setOf("emp-1", "sup-1"))
        assertEquals(2, saved.size)
    }
}
