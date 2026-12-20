package com.incomer.budget;

import org.junit.jupiter.api.Test;
import org.springframework.core.env.PropertiesPropertySource;
import org.springframework.core.io.FileSystemResource;
import org.springframework.core.io.support.PropertiesLoaderUtils;
import org.springframework.mock.env.MockEnvironment;

import java.io.IOException;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Reads the main file directly, because the one in src/test/resources replaces it in all other tests.
 */
class MainDatabaseSettingsTest {

    @Test
    void databaseSettingsComeFromTheMysqlVariables() throws IOException {
        MockEnvironment environment = new MockEnvironment()
                .withProperty("MYSQL_DATABASE", "test_database")
                .withProperty("MYSQL_USER", "test_user")
                .withProperty("MYSQL_PASSWORD", "test_password");
        environment.getPropertySources().addLast(new PropertiesPropertySource("main",
                PropertiesLoaderUtils.loadProperties(new FileSystemResource("src/main/resources/application.properties"))));

        assertThat(environment.getProperty("spring.datasource.url"))
                .startsWith("jdbc:mysql://localhost:3306/test_database?")
                .doesNotContain("username");
        assertThat(environment.getProperty("spring.datasource.username")).isEqualTo("test_user");
        assertThat(environment.getProperty("spring.datasource.password")).isEqualTo("test_password");
    }
}
