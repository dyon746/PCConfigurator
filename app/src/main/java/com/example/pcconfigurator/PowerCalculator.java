package com.example.pcconfigurator;

public final class PowerCalculator {
    public static final int OTHER_WATTS = 75;
    private static final int[] RATINGS = {450, 500, 550, 600, 650, 700, 750, 850, 1000, 1200, 1500, 1600};

    private PowerCalculator() {}

    public static int load(int cpu, int gpu) {
        if (cpu <= 0 || gpu <= 0) throw new IllegalArgumentException("Мощность должна быть положительной");
        return cpu + gpu + OTHER_WATTS;
    }

    public static int recommend(int cpu, int gpu, int gpuMinimum) {
        if (gpuMinimum <= 0) throw new IllegalArgumentException("Минимум БП должен быть положительным");
        int required = Math.max((int) Math.ceil(load(cpu, gpu) * 1.25), gpuMinimum);
        for (int rating : RATINGS) {
            if (rating >= required) return rating;
        }
        throw new IllegalArgumentException("Мощность вне диапазона каталога");
    }
}
