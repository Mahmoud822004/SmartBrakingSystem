# Fuzzy Logic Library - Design Document

## Architecture Overview

The library follows a modular, object-oriented architecture with clear separation of concerns. Each component is designed to be independent, testable, and extensible.

### Package Structure

```
fuzzy/
├── membership/          # Membership function abstractions and implementations
├── variable/            # Linguistic variables and fuzzy sets
├── operators/           # T-norms, S-norms, implication, and aggregation operators
├── inference/           # Inference engine implementations (Mamdani, Sugeno)
├── defuzzification/     # Defuzzification method implementations
├── rule/                # Rule base, rules, and rule editor
└── system/              # Main FuzzySystem orchestrator class
```

## Design Principles

### 1. Interface-Based Design
- All major components are defined through interfaces, allowing easy extension
- Examples: `MembershipFunction`, `InferenceEngine`, `TNorm`, `SNorm`, `DefuzzificationMethod`

### 2. Strategy Pattern
- Operators (T-norms, S-norms, implication, aggregation) are pluggable strategies
- Different inference engines can be swapped without changing client code
- Defuzzification methods are interchangeable

### 3. Single Responsibility Principle
- Each class has one clear purpose
- `FuzzyRule` handles rule representation
- `RuleBase` manages collections of rules
- `RuleBaseEditor` handles rule manipulation
- `FuzzySystem` orchestrates the evaluation pipeline

### 4. Immutability Where Appropriate
- Membership functions are immutable once created
- Linguistic variables and fuzzy sets are immutable
- Input validation creates new validated maps rather than modifying inputs

## Component Details

### Membership Functions

**Interface**: `MembershipFunction`
- `evaluate(double x)`: Returns membership degree
- `getSupportMin()/getSupportMax()`: Domain bounds
- `getType()`: Returns membership function type

**Implementations**:
- `TriangularMF`: Simple 3-parameter function
- `TrapezoidalMF`: 4-parameter function for ranges
- `GaussianMF`: Smooth continuous function with mean and std dev

**Design Choice**: Parameters are validated in constructors to fail fast.

### Linguistic Variables

**Class**: `LinguisticVariable`
- Manages domain bounds (min, max)
- Contains multiple fuzzy sets
- Provides fuzzification (crisp → fuzzy) functionality
- Handles input clamping and validation

**Design Choice**: Fuzzification returns a map of fuzzy set names to membership degrees, making it easy to see which sets are activated.

### Operators

**T-Norms (AND operators)**:
- `MinTNorm`: Minimum of two values
- `ProductTNorm`: Product of two values

**S-Norms (OR operators)**:
- `MaxSNorm`: Maximum of two values
- `SumSNorm`: Bounded sum (min(1, a + b - ab))

**Implication Operators**:
- `MinImplication`: Minimum implication
- `ProductImplication`: Product implication

**Aggregation Operator**:
- `MaxAggregation`: Maximum aggregation for rule outputs

**Design Choice**: All operators implement interfaces, allowing easy extension with new operators.

### Inference Engines

#### Mamdani Inference
- Returns full membership function over output domain (resolution: 100 points)
- Uses implication to clip consequent fuzzy sets
- Aggregates all rule outputs
- Requires defuzzification step

#### Sugeno Inference (Zero-Order)
- Returns crisp output directly (weighted average)
- More computationally efficient
- Better suited for real-time applications
- Each rule outputs a constant value or fuzzy set center

**Design Choice**: Both engines implement the same interface, allowing seamless switching.

### Rule Base and Rules

**FuzzyRule**:
- Represents IF-THEN rules
- Conditions: List of variable-fuzzy set pairs
- Conclusion: Output variable-fuzzy set pair (or constant for Sugeno)
- Properties: enabled/disabled flag, weight (0-1)

**RuleBase**:
- Manages collection of rules
- Provides filtered access to enabled rules

**RuleBaseEditor**:
- Provides API for rule manipulation
- Supports create, edit, enable/disable, weight modification
- Notifies listeners of changes (observer pattern)

**Design Choice**: Rules are mutable to support editing, but operations are controlled through the editor API.

### FuzzySystem

**Main orchestrator class** that:
- Manages input/output variables
- Coordinates evaluation pipeline: validate → fuzzify → infer → defuzzify
- Provides simple and detailed evaluation methods
- Stores configuration (operators, inference engine, defuzzification method)

