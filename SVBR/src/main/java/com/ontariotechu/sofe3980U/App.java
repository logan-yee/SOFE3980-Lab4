package com.ontariotechu.sofe3980U;

import java.io.FileReader;
import java.util.List;
import com.opencsv.*;

/**
 * Evaluate Single Variable Binary Regression
 */
public class App
{
    static float[] evaluateModel(String filePath) {
        List<String[]> allData;
        try {
            FileReader filereader = new FileReader(filePath);
            CSVReader csvReader = new CSVReaderBuilder(filereader).withSkipLines(1).build();
            allData = csvReader.readAll();
        } catch (Exception e) {
            System.out.println("Error reading the CSV file: " + filePath);
            return null;
        }

        int n = allData.size();
        float bce = 0;
        int TP = 0, FP = 0, TN = 0, FN = 0;

        // For ROC curve: threshold from 0/100 to 100/100
        float[] tpr = new float[101];
        float[] fpr = new float[101];
        int nPositive = 0, nNegative = 0;

        // Count positives/negatives and compute BCE + confusion matrix (threshold=0.5)
        for (String[] row : allData) {
            int   y_true      = Integer.parseInt(row[0]);
            float y_predicted = Float.parseFloat(row[1]);

            // BCE
            float eps = 1e-15f;
            float p = Math.max(eps, Math.min(1 - eps, y_predicted));
            if (y_true == 1) {
                bce -= (float) Math.log(p);
            } else {
                bce -= (float) Math.log(1 - p);
            }

            // Confusion matrix at threshold 0.5
            int y_bin = (y_predicted >= 0.5f) ? 1 : 0;
            if (y_true == 1 && y_bin == 1) TP++;
            else if (y_true == 0 && y_bin == 1) FP++;
            else if (y_true == 0 && y_bin == 0) TN++;
            else FN++;

            if (y_true == 1) nPositive++;
            else             nNegative++;
        }
        bce /= n;

        float accuracy  = (float)(TP + TN) / n;
        float precision = (float) TP / (TP + FP);
        float recall    = (float) TP / (TP + FN);
        float f1        = 2 * precision * recall / (precision + recall);

        // ROC curve
        for (int t = 0; t <= 100; t++) {
            float th = t / 100.0f;
            int tp = 0, fp = 0;
            for (String[] row : allData) {
                int   y_true      = Integer.parseInt(row[0]);
                float y_predicted = Float.parseFloat(row[1]);
                if (y_true == 1 && y_predicted >= th) tp++;
                if (y_true == 0 && y_predicted >= th) fp++;
            }
            tpr[t] = (float) tp / nPositive;
            fpr[t] = (float) fp / nNegative;
        }

        // AUC-ROC via trapezoidal rule
        float auc = 0;
        for (int i = 1; i <= 100; i++) {
            auc += (tpr[i - 1] + tpr[i]) * Math.abs(fpr[i - 1] - fpr[i]) / 2.0f;
        }

        // Print results
        System.out.println("\tBCE =" + bce);
        System.out.println("\tConfusion matrix");
        System.out.println("\t\t\t\ty=1      y=0");
        System.out.println("\t\ty^=1\t" + TP + "\t" + FP);
        System.out.println("\t\ty^=0\t" + FN + "\t" + TN);
        System.out.println("\tAccuracy ="  + accuracy);
        System.out.println("\tPrecision =" + precision);
        System.out.println("\tRecall ="    + recall);
        System.out.println("\tf1 score ="  + f1);
        System.out.println("\tauc roc ="   + auc);

        // Return metrics where higher is better (negate BCE so max = best)
        return new float[]{-bce, accuracy, precision, recall, f1, auc};
    }

    public static void main(String[] args)
    {
        String[] modelFiles = {"model_1.csv", "model_2.csv", "model_3.csv"};
        float[][] results = new float[3][];

        for (int i = 0; i < modelFiles.length; i++) {
            System.out.println("for " + modelFiles[i]);
            results[i] = evaluateModel(modelFiles[i]);
            if (results[i] == null) return;
        }

        // Best = highest value (BCE is negated above, so max = lowest BCE)
        int bestBCE = 0, bestAcc = 0, bestPrec = 0, bestRec = 0, bestF1 = 0, bestAUC = 0;
        for (int i = 1; i < 3; i++) {
            if (results[i][0] > results[bestBCE][0])  bestBCE  = i;
            if (results[i][1] > results[bestAcc][1])  bestAcc  = i;
            if (results[i][2] > results[bestPrec][2]) bestPrec = i;
            if (results[i][3] > results[bestRec][3])  bestRec  = i;
            if (results[i][4] > results[bestF1][4])   bestF1   = i;
            if (results[i][5] > results[bestAUC][5])  bestAUC  = i;
        }

        System.out.println("According to BCE, The best model is "      + modelFiles[bestBCE]);
        System.out.println("According to Accuracy, The best model is " + modelFiles[bestAcc]);
        System.out.println("According to Precision, The best model is "+ modelFiles[bestPrec]);
        System.out.println("According to Recall, The best model is "   + modelFiles[bestRec]);
        System.out.println("According to F1 score, The best model is " + modelFiles[bestF1]);
        System.out.println("According to AUC ROC, The best model is "  + modelFiles[bestAUC]);
    }
}