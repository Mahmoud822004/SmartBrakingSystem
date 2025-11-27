package casestudy;

import fuzzy.defuzzification.CentroidDefuzzification;
import fuzzy.defuzzification.MeanOfMaximumDefuzzification;
import fuzzy.inference.MamdaniInference;
import fuzzy.inference.SugenoInference;
import fuzzy.operators.*;
import fuzzy.system.FuzzySystem;

import java.util.HashMap;
import java.util.Map;

public class CarBrakingDemo {
    public static void main(String[] args) {
        System.out.println("=== Fuzzy Car Braking Assistance System Demo ===\n");

        CarBrakingSystem system = new CarBrakingSystem();
        
        demonstrateBasicScenarios(system);
        demonstrateDetailedEvaluation(system);
        demonstrateConfigurationOptions(system);
        demonstrateRuleEditing(system);
    }

    private static void demonstrateBasicScenarios(CarBrakingSystem system) {
        System.out.println("--- Basic Scenarios ---");
        
        double[][] scenarios = {
            {10.0, 120.0},
            {5.0, 140.0},
            {50.0, 80.0},
            {100.0, 60.0},
            {180.0, 100.0},
            {150.0, 30.0},
            {30.0, 40.0}
        };

        for (double[] scenario : scenarios) {
            double distance = scenario[0];
            double speed = scenario[1];
            CarBrakingSystem.BrakingResult result = system.computeBothOutputs(distance, speed);
            
            System.out.printf("Distance: %.1f m, Speed: %.1f km/h -> Braking Force: %.2f%%, Warning: %s\n",
                distance, speed, result.getBrakingForce(), result.getWarningLevel());
        }
        System.out.println();
    }

    private static void demonstrateDetailedEvaluation(CarBrakingSystem system) {
        System.out.println("--- Detailed Evaluation (Distance: 25m, Speed: 90 km/h) ---");
        
        CarBrakingSystem.BrakingResult result = system.computeBothOutputs(25.0, 90.0);
        
        System.out.printf("Braking Force: %.2f%%\n", result.getBrakingForce());
        System.out.printf("Warning Level: %s (value: %.2f)\n\n", 
            result.getWarningLevel(), result.getWarningValue());
    }

    private static void demonstrateConfigurationOptions(CarBrakingSystem system) {
        System.out.println("--- Testing Different Configuration Options ---");
        
        FuzzySystem brakingSystem = system.getBrakingForceSystem();
        Map<String, Double> inputs = new HashMap<>();
        inputs.put("distance", 30.0);
        inputs.put("speed", 100.0);

        system.synchronizedRuleBases();
        double baseline = brakingSystem.evaluate(inputs);
        String warning1 = system.computeWarningLevel(30.0, 100.0);
        System.out.printf("Baseline (Mamdani + MIN + MAX + Centroid): Braking=%.2f%%, Warning=%s\n", 
            baseline, warning1);

        brakingSystem.setAndOperator(new ProductTNorm());
        system.synchronizedRuleBases();
        double withProduct = brakingSystem.evaluate(inputs);
        String warning2 = system.computeWarningLevel(30.0, 100.0);
        System.out.printf("With Product T-Norm: Braking=%.2f%%, Warning=%s\n", withProduct, warning2);

        brakingSystem.setAndOperator(new MinTNorm());
        brakingSystem.setDefuzzificationMethod(new MeanOfMaximumDefuzzification());
        system.synchronizedRuleBases();
        double withMOM = brakingSystem.evaluate(inputs);
        String warning3 = system.computeWarningLevel(30.0, 100.0);
        System.out.printf("With Mean of Maximum: Braking=%.2f%%, Warning=%s\n", withMOM, warning3);

        brakingSystem.setDefuzzificationMethod(new CentroidDefuzzification());
        brakingSystem.setInferenceEngine(new SugenoInference());
        system.synchronizedRuleBases();
        double withSugeno = brakingSystem.evaluate(inputs);
        String warning4 = system.computeWarningLevel(30.0, 100.0);
        System.out.printf("With Sugeno Inference: Braking=%.2f%%, Warning=%s\n", withSugeno, warning4);

        brakingSystem.setInferenceEngine(new MamdaniInference());
        System.out.println();
    }

    private static void demonstrateRuleEditing(CarBrakingSystem system) {
        System.out.println("--- Rule Editing Demo ---");
        
        var ruleEditor = system.getRuleEditor();
        var allRules = ruleEditor.getAllRules();
        
        System.out.printf("Total rules: %d\n", allRules.size());
        System.out.printf("Enabled rules: %d\n", ruleEditor.getEnabledRules().size());
        
        if (!allRules.isEmpty()) {
            var firstRule = allRules.get(0);
            System.out.printf("\nFirst rule enabled: %b, weight: %.2f\n", 
                firstRule.isEnabled(), firstRule.getWeight());
            System.out.printf("First rule conclusions: %d\n", firstRule.getConclusions().size());
            
            ruleEditor.disableRule(firstRule);
            system.synchronizedRuleBases();
            System.out.println("Disabled first rule");
            
            CarBrakingSystem.BrakingResult before = system.computeBothOutputs(10.0, 120.0);
            CarBrakingSystem.BrakingResult after = system.computeBothOutputs(10.0, 120.0);
            System.out.printf("Before/after disabling: Braking=%.2f%%/%.2f%%, Warning=%s/%s\n", 
                before.getBrakingForce(), after.getBrakingForce(), 
                before.getWarningLevel(), after.getWarningLevel());
            
            ruleEditor.enableRule(firstRule);
            ruleEditor.setRuleWeight(firstRule, 0.5);
            system.synchronizedRuleBases();
            System.out.printf("Re-enabled first rule with weight: %.2f\n", 
                firstRule.getWeight());
        }
        System.out.println();
    }
}

