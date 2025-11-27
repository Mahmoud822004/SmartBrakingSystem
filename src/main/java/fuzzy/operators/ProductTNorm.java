package fuzzy.operators;

public class ProductTNorm implements TNorm {
    @Override
    public double and(double a, double b) {
        return a * b;
    }

    @Override
    public String getName() {
        return "PRODUCT";
    }
}

