# Smart Car Braking System — Fuzzy Logic Library for Java

A comprehensive fuzzy logic implementation library in Java, featuring multiple membership functions, inference engines, operators, and a complete case study application.

## Features

### Core Components

- **Membership Functions**: Triangular, Trapezoidal, and Gaussian
- **Linguistic Variables**: Support for multiple inputs/outputs with customizable fuzzy sets
- **Inference Engines**: Mamdani and Sugeno (zero-order)
- **Operators**:
  - T-Norms (AND): Min, Product
  - S-Norms (OR): Max, Sum
  - Implication: Min, Product
  - Aggregation: Max
- **Defuzzification Methods**: Centroid, Mean of Maximum
- **Rule Base Editor**: Create, edit, enable/disable, and weight rules

### Case Study: Car Braking Assistance System

Determines the braking force (0-100%) and a driver warning level (None / Caution / Danger) based on:
- **Distance to obstacle** (0-200 meters)
- **Vehicle speed** (0-150 km/h)

## Project Structure

```
src/main/java/
├── fuzzy/
│   ├── membership/          # Membership function implementations
│   ├── variable/            # Linguistic variables and fuzzy sets
│   ├── operators/           # T-norms, S-norms, implication, aggregation
│   ├── inference/           # Inference engines (Mamdani, Sugeno)
│   ├── defuzzification/     # Defuzzification methods
│   ├── rule/                # Rule base and editor
│   └── system/              # Main FuzzySystem class
└── casestudy/
    ├── CarBrakingSystem.java    # Case study implementation
    └── CarBrakingDemo.java      # Demonstration program
```

## Usage Example

```java
// Create and configure the fuzzy system
CarBrakingSystem system = new CarBrakingSystem();

// Compute braking force for given distance and speed
double brakingForce = system.computeBrakingForce(30.0, 100.0);
System.out.println("Braking Force: " + brakingForce + "%");

// Get detailed evaluation results
FuzzySystem.EvaluationResult result = system.computeBrakingForceDetailed(30.0, 100.0);
```

## Design Choices

### Membership Functions
- **Triangular**: Simple, computationally efficient, good for well-defined ranges (used for boundary cases)
- **Trapezoidal**: Useful for extreme values (very close/very far, very slow/very fast, emergency braking)
- **Gaussian**: Smooth transitions with continuous curves - used for intermediate fuzzy sets (Close/Medium/Far distances, Slow/Medium/Fast speeds, Light/Moderate/Strong braking, and all Warning Level sets)

### Linguistic Variables

**Distance** (0-200m):
- VeryClose: 0-30m (Trapezoidal)
- Close: Mean=40m, StdDev=15m (Gaussian)
- Medium: Mean=80m, StdDev=20m (Gaussian)
- Far: Mean=140m, StdDev=25m (Gaussian)
- VeryFar: 170-200m (Trapezoidal)

**Speed** (0-150 km/h):
- VerySlow: 0-35 km/h (Trapezoidal)
- Slow: Mean=45 km/h, StdDev=12 km/h (Gaussian)
- Medium: Mean=80 km/h, StdDev=15 km/h (Gaussian)
- Fast: Mean=115 km/h, StdDev=12 km/h (Gaussian)
- VeryFast: 125-150 km/h (Trapezoidal)

**Braking Force** (0-100%):
- None: 0-15% (Trapezoidal)
- Light: Mean=25%, StdDev=8% (Gaussian)
- Moderate: Mean=50%, StdDev=10% (Gaussian)
- Strong: Mean=75%, StdDev=10% (Gaussian)
- Emergency: 85-100% (Trapezoidal)

**Warning Level** (0-2.0):
- None: Mean=0.0, StdDev=0.3 (Gaussian)
- Caution: Mean=1.0, StdDev=0.35 (Gaussian)
- Danger: Mean=2.0, StdDev=0.3 (Gaussian)

### Rule Base

25 rules covering all combinations of distance and speed levels, following the principle:
- Close distance + High speed → Strong braking
- Far distance + Low speed → No/light braking
- Balanced responses for moderate conditions

## Building and Running

```bash
./build.sh          # Windows: build.bat
java -cp out casestudy.CarBrakingDemo
```

See [DESIGN.md](DESIGN.md) for the full architecture and design rationale.

## Sample Output

```
=== Fuzzy Car Braking Assistance System Demo ===

--- Basic Scenarios ---
Distance: 10.0 m, Speed: 120.0 km/h -> Braking Force: 90.57%, Warning: Danger
Distance: 50.0 m, Speed: 80.0 km/h -> Braking Force: 44.99%, Warning: Caution
Distance: 100.0 m, Speed: 60.0 km/h -> Braking Force: 20.01%, Warning: None
Distance: 150.0 m, Speed: 30.0 km/h -> Braking Force: 6.96%, Warning: None

--- Testing Different Configuration Options ---
Baseline (Mamdani + MIN + MAX + Centroid): Braking=55.80%, Warning=Caution
With Product T-Norm: Braking=55.56%, Warning=Caution
With Mean of Maximum: Braking=44.95%, Warning=Caution
With Sugeno Inference: Braking=50.00%, Warning=Caution
```

## Configuration

The system supports customization of:
- Inference engine (Mamdani/Sugeno)
- T-norms and S-norms
- Implication and aggregation operators
- Defuzzification methods
- Rule weights and enable/disable status

## Highlights

✅ Multiple MF types (Triangular, Trapezoidal, Gaussian)  
✅ Multiple linguistic variables (2 inputs, 2 outputs)  
✅ Multiple inference engines (Mamdani, Sugeno)  
✅ Multiple AND/OR operators (Min/Product, Max/Sum)  
✅ Rule aggregation and implication operators  
✅ Multiple defuzzification methods  
✅ Rule base editor API  
✅ Invalid input handling  
✅ Complete evaluation pipeline with intermediate values  
✅ Configurable defaults with customization options  
✅ Real-world case study implementation  

