import javax.swing.*;
import java.awt.*;
import java.io.OutputStreamWriter;
import java.net.HttpURLConnection;
import java.net.URL;

public class FraudDetectionGUI extends JFrame {
    private JTextField accountField, amountField, typeField, deviceField, locationField, timeField;
    private JTextArea resultArea;

    public FraudDetectionGUI() {
        setTitle("Bank Fraud Detection System");
        setSize(500, 400);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);

        accountField = new JTextField(15);
        amountField = new JTextField(15);
        typeField = new JTextField(15);
        deviceField = new JTextField(15);
        locationField = new JTextField(15);
        timeField = new JTextField(15);
        resultArea = new JTextArea();

        JButton submit = new JButton("Submit Transaction");
        submit.addActionListener(e -> submitTransaction());

        JPanel panel = new JPanel(new GridLayout(7, 2));
        panel.add(new JLabel("Account ID:")); panel.add(accountField);
        panel.add(new JLabel("Amount:")); panel.add(amountField);
        panel.add(new JLabel("Transaction Type (ONLINE/POS/ATM):")); panel.add(typeField);
        panel.add(new JLabel("Device ID:")); panel.add(deviceField);
        panel.add(new JLabel("Location:")); panel.add(locationField);
        panel.add(new JLabel("Timestamp (epoch):")); panel.add(timeField);
        panel.add(submit);

        add(panel, BorderLayout.NORTH);
        add(new JScrollPane(resultArea), BorderLayout.CENTER);
    }

    private void submitTransaction() {
        try {
            URL url = new URL("http://localhost:8080/api/transactions");
            HttpURLConnection conn = (HttpURLConnection) url.openConnection();
            conn.setRequestMethod("POST");
            conn.setRequestProperty("Content-Type", "application/json");
            conn.setDoOutput(true);

            String json = String.format(
                    "{\"accountId\":\"%s\",\"amount\":%s,\"transactionType\":\"%s\",\"deviceId\":\"%s\",\"location\":\"%s\",\"timestamp\":%s}",
                    accountField.getText(), amountField.getText(), typeField.getText(),
                    deviceField.getText(), locationField.getText(), timeField.getText()
            );

            try (OutputStreamWriter writer = new OutputStreamWriter(conn.getOutputStream())) {
                writer.write(json);
            }

            int responseCode = conn.getResponseCode();
            resultArea.append("Transaction submitted. Response: " + responseCode + "\n");
        } catch (Exception ex) {
            resultArea.append("Error: " + ex.getMessage() + "\n");
        }
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new FraudDetectionGUI().setVisible(true));
    }
}

