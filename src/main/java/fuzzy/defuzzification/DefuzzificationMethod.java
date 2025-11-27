package fuzzy.defuzzification;

import fuzzy.variable.LinguisticVariable;

public interface DefuzzificationMethod {
    double defuzzify(LinguisticVariable outputVariable, double[] membershipValues, double[] domainValues);
    String getName();
}

