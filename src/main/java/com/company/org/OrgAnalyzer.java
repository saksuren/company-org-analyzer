package com.company.org;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * Analyzes organizational structure for salary and reporting line issues.
 */
public class OrgAnalyzer {

    private static final double MIN_SALARY_FACTOR = 1.20;
    private static final double MAX_SALARY_FACTOR = 1.50;
    private static final int MAX_REPORTING_DEPTH = 4;

    private final Map<Integer, Employee> employees;
    private final Map<Integer, List<Employee>> subordinatesByManagerId;

    public OrgAnalyzer(Map<Integer, Employee> employees) {
        this.employees = employees;
        this.subordinatesByManagerId = employees.values().stream()
                .filter(e -> e.getManagerId() != null)
                .collect(Collectors.groupingBy(Employee::getManagerId));
    }

    public List<SalaryDeviation> findUnderpaidManagers() {
        List<SalaryDeviation> results = new ArrayList<>();
        for (Map.Entry<Integer, List<Employee>> entry : subordinatesByManagerId.entrySet()) {
            Employee manager = employees.get(entry.getKey());
            if (manager == null) {
                continue;
            }
            double avgSubSalary = averageSalary(entry.getValue());
            double minExpected = avgSubSalary * MIN_SALARY_FACTOR;
            if (manager.getSalary() < minExpected) {
                results.add(new SalaryDeviation(manager, minExpected - manager.getSalary()));
            }
        }
        return results;
    }

    public List<SalaryDeviation> findOverpaidManagers() {
        List<SalaryDeviation> results = new ArrayList<>();
        for (Map.Entry<Integer, List<Employee>> entry : subordinatesByManagerId.entrySet()) {
            Employee manager = employees.get(entry.getKey());
            if (manager == null) {
                continue;
            }
            double avgSubSalary = averageSalary(entry.getValue());
            double maxExpected = avgSubSalary * MAX_SALARY_FACTOR;
            if (manager.getSalary() > maxExpected) {
                results.add(new SalaryDeviation(manager, manager.getSalary() - maxExpected));
            }
        }
        return results;
    }

    public List<ReportingLineDeviation> findLongReportingLines() {
        List<ReportingLineDeviation> results = new ArrayList<>();
        for (Employee employee : employees.values()) {
            int depth = reportingDepth(employee);
            int excess = depth - MAX_REPORTING_DEPTH; // depth = number of managers between employee and CEO
            if (excess > 0) {
                results.add(new ReportingLineDeviation(employee, excess));
            }
        }
        return results;
    }

    private int reportingDepth(Employee employee) {
        int depth = 0;
        Integer managerId = employee.getManagerId();
        while (managerId != null) {
            depth++;
            Employee manager = employees.get(managerId);
            if (manager == null) {
                break;
            }
            managerId = manager.getManagerId();
        }
        return depth;
    }

    private double averageSalary(List<Employee> employees) {
        return employees.stream()
                .mapToDouble(Employee::getSalary)
                .average()
                .orElse(0);
    }

    public static class SalaryDeviation {
        private final Employee employee;
        private final double amount;

        public SalaryDeviation(Employee employee, double amount) {
            this.employee = employee;
            this.amount = amount;
        }

        public Employee getEmployee() {
            return employee;
        }

        public double getAmount() {
            return amount;
        }
    }

    public static class ReportingLineDeviation {
        private final Employee employee;
        private final int excessLevels;

        public ReportingLineDeviation(Employee employee, int excessLevels) {
            this.employee = employee;
            this.excessLevels = excessLevels;
        }

        public Employee getEmployee() {
            return employee;
        }

        public int getExcessLevels() {
            return excessLevels;
        }
    }
}
