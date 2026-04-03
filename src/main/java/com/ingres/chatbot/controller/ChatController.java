package com.ingres.chatbot.controller;

import com.ingres.chatbot.model.ChatRequest;
import com.ingres.chatbot.model.ChatResponse;
import com.ingres.chatbot.model.StatePrediction;
import com.ingres.chatbot.service.GroqLLMService;
import com.ingres.chatbot.service.IngresDataService;
import com.ingres.chatbot.service.PredictionService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.*;

@RestController
@CrossOrigin(origins = "*")
@RequestMapping("/api")
public class ChatController {

    @Autowired
    private GroqLLMService groqService;

    @Autowired
    private IngresDataService dataService;

    @Autowired
    private PredictionService predictionService;

    // ── Prediction keyword / state detection ──────────────────────────────

    private static final Set<String> PREDICTION_KEYWORDS = new java.util.HashSet<>(java.util.Arrays.asList(
            // English
            "predict", "prediction", "predictions",
            "forecast", "forecasting",
            "projection", "projections",
            "future", "upcoming",
            "2025", "2026", "2027", "2028", "2029", "2030",
            "risk", "risks",
            "depletion", "deplete", "depleting", "depleted",
            "warning", "warnings",
            "trend", "trends",
            "over-exploit", "overexploit",
            "regression", "linear regression",

            // Hindi (हिन्दी)
            "भविष्यवाणी", "पूर्वानुमान", "अनुमान", "भविष्य",
            "जोखिम", "खतरा", "कमी", "गिरावट", "चेतावनी",
            "प्रवृत्ति", "अतिदोहन", "अत्यधिक दोहन",
            "भूजल भविष्य", "पूर्वानुमानित",

            // Marathi (मराठी)
            "भाकीत", "अंदाज", "पूर्वअंदाज",
            "धोका", "जोखीम", "कमतरता", "क्षय", "इशारा",
            "प्रवाह", "अतिशोषण", "अतिशोषित",

            // Bengali (বাংলা)
            "পূর্বাভাস", "ভবিষ্যদ্বাণী", "অনুমান", "ভবিষ্যত",
            "ঝুঁকি", "বিপদ", "হ্রাস", "ক্ষয়", "সতর্কতা",
            "প্রবণতা", "অতিরিক্ত ব্যবহার",

            // Tamil (தமிழ்)
            "கணிப்பு", "முன்னறிவிப்பு", "எதிர்காலம்",
            "ஆபத்து", "குறைப்பு", "எச்சரிக்கை",
            "போக்கு", "அதிக பயன்பாடு",

            // Telugu (తెలుగు)
            "అంచనా", "ముందస్తు", "భవిష్యత్",
            "ప్రమాదం", "తగ్గుదల", "హెచ్చరిక",
            "ధోరణి", "అధిక వినియోగం",

            // Gujarati (ગુજરાતી)
            "આગાહી", "અનુમાન", "ભવિષ્ય",
            "જોખમ", "ઘટાડો", "ચેતવણી",
            "વલણ", "વધુ પડતો ઉપયોગ",

            // Kannada (ಕನ್ನಡ)
            "ಮುನ್ಸೂಚನೆ", "ಭವಿಷ್ಯ", "ಅಂದಾಜು",
            "ಅಪಾಯ", "ಕುಸಿತ", "ಎಚ್ಚರಿಕೆ",
            "ಪ್ರವೃತ್ತಿ", "ಅತಿಯಾಗಿ ಬಳಕೆ"
    ));

