package fuzzy.membership;

public class TriangularMF implements MembershipFunction {
    private final double a;
    private final double b;
    private final double c;

    public TriangularMF(double a, double b, double c) {
        if (a > b || b > c) {
            throw new IllegalArgumentException("Triangular MF parameters must satisfy: a <= b <= c");
        }
        this.a = a;
        this.b = b;
        this.c = c;
    }

    @Override
    public double evaluate(double x) {
        if (x <= a || x >= c) {
            return 0.0;
        }
        if (x == b) {
            return 1.0;
        }
        if (x < b) {
            return (x - a) / (b - a);
        }
        return (c - x) / (c - b);
    }

    @Override
    public double getSupportMin() {
        return a;
    }

    @Override
    public double getSupportMax() {
        return c;
    }

    @Override
    public MembershipFunctionType getType() {
        return MembershipFunctionType.TRIANGULAR;
    }
}

