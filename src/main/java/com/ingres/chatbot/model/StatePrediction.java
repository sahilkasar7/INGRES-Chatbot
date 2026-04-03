package com.ingres.chatbot.model;

public class StatePrediction {
    private String stateName;
    private String stateCode;
    private int year;
    private double predictedRecharge;    // BCM
    private double predictedExtraction;  // BCM
    private double predictedStage;       // percentage
    private double predictedRainfall;    // mm
    private String riskLevel;            // LOW, MODERATE, HIGH, CRITICAL
    private int yearsUntilOverExploited; // -1 if already over-exploited

    public String toContextString() {
        return stateName + " (" + year + ") | Predicted Recharge: " +
                String.format("%.1f", predictedRecharge) + " BCM" +
                " | Predicted Extraction: " + String.format("%.1f", predictedExtraction) + " BCM" +
                " | Predicted Stage: " + String.format("%.1f", predictedStage) + "%" +
                " | Predicted Rainfall: " + String.format("%.1f", predictedRainfall) + " mm" +
                " | Risk: " + riskLevel +
                (yearsUntilOverExploited >= 0
                        ? " | Years until over-exploited: " + yearsUntilOverExploited
                        : " | ALREADY OVER-EXPLOITED");
    }

    // Getters and Setters
    public String getStateName() { return stateName; }
    public void setStateName(String stateName) { this.stateName = stateName; }

    public String getStateCode() { return stateCode; }
    public void setStateCode(String stateCode) { this.stateCode = stateCode; }

    public int getYear() { return year; }
    public void setYear(int year) { this.year = year; }

    public double getPredictedRecharge() { return predictedRecharge; }
    public void setPredictedRecharge(double predictedRecharge) { this.predictedRecharge = predictedRecharge; }

    public double getPredictedExtraction() { return predictedExtraction; }
    public void setPredictedExtraction(double predictedExtraction) { this.predictedExtraction = predictedExtraction; }

    public double getPredictedStage() { return predictedStage; }
    public void setPredictedStage(double predictedStage) { this.predictedStage = predictedStage; }

    public double getPredictedRainfall() { return predictedRainfall; }
    public void setPredictedRainfall(double predictedRainfall) { this.predictedRainfall = predictedRainfall; }

    public String getRiskLevel() { return riskLevel; }
    public void setRiskLevel(String riskLevel) { this.riskLevel = riskLevel; }

    public int getYearsUntilOverExploited() { return yearsUntilOverExploited; }
    public void setYearsUntilOverExploited(int yearsUntilOverExploited) { this.yearsUntilOverExploited = yearsUntilOverExploited; }
}
