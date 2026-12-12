package com.thesis.fridge.algorithms.LogisticRegression;

import com.thesis.fridge.shoppingList.dto.IngredientRowForRegression;
import lombok.Getter;

import java.util.ArrayList;
import java.util.List;

public class LogisticRegressionModel {
    @Getter
    private double[] weights;
    @Getter
    private double bias;
    private final double learningRate;

    @Getter
    private List<Double> costHistory;
    private final int iterations;

    public LogisticRegressionModel(double learningRate) {
        this.learningRate = learningRate;
        this.iterations = 1000;
        this.bias = 0.0;
        this.weights = new double[]{0.30, 0.30, 0.15, 0.25};
        this.costHistory = new ArrayList<>();
    }

    public LogisticRegressionModel(double learningRate, double[] weights, double bias) {
        this.learningRate = learningRate;
        this.iterations = 1000;
        this.bias = bias;
        this.weights = weights;
        this.costHistory = new ArrayList<>();
    }

    //tu obliczamy pr-swto
    public double predictOne(double[] features) {
        //liniowa + wyraz wolny
        double x = bias;
        for (int i = 0; i < weights.length; i++) {
            x += weights[i] * features[i];
        }
        //sigmoidalna
        return sigmoid(x);
    }

    private double sigmoid(double x) {
        return 1.0 / (1.0 + Math.exp(-x));
    }

    public void updateWeights(List<IngredientRowForRegression> productRowForRegressionList) {
        for (int k = 0; k < iterations; k++) {
            this.bias = this.bias - this.learningRate * biasGradient(productRowForRegressionList);

            double[] weightsGradient = weightGradient(productRowForRegressionList);
            for (int i = 0; i < weightsGradient.length; i++) {
                this.weights[i] -= learningRate * weightsGradient[i];
            }
            crossEntropyLoss(productRowForRegressionList);
        }
    }

    private void crossEntropyLoss(List<IngredientRowForRegression> productRowForRegressionList) {
        double cumulativeCost = 0.0;
        int m = productRowForRegressionList.size();

        for (int i = 0; i < m; i++) {
            IngredientRowForRegression row = productRowForRegressionList.get(i);
            cumulativeCost += crossEntropyLossForOne(row.getLabel(), row.getFeatures());
        }

        costHistory.add(-(cumulativeCost / m));
    }

    private double crossEntropyLossForOne(double label, double[] features) {
        double prediction = predictOne(features);

        return label * Math.log(prediction)
                + (1 - label) * Math.log(1 - prediction);
    }

    private double biasGradient(List<IngredientRowForRegression> productRowForRegressionList) {
        int m = productRowForRegressionList.size();
        double cumulativeBias = 0.0;

        for (int i = 0; i < m; i++) {
            IngredientRowForRegression row = productRowForRegressionList.get(i);
            double biasForOne = predictOne(row.getFeatures()) - row.getLabel();
            cumulativeBias += biasForOne;
        }
        return (cumulativeBias / m);
    }

    private double[] weightGradient(List<IngredientRowForRegression> productRowForRegressionList) {
        int m = productRowForRegressionList.size();
        double[] cumulativeWeight = new double[] {0.0, 0.0, 0.0, 0.0};

        for (int i = 0; i < m; i++) {
            IngredientRowForRegression row = productRowForRegressionList.get(i);
            double error = predictOne(row.getFeatures()) - row.getLabel();
            for (int j = 0; j < cumulativeWeight.length; j++) {
                cumulativeWeight[j] += error * row.getFeatures()[j] / m;
            }
        }
        return cumulativeWeight;
    }

}
