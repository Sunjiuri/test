package com.example;

import org.h2.jdbcx.JdbcDataSource;
import org.junit.Before;
import org.junit.Test;
import org.springframework.jdbc.core.namedparam.NamedParameterJdbcTemplate;

import java.time.LocalDate;

import static org.junit.Assert.*;

public class HelloControllerUnitTest {

    private HelloController controller;

    @Before
    public void setUp() {
        JdbcDataSource dataSource = new JdbcDataSource();
        dataSource.setURL("jdbc:h2:mem:testdb3;DB_CLOSE_DELAY=-1");
        dataSource.setUser("sa");
        dataSource.setPassword("");

        NamedParameterJdbcTemplate jdbcTemplate = new NamedParameterJdbcTemplate(dataSource);
        controller = new HelloController();
        controller.jdbcTemplate = jdbcTemplate;
    }

    @Test
    public void calc_shouldReturnCorrectAdditionResult() {
        HelloController.Result result = controller.calc(5, 7);

        assertNotNull(result);
        assertEquals(5, result.getLeft());
        assertEquals(7, result.getRight());
        assertEquals(12L, result.getAnswer());
    }

    @Test
    public void calc_shouldReturnZeroForZeros() {
        HelloController.Result result = controller.calc(0, 0);

        assertNotNull(result);
        assertEquals(0, result.getLeft());
        assertEquals(0, result.getRight());
        assertEquals(0L, result.getAnswer());
    }

    @Test
    public void calc_shouldSupportNegativeOperands() {
        HelloController.Result result = controller.calc(-10, 3);

        assertNotNull(result);
        assertEquals(-10, result.getLeft());
        assertEquals(3, result.getRight());
        assertEquals(-7L, result.getAnswer());
    }

    @Test
    public void calc_shouldHandleIntegerBoundaryWithoutException() {
        HelloController.Result result = controller.calc(Integer.MAX_VALUE, 0);

        assertNotNull(result);
        assertEquals(Integer.MAX_VALUE, result.getLeft());
        assertEquals(0, result.getRight());
        assertEquals((long) Integer.MAX_VALUE, result.getAnswer());
    }

    @Test
    public void lucky_shouldReturnDeterministicResultForSameName() {
        HelloController.LuckyResult first = controller.lucky("Sunjiuri");
        HelloController.LuckyResult second = controller.lucky("Sunjiuri");

        assertNotNull(first);
        assertNotNull(second);
        assertEquals("Sunjiuri", first.getName());
        assertEquals(first.getLuckyNumber(), second.getLuckyNumber());
        assertEquals(first.getLuckyColor(), second.getLuckyColor());
        assertEquals(first.getMission(), second.getMission());
        assertEquals(first.getChecksum(), second.getChecksum());
        assertEquals(LocalDate.now().toString(), first.getDate());
    }

    @Test
    public void lucky_shouldReturnValidRangeAndChecksum() {
        HelloController.LuckyResult result = controller.lucky("Dev");

        assertNotNull(result);
        assertTrue(result.getLuckyNumber() >= 1 && result.getLuckyNumber() <= 100);
        assertTrue(result.getChecksum() > 0);
        assertNotNull(result.getLuckyColor());
        assertNotNull(result.getMission());
    }

    @Test
    public void lucky_shouldHandleEmptyName() {
        HelloController.LuckyResult result = controller.lucky("");

        assertNotNull(result);
        assertEquals("", result.getName());
        assertTrue(result.getLuckyNumber() >= 1 && result.getLuckyNumber() <= 100);
        assertTrue(result.getChecksum() > 0);
        assertNotNull(result.getLuckyColor());
        assertNotNull(result.getMission());
    }

    @Test(expected = NullPointerException.class)
    public void lucky_shouldThrowExceptionWhenNameIsNull() {
        controller.lucky(null);
    }

    @Test
    public void mybatisSql_shouldKeepSpecialCharactersInKeyword() {
        HelloController.OrmSqlResult result = controller.mybatisSql("dev_%'x", 0);

        assertNotNull(result);
        assertEquals("mybatis", result.getEngine());
        assertTrue(result.getSql().contains("dev_%'x"));
    }

    @Test
    public void mybatisSql_shouldUseMybatisEngine() {
        HelloController.OrmSqlResult result = controller.mybatisSql("bot", 88);

        assertNotNull(result);
        assertEquals("mybatis", result.getEngine());
        assertTrue(result.getSql().toLowerCase().contains("from player"));
        assertTrue(result.getSql().toLowerCase().contains("score"));
    }

    @Test
    public void mybatisPlusSql_shouldUseMybatisPlusEngine() {
        HelloController.OrmSqlResult result = controller.mybatisPlusSql("bot", 88);

        assertNotNull(result);
        assertEquals("mybatis-plus", result.getEngine());
        assertTrue(result.getSql().toLowerCase().contains("from player"));
        assertTrue(result.getSql().toLowerCase().contains("order by"));
    }

    @Test
    public void mybatisPlusSql_shouldHandleNegativeMinScore() {
        HelloController.OrmSqlResult result = controller.mybatisPlusSql("dev", -1);

        assertNotNull(result);
        assertEquals("mybatis-plus", result.getEngine());
        assertTrue(result.getSql().toLowerCase().contains("from player"));
    }

    @Test
    public void mybatisFlexSql_shouldUseMybatisFlexEngine() {
        HelloController.OrmSqlResult result = controller.mybatisFlexSql("bot", 88);

        assertNotNull(result);
        assertEquals("mybatis-flex", result.getEngine());
        assertNotNull(result.getSql());
        assertTrue(result.getSql().trim().length() > 0);
    }

    @Test
    public void mybatisFlexSql_shouldHandleEmptyKeyword() {
        HelloController.OrmSqlResult result = controller.mybatisFlexSql("", 60);

        assertNotNull(result);
        assertEquals("mybatis-flex", result.getEngine());
        assertNotNull(result.getSql());
        assertTrue(result.getSql().trim().length() > 0);
    }
}
