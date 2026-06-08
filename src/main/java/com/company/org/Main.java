package com.company.org;

import java.io.IOException;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.List;
import java.util.Map;

/**
 * Main entry point for the organizational structure analyzer application. Reads employee data from a CSV file,
 * performs analysis to find underpaid and overpaid managers, as well as employees with excessively long reporting lines,
 * and prints the results to the console.
 */
public class Main {

    public static void main(String[] args) {
        if (args.length < 1) {
            System.err.println("Usage: java -jar org-analyzer.jar <path-to-csv-file>");
            System.exit(1);
        }

        Path filePath = Paths.get(args[0]);

        try {
            Map<Integer, Employee> employees = new EmployeeCsvParser().parse(filePath);
            OrgAnalyzer analyzer = new OrgAnalyzer(employees);

            printUnderpaidManagers(analyzer.findUnderpaidManagers());
            printOverpaidManagers(analyzer.findOverpaidManagers());
            printLongReportingLines(analyzer.findLongReportingLines());

        } catch (IOException e) {
            System.err.println("Error reading file: " + e.getMessage());
            System.exit(1);
        }
    }

    private static void printUnderpaidManagers(List<OrgAnalyzer.SalaryDeviation> underpaid) {
        System.out.println("Managers earning less than they should:");
        if (underpaid.isEmpty()) {
            System.out.println("  None");
        } else {
            for (OrgAnalyzer.SalaryDeviation deviation : underpaid) {
                System.out.printf("  %s earns %.2f less than expected%n",
                        deviation.getEmployee().getFullName(), deviation.getAmount());
            }
        }
        System.out.println();
    }

    private static void printOverpaidManagers(List<OrgAnalyzer.SalaryDeviation> overpaid) {
        System.out.println("Managers earning more than they should:");
        if (overpaid.isEmpty()) {
            System.out.println("  None");
        } else {
            for (OrgAnalyzer.SalaryDeviation deviation : overpaid) {
                System.out.printf("  %s earns %.2f more than expected%n",
                        deviation.getEmployee().getFullName(), deviation.getAmount());
            }
        }
        System.out.println();
    }

    private static void printLongReportingLines(List<OrgAnalyzer.ReportingLineDeviation> longLines) {
        System.out.println("Employees with too long reporting lines:");
        if (longLines.isEmpty()) {
            System.out.println("  None");
        } else {
            for (OrgAnalyzer.ReportingLineDeviation deviation : longLines) {
                System.out.printf("  %s has %d excess manager(s) in reporting line%n",
                        deviation.getEmployee().getFullName(), deviation.getExcessLevels());
            }
        }
        System.out.println();
    }
}
