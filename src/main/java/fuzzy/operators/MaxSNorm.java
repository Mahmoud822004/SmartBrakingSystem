package fuzzy.operators;

public class MaxSNorm implements SNorm {
    @Override
    public double or(double a, double b) {
        return Math.max(a, b);
    }

    @Override
    public String getName() {
        return "MAX";
    }
}

