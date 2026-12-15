package com.incomer.budget;

import org.junit.jupiter.api.Test;
import org.springframework.core.io.FileSystemResource;
import org.springframework.core.io.support.PropertiesLoaderUtils;

import java.io.IOException;
import java.util.Properties;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Reads the main file directly, because the one in src/test/resources replaces it in all other tests.
 */
class MainLoggingSettingsTest {

    private final Properties settings = PropertiesLoaderUtils.loadProperties(
            new FileSystemResource("src/main/resources/application.properties"));

    MainLoggingSettingsTest() throws IOException {
    }

    @Test
    void handledExceptionsAreNotLogged() {
        assertThat(settings).containsEntry("spring.mvc.log-resolved-exception", "false");
    }

    @Test
    void sqlParameterValuesAreNotLogged() {
        // Hibernate logs the values at TRACE, and a level set on a parent logger applies too
        assertThat(settings.stringPropertyNames())
                .filteredOn("logging.level.org.hibernate.orm.jdbc.bind"::startsWith)
                .allSatisfy(name -> assertThat(settings.getProperty(name)).isNotEqualToIgnoringCase("TRACE"));
    }
}
