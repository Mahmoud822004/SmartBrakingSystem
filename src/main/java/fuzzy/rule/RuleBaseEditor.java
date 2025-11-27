package fuzzy.rule;

import java.util.ArrayList;
import java.util.List;

public class RuleBaseEditor {
    private final RuleBase ruleBase;
    private final List<RuleChangeListener> listeners;

    public RuleBaseEditor(RuleBase ruleBase) {
        this.ruleBase = ruleBase;
        this.listeners = new ArrayList<>();
    }

    public FuzzyRule createRule() {
        return new FuzzyRule();
    }

    public void addRule(FuzzyRule rule) {
        ruleBase.addRule(rule);
        notifyListeners();
    }

    public void removeRule(FuzzyRule rule) {
        ruleBase.removeRule(rule);
        notifyListeners();
    }

    public void editRule(FuzzyRule rule, List<FuzzyRule.RuleCondition> newConditions, 
                        FuzzyRule.RuleConclusion newConclusion) {
        rule.clearConditions();
        
        for (FuzzyRule.RuleCondition condition : newConditions) {
            rule.addCondition(condition.getVariableName(), condition.getFuzzySetName());
        }
        
        if (newConclusion.getConstant() != null) {
            rule.setConclusion(newConclusion.getVariableName(), 
                             newConclusion.getFuzzySetName(), 
                             newConclusion.getConstant());
        } else {
            rule.setConclusion(newConclusion.getVariableName(), 
                             newConclusion.getFuzzySetName());
        }
        
        notifyListeners();
    }

    public void enableRule(FuzzyRule rule) {
        rule.setEnabled(true);
        notifyListeners();
    }

    public void disableRule(FuzzyRule rule) {
        rule.setEnabled(false);
        notifyListeners();
    }

    public void setRuleWeight(FuzzyRule rule, double weight) {
        rule.setWeight(weight);
        notifyListeners();
    }

    public List<FuzzyRule> getAllRules() {
        return ruleBase.getRules();
    }

    public List<FuzzyRule> getEnabledRules() {
        return ruleBase.getEnabledRules();
    }

    public void addListener(RuleChangeListener listener) {
        listeners.add(listener);
    }

    public void removeListener(RuleChangeListener listener) {
        listeners.remove(listener);
    }

    private void notifyListeners() {
        for (RuleChangeListener listener : listeners) {
            listener.onRuleBaseChanged();
        }
    }

    public interface RuleChangeListener {
        void onRuleBaseChanged();
    }
}

