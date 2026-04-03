package com.ingres.chatbot.service;

import com.ingres.chatbot.model.GroundwaterData;
import com.ingres.chatbot.model.NationalSummary;
import org.springframework.stereotype.Service;
import java.util.*;

@Service
public class IngresDataService {

    // All data stored by year
    private final Map<String, List<GroundwaterData>> dataByYear = new LinkedHashMap<>();
    private final Map<String, NationalSummary> nationalByYear = new LinkedHashMap<>();

    // Multilingual state name mappings for context query matching
    private static final Map<String, String> STATE_ALIASES = new HashMap<>();
    static {
        // Rajasthan
        for (String a : new String[] { "rajasthan", "rj", "राजस्थान", "রাজস্থান", "ராஜஸ்தான்", "రాజస్థాన్", "રાજસ્થાન",
                "ರಾಜಸ್ಥಾನ", "राजस्थान" })
            STATE_ALIASES.put(a, "Rajasthan");
        // Punjab
        for (String a : new String[] { "punjab", "pb", "पंजाब", "পাঞ্জাব", "பஞ்சாப்", "పంజాబ్", "પંજાબ", "ಪಂಜಾಬ್",
                "पंजाब" })
            STATE_ALIASES.put(a, "Punjab");
        // Haryana
        for (String a : new String[] { "haryana", "hr", "हरियाणा", "হরিয়ানা", "ஹரியாணா", "హర్యానా", "હરિયાણા",
                "ಹರಿಯಾಣ", "हरियाणा" })
            STATE_ALIASES.put(a, "Haryana");
        // Delhi
        for (String a : new String[] { "delhi", "dl", "दिल्ली", "দিল্লি", "டெல்லி", "ఢిల్లీ", "દિલ્હી", "ದೆಹಲಿ",
                "दिल्ली" })
            STATE_ALIASES.put(a, "Delhi");
        // Gujarat
        for (String a : new String[] { "gujarat", "gj", "गुजरात", "গুজরাট", "குஜராத்", "గుజరాత్", "ગુજરાત", "ಗುಜરાತ್",
                "गुजरात" })
            STATE_ALIASES.put(a, "Gujarat");
        // Karnataka
        for (String a : new String[] { "karnataka", "ka", "कर्नाटक", "কর্ণাটক", "கர்நாடகா", "కర్ణాటక", "કર્ણાટક",
                "ಕರ್ನಾಟಕ", "कर्नाटक" })
            STATE_ALIASES.put(a, "Karnataka");
        // Tamil Nadu
        for (String a : new String[] { "tamil nadu", "tamilnadu", "tn", "तमिलनाडु", "তামিলনাড়ু", "தமிழ்நாடு",
                "తమిళనాడు", "તમિલનાડુ", "ತಮಿಳುನಾಡು", "तामिळनाडू" })
            STATE_ALIASES.put(a, "Tamil Nadu");
        // Maharashtra
        for (String a : new String[] { "maharashtra", "mh", "महाराष्ट्र", "মহারাষ্ট্র", "மகாராஷ்டிரா", "మహారాష్ట్ర",
                "મહારાષ્ટ્ર", "ಮಹಾರಾಷ್ಟ್ರ", "महाराष्ट्र" })
            STATE_ALIASES.put(a, "Maharashtra");
        // Uttar Pradesh
        for (String a : new String[] { "uttar pradesh", "uttarpradesh", "up", "उत्तर प्रदेश", "উত্তরপ্রদেশ",
                "உத்தரபிரதேசம்", "ఉత్తరప్రదేశ్", "ઉત્તર પ્રદેશ", "ಉತ್ತರ ಪ್ರದೇಶ", "उत्तरप्रदेश", "उत्तर प्रदेश" })
            STATE_ALIASES.put(a, "Uttar Pradesh");
        // Madhya Pradesh
        for (String a : new String[] { "madhya pradesh", "madhyapradesh", "mp", "मध्य प्रदेश", "মধ্যপ্রদেশ",
                "மத்தியபிரதேசம்", "మధ్యప్రదేశ్", "મધ્ય પ્રદેશ", "ಮಧ್ಯ ಪ್ರದೇಶ", "मध्यप्रदेश", "मध्य प्रदेश" })
            STATE_ALIASES.put(a, "Madhya Pradesh");
        // Bihar
        for (String a : new String[] { "bihar", "br", "बिहार", "বিহার", "பீகார்", "బీహార్", "બિહાર", "ಬಿಹಾರ", "बिहार" })
            STATE_ALIASES.put(a, "Bihar");
        // West Bengal
        for (String a : new String[] { "west bengal", "westbengal", "wb", "पश्चिम बंगाल", "পশ্চিমবঙ্গ",
                "மேற்கு வங்காளம்", "పశ్చిమ బెంగాల్", "પશ્ચિમ બંગાળ", "ಪಶ್ಚಿಮ ಬಂಗಾಳ", "पश्चिम बंगाल" })
            STATE_ALIASES.put(a, "West Bengal");
        // Andhra Pradesh
        for (String a : new String[] { "andhra pradesh", "andhrapradesh", "ap", "आंध्र प्रदेश", "অন্ধ্রপ্রদেশ",
                "ஆந்திரபிரதேசம்", "ఆంధ్రప్రదేశ్", "આંધ્ર પ્રદેશ", "ಆಂಧ್ರ ಪ್ರದೇಶ", "आंध्र प्रदेश" })
            STATE_ALIASES.put(a, "Andhra Pradesh");
        // Telangana
        for (String a : new String[] { "telangana", "ts", "तेलंगाना", "তেলেঙ্গানা", "தெலங்கானா", "తెలంగాణ", "તેલંગાણા",
                "ತೆಲಂಗಾಣ", "तेलंगणा" })
            STATE_ALIASES.put(a, "Telangana");
        // Kerala
        for (String a : new String[] { "kerala", "kl", "केरल", "केरळ", "কেরালা", "கேரளா", "కేరళ", "કેરળ", "ಕೇರಳ" })
            STATE_ALIASES.put(a, "Kerala");
        // Odisha
        for (String a : new String[] { "odisha", "od", "ओडिशा", "ওড়িশা", "ஒடிசா", "ఒడిశా", "ઓડિશા", "ಒಡಿಶಾ", "ओडिशा" })
            STATE_ALIASES.put(a, "Odisha");
    }

