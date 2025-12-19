package com.restful.excercise.testsuits;

import com.restful.excercise.constant.EndPoints;
import com.restful.excercise.testbase.TestBase;
import com.restful.excercise.utils.TestUtils;
import io.restassured.path.json.JsonPath;
import net.serenitybdd.junit.runners.SerenityRunner;
import net.serenitybdd.rest.SerenityRest;
import org.junit.Assert;
import org.junit.Test;
import org.junit.runner.RunWith;

import java.util.List;

    @RunWith(SerenityRunner.class)
    public class PutBrandListTest extends TestBase {

        @Test
        public void putBrandsListShouldNotModifyBrands() {

            // Arrange
            List<Object> brandsBefore = getBrandsList();

            // Act
            JsonPath putResponseJson = putBrandsList();

            // Assert - PUT response
            Assert.assertEquals(405, putResponseJson.getInt("responseCode"));
            Assert.assertEquals(
                    "This request method is not supported.",
                    putResponseJson.getString("message")
            );

            // Assert - Brands unchanged
            List<Object> brandsAfter = getBrandsList();
            Assert.assertEquals("Brands list changed after PUT!", brandsBefore, brandsAfter);
        }

        private List<Object> getBrandsList() {
            String response = SerenityRest.given()
                    .when()
                    .get(EndPoints.GET_BRANDS_LIST)
                    .then()
                    .statusCode(200)
                    .extract()
                    .asString();

            return TestUtils.toJsonPath(response).getList("brands");
        }

        private JsonPath putBrandsList() {
            String response = SerenityRest.given()
                    .when()
                    .put(EndPoints.PUT_BRANDS_LIST)
                    .then()
                    .statusCode(200)
                    .extract()
                    .asString();

            return TestUtils.toJsonPath(response);
        }
    }

