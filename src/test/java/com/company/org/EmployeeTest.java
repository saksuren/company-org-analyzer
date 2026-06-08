package com.company.org;

import org.junit.Test;

import static org.junit.Assert.*;

public class EmployeeTest {

    @Test
    public void testGetFullName() {
        Employee employee = new Employee(1, "John", "Smith", 50000, null);
        assertEquals("John Smith", employee.getFullName());
    }

    @Test
    public void testCeoHasNoManager() {
        Employee ceo = new Employee(1, "Jane", "Doe", 100000, null);
        assertNull(ceo.getManagerId());
    }

    @Test
    public void testEmployeeHasManager() {
        Employee employee = new Employee(2, "Bob", "Jones", 50000, 1);
        assertEquals(Integer.valueOf(1), employee.getManagerId());
    }

    @Test
    public void testGetters() {
        Employee employee = new Employee(10, "Alice", "Wonder", 75000, 5);
        assertEquals(10, employee.getId());
        assertEquals("Alice", employee.getFirstName());
        assertEquals("Wonder", employee.getLastName());
        assertEquals(75000, employee.getSalary(), 0.01);
        assertEquals(Integer.valueOf(5), employee.getManagerId());
    }
}