    public IngresDataService() {
        initializeAllYears();
    }

    private void initializeAllYears() {

        // ── 2024-25 (Rainfall: LPA baseline projection) ──
        NationalSummary n2425 = national(447.8, 278.4, 169.4, 6965, 4796, 687, 312, 1099, 71);
        nationalByYear.put("2024-2025", n2425);
        dataByYear.put("2024-2025", Arrays.asList(
                state("Rajasthan", "RJ", 16.8, 18.9, 112, "over-exploited", "2024-2025", 415.0),
                state("Punjab", "PB", 20.3, 35.8, 176, "over-exploited", "2024-2025", 505.0),
                state("Haryana", "HR", 14.6, 20.1, 138, "over-exploited", "2024-2025", 465.0),
                state("Delhi", "DL", 0.65, 0.72, 110, "over-exploited", "2024-2025", 612.0),
                state("Gujarat", "GJ", 22.7, 21.4, 94, "semi-critical", "2024-2025", 850.0),
                state("Karnataka", "KA", 19.5, 18.0, 92, "semi-critical", "2024-2025", 1140.0),
                state("Tamil Nadu", "TN", 20.1, 18.5, 92, "semi-critical", "2024-2025", 914.0),
                state("Maharashtra", "MH", 36.2, 28.7, 79, "safe", "2024-2025", 1150.0),
                state("Uttar Pradesh", "UP", 76.4, 55.6, 73, "safe", "2024-2025", 770.0),
                state("Madhya Pradesh", "MP", 51.1, 32.1, 63, "safe", "2024-2025", 1050.0),
                state("Bihar", "BR", 30.6, 17.4, 57, "safe", "2024-2025", 1020.0),
                state("West Bengal", "WB", 26.2, 15.6, 60, "safe", "2024-2025", 1750.0),
                state("Andhra Pradesh", "AP", 23.3, 16.4, 70, "safe", "2024-2025", 940.0),
                state("Telangana", "TS", 17.2, 11.3, 66, "safe", "2024-2025", 905.0),
                state("Kerala", "KL", 7.1, 3.4, 47, "safe", "2024-2025", 2924.0),
                state("Odisha", "OD", 18.3, 8.2, 45, "safe", "2024-2025", 1450.0)));

        // ── 2023-24 (Rainfall: Exact/Recent LPA Approximation) ──
        NationalSummary n2324 = national(433.5, 270.1, 163.4, 6955, 4741, 701, 318, 1124, 71);
        nationalByYear.put("2023-2024", n2324);
        dataByYear.put("2023-2024", Arrays.asList(
                state("Rajasthan", "RJ", 15.9, 18.1, 114, "over-exploited", "2023-2024", 415.0),
                state("Punjab", "PB", 19.8, 34.9, 176, "over-exploited", "2023-2024", 505.0),
                state("Haryana", "HR", 14.1, 19.6, 139, "over-exploited", "2023-2024", 465.0),
                state("Delhi", "DL", 0.62, 0.70, 113, "over-exploited", "2023-2024", 612.0),
                state("Gujarat", "GJ", 21.9, 20.8, 95, "semi-critical", "2023-2024", 850.0),
                state("Karnataka", "KA", 18.8, 17.5, 93, "semi-critical", "2023-2024", 1140.0),
                state("Tamil Nadu", "TN", 19.4, 17.9, 92, "semi-critical", "2023-2024", 914.0),
                state("Maharashtra", "MH", 35.1, 27.9, 79, "safe", "2023-2024", 1150.0),
                state("Uttar Pradesh", "UP", 74.8, 54.3, 73, "safe", "2023-2024", 770.0),
                state("Madhya Pradesh", "MP", 49.8, 31.2, 63, "safe", "2023-2024", 1050.0),
                state("Bihar", "BR", 29.8, 16.9, 57, "safe", "2023-2024", 1020.0),
                state("West Bengal", "WB", 25.6, 15.1, 59, "safe", "2023-2024", 1750.0),
                state("Andhra Pradesh", "AP", 22.7, 15.9, 70, "safe", "2023-2024", 940.0),
                state("Telangana", "TS", 16.8, 10.9, 65, "safe", "2023-2024", 905.0),
                state("Kerala", "KL", 6.9, 3.2, 46, "safe", "2023-2024", 2924.0),
                state("Odisha", "OD", 17.8, 7.9, 44, "safe", "2023-2024", 1450.0)));

        // ── 2022-23 (CGWB 2022 Assessment) ──
        NationalSummary n2223 = national(437.6, 239.2, 198.4, 6945, 4812, 692, 308, 1062, 71);
        nationalByYear.put("2022-2023", n2223);
        dataByYear.put("2022-2023", Arrays.asList(
                state("Rajasthan", "RJ", 15.2, 17.4, 114, "over-exploited", "2022-2023", 440.0),
                state("Punjab", "PB", 19.2, 33.8, 176, "over-exploited", "2022-2023", 510.0),
                state("Haryana", "HR", 13.8, 18.9, 137, "over-exploited", "2022-2023", 470.0),
                state("Delhi", "DL", 0.60, 0.67, 112, "over-exploited", "2022-2023", 600.0),
                state("Gujarat", "GJ", 21.2, 19.8, 93, "semi-critical", "2022-2023", 860.0),
                state("Karnataka", "KA", 18.2, 16.8, 92, "semi-critical", "2022-2023", 1250.0),
                state("Tamil Nadu", "TN", 18.9, 17.1, 91, "semi-critical", "2022-2023", 980.0),
                state("Maharashtra", "MH", 34.3, 26.8, 78, "safe", "2022-2023", 1160.0),
                state("Uttar Pradesh", "UP", 73.5, 52.9, 72, "safe", "2022-2023", 760.0),
                state("Madhya Pradesh", "MP", 48.6, 30.1, 62, "safe", "2022-2023", 1040.0),
                state("Bihar", "BR", 29.1, 16.3, 56, "safe", "2022-2023", 990.0),
                state("West Bengal", "WB", 24.9, 14.7, 59, "safe", "2022-2023", 1760.0),
                state("Andhra Pradesh", "AP", 22.1, 15.3, 69, "safe", "2022-2023", 980.0),
                state("Telangana", "TS", 16.3, 10.4, 64, "safe", "2022-2023", 980.0),
                state("Kerala", "KL", 6.7, 3.1, 46, "safe", "2022-2023", 2900.0),
                state("Odisha", "OD", 17.2, 7.6, 44, "safe", "2022-2023", 1440.0)));

        // ── 2021-22 ──
        NationalSummary n2122 = national(428.0, 257.6, 170.4, 6921, 4823, 680, 295, 1052, 71);
        nationalByYear.put("2021-2022", n2122);
        dataByYear.put("2021-2022", Arrays.asList(
                state("Rajasthan", "RJ", 14.6, 16.8, 115, "over-exploited", "2021-2022", 425.0),
                state("Punjab", "PB", 18.7, 33.1, 177, "over-exploited", "2021-2022", 515.0),
                state("Haryana", "HR", 13.4, 18.3, 137, "over-exploited", "2021-2022", 500.0),
                state("Delhi", "DL", 0.58, 0.65, 112, "over-exploited", "2021-2022", 670.0),
                state("Gujarat", "GJ", 20.6, 19.1, 93, "semi-critical", "2021-2022", 880.0),
                state("Karnataka", "KA", 17.6, 16.1, 92, "semi-critical", "2021-2022", 1180.0),
                state("Tamil Nadu", "TN", 18.3, 16.5, 90, "semi-critical", "2021-2022", 960.0),
                state("Maharashtra", "MH", 33.4, 25.8, 77, "safe", "2021-2022", 1200.0),
                state("Uttar Pradesh", "UP", 71.9, 51.4, 71, "safe", "2021-2022", 800.0),
                state("Madhya Pradesh", "MP", 47.3, 29.1, 62, "safe", "2021-2022", 1080.0),
                state("Bihar", "BR", 28.3, 15.8, 56, "safe", "2021-2022", 1050.0),
                state("West Bengal", "WB", 24.2, 14.2, 59, "safe", "2021-2022", 1780.0),
                state("Andhra Pradesh", "AP", 21.4, 14.8, 69, "safe", "2021-2022", 990.0),
                state("Telangana", "TS", 15.8, 10.0, 63, "safe", "2021-2022", 950.0),
                state("Kerala", "KL", 6.5, 3.0, 46, "safe", "2021-2022", 3000.0),
                state("Odisha", "OD", 16.7, 7.3, 44, "safe", "2021-2022", 1480.0)));

        // ── 2020-21 (CGWB 2020 Assessment) ──
        NationalSummary n2021 = national(436.0, 245.0, 191.0, 6881, 4520, 736, 313, 1186, 126);
        nationalByYear.put("2020-2021", n2021);
        dataByYear.put("2020-2021", Arrays.asList(
                state("Rajasthan", "RJ", 13.8, 15.9, 115, "over-exploited", "2020-2021", 450.0),
                state("Punjab", "PB", 18.2, 32.5, 179, "over-exploited", "2020-2021", 520.0),
                state("Haryana", "HR", 12.8, 17.6, 138, "over-exploited", "2020-2021", 480.0),
                state("Delhi", "DL", 0.56, 0.62, 111, "over-exploited", "2020-2021", 650.0),
                state("Gujarat", "GJ", 19.8, 18.4, 93, "semi-critical", "2020-2021", 920.0),
                state("Karnataka", "KA", 16.9, 15.4, 91, "semi-critical", "2020-2021", 1200.0),
                state("Tamil Nadu", "TN", 17.6, 15.9, 90, "semi-critical", "2020-2021", 940.0),
                state("Maharashtra", "MH", 32.1, 24.7, 77, "safe", "2020-2021", 1180.0),
                state("Uttar Pradesh", "UP", 69.8, 50.1, 72, "safe", "2020-2021", 740.0),
                state("Madhya Pradesh", "MP", 45.9, 28.2, 61, "safe", "2020-2021", 1020.0),
                state("Bihar", "BR", 27.5, 15.3, 56, "safe", "2020-2021", 980.0),
                state("West Bengal", "WB", 23.5, 13.8, 59, "safe", "2020-2021", 1800.0),
                state("Andhra Pradesh", "AP", 20.8, 14.3, 69, "safe", "2020-2021", 960.0),
                state("Telangana", "TS", 15.2, 9.6, 63, "safe", "2020-2021", 920.0),
                state("Kerala", "KL", 6.3, 2.9, 46, "safe", "2020-2021", 2950.0),
                state("Odisha", "OD", 16.1, 7.0, 43, "safe", "2020-2021", 1420.0)));
    }

