package com.cybernexus.ai.data.ai.orchestrator

import android.content.Context
import android.net.ConnectivityManager
import android.net.NetworkCapabilities
import android.os.Build
import com.cybernexus.ai.core.security.NexusLogger
import com.cybernexus.ai.domain.ai.model.AiError
import com.cybernexus.ai.domain.ai.model.AiRequest
import com.cybernexus.ai.domain.ai.model.AiResponse
import com.cybernexus.ai.domain.ai.model.AiResponseStatus
import com.cybernexus.ai.domain.ai.model.AiTaskCategory
import com.cybernexus.ai.domain.ai.model.PrivacyClassification
import com.cybernexus.ai.domain.ai.model.ProcessingPreference
import com.cybernexus.ai.domain.ai.model.ProviderStatus
import com.cybernexus.ai.domain.ai.model.ProviderType
import com.cybernexus.ai.domain.ai.orchestrator.AiOrchestrator
import com.cybernexus.ai.domain.ai.provider.AiProvider
import kotlinx.coroutines.withTimeoutOrNull

/**
 * Production implementation of [AiOrchestrator] featuring:
 * 1. Strict Privacy Quarantine: StrictlyLocal requests NEVER touch the cloud under any circumstances.
 * 2. Routing Policy Engine: Local-First, Cloud-First, On-Device-First, and Hybrid-Auto.
 * 3. Graceful Multi-Tier Fallback Chain with execution telemetry.
 */
