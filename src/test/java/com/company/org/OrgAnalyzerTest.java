package com.company.org;

import org.junit.Test;

import java.util.*;

import static org.junit.Assert.*;

public class OrgAnalyzerTest {

    // Helper to build employee maps easily
    private Map<Integer, Employee> buildEmployeeMap(Employee... employees) {
        Map<Integer, Employee> map = new LinkedHashMap<>();
        for (Employee e : employees) {
            map.put(e.getId(), e);
        }
        return map;
    }

    // --- Underpaid manager tests ---

    @Test
    public void testManagerEarningExactly20PercentMoreIsNotUnderpaid() {
        // Subordinate earns 50000, 20% more = 60000
        Map<Integer, Employee> employees = buildEmployeeMap(
                new Employee(1, "CEO", "Boss", 60000, null),
                new Employee(2, "Sub", "One", 50000, 1)
        );

        OrgAnalyzer analyzer = new OrgAnalyzer(employees);
        List<OrgAnalyzer.SalaryDeviation> underpaid = analyzer.findUnderpaidManagers();

        assertTrue(underpaid.isEmpty());
    }

    @Test
    public void testManagerEarningLessThan20PercentMoreIsUnderpaid() {
        // Subordinates average salary: (40000 + 50000) / 2 = 45000
        // 20% more = 54000, manager earns 50000 -> underpaid by 4000
        Map<Integer, Employee> employees = buildEmployeeMap(
                new Employee(1, "CEO", "Boss", 50000, null),
                new Employee(2, "Sub", "One", 40000, 1),
                new Employee(3, "Sub", "Two", 50000, 1)
        );

        OrgAnalyzer analyzer = new OrgAnalyzer(employees);
        List<OrgAnalyzer.SalaryDeviation> underpaid = analyzer.findUnderpaidManagers();

        assertEquals(1, underpaid.size());
        assertEquals(1, underpaid.get(0).getEmployee().getId());
        assertEquals(4000, underpaid.get(0).getAmount(), 0.01);
    }

    // --- Overpaid manager tests ---

    @Test
    public void testManagerEarningExactly50PercentMoreIsNotOverpaid() {
        // Subordinate earns 40000, 50% more = 60000
        Map<Integer, Employee> employees = buildEmployeeMap(
                new Employee(1, "CEO", "Boss", 60000, null),
                new Employee(2, "Sub", "One", 40000, 1)
        );

        OrgAnalyzer analyzer = new OrgAnalyzer(employees);
        List<OrgAnalyzer.SalaryDeviation> overpaid = analyzer.findOverpaidManagers();

        assertTrue(overpaid.isEmpty());
    }

    @Test
    public void testManagerEarningMoreThan50PercentMoreIsOverpaid() {
        // Subordinate earns 40000, 50% more = 60000, manager earns 70000 -> overpaid by 10000
        Map<Integer, Employee> employees = buildEmployeeMap(
                new Employee(1, "CEO", "Boss", 70000, null),
                new Employee(2, "Sub", "One", 40000, 1)
        );

        OrgAnalyzer analyzer = new OrgAnalyzer(employees);
        List<OrgAnalyzer.SalaryDeviation> overpaid = analyzer.findOverpaidManagers();

        assertEquals(1, overpaid.size());
        assertEquals(1, overpaid.get(0).getEmployee().getId());
        assertEquals(10000, overpaid.get(0).getAmount(), 0.01);
    }

    // --- Reporting line tests ---

    @Test
    public void testDepthOf4ManagersIsNotTooLong() {
        // Chain: CEO -> M1 -> M2 -> M3 -> M4 -> Employee
        // Depth is 5 which exceeds MAX_REPORTING_DEPTH of 4 -> excess of 1
        Map<Integer, Employee> employees = buildEmployeeMap(
                new Employee(1, "CEO", "Top", 100000, null),
                new Employee(2, "M1", "A", 80000, 1),
                new Employee(3, "M2", "B", 70000, 2),
                new Employee(4, "M3", "C", 60000, 3),
                new Employee(5, "M4", "D", 50000, 4),
                new Employee(6, "Emp", "E", 40000, 5)
        );

        OrgAnalyzer analyzer = new OrgAnalyzer(employees);
        List<OrgAnalyzer.ReportingLineDeviation> longLines = analyzer.findLongReportingLines();

        assertEquals(1, longLines.size());
        assertEquals(6, longLines.get(0).getEmployee().getId());
        assertEquals(1, longLines.get(0).getExcessLevels());
    }

