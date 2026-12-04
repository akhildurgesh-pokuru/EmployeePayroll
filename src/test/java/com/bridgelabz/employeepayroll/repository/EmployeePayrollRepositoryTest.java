package com.bridgelabz.employeepayroll.repository;

import org.junit.jupiter.api.Test;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

import static org.junit.jupiter.api.Assertions.*;

class EmployeePayrollRepositoryTest {

    private static final Path REPOSITORY_SOURCE = Path.of(
            "src/main/java/com/bridgelabz/employeepayroll/repository/EmployeePayrollRepository.java"
    );

    @Test
    void testRepositorySourceFileExists() {
        assertTrue(Files.exists(REPOSITORY_SOURCE));
        assertTrue(Files.isRegularFile(REPOSITORY_SOURCE));
    }

    @Test
    void testRepositoryIsCurrentlyEmptyPlaceholder() throws IOException {
        assertEquals(0L, Files.size(REPOSITORY_SOURCE));
        assertThrows(
                ClassNotFoundException.class,
                () -> Class.forName(
                        "com.bridgelabz.employeepayroll.repository.EmployeePayrollRepository"
                )
        );
    }
}
