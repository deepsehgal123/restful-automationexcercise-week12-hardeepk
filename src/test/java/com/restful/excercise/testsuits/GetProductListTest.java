package com.restful.excercise.testsuits;

import com.restful.excercise.constant.EndPoints;
import com.restful.excercise.testbase.TestBase;
import com.restful.excercise.utils.TestUtils;
import io.restassured.path.json.JsonPath;
import net.serenitybdd.junit.runners.SerenityRunner;
import net.serenitybdd.rest.SerenityRest;
import org.junit.Assert;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;

import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;


    @RunWith(SerenityRunner.class)
    public class GetProductListTest extends TestBase {

        private JsonPath jsonPath;

        @Before
        public void getProductsList() {
            String response = SerenityRest.given()
                    .when()
                    .get(EndPoints.GET_PRODUCTS_LIST)
                    .then()
                    .log().all()
                    .statusCode(200)
                    .extract()
                    .asString();

            jsonPath = TestUtils.toJsonPath(response);
        }

        // ------------------- Tests -------------------

        @Test
        public void validateProductsListExistsAndNotEmpty() {
            List<Object> products = jsonPath.getList("products");

            Assert.assertNotNull("Products array is null", products);
            Assert.assertFalse("Products array is empty", products.isEmpty());
        }

        @Test
        public void validateProductResponseTypes() {
            List<Map<String, Object>> products = jsonPath.getList("products");

            for (Map<String, Object> product : products) {
                Assert.assertTrue(product.get("id") instanceof Integer);
                Assert.assertTrue(product.get("name") instanceof String);
                Assert.assertTrue(product.get("price") instanceof String);
                Assert.assertTrue(product.get("brand") instanceof String);

                Map<String, Object> category = (Map<String, Object>) product.get("category");
                Assert.assertNotNull("Category is null", category);

                Map<String, Object> usertype = (Map<String, Object>) category.get("usertype");
                Assert.assertNotNull("Usertype is null", usertype);

                Assert.assertTrue(usertype.get("usertype") instanceof String);
                Assert.assertTrue(category.get("category") instanceof String);
            }
        }

        @Test
        public void validateNoDuplicateIdsAndMandatoryFields() {
            List<Map<String, Object>> products = jsonPath.getList("products");

            // Validate no duplicate product IDs
            List<Integer> productIds = jsonPath.getList("products.id");
            Set<Integer> uniqueIds = new HashSet<>(productIds);
            Assert.assertEquals("Duplicate product IDs found",
                    productIds.size(), uniqueIds.size());

            // Validate mandatory fields
            for (int i = 0; i < products.size(); i++) {
                Assert.assertNotNull("Product id is null at index " + i,
                        jsonPath.getInt("products[" + i + "].id"));
                Assert.assertNotNull("Product name is null at index " + i,
                        jsonPath.getString("products[" + i + "].name"));
                Assert.assertNotNull("Product price is null at index " + i,
                        jsonPath.getString("products[" + i + "].price"));
                Assert.assertNotNull("Product brand is null at index " + i,
                        jsonPath.getString("products[" + i + "].brand"));
                Assert.assertNotNull("Product category is null at index " + i,
                        jsonPath.getMap("products[" + i + "].category"));
                Assert.assertNotNull("Product usertype is null at index " + i,
                        jsonPath.getString("products[" + i + "].category.usertype.usertype"));
                Assert.assertNotNull("Product category name is null at index " + i,
                        jsonPath.getString("products[" + i + "].category.category"));
            }
        }
    }