    // Multilingual state name mappings
    private static final Map<String, String> STATE_NAME_ALIASES = new java.util.HashMap<>();
    static {
        // Rajasthan
        for (String alias : new String[]{
                "rajasthan", "राजस्थान", "রাজস্থান", "ராஜஸ்தான்",
                "రాజస్థాన్", "રાજસ્થાન", "ರಾಜಸ್ಥಾನ"})
            STATE_NAME_ALIASES.put(alias, "Rajasthan");

        // Punjab
        for (String alias : new String[]{
                "punjab", "पंजाब", "পাঞ্জাব", "பஞ்சாப்",
                "పంజాబ్", "પંજાબ", "ಪಂಜಾಬ್"})
            STATE_NAME_ALIASES.put(alias, "Punjab");

        // Haryana
        for (String alias : new String[]{
                "haryana", "हरियाणा", "হরিয়ানা", "ஹரியாணா",
                "హర్యానా", "હરિયાણા", "ಹರಿಯಾಣ"})
            STATE_NAME_ALIASES.put(alias, "Haryana");

        // Gujarat
        for (String alias : new String[]{
                "gujarat", "गुजरात", "গুজরাট", "குஜராத்",
                "గుజరాత్", "ગુજરાત", "ಗುಜರಾತ್"})
            STATE_NAME_ALIASES.put(alias, "Gujarat");

        // Tamil Nadu
        for (String alias : new String[]{
                "tamil nadu", "tamilnadu", "तमिलनाडु", "তামিলনাড়ু",
                "தமிழ்நாடு", "తమిళనాడు", "તમિલનાડુ", "ತಮಿಳುನಾಡು"})
            STATE_NAME_ALIASES.put(alias, "Tamil Nadu");

        // Karnataka
        for (String alias : new String[]{
                "karnataka", "कर्नाटक", "কর্ণাটক", "கர்நாடகா",
                "కర్ణాటక", "કર્ણાટક", "ಕರ್ನಾಟಕ"})
            STATE_NAME_ALIASES.put(alias, "Karnataka");

        // Maharashtra
        for (String alias : new String[]{
                "maharashtra", "महाराष्ट्र", "মহারাষ্ট্র", "மகாராஷ்டிரா",
                "మహారాష్ట్ర", "મહારાષ્ટ્ર", "ಮಹಾರಾಷ್ಟ್ರ"})
            STATE_NAME_ALIASES.put(alias, "Maharashtra");

        // Uttar Pradesh
        for (String alias : new String[]{
                "uttar pradesh", "uttarpradesh", "उत्तर प्रदेश", "উত্তরপ্রদেশ",
                "உத்தரபிரதேசம்", "ఉత్తరప్రదేశ్", "ઉત્તર પ્રદેશ", "ಉತ್ತರ ಪ್ರದೇಶ"})
            STATE_NAME_ALIASES.put(alias, "Uttar Pradesh");
    }

    private boolean isPredictionQuery(String message) {
        String lower = message.toLowerCase();
        for (String keyword : PREDICTION_KEYWORDS) {
            if (lower.contains(keyword)) {
                return true;
            }
        }
        return false;
    }

    private String detectState(String message) {
        String lower = message.toLowerCase();

        // Check multilingual state aliases first
        for (Map.Entry<String, String> entry : STATE_NAME_ALIASES.entrySet()) {
            if (lower.contains(entry.getKey())) {
                return entry.getValue();
            }
        }

        // Check state codes
        Map<String, String> codeToState = Map.of(
                "rj", "Rajasthan", "pb", "Punjab", "hr", "Haryana",
                "gj", "Gujarat", "tn", "Tamil Nadu", "ka", "Karnataka",
                "mh", "Maharashtra", "up", "Uttar Pradesh"
        );
        for (Map.Entry<String, String> entry : codeToState.entrySet()) {
            if (lower.matches(".*\\b" + entry.getKey() + "\\b.*")) {
                return entry.getValue();
            }
        }
        return null;
    }

    // ── Indic numeral normalization ──────────────────────────────────────

    /**
     * Converts Indic script digits (Devanagari, Bengali, Tamil, Telugu, Gujarati, Kannada)
     * to ASCII digits so year detection works in all languages.
     * e.g. "२०२१" → "2021", "২০২১" → "2021"
     */
    private String normalizeIndicDigits(String input) {
        if (input == null) return null;
        StringBuilder sb = new StringBuilder(input.length());
        for (int i = 0; i < input.length(); i++) {
            char c = input.charAt(i);
            // Devanagari digits: ०-९ (U+0966–U+096F)
            if (c >= '\u0966' && c <= '\u096F') { sb.append((char) ('0' + (c - '\u0966'))); }
            // Bengali digits: ০-৯ (U+09E6–U+09EF)
            else if (c >= '\u09E6' && c <= '\u09EF') { sb.append((char) ('0' + (c - '\u09E6'))); }
            // Tamil digits: ௦-௯ (U+0BE6–U+0BEF)
            else if (c >= '\u0BE6' && c <= '\u0BEF') { sb.append((char) ('0' + (c - '\u0BE6'))); }
            // Telugu digits: ౦-౯ (U+0C66–U+0C6F)
            else if (c >= '\u0C66' && c <= '\u0C6F') { sb.append((char) ('0' + (c - '\u0C66'))); }
            // Gujarati digits: ૦-૯ (U+0AE6–U+0AEF)
            else if (c >= '\u0AE6' && c <= '\u0AEF') { sb.append((char) ('0' + (c - '\u0AE6'))); }
            // Kannada digits: ೦-೯ (U+0CE6–U+0CEF)
            else if (c >= '\u0CE6' && c <= '\u0CEF') { sb.append((char) ('0' + (c - '\u0CE6'))); }
            else { sb.append(c); }
        }
        return sb.toString();
    }

    // ── Year detection from user message ────────────────────────────────

    // Ordered list of data years (earliest to latest) for range resolution
    private static final String[] ORDERED_DATA_YEARS = {
            "2020-2021", "2021-2022", "2022-2023", "2023-2024", "2024-2025"
    };

