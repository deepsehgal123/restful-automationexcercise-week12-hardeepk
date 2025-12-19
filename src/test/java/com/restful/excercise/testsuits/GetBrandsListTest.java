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
    public class GetBrandsListTest extends TestBase {

        private JsonPath jsonPath;

        @Before
        public void getBrandsList() {
            String response = SerenityRest.given()
                    .when()
                    .get(EndPoints.GET_BRANDS_LIST)
                    .then()
                    .log().all()
                    .statusCode(200)
                    .extract()
                    .asString();

            jsonPath = TestUtils.toJsonPath(response);
        }

        // ------------------- Tests -------------------

        @Test
        public void validateBrandsListExistsAndNotEmpty() {
            List<Object> brands = jsonPath.getList("brands");

            Assert.assertNotNull("Brands array is null", brands);
            Assert.assertFalse("Brands array is empty", brands.isEmpty());
        }

        @Test
        public void validateBrandResponseTypes() {
            List<Map<String, Object>> brands = jsonPath.getList("brands");

            for (Map<String, Object> brand : brands) {
                Assert.assertTrue("Brand id is not Integer", brand.get("id") instanceof Integer);
                Assert.assertTrue("Brand name is not String", brand.get("brand") instanceof String);
            }
        }

        @Test
        public void validateNoDuplicateBrandIds() {
            List<Integer> brandIds = jsonPath.getList("brands.id");
            Set<Integer> uniqueIds = new HashSet<>(brandIds);

            Assert.assertEquals("Duplicate brand IDs found",
                    brandIds.size(), uniqueIds.size());
        }
    }

