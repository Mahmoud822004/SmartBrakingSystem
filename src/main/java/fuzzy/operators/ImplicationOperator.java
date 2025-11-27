package fuzzy.operators;

public interface ImplicationOperator {
    double imply(double antecedent, double consequent);
    String getName();
}

