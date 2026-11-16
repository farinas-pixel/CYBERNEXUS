package com.cybernexus.ai.domain.usecase

import com.cybernexus.ai.data.model.SystemInfo
import com.cybernexus.ai.data.repository.SystemInfoRepository

/**
 * Domain Use Case encapsulating business logic to retrieve platform telemetry.
 */
class GetSystemInfoUseCase(
    private val repository: SystemInfoRepository
) {
    operator fun invoke(): SystemInfo {
        return repository.getSystemInfo()
    }
}
