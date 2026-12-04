package com.bridgelabz.employeepayroll.exception;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class EmployeePayrollExceptionTest {

    @Test
    void testIsRuntimeException() {
        EmployeePayrollException exception =
                new EmployeePayrollException("Employee not found");

        assertInstanceOf(RuntimeException.class, exception);
    }

    @Test
    void testMessageIsStored() {
        String message = "Employee not found with ID: 10";
        EmployeePayrollException exception =
                new EmployeePayrollException(message);

        assertEquals(message, exception.getMessage());
    }

    @Test
    void testThrowAndCatchPreservesMessage() {
        EmployeePayrollException thrown = assertThrows(
                EmployeePayrollException.class,
                () -> {
                    throw new EmployeePayrollException("Invalid payroll state");
                }
        );

        assertEquals("Invalid payroll state", thrown.getMessage());
    }
}