    // Map single calendar year to its data-year key
    private static final Map<String, String> SINGLE_YEAR_TO_DATA_YEAR = new java.util.LinkedHashMap<>();
    static {
        SINGLE_YEAR_TO_DATA_YEAR.put("2020", "2020-2021");
        SINGLE_YEAR_TO_DATA_YEAR.put("2021", "2021-2022");
        SINGLE_YEAR_TO_DATA_YEAR.put("2022", "2022-2023");
        SINGLE_YEAR_TO_DATA_YEAR.put("2023", "2023-2024");
        SINGLE_YEAR_TO_DATA_YEAR.put("2024", "2024-2025");
        SINGLE_YEAR_TO_DATA_YEAR.put("2025", "2024-2025");
    }

    /**
     * Detect ALL years mentioned in the message.
     * Handles year-range phrases like "from 2022 to 2025", "between 2021 and 2024",
     * as well as multiple individual years ("2022, 2023, 2024").
     * Returns a list of matching data-year keys, or null if none found.
     */
    private List<String> detectAllYearsFromMessage(String message) {
        String normalized = normalizeIndicDigits(message).toLowerCase();

        // ── Step 1: Check for year-range phrases ──
        // Patterns like: "from 2022 to 2025", "2022 to 2025", "between 2020 and 2024",
        //                 "2022 se 2025", "2022 से 2025" (Hindi "se" = from/to)
        java.util.regex.Pattern rangePattern = java.util.regex.Pattern.compile(
                "(20[0-9]{2})\\s*(?:to|through|till|until|se|से|-|–)\\s*(20[0-9]{2})");
        java.util.regex.Matcher rangeMatcher = rangePattern.matcher(normalized);
        if (rangeMatcher.find()) {
            int startYear = Integer.parseInt(rangeMatcher.group(1));
            int endYear = Integer.parseInt(rangeMatcher.group(2));
            if (startYear > endYear) { int tmp = startYear; startYear = endYear; endYear = tmp; }

            List<String> yearsInRange = new ArrayList<>();
            for (String dataYear : ORDERED_DATA_YEARS) {
                int dyStart = Integer.parseInt(dataYear.split("-")[0]);
                if (dyStart >= startYear && dyStart <= endYear) {
                    yearsInRange.add(dataYear);
                }
            }
            // Also include the end year's data-year if it maps to one
            String endMapped = SINGLE_YEAR_TO_DATA_YEAR.get(String.valueOf(endYear));
            if (endMapped != null && !yearsInRange.contains(endMapped)) {
                yearsInRange.add(endMapped);
            }
            if (!yearsInRange.isEmpty()) return yearsInRange;
        }

        // ── Step 2: Collect all individually mentioned years ──
        // Check full fiscal year ranges first ("2022-2023", "2022-23")
        Map<String, String> fiscalRanges = new java.util.LinkedHashMap<>();
        fiscalRanges.put("2024-2025", "2024-2025"); fiscalRanges.put("2024-25", "2024-2025");
        fiscalRanges.put("2023-2024", "2023-2024"); fiscalRanges.put("2023-24", "2023-2024");
        fiscalRanges.put("2022-2023", "2022-2023"); fiscalRanges.put("2022-23", "2022-2023");
        fiscalRanges.put("2021-2022", "2021-2022"); fiscalRanges.put("2021-22", "2021-2022");
        fiscalRanges.put("2020-2021", "2020-2021"); fiscalRanges.put("2020-21", "2020-2021");

        Set<String> foundYears = new java.util.LinkedHashSet<>();
        for (Map.Entry<String, String> entry : fiscalRanges.entrySet()) {
            if (normalized.contains(entry.getKey())) {
                foundYears.add(entry.getValue());
            }
        }

        // Then check single year mentions
        // Use regex to find all 4-digit years in the message
        java.util.regex.Pattern singlePattern = java.util.regex.Pattern.compile("(20[0-9]{2})");
        java.util.regex.Matcher singleMatcher = singlePattern.matcher(normalized);
        while (singleMatcher.find()) {
            String yr = singleMatcher.group(1);
            String mapped = SINGLE_YEAR_TO_DATA_YEAR.get(yr);
            if (mapped != null) {
                foundYears.add(mapped);
            }
        }

        if (!foundYears.isEmpty()) return new ArrayList<>(foundYears);
        return null;
    }

    /**
     * Backward-compatible: returns the first detected year or null.
     */
    private String detectYearFromMessage(String message) {
        List<String> years = detectAllYearsFromMessage(message);
        return (years != null && !years.isEmpty()) ? years.get(0) : null;
    }

    // ── Chat endpoint (updated with prediction context) ──────────────────

