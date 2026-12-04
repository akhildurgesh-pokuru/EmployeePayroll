
package com.bridgelabz.employeepayroll.controller;

import com.bridgelabz.employeepayroll.dto.EmployeePayrollDTO;
import com.bridgelabz.employeepayroll.model.EmployeePayrollData;
import com.bridgelabz.employeepayroll.service.EmployeePayrollService;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;

import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.validation.beanvalidation.LocalValidatorFactoryBean;

import java.util.List;

import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;
import static org.springframework.test.web.servlet.setup.MockMvcBuilders.*;

@ExtendWith(MockitoExtension.class)
class EmployeePayrollControllerTest {

    private MockMvc mockMvc;

    @Mock
    private EmployeePayrollService employeeService;

    @InjectMocks
    private EmployeePayrollController controller;

    @BeforeEach
    void setUp() {
        LocalValidatorFactoryBean validator =
                new LocalValidatorFactoryBean();

        validator.afterPropertiesSet();

        mockMvc = standaloneSetup(controller)
                .setValidator(validator)
                .build();
    }

    // Test 1: Create employee with valid details
    @Test
    void testCreateEmployeeWithValidData() throws Exception {

        when(employeeService.createEmployeePayrollData(any()))
                .thenReturn(new EmployeePayrollData(1, "Lisa", 2000));

        mockMvc.perform(post("/employeepayrollservice/create")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"name\":\"Lisa\",\"salary\":2000}"))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.data.name").value("Lisa"))
                .andExpect(jsonPath("$.data.salary").value(2000));

        verify(employeeService).createEmployeePayrollData(any());
    }

    // Test 2: Empty name
    @Test
    void testCreateEmployeeWithEmptyName() throws Exception {

        mockMvc.perform(post("/employeepayrollservice/create")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"name\":\"\",\"salary\":2000}"))
                .andExpect(status().isBadRequest());

        verifyNoInteractions(employeeService);
    }

    // Test 3: Lowercase first letter
    @Test
    void testCreateEmployeeWithLowercaseName() throws Exception {

        mockMvc.perform(post("/employeepayrollservice/create")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"name\":\"lisa\",\"salary\":2000}"))
                .andExpect(status().isBadRequest());

        verifyNoInteractions(employeeService);
    }

    // Test 4: Name shorter than 3 characters
    @Test
    void testCreateEmployeeWithShortName() throws Exception {

        mockMvc.perform(post("/employeepayrollservice/create")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"name\":\"Ma\",\"salary\":2000}"))
                .andExpect(status().isBadRequest());

        verifyNoInteractions(employeeService);
    }

    // Test 5: Salary less than 500
    @Test
    void testCreateEmployeeWithInvalidSalary() throws Exception {

        mockMvc.perform(post("/employeepayrollservice/create")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"name\":\"Lisa\",\"salary\":300}"))
                .andExpect(status().isBadRequest());

        verifyNoInteractions(employeeService);
    }

    // Test 6: Update employee with valid details
    @Test
    void testUpdateEmployeeWithValidData() throws Exception {

        when(employeeService.updateEmployeePayrollData(
                eq(1), any(EmployeePayrollDTO.class)))
                .thenReturn(new EmployeePayrollData(1, "Mark", 5000));

        mockMvc.perform(put("/employeepayrollservice/update/1")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"name\":\"Mark\",\"salary\":5000}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.name").value("Mark"))
                .andExpect(jsonPath("$.data.salary").value(5000));

        verify(employeeService).updateEmployeePayrollData(
                eq(1), any(EmployeePayrollDTO.class));
    }

    // Test 7: Update with invalid name
    @Test
    void testUpdateEmployeeWithInvalidName() throws Exception {

        mockMvc.perform(put("/employeepayrollservice/update/1")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"name\":\"ma\",\"salary\":2000}"))
                .andExpect(status().isBadRequest());

        verifyNoInteractions(employeeService);
    }

    // Test 8: Update with invalid salary
    @Test
    void testUpdateEmployeeWithInvalidSalary() throws Exception {

        mockMvc.perform(put("/employeepayrollservice/update/1")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"name\":\"Mark\",\"salary\":100}"))
                .andExpect(status().isBadRequest());

        verifyNoInteractions(employeeService);
    }

    // Test 9: Minimum valid salary boundary
    @Test
    void testCreateEmployeeWithMinimumSalary() throws Exception {

        when(employeeService.createEmployeePayrollData(any()))
                .thenReturn(new EmployeePayrollData(2, "Lisa", 500));

        mockMvc.perform(post("/employeepayrollservice/create")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"name\":\"Lisa\",\"salary\":500}"))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.data.salary").value(500));

        verify(employeeService).createEmployeePayrollData(any());
    }

    // Test 10: Get employee by ID
    @Test
    void testGetEmployeeById() throws Exception {

        when(employeeService.getEmployeePayrollDataById(1))
                .thenReturn(new EmployeePayrollData(1, "Lisa", 2000));

        mockMvc.perform(get("/employeepayrollservice/get/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.message")
                        .value("Employee Payroll Data Retrieved Successfully"))
                .andExpect(jsonPath("$.data.employeeId").value(1))
                .andExpect(jsonPath("$.data.name").value("Lisa"))
                .andExpect(jsonPath("$.data.salary").value(2000));

        verify(employeeService).getEmployeePayrollDataById(1);
    }

    // Test 11: Get all employees
    @Test
    void testGetAllEmployees() throws Exception {

        when(employeeService.getAllEmployeePayrollData())
                .thenReturn(List.of(
                        new EmployeePayrollData(1, "Lisa", 2000),
                        new EmployeePayrollData(2, "Mark", 5000)
                ));

        mockMvc.perform(get("/employeepayrollservice/"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.message")
                        .value("All Employee Payroll Data Retrieved Successfully"))
                .andExpect(jsonPath("$.data.length()").value(2))
                .andExpect(jsonPath("$.data[0].name").value("Lisa"))
                .andExpect(jsonPath("$.data[1].name").value("Mark"));

        verify(employeeService).getAllEmployeePayrollData();
    }

    // Test 12: Delete employee by ID
    @Test
    void testDeleteEmployeeById() throws Exception {

        when(employeeService.deleteEmployeePayrollData(1))
                .thenReturn(new EmployeePayrollData(1, "Lisa", 2000));

        mockMvc.perform(delete("/employeepayrollservice/delete/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.message")
                        .value("Deleted Employee Payroll Data Successfully"))
                .andExpect(jsonPath("$.data.employeeId").value(1))
                .andExpect(jsonPath("$.data.name").value("Lisa"));

        verify(employeeService).deleteEmployeePayrollData(1);
    }
}
