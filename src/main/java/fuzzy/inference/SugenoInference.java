package fuzzy.inference;

import fuzzy.operators.*;
import fuzzy.rule.FuzzyRule;
import fuzzy.variable.LinguisticVariable;

import java.util.List;
import java.util.Map;

public class SugenoInference implements InferenceEngine {
    @Override
    public double[] infer(Map<String, LinguisticVariable> inputVariables,
                         Map<String, Double> crispInputs,
                         LinguisticVariable outputVariable,
                         InferenceContext context) {
        
        int resolution = 1;
        double[] domainValues = new double[]{0.0};
        double[] aggregatedMembership = new double[resolution];
        
        List<FuzzyRule> enabledRules = context.getRuleBase().getEnabledRules();
        TNorm andOp = context.getAndOperator();
        
        double weightedSum = 0.0;
        double weightSum = 0.0;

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
                    double outputValue;

                    if (conclusion.isSugenoZeroOrder()) {
                        outputValue = conclusion.getConstant();
                    } else {
                        outputValue = getFuzzySetCenter(outputVariable, conclusion.getFuzzySetName());
                    }

                    weightedSum += ruleStrength * outputValue;
                    weightSum += ruleStrength;
                }
            }
        }

        if (weightSum == 0.0) {
            aggregatedMembership[0] = (outputVariable.getMin() + outputVariable.getMax()) / 2.0;
        } else {
            aggregatedMembership[0] = weightedSum / weightSum;
        }

        domainValues[0] = aggregatedMembership[0];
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

    private double getFuzzySetCenter(LinguisticVariable variable, String fuzzySetName) {
        fuzzy.variable.FuzzySet fuzzySet = variable.getFuzzySet(fuzzySetName);
        if (fuzzySet == null) {
            return (variable.getMin() + variable.getMax()) / 2.0;
        }
        
        double min = variable.getMin();
        double max = variable.getMax();
        return (min + max) / 2.0;
    }

    @Override
    public String getName() {
        return "SUGENO";
    }
}

