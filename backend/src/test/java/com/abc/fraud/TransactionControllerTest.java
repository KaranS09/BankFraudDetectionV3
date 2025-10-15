package com.abc.fraud;

import com.abc.fraud.controller.TransactionController;
import com.abc.fraud.ml.FraudDetectionModel;
import com.abc.fraud.model.Transaction;
import com.abc.fraud.repository.TransactionRepository;
import com.abc.fraud.service.FraudDetectionService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;

import static org.junit.jupiter.api.Assertions.*;

public class TransactionControllerTest {

    private TransactionController controller;
    private FraudDetectionService fraudDetectionService;
    private TransactionRepository transactionRepository;

    @BeforeEach
    public void setUp() {
        transactionRepository = Mockito.mock(TransactionRepository.class);
        fraudDetectionService = new FraudDetectionService();
        // 🔧 inject the model manually
        fraudDetectionService.setModel(new FraudDetectionModel());
        controller = new TransactionController(transactionRepository, fraudDetectionService);
    }

    @Test
public void testFraudulentTransaction() {
    Transaction tx = new Transaction();
    tx.setAmount(28000);
    tx.setTrustScore(0.25);
    tx.setPreviousFraudCount(8);
    tx.setAccountAgeDays(150);
    tx.setNumRecentTx(25);
    tx.setAvgTxAmount(12000);
    tx.setCountryMatch(0);
    tx.setDeviceTrustScore(0.3);
    tx.setTimeOfDay(1);

    Transaction result = controller.addTransaction(tx);
    assertNotNull(result, "Transaction response should not be null");
    System.out.println("Predicted Fraudulent: " + result.isFlagged());
}

}