**Evaluation Pipeline**:
1. **Validate & Clamp**: Ensures inputs are within domain, handles null/invalid values
2. **Fuzzify**: Converts crisp inputs to fuzzy membership degrees
3. **Infer**: Applies rules using selected inference engine
4. **Defuzzify**: Converts fuzzy output to crisp value

**Design Choice**: Two evaluation methods:
- `evaluate()`: Returns crisp output only
- `evaluateWithDetails()`: Returns intermediate values for debugging/visualization

## Case Study: Car Braking System

### Problem Domain
Determine braking force (0-100%) based on:
- Distance to obstacle (0-200 m)
- Vehicle speed (0-150 km/h)

### Design Choices

#### Membership Functions
- **Triangular**: Used for most fuzzy sets (good balance between precision and smoothness)
- **Trapezoidal**: Used for extreme values (VeryClose, VeryFar, VerySlow, VeryFast) to handle boundary cases

#### Linguistic Variables

**Distance** (5 fuzzy sets):
- VeryClose: 0-30m (trapezoidal)
- Close: 20-60m (triangular)
- Medium: 50-110m (triangular)
- Far: 100-180m (triangular)
- VeryFar: 170-200m (trapezoidal)

**Speed** (5 fuzzy sets):
- VerySlow: 0-35 km/h (trapezoidal)
- Slow: 25-65 km/h (triangular)
- Medium: 55-105 km/h (triangular)
- Fast: 95-135 km/h (triangular)
- VeryFast: 125-150 km/h (trapezoidal)

**Braking Force** (5 fuzzy sets):
- None: 0-15%
- Light: 10-40%
- Moderate: 35-65%
- Strong: 60-90%
- Emergency: 85-100%

**Design Rationale**: Overlapping fuzzy sets ensure smooth transitions. Extreme sets use trapezoidal shapes to handle boundary conditions better.

#### Rule Base

25 rules covering all combinations (5×5) following the principle:
- **Close distance + High speed** → Strong/Emergency braking
- **Far distance + Low speed** → No/Light braking
- **Moderate conditions** → Balanced responses

**Example Rules**:
- IF distance is VeryClose AND speed is VeryFast THEN brakingForce is Emergency
- IF distance is VeryFar AND speed is VerySlow THEN brakingForce is None
- IF distance is Medium AND speed is Medium THEN brakingForce is Light

**Design Rationale**: Complete coverage ensures the system responds appropriately to all input combinations. All rules have equal weight (1.0) by default, but can be adjusted.

### Default Configuration

- **Inference Engine**: Mamdani (provides intuitive membership functions)
- **T-Norm**: Min (simple, computationally efficient)
- **S-Norm**: Max (standard choice)
- **Implication**: Min (standard for Mamdani)
- **Aggregation**: Max (standard choice)
- **Defuzzification**: Centroid (smooth, widely used)

These defaults provide good general-purpose behavior but can all be customized.

## Error Handling

### Input Validation
- Invalid values (null, NaN, Infinity) are replaced with domain midpoint
- Values outside domain are clamped to min/max
- Missing inputs default to domain midpoint

**Design Choice**: System fails gracefully rather than throwing exceptions, making it robust for real-world use.

### Rule Validation
- Rule weights must be between 0 and 1 (validated in setter)
- Disabled rules are automatically excluded from inference
- Missing fuzzy sets in rules result in zero contribution (graceful degradation)

## Extensibility

The library is designed to be easily extended:

1. **New Membership Functions**: Implement `MembershipFunction` interface
2. **New Operators**: Implement `TNorm`, `SNorm`, `ImplicationOperator`, or `AggregationOperator`
3. **New Inference Engines**: Implement `InferenceEngine` interface
4. **New Defuzzification Methods**: Implement `DefuzzificationMethod` interface
5. **Custom Rule Types**: Extend or modify `FuzzyRule` class

## Performance Considerations

- **Mamdani**: More computationally intensive (100-point resolution) but provides intuitive results
- **Sugeno**: More efficient (direct weighted average) suitable for real-time systems
- **Caching**: Membership function evaluations could be cached for repeated queries
- **Resolution**: Mamdani resolution (100 points) balances accuracy and performance

## Testing Recommendations

1. Test membership functions at boundaries and centers
2. Test fuzzification with various input values
3. Test rule evaluation with different operator combinations
4. Test defuzzification with various aggregated outputs
5. Test edge cases: empty rule base, disabled rules, invalid inputs
6. Test complete pipeline with realistic scenarios

