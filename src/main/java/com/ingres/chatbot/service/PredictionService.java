package com.ingres.chatbot.service;

import com.ingres.chatbot.model.StatePrediction;
import org.springframework.stereotype.Service;

import java.util.*;

@Service
public class PredictionService {

    /**
     * Historical CGWB data for 8 major states (2017–2023).
     * Each entry: { year, recharge (BCM), extraction (BCM), stage (%) }
     */
    private final Map<String, double[][]> historicalData = new LinkedHashMap<>();
    private final Map<String, String> stateCodeMap = new LinkedHashMap<>();

    public PredictionService() {
        initializeHistoricalData();
    }

    private void initializeHistoricalData() {
        // ── Rajasthan ──
        stateCodeMap.put("Rajasthan", "RJ");
        historicalData.put("Rajasthan", new double[][] {
                // { year, recharge BCM, extraction BCM, stage %, rainfall mm }
                { 2017, 11.1, 13.0, 117, 480 },
                { 2018, 11.6, 13.5, 116, 460 },
                { 2019, 12.2, 14.2, 116, 470 },
                { 2020, 13.0, 15.1, 116, 450 },
                { 2021, 13.8, 15.9, 115, 430 },
                { 2022, 14.6, 16.8, 115, 440 },
                { 2023, 15.2, 17.4, 114, 420 }
        });

        // ── Punjab ──
        stateCodeMap.put("Punjab", "PB");
        historicalData.put("Punjab", new double[][] {
                { 2017, 16.2, 30.2, 186, 560 },
                { 2018, 16.7, 30.8, 184, 550 },
                { 2019, 17.1, 31.4, 184, 530 },
                { 2020, 17.8, 32.0, 180, 540 },
                { 2021, 18.3, 32.5, 178, 520 },
                { 2022, 18.7, 33.1, 177, 510 },
                { 2023, 19.2, 33.8, 176, 505 }
        });

        // ── Haryana ──
        stateCodeMap.put("Haryana", "HR");
        historicalData.put("Haryana", new double[][] {
                { 2017, 10.8, 15.6, 144, 490 },
                { 2018, 11.2, 16.1, 144, 480 },
                { 2019, 11.7, 16.7, 143, 500 },
                { 2020, 12.3, 17.2, 140, 470 },
                { 2021, 12.8, 17.8, 139, 485 },
                { 2022, 13.4, 18.3, 137, 460 },
                { 2023, 13.8, 18.9, 137, 465 }
        });

        // ── Gujarat ──
        stateCodeMap.put("Gujarat", "GJ");
        historicalData.put("Gujarat", new double[][] {
                { 2017, 17.5, 15.9, 91, 890 },
                { 2018, 18.1, 16.4, 91, 880 },
                { 2019, 18.8, 17.1, 91, 870 },
                { 2020, 19.4, 17.8, 92, 860 },
                { 2021, 20.0, 18.5, 93, 850 },
                { 2022, 20.6, 19.1, 93, 855 },
                { 2023, 21.2, 19.8, 93, 850 }
        });

        // ── Tamil Nadu ──
        stateCodeMap.put("Tamil Nadu", "TN");
        historicalData.put("Tamil Nadu", new double[][] {
                { 2017, 15.8, 13.5, 85, 950 },
                { 2018, 16.3, 14.0, 86, 940 },
                { 2019, 16.8, 14.6, 87, 930 },
                { 2020, 17.4, 15.2, 87, 920 },
                { 2021, 17.9, 15.8, 88, 910 },
                { 2022, 18.3, 16.5, 90, 915 },
                { 2023, 18.9, 17.1, 91, 914 }
        });

        // ── Karnataka ──
        stateCodeMap.put("Karnataka", "KA");
        historicalData.put("Karnataka", new double[][] {
                { 2017, 14.8, 13.1, 89, 1200 },
                { 2018, 15.3, 13.5, 88, 1180 },
                { 2019, 15.8, 14.0, 89, 1190 },
                { 2020, 16.4, 14.6, 89, 1160 },
                { 2021, 16.9, 15.2, 90, 1150 },
                { 2022, 17.6, 16.1, 92, 1145 },
                { 2023, 18.2, 16.8, 92, 1140 }
        });

        // ── Maharashtra ──
        stateCodeMap.put("Maharashtra", "MH");
        historicalData.put("Maharashtra", new double[][] {
                { 2017, 28.5, 21.2, 74, 1190 },
                { 2018, 29.4, 21.9, 74, 1180 },
                { 2019, 30.2, 22.7, 75, 1175 },
                { 2020, 31.4, 23.6, 75, 1165 },
                { 2021, 32.5, 24.5, 75, 1160 },
                { 2022, 33.4, 25.8, 77, 1155 },
                { 2023, 34.3, 26.8, 78, 1150 }
        });

        // ── Uttar Pradesh ──
        stateCodeMap.put("Uttar Pradesh", "UP");
        historicalData.put("Uttar Pradesh", new double[][] {
                { 2017, 62.0, 43.2, 70, 810 },
                { 2018, 63.8, 44.5, 70, 800 },
                { 2019, 65.5, 46.1, 70, 795 },
                { 2020, 68.0, 48.0, 71, 785 },
                { 2021, 70.2, 49.8, 71, 780 },
                { 2022, 71.9, 51.4, 71, 775 },
                { 2023, 73.5, 52.9, 72, 770 }
        });
    }

