package com.bridgelabz.employeepayroll.model;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class EmployeePayrollDataTest {

    @Test
    void testNoArgsConstructorAndSetters() {
        EmployeePayrollData employee = new EmployeePayrollData();

        employee.setEmployeeId(1);
        employee.setName("Lisa");
        employee.setSalary(2000);

        assertEquals(1, employee.getEmployeeId());
        assertEquals("Lisa", employee.getName());
        assertEquals(2000, employee.getSalary());
    }

    @Test
    void testAllArgsConstructor() {
        EmployeePayrollData employee =
                new EmployeePayrollData(2, "Mark", 5000);

        assertEquals(2, employee.getEmployeeId());
        assertEquals("Mark", employee.getName());
        assertEquals(5000, employee.getSalary());
    }

    @Test
    void testEqualsAndHashCode() {
        EmployeePayrollData employee1 =
                new EmployeePayrollData(1, "Lisa", 2000);
        EmployeePayrollData employee2 =
                new EmployeePayrollData(1, "Lisa", 2000);
        EmployeePayrollData employee3 =
                new EmployeePayrollData(2, "Mark", 5000);

        assertEquals(employee1, employee2);
        assertEquals(employee1.hashCode(), employee2.hashCode());
        assertNotEquals(employee1, employee3);
    }

    @Test
    void testToString() {
        EmployeePayrollData employee =
                new EmployeePayrollData(1, "Lisa", 2000);

        String result = employee.toString();
        assertTrue(result.contains("1"));
        assertTrue(result.contains("Lisa"));
        assertTrue(result.contains("2000"));
    }
}
