Feature: King move validation
  As a chess player,
  I want the king to move only one square in any direction,
  So that the game enforces the rules and I can't make or receive an illegal king move.

  Background:
    Given a board with only a white king on "e4" and a black king on "e8"
    And it is White's turn

  Scenario Outline: The king moves one square in any direction
    When White moves the king from "e4" to "<to>"
    Then the king move should be accepted
    And the white king should be on "<to>"
    And the turn should pass to Black

    Examples:
      | to | direction  |
      | e5 | up         |
      | f5 | up-right   |
      | f4 | right      |
      | f3 | down-right |
      | e3 | down       |
      | d3 | down-left  |
      | d4 | left       |
      | d5 | up-left    |

  Scenario Outline: The king cannot move more than one square
    When White moves the king from "e4" to "<to>"
    Then the king move should be rejected
    And the white king should still be on "e4"
    And the turn should stay with White

    Examples:
      | to | reason                   |
      | e6 | two squares up           |
      | g4 | two squares right        |
      | c2 | two squares diagonally   |
      | e1 | three squares down       |