    // ────────────────────────────────────────────────────────────────────────
    // OLS Linear Regression (simple least-squares)
    // ────────────────────────────────────────────────────────────────────────

    /**
     * Returns { slope, intercept } for the given (x, y) data.
     */
    private double[] linearRegression(double[] x, double[] y) {
        int n = x.length;
        double sumX = 0, sumY = 0, sumXY = 0, sumX2 = 0;
        for (int i = 0; i < n; i++) {
            sumX += x[i];
            sumY += y[i];
            sumXY += x[i] * y[i];
            sumX2 += x[i] * x[i];
        }
        double slope = (n * sumXY - sumX * sumY) / (n * sumX2 - sumX * sumX);
        double intercept = (sumY - slope * sumX) / n;
        return new double[] { slope, intercept };
    }

    private double predict(double[] coefficients, double x) {
        return coefficients[0] * x + coefficients[1];
    }

    // ────────────────────────────────────────────────────────────────────────
    // Risk Classification
    // ────────────────────────────────────────────────────────────────────────

    private String classifyRisk(double stage) {
        if (stage > 100)
            return "CRITICAL";
        if (stage > 90)
            return "HIGH";
        if (stage > 70)
            return "MODERATE";
        return "LOW";
    }

    /**
     * Calculate how many years from the latest historical year
     * until the stage crosses 100%.
     * Returns -1 if already over-exploited (latest stage >= 100).
     * Returns 99 if the trend is flat or declining (will never cross).
     */
    private int yearsUntilOverExploited(double[] stageCoefficients, double latestYear, double latestStage) {
        if (latestStage >= 100)
            return -1;

        double slope = stageCoefficients[0];
        if (slope <= 0)
            return 99; // not trending upward

        // stage(year) = slope * year + intercept = 100
        double yearAt100 = (100 - stageCoefficients[1]) / slope;
        int years = (int) Math.ceil(yearAt100 - latestYear);
        return Math.max(years, 0);
    }

    // ────────────────────────────────────────────────────────────────────────
    // Public API Methods
    // ────────────────────────────────────────────────────────────────────────

    /**
     * Resolves a state name from user input (case-insensitive, supports codes).
     */
    private String resolveStateName(String input) {
        if (input == null)
            return null;
        String lower = input.trim().toLowerCase();
        for (Map.Entry<String, String> entry : stateCodeMap.entrySet()) {
            if (entry.getKey().toLowerCase().equals(lower) ||
                    entry.getValue().toLowerCase().equals(lower)) {
                return entry.getKey();
            }
        }
        // Partial match
        for (String name : stateCodeMap.keySet()) {
            if (name.toLowerCase().contains(lower) || lower.contains(name.toLowerCase())) {
                return name;
            }
        }
        return null;
    }

    /**
     * Get predictions for a state from 2025–2030.
     */
    public List<StatePrediction> getPredictionsForState(String stateInput) {
        String stateName = resolveStateName(stateInput);
        if (stateName == null)
            return Collections.emptyList();

        double[][] data = historicalData.get(stateName);
        String stateCode = stateCodeMap.get(stateName);

        double[] years = new double[data.length];
        double[] recharges = new double[data.length];
        double[] extractions = new double[data.length];
        double[] stages = new double[data.length];
        double[] rainfalls = new double[data.length];

        for (int i = 0; i < data.length; i++) {
            years[i] = data[i][0];
            recharges[i] = data[i][1];
            extractions[i] = data[i][2];
            stages[i] = data[i][3];
            rainfalls[i] = data[i][4];
        }

        double[] rechargeCoeff = linearRegression(years, recharges);
        double[] extractionCoeff = linearRegression(years, extractions);
        double[] stageCoeff = linearRegression(years, stages);
        double[] rainfallCoeff = linearRegression(years, rainfalls);

        double latestYear = years[years.length - 1];
        double latestStage = stages[stages.length - 1];
        int yearsLeft = yearsUntilOverExploited(stageCoeff, latestYear, latestStage);

        List<StatePrediction> predictions = new ArrayList<>();
        for (int y = 2025; y <= 2030; y++) {
            StatePrediction sp = new StatePrediction();
            sp.setStateName(stateName);
            sp.setStateCode(stateCode);
            sp.setYear(y);
            sp.setPredictedRecharge(Math.round(predict(rechargeCoeff, y) * 10.0) / 10.0);
            sp.setPredictedExtraction(Math.round(predict(extractionCoeff, y) * 10.0) / 10.0);
            sp.setPredictedRainfall(Math.round(predict(rainfallCoeff, y) * 10.0) / 10.0);

            double predictedStage = predict(stageCoeff, y);
            sp.setPredictedStage(Math.round(predictedStage * 10.0) / 10.0);
            sp.setRiskLevel(classifyRisk(predictedStage));

            // Adjust years-until for future year perspective
            if (predictedStage >= 100) {
                sp.setYearsUntilOverExploited(-1);
            } else if (yearsLeft == 99) {
                sp.setYearsUntilOverExploited(99);
            } else {
                int remaining = (int) Math.ceil(((100 - stageCoeff[1]) / stageCoeff[0]) - y);
                sp.setYearsUntilOverExploited(Math.max(remaining, 0));
            }

            predictions.add(sp);
        }

        return predictions;
    }

