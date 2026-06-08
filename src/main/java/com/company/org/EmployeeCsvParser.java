package com.company.org;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.LinkedHashMap;
import java.util.Map;

/**
 * Parses a CSV file of employees into a map of id -> Employee.
 *
 * Assumptions:
 * - The first line is a header row and is skipped.
 * - Each subsequent line has the format: Id,firstName,lastName,salary,managerId
 * - managerId may be empty (for the CEO).
 * - Blank lines are skipped.
 */
public class EmployeeCsvParser {

    public Map<Integer, Employee> parse(Path filePath) throws IOException {
        try (BufferedReader reader = Files.newBufferedReader(filePath)) {
            return parseReader(reader);
        }
    }

    public Map<Integer, Employee> parse(InputStream inputStream) throws IOException {
        try (BufferedReader reader = new BufferedReader(new InputStreamReader(inputStream))) {
            return parseReader(reader);
        }
    }

    private Map<Integer, Employee> parseReader(BufferedReader reader) throws IOException {
        Map<Integer, Employee> employees = new LinkedHashMap<>();

        // Skip header line
        String line = reader.readLine();
        if (line == null) {
            return employees;
        }

        while ((line = reader.readLine()) != null) {
            line = line.trim();
            if (line.isEmpty()) {
                continue;
            }
            Employee employee = parseLine(line);
            employees.put(employee.getId(), employee);
        }

        return employees;
    }

    private Employee parseLine(String line) {
        String[] parts = line.split(",", -1);
        if (parts.length < 4) {
            throw new IllegalArgumentException("Invalid CSV line: " + line);
        }

        int id = Integer.parseInt(parts[0].trim());
        String firstName = parts[1].trim();
        String lastName = parts[2].trim();
        double salary = Double.parseDouble(parts[3].trim());
        Integer managerId = parts.length > 4 && !parts[4].trim().isEmpty()
                ? Integer.parseInt(parts[4].trim())
                : null;

        return new Employee(id, firstName, lastName, salary, managerId);
    }
}
