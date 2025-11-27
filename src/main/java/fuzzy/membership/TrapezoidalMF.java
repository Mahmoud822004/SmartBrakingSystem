package fuzzy.membership;

public class TrapezoidalMF implements MembershipFunction {
    private final double a;
    private final double b;
    private final double c;
    private final double d;

    public TrapezoidalMF(double a, double b, double c, double d) {
        if (a > b || b > c || c > d) {
            throw new IllegalArgumentException("Trapezoidal MF parameters must satisfy: a <= b <= c <= d");
        }
        this.a = a;
        this.b = b;
        this.c = c;
        this.d = d;
    }

    @Override
    public double evaluate(double x) {
        if (x <= a || x >= d) {
            return 0.0;
        }
        if (x >= b && x <= c) {
            return 1.0;
        }
        if (x < b) {
            return (x - a) / (b - a);
        }
        return (d - x) / (d - c);
    }

    @Override
    public double getSupportMin() {
        return a;
    }

    @Override
    public double getSupportMax() {
        return d;
    }

    @Override
    public MembershipFunctionType getType() {
        return MembershipFunctionType.TRAPEZOIDAL;
    }
}

