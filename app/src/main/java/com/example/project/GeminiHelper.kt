package com.example.project

import com.google.ai.client.generativeai.GenerativeModel

object GeminiHelper {
    
    private fun getModel(name: String) = GenerativeModel(
        modelName = name,
        apiKey = BuildConfig.GEMINI_API_KEY
    )

    suspend fun getHealthTip(medicineName: String): String {
        val apiKey = BuildConfig.GEMINI_API_KEY
        if (apiKey.isBlank() || apiKey == "null") return "API Key missing"
        
        return try {
            val response = getModel("gemini-1.5-flash").generateContent("Give a very short one-sentence health tip for taking $medicineName.")
            response.text ?: "No tips available."
        } catch (e: Exception) {
            "Consult a doctor."
        }
    }

    suspend fun checkInteraction(newMed: String, existingMeds: List<String>): String {
        val apiKey = BuildConfig.GEMINI_API_KEY
        if (apiKey.isBlank() || existingMeds.isEmpty()) return ""

        val medsString = existingMeds.joinToString(", ")
        val prompt = "Is it safe to take $newMed with $medsString? Answer in 1 short sentence."

        return try {
            val response = getModel("gemini-1.5-flash").generateContent(prompt)
            response.text ?: ""
        } catch (e: Exception) {
            ""
        }
    }

    suspend fun askAI(question: String): String {
        val apiKey = BuildConfig.GEMINI_API_KEY
        if (apiKey.isBlank() || apiKey == "null") {
            return "❌ API KEY MISSING: Please add 'GEMINI_API_KEY' in your gradle.properties file and click 'Sync Now'."
        }
        
        // Super Detailed Prompt for Customer Satisfaction
        val prompt = """
            You are 'Pill Buddy AI', a professional and expert medical assistant. 
            The user is asking: "$question"
            
            Please provide a VERY DETAILED, accurate, and well-structured explanation in Hinglish (Hindi written in English script) or Hindi.
            Structure your response exactly like this with emojis:
            
            📝 **YEH KYA HAI? (Introduction)**
            (Medicine/Supplement ke baare mein basic jankari vistaar se dein)
            
            ✅ **KYA KAAM KARTA HAI? (Benefits & Uses)**
            (Iske primary uses kya hain aur yeh body mein kaise asar dikhati hai?)
            
            ⚠️ **SIDE EFFECTS (Nuksan)**
            (Common side effects jo user ko pata hona chahiye)
            
            🛑 **SAVDHANIYAN (Precautions)**
            (Kin logo ko yeh dawai nahi leni chahiye? Jaise pregnancy, alcohol, ya kidney issues mein kya dhyan rakhein?)
            
            Always include: "Disclaimer: Main ek AI hoon, doctor nahi. Yeh jaankari sirf education ke liye hai. Dawai lene se pehle doctor se zaroor consult karein."
        """.trimIndent()
        
        // List of models to try one by one to avoid 404
        val models = listOf("gemini-1.5-flash", "gemini-1.5-pro", "gemini-pro")
        var debugInfo = ""
        
        for (modelName in models) {
            try {
                val model = getModel(modelName)
                val response = model.generateContent(prompt)
                val result = response.text
                if (!result.isNullOrBlank()) return result
            } catch (e: Exception) {
                debugInfo += "$modelName error: ${e.message}\n"
                continue // Try next model if this one fails
            }
        }
        
        // If all models fail, show the actual server errors to help debug
        return "❌ AI Models are not responding.\n\nServer Messages:\n$debugInfo\n\nPossible Solutions:\n1. Generate a NEW API Key from Google AI Studio.\n2. Ensure your internet is working.\n3. Rebuild the project (Build > Clean Project)."
    }
}