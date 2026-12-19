@smoke @regression
Feature: Book collection management

  Scenario Outline: Add and remove a book
    Given a new user is registered and signed in
    When the user searches and adds "<title>" to the collection
    Then the book with ISBN "<isbn>" appears in the profile
    When the user removes the book with ISBN "<isbn>"
    Then the book with ISBN "<isbn>" is absent from the profile

    Examples:
      | title               | isbn          |
      | Git Pocket Guide    | 9781449325862 |
      | Speaking JavaScript | 9781449365035 |
