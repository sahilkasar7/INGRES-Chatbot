package com.ingres.chatbot.model;

public class GroundwaterData {
    private String stateName, stateCode, category, year;
    private double annualRecharge, grossExtraction, annualRainfall;
    private int stageOfExtraction;

    public String toContextString() {
        return stateName + " | Recharge: " + annualRecharge + " BCM" +
                " | Extraction: " + grossExtraction + " BCM" +
                " | Stage: " + stageOfExtraction + "%" +
                " | Category: " + category +
                " | Rainfall: " + annualRainfall + " mm";
    }

    public String getStateName() {
        return stateName;
    }

    public void setStateName(String s) {
        this.stateName = s;
    }

    public String getStateCode() {
        return stateCode;
    }

    public void setStateCode(String s) {
        this.stateCode = s;
    }

    public String getCategory() {
        return category;
    }

    public void setCategory(String s) {
        this.category = s;
    }

    public String getYear() {
        return year;
    }

    public void setYear(String s) {
        this.year = s;
    }

    public double getAnnualRecharge() {
        return annualRecharge;
    }

    public void setAnnualRecharge(double v) {
        this.annualRecharge = v;
    }

    public double getGrossExtraction() {
        return grossExtraction;
    }

    public void setGrossExtraction(double v) {
        this.grossExtraction = v;
    }

    public int getStageOfExtraction() {
        return stageOfExtraction;
    }

    public void setStageOfExtraction(int v) {
        this.stageOfExtraction = v;
    }

    public double getAnnualRainfall() {
        return annualRainfall;
    }

    public void setAnnualRainfall(double v) {
        this.annualRainfall = v;
    }
}