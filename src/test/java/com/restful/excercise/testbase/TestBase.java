package com.restful.excercise.testbase;

import com.restful.excercise.constant.Path;
import io.restassured.RestAssured;
import org.junit.BeforeClass;

public class TestBase {

    @BeforeClass
    public static void setUp() {
        RestAssured.baseURI = "https://automationexercise.com";

        RestAssured.basePath = Path.SHOPPING;

    }

}


