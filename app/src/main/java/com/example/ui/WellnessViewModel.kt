package com.example.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.BuildConfig
import com.example.data.*
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch

sealed interface AiScoreState {
    object Idle : AiScoreState
    object Loading : AiScoreState
    data class Success(val advice: String) : AiScoreState
    data class Error(val message: String) : AiScoreState
}

class WellnessViewModel(private val repository: WellnessRepository) : ViewModel() {

    // Current selected journey day (1 to 30)
    private val _selectedDay = MutableStateFlow(1)
    val selectedDay: StateFlow<Int> = _selectedDay.asStateFlow()

    // Logs observed from Room
    val allLogs: StateFlow<List<WellnessLog>> = repository.allLogs
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

    // Metrics observed from Room
    val allMetrics: StateFlow<List<MetricValue>> = repository.allMetrics
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

    // AI advice / diagnostic state
    private val _aiState = MutableStateFlow<AiScoreState>(AiScoreState.Idle)
    val aiState: StateFlow<AiScoreState> = _aiState.asStateFlow()

    // Calculated in-app wellness score
    val wellnessScore: StateFlow<Int> = allLogs.map { logs ->
        // Calculate a responsive score (base 50, incremented by actions, max 98 to keep it organic)
        val moveCount = logs.count { it.category == "Move" }
        val nourishCount = logs.count { it.category == "Nourish" }
        val rechargeCount = logs.count { it.category == "Recharge" }
        val dreamCount = logs.count { it.category == "Dream" }

        val calculated = 50 + (moveCount * 8) + (nourishCount * 8) + (rechargeCount * 8) + (dreamCount * 8)
        calculated.coerceIn(50, 98)
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), 50)

    fun selectDay(day: Int) {
        if (day in 1..30) {
            _selectedDay.value = day
        }
    }

    fun addLog(category: String, title: String, description: String, value: Double) {
        viewModelScope.launch {
            repository.insertLog(
                WellnessLog(
                    category = category,
                    title = title,
                    description = description,
                    durationOrValue = value,
                    timestamp = System.currentTimeMillis()
                )
            )
        }
    }

    fun deleteLog(log: WellnessLog) {
        viewModelScope.launch {
            repository.deleteLog(log)
        }
    }

    fun updateMetric(key: String, value: Float) {
        viewModelScope.launch {
            repository.insertMetric(MetricValue(key, value))
        }
    }

    fun getAiWellnessScore() {
        viewModelScope.launch {
            _aiState.value = AiScoreState.Loading
            
            val logs = allLogs.value
            val metrics = allMetrics.value
            val day = selectedDay.value

            val logsString = logs.take(5).joinToString("; ") { "${it.category}: ${it.title} (${it.durationOrValue})" }
            val metricsString = metrics.joinToString(", ") { "${it.metricKey}=${it.value}%" }

            val apiKey = BuildConfig.GEMINI_API_KEY
            if (apiKey.isEmpty() || apiKey == "MY_GEMINI_API_KEY") {
                // Fallback simulation if no API key is set
                val score = wellnessScore.value
                val fallbackAdvice = when {
                    score >= 85 -> "Flow: Your body and mind are working in superb harmony. Day $day highlights excellent balance in physical movement and restful sleep patterns."
                    score >= 70 -> "Resilience: A solid foundation. Minor adjustments in Nourish intervals could further raise your recovery rates."
                    else -> "Restoration: A beautiful day to focus on light stretching and drinking pure water. The baseline energy points to focusing on recharging before heavy physical training."
                }
                _aiState.value = AiScoreState.Success(fallbackAdvice)
                return@launch
            }

            val prompt = """
                You are a premium AI Health guide in a serene, elite wellness journey app.
                The user asks for an energetic assess of their biometric states for Day $day.
                
                Current logged activities: $logsString
                Biometric indicators: $metricsString
                Calculated dynamic score: ${wellnessScore.value}/100
                
                Provide exactly a 3-sentence poetic, ultra-encouraging but scientific wellness advice suited for their states. 
                Focus on small steps. Start with a singular mood or theme word (e.g. 'Vigor', 'Sustain', 'Breath', 'Serenity', 'Heal') followed by a colon. Do not offer diagnoses or prescribe medication. Keep the tone warm, minimalist, and deeply professional.
            """.trimIndent()

            val request = GeminiRequest(
                contents = listOf(
                    GeminiContent(
                        parts = listOf(
                            GeminiPart(text = prompt)
                        )
                    )
                )
            )

            try {
                val response = GeminiClient.api.generateContent(apiKey, request)
                val advice = response.candidates?.firstOrNull()?.content?.parts?.firstOrNull()?.text
                if (!advice.isNullOrBlank()) {
                    _aiState.value = AiScoreState.Success(advice)
                } else {
                    _aiState.value = AiScoreState.Error("Received empty assessment from guide.")
                }
            } catch (e: Exception) {
                _aiState.value = AiScoreState.Error("Connection issue: ${e.localizedMessage ?: "Please try again later"}")
            }
        }
    }
}

class WellnessViewModelFactory(private val repository: WellnessRepository) : ViewModelProvider.Factory {
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(WellnessViewModel::class.java)) {
            @Suppress("UNCHECKED_CAST")
            return WellnessViewModel(repository) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class")
    }
}
