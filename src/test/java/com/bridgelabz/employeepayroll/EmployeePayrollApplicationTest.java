package com.bridgelabz.employeepayroll;

import ch.qos.logback.classic.Level;
import ch.qos.logback.classic.Logger;
import ch.qos.logback.classic.spi.ILoggingEvent;
import ch.qos.logback.core.read.ListAppender;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.slf4j.LoggerFactory;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.core.env.MapPropertySource;
import org.springframework.core.env.MutablePropertySources;
import org.springframework.core.env.PropertiesPropertySource;
import org.springframework.core.env.PropertySourcesPropertyResolver;

import java.io.IOException;
import java.io.InputStream;
import java.util.HashMap;
import java.util.Map;
import java.util.Properties;

import static org.junit.jupiter.api.Assertions.*;

class EmployeePayrollApplicationTest {

    @Test
    void testSpringBootApplicationAnnotationPresent() {
        assertTrue(
                EmployeePayrollApplication.class
                        .isAnnotationPresent(SpringBootApplication.class)
        );
    }

    @Test
    void testSlf4jLoggerExists() {
        Logger logger = (Logger) LoggerFactory.getLogger(
                EmployeePayrollApplication.class
        );

        assertNotNull(logger);
        assertEquals(
                EmployeePayrollApplication.class.getName(),
                logger.getName()
        );
    }

    @Test
    void testStartupLogMessage() {
        Logger logger = (Logger) LoggerFactory.getLogger(
                EmployeePayrollApplication.class
        );

        ListAppender<ILoggingEvent> appender =
                new ListAppender<>();

        appender.start();
        logger.addAppender(appender);

        try {
            EmployeePayrollApplication.logStartup();

            assertTrue(
                    appender.list.stream().anyMatch(event ->
                            event.getLevel() == Level.INFO &&
                                    event.getFormattedMessage().equals(
                                            "Employee Payroll App Started"
                                    )
                    )
            );
        } finally {
            logger.detachAppender(appender);
            appender.stop();
        }
    }

    @Nested
    class ApplicationConfigTests {

        private Properties loadProperties(String fileName)
                throws IOException {

            Properties properties = new Properties();

            try (InputStream input = EmployeePayrollApplicationTest.class
                    .getClassLoader()
                    .getResourceAsStream(fileName)) {

                assertNotNull(input,
                        "Configuration file not found: " + fileName);

                properties.load(input);
            }

            return properties;
        }

        @Test
        void testDefaultProfile() throws IOException {
            Properties properties =
                    loadProperties("application.properties");

            assertEquals(
                    "${SPRING_PROFILES_ACTIVE:dev}",
                    properties.getProperty("spring.profiles.active")
            );
        }

        @Test
        void testDevelopmentEnvironment() throws IOException {
            Properties properties =
                    loadProperties("application-dev.properties");

            assertEquals(
                    "DEV",
                    properties.getProperty("environment")
            );
        }

        @Test
        void testProductionEnvironment() throws IOException {
            Properties properties =
                    loadProperties("application-prod.properties");

            assertEquals(
                    "PROD",
                    properties.getProperty("environment")
            );
        }

        @Test
        void testDevelopmentLoggingLevel() throws IOException {
            Properties properties =
                    loadProperties("application-dev.properties");

            assertEquals(
                    "DEBUG",
                    properties.getProperty(
                            "logging.level.com.bridgelabz.employeepayroll"
                    )
            );
        }

        @Test
        void testProductionLoggingLevel() throws IOException {
            Properties properties =
                    loadProperties("application-prod.properties");

            assertEquals(
                    "INFO",
                    properties.getProperty(
                            "logging.level.com.bridgelabz.employeepayroll"
                    )
            );
        }

        @Test
        void testProductionFileLogging() throws IOException {
            Properties properties =
                    loadProperties("application-prod.properties");

            assertEquals(
                    "logs/employee-payroll.log",
                    properties.getProperty("logging.file.name")
            );
        }

        @Test
        void testDevelopmentConsolePattern() throws IOException {
            Properties properties =
                    loadProperties("application-dev.properties");

            assertTrue(
                    properties.getProperty("logging.pattern.console")
                            .contains("%logger{36}")
            );
        }

