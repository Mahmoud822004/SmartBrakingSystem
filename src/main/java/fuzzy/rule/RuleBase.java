package fuzzy.rule;

import java.util.ArrayList;
import java.util.List;

public class RuleBase {
    private final List<FuzzyRule> rules;

    public RuleBase() {
        this.rules = new ArrayList<>();
    }

    public void addRule(FuzzyRule rule) {
        rules.add(rule);
    }

    public void removeRule(FuzzyRule rule) {
        rules.remove(rule);
    }

    public List<FuzzyRule> getRules() {
        return new ArrayList<>(rules);
    }
    
    public List<FuzzyRule> getRulesInternal() {
        return rules;
    }

    public List<FuzzyRule> getEnabledRules() {
        List<FuzzyRule> enabledRules = new ArrayList<>();
        for (FuzzyRule rule : rules) {
            if (rule.isEnabled()) {
                enabledRules.add(rule);
            }
        }
        return enabledRules;
    }
}

