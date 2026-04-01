package com.example;

import net.sf.log4jdbc.sql.jdbcapi.DataSourceSpy;
import org.junit.Test;
import org.springframework.boot.autoconfigure.jdbc.DataSourceProperties;

import javax.sql.DataSource;
import java.sql.Connection;

import static org.junit.Assert.*;

public class AppConfigTest {

    @Test
    public void realDataSource_shouldBuildConfiguredDataSource() throws Exception {
        DataSourceProperties properties = new DataSourceProperties();
        properties.setUrl("jdbc:h2:mem:testdb;DB_CLOSE_DELAY=-1");
        properties.setUsername("sa");
        properties.setPassword("");
        properties.setDriverClassName("org.h2.Driver");

        AppConfig config = new AppConfig();
        config.dataSourceProperties = properties;

        DataSource dataSource = config.realDataSource();
        assertNotNull(dataSource);

        try (Connection connection = dataSource.getConnection()) {
            assertFalse(connection.isClosed());
        }
    }

    @Test
    public void dataSource_shouldWrapRealDataSourceWithSpy() {
        DataSourceProperties properties = new DataSourceProperties();
        properties.setUrl("jdbc:h2:mem:testdb2;DB_CLOSE_DELAY=-1");
        properties.setUsername("sa");
        properties.setPassword("");

        AppConfig config = new AppConfig();
        config.dataSourceProperties = properties;

        DataSource dataSource = config.dataSource();
        assertNotNull(dataSource);
        assertTrue(dataSource instanceof DataSourceSpy);
    }
}
