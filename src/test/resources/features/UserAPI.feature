Feature: User API flow

  Scenario: Add a new user
    Given the endpoint is "https://thinking-tester-contact-list.herokuapp.com/users"
    When I send a POST request with body:
      | firstName | Shilpa          |
      | lastName  | Nataraj          |
      | email     | shilpa@gmail.com |
      | password  | Shilpa@123    |
    Then the response status code should be 201
    And the response status line should contain "Created"
    And the response should contain a token

  Scenario: Get user profile
    Given the endpoint is "https://thinking-tester-contact-list.herokuapp.com/users/me"
    When I send a GET request with Bearer token
    Then the response status code should be 200
    And the response status line should contain "OK"
    And the response should contain the user's email
    
  Scenario: Update User details using token
    Given the endpoint is "https://thinking-tester-contact-list.herokuapp.com/users/me"
    When I send a PATCH request with body:
      | firstName | Shilpa       |
      | lastName  | Tester      |
      | email     | test2@fake.com |
      | password  | Shilpa@1234 |
    Then the response status code should be 200

  Scenario: Login with updated credentials
  Given the endpoint is "https://thinking-tester-contact-list.herokuapp.com/users/login"
  When I send a POST request to login with body:
    | password | Shilpa@1234 |
  Then the response status code should be 200
  And the response status line should contain "OK"
  
  Scenario: Add a new contact using login token
  Given the endpoint is "https://thinking-tester-contact-list.herokuapp.com/contacts"
  When I send a POST request to add a contact with body:
    | firstName     | John            |
    | lastName      | Doe             |
    | birthdate     | 1970-01-01      |
    | email         | jdoe@gmail.com  |
    | phone         | 8005555555      |
    | street1       | 1 Main St.      |
    | street2       | Apartment A     |
    | city          | Anytown         |
    | stateProvince | KS              |
    | postalCode    | 12345           |
    | country       | USA             |
  Then the response status code should be 201
  And the response status line should contain "Created"
  
  Scenario: Get contact list using login token
  Given the endpoint is "https://thinking-tester-contact-list.herokuapp.com/contacts"
  When I send a GET request to fetch contact list with login token
  Then the response status code should be 200
  And the response status line should contain "OK"
  
  Scenario: Get contact by ID using login token
  Given the endpoint is "https://thinking-tester-contact-list.herokuapp.com/contacts/{contactId}"
  When I send a GET request to fetch contact by ID with login token
  Then the response status code should be 200
  And the response status line should contain "OK"

  Scenario: Update contact by ID using PUT
  Given the endpoint is "https://thinking-tester-contact-list.herokuapp.com/contacts/{contactId}"
  When I send a PUT request to update contact with body:
    | firstName   | Amy             |
    | lastName    | Miller          |
    | birthdate   | 1992-02-02      |
    | email       | amiller@fake.com|
    | phone       | 8005554242      |
    | street1     | 13 School St.   |
    | street2     | Apt. 5          |
    | city        | Washington      |
    | stateProvince | QC            |
    | postalCode  | A1A1A1          |
    | country     | Canada          |
  Then the response status code should be 200
  And the response should contain the email "amiller@fake.com"

  Scenario: Partially update contact by ID using PATCH
  Given the endpoint is "https://thinking-tester-contact-list.herokuapp.com/contacts/{contactId}"
  When I send a PATCH request to update contact with body:
    | firstName | Anna |
  Then the response status code should be 200
  And the response should contain the first name "Anna"
  
  Scenario: Logout User
  Given the endpoint is "https://thinking-tester-contact-list.herokuapp.com/users/logout"
  When I send a POST request to logout with Authorization header using login token
  Then the response status code should be 200
  And the response status line should contain "OK"




