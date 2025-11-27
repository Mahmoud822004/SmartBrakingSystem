package fuzzy.operators;

public class SumSNorm implements SNorm {
    @Override
    public double or(double a, double b) {
        double result = a + b - a * b;
        return Math.min(1.0, result);
    }

    @Override
    public String getName() {
        return "SUM";
    }
}

