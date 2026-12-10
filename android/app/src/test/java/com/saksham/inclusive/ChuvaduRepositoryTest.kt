package com.saksham.inclusive

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test

class ChuvaduRepositoryTest {

    @Test
    fun allPostsReferenceValidCreators() {
        assertTrue(ChuvaduRepository.posts.isNotEmpty())
        for (post in ChuvaduRepository.posts) {
            assertNotNull("Missing creator for ${post.id}", ChuvaduRepository.creatorById(post.creatorId))
            assertTrue(post.videoUrl.startsWith("https://"))
        }
    }

    @Test
    fun searchCreatorsFindsMathTeacherAndCraftProducts() {
        val mathTeachers = ChuvaduRepository.searchCreators("math", "Services")
        assertEquals(1, mathTeachers.size)
        assertEquals("cr-1", mathTeachers.first().id)

        val products = ChuvaduRepository.searchCreators("clay", "Products")
        assertTrue(products.any { it.id == "cr-2" })
    }
}
