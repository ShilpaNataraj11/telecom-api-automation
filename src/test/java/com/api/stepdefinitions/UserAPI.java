package com.api.stepdefinitions;

import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.notNullValue;

import java.util.Map;

import org.testng.Assert;
import org.testng.SkipException;

import io.cucumber.datatable.DataTable;
import io.cucumber.java.en.Given;
import io.cucumber.java.en.Then;
import io.cucumber.java.en.When;
import io.restassured.RestAssured;
import io.restassured.response.Response;
import static io.restassured.RestAssured.given;

public class UserAPI {

    private String endpoint;
    private Response response;
    public static String userToken; // store token for reuse
    public static String loginToken;
    public static String updatedEmail;
    public static String contactId;

    @Given("the endpoint is {string}")
    public void the_endpoint_is(String ep) {
        this.endpoint = ep;
    }

    @When("I send a POST request with body:")
    public void i_send_a_post_request_with_body(DataTable table) {
        Map<String, String> data = table.asMap(String.class, String.class);
        String dynamicEmail = "test" + System.currentTimeMillis() + "@gmail.com";

        String payload = "{"
                + "\"firstName\": \"" + data.get("firstName") + "\","
                + "\"lastName\": \"" + data.get("lastName") + "\","
                + "\"email\": \"" + dynamicEmail + "\","
                + "\"password\": \"" + data.get("password") + "\""
                + "}";

        response = RestAssured
                .given()
                .contentType("application/json")
                .body(payload)
                .when()
                .post(endpoint);

        if (response.statusCode() == 201) {
            userToken = response.jsonPath().getString("token");
        } else {
            throw new RuntimeException("Failed to create user. Message: "
                    + response.jsonPath().getString("message"));
        }
    }

    @When("I send a GET request with Bearer token")
    public void i_send_a_get_request_with_bearer_token() {
        if (userToken == null || userToken.isEmpty()) {
            throw new SkipException("Skipping this scenario because token was not generated from the previous test.");
        }

        response = RestAssured
                .given()
                .header("Authorization", "Bearer " + userToken)
                .when()
                .get(endpoint);
    }

    @When("I send a PATCH request with body:")
    public void i_send_a_patch_request_with_body(DataTable table) {
        if (userToken == null || userToken.isEmpty()) {
            throw new SkipException("Skipping this scenario because token was not generated from the previous test.");
        }

        Map<String, String> data = table.asMap(String.class, String.class);

        // Replace email from data table with dynamic updated email
        String dynamicupdatedEmail = "test" + System.currentTimeMillis() + "@gmail.com";
        updatedEmail = dynamicupdatedEmail;

        String payload = "{"
                + "\"firstName\": \"" + data.get("firstName") + "\","
                + "\"lastName\": \"" + data.get("lastName") + "\","
                + "\"email\": \"" + dynamicupdatedEmail + "\","
                + "\"password\": \"" + data.get("password") + "\""
                + "}";

        response = RestAssured
                .given()
                .contentType("application/json")
                .header("Authorization", "Bearer " + userToken)
                .body(payload)
                .when()
                .patch(endpoint);
    }

    @When("I send a POST request to login with body:")
    public void i_send_a_post_request_to_login_with_body(DataTable table) {
        if (updatedEmail == null || updatedEmail.isEmpty()) {
            throw new SkipException("Skipping login because updated email was not set from the previous test.");
        }

        Map<String, String> data = table.asMap(String.class, String.class);

        String payload = "{"
                + "\"email\": \"" + updatedEmail + "\","
                + "\"password\": \"" + data.get("password") + "\""
                + "}";

        response = RestAssured
                .given()
                .contentType("application/json")
                .body(payload)
                .when()
                .post(endpoint);

        if (response.statusCode() == 200) {
            loginToken = response.jsonPath().getString("token");
        } else {
            throw new RuntimeException("Failed to login. Message: "
                    + response.jsonPath().getString("message"));
        }
    }

