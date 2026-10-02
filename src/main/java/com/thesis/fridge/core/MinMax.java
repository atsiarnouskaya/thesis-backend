package com.thesis.fridge.core;

import lombok.ToString;

@ToString
public class MinMax {
    private double min;
    private double max;

    public MinMax(double min, double max) {
        this.min = min;
        this.max = max;
    }

    public void update(double value) {
        this.min = Math.min(min, value);
        this.max = Math.max(max, value);
    }

    public double getMin() {
        return min;
    }

    public double getMax() {
        return max;
    }

}