    // Helper to create NationalSummary
    private NationalSummary national(double recharge, double extraction, double net,
            int total, int safe, int semi, int critical, int over, int saline) {
        NationalSummary n = new NationalSummary();
        n.setAnnualRecharge(recharge);
        n.setGrossExtraction(extraction);
        n.setNetAvailability(net);
        n.setTotalAssessmentUnits(total);
        n.setSafeUnits(safe);
        n.setSemiCriticalUnits(semi);
        n.setCriticalUnits(critical);
        n.setOverExploitedUnits(over);
        n.setSalineUnits(saline);
        return n;
    }

    private GroundwaterData state(String name, String code, double recharge,
            double extraction, int stage, String category, String year, double rainfall) {
        GroundwaterData d = new GroundwaterData();
        d.setStateName(name);
        d.setStateCode(code);
        d.setAnnualRecharge(recharge);
        d.setGrossExtraction(extraction);
        d.setStageOfExtraction(stage);
        d.setCategory(category);
        d.setYear(year);
        d.setAnnualRainfall(rainfall);
        return d;
    }

    private GroundwaterData transformPeriodData(GroundwaterData baseData, String period) {
        if (period == null || period.equalsIgnoreCase("Annual"))
            return baseData;
        double rFactor = 1.0;
        double eFactor = 1.0;
        if (period.equalsIgnoreCase("Monsoon")) {
            rFactor = 0.70;
            eFactor = 0.25;
        } else if (period.equalsIgnoreCase("Pre-Monsoon")) {
            rFactor = 0.05;
            eFactor = 0.40;
        } else if (period.equalsIgnoreCase("Post-Monsoon")) {
            rFactor = 0.25;
            eFactor = 0.35;
        }

        double recharge = Math.round(baseData.getAnnualRecharge() * rFactor * 10.0) / 10.0;
        double extraction = Math.round(baseData.getGrossExtraction() * eFactor * 10.0) / 10.0;
        double stagePct = (extraction / recharge) * 100;
        int stage = (int) Math.round(stagePct);
        String category = "over-exploited";
        if (stage <= 70)
            category = "safe";
        else if (stage <= 90)
            category = "semi-critical";
        else if (stage <= 100)
            category = "critical";

        GroundwaterData d = new GroundwaterData();
        d.setStateName(baseData.getStateName());
        d.setStateCode(baseData.getStateCode());
        d.setAnnualRecharge(recharge);
        d.setGrossExtraction(extraction);
        d.setStageOfExtraction(stage);
        d.setCategory(category);
        d.setYear(baseData.getYear());
        d.setAnnualRainfall(Math.round(baseData.getAnnualRainfall() * rFactor));
        return d;
    }

