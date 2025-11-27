package fuzzy.membership;

public class GaussianMF implements MembershipFunction {
    private final double mean;
    private final double stdDev;

    public GaussianMF(double mean, double stdDev) {
        if (stdDev <= 0) {
            throw new IllegalArgumentException("Standard deviation must be positive");
        }
        this.mean = mean;
        this.stdDev = stdDev;
    }

    @Override
    public double evaluate(double x) {
        return Math.exp(-0.5 * Math.pow((x - mean) / stdDev, 2));
    }

    @Override
    public double getSupportMin() {
        return mean - 3 * stdDev;
    }

    @Override
    public double getSupportMax() {
        return mean + 3 * stdDev;
    }

    @Override
    public MembershipFunctionType getType() {
        return MembershipFunctionType.GAUSSIAN;
    }
}

