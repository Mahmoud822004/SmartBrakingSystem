package fuzzy.operators;

public class MinTNorm implements TNorm {
    @Override
    public double and(double a, double b) {
        return Math.min(a, b);
    }

    @Override
    public String getName() {
        return "MIN";
    }
}

