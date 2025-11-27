package fuzzy.defuzzification;

import fuzzy.variable.LinguisticVariable;

public class CentroidDefuzzification implements DefuzzificationMethod {
    @Override
    public double defuzzify(LinguisticVariable outputVariable, double[] membershipValues, double[] domainValues) {
        double numerator = 0.0;
        double denominator = 0.0;

        for (int i = 0; i < domainValues.length; i++) {
            numerator += domainValues[i] * membershipValues[i];
            denominator += membershipValues[i];
        }

        if (denominator == 0.0) {
            return (outputVariable.getMin() + outputVariable.getMax()) / 2.0;
        }

        return numerator / denominator;
    }

    @Override
    public String getName() {
        return "CENTROID";
    }
}