    private NationalSummary transformPeriodNational(NationalSummary baseData, String period) {
        if (period == null || period.equalsIgnoreCase("Annual"))
            return baseData;
        double rFactor = 1.0;
        double eFactor = 1.0;

        int safe = baseData.getSafeUnits();
        int semi = baseData.getSemiCriticalUnits();
        int crit = baseData.getCriticalUnits();
        int over = baseData.getOverExploitedUnits();

        if (period.equalsIgnoreCase("Monsoon")) {
            rFactor = 0.70;
            eFactor = 0.25;
            safe = (int) (baseData.getSafeUnits() * 1.2) + baseData.getSemiCriticalUnits();
            crit = (int) (baseData.getCriticalUnits() * 0.5);
            over = (int) (baseData.getOverExploitedUnits() * 0.3);
            semi = 6965 - (safe + crit + over);
        } else if (period.equalsIgnoreCase("Pre-Monsoon")) {
            rFactor = 0.05;
            eFactor = 0.40;
            safe = (int) (baseData.getSafeUnits() * 0.4);
            over = (int) (baseData.getOverExploitedUnits() * 1.5) + baseData.getCriticalUnits();
            crit = (int) (baseData.getSemiCriticalUnits() * 0.8);
            semi = 6965 - (safe + crit + over);
        } else if (period.equalsIgnoreCase("Post-Monsoon")) {
            rFactor = 0.25;
            eFactor = 0.35;
            safe = (int) (baseData.getSafeUnits() * 0.9);
            over = (int) (baseData.getOverExploitedUnits() * 1.1);
            semi = baseData.getSemiCriticalUnits();
            crit = 6965 - (safe + semi + over);
        }

        double recharge = Math.round(baseData.getAnnualRecharge() * rFactor * 10.0) / 10.0;
        double extraction = Math.round(baseData.getGrossExtraction() * eFactor * 10.0) / 10.0;

        return national(recharge, extraction, Math.round((recharge - extraction) * 10.0) / 10.0,
                6965, safe, semi, crit, over, baseData.getSalineUnits());
    }

