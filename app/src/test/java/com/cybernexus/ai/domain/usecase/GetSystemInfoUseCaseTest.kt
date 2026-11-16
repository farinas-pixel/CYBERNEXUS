package com.cybernexus.ai.domain.usecase

import com.cybernexus.ai.data.model.SystemInfo
import com.cybernexus.ai.data.repository.SystemInfoRepository
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class GetSystemInfoUseCaseTest {

    @Test
    fun test_invoke_returnsSystemInfoFromRepository() {
        val expectedInfo = SystemInfo(
            manufacturer = "Google",
            model = "Pixel 8",
            androidVersion = "14",
            apiLevel = 34,
            codeName = "Android 14 (UpsideDownCake)",
            supportedAbis = "arm64-v8a",
            isMinSdkCompliant = true
        )

        val fakeRepository = object : SystemInfoRepository {
            override fun getSystemInfo(): SystemInfo = expectedInfo
        }

        val useCase = GetSystemInfoUseCase(fakeRepository)
        val result = useCase()

        assertEquals("Google", result.manufacturer)
        assertEquals("Pixel 8", result.model)
        assertEquals(34, result.apiLevel)
        assertTrue(result.isMinSdkCompliant)
        assertEquals(expectedInfo, result)
    }
}
