#!/bin/bash
echo "Building Fuzzy Logic Library..."
mkdir -p out
javac -d out -sourcepath src/main/java src/main/java/**/*.java
if [ $? -eq 0 ]; then
    echo "Build successful!"
    echo "Run with: java -cp out casestudy.CarBrakingDemo"
else
    echo "Build failed!"
fi