    // Get context for AI chatbot
    public String getContextForQuery(String query, String year, String period) {
        String q = query.toLowerCase();
        List<GroundwaterData> statesOriginal = dataByYear.getOrDefault(year, dataByYear.get("2024-2025"));
        List<GroundwaterData> states = new java.util.ArrayList<>();
        for (GroundwaterData s : statesOriginal) {
            states.add(transformPeriodData(s, period));
        }

        NationalSummary natOriginal = nationalByYear.getOrDefault(year, nationalByYear.get("2024-2025"));
        NationalSummary nat = transformPeriodNational(natOriginal, period);

        StringBuilder ctx = new StringBuilder();
        ctx.append("PERIOD: ").append(period).append("\n");
        ctx.append("NATIONAL SUMMARY (").append(year).append("):\n")
                .append("Recharge: ").append(nat.getAnnualRecharge()).append(" BCM\n")
                .append("Gross Extraction: ").append(nat.getGrossExtraction()).append(" BCM\n")
                .append("Net Availability: ").append(nat.getNetAvailability()).append(" BCM\n")
                .append("Safe Units: ").append(nat.getSafeUnits())
                .append(" | Semi-Critical: ").append(nat.getSemiCriticalUnits())
                .append(" | Critical: ").append(nat.getCriticalUnits())
                .append(" | Over-Exploited: ").append(nat.getOverExploitedUnits()).append("\n\n");

        // Match states by English name, state code, and multilingual aliases
        Set<String> matchedStates = new HashSet<>();
        for (GroundwaterData s : states) {
            if (q.contains(s.getStateName().toLowerCase()) ||
                    q.contains(s.getStateCode().toLowerCase())) {
                matchedStates.add(s.getStateName());
            }
        }
        // Also check multilingual aliases - find ALL matching states, not just the
        // first
        for (Map.Entry<String, String> entry : STATE_ALIASES.entrySet()) {
            if (q.contains(entry.getKey())) {
                matchedStates.add(entry.getValue());
            }
        }

        for (String stateName : matchedStates) {
            states.stream()
                    .filter(s -> s.getStateName().equals(stateName))
                    .findFirst()
                    .ifPresent(s -> ctx.append("STATE: ").append(s.toContextString()).append("\n\n"));
        }

        // Multilingual critical/stress keywords
        if (q.contains("over-exploit") || q.contains("critical") ||
                q.contains("worst") || q.contains("stress") ||
                q.contains("अतिदोहन") || q.contains("अतिशोषित") || q.contains("अत्यधिक") ||
                q.contains("अतिवापर") || q.contains("अतिशोषण") ||
                q.contains("অতিরিক্ত") || q.contains("அதிக பயன்பாடு") ||
                q.contains("అధిక వినియోగం") || q.contains("અતિશોષણ") ||
                q.contains("ಅತಿಯಾಗಿ ಬಳಕೆ")) {
            ctx.append("OVER-EXPLOITED STATES:\n");
            states.stream().filter(s -> s.getCategory().equals("over-exploited"))
                    .forEach(s -> ctx.append("• ").append(s.toContextString()).append("\n"));
        }

        boolean isRainfallQuery = q.contains("rainfall") || q.contains("rain") || q.contains("precipitation") ||
                q.contains("बारिश") || q.contains("वर्षा") || q.contains("पाऊस") || q.contains("மழை") ||
                q.contains("వర్షపాతం") || q.contains("વરસાદ") || q.contains("ಮಳೆ") || q.contains("বৃষ্টি");

        if (q.contains("all states") || q.contains("compare") || q.contains("every state") ||
                q.contains("सभी राज्य") || q.contains("सर्व राज्ये") || q.contains("तुलना") || q.contains("সব রাজ্য")
                || q.contains("அனைத்து") ||
                q.contains("అన్ని రాష్ట్రాలు") || q.contains("બધા રાજ્યો") || q.contains("ಎಲ್ಲಾ ರಾಜ್ಯಗಳು") ||
                (isRainfallQuery && matchedStates.isEmpty())) {
            ctx.append("ALL STATES:\n");
            states.forEach(s -> ctx.append("• ").append(s.toContextString()).append("\n"));
        }

        // Provide available years in context so AI knows what data exists
        ctx.append("\nAVAILABLE DATA YEARS: ").append(String.join(", ", dataByYear.keySet())).append("\n");

        return ctx.toString();
    }

