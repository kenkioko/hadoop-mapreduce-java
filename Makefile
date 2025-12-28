# =========================
# Hadoop MapReduce Makefile
# =========================

# Program name
APP_NAME=UsageAnalysis

# Hadoop command
HADOOP=hadoop

# Java compiler via Hadoop (ensures correct classpath)
JAVAC=$(HADOOP) com.sun.tools.javac.Main

# Jar tool
JAR=jar

# Source and jar files
SRC_FILE=$(APP_NAME).java
JAR_FILE=$(APP_NAME).jar

# Build directory
BUILD_DIR=build

# Default target
all: build jar

# Compile Java source
build:
	$(JAVAC) -d $(BUILD_DIR) $(SRC_FILE)

# Create JAR file
jar:
	$(JAR) cf $(JAR_FILE) -C $(BUILD_DIR) .
	
# Clean compiled files
clean:
	rm -rf $(BUILD_DIR)
	rm -f $(JAR_FILE)
	rm -f *.class *.jar

# Run Hadoop job (example usage)
run:
	$(HADOOP) jar $(JAR_FILE) $(APP_NAME) $(INPUT) $(OUTPUT)

.PHONY: all build jar clean run