    @When("I send a POST request to add a contact with body:")
    public void i_send_a_post_request_to_add_a_contact_with_body(DataTable table) {
        if (loginToken == null || loginToken.isEmpty()) {
            throw new SkipException("Skipping Add Contact because login token was not generated from previous scenario.");
        }

        Map<String, String> data = table.asMap(String.class, String.class);

        String payload = "{"
                + "\"firstName\": \"" + data.get("firstName") + "\","
                + "\"lastName\": \"" + data.get("lastName") + "\","
                + "\"birthdate\": \"" + data.get("birthdate") + "\","
                + "\"email\": \"" + data.get("email") + "\","
                + "\"phone\": \"" + data.get("phone") + "\","
                + "\"street1\": \"" + data.get("street1") + "\","
                + "\"street2\": \"" + data.get("street2") + "\","
                + "\"city\": \"" + data.get("city") + "\","
                + "\"stateProvince\": \"" + data.get("stateProvince") + "\","
                + "\"postalCode\": \"" + data.get("postalCode") + "\","
                + "\"country\": \"" + data.get("country") + "\""
                + "}";

        response = RestAssured
                .given()
                .contentType("application/json")
                .header("Authorization", "Bearer " + loginToken)
                .body(payload)
                .when()
                .post(endpoint);
        
        if (response.statusCode() == 201) {
            contactId = response.jsonPath().getString("_id");
        }
    }
    
    @When("I send a GET request to fetch contact list with login token")
    public void i_send_a_get_request_to_fetch_contact_list_with_login_token() {
        if (loginToken == null || loginToken.isEmpty()) {
            throw new SkipException("Skipping Get Contact List because login token was not generated from previous scenario.");
        }

        response = RestAssured
                .given()
                .header("Authorization", "Bearer " + loginToken)
                .when()
                .get(endpoint);
    }
    
    @When("I send a GET request to fetch contact by ID with login token")
    public void i_send_a_get_request_to_fetch_contact_by_id_with_login_token() {
        if (contactId == null || contactId.isEmpty()) {
            throw new SkipException("Skipping Get Contact because contactId not generated.");
        }
        String finalEndpoint = endpoint.replace("{contactId}", contactId);

        response = RestAssured
                .given()
                .header("Authorization", "Bearer " + loginToken)
                .when()
                .get(finalEndpoint);
    }

    @When("I send a PUT request to update contact with body:")
    public void i_send_a_put_request_to_update_contact_with_body(DataTable table) {
        if (contactId == null || contactId.isEmpty()) {
            throw new SkipException("Skipping Update Contact PUT because contactId not generated.");
        }
        String finalEndpoint = endpoint.replace("{contactId}", contactId);
        Map<String, String> data = table.asMap(String.class, String.class);

        String payload = "{";
        for (Map.Entry<String, String> entry : data.entrySet()) {
            payload += "\"" + entry.getKey() + "\": \"" + entry.getValue() + "\",";
        }
        payload = payload.replaceAll(",$", "}");

        response = RestAssured
                .given()
                .contentType("application/json")
                .header("Authorization", "Bearer " + loginToken)
                .body(payload)
                .when()
                .put(finalEndpoint);
    }

    @When("I send a PATCH request to update contact with body:")
    public void i_send_a_patch_request_to_update_contact_with_body(DataTable table) {
        if (contactId == null || contactId.isEmpty()) {
            throw new SkipException("Skipping Update Contact PATCH because contactId not generated.");
        }
        String finalEndpoint = endpoint.replace("{contactId}", contactId);
        Map<String, String> data = table.asMap(String.class, String.class);

        String payload = "{";
        for (Map.Entry<String, String> entry : data.entrySet()) {
            payload += "\"" + entry.getKey() + "\": \"" + entry.getValue() + "\",";
        }
        payload = payload.replaceAll(",$", "}");

        response = RestAssured
                .given()
                .contentType("application/json")
                .header("Authorization", "Bearer " + loginToken)
                .body(payload)
                .when()
                .patch(finalEndpoint);
    }

    @When("I send a POST request to logout with Authorization header using login token")
    public void i_send_a_post_request_to_logout_with_authorization_header_using_login_token() {
        response = given()
            .header("Authorization", "Bearer " + loginToken)
        .when()
            .post(endpoint);
    }

    @Then("the response should contain the email {string}")
    public void the_response_should_contain_the_email(String email) {
    	Assert.assertEquals(response.jsonPath().getString("email"), email);
    }

    @Then("the response should contain the first name {string}")
    public void the_response_should_contain_the_first_name(String firstName) {
    	Assert.assertEquals(response.jsonPath().getString("firstName"), firstName);
    }


    @Then("the response status code should be {int}")
    public void the_response_status_code_should_be(Integer code) {
        response.then().statusCode(code);
    }

    @Then("the response status line should contain {string}")
    public void the_response_status_line_should_contain(String text) {
        response.then().statusLine(containsString(text));
    }

    @Then("the response should contain a token")
    public void the_response_should_contain_a_token() {
        response.then().body("token", notNullValue());
    }

    @Then("the response should contain the user's email")
    public void the_response_should_contain_the_user_s_email() {
        response.then().body("email", notNullValue());
    }
}