class AiOrchestratorImpl(
    private val context: Context? = null,
    private val providers: Map<ProviderType, AiProvider>,
    private val networkChecker: (() -> Boolean)? = null
) : AiOrchestrator {

    companion object {
        private const val TAG = "AiOrchestrator"
    }

    override fun getProvider(type: ProviderType): AiProvider? = providers[type]
    override fun getAllProviders(): List<AiProvider> = providers.values.toList()

    override suspend fun checkProviderStatuses(): Map<ProviderType, ProviderStatus> {
        return providers.mapValues { (_, provider) -> provider.getStatus() }
    }

    override fun cancelRequest(requestId: String) {
        providers.values.forEach { it.cancel(requestId) }
    }

    override suspend fun process(request: AiRequest): AiResponse {
        val candidatePlan = resolveRoutingChain(request)
        val fallbackTrail = mutableListOf<ProviderType>()

        // Invariant verification: StrictlyLocal requests must NEVER contain Cloud in the plan
        if (request.privacyClassification == PrivacyClassification.STRICTLY_LOCAL) {
            require(!candidatePlan.contains(ProviderType.CLOUD)) {
                "SECURITY INVARIANT VIOLATION: StrictlyLocal request candidate plan contains Cloud provider!"
            }
        }

        for (providerType in candidatePlan) {
            val provider = providers[providerType] ?: continue
            val status = provider.getStatus()

            if (!status.isReady) {
                NexusLogger.w(TAG, "Provider $providerType not ready ($status). Moving to fallback.")
                fallbackTrail.add(providerType)
                continue
            }

            try {
                val response = withTimeoutOrNull(request.timeoutMs) {
                    provider.execute(request)
                }

                if (response != null && response.status == AiResponseStatus.SUCCESS) {
                    return response.copy(
                        fallbackOccurred = fallbackTrail.isNotEmpty(),
                        fallbackChain = fallbackTrail.toList()
                    )
                } else {
                    NexusLogger.w(TAG, "Provider $providerType returned status=${response?.status} or timed out.")
                    fallbackTrail.add(providerType)
                }
            } catch (e: Exception) {
                NexusLogger.e(TAG, "Exception during execution on $providerType: ${e.message}", e)
                fallbackTrail.add(providerType)
            }
        }

        // Exhausted candidate plan. Attempt local heuristics fallback if not already executed.
        val localFallback = providers[ProviderType.LOCAL]
        return if (localFallback != null && !fallbackTrail.contains(ProviderType.LOCAL)) {
            val fallbackResponse = localFallback.execute(request)
            fallbackResponse.copy(
                fallbackOccurred = true,
                fallbackChain = fallbackTrail + listOf(ProviderType.LOCAL)
            )
        } else {
            AiResponse(
                requestId = request.id,
                provider = ProviderType.LOCAL,
                status = AiResponseStatus.UNAVAILABLE,
                resultContent = "Analysis currently unavailable. All AI processing tiers exhausted or offline.",
                fallbackOccurred = true,
                fallbackChain = fallbackTrail,
                error = AiError.ExecutionError("All candidate providers failed or were unavailable.")
            )
        }
    }

    /**
     * Resolves the prioritized list of provider candidates based on Privacy Policy,
     * Network Availability, and User Preference.
     */
    fun resolveRoutingChain(request: AiRequest): List<ProviderType> {
        val isNetworkAvailable = isNetworkConnected()

        // 1. HARD PRIVACY FIREWALL: If StrictlyLocal, CLOUD is unconditionally banned
        if (request.privacyClassification == PrivacyClassification.STRICTLY_LOCAL) {
            return listOf(ProviderType.ON_DEVICE, ProviderType.LOCAL)
        }

        // 2. Resolve candidates based on ProcessingPreference
        return when (request.processingPreference) {
            ProcessingPreference.CLOUD_FIRST -> {
                if (isNetworkAvailable) {
                    listOf(ProviderType.CLOUD, ProviderType.ON_DEVICE, ProviderType.LOCAL)
                } else {
                    listOf(ProviderType.ON_DEVICE, ProviderType.LOCAL)
                }
            }

            ProcessingPreference.ON_DEVICE_FIRST -> {
                if (isNetworkAvailable) {
                    listOf(ProviderType.ON_DEVICE, ProviderType.CLOUD, ProviderType.LOCAL)
                } else {
                    listOf(ProviderType.ON_DEVICE, ProviderType.LOCAL)
                }
            }

            ProcessingPreference.LOCAL_FIRST -> {
                if (isNetworkAvailable) {
                    listOf(ProviderType.LOCAL, ProviderType.ON_DEVICE, ProviderType.CLOUD)
                } else {
                    listOf(ProviderType.LOCAL, ProviderType.ON_DEVICE)
                }
            }

            ProcessingPreference.HYBRID_AUTO -> {
                when (request.taskCategory) {
                    // Fast triage: Start local for instantaneous evaluation
                    AiTaskCategory.LINK, AiTaskCategory.QR, AiTaskCategory.MESSAGE -> {
                        if (isNetworkAvailable) {
                            listOf(ProviderType.LOCAL, ProviderType.ON_DEVICE, ProviderType.CLOUD)
                        } else {
                            listOf(ProviderType.LOCAL, ProviderType.ON_DEVICE)
                        }
                    }

                    // Deep reasoning: Prioritize cloud or on-device LLM
                    AiTaskCategory.OPPORTUNITY, AiTaskCategory.ASSISTANT, AiTaskCategory.THREAT -> {
                        if (isNetworkAvailable) {
                            listOf(ProviderType.CLOUD, ProviderType.ON_DEVICE, ProviderType.LOCAL)
                        } else {
                            listOf(ProviderType.ON_DEVICE, ProviderType.LOCAL)
                        }
                    }
                }
            }
        }
    }

    private fun isNetworkConnected(): Boolean {
        if (networkChecker != null) {
            return networkChecker.invoke()
        }
        val ctx = context ?: return false
        val cm = ctx.getSystemService(Context.CONNECTIVITY_SERVICE) as? ConnectivityManager ?: return false
        return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
            val network = cm.activeNetwork ?: return false
            val capabilities = cm.getNetworkCapabilities(network) ?: return false
            capabilities.hasCapability(NetworkCapabilities.NET_CAPABILITY_INTERNET)
        } else {
            @Suppress("DEPRECATION")
            val netInfo = cm.activeNetworkInfo
            @Suppress("DEPRECATION")
            netInfo != null && netInfo.isConnected
        }
    }
}
