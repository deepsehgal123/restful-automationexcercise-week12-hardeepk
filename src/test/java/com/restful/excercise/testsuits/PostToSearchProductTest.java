package com.restful.excercise.testsuits;

import com.restful.excercise.constant.EndPoints;
import com.restful.excercise.testbase.TestBase;
import io.restassured.path.json.JsonPath;
import net.serenitybdd.junit.runners.SerenityRunner;
import net.serenitybdd.rest.SerenityRest;
import org.junit.Assert;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;

import java.util.List;
import java.util.Map;



    @RunWith(SerenityRunner.class)
    public class PostToSearchProductTest extends TestBase {
        static String response;

        @Before
        public void searchProductShouldReturnResults() {
            // Send POST request
            response = SerenityRest.given()
                    .header("Content-Type", "application/x-www-form-urlencoded")
                    .formParam("search_product", "tshirt")  // form parameter as in curl
                    .when()
                    .post(EndPoints.POST_SEARCH_PRODUCTS)
                    .then()
                    .statusCode(200)
                    .extract()
                    .asString();
        }

        @Test
        public void searchProductPositiveValidation() {
            // Parse JSON response
            JsonPath json = new JsonPath(response);

            // Validate responseCode exists
            Assert.assertNotNull("responseCode is missing in response", json.get("responseCode"));

            // Validate products array exists
            List<Object> products = json.getList("products");
            Assert.assertNotNull("Products array is missing in response", products);

            // Optional: ensure products array is not empty
            Assert.assertTrue("Products array should not be empty", products.size() > 0);

            // Optional: print response for debugging
            System.out.println(response);
        }

        @Test
        public void searchProductValidation() {
            String[] searchKeywords = {"tshirt", "t-shirt", "t shirt"};
            // Parse JSON response
            JsonPath json = new JsonPath(response);
            List<Map<String, Object>> products = json.getList("products");
            // Validate each product
            for (Map<String, Object> product : products) {
                // Check required fields
                Assert.assertNotNull("Product id is missing", product.get("id"));
                Assert.assertNotNull("Product name is missing", product.get("name"));
                Assert.assertNotNull("Product price is missing", product.get("price"));
                Assert.assertNotNull("Product brand is missing", product.get("brand"));
                Assert.assertNotNull("Product category is missing", product.get("category"));

                // Check product name contains any of the accepted keywords
                String productName = product.get("name").toString().toLowerCase();
                boolean matchesKeyword = false;
                for (String keyword : searchKeywords) {
                    if (productName.contains(keyword.toLowerCase())) {
                        matchesKeyword = true;
                        break;
                    }
                }
                Assert.assertTrue("Product name does not match search keywords: " + productName, matchesKeyword);
            }
        }

        @Test
        public void searchProductMissingParameterShouldReturnError() {
            // POST request without search_product parameter
            String response = SerenityRest.given()
                    .header("Content-Type", "application/x-www-form-urlencoded")
                    .when()
                    .post(EndPoints.POST_SEARCH_PRODUCTS)
                    .then()
                    .statusCode(200)
                    .extract()
                    .asString();

            JsonPath json = new JsonPath(response);

            // Validate responseCode exists and is appropriate
            Assert.assertNotNull("responseCode is missing", json.get("responseCode"));
            Assert.assertEquals("Expected error code for missing parameter", 400, (int) json.getInt("responseCode"));

            // Validate error message
            String message = json.getString("message");
            Assert.assertNotNull("Error message is missing", message);
            Assert.assertTrue("Unexpected error message", message.toLowerCase().contains("missing") ||
                    message.toLowerCase().contains("required"));

            System.out.println("Missing parameter response: " + response);
        }

        @Test
        public void searchProductEmptyValueShouldReturnError() {
            // POST request with empty search_product
            String response = SerenityRest.given()
                    .header("Content-Type", "application/x-www-form-urlencoded")
                    .formParam("search_product", "")
                    .when()
                    .post(EndPoints.POST_SEARCH_PRODUCTS)
                    .then()
                    .statusCode(200) // Some APIs return 200 with empty results
                    .extract()
                    .asString();

            JsonPath json = new JsonPath(response);

            // Validate responseCode exists
            Assert.assertNotNull("responseCode is missing", json.get("responseCode"));

            // Validate products array exists and is empty
            Assert.assertNotNull("Products array is missing", json.getList("products"));
            Assert.assertTrue("Products array should be empty for empty search", json.getList("products").isEmpty());

            System.out.println("Empty search response: " + response);
        }

    }

