package de.htwg.se.balatro.model.handComponent.handImpl

import de.htwg.se.balatro.model.card.CardRank.*
import de.htwg.se.balatro.model.card.Card
import de.htwg.se.balatro.model.handComponent.PokerHandTypes
import de.htwg.se.balatro.model.handComponent.PokerHandTypes.*
import de.htwg.se.balatro.util.CardSymbol.{CLUBS as C, DIAMONDS as D, HEARTS as H, SPADES as S}
import org.scalatest.matchers.should.Matchers
import org.scalatest.wordspec.AnyWordSpec

class PokerHandsSpec extends AnyWordSpec with Matchers {

  private case class Case(label: String, cards: List[Card], hand: PokerHandTypes,
                          chips: Int, mult: Int, name: String, cardValues: Int)

  private val cases = List(
    Case("Straight Flush", List(Card(S, ACE), Card(S, KING), Card(S, QUEEN), Card(S, JACK), Card(S, TEN)),
      STRAIGHT_FLUSH, 100, 8, "Straight Flush", 51),
    Case("Four of a kind (4 cards)", List(Card(S, ACE), Card(H, ACE), Card(D, ACE), Card(C, ACE)),
      FOUR_OF_A_KIND, 60, 7, "Four of a kind", 44),
    Case("Four of a kind (5 cards)", List(Card(S, ACE), Card(H, ACE), Card(D, ACE), Card(C, ACE), Card(C, FOUR)),
      FOUR_OF_A_KIND, 60, 7, "Four of a kind", 44),
    Case("Full House", List(Card(S, ACE), Card(D, ACE), Card(H, ACE), Card(S, KING), Card(D, KING)),
      FULL_HOUSE, 40, 4, "Full House", 53),
    Case("Flush", List(Card(S, ACE), Card(S, KING), Card(S, QUEEN), Card(S, THREE), Card(S, TWO)),
      FLUSH, 35, 4, "Flush", 36),
    Case("Straight (high)", List(Card(S, ACE), Card(D, KING), Card(H, QUEEN), Card(S, JACK), Card(D, TEN)),
      STRAIGHT, 30, 4, "Straight", 51),
    Case("Straight (ace low)", List(Card(S, ACE), Card(D, FIVE), Card(H, FOUR), Card(S, THREE), Card(D, TWO)),
      STRAIGHT, 30, 4, "Straight", 25),
    Case("Three of a kind 1", List(Card(S, ACE), Card(D, KING), Card(H, THREE), Card(S, THREE), Card(D, THREE)),
      THREE_OF_A_KIND, 30, 3, "Three of a kind", 9),
    Case("Three of a kind 2", List(Card(S, ACE), Card(D, TWO), Card(H, THREE), Card(S, THREE), Card(D, THREE)),
      THREE_OF_A_KIND, 30, 3, "Three of a kind", 9),
    Case("Three of a kind 3", List(Card(S, ACE), Card(D, ACE), Card(H, ACE), Card(S, TWO), Card(D, THREE)),
      THREE_OF_A_KIND, 30, 3, "Three of a kind", 33),
    Case("Two Pair 1", List(Card(S, ACE), Card(D, KING), Card(H, KING), Card(S, THREE), Card(D, THREE)),
      TWO_PAIR, 20, 2, "Two Pair", 26),
    Case("Two Pair (4 cards)", List(Card(D, KING), Card(H, KING), Card(S, THREE), Card(D, THREE)),
      TWO_PAIR, 20, 2, "Two Pair", 26),
    Case("Two Pair 2", List(Card(S, THREE), Card(D, THREE), Card(H, FOUR), Card(S, KING), Card(D, KING)),
      TWO_PAIR, 20, 2, "Two Pair", 26),
    Case("Two Pair 3", List(Card(S, THREE), Card(D, FOUR), Card(H, FOUR), Card(S, KING), Card(D, KING)),
      TWO_PAIR, 20, 2, "Two Pair", 28),
    Case("Pair (2 cards)", List(Card(S, ACE), Card(D, ACE)),
      PAIR, 10, 2, "Pair", 22),
    Case("Pair (3 cards)", List(Card(S, ACE), Card(D, ACE), Card(H, FOUR)),
      PAIR, 10, 2, "Pair", 22),
    Case("Pair (4 cards)", List(Card(S, ACE), Card(D, ACE), Card(H, FOUR), Card(S, FIVE)),
      PAIR, 10, 2, "Pair", 22),
    Case("Pair (5 cards)", List(Card(S, ACE), Card(D, ACE), Card(H, FOUR), Card(S, FIVE), Card(D, THREE)),
      PAIR, 10, 2, "Pair", 22),
    Case("High Card", List(Card(S, ACE), Card(D, KING), Card(H, TWO), Card(S, EIGHT), Card(D, THREE)),
      HIGH_CARD, 5, 1, "High Card", 11),
    Case("Empty", List(),
      EMPTY, 0, 0, "", 0)
  )

  private def evaluate(cards: List[Card]): PokerHands =
    new HandEvaluator().evaluate(cards).asInstanceOf[PokerHands]

  "HandEvaluator with PokerHands" should {
    cases.foreach { c =>
      s"evaluate ${c.label}" in {
        val result = evaluate(c.cards)
        result.hand() shouldBe c.hand
        result.chips() shouldBe c.chips
        result.mult() shouldBe c.mult
        result.name shouldBe c.name
        result.cardValues shouldBe c.cardValues
      }

      s"calculate the totals for ${c.label}" in {
        val result = evaluate(c.cards)
        result.chipsTotal() shouldBe c.cardValues + c.chips
        result.scoreTotal() shouldBe (c.cardValues + c.chips) * c.mult
      }
    }
  }

  "PokerHands" should {
    "calculate its values from the given hand type and valid cards" in {
      val cards = List(Card(S, ACE), Card(D, ACE))
      val pair = PokerHands(PAIR, List(0, 1), cards)
      pair.hand() shouldBe PAIR
      pair.cardValues shouldBe 22
      pair.chipsTotal() shouldBe 32
      pair.scoreTotal() shouldBe 64
    }

    "only count the valid cards" in {
      val cards = List(Card(S, TWO), Card(D, ACE))
      PokerHands(HIGH_CARD, List(1), cards).cardValues shouldBe 11
    }
  }
}