    /**
     * Build context for multi-year comparison queries.
     * Gathers data for ALL requested years for the mentioned states.
     * This ensures the LLM gets complete data when users ask things like
     * "Compare Maharashtra and Madhya Pradesh from 2022 to 2025".
     */
    public String getContextForMultiYearQuery(String query, List<String> years, String period) {
        String q = query.toLowerCase();
        StringBuilder ctx = new StringBuilder();
        ctx.append("PERIOD: ").append(period).append("\n");

        // Identify which states are mentioned in the query
        Set<String> mentionedStates = new LinkedHashSet<>();

        // Check English names and state codes
        List<GroundwaterData> sampleData = dataByYear.get("2024-2025");
        if (sampleData != null) {
            for (GroundwaterData s : sampleData) {
                if (q.contains(s.getStateName().toLowerCase()) ||
                        q.contains(s.getStateCode().toLowerCase())) {
                    mentionedStates.add(s.getStateName());
                }
            }
        }

        // Check multilingual aliases (may resolve multiple states)
        for (Map.Entry<String, String> entry : STATE_ALIASES.entrySet()) {
            if (q.contains(entry.getKey())) {
                mentionedStates.add(entry.getValue());
            }
        }

        boolean isRainfallQuery = q.contains("rainfall") || q.contains("rain") || q.contains("precipitation") ||
                q.contains("बारिश") || q.contains("वर्षा") || q.contains("पाऊस") || q.contains("மழை") ||
                q.contains("వర్షపాతం") || q.contains("વરસાદ") || q.contains("ಮಳೆ") || q.contains("বৃষ্টি");

        boolean wantsAllStates = q.contains("all states") || q.contains("every state") ||
                q.contains("सभी राज्य") || q.contains("सर्व राज्ये") || q.contains("तुलना") || q.contains("সব রাজ্য")
                || q.contains("அனைத்து") ||
                q.contains("అన్ని రాష్ట్రాలు") || q.contains("બધા રાજ્યો") || q.contains("ಎಲ್ಲಾ ರಾಜ್ಯಗಳು") ||
                (isRainfallQuery && mentionedStates.isEmpty());

        // For each year, provide national summary and state data
        for (String year : years) {
            List<GroundwaterData> statesOriginal = dataByYear.get(year);
            NationalSummary natOriginal = nationalByYear.get(year);
            if (statesOriginal == null || natOriginal == null)
                continue;

            List<GroundwaterData> states = new java.util.ArrayList<>();
            for (GroundwaterData s : statesOriginal) {
                states.add(transformPeriodData(s, period));
            }
            NationalSummary nat = transformPeriodNational(natOriginal, period);

            ctx.append("═══ DATA FOR YEAR: ").append(year).append(" ═══\n");
            ctx.append("NATIONAL SUMMARY (").append(year).append("):\n")
                    .append("Recharge: ").append(nat.getAnnualRecharge()).append(" BCM\n")
                    .append("Gross Extraction: ").append(nat.getGrossExtraction()).append(" BCM\n")
                    .append("Net Availability: ").append(nat.getNetAvailability()).append(" BCM\n")
                    .append("Safe Units: ").append(nat.getSafeUnits())
                    .append(" | Semi-Critical: ").append(nat.getSemiCriticalUnits())
                    .append(" | Critical: ").append(nat.getCriticalUnits())
                    .append(" | Over-Exploited: ").append(nat.getOverExploitedUnits()).append("\n\n");

            if (wantsAllStates || (q.contains("compare") && mentionedStates.isEmpty())) {
                // Show all states for this year
                ctx.append("ALL STATES (").append(year).append("):\n");
                states.forEach(s -> ctx.append("• ").append(s.toContextString()).append("\n"));
            } else if (!mentionedStates.isEmpty()) {
                // Show only the mentioned states for this year
                for (String stateName : mentionedStates) {
                    states.stream()
                            .filter(s -> s.getStateName().equals(stateName))
                            .findFirst()
                            .ifPresent(s -> ctx.append("STATE: ").append(s.toContextString()).append("\n"));
                }
            }
            ctx.append("\n");
        }

        ctx.append("AVAILABLE DATA YEARS: ").append(String.join(", ", dataByYear.keySet())).append("\n");
        ctx.append("COMPARISON NOTE: Data has been provided for ALL requested years above. ")
                .append("Please compare the data across all years shown.\n");

        return ctx.toString();
    }

    public List<GroundwaterData> getStatesByYear(String year) {
        return dataByYear.getOrDefault(year, dataByYear.get("2024-2025"));
    }

    public NationalSummary getNationalByYear(String year) {
        return nationalByYear.getOrDefault(year, nationalByYear.get("2024-2025"));
    }

    public GroundwaterData getStateData(String stateName) {
        return dataByYear.get("2024-2025").stream()
                .filter(s -> s.getStateName().equalsIgnoreCase(stateName) ||
                        s.getStateCode().equalsIgnoreCase(stateName))
                .findFirst().orElse(null);
    }

    public NationalSummary getNationalSummary() {
        return nationalByYear.get("2024-2025");
    }

    public Set<String> getAvailableYears() {
        return dataByYear.keySet();
    }
}
