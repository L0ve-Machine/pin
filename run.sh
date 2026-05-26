#!/bin/bash

echo "========================================"
echo "High-Speed BruteForce Tester Launcher"
echo "========================================"
echo ""

# Check if Java is installed
if ! command -v java &> /dev/null; then
    echo "ERROR: Java is not installed or not in PATH"
    echo "Please install Java 11 or higher"
    exit 1
fi

# Check Java version
JAVA_VERSION=$(java -version 2>&1 | head -n 1 | cut -d '"' -f 2 | cut -d '.' -f 1)
if [ "$JAVA_VERSION" -lt 11 ]; then
    echo "WARNING: Java 11 or higher is recommended (found Java $JAVA_VERSION)"
fi

# Check if Maven is installed
if ! command -v mvn &> /dev/null; then
    echo "WARNING: Maven not found, trying to run JAR directly..."
else
    # Build the project if needed
    if [ ! -f "target/bruteforce-tester-1.0.0-jar-with-dependencies.jar" ]; then
        echo "Building project..."
        mvn clean package
        if [ $? -ne 0 ]; then
            echo "ERROR: Build failed"
            exit 1
        fi
    fi
fi

# Run the application
echo "Starting application..."
echo ""

if [ -f "target/bruteforce-tester-1.0.0-jar-with-dependencies.jar" ]; then
    java -Xmx2G -jar target/bruteforce-tester-1.0.0-jar-with-dependencies.jar "$@"
else
    echo "ERROR: JAR file not found. Please build the project first."
    echo "Run: mvn clean package"
    exit 1
fi