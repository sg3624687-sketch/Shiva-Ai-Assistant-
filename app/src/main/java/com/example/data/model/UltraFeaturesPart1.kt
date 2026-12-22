package com.example.data.model

internal object UltraFeaturesPart1 {
    val features: List<UltraFeature> = listOf(
        // 1. Voice & Chat (14)
        UltraFeature(1, "Voice & Chat", "Gemini Live Voice Chat", "Home par mic dabao aur bolo", "🎙️", FeatureStatus.CHALU, "Shiva, aaj ka plan banao"),
        UltraFeature(2, "Voice & Chat", "Wake Word \"Hey Shiva\"", "Settings > Voice & wake word", "🗣️", FeatureStatus.CHALU, "Hey Shiva, sun rahe ho?", FeatureActionType.OPEN_SETTINGS, "Microphone permission"),
        UltraFeature(3, "Voice & Chat", "Mic Control", "\"mic band karo / chalu karo\"", "🎤", FeatureStatus.CHALU, "mic chalu karo"),
        UltraFeature(4, "Voice & Chat", "Interrupt (Barge-in)", "Shiva bol rahi ho tab beech me bolo, wo ruk jaati hai", "⏸️", FeatureStatus.CHALU, "Stop bolna"),
        UltraFeature(5, "Voice & Chat", "Typed Chat", "Chat screen me likho", "💬", FeatureStatus.CHALU, "Hello Shiva, kya haal hai?"),
        UltraFeature(6, "Voice & Chat", "Home Chat", "Home par live transcript dikhta hai", "🏠", FeatureStatus.CHALU, "Shiva, ek motivational line bolo"),
        UltraFeature(7, "Voice & Chat", "Offline Commands", "Internet ke bina simple kaam (alarm, torch, app kholna...)", "🌐", FeatureStatus.CHALU, "torch chalu karo", FeatureActionType.TORCH),
        UltraFeature(8, "Voice & Chat", "Care / Girlfriend Style", "Settings > Personality", "❤️", FeatureStatus.CHALU, "Care mode me baat karo", FeatureActionType.OPEN_SETTINGS),
        UltraFeature(9, "Voice & Chat", "Multi Language", "Settings > Voice language", "🌍", FeatureStatus.CHALU, "Hindi me baat karo", FeatureActionType.OPEN_VOICES),
        UltraFeature(10, "Voice & Chat", "Personality Change", "Settings > Personality", "🎭", FeatureStatus.CHALU, "Study Coach mode lagao", FeatureActionType.OPEN_SETTINGS),
        UltraFeature(11, "Voice & Chat", "Honesty Mode", "Pata na ho to Shiva 'pata nahi' bolti hai, bana kar nahi", "🤝", FeatureStatus.CHALU, "Is sawal ka pakka jawab batao"),
        UltraFeature(12, "Voice & Chat", "Noise Guard", "Shor me sirf aapki awaaz sunna", "🌪️", FeatureStatus.CHALU, "Noise guard status batao", FeatureActionType.OPEN_DOCTOR, "Microphone"),
        UltraFeature(13, "Voice & Chat", "Bhaavuk baat (emotional voice)", "Awaaz me bhaav: udaas par naram, khush par chahakti", "🎭", FeatureStatus.NAYA, "Aaj mera din bahut accha gaya!", FeatureActionType.OPEN_VOICES),
        UltraFeature(14, "Voice & Chat", "Galat sunne ki jaanch", "App kholne se pehle bole shabdon ki pushti", "🎯", FeatureStatus.NAYA, "WhatsApp kholo", FeatureActionType.OPEN_APP_PROMPT),

        // 2. Avatar & UI (8)
        UltraFeature(15, "Avatar & UI", "13+ Avatar Moods", "Avatar mood baat ke hisaab se badalta hai", "😊", FeatureStatus.CHALU, "Shiva, aaj happy mood rakho"),
        UltraFeature(16, "Avatar & UI", "Avatar chehre (Anime / Orb)", "Personalization & Avatar themes", "🎭", FeatureStatus.NAYA, "Apna cute mood dikhao"),
        UltraFeature(17, "Avatar & UI", "Heart / Wave / Cheer / Shy", "Avatar khud react karta hai", "💖", FeatureStatus.CHALU, "You are the best Shiva!"),
        UltraFeature(18, "Avatar & UI", "Sad / Thinking / Angry / Sleep", "Mood ke hisaab se animation", "😢", FeatureStatus.CHALU, "Bye Shiva", FeatureActionType.SET_MOOD_SAD),
        UltraFeature(19, "Avatar & UI", "Listening / Talking", "Sunte aur bolte waqt animation", "👂", FeatureStatus.CHALU, "Hello Shiva"),
        UltraFeature(20, "Avatar & UI", "Floating Bubble", "\"bubble chalu karo\"", "💭", FeatureStatus.CHALU, "bubble chalu karo", FeatureActionType.TOGGLE_BUBBLE, "Display over other apps"),
        UltraFeature(21, "Avatar & UI", "Floating Pill", "Draggable quick assistant pill", "📌", FeatureStatus.CHALU, "floating pill toggle", FeatureActionType.TOGGLE_BUBBLE, "Display over other apps"),
        UltraFeature(22, "Avatar & UI", "Overlay Assistant", "Overlay permission chahiye (Feature Doctor jaanchta hai)", "🪟", FeatureStatus.CHALU, "Overlay permission check karo", FeatureActionType.OPEN_DOCTOR, "Display over other apps"),

        // 3. Memory & Personal AI (9)
        UltraFeature(23, "Memory & Personal AI", "Auto Memory", "Zaroori baatein khud yaad rakhti hai", "📝", FeatureStatus.CHALU, "Yaad rakhna mera naam dost hai", FeatureActionType.OPEN_YAADEIN),
        UltraFeature(24, "Memory & Personal AI", "Long-Term Memory", "Yaad ki hui baatein hamesha rehti hain", "📚", FeatureStatus.CHALU, "Mere baare me kya yaad hai?", FeatureActionType.OPEN_YAADEIN),
        UltraFeature(25, "Memory & Personal AI", "Add / Edit Memory", "Yaadein screen me jodo ya badlo", "➕", FeatureStatus.CHALU, "Yaadein kholo", FeatureActionType.OPEN_YAADEIN),
        UltraFeature(26, "Memory & Personal AI", "Search / Delete Memory", "\"kya yaad hai mere baare me\" / \"ye bhool jao\"", "🔍", FeatureStatus.CHALU, "Mere habits kya hain?", FeatureActionType.OPEN_YAADEIN),
        UltraFeature(27, "Memory & Personal AI", "Personal Profile", "Profile + yaad ki hui personal baatein", "👤", FeatureStatus.APP_AI, "Meri profile summary banao", FeatureActionType.OPEN_YAADEIN),
        UltraFeature(28, "Memory & Personal AI", "Study Mode", "\"study mode chalu karo\"", "🎓", FeatureStatus.CHALU, "Study mode me mujhe photosynthesis samjhao"),
        UltraFeature(29, "Memory & Personal AI", "Shiva ki jankari", "Shiva AI assistant ke features aur rules", "🪪", FeatureStatus.CHALU, "Tum kaun ho Shiva?"),
        UltraFeature(30, "Memory & Personal AI", "Habit Learning", "Aadat dekhkar yaad rakhti hai", "💡", FeatureStatus.CHALU, "Roz subah 7 baje paani peena yaad rakhna"),
        UltraFeature(31, "Memory & Personal AI", "Emotional mode (alvida par udaas)", "Bye par Shiva udaas aur 'nahi ja raha' par khush", "🥺", FeatureStatus.NAYA, "Bye Shiva", FeatureActionType.SET_MOOD_SAD),

        // 4. Communication (9)
        UltraFeature(32, "Communication", "SMS", "\"Rahul ko sms bhejo ...\"", "📩", FeatureStatus.CHALU, "SMS kholo aur message draft karo", FeatureActionType.SMS_PROMPT),
        UltraFeature(33, "Communication", "Email", "\"email likho ...\"", "📧", FeatureStatus.CHALU, "Leave ke liye professional email likho"),
        UltraFeature(34, "Communication", "Phone Calls", "\"Mummy ko call karo\"", "📱", FeatureStatus.CHALU, "Dialer kholo", FeatureActionType.DIAL_PROMPT),
        UltraFeature(35, "Communication", "Auto Pickup", "Incoming call khud uthana", "☎️", FeatureStatus.CHALU, "Auto pickup ke liye kya permission chahiye?", FeatureActionType.OPEN_DOCTOR, "Phone & Answer Calls"),
        UltraFeature(36, "Communication", "Call Summary", "Call ke baad summary banana", "📋", FeatureStatus.CHALU, "Is call notes ki summary bana do"),
        UltraFeature(37, "Communication", "Conference Call", "\"conference call karo\"", "👥", FeatureStatus.CHALU, "Conference call dialer tips", FeatureActionType.DIAL_PROMPT),
        UltraFeature(38, "Communication", "Spam Detection", "Spam / scam call-message pakadna", "🚫", FeatureStatus.CHALU, "Check karo ye message scam hai kya: You won 50 lakh lottery!"),
        UltraFeature(39, "Communication", "Live Call Translation", "Call ke liye instant translate helper", "🌐", FeatureStatus.CHALU, "Translate to Hindi: Where are you right now?"),
        UltraFeature(40, "Communication", "Live Call Subtitle", "Call ka text screen par dekhne ka guide", "🎧", FeatureStatus.APP_AI, "Live caption Android me kaise chalu karein?"),

        // 5. Files & Storage (10)
        UltraFeature(41, "Files & Storage", "Full File Manager", "\"downloads kholo\" aur file tips", "📁", FeatureStatus.CHALU, "Mere phone storage clean karne ke tips do"),
        UltraFeature(42, "Files & Storage", "Folder Manager", "Folder banana / organise karna", "📂", FeatureStatus.CHALU, "Study files ke liye folder structure banao"),
        UltraFeature(43, "Files & Storage", "PDF Tools", "\"is par pdf bana do\" / notes structure", "📄", FeatureStatus.CHALU, "Resume ka PDF content ready karo"),
        UltraFeature(44, "Files & Storage", "ZIP / RAR / 7Z", "ZIP banana aur samajhna; archive guide", "🗜️", FeatureStatus.APP_AI, "Android me ZIP file kaise banayein?"),
        UltraFeature(45, "Files & Storage", "Copy / Move / Rename", "\"file ka naam badlo\" guide", "📋", FeatureStatus.CHALU, "Photos rename karne ka smart tareeka batao"),
        UltraFeature(46, "Files & Storage", "Delete", "Safe cleanup & duplicate check guide", "❌", FeatureStatus.CHALU, "Bade files dhundhne ke steps batao"),
        UltraFeature(47, "Files & Storage", "Restore (Recycle bin)", "Deleted files ko restore karne ke tips", "♻️", FeatureStatus.NAYA, "Deleted photo recover kaise karein?"),
        UltraFeature(48, "Files & Storage", "AI Search", "\"resume wali file dhundo\" smart prompt", "🔍", FeatureStatus.CHALU, "Important documents organize karne ki checklist do"),
        UltraFeature(49, "Files & Storage", "File Lock", "Private files ke liye encryption guide", "🔒", FeatureStatus.NAYA, "AES-256 file lock kaise kaam karta hai?"),
        UltraFeature(50, "Files & Storage", "Hidden Folder", ".nomedia private hidden folder guide", "🙈", FeatureStatus.NAYA, ".nomedia se gallery me folder kaise chhupayein?"),

        // 6. App Control (9)
        UltraFeature(51, "App Control", "Open Any App", "\"WhatsApp kholo\" / \"YouTube kholo\"", "▶️", FeatureStatus.CHALU, "YouTube kholo", FeatureActionType.OPEN_APP_PROMPT),
        UltraFeature(52, "App Control", "Close App", "Accessibility se back / recents; seedha close nahi", "⏹️", FeatureStatus.APP_AI, "Accessibility status check karo", FeatureActionType.OPEN_DOCTOR, "Accessibility Service"),
        UltraFeature(53, "App Control", "Force Stop", "Settings page tak le jaakar madad", "❌", FeatureStatus.APP_AI, "App force stop kaise karte hain?", FeatureActionType.OPEN_DOCTOR, "Accessibility Service"),
        UltraFeature(54, "App Control", "Install APK", "APK install checklist & safety check", "📥", FeatureStatus.NAYA, "APK safely install karne ke tips batao"),
        UltraFeature(55, "App Control", "Uninstall", "System confirm ke saath app hatao", "🗑️", FeatureStatus.NAYA, "Unused apps kaise identify karein?"),
        UltraFeature(56, "App Control", "Backup", "Local Yaadein & settings backup guide", "🔄", FeatureStatus.CHALU, "Mere phone ka backup checklist banao"),
        UltraFeature(57, "App Control", "Restore", "Backup se restore guidance", "♻️", FeatureStatus.CHALU, "Naye phone me data restore kaise karein?"),
        UltraFeature(58, "App Control", "Clone App", "Dual Apps / Work Profile manager guide", "🧾", FeatureStatus.NAYA, "Android me dual WhatsApp kaise chalayein?"),
        UltraFeature(59, "App Control", "Permission Manager", "Feature Doctor batata hai kaunsi permission kam hai", "⚙️", FeatureStatus.APP_AI, "Feature Doctor kholo", FeatureActionType.OPEN_DOCTOR),

        // 7. Device Control (12)
        UltraFeature(60, "Device Control", "Volume / Brightness / Dark Mode", "\"volume badhao\" / \"brightness kam karo\"", "🔊", FeatureStatus.CHALU, "volume badhao", FeatureActionType.VOLUME_UP),
        UltraFeature(61, "Device Control", "Battery", "\"battery kitni hai\"", "🔋", FeatureStatus.CHALU, "battery kitni hai", FeatureActionType.BATTERY),
        UltraFeature(62, "Device Control", "Power Saver", "\"power saver chalu karo\" tips", "⚡", FeatureStatus.CHALU, "Battery bachane ke 5 best tips do"),
        UltraFeature(63, "Device Control", "Wi-Fi", "Quick Settings / Accessibility se toggle", "📶", FeatureStatus.APP_AI, "Wi-Fi settings kaise kholein?", FeatureActionType.OPEN_DOCTOR, "Accessibility Service"),
        UltraFeature(64, "Device Control", "Bluetooth ON/OFF", "Quick Settings & pairing helper", "📡", FeatureStatus.APP_AI, "Bluetooth device pairing tips do", FeatureActionType.OPEN_DOCTOR, "Accessibility Service"),
        UltraFeature(65, "Device Control", "Bluetooth tuning", "Call/mic audio route & quality tips", "🔧", FeatureStatus.NAYA, "Bluetooth headphones ka sound kaise sudharein?"),
        UltraFeature(66, "Device Control", "GPS (stabilized)", "Location accuracy & calibration tips", "📍", FeatureStatus.NAYA, "GPS accuracy improve kaise karein?"),
        UltraFeature(67, "Device Control", "Flashlight", "\"torch chalu karo\"", "🔦", FeatureStatus.CHALU, "torch chalu karo", FeatureActionType.TORCH),
        UltraFeature(68, "Device Control", "Quick Settings tiles", "Hotspot, Ring, Dark Theme, NFC, 5G...", "🎛️", FeatureStatus.APP_AI, "Hotspot aur 5G quick settings guide", FeatureActionType.OPEN_DOCTOR),
        UltraFeature(69, "Device Control", "Quick Settings Doctor", "Tiles diagnostics guide", "🩺", FeatureStatus.NAYA, "Quick settings customize kaise karein?", FeatureActionType.OPEN_DOCTOR),
        UltraFeature(70, "Device Control", "Lock Screen", "Screen lock / Device Admin guide", "🔒", FeatureStatus.CHALU, "Phone lock shortcut kaise lagayein?"),
        UltraFeature(71, "Device Control", "Clipboard", "\"clipboard me kya hai\"", "📋", FeatureStatus.CHALU, "clipboard me kya hai", FeatureActionType.CLIPBOARD),

        // 8. Media (7)
        UltraFeature(72, "Media", "Music", "\"gaana chalu karo\"", "🎶", FeatureStatus.CHALU, "music chalao", FeatureActionType.MUSIC),
        UltraFeature(73, "Media", "Video", "YouTube / short video control helper", "🎬", FeatureStatus.APP_AI, "YouTube kholo", FeatureActionType.OPEN_APP_PROMPT),
        UltraFeature(74, "Media", "Media Control", "\"pause karo / agla gaana\"", "⏭️", FeatureStatus.CHALU, "Best study playlist suggest karo"),
        UltraFeature(75, "Media", "Equalizer", "\"bass badhao\" EQ settings guide", "🎚️", FeatureStatus.CHALU, "Best equalizer settings music ke liye batao"),
        UltraFeature(76, "Media", "Camera", "\"selfie lo\"", "📷", FeatureStatus.CHALU, "camera kholo", FeatureActionType.OPEN_CAMERA),
        UltraFeature(77, "Media", "Gallery", "\"gallery se photo dikhao\"", "🖼️", FeatureStatus.CHALU, "Photo Scan Vision kholo", FeatureActionType.OPEN_SCAN),
        UltraFeature(78, "Media", "Voice Recorder", "Clean voice note script & tips", "🎙️", FeatureStatus.NAYA, "Ek quick voice note reminder likho"),

        // 9. Smart AI (11)
        UltraFeature(79, "Smart AI", "Deep Research", "\"deep research karo ...\"", "🔎", FeatureStatus.CHALU, "Deep research: AI assistants kaise kaam karte hain?"),
        UltraFeature(80, "Smart AI", "Web Search", "\"search karo ...\"", "🌐", FeatureStatus.CHALU, "Google search latest tech news", FeatureActionType.WEB_SEARCH),
        UltraFeature(81, "Smart AI", "Writing AI", "\"is mail ko behtar likho\"", "✍️", FeatureStatus.CHALU, "Mera LinkedIn bio mast Hinglish/English me likho"),
        UltraFeature(82, "Smart AI", "Translator", "\"ye Hindi me translate karo\"", "🌍", FeatureStatus.CHALU, "Translate to Hindi: Consistency is the key to success"),
        UltraFeature(83, "Smart AI", "Resume Builder", "\"mera resume bana do\"", "📄", FeatureStatus.APP_AI, "Fresher software developer resume template banao"),
        UltraFeature(84, "Smart AI", "Coding AI", "\"python bot banao\"", "💻", FeatureStatus.CHALU, "Python me simple todo list CLI code likho"),
        UltraFeature(85, "Smart AI", "Data Analysis", "Chat me data samjho & summarize karo", "📊", FeatureStatus.APP_AI, "Monthly budget split ka 50-30-20 rule samjhao"),
        UltraFeature(86, "Smart AI", "Multi-Agent AI", "Step-by-step planner + critic mode", "🧠", FeatureStatus.CHALU, "Multi-agent style se startup idea analyze karo"),
        UltraFeature(87, "Smart AI", "Planning AI", "\"plan banao ...\"", "🎯", FeatureStatus.CHALU, "7 din ka fitness aur study routine banao"),
        UltraFeature(88, "Smart AI", "App Builder (Termux)", "Phone par app build roadmap", "🛠️", FeatureStatus.NAYA, "Kotlin Jetpack Compose seekhne ka roadmap do"),
        UltraFeature(89, "Smart AI", "Prompt Enhancer", "Best ChatGPT / Gemini prompt banana", "💬", FeatureStatus.NAYA, "Video editing ke liye ek strong AI prompt likho")
    )
}
