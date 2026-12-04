package com.bridgelabz.employeepayroll.exception;

import com.bridgelabz.employeepayroll.controller.EmployeePayrollController;
import com.bridgelabz.employeepayroll.model.EmployeePayrollData;
import com.bridgelabz.employeepayroll.service.EmployeePayrollService;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.validation.beanvalidation.LocalValidatorFactoryBean;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;
import static org.springframework.test.web.servlet.setup.MockMvcBuilders.standaloneSetup;

class EmployeePayrollExceptionHandlerTest {

    @Nested
    @ExtendWith(MockitoExtension.class)
    class ValidationExceptionHandlerTests {

        private MockMvc mockMvc;

        @Mock
        private EmployeePayrollService employeeService;

        @BeforeEach
        void setUp() {
            EmployeePayrollController controller =
                    new EmployeePayrollController(employeeService);

            LocalValidatorFactoryBean validator =
                    new LocalValidatorFactoryBean();
            validator.afterPropertiesSet();

            mockMvc = standaloneSetup(controller)
                    .setValidator(validator)
                    .setControllerAdvice(
                            new EmployeePayrollExceptionHandler()
                    )
                    .build();
        }

        @Test
        void testInvalidNameReturnsFriendlyError() throws Exception {
            mockMvc.perform(post("/employeepayrollservice/create")
                            .contentType(MediaType.APPLICATION_JSON)
                            .content("{\"name\":\"ma\",\"salary\":2000}"))
                    .andExpect(status().isBadRequest())
                    .andExpect(jsonPath("$.message")
                            .value("Validation failed"))
                    .andExpect(jsonPath("$.data.name")
                            .value("Employee name Invalid"));

            verifyNoInteractions(employeeService);
        }

        @Test
        void testInvalidSalaryReturnsFriendlyError() throws Exception {
            mockMvc.perform(post("/employeepayrollservice/create")
                            .contentType(MediaType.APPLICATION_JSON)
                            .content("{\"name\":\"Lisa\",\"salary\":300}"))
                    .andExpect(status().isBadRequest())
                    .andExpect(jsonPath("$.data.salary")
                            .value("Min Wage should be more than or equal to 500"));

            verifyNoInteractions(employeeService);
        }

        @Test
        void testMultipleValidationErrors() throws Exception {
            mockMvc.perform(post("/employeepayrollservice/create")
                            .contentType(MediaType.APPLICATION_JSON)
                            .content("{\"name\":\"ma\",\"salary\":100}"))
                    .andExpect(status().isBadRequest())
                    .andExpect(jsonPath("$.message")
                            .value("Validation failed"))
                    .andExpect(jsonPath("$.data.name").exists())
                    .andExpect(jsonPath("$.data.salary").exists());

            verifyNoInteractions(employeeService);
        }

        @Test
        void testUpdateValidationError() throws Exception {
            mockMvc.perform(put("/employeepayrollservice/update/1")
                            .contentType(MediaType.APPLICATION_JSON)
                            .content("{\"name\":\"mark\",\"salary\":300}"))
                    .andExpect(status().isBadRequest())
                    .andExpect(jsonPath("$.data.name").exists())
                    .andExpect(jsonPath("$.data.salary").exists());

            verifyNoInteractions(employeeService);
        }

        @Test
        void testValidEmployeeDoesNotTriggerHandler() throws Exception {
            when(employeeService.createEmployeePayrollData(any()))
                    .thenReturn(new EmployeePayrollData(1, "Lisa", 2000));

            mockMvc.perform(post("/employeepayrollservice/create")
                            .contentType(MediaType.APPLICATION_JSON)
                            .content("{\"name\":\"Lisa\",\"salary\":2000}"))
                    .andExpect(status().isCreated())
                    .andExpect(jsonPath("$.data.name").value("Lisa"));

            verify(employeeService).createEmployeePayrollData(any());
        }
    }

    @Nested
    class EmployeeNotFoundHandlerTests {

        private MockMvc mockMvc;

        @BeforeEach
        void setUp() {
            EmployeePayrollService service =
                    new EmployeePayrollService();

            EmployeePayrollController controller =
                    new EmployeePayrollController(service);

            mockMvc = standaloneSetup(controller)
                    .setControllerAdvice(
                            new EmployeePayrollExceptionHandler()
                    )
                    .build();
        }

        @Test
        void testGetEmployeeNotFound() throws Exception {
            mockMvc.perform(get("/employeepayrollservice/get/999"))
                    .andExpect(status().isNotFound())
                    .andExpect(jsonPath("$.message")
                            .value("Employee not found"))
                    .andExpect(jsonPath("$.data")
                            .value("Employee not found with ID: 999"));
        }

        @Test
        void testUpdateEmployeeNotFound() throws Exception {
            mockMvc.perform(put("/employeepayrollservice/update/999")
                            .contentType(MediaType.APPLICATION_JSON)
                            .content("{\"name\":\"Lisa\",\"salary\":2000}"))
                    .andExpect(status().isNotFound())
                    .andExpect(jsonPath("$.message")
                            .value("Employee not found"));
        }

        @Test
        void testDeleteEmployeeNotFound() throws Exception {
            mockMvc.perform(delete("/employeepayrollservice/delete/999"))
                    .andExpect(status().isNotFound())
                    .andExpect(jsonPath("$.data")
                            .value("Employee not found with ID: 999"));
        }

        @Test
        void testGetExistingEmployee() throws Exception {
            mockMvc.perform(post("/employeepayrollservice/create")
                            .contentType(MediaType.APPLICATION_JSON)
                            .content("{\"name\":\"Lisa\",\"salary\":2000}"))
                    .andExpect(status().isCreated());

            mockMvc.perform(get("/employeepayrollservice/get/1"))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.data.name").value("Lisa"));
        }

        @Test
        void testDeleteExistingEmployee() throws Exception {
            mockMvc.perform(post("/employeepayrollservice/create")
                            .contentType(MediaType.APPLICATION_JSON)
                            .content("{\"name\":\"Mark\",\"salary\":5000}"))
                    .andExpect(status().isCreated());

            mockMvc.perform(delete("/employeepayrollservice/delete/1"))
                    .andExpect(status().isOk());

            mockMvc.perform(get("/employeepayrollservice/get/1"))
                    .andExpect(status().isNotFound());
        }
    }
}
