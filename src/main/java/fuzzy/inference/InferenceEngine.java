package fuzzy.inference;

import fuzzy.variable.LinguisticVariable;

import java.util.Map;

public interface InferenceEngine {
    double[] infer(Map<String, LinguisticVariable> inputVariables, 
                   Map<String, Double> crispInputs,
                   LinguisticVariable outputVariable,
                   InferenceContext context);
    String getName();
}

