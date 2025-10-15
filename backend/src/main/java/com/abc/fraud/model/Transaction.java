package com.abc.fraud.model;

import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

@Document(collection = "transactions")
public class Transaction {
    @Id
    private String id;

    private double amount;
    private double trustScore;
    private double previousFraudCount;
    private double accountAgeDays;
    private double numRecentTx;
    private double avgTxAmount;
    private double countryMatch;
    private double deviceTrustScore;
    private double timeOfDay;
    private boolean flagged;

    // Getters and setters
    public double getAmount() { return amount; }
    public void setAmount(double amount) { this.amount = amount; }

    public double getTrustScore() { return trustScore; }
    public void setTrustScore(double trustScore) { this.trustScore = trustScore; }

    public double getPreviousFraudCount() { return previousFraudCount; }
    public void setPreviousFraudCount(double previousFraudCount) { this.previousFraudCount = previousFraudCount; }

    public double getAccountAgeDays() { return accountAgeDays; }
    public void setAccountAgeDays(double accountAgeDays) { this.accountAgeDays = accountAgeDays; }

    public double getNumRecentTx() { return numRecentTx; }
    public void setNumRecentTx(double numRecentTx) { this.numRecentTx = numRecentTx; }

    public double getAvgTxAmount() { return avgTxAmount; }
    public void setAvgTxAmount(double avgTxAmount) { this.avgTxAmount = avgTxAmount; }

    public double getCountryMatch() { return countryMatch; }
    public void setCountryMatch(double countryMatch) { this.countryMatch = countryMatch; }

    public double getDeviceTrustScore() { return deviceTrustScore; }
    public void setDeviceTrustScore(double deviceTrustScore) { this.deviceTrustScore = deviceTrustScore; }

    public double getTimeOfDay() { return timeOfDay; }
    public void setTimeOfDay(double timeOfDay) { this.timeOfDay = timeOfDay; }

    public boolean isFlagged() { return flagged; }
    public void setFlagged(boolean flagged) { this.flagged = flagged; }
}

