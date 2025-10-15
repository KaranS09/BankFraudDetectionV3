package com.abc.fraud.ml;

import weka.classifiers.Classifier;
import weka.classifiers.Evaluation;
import weka.classifiers.trees.J48;
import weka.core.Attribute;
import weka.core.DenseInstance;
import weka.core.Instances;
import weka.core.converters.CSVLoader;
import weka.core.SerializationHelper;
import org.springframework.stereotype.Component;
import weka.filters.unsupervised.attribute.NumericToNominal;
import weka.filters.Filter;

import java.io.File;
import java.util.ArrayList;
import java.util.Enumeration;
import java.util.List;
import java.util.Map;
import java.util.Random;

@Component
public class FraudDetectionModel {

    private Classifier model;
    private Instances datasetTemplate;
    private static final String MODEL_PATH = "src/main/resources/ml/fraud_detection.model";

    public FraudDetectionModel() {
        try {
            File csvFile = new File("src/main/resources/ml/training-data.csv");
            Instances data;

            if (csvFile.exists()) {
                CSVLoader loader = new CSVLoader();
                loader.setSource(csvFile);
                data = loader.getDataSet();
                // ✅ Ensure the class attribute is nominal
if (data.attribute(data.numAttributes() - 1).isNumeric()) {
    weka.filters.unsupervised.attribute.NumericToNominal convert = 
        new weka.filters.unsupervised.attribute.NumericToNominal();
    convert.setAttributeIndices("" + (data.numAttributes())); // last attribute
    convert.setInputFormat(data);
    data = weka.filters.Filter.useFilter(data, convert);
}

                data.setClassIndex(data.numAttributes() - 1);
                System.out.println("✅ Loaded dataset from training-data.csv");
            } else {
                data = createMockDataset();
                System.out.println("⚠️ training-data.csv not found, using small synthetic dataset.");
            }

            // ✅ Use J48 decision tree for deterministic, explainable predictions
            model = new J48();
            model.buildClassifier(data);

            // ✅ Evaluate model using 10-fold cross-validation
            Evaluation eval = new Evaluation(data);
            eval.crossValidateModel(model, data, 10, new Random(1));

            System.out.println("📊 Model Evaluation (10-fold CV):");
            System.out.printf("   Accuracy: %.2f%%%n", eval.pctCorrect());
            System.out.printf("   Precision (Fraud): %.2f%n", eval.precision(1));
            System.out.printf("   Recall (Fraud): %.2f%n", eval.recall(1));
            System.out.printf("   F1-Score (Fraud): %.2f%n", eval.fMeasure(1));
            System.out.println(eval.toMatrixString("   Confusion Matrix:"));

            // ✅ Save trained model
            SerializationHelper.write(MODEL_PATH, model);
            System.out.println("✅ Model trained and saved to " + MODEL_PATH);

            // ✅ Build dataset template for future predictions
            ArrayList<Attribute> attributes = new ArrayList<>();
            Enumeration<Attribute> enumAttrs = data.enumerateAttributes();
            while (enumAttrs.hasMoreElements()) {
                attributes.add(enumAttrs.nextElement());
            }

            List<String> classValues = new ArrayList<>();
            classValues.add("0");
            classValues.add("1");
            attributes.add(new Attribute("flagged", classValues));

            datasetTemplate = new Instances("FraudDetection", attributes, 0);
            datasetTemplate.setClassIndex(datasetTemplate.numAttributes() - 1);

        } catch (Exception e) {
            e.printStackTrace();
            throw new RuntimeException("❌ Failed to load or train model");
        }
    }

    /**
     * Creates a small mock dataset (used when CSV is missing, e.g. during tests)
     */
    private Instances createMockDataset() {
        ArrayList<Attribute> attrs = new ArrayList<>();
        attrs.add(new Attribute("amount"));
        attrs.add(new Attribute("trust_score"));
        attrs.add(new Attribute("previous_fraud_count"));
        attrs.add(new Attribute("account_age_days"));
        attrs.add(new Attribute("num_recent_tx"));
        attrs.add(new Attribute("avg_tx_amount"));
        attrs.add(new Attribute("country_match"));
        attrs.add(new Attribute("device_trust_score"));
        attrs.add(new Attribute("time_of_day"));

        List<String> classVals = new ArrayList<>();
        classVals.add("0");
        classVals.add("1");
        attrs.add(new Attribute("flagged", classVals));

        Instances data = new Instances("MockData", attrs, 0);
        data.setClassIndex(data.numAttributes() - 1);

        // ✅ Legitimate transactions (flagged = 0)
        double[][] legit = {
                {500, 0.9, 0, 2500, 5, 600, 1, 0.9, 0, 0},
                {1200, 0.85, 0, 1800, 10, 1000, 1, 0.8, 1, 0},
                {8000, 0.75, 1, 1600, 12, 4000, 1, 0.6, 0, 0}
        };

        // ✅ Fraudulent transactions (flagged = 1)
        double[][] fraud = {
                {25000, 0.3, 6, 200, 20, 8000, 0, 0.4, 1, 1},
                {28000, 0.25, 8, 150, 25, 12000, 0, 0.3, 1, 1},
                {15000, 0.4, 3, 400, 15, 5000, 0, 0.5, 1, 1}
        };

        for (double[] row : legit)
            data.add(new DenseInstance(1.0, row));
        for (double[] row : fraud)
            data.add(new DenseInstance(1.0, row));

        System.out.println("✅ Created small mock dataset (" + data.numInstances() + " instances).");
        return data;
    }

    /**
     * Predicts whether a transaction is fraudulent
     */
    public double predict(Map<String, Double> features) {
        try {
            double[] values = new double[datasetTemplate.numAttributes()];
            values[0] = features.get("amount");
            values[1] = features.get("trust_score");
            values[2] = features.get("previous_fraud_count");
            values[3] = features.get("account_age_days");
            values[4] = features.get("num_recent_tx");
            values[5] = features.get("avg_tx_amount");
            values[6] = features.get("country_match");
            values[7] = features.get("device_trust_score");
            values[8] = features.get("time_of_day");
            values[9] = Double.NaN; // class placeholder

            datasetTemplate.clear();
            datasetTemplate.add(new DenseInstance(1.0, values));

            double prediction = model.classifyInstance(datasetTemplate.instance(0));
            return prediction; // 0 = legit, 1 = fraud
        } catch (Exception e) {
            e.printStackTrace();
            return -1;
        }
    }
}
