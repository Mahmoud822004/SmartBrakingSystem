package fuzzy.rule;

import java.util.ArrayList;
import java.util.List;

public class FuzzyRule {
    private final List<RuleCondition> conditions;
    private final List<RuleConclusion> conclusions;
    private boolean enabled;
    private double weight;

    public FuzzyRule() {
        this.conditions = new ArrayList<>();
        this.conclusions = new ArrayList<>();
        this.enabled = true;
        this.weight = 1.0;
    }

    public void addCondition(String variableName, String fuzzySetName) {
        conditions.add(new RuleCondition(variableName, fuzzySetName));
    }

    public void clearConditions() {
        conditions.clear();
    }

    public void addConclusion(String variableName, String fuzzySetName) {
        conclusions.add(new RuleConclusion(variableName, fuzzySetName));
    }

    public void addConclusion(String variableName, String fuzzySetName, double constant) {
        conclusions.add(new RuleConclusion(variableName, fuzzySetName, constant));
    }

    public void setConclusion(String variableName, String fuzzySetName) {
        conclusions.clear();
        conclusions.add(new RuleConclusion(variableName, fuzzySetName));
    }

    public void setConclusion(String variableName, String fuzzySetName, double constant) {
        conclusions.clear();
        conclusions.add(new RuleConclusion(variableName, fuzzySetName, constant));
    }

    public List<RuleCondition> getConditions() {
        return new ArrayList<>(conditions);
    }

    public List<RuleConclusion> getConclusions() {
        return new ArrayList<>(conclusions);
    }

    public RuleConclusion getConclusion() {
        return conclusions.isEmpty() ? null : conclusions.get(0);
    }

    public RuleConclusion getConclusion(String variableName) {
        for (RuleConclusion conclusion : conclusions) {
            if (conclusion.getVariableName().equals(variableName)) {
                return conclusion;
            }
        }
        return null;
    }

    public boolean isEnabled() {
        return enabled;
    }

    public void setEnabled(boolean enabled) {
        this.enabled = enabled;
    }

    public double getWeight() {
        return weight;
    }

    public void setWeight(double weight) {
        if (weight < 0 || weight > 1) {
            throw new IllegalArgumentException("Rule weight must be between 0 and 1");
        }
        this.weight = weight;
    }

    public static class RuleCondition {
        private final String variableName;
        private final String fuzzySetName;

        public RuleCondition(String variableName, String fuzzySetName) {
            this.variableName = variableName;
            this.fuzzySetName = fuzzySetName;
        }

        public String getVariableName() {
            return variableName;
        }

        public String getFuzzySetName() {
            return fuzzySetName;
        }
    }

    public static class RuleConclusion {
        private final String variableName;
        private final String fuzzySetName;
        private final Double constant;

        public RuleConclusion(String variableName, String fuzzySetName) {
            this.variableName = variableName;
            this.fuzzySetName = fuzzySetName;
            this.constant = null;
        }

        public RuleConclusion(String variableName, String fuzzySetName, double constant) {
            this.variableName = variableName;
            this.fuzzySetName = fuzzySetName;
            this.constant = constant;
        }

        public String getVariableName() {
            return variableName;
        }

        public String getFuzzySetName() {
            return fuzzySetName;
        }

        public Double getConstant() {
            return constant;
        }

        public boolean isSugenoZeroOrder() {
            return constant != null;
        }
    }
}

