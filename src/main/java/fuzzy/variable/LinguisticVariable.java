package fuzzy.variable;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class LinguisticVariable {
    private final String name;
    private final double min;
    private final double max;
    private final List<FuzzySet> fuzzySets;
    private final Map<String, FuzzySet> fuzzySetMap;

    public LinguisticVariable(String name, double min, double max) {
        this.name = name;
        this.min = min;
        this.max = max;
        this.fuzzySets = new ArrayList<>();
        this.fuzzySetMap = new HashMap<>();
    }

    public void addFuzzySet(FuzzySet fuzzySet) {
        fuzzySets.add(fuzzySet);
        fuzzySetMap.put(fuzzySet.getName(), fuzzySet);
    }

    public String getName() {
        return name;
    }

    public double getMin() {
        return min;
    }

    public double getMax() {
        return max;
    }

    public List<FuzzySet> getFuzzySets() {
        return new ArrayList<>(fuzzySets);
    }

    public FuzzySet getFuzzySet(String name) {
        return fuzzySetMap.get(name);
    }

    public double clamp(double value) {
        if (value < min) return min;
        if (value > max) return max;
        return value;
    }

    public Map<String, Double> fuzzify(double crispValue) {
        Map<String, Double> membershipDegrees = new HashMap<>();
        crispValue = clamp(crispValue);
        
        for (FuzzySet fuzzySet : fuzzySets) {
            double degree = fuzzySet.getMembershipDegree(crispValue);
            if (degree > 0) {
                membershipDegrees.put(fuzzySet.getName(), degree);
            }
        }
        
        return membershipDegrees;
    }
}

