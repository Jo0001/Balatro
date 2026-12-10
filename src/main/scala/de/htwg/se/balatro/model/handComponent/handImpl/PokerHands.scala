package de.htwg.se.balatro.model.handComponent.handImpl

import de.htwg.se.balatro.model.handComponent.PokerHandTypes.*
import de.htwg.se.balatro.model.handComponent.{PokerHandTypes, PokerHandsInterface}
import de.htwg.se.balatro.model.card.Card

case class PokerHands(handType: PokerHandTypes, validCards: List[Int], sortedCards: List[Card]) extends PokerHandsInterface {
  def hand(): PokerHandTypes = handType
  def chips(): Int = handType match
    case STRAIGHT_FLUSH => 100
    case FOUR_OF_A_KIND => 60
    case FULL_HOUSE => 40
    case FLUSH => 35
    case STRAIGHT => 30
    case THREE_OF_A_KIND => 30
    case TWO_PAIR => 20
    case PAIR => 10
    case HIGH_CARD => 5
    case EMPTY => 0

  def mult(): Int = handType match
    case STRAIGHT_FLUSH => 8
    case FOUR_OF_A_KIND => 7
    case FULL_HOUSE => 4
    case FLUSH => 4
    case STRAIGHT => 4
    case THREE_OF_A_KIND => 3
    case TWO_PAIR => 2
    case PAIR => 2
    case HIGH_CARD => 1
    case EMPTY => 0

  val name = handType match
    case STRAIGHT_FLUSH => "Straight Flush"
    case FOUR_OF_A_KIND => "Four of a kind"
    case FULL_HOUSE => "Full House"
    case FLUSH => "Flush"
    case STRAIGHT => "Straight"
    case THREE_OF_A_KIND => "Three of a kind"
    case TWO_PAIR => "Two Pair"
    case PAIR => "Pair"
    case HIGH_CARD => "High Card"
    case EMPTY => ""

  val cardValues = validCards.map(i => sortedCards(i).value).sum

  def chipsTotal(): Int = cardValues + chips()
  def scoreTotal(): Int = chipsTotal() * mult()
}