    @Test
    public void testDepthOf5ManagersIsTooLong() {
        // Chain: CEO -> M1 -> M2 -> M3 -> M4 -> M5 -> Employee
        // Depth is 6 which exceeds MAX_REPORTING_DEPTH of 4 -> excess of 2
        Map<Integer, Employee> employees = buildEmployeeMap(
                new Employee(1, "CEO", "Top", 100000, null),
                new Employee(2, "M1", "A", 80000, 1),
                new Employee(3, "M2", "B", 70000, 2),
                new Employee(4, "M3", "C", 60000, 3),
                new Employee(5, "M4", "D", 50000, 4),
                new Employee(6, "M5", "E", 40000, 5),
                new Employee(7, "Emp", "F", 30000, 6)
        );

        OrgAnalyzer analyzer = new OrgAnalyzer(employees);
        List<OrgAnalyzer.ReportingLineDeviation> longLines = analyzer.findLongReportingLines();

        // M5 (depth 5, excess 1) and Emp (depth 6, excess 2) both flagged
        assertEquals(2, longLines.size());
    }

    @Test
    public void testCeoHasNoReportingLineIssue() {
        Map<Integer, Employee> employees = buildEmployeeMap(
                new Employee(1, "CEO", "Top", 100000, null)
        );

        OrgAnalyzer analyzer = new OrgAnalyzer(employees);
        List<OrgAnalyzer.ReportingLineDeviation> longLines = analyzer.findLongReportingLines();

        assertTrue(longLines.isEmpty());
    }

    // --- Integration-style test with sample data ---

    @Test
    public void testSampleDataFromRequirements() {
        // Given data:
        // 123,Joe,Doe,60000,       (CEO)
        // 124,Martin,Chekov,45000,123
        // 125,Bob,Ronstad,47000,123
        // 300,Alice,Hasacat,50000,124
        // 305,Brett,Hardleaf,34000,300
        Map<Integer, Employee> employees = buildEmployeeMap(
                new Employee(123, "Joe", "Doe", 60000, null),
                new Employee(124, "Martin", "Chekov", 45000, 123),
                new Employee(125, "Bob", "Ronstad", 47000, 123),
                new Employee(300, "Alice", "Hasacat", 50000, 124),
                new Employee(305, "Brett", "Hardleaf", 34000, 300)
        );

        OrgAnalyzer analyzer = new OrgAnalyzer(employees);

        // Joe's subordinates: Martin(45000), Bob(47000) -> avg = 46000
        // 20% more = 55200. Joe earns 60000 -> not underpaid
        // 50% more = 69000. Joe earns 60000 -> not overpaid
        List<OrgAnalyzer.SalaryDeviation> underpaid = analyzer.findUnderpaidManagers();
        List<OrgAnalyzer.SalaryDeviation> overpaid = analyzer.findOverpaidManagers();

        // Martin's subordinates: Alice(50000) -> avg = 50000
        // 20% more = 60000. Martin earns 45000 -> underpaid by 15000
        assertTrue(underpaid.stream().anyMatch(d -> d.getEmployee().getId() == 124));

        // Alice's subordinates: Brett(34000) -> avg = 34000
        // 50% more = 51000. Alice earns 50000 -> not overpaid
        // 20% more = 40800. Alice earns 50000 -> not underpaid
        assertFalse(underpaid.stream().anyMatch(d -> d.getEmployee().getId() == 300));
        assertFalse(overpaid.stream().anyMatch(d -> d.getEmployee().getId() == 300));

        // Reporting lines: deepest is Brett -> Alice -> Martin -> Joe (CEO)
        // Brett has 2 managers between him and CEO (Alice, Martin) -> not too long
        List<OrgAnalyzer.ReportingLineDeviation> longLines = analyzer.findLongReportingLines();
        assertTrue(longLines.isEmpty());
    }

    @Test
    public void testEmployeeWithNoSubordinatesIsNotAnalyzedForSalary() {
        Map<Integer, Employee> employees = buildEmployeeMap(
                new Employee(1, "CEO", "Top", 100000, null),
                new Employee(2, "Leaf", "Worker", 30000, 1)
        );

        OrgAnalyzer analyzer = new OrgAnalyzer(employees);

        // Leaf has no subordinates, so should not appear in salary analysis
        // CEO has one subordinate earning 30000; 20% more = 36000; CEO earns 100000 -> check overpaid
        // 50% more = 45000; CEO earns 100000 -> overpaid by 55000
        List<OrgAnalyzer.SalaryDeviation> overpaid = analyzer.findOverpaidManagers();
        assertEquals(1, overpaid.size());
        assertEquals(1, overpaid.get(0).getEmployee().getId());
        assertEquals(55000, overpaid.get(0).getAmount(), 0.01);
    }
}
