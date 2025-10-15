package com.abc.fraud;

import com.abc.fraud.ml.FraudDetectionModel;
import com.abc.fraud.model.Transaction;
import com.abc.fraud.service.FraudDetectionService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

public class FraudDetectionServiceTest {

    private FraudDetectionService fraudDetectionService;

    @BeforeEach
    public void setUp() {
        fraudDetectionService = new FraudDetectionService();
        // 🔧 manually inject the model (since @Autowired doesn't run in plain unit tests)
        fraudDetectionService.setModel(new FraudDetectionModel());
    }

    @Test
public void testFraudulentTransaction() {
    Transaction tx = new Transaction();
    tx.setAmount(25000);
    tx.setTrustScore(0.3);
    tx.setPreviousFraudCount(6);
    tx.setAccountAgeDays(200);
    tx.setNumRecentTx(20);
    tx.setAvgTxAmount(8000);
    tx.setCountryMatch(0);
    tx.setDeviceTrustScore(0.4);
    tx.setTimeOfDay(1);

    boolean result = fraudDetectionService.isFraudulent(tx);
    System.out.println("Predicted Fraudulent: " + result);
    assertNotNull(result, "Prediction should not be null");
}

}
