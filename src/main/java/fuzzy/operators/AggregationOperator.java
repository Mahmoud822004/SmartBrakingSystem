package fuzzy.operators;

public interface AggregationOperator {
    double aggregate(double a, double b);
    String getName();
}

