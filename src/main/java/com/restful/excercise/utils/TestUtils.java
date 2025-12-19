package com.restful.excercise.utils;


import io.restassured.path.json.JsonPath;

import java.util.Random;

public class TestUtils {

    public static String getRandomValue(){
        Random random = new Random();
        int randomInt = random.nextInt(100000);
        return Integer.toString(randomInt);
    }
    public static JsonPath toJsonPath(String response) {
        String cleanJson = response
                .replaceAll("(?s).*<body>", "")
                .replaceAll("</body>.*", "")
                .trim();
        return new JsonPath(cleanJson);
    }
}