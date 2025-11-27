package fuzzy.operators;

public class MaxAggregation implements AggregationOperator {
    @Override
    public double aggregate(double a, double b) {
        return Math.max(a, b);
    }

    @Override
    public String getName() {
        return "MAX";
    }
}

