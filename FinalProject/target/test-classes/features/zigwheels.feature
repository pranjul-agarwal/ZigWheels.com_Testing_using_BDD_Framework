Feature: ZigWheels Automation

  Scenario: Extract bike and car data and login error
    Given I launch ZigWheels website
    When I extract upcoming Hero bikes under 5 lakhs
    And I extract used cars in Chennai
    And I attempt Apple login with invalid credentials
    Then I write the extracted data to Excel
