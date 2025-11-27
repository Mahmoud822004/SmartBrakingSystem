package fuzzy.operators;

public class MinImplication implements ImplicationOperator {
    @Override
    public double imply(double antecedent, double consequent) {
        return Math.min(antecedent, consequent);
    }

    @Override
    public String getName() {
        return "MIN";
    }
}