        @Test
        void testProductionFilePattern() throws IOException {
            Properties properties =
                    loadProperties("application-prod.properties");

            assertTrue(
                    properties.getProperty("logging.pattern.file")
                            .contains("%logger{36}")
            );
        }

        @Test
        void testDevelopmentSqlLogging() throws IOException {
            Properties properties =
                    loadProperties("application-dev.properties");

            assertEquals(
                    "true",
                    properties.getProperty("spring.jpa.show-sql")
            );
        }

        @Test
        void testProductionSqlLogging() throws IOException {
            Properties properties =
                    loadProperties("application-prod.properties");

            assertEquals(
                    "false",
                    properties.getProperty("spring.jpa.show-sql")
            );
        }
    }

    @Nested
    class DatabaseConfigTests {

        private Properties loadProperties() throws IOException {
            Properties props = new Properties();

            try (InputStream input = EmployeePayrollApplicationTest.class
                    .getClassLoader()
                    .getResourceAsStream("application.properties")) {

                assertNotNull(input, "application.properties not found");
                props.load(input);
            }

            return props;
        }

        private PropertySourcesPropertyResolver createResolver(
                Map<String, Object> environment
        ) throws IOException {

            MutablePropertySources sources =
                    new MutablePropertySources();

            sources.addLast(
                    new MapPropertySource("testEnvironment", environment)
            );

            sources.addLast(
                    new PropertiesPropertySource(
                            "applicationProperties",
                            loadProperties()
                    )
            );

            return new PropertySourcesPropertyResolver(sources);
        }

        @Test
        void testDatabaseDriver() throws IOException {
            Properties props = loadProperties();

            assertEquals(
                    "com.mysql.cj.jdbc.Driver",
                    props.getProperty("spring.datasource.driver-class-name")
            );
        }

        @Test
        void testDatabaseUrlUsesEnvironmentVariables()
                throws IOException {

            Properties props = loadProperties();

            String url = props.getProperty(
                    "spring.datasource.url"
            );

            assertTrue(url.contains("${MYSQL_HOST:localhost}"));
            assertTrue(url.contains("${MYSQL_PORT:3306}"));
            assertTrue(url.contains("${MYSQL_DATABASE:payroll_db}"));
        }

        @Test
        void testDefaultDatabaseConnection() throws IOException {

            PropertySourcesPropertyResolver resolver =
                    createResolver(new HashMap<>());

            assertEquals(
                    "jdbc:mysql://localhost:3306/payroll_db",
                    resolver.getProperty("spring.datasource.url")
            );

            assertEquals(
                    "payrolluser",
                    resolver.getProperty("spring.datasource.username")
            );
        }

        @Test
        void testCustomDatabaseEnvironmentVariables()
                throws IOException {

            Map<String, Object> env = new HashMap<>();

            env.put("MYSQL_HOST", "db.example.internal");
            env.put("MYSQL_PORT", "3307");
            env.put("MYSQL_DATABASE", "custom_payroll");
            env.put("PAYROLL_DB_USERNAME", "custom_user");

            PropertySourcesPropertyResolver resolver =
                    createResolver(env);

            assertEquals(
                    "jdbc:mysql://db.example.internal:3307/custom_payroll",
                    resolver.getProperty("spring.datasource.url")
            );

            assertEquals(
                    "custom_user",
                    resolver.getProperty("spring.datasource.username")
            );
        }

        @Test
        void testDatabasePasswordUsesEnvironmentVariable()
                throws IOException {

            Properties props = loadProperties();

            assertEquals(
                    "${PAYROLL_DB_PASSWORD}",
                    props.getProperty("spring.datasource.password")
            );
        }

        @Test
        void testDatabasePasswordResolution() throws IOException {

            Map<String, Object> env = Map.of(
                    "PAYROLL_DB_PASSWORD", "test-secret-only"
            );

            PropertySourcesPropertyResolver resolver =
                    createResolver(env);

            assertEquals(
                    "test-secret-only",
                    resolver.getProperty("spring.datasource.password")
            );
        }

        @Test
        void testJpaConfiguration() throws IOException {

            Properties props = loadProperties();

            assertEquals(
                    "update",
                    props.getProperty("spring.jpa.hibernate.ddl-auto")
            );
        }
    }
}
