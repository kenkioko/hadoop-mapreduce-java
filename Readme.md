# Hadoop MapReduce Usage Analysis

## Overview
This project implements a **Hadoop MapReduce application** that processes a dataset of year–usage records and computes the **minimum and maximum usage values** across all years. The application is developed as part of **Week 9 – Formative Assignment 3** for the *Cloud Computing* module (UEL-CN-7026).

The solution demonstrates:
- Distributed data processing using Hadoop MapReduce
- Correct use of Mapper and Reducer phases
- Aggregation and global min/max computation
- Build automation using a Makefile

---

## Problem Statement
Given a dataset containing pairs of:

```
<year> <usage_value>

```

the application identifies:
- The **year with minimum usage**
- The **year with maximum usage**

The output is produced using explicit keys `min` and `max`.

---

## Technologies Used
- **Java (JDK 8 or later)**
- **Apache Hadoop**
- **HDFS**
- **GNU Make**
- **Linux (Ubuntu 24.04)**

---

## Project Structure

```
.
├── UsageAnalysis.java    # Hadoop MapReduce application
├── Makefile              # Build, package, and clean automation
└── README.md             # Project documentation

```

---

## Input Data Format
The input file must be a plain text file stored in HDFS with the following format:

```
2018 450
2019 720
2020 300
2021 950
2022 600

```

Each line represents a year and its corresponding usage value, separated by whitespace.

---

## Output Format
The application outputs **only the global minimum and maximum usage values** in the following format:

```
min     <year>:<value>
max     <year>:<value>

```

Example:
```
min     2020:300
max     2021:950

````

---

## How the Application Works
1. **Mapper Phase**
   - Reads each line of input
   - Emits `(year, usage)` as key–value pairs

2. **Reducer Phase**
   - Aggregates usage values per year
   - Tracks global minimum and maximum usage
   - Outputs only the `min` and `max` results during the cleanup phase

This design avoids unnecessary intermediate output and aligns directly with the assignment objective.

---

## Build Instructions
Ensure Hadoop is installed and available on your system path.

### Compile and Package
```bash
make
````

This command:

* Compiles `UsageAnalysis.java` using Hadoop’s compiler wrapper
* Packages the compiled classes into `UsageAnalysis.jar`

---

## Running the Application

### Upload Input File to HDFS

```bash
hdfs dfs -mkdir -p /user/hadoop/input
hdfs dfs -put input.txt /user/hadoop/input/
```

### Execute the MapReduce Job

```bash
make run INPUT=/user/hadoop/input OUTPUT=/user/hadoop/output
```

> Note: Hadoop does not allow overwriting output directories. Remove existing output before re-running:

```bash
hdfs dfs -rm -r /user/hadoop/output
```

---

## Cleaning Build Artifacts

To remove compiled `.class` files and the generated JAR:

```bash
make clean
```

---

## Error Handling Note

The application explicitly configures **mapper output types** and **reducer output types** to avoid Hadoop runtime type mismatch errors when mapper and reducer value types differ.

---

## Academic Context

This project was developed for:

**Module:** Cloud Computing
**Week:** 9 – Formative Assignment 3
**Programme:** MSc Computer Science
**Institution:** University of East London

It demonstrates practical understanding of:

* Cloud-scale data processing
* Hadoop architecture
* MapReduce programming model
* Automation and reproducibility

---

## Author

**Kioko Kennedy Musyimi**

---

## License

This project is provided for academic use only.
