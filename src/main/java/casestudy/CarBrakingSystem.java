package casestudy;

import fuzzy.membership.*;
import fuzzy.rule.FuzzyRule;
import fuzzy.rule.RuleBaseEditor;
import fuzzy.system.FuzzySystem;
import fuzzy.variable.FuzzySet;
import fuzzy.variable.LinguisticVariable;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class CarBrakingSystem {
    private FuzzySystem brakingForceSystem;
    private FuzzySystem warningLevelSystem;
    private RuleBaseEditor ruleEditor;
    private fuzzy.rule.RuleBase sharedRuleBase;

    public CarBrakingSystem() {
        setupSystem();
    }

    private void setupSystem() {
        LinguisticVariable distance = createDistanceVariable();
        LinguisticVariable speed = createSpeedVariable();
        LinguisticVariable brakingForce = createBrakingForceVariable();
        LinguisticVariable warningLevel = createWarningLevelVariable();

        sharedRuleBase = new fuzzy.rule.RuleBase();
        
        brakingForceSystem = new FuzzySystem(brakingForce);
        brakingForceSystem.addInputVariable(distance);
        brakingForceSystem.addInputVariable(speed);

        warningLevelSystem = new FuzzySystem(warningLevel);
        warningLevelSystem.addInputVariable(distance);
        warningLevelSystem.addInputVariable(speed);

        setupRuleBase();
        ruleEditor = new RuleBaseEditor(sharedRuleBase);
        synchronizedRuleBases();
    }

    private LinguisticVariable createDistanceVariable() {
        LinguisticVariable distance = new LinguisticVariable("distance", 0.0, 200.0);

        FuzzySet veryClose = new FuzzySet("VeryClose", 
            new TrapezoidalMF(0, 0, 10, 30));
        FuzzySet close = new FuzzySet("Close", 
            new GaussianMF(40, 10));
        FuzzySet medium = new FuzzySet("Medium", 
            new GaussianMF(90, 12));
        FuzzySet far = new FuzzySet("Far", 
            new GaussianMF(150, 10));
        FuzzySet veryFar = new FuzzySet("VeryFar", 
            new TrapezoidalMF(170, 190, 200, 200));

        distance.addFuzzySet(veryClose);
        distance.addFuzzySet(close);
        distance.addFuzzySet(medium);
        distance.addFuzzySet(far);
        distance.addFuzzySet(veryFar);

        return distance;
    }

    private LinguisticVariable createSpeedVariable() {
        LinguisticVariable speed = new LinguisticVariable("speed", 0.0, 150.0);

        FuzzySet verySlow = new FuzzySet("VerySlow", 
            new TrapezoidalMF(0, 0, 20, 35));
        FuzzySet slow = new FuzzySet("Slow", 
            new GaussianMF(45, 10));
        FuzzySet medium = new FuzzySet("Medium", 
            new GaussianMF(85, 12));
        FuzzySet fast = new FuzzySet("Fast", 
            new GaussianMF(115, 10));
        FuzzySet veryFast = new FuzzySet("VeryFast", 
            new TrapezoidalMF(125, 140, 150, 150));

        speed.addFuzzySet(verySlow);
        speed.addFuzzySet(slow);
        speed.addFuzzySet(medium);
        speed.addFuzzySet(fast);
        speed.addFuzzySet(veryFast);

        return speed;
    }

    private LinguisticVariable createBrakingForceVariable() {
        LinguisticVariable brakingForce = new LinguisticVariable("brakingForce", 0.0, 100.0);

        FuzzySet none = new FuzzySet("None", 
            new TrapezoidalMF(0, 0, 5, 15));
        FuzzySet light = new FuzzySet("Light", 
            new GaussianMF(20, 6));
        FuzzySet moderate = new FuzzySet("Moderate", 
            new GaussianMF(45, 8));
        FuzzySet strong = new FuzzySet("Strong", 
            new GaussianMF(70, 8));
        FuzzySet emergency = new FuzzySet("Emergency", 
            new TrapezoidalMF(85, 95, 100, 100));

        brakingForce.addFuzzySet(none);
        brakingForce.addFuzzySet(light);
        brakingForce.addFuzzySet(moderate);
        brakingForce.addFuzzySet(strong);
        brakingForce.addFuzzySet(emergency);

        return brakingForce;
    }

    private LinguisticVariable createWarningLevelVariable() {
        LinguisticVariable warningLevel = new LinguisticVariable("warningLevel", 0.0, 2.0);

        FuzzySet none = new FuzzySet("None", 
            new GaussianMF(0.0, 0.25));
        FuzzySet caution = new FuzzySet("Caution", 
            new GaussianMF(1.0, 0.3));
        FuzzySet danger = new FuzzySet("Danger", 
            new GaussianMF(2.0, 0.25));

        warningLevel.addFuzzySet(none);
        warningLevel.addFuzzySet(caution);
        warningLevel.addFuzzySet(danger);

        return warningLevel;
    }

    private void setupRuleBase() {
        RuleBaseEditor editor = new RuleBaseEditor(sharedRuleBase);
        editor.addRule(createRule("VeryClose", "VeryFast", "Emergency", "Danger", 1.0));
        editor.addRule(createRule("VeryClose", "Fast", "Emergency", "Danger", 1.0));
        editor.addRule(createRule("VeryClose", "Medium", "Strong", "Danger", 1.0));
        editor.addRule(createRule("VeryClose", "Slow", "Moderate", "Caution", 1.0));
        editor.addRule(createRule("VeryClose", "VerySlow", "Light", "Caution", 1.0));

        editor.addRule(createRule("Close", "VeryFast", "Emergency", "Danger", 1.0));
        editor.addRule(createRule("Close", "Fast", "Strong", "Danger", 1.0));
        editor.addRule(createRule("Close", "Medium", "Moderate", "Caution", 1.0));
        editor.addRule(createRule("Close", "Slow", "Light", "Caution", 1.0));
        editor.addRule(createRule("Close", "VerySlow", "Light", "None", 1.0));

        editor.addRule(createRule("Medium", "VeryFast", "Strong", "Caution", 1.0));
        editor.addRule(createRule("Medium", "Fast", "Moderate", "Caution", 1.0));
        editor.addRule(createRule("Medium", "Medium", "Light", "None", 1.0));
        editor.addRule(createRule("Medium", "Slow", "Light", "None", 1.0));
        editor.addRule(createRule("Medium", "VerySlow", "None", "None", 1.0));

        editor.addRule(createRule("Far", "VeryFast", "Moderate", "Caution", 1.0));
        editor.addRule(createRule("Far", "Fast", "Light", "None", 1.0));
        editor.addRule(createRule("Far", "Medium", "Light", "None", 1.0));
        editor.addRule(createRule("Far", "Slow", "None", "None", 1.0));
        editor.addRule(createRule("Far", "VerySlow", "None", "None", 1.0));

        editor.addRule(createRule("VeryFar", "VeryFast", "Light", "None", 1.0));
        editor.addRule(createRule("VeryFar", "Fast", "Light", "None", 1.0));
        editor.addRule(createRule("VeryFar", "Medium", "None", "None", 1.0));
        editor.addRule(createRule("VeryFar", "Slow", "None", "None", 1.0));
        editor.addRule(createRule("VeryFar", "VerySlow", "None", "None", 1.0));
    }

    private FuzzyRule createRule(String distanceSet, String speedSet, 
                                 String brakingSet, String warningSet, double weight) {
        FuzzyRule rule = new FuzzyRule();
        rule.addCondition("distance", distanceSet);
        rule.addCondition("speed", speedSet);
        rule.addConclusion("brakingForce", brakingSet);
        rule.addConclusion("warningLevel", warningSet);
        rule.setWeight(weight);
        return rule;
    }

    public double computeBrakingForce(double distance, double speed) {
        Map<String, Double> inputs = new HashMap<>();
        inputs.put("distance", distance);
        inputs.put("speed", speed);
        
        synchronizedRuleBases();
        return brakingForceSystem.evaluate(inputs);
    }

    public String computeWarningLevel(double distance, double speed) {
        Map<String, Double> inputs = new HashMap<>();
        inputs.put("distance", distance);
        inputs.put("speed", speed);
        
        synchronizedRuleBases();
        double warningValue = warningLevelSystem.evaluate(inputs);
        
        if (warningValue < 0.5) return "None";
        if (warningValue < 1.5) return "Caution";
        return "Danger";
    }

    public BrakingResult computeBothOutputs(double distance, double speed) {
        Map<String, Double> inputs = new HashMap<>();
        inputs.put("distance", distance);
        inputs.put("speed", speed);
        
        synchronizedRuleBases();
        double brakingForce = brakingForceSystem.evaluate(inputs);
        double warningValue = warningLevelSystem.evaluate(inputs);
        
        String warningLevel;
        if (warningValue < 0.5) warningLevel = "None";
        else if (warningValue < 1.5) warningLevel = "Caution";
        else warningLevel = "Danger";
        
        return new BrakingResult(brakingForce, warningLevel, warningValue);
    }


    public void synchronizedRuleBases() {
        if (sharedRuleBase == null || sharedRuleBase.getRules().isEmpty()) {
            return;
        }
        
        List<FuzzyRule> rulesCopy = new ArrayList<>(sharedRuleBase.getRules());
        
        brakingForceSystem.getRuleBase().getRulesInternal().clear();
        brakingForceSystem.getRuleBase().getRulesInternal().addAll(rulesCopy);
        
        warningLevelSystem.getRuleBase().getRulesInternal().clear();
        warningLevelSystem.getRuleBase().getRulesInternal().addAll(rulesCopy);
    }

    public FuzzySystem getBrakingForceSystem() {
        return brakingForceSystem;
    }

    public FuzzySystem getWarningLevelSystem() {
        return warningLevelSystem;
    }

    public RuleBaseEditor getRuleEditor() {
        return ruleEditor;
    }

    public static class BrakingResult {
        private final double brakingForce;
        private final String warningLevel;
        private final double warningValue;

        public BrakingResult(double brakingForce, String warningLevel, double warningValue) {
            this.brakingForce = brakingForce;
            this.warningLevel = warningLevel;
            this.warningValue = warningValue;
        }

        public double getBrakingForce() {
            return brakingForce;
        }

        public String getWarningLevel() {
            return warningLevel;
        }

        public double getWarningValue() {
            return warningValue;
        }
    }
}

