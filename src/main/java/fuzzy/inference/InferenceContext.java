package fuzzy.inference;

import fuzzy.defuzzification.DefuzzificationMethod;
import fuzzy.operators.*;
import fuzzy.rule.RuleBase;

public class InferenceContext {
    private final RuleBase ruleBase;
    private final TNorm andOperator;
    private final SNorm orOperator;
    private final ImplicationOperator implicationOperator;
    private final AggregationOperator aggregationOperator;
    private final DefuzzificationMethod defuzzificationMethod;

    public InferenceContext(RuleBase ruleBase, TNorm andOperator, SNorm orOperator,
                           ImplicationOperator implicationOperator, AggregationOperator aggregationOperator,
                           DefuzzificationMethod defuzzificationMethod) {
        this.ruleBase = ruleBase;
        this.andOperator = andOperator;
        this.orOperator = orOperator;
        this.implicationOperator = implicationOperator;
        this.aggregationOperator = aggregationOperator;
        this.defuzzificationMethod = defuzzificationMethod;
    }

    public RuleBase getRuleBase() {
        return ruleBase;
    }

    public TNorm getAndOperator() {
        return andOperator;
    }

    public SNorm getOrOperator() {
        return orOperator;
    }

    public ImplicationOperator getImplicationOperator() {
        return implicationOperator;
    }

    public AggregationOperator getAggregationOperator() {
        return aggregationOperator;
    }

    public DefuzzificationMethod getDefuzzificationMethod() {
        return defuzzificationMethod;
    }
}

