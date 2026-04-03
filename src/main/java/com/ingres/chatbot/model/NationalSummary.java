package com.ingres.chatbot.model;

public class NationalSummary {
    private String year;
    private double annualRecharge, grossExtraction, netAvailability;
    private int totalAssessmentUnits, safeUnits, semiCriticalUnits,
            criticalUnits, overExploitedUnits, salineUnits;

    public String getYear() {
        return year;
    }

    public void setYear(String y) {
        this.year = y;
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

    public double getNetAvailability() {
        return netAvailability;
    }

    public void setNetAvailability(double v) {
        this.netAvailability = v;
    }

    public int getTotalAssessmentUnits() {
        return totalAssessmentUnits;
    }

    public void setTotalAssessmentUnits(int v) {
        this.totalAssessmentUnits = v;
    }

    public int getSafeUnits() {
        return safeUnits;
    }

    public void setSafeUnits(int v) {
        this.safeUnits = v;
    }

    public int getSemiCriticalUnits() {
        return semiCriticalUnits;
    }

    public void setSemiCriticalUnits(int v) {
        this.semiCriticalUnits = v;
    }

    public int getCriticalUnits() {
        return criticalUnits;
    }

    public void setCriticalUnits(int v) {
        this.criticalUnits = v;
    }

    public int getOverExploitedUnits() {
        return overExploitedUnits;
    }

    public void setOverExploitedUnits(int v) {
        this.overExploitedUnits = v;
    }

    public int getSalineUnits() {
        return salineUnits;
    }

    public void setSalineUnits(int v) {
        this.salineUnits = v;
    }
}