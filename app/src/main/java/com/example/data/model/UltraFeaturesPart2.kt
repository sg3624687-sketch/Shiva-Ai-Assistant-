package com.example.data.model

internal object UltraFeaturesPart2 {
    val features: List<UltraFeature> = listOf(
        // 10. Vision AI (10)
        UltraFeature(90, "Vision AI", "Live Vision", "Camera / photo se poochho (Gemini Vision)", "📸", FeatureStatus.CHALU, "Photo Scan Vision kholo", FeatureActionType.OPEN_SCAN),
        UltraFeature(91, "Vision AI", "Screen Understanding", "\"screen par kya hai\"", "🖥️", FeatureStatus.CHALU, "Screenshot upload karke analyze karo", FeatureActionType.OPEN_SCAN),
        UltraFeature(92, "Vision AI", "OCR", "\"is photo ka text padho\"", "📄", FeatureStatus.CHALU, "Photo se text nikalne ke liye Scan kholo", FeatureActionType.OPEN_SCAN),
        UltraFeature(93, "Vision AI", "Object Detection (on-device)", "Cheezein pehchanna photo se", "🔍", FeatureStatus.NAYA, "Scan kholo aur object identify karo", FeatureActionType.OPEN_SCAN),
        UltraFeature(94, "Vision AI", "Plant Detection", "Photo se paudhe pehchano", "🌿", FeatureStatus.APP_AI, "Plant photo analyze karne ke liye Scan kholo", FeatureActionType.OPEN_SCAN),
        UltraFeature(95, "Vision AI", "Animal Detection", "Photo se animal info", "🐶", FeatureStatus.APP_AI, "Animal photo analyze karo", FeatureActionType.OPEN_SCAN),
        UltraFeature(96, "Vision AI", "Product Detection", "Photo se product details", "🛒", FeatureStatus.APP_AI, "Product photo check karo", FeatureActionType.OPEN_SCAN),
        UltraFeature(97, "Vision AI", "Barcode Scanner", "Scan se product barcode info", "📦", FeatureStatus.NAYA, "Barcode image scan karo", FeatureActionType.OPEN_SCAN),
        UltraFeature(98, "Vision AI", "QR Scanner", "QR photo decode & inspect", "📱", FeatureStatus.NAYA, "QR code image decode karo", FeatureActionType.OPEN_SCAN),
        UltraFeature(99, "Vision AI", "Video AI", "Video frame upload karke sawal poochho", "🎞️", FeatureStatus.NAYA, "Video editing tips batao"),

        // 11. Notifications (7)
        UltraFeature(100, "Notifications", "Read Notifications", "\"notifications padho\"", "📖", FeatureStatus.CHALU, "Notification rules check karo", FeatureActionType.OPEN_DOCTOR, "Notification Access"),
        UltraFeature(101, "Notifications", "Reply", "Smart reply draft banana", "💬", FeatureStatus.CHALU, "Boss ko polite late reply likh do"),
        UltraFeature(102, "Notifications", "Auto Reply", "Busy mode auto-reply message", "✉️", FeatureStatus.CHALU, "Driving ke liye auto reply text banao"),
        UltraFeature(103, "Notifications", "OTP Reader", "OTP safety tips & reader status", "🔢", FeatureStatus.CHALU, "OTP scam se kaise bachein?"),
        UltraFeature(104, "Notifications", "AI Reply", "Jawab ke 3 smart sujhav", "🤖", FeatureStatus.CHALU, "Dost ke 'bhai party kab hai' ka 3 funny reply do"),
        UltraFeature(105, "Notifications", "Mute", "Per-app mute rules guide", "🔕", FeatureStatus.CHALU, "Focus time me apps kaise mute karein?"),
        UltraFeature(106, "Notifications", "Smart Priority", "Zaroori notifications upar rakhna", "📌", FeatureStatus.CHALU, "Priority notification setup batao"),

        // 12. Payments (8)
        UltraFeature(107, "Payments", "UPI", "\"Rahul ko 100 rupaye bhejo\" (safety confirm guide)", "💸", FeatureStatus.CHALU, "UPI payment safe kaise rakhein?"),
        UltraFeature(108, "Payments", "QR Scan (UPI)", "UPI QR check karne ke liye Scan", "📷", FeatureStatus.CHALU, "QR check karne ke liye Scan kholo", FeatureActionType.OPEN_SCAN),
        UltraFeature(109, "Payments", "Bank Balance", "Offline Bank SMS parser info", "🏦", FeatureStatus.NAYA, "Bank SMS se balance track karne ka regex logic batao"),
        UltraFeature(110, "Payments", "Transaction History", "Shiva Finance expense tracking template", "📜", FeatureStatus.NAYA, "Aaj ka kharcha note karne ka format banao"),
        UltraFeature(111, "Payments", "Recharge", "Recharge reminder & plan compare", "📱", FeatureStatus.APP_AI, "Best value mobile recharge check karne ke tips"),
        UltraFeature(112, "Payments", "Bill Payment", "Bijli, DTH, Gas, Fastag reminder checklist", "💡", FeatureStatus.NAYA, "Monthly bills reminder list banao"),
        UltraFeature(113, "Payments", "Expense Tracker", "\"aaj ka kharcha jodo\"", "💰", FeatureStatus.CHALU, "Yaad rakhna aaj chai aur snacks par 120 rupaye kharch hue"),
        UltraFeature(114, "Payments", "Voice Confirmation", "Payment se pehle awaaz se haan", "🎤", FeatureStatus.CHALU, "Voice confirmation security checklist do"),

        // 13. Security (10)
        UltraFeature(115, "Security", "Emergency SOS", "\"SOS\" emergency contact checklist", "🚨", FeatureStatus.CHALU, "Emergency SOS setup Android me kaise karein?"),
        UltraFeature(116, "Security", "Lost Phone", "Find My Device & anti-theft guide", "📍", FeatureStatus.CHALU, "Phone kho jaye to turant kya karein?"),
        UltraFeature(117, "Security", "Scam Detection", "Scam message / call pakadna", "🛑", FeatureStatus.CHALU, "Check scam: Urgent KYC update click bit.ly/xyz"),
        UltraFeature(118, "Security", "Intruder Selfie", "Galat unlock par alert setup guide", "📸", FeatureStatus.CHALU, "Intruder selfie feature Android me kaise chalta hai?"),
        UltraFeature(119, "Security", "Secure Vault", "Private Yaadein Vault", "🔒", FeatureStatus.CHALU, "Yaadein vault kholo", FeatureActionType.OPEN_YAADEIN),
        UltraFeature(120, "Security", "App Lock", "Privacy lock best practices", "🔐", FeatureStatus.CHALU, "Kaunse apps par lock zaroori hai?"),
        UltraFeature(121, "Security", "Folder Lock", "PIN-protected private folders guide", "📁", FeatureStatus.NAYA, "Private folder lock Android me kaise banayein?"),
        UltraFeature(122, "Security", "Backup", "\"backup lo\" checklist", "☁️", FeatureStatus.CHALU, "Safe encrypted backup ke steps batao"),
        UltraFeature(123, "Security", "Decentralized Identity", "Keystore & cryptographic keys info", "🪪", FeatureStatus.NAYA, "Android Keystore security simple bhasha me samjhao"),
        UltraFeature(124, "Security", "Advanced Biometric", "Fingerprint / face unlock setup tips", "🧬", FeatureStatus.NAYA, "BiometricPrompt security kaise kaam karti hai?"),

        // 14. Search & Navigation (6)
        UltraFeature(125, "Search & Navigation", "Google Search", "\"search karo ...\"", "🔎", FeatureStatus.CHALU, "Google search best AI tools 2026", FeatureActionType.WEB_SEARCH),
        UltraFeature(126, "Search & Navigation", "Maps", "\"map kholo\"", "📍", FeatureStatus.CHALU, "Maps kholo", FeatureActionType.MAPS),
        UltraFeature(127, "Search & Navigation", "Navigation", "\"ghar ka rasta batao\"", "🚗", FeatureStatus.CHALU, "Nearby railway station map kholo", FeatureActionType.MAPS),
        UltraFeature(128, "Search & Navigation", "Nearby Places", "\"paas me petrol pump\"", "🏪", FeatureStatus.CHALU, "petrol pump near me", FeatureActionType.MAPS),
        UltraFeature(129, "Search & Navigation", "Parking", "\"parking dhundo\"", "🅿️", FeatureStatus.CHALU, "parking near me", FeatureActionType.MAPS),
        UltraFeature(130, "Search & Navigation", "Travel Mode", "\"travel mode\" packing checklist", "✈️", FeatureStatus.CHALU, "Weekend trip packing checklist banao"),

        // 15. Connectors (10)
        UltraFeature(131, "Connectors", "GitHub", "GitHub workflow & PR helper", "🐙", FeatureStatus.CHALU, "Git commit message best practices batao"),
        UltraFeature(132, "Connectors", "Gmail", "Draft & summarize emails", "✉️", FeatureStatus.CHALU, "Client ko follow-up mail draft karo"),
        UltraFeature(133, "Connectors", "Discord", "Discord webhook setup guide", "💬", FeatureStatus.CHALU, "Discord webhook JSON format dikhao"),
        UltraFeature(134, "Connectors", "Slack", "Slack standup update generator", "💼", FeatureStatus.CHALU, "Aaj ka crisp Slack standup update likho"),
        UltraFeature(135, "Connectors", "Notion", "Notion page templates banana", "📝", FeatureStatus.CHALU, "Daily planner Notion template likho"),
        UltraFeature(136, "Connectors", "Dropbox", "Cloud folder sync tips", "☁️", FeatureStatus.CHALU, "Cloud backup organize karne ke tips"),
        UltraFeature(137, "Connectors", "Google Drive", "Drive document summary tips", "📁", FeatureStatus.CHALU, "Shared Drive permissions samjhao"),
        UltraFeature(138, "Connectors", "OneDrive", "OneDrive vs Drive comparison", "☁️", FeatureStatus.CHALU, "OneDrive aur Google Drive me farq batao"),
        UltraFeature(139, "Connectors", "Canva", "Poster / thumbnail copy ideas", "🎨", FeatureStatus.CHALU, "YouTube thumbnail ke liye 5 catchy titles do"),
        UltraFeature(140, "Connectors", "Telegram Bot", "Bot API automation setup guide", "🤖", FeatureStatus.CHALU, "Telegram bot token se message kaise bhejein?"),

        // 16. Smart Home (5)
        UltraFeature(141, "Smart Home", "Smart Lights", "Webhook / Home Assistant se", "💡", FeatureStatus.APP_AI, "Smart Home panel kholo", FeatureActionType.OPEN_SMART_HOME),
        UltraFeature(142, "Smart Home", "Smart TV", "Webhook / Home Assistant se", "📺", FeatureStatus.APP_AI, "Smart TV control setup", FeatureActionType.OPEN_SMART_HOME),
        UltraFeature(143, "Smart Home", "AC Control", "Webhook / Home Assistant se", "❄️", FeatureStatus.APP_AI, "AC control setup", FeatureActionType.OPEN_SMART_HOME),
        UltraFeature(144, "Smart Home", "Fan Control", "Webhook / Home Assistant se", "🌀", FeatureStatus.APP_AI, "Fan control setup", FeatureActionType.OPEN_SMART_HOME),
        UltraFeature(145, "Smart Home", "IoT Devices", "Webhook / Home Assistant se", "🏠", FeatureStatus.APP_AI, "IoT Home Assistant webhook", FeatureActionType.OPEN_SMART_HOME),

        // 17. Cross Device (6)
        UltraFeature(146, "Cross Device", "Windows Sync", "PC companion webhook guide", "🖥️", FeatureStatus.APP_AI, "Phone ko Windows PC se sync kaise karein?"),
        UltraFeature(147, "Cross Device", "PC Remote", "LAN remote architecture guide", "💻", FeatureStatus.APP_AI, "Local Wi-Fi Python script se PC remote kaise banayein?"),
        UltraFeature(148, "Cross Device", "Phone Sync (P2P)", "Direct phone-to-phone transfer guide", "📲", FeatureStatus.NAYA, "Bina internet 2 phones me fast file share kaise karein?"),
        UltraFeature(149, "Cross Device", "Clipboard Sync", "Clipboard read & share", "📋", FeatureStatus.CHALU, "clipboard me kya hai", FeatureActionType.CLIPBOARD),
        UltraFeature(150, "Cross Device", "File Sync", "LAN file transfer tips", "📁", FeatureStatus.APP_AI, "Wi-Fi LAN file sharing best tools batao"),
        UltraFeature(151, "Cross Device", "Notification Sync", "Cross-device alert setup", "🔔", FeatureStatus.NAYA, "PC par phone notifications kaise dikhayein?"),

        // 18. Future Lab (10)
        UltraFeature(152, "Future Lab", "Skills Store", "Ready-to-try Shiva prompts", "🧩", FeatureStatus.CHALU, "Mujhe 5 cool Shiva AI tricks dikhao"),
        UltraFeature(153, "Future Lab", "Custom Skills", "Apni skill banao (Yaadein + Prompts)", "🛠️", FeatureStatus.CHALU, "Ek custom morning briefing skill prompt banao"),
        UltraFeature(154, "Future Lab", "Developer API", "Shiva AI built-in Gemini status", "🔑", FeatureStatus.CHALU, "Shiva AI ka Gemini engine kaise kaam karta hai?"),
        UltraFeature(155, "Future Lab", "Voice Cloning", "10 Voices Studio (5 Girls + 5 Boys)", "🎙️", FeatureStatus.APP_AI, "10 Voices Studio kholo", FeatureActionType.OPEN_VOICES),
        UltraFeature(156, "Future Lab", "AI Agents", "Multi-step reasoning prompts", "🤖", FeatureStatus.CHALU, "Ek AI agent banao jo meri exam prep plan kare"),
        UltraFeature(157, "Future Lab", "Game Coach", "\"game coach on\" + Games with Shiva", "🎮", FeatureStatus.CHALU, "Games with Shiva kholo", FeatureActionType.OPEN_GAMES),
        UltraFeature(158, "Future Lab", "Social Studio", "\"post banao\" captions & hashtags", "📱", FeatureStatus.CHALU, "Instagram reel ke liye catchy Hinglish caption likho"),
        UltraFeature(159, "Future Lab", "Wear OS", "Quick watch prompt ideas", "⌚", FeatureStatus.APP_AI, "Smartwatch ke liye top voice commands batao"),
        UltraFeature(160, "Future Lab", "Drive Mode", "Hands-free safe voice checklist", "🚗", FeatureStatus.CHALU, "Driving mode safe voice commands list do"),
        UltraFeature(161, "Future Lab", "Smart Home Hub", "Webhook / Home Assistant trigger", "🏡", FeatureStatus.APP_AI, "Smart Home Hub kholo", FeatureActionType.OPEN_SMART_HOME),

        // 19. Account & Admin (10)
        UltraFeature(162, "Account & Admin", "Shiva Core Engine", "Built-in Gemini AI (No API key needed)", "👑", FeatureStatus.CHALU, "Shiva AI status batao"),
        UltraFeature(163, "Account & Admin", "Device Manager", "Alarm & Device intents hub", "📱", FeatureStatus.CHALU, "Subah 7 baje ka alarm lagao", FeatureActionType.ALARM),
        UltraFeature(164, "Account & Admin", "Terminal Commands", "Test quick offline & AI commands", "☁️", FeatureStatus.CHALU, "Terminal kholo", FeatureActionType.OPEN_TERMINAL),
        UltraFeature(165, "Account & Admin", "Error Reports", "Transparent AI & system error logs", "📝", FeatureStatus.CHALU, "Feature Doctor kholo", FeatureActionType.OPEN_DOCTOR),
        UltraFeature(166, "Account & Admin", "Privacy Center", "Local Room storage & permissions info", "🔐", FeatureStatus.CHALU, "Privacy summary dikhao", FeatureActionType.OPEN_DOCTOR),
        UltraFeature(167, "Account & Admin", "Zero-Key AI Setup", "Firebase App Check powered Gemini", "🔑", FeatureStatus.CHALU, "Built-in Gemini AI active hai kya?"),
        UltraFeature(168, "Account & Admin", "Usage Logs", "Activity & action history", "📊", FeatureStatus.CHALU, "Recent actions dikhao"),
        UltraFeature(169, "Account & Admin", "Advanced Settings", "Voices, mood, language & overlay", "⚙️", FeatureStatus.CHALU, "Settings kholo", FeatureActionType.OPEN_SETTINGS),
        UltraFeature(170, "Account & Admin", "Feature Doctor", "Kaunsa feature kyun band hai & fix", "🩺", FeatureStatus.NAYA, "Feature Doctor kholo", FeatureActionType.OPEN_DOCTOR),
        UltraFeature(171, "Account & Admin", "Shiva Voice Studio", "5 Ladki + 5 Ladke voices switcher", "🎵", FeatureStatus.CHALU, "Voice Studio kholo", FeatureActionType.OPEN_VOICES)
    )
}
