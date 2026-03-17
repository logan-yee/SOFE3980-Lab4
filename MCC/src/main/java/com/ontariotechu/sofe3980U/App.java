package com.ontariotechu.sofe3980U;

import java.io.FileReader;
import java.util.List;
import com.opencsv.*;

/**
 * Evaluate Multiclass Classification
 */
public class App
{
    public static void main(String[] args)
    {
        String filePath = "model.csv";
        List<String[]> allData;
        try {
            FileReader filereader = new FileReader(filePath);
            CSVReader csvReader = new CSVReaderBuilder(filereader).withSkipLines(1).build();
            allData = csvReader.readAll();
        } catch (Exception e) {
            System.out.println("Error reading the CSV file");
            return;
        }

        int n = allData.size();
        int numClasses = 5;
        float ce = 0;
        // confusion[predicted][true], both 0-indexed (class i = index i-1)
        int[][] confusion = new int[numClasses][numClasses];
        float eps = 1e-15f;

        for (String[] row : allData) {
            int y_true = Integer.parseInt(row[0]);  // 1-indexed

            float[] probs = new float[numClasses];
            for (int i = 0; i < numClasses; i++) {
                probs[i] = Float.parseFloat(row[i + 1]);
            }

            // CE: use probability of the true class
            float p = Math.max(eps, probs[y_true - 1]);
            ce -= (float) Math.log(p);

            // Predicted class = index of highest probability (1-indexed)
            int y_pred = 0;
            for (int i = 1; i < numClasses; i++) {
                if (probs[i] > probs[y_pred]) y_pred = i;
            }
            y_pred += 1;  // convert to 1-indexed

            confusion[y_pred - 1][y_true - 1]++;
        }

        ce /= n;

        // Print CE
        System.out.println("CE =" + ce);

        // Print confusion matrix
        System.out.println("Confusion matrix");
        System.out.print("\t\t");
        for (int j = 1; j <= numClasses; j++) {
            System.out.print("y=" + j + "\t");
        }
        System.out.println();
        for (int i = 0; i < numClasses; i++) {
            System.out.print("\ty^=" + (i + 1) + "\t");
            for (int j = 0; j < numClasses; j++) {
                System.out.print(confusion[i][j] + "\t");
            }
            System.out.println();
        }
    }
}