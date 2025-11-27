package fuzzy.defuzzification;

import fuzzy.variable.LinguisticVariable;

public class MeanOfMaximumDefuzzification implements DefuzzificationMethod {
    @Override
    public double defuzzify(LinguisticVariable outputVariable, double[] membershipValues, double[] domainValues) {
        double maxMembership = 0.0;
        for (double value : membershipValues) {
            if (value > maxMembership) {
                maxMembership = value;
            }
        }

        if (maxMembership == 0.0) {
            return (outputVariable.getMin() + outputVariable.getMax()) / 2.0;
        }

        double sum = 0.0;
        int count = 0;

        for (int i = 0; i < membershipValues.length; i++) {
            if (Math.abs(membershipValues[i] - maxMembership) < 1e-10) {
                sum += domainValues[i];
                count++;
            }
        }

        return count > 0 ? sum / count : (outputVariable.getMin() + outputVariable.getMax()) / 2.0;
    }

    @Override
    public String getName() {
        return "MEAN_OF_MAXIMUM";
    }
}

