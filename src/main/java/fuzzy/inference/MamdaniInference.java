package fuzzy.inference;

import fuzzy.operators.*;
import fuzzy.rule.FuzzyRule;
import fuzzy.variable.FuzzySet;
import fuzzy.variable.LinguisticVariable;

import java.util.List;
import java.util.Map;

public class MamdaniInference implements InferenceEngine {
    @Override
    public double[] infer(Map<String, LinguisticVariable> inputVariables,
                         Map<String, Double> crispInputs,
                         LinguisticVariable outputVariable,
                         InferenceContext context) {
        
        int resolution = 100;
        double[] domainValues = generateDomain(outputVariable, resolution);
        double[] aggregatedMembership = new double[resolution];
        
        for (int i = 0; i < resolution; i++) {
            aggregatedMembership[i] = 0.0;
        }

        List<FuzzyRule> enabledRules = context.getRuleBase().getEnabledRules();
        TNorm andOp = context.getAndOperator();
        ImplicationOperator implOp = context.getImplicationOperator();
        AggregationOperator aggOp = context.getAggregationOperator();

        for (FuzzyRule rule : enabledRules) {
            double ruleStrength = evaluateRuleAntecedent(rule, inputVariables, crispInputs, andOp);
            ruleStrength *= rule.getWeight();

            if (ruleStrength > 0) {
                FuzzyRule.RuleConclusion conclusion = rule.getConclusion(outputVariable.getName());
                if (conclusion == null) {
                    FuzzyRule.RuleConclusion firstConclusion = rule.getConclusion();
                    if (firstConclusion != null && firstConclusion.getVariableName().equals(outputVariable.getName())) {
                        conclusion = firstConclusion;
                    }
                }
                if (conclusion != null) {
                    FuzzySet outputFuzzySet = outputVariable.getFuzzySet(conclusion.getFuzzySetName());
                    if (outputFuzzySet != null) {
                        for (int i = 0; i < resolution; i++) {
                            double consequentMembership = outputFuzzySet.getMembershipDegree(domainValues[i]);
                            double impliedMembership = implOp.imply(ruleStrength, consequentMembership);
                            aggregatedMembership[i] = aggOp.aggregate(aggregatedMembership[i], impliedMembership);
                        }
                    }
                }
            }
        }

        return aggregatedMembership;
    }

    private double evaluateRuleAntecedent(FuzzyRule rule, Map<String, LinguisticVariable> inputVariables,
                                         Map<String, Double> crispInputs, TNorm andOp) {
        double strength = 1.0;

        for (FuzzyRule.RuleCondition condition : rule.getConditions()) {
            LinguisticVariable variable = inputVariables.get(condition.getVariableName());
            if (variable == null) {
                return 0.0;
            }

            Double crispValue = crispInputs.get(condition.getVariableName());
            if (crispValue == null) {
                crispValue = (variable.getMin() + variable.getMax()) / 2.0;
            }

            Map<String, Double> fuzzified = variable.fuzzify(crispValue);
            Double membership = fuzzified.get(condition.getFuzzySetName());
            if (membership == null) {
                membership = 0.0;
            }

            strength = andOp.and(strength, membership);
        }

        return strength;
    }

    private double[] generateDomain(LinguisticVariable variable, int resolution) {
        double[] domain = new double[resolution];
        double min = variable.getMin();
        double max = variable.getMax();
        double step = (max - min) / (resolution - 1);

        for (int i = 0; i < resolution; i++) {
            domain[i] = min + i * step;
        }

        return domain;
    }

    @Override
    public String getName() {
        return "MAMDANI";
    }
}

