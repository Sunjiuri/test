package com.example;

import com.jayway.restassured.RestAssured;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.test.IntegrationTest;
import org.springframework.boot.test.SpringApplicationConfiguration;
import org.springframework.test.context.junit4.SpringJUnit4ClassRunner;
import org.springframework.test.context.web.WebAppConfiguration;

import static com.jayway.restassured.RestAssured.given;
import static com.jayway.restassured.RestAssured.when;
import static org.hamcrest.CoreMatchers.is;
import static org.hamcrest.Matchers.greaterThanOrEqualTo;
import static org.hamcrest.Matchers.lessThanOrEqualTo;
import static org.hamcrest.Matchers.notNullValue;

@RunWith(SpringJUnit4ClassRunner.class)
@SpringApplicationConfiguration(classes = App.class)
@WebAppConfiguration
@IntegrationTest({"server.port:0",
        "spring.datasource.url:jdbc:h2:mem:demo;DB_CLOSE_ON_EXIT=FALSE"})
public class HelloControllerTest {
    @Value("${local.server.port}")
    int port;

    @Before
    public void setUp() throws Exception {
        RestAssured.port = port;
    }

    @Test
    public void testHello() throws Exception {
        when().get("/").then()
                .body(is("Hello World!"));
    }

    @Test
    public void testCalc() throws Exception {
        given().param("left", 100)
                .param("right", 200)
                .get("/calc")
                .then()
                .body("left", is(100))
                .body("right", is(200))
                .body("answer", is(300));
    }

    @Test
    public void testCalcWithNegativeNumber() throws Exception {
        given().param("left", -3)
                .param("right", 5)
                .get("/calc")
                .then()
                .body("left", is(-3))
                .body("right", is(5))
                .body("answer", is(2));
    }

    @Test
    public void testCalcMissingRequiredParamShouldReturnBadRequest() throws Exception {
        given().param("left", 10)
                .get("/calc")
                .then()
                .statusCode(400);
    }

    @Test
    public void testLucky() throws Exception {
        given().param("name", "Sunjiuri")
                .get("/lucky")
                .then()
                .body("name", is("Sunjiuri"))
                .body("luckyNumber", greaterThanOrEqualTo(1))
                .body("luckyNumber", lessThanOrEqualTo(100))
                .body("luckyColor", notNullValue())
                .body("mission", notNullValue())
                .body("checksum", greaterThanOrEqualTo(1))
                .body("date", notNullValue());
    }

            @Test
            public void testLuckyWithoutNameShouldUseDefaultValue() throws Exception {
            when().get("/lucky").then()
                .body("name", is("Coder"))
                .body("luckyNumber", greaterThanOrEqualTo(1))
                .body("luckyNumber", lessThanOrEqualTo(100))
                .body("luckyColor", notNullValue())
                .body("mission", notNullValue())
                .body("checksum", greaterThanOrEqualTo(1))
                .body("date", notNullValue());
            }

            @Test
            public void testOrmSqlWithSpecialKeyword() throws Exception {
            given().param("keyword", "dev_%'x")
                .param("minScore", 0)
                .get("/orm/sql/mybatis")
                .then()
                .statusCode(200)
                .body("engine", is("mybatis"))
                .body("sql", notNullValue());

            given().param("keyword", "dev_%'x")
                .param("minScore", 0)
                .get("/orm/sql/mybatis-plus")
                .then()
                .statusCode(200)
                .body("engine", is("mybatis-plus"))
                .body("sql", notNullValue());

            given().param("keyword", "dev_%'x")
                .param("minScore", 0)
                .get("/orm/sql/mybatis-flex")
                .then()
                .statusCode(200)
                .body("engine", is("mybatis-flex"))
                .body("sql", notNullValue());
            }
}