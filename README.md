# Company Organization Analyzer

## Prerequisites

- Java 11+
- Maven 3.6+

## Run With Maven

From the project root:

```bash
mvn clean test
java -jar target/org-analyzer-1.0-SNAPSHOT.jar src/main/resources/employees.csv
```

## Run With a Different CSV File

```bash
java -jar target/org-analyzer-1.0-SNAPSHOT.jar /path/to/your/employees.csv
```

CSV format:

```csv
Id,firstName,lastName,salary,managerId
123,Joe,Doe,60000,
124,Martin,Chekov,45000,123
```

Notes:
- Keep the CSV header exactly as shown.
- Use an empty `managerId` for the CEO.

## What The Program Reports

- Managers earning less than expected compared to direct reports.
- Managers earning more than expected compared to direct reports.
- Employees whose reporting line is too long.

