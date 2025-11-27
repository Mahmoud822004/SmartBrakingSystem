package fuzzy.variable;

import fuzzy.membership.MembershipFunction;

public class FuzzySet {
    private final String name;
    private final MembershipFunction membershipFunction;

    public FuzzySet(String name, MembershipFunction membershipFunction) {
        this.name = name;
        this.membershipFunction = membershipFunction;
    }

    public String getName() {
        return name;
    }

    public MembershipFunction getMembershipFunction() {
        return membershipFunction;
    }

    public double getMembershipDegree(double x) {
        return membershipFunction.evaluate(x);
    }
}

