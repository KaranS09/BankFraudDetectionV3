package com.abc.fraud.service;

import com.abc.fraud.ml.FraudDetectionModel;
import com.abc.fraud.model.Transaction;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.HashMap;
import java.util.Map;

@Service
public class FraudDetectionService {

    @Autowired
    private FraudDetectionModel model;

    public boolean isFraudulent(Transaction tx) {
        Map<String, Double> features = new HashMap<>();
        features.put("amount", tx.getAmount());
        features.put("trust_score", tx.getTrustScore());
        features.put("previous_fraud_count", tx.getPreviousFraudCount());
        features.put("account_age_days", tx.getAccountAgeDays());
        features.put("num_recent_tx", tx.getNumRecentTx());
        features.put("avg_tx_amount", tx.getAvgTxAmount());
        features.put("country_match", tx.getCountryMatch());
        features.put("device_trust_score", tx.getDeviceTrustScore());
        features.put("time_of_day", tx.getTimeOfDay());

        double prediction = model.predict(features);
        return prediction == 1.0;
    }

    public void setModel(FraudDetectionModel model) {
    this.model = model;
}

}

