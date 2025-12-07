package com.example.voicetotext
import com.google.ai.client.generativeai.GenerativeModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

class GeminiHelper(private val apiKey: String) {
    private val model = GenerativeModel(
        modelName = "gemini-2.5-flash",
        apiKey = apiKey
    )

    private fun cleanResponse(text: String): String {
        return text.replace("```json", "")
                   .replace("```", "")
                   .trim()
    }

    suspend fun translate(text: String, targetLanguage: String): String = withContext(Dispatchers.IO) {
        try {
            val prompt = "Translate to $targetLanguage. Output ONLY translated text:\n\n$text"
            val response = model.generateContent(prompt)
            cleanResponse(response.text ?: "Translation failed.")
        } catch (e: Exception) {
            "Error: ${e.message}"
        }
    }

    suspend fun summarize(text: String, outputLanguage: String): String = withContext(Dispatchers.IO) {
        try {
            val prompt = "Summarize this text briefly. Output the summary in $outputLanguage. Output ONLY summary:\n\n$text"
            val response = model.generateContent(prompt)
            cleanResponse(response.text ?: "Summarization failed.")
        } catch (e: Exception) {
            "Error: ${e.message}"
        }
    }

    suspend fun extractInfo(text: String, outputLanguage: String): String = withContext(Dispatchers.IO) {
        try {
            val prompt = "Extract key info (dates, names, actions) as a list. Output the list in $outputLanguage. No markdown:\n\n$text"
            val response = model.generateContent(prompt)
            cleanResponse(response.text ?: "Extraction failed.")
        } catch (e: Exception) {
            "Error: ${e.message}"
        }
    }

    suspend fun fixGrammar(text: String, outputLanguage: String): String = withContext(Dispatchers.IO) {
        try {
            val prompt = "Fix grammar/punctuation. Ensure the output is in $outputLanguage. Output ONLY corrected text:\n\n$text"
            val response = model.generateContent(prompt)
            cleanResponse(response.text ?: "Could not fix grammar.")
        } catch (e: Exception) {
            "Error: ${e.message}"
        }
    }

    suspend fun rewriteTone(text: String, tone: String, outputLanguage: String): String = withContext(Dispatchers.IO) {
        try {
            val prompt = "Rewrite in $tone tone. Ensure the output is in $outputLanguage. Output ONLY rewritten text:\n\n$text"
            val response = model.generateContent(prompt)
            cleanResponse(response.text ?: "Could not rewrite text.")
        } catch (e: Exception) {
            "Error: ${e.message}"
        }
    }

    suspend fun transcribeAudio(audioBytes: ByteArray, language: String = "auto"): String = withContext(Dispatchers.IO) {
        try {
            val languageInstruction = if (language == "auto") {
                "Detect the language automatically."
            } else {
                "The language is likely $language."
            }
            
            val prompt = """
                You are an expert audio transcriber. Listen to this audio file carefully. 
                It may contain 'Digital Voice' (e.g., from a TV, Speaker, or another device) or Music.
                
                Instructions:
                1. $languageInstruction
                2. Transcribe the spoken content exactly as heard.
                3. CRITICAL: If the spoken language is NOT English, you MUST TRANSLATE it into English. Output ONLY the English translation.
                4. If it is a song, transcribe (and translate if needed) the lyrics.
                5. Do not add any descriptions like "Music playing" or "Speaker 1". Just the text.
                6. Ensure high accuracy and ignore background noise.
            """.trimIndent()
            
            val inputContent = com.google.ai.client.generativeai.type.content {
                blob("audio/mp4", audioBytes)
                text(prompt)
            }
            val response = model.generateContent(inputContent)
            cleanResponse(response.text ?: "Transcription failed.")
        } catch (e: Exception) {
            "Error: ${e.message}"
        }
    }
}
