package fuzzy.operators;

public class ProductImplication implements ImplicationOperator {
    @Override
    public double imply(double antecedent, double consequent) {
        return antecedent * consequent;
    }

    @Override
    public String getName() {
        return "PRODUCT";
    }
}

