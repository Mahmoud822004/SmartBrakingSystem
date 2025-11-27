package fuzzy.membership;

public interface MembershipFunction {
    double evaluate(double x);
    double getSupportMin();
    double getSupportMax();
    MembershipFunctionType getType();
}

