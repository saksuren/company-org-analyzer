package com.company.org;

import org.junit.Test;

import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.util.Map;

import static org.junit.Assert.*;

public class EmployeeCsvParserTest {

    private final EmployeeCsvParser parser = new EmployeeCsvParser();

    @Test
    public void testParseValidCsv() throws IOException {
        String csv = "Id,firstName,lastName,salary,managerId\n" +
                "123,Joe,Doe,60000,\n" +
                "124,Martin,Chekov,45000,123\n";

        Map<Integer, Employee> employees = parse(csv);

        assertEquals(2, employees.size());

        Employee ceo = employees.get(123);
        assertNotNull(ceo);
        assertEquals("Joe", ceo.getFirstName());
        assertEquals("Doe", ceo.getLastName());
        assertEquals(60000, ceo.getSalary(), 0.01);
        assertNull(ceo.getManagerId());

        Employee subordinate = employees.get(124);
        assertNotNull(subordinate);
        assertEquals("Martin", subordinate.getFirstName());
        assertEquals(Integer.valueOf(123), subordinate.getManagerId());
    }

    @Test
    public void testParseEmptyFile() throws IOException {
        String csv = "Id,firstName,lastName,salary,managerId\n";
        Map<Integer, Employee> employees = parse(csv);
        assertTrue(employees.isEmpty());
    }

    @Test
    public void testParseSkipsBlankLines() throws IOException {
        String csv = "Id,firstName,lastName,salary,managerId\n" +
                "1,A,B,50000,\n" +
                "\n" +
                "2,C,D,40000,1\n";

        Map<Integer, Employee> employees = parse(csv);
        assertEquals(2, employees.size());
    }

    @Test(expected = IllegalArgumentException.class)
    public void testParseMalformedLineThrows() throws IOException {
        String csv = "Id,firstName,lastName,salary,managerId\n" +
                "bad,data\n";
        parse(csv);
    }

    private Map<Integer, Employee> parse(String csv) throws IOException {
        InputStream stream = new ByteArrayInputStream(csv.getBytes(StandardCharsets.UTF_8));
        return parser.parse(stream);
    }
}