    /**
     * Get prediction for a specific state and year.
     */
    public StatePrediction getPredictionForStateAndYear(String stateInput, int year) {
        List<StatePrediction> all = getPredictionsForState(stateInput);
        return all.stream()
                .filter(p -> p.getYear() == year)
                .findFirst()
                .orElse(null);
    }

    /**
     * Get all warnings — states at risk, sorted by urgency (fewest years until
     * over-exploited first).
     */
    public List<Map<String, Object>> getAllWarnings() {
        List<Map<String, Object>> warnings = new ArrayList<>();

        for (String stateName : historicalData.keySet()) {
            List<StatePrediction> predictions = getPredictionsForState(stateName);
            if (predictions.isEmpty())
                continue;

            StatePrediction latest = predictions.get(predictions.size() - 1); // 2030 prediction
            StatePrediction earliest = predictions.get(0); // 2025 prediction

            Map<String, Object> warning = new LinkedHashMap<>();
            warning.put("state", stateName);
            warning.put("stateCode", stateCodeMap.get(stateName));
            warning.put("currentRisk2025", earliest.getRiskLevel());
            warning.put("projectedRisk2030", latest.getRiskLevel());
            warning.put("stage2025", earliest.getPredictedStage());
            warning.put("stage2030", latest.getPredictedStage());
            warning.put("yearsUntilOverExploited", earliest.getYearsUntilOverExploited());

            // Trend direction
            double trend = latest.getPredictedStage() - earliest.getPredictedStage();
            warning.put("trendDirection", trend > 0 ? "WORSENING" : (trend < 0 ? "IMPROVING" : "STABLE"));

            warnings.add(warning);
        }

        // Sort: already over-exploited first (-1), then by fewest years remaining
        warnings.sort((a, b) -> {
            int ya = (int) a.get("yearsUntilOverExploited");
            int yb = (int) b.get("yearsUntilOverExploited");
            if (ya == -1 && yb == -1)
                return 0;
            if (ya == -1)
                return -1;
            if (yb == -1)
                return 1;
            return Integer.compare(ya, yb);
        });

        return warnings;
    }

    /**
     * Build a context string for AI prompt injection.
     */
    public String getPredictionContext(String stateInput) {
        String stateName = resolveStateName(stateInput);
        if (stateName == null)
            return "";

        List<StatePrediction> predictions = getPredictionsForState(stateName);
        if (predictions.isEmpty())
            return "";

        StringBuilder ctx = new StringBuilder();
        ctx.append("GROUNDWATER PREDICTIONS FOR ").append(stateName.toUpperCase())
                .append(" (2025-2030), based on OLS linear regression of CGWB data 2017-2023:\n");

        for (StatePrediction p : predictions) {
            ctx.append("• ").append(p.toContextString()).append("\n");
        }

        // Add historical context
        double[][] data = historicalData.get(stateName);
        ctx.append("\nHISTORICAL TREND (").append(stateName).append("):\n");
        for (double[] row : data) {
            ctx.append("• ").append((int) row[0])
                    .append(" — Recharge: ").append(row[1]).append(" BCM")
                    .append(", Extraction: ").append(row[2]).append(" BCM")
                    .append(", Stage: ").append((int) row[3]).append("%")
                    .append(", Rainfall: ").append(row[4]).append(" mm\n");
        }

        return ctx.toString();
    }

    /**
     * Build a general warnings context string for AI.
     */
    public String getWarningsContext() {
        List<Map<String, Object>> warnings = getAllWarnings();
        StringBuilder ctx = new StringBuilder();
        ctx.append("GROUNDWATER RISK WARNINGS (All States, Predicted 2025-2030):\n");
        for (Map<String, Object> w : warnings) {
            ctx.append("• ").append(w.get("state"))
                    .append(" — Risk 2025: ").append(w.get("currentRisk2025"))
                    .append(", Risk 2030: ").append(w.get("projectedRisk2030"))
                    .append(", Stage 2030: ").append(w.get("stage2030")).append("%")
                    .append(", Trend: ").append(w.get("trendDirection"));
            int yrs = (int) w.get("yearsUntilOverExploited");
            if (yrs == -1) {
                ctx.append(", ALREADY OVER-EXPLOITED");
            } else if (yrs < 99) {
                ctx.append(", Over-exploited in ~").append(yrs).append(" years");
            }
            ctx.append("\n");
        }
        return ctx.toString();
    }

    /**
     * Get the set of state names that have prediction data.
     */
    public Set<String> getAvailableStates() {
        return historicalData.keySet();
    }
}