    @PostMapping("/chat")
    public ResponseEntity<ChatResponse> chat(@RequestBody ChatRequest request) {
        String year = request.getYear() != null ? request.getYear() : "2024-2025";
        String period = request.getPeriod() != null ? request.getPeriod() : "Annual";
        String language = request.getLanguage() != null ? request.getLanguage() : "en";

        // Detect all years mentioned in the message (handles ranges like "2022 to 2025")
        List<String> detectedYears = detectAllYearsFromMessage(request.getMessage());

        String ingresContext;
        if (detectedYears != null && detectedYears.size() > 1) {
            // Multi-year query: gather context for ALL detected years
            ingresContext = dataService.getContextForMultiYearQuery(
                    request.getMessage(), detectedYears, period);
            year = detectedYears.get(detectedYears.size() - 1); // use latest year as primary
        } else {
            // Single year query (original behavior)
            if (detectedYears != null && !detectedYears.isEmpty()) {
                year = detectedYears.get(0);
            }
            ingresContext = dataService.getContextForQuery(request.getMessage(), year, period);
        }

        String predictionContext = "";
        if (isPredictionQuery(request.getMessage())) {
            String detectedState = detectState(request.getMessage());
            if (detectedState != null) {
                predictionContext = predictionService.getPredictionContext(detectedState);
            } else {
                // General prediction/warning query — provide all warnings
                predictionContext = predictionService.getWarningsContext();
            }
        }

        String reply = groqService.chat(request.getMessage(), ingresContext, predictionContext, language);

        ChatResponse response = new ChatResponse();
        response.setReply(reply);
        response.setTimestamp(java.time.LocalDateTime.now().toString());
        response.setStatus("success");
        return ResponseEntity.ok(response);
    }

    // ── Existing data endpoints ──────────────────────────────────────────

    @GetMapping("/data/year/{year}")
    public ResponseEntity<?> getDataByYear(@PathVariable String year) {
        return ResponseEntity.ok(Map.of(
                "national", dataService.getNationalByYear(year),
                "states", dataService.getStatesByYear(year),
                "year", year));
    }

    @GetMapping("/data/state/{stateName}")
    public ResponseEntity<?> getStateData(@PathVariable String stateName) {
        var data = dataService.getStateData(stateName);
        if (data == null)
            return ResponseEntity.notFound().build();
        return ResponseEntity.ok(data);
    }

    @GetMapping("/data/national")
    public ResponseEntity<?> getNationalData() {
        return ResponseEntity.ok(dataService.getNationalSummary());
    }

    // ── NEW: Prediction endpoints ────────────────────────────────────────

    /**
     * GET /api/predict/{state}
     * Returns predictions for 2025–2030 for a given state.
     */
    @GetMapping("/predict/{state}")
    public ResponseEntity<?> getPredictions(@PathVariable String state) {
        List<StatePrediction> predictions = predictionService.getPredictionsForState(state);
        if (predictions.isEmpty()) {
            return ResponseEntity.badRequest().body(Map.of(
                    "error", "State not found or no prediction data available",
                    "availableStates", predictionService.getAvailableStates()
            ));
        }
        return ResponseEntity.ok(Map.of(
                "state", state,
                "predictions", predictions,
                "methodology", "OLS Linear Regression on CGWB data (2017-2023)",
                "disclaimer", "Projections are statistical estimates. Actual values may vary."
        ));
    }

    /**
     * GET /api/predict/{state}/{year}
     * Returns prediction for a specific state and year.
     */
    @GetMapping("/predict/{state}/{year}")
    public ResponseEntity<?> getPredictionByYear(
            @PathVariable String state, @PathVariable int year) {
        if (year < 2025 || year > 2030) {
            return ResponseEntity.badRequest().body(Map.of(
                    "error", "Year must be between 2025 and 2030"
            ));
        }
        StatePrediction prediction = predictionService.getPredictionForStateAndYear(state, year);
        if (prediction == null) {
            return ResponseEntity.badRequest().body(Map.of(
                    "error", "State not found or no prediction data available",
                    "availableStates", predictionService.getAvailableStates()
            ));
        }
        return ResponseEntity.ok(prediction);
    }

    /**
     * GET /api/predict/warnings
     * Returns all state warnings sorted by urgency.
     */
    @GetMapping("/predict/warnings")
    public ResponseEntity<?> getWarnings() {
        return ResponseEntity.ok(Map.of(
                "warnings", predictionService.getAllWarnings(),
                "generatedAt", java.time.LocalDateTime.now().toString(),
                "methodology", "OLS Linear Regression on CGWB data (2017-2023)"
        ));
    }

    @GetMapping("/health")
    public ResponseEntity<String> health() {
        return ResponseEntity.ok("INGRES ChatBot API is running!");
    }
}