Feature: Property Configuration Dashboard Validation

 @Property_Configuration_Page
 Scenario: Property_Configuration_Dashboard_Validation
  Given Open Browser and Navigate to URL "INDIVIDUALFLOW"
  Then Sign In page is displayed
  And I enter username and password "INDIVIDUALFLOW"
  And I click on Sign In button
  And I verify Home page is displayed
  And I click on Property Configuration button
  And I verify Property Configuration title is displayed as "Property Configuration"
  And Validate Scenarios for Property Configuration "Property_Configuration"
  And Click LogOff Button