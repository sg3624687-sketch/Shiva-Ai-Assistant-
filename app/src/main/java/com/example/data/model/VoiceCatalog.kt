package com.example.data.model

object VoiceCatalog {
    val allVoices: List<VoicePreset> = listOf(
        // 5 Girls Voices
        VoicePreset(
            id = "aanya",
            name = "Aanya",
            gender = VoiceGender.GIRL,
            roleLabel = "Sweet & Caring · Hinglish/Hindi",
            localeTag = "hi-IN",
            pitch = 1.08f,
            speechRate = 0.98f,
            sampleLine = "Namaste dost! Main Aanya hoon, Shiva AI ki sweet awaaz. Batao aaj kya madad karun?"
        ),
        VoicePreset(
            id = "riya",
            name = "Riya",
            gender = VoiceGender.GIRL,
            roleLabel = "Smart & Fast · Indian English",
            localeTag = "en-IN",
            pitch = 1.05f,
            speechRate = 1.12f,
            sampleLine = "Hey! I am Riya, fast and crisp. Tell me what you want Shiva to handle right now."
        ),
        VoicePreset(
            id = "zoya",
            name = "Zoya",
            gender = VoiceGender.GIRL,
            roleLabel = "Cute / Anime Style",
            localeTag = "en-US",
            pitch = 1.24f,
            speechRate = 1.14f,
            sampleLine = "Hehe! Zoya ready hai! Kuch mazedaar karein ya kaam shuru karein?"
        ),
        VoicePreset(
            id = "meera",
            name = "Meera",
            gender = VoiceGender.GIRL,
            roleLabel = "Calm & Study Mode",
            localeTag = "hi-IN",
            pitch = 0.98f,
            speechRate = 0.88f,
            sampleLine = "Shaanti se padhai karte hain dost. Main Meera hoon, step by step samjhaungi."
        ),
        VoicePreset(
            id = "aria",
            name = "Aria",
            gender = VoiceGender.GIRL,
            roleLabel = "Bold & Energetic · UK Crisp",
            localeTag = "en-GB",
            pitch = 1.02f,
            speechRate = 1.06f,
            sampleLine = "Aria reporting in! Let's get your day organized with Shiva AI."
        ),
        // 5 Boys Voices
        VoicePreset(
            id = "aarav",
            name = "Aarav",
            gender = VoiceGender.BOY,
            roleLabel = "Deep & Confident · Jarvis Style",
            localeTag = "hi-IN",
            pitch = 0.82f,
            speechRate = 0.96f,
            sampleLine = "Hello dost, main Aarav hoon. Shiva AI command center ready hai — hukum karo!"
        ),
        VoicePreset(
            id = "kabir",
            name = "Kabir",
            gender = VoiceGender.BOY,
            roleLabel = "Friendly Tech Bro · Indian English",
            localeTag = "en-IN",
            pitch = 0.88f,
            speechRate = 1.06f,
            sampleLine = "Yo buddy! Kabir here. Need coding tips, quick phone control, or tech news?"
        ),
        VoicePreset(
            id = "vikram",
            name = "Vikram",
            gender = VoiceGender.BOY,
            roleLabel = "Heavy Bass · Command Mode",
            localeTag = "en-US",
            pitch = 0.72f,
            speechRate = 0.92f,
            sampleLine = "Vikram online. Security checks active and system controls standing by."
        ),
        VoicePreset(
            id = "rohan",
            name = "Rohan",
            gender = VoiceGender.BOY,
            roleLabel = "Energetic & Gaming Coach",
            localeTag = "en-US",
            pitch = 0.94f,
            speechRate = 1.15f,
            sampleLine = "Let's go champ! Rohan ready hai — game strategy ho ya daily energy boost!"
        ),
        VoicePreset(
            id = "dev",
            name = "Dev",
            gender = VoiceGender.BOY,
            roleLabel = "Calm & Deep Narrator",
            localeTag = "en-GB",
            pitch = 0.78f,
            speechRate = 0.90f,
            sampleLine = "Good evening. I am Dev. Relax and let Shiva read your updates calmly."
        )
    )

    fun byId(id: String): VoicePreset = allVoices.find { it.id == id } ?: allVoices.first()
}
