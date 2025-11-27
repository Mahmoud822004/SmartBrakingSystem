package fuzzy.system;

import fuzzy.defuzzification.CentroidDefuzzification;
import fuzzy.defuzzification.DefuzzificationMethod;
import fuzzy.inference.*;
import fuzzy.operators.*;
import fuzzy.rule.RuleBase;
import fuzzy.variable.LinguisticVariable;

import java.util.HashMap;
import java.util.Map;

public class FuzzySystem {
    private final Map<String, LinguisticVariable> inputVariables;
    private final LinguisticVariable outputVariable;
    private final RuleBase ruleBase;
    private InferenceEngine inferenceEngine;
    private TNorm andOperator;
    private SNorm orOperator;
    private ImplicationOperator implicationOperator;
    private AggregationOperator aggregationOperator;
    private DefuzzificationMethod defuzzificationMethod;
    private InferenceContext inferenceContext;

    public FuzzySystem(LinguisticVariable outputVariable) {
        this.inputVariables = new HashMap<>();
        this.outputVariable = outputVariable;
        this.ruleBase = new RuleBase();
        initializeDefaults();
    }

    private void initializeDefaults() {
        this.andOperator = new MinTNorm();
        this.orOperator = new MaxSNorm();
        this.implicationOperator = new MinImplication();
        this.aggregationOperator = new MaxAggregation();
        this.defuzzificationMethod = new CentroidDefuzzification();
        this.inferenceEngine = new MamdaniInference();
        rebuildInferenceContext();
    }

    public void addInputVariable(LinguisticVariable variable) {
        inputVariables.put(variable.getName(), variable);
    }

    public void setInferenceEngine(InferenceEngine engine) {
        this.inferenceEngine = engine;
    }

    public void setAndOperator(TNorm operator) {
        this.andOperator = operator;
        rebuildInferenceContext();
    }

    public void setOrOperator(SNorm operator) {
        this.orOperator = operator;
        rebuildInferenceContext();
    }

    public void setImplicationOperator(ImplicationOperator operator) {
        this.implicationOperator = operator;
        rebuildInferenceContext();
    }

    public void setAggregationOperator(AggregationOperator operator) {
        this.aggregationOperator = operator;
        rebuildInferenceContext();
    }

    public void setDefuzzificationMethod(DefuzzificationMethod method) {
        this.defuzzificationMethod = method;
        rebuildInferenceContext();
    }

    private void rebuildInferenceContext() {
        this.inferenceContext = new InferenceContext(
            ruleBase, andOperator, orOperator,
            implicationOperator, aggregationOperator, defuzzificationMethod
        );
    }

    public RuleBase getRuleBase() {
        return ruleBase;
    }

    public LinguisticVariable getOutputVariable() {
        return outputVariable;
    }

    public Map<String, LinguisticVariable> getInputVariables() {
        return new HashMap<>(inputVariables);
    }

    public double evaluate(Map<String, Double> crispInputs) {
        Map<String, Double> validatedInputs = validateAndClampInputs(crispInputs);
        double[] inferredMembership = infer(validatedInputs);
        double crispOutput = defuzzify(inferredMembership);

        return outputVariable.clamp(crispOutput);
    }

    public EvaluationResult evaluateWithDetails(Map<String, Double> crispInputs) {
        Map<String, Double> validatedInputs = validateAndClampInputs(crispInputs);
        Map<String, Map<String, Double>> fuzzifiedInputs = fuzzify(validatedInputs);
        double[] inferredMembership = infer(validatedInputs);
        double crispOutput = defuzzify(inferredMembership);

        return new EvaluationResult(validatedInputs, fuzzifiedInputs, inferredMembership, crispOutput);
    }

    private Map<String, Double> validateAndClampInputs(Map<String, Double> inputs) {
        Map<String, Double> validated = new HashMap<>();
        for (Map.Entry<String, LinguisticVariable> entry : inputVariables.entrySet()) {
            String varName = entry.getKey();
            LinguisticVariable variable = entry.getValue();
            Double value = inputs.get(varName);

            if (value == null || Double.isNaN(value) || Double.isInfinite(value)) {
                value = (variable.getMin() + variable.getMax()) / 2.0;
            }

            validated.put(varName, variable.clamp(value));
        }
        return validated;
    }

    private Map<String, Map<String, Double>> fuzzify(Map<String, Double> crispInputs) {
        Map<String, Map<String, Double>> fuzzified = new HashMap<>();
        for (Map.Entry<String, Double> entry : crispInputs.entrySet()) {
            LinguisticVariable variable = inputVariables.get(entry.getKey());
            if (variable != null) {
                fuzzified.put(entry.getKey(), variable.fuzzify(entry.getValue()));
            }
        }
        return fuzzified;
    }

    private double[] infer(Map<String, Double> crispInputs) {
        return inferenceEngine.infer(inputVariables, crispInputs, outputVariable, inferenceContext);
    }

    private double defuzzify(double[] membershipValues) {
        int resolution = membershipValues.length;
        double[] domainValues = new double[resolution];
        double min = outputVariable.getMin();
        double max = outputVariable.getMax();

        if (resolution == 1) {
            return membershipValues[0];
        }

        double step = (max - min) / (resolution - 1);
        for (int i = 0; i < resolution; i++) {
            domainValues[i] = min + i * step;
        }

        return inferenceContext.getDefuzzificationMethod().defuzzify(
            outputVariable, membershipValues, domainValues
        );
    }

    public static class EvaluationResult {
        private final Map<String, Double> validatedInputs;
        private final Map<String, Map<String, Double>> fuzzifiedInputs;
        private final double[] inferredMembership;
        private final double crispOutput;

        public EvaluationResult(Map<String, Double> validatedInputs,
                              Map<String, Map<String, Double>> fuzzifiedInputs,
                              double[] inferredMembership,
                              double crispOutput) {
            this.validatedInputs = validatedInputs;
            this.fuzzifiedInputs = fuzzifiedInputs;
            this.inferredMembership = inferredMembership;
            this.crispOutput = crispOutput;
        }

        public Map<String, Double> getValidatedInputs() {
            return validatedInputs;
        }

        public Map<String, Map<String, Double>> getFuzzifiedInputs() {
            return fuzzifiedInputs;
        }

        public double[] getInferredMembership() {
            return inferredMembership;
        }

        public double getCrispOutput() {
            return crispOutput;
        }
    }
}

