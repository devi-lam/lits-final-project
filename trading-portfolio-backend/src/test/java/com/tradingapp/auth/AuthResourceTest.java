package com.tradingapp.auth;

import io.quarkus.test.junit.QuarkusTest;
import org.junit.jupiter.api.Test;

import static io.restassured.RestAssured.given;
import static org.hamcrest.Matchers.is;

@QuarkusTest
class AuthResourceTest {
    @Test
    void registerReturnsCreatedForValidRequest() {
        given()
                .contentType("application/json")
                .body("""
                        {
                          "email": "register-test@example.com",
                          "password": "StrongPass123",
                          "fullName": "Register Test"
                        }
                        """)
                .when()
                .post("/api/auth/register")
                .then()
                .statusCode(201)
                .body("email", is("register-test@example.com"));
    }

    @Test
    void registerReturnsBadRequestForInvalidRequest() {
        given()
                .contentType("application/json")
                .body("""
                        {
                          "email": "",
                          "password": "short",
                          "fullName": ""
                        }
                        """)
                .when()
                .post("/api/auth/register")
                .then()
                .statusCode(400);
    }
}