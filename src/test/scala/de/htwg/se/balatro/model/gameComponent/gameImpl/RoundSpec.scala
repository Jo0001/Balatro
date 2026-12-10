package de.htwg.se.balatro.model.gameComponent.gameImpl

import de.htwg.se.balatro.model.card.{Card, CardRank}
import de.htwg.se.balatro.model.gameComponent.BlindType.*
import de.htwg.se.balatro.model.handComponent.{HandEvaluatorInterface, PokerHandsInterface}
import de.htwg.se.balatro.util.{CardSymbol, RoundError}
import org.scalamock.scalatest.MockFactory
import org.scalatest.matchers.should.Matchers
import org.scalatest.wordspec.AnyWordSpec

import scala.util.{Failure, Random}
class RoundSpec extends AnyWordSpec with Matchers with MockFactory {

  private val blind = Blind(Small, 3, 100, 1)
  private val ace = Card(CardSymbol.DIAMONDS, CardRank.ACE)
  private val king = Card(CardSymbol.HEARTS, CardRank.KING)

  private def roundWith(handcards: List[Card] = Nil,
                        selected: List[Int] = Nil,
                        discardCounter: Int = 0,
                        handCounter: Int = 0,
                        score: Int = 0,
                        rand: Random = Random(123),
                        evaluator: HandEvaluatorInterface = mock[HandEvaluatorInterface]): Round =
    Round(handcards = handcards, discardCounter = discardCounter, handCounter = handCounter,
      selected = selected, evaluator = evaluator, score = score, blind = blind, rand = rand)

  "Round" should {
    "have the correct play hands amount" in {
      val round = roundWith()
      round.remainingPlays shouldBe 4
      round.remainingDiscards shouldBe 4
      round.maxPlays shouldBe 4
      round.maxDiscards shouldBe 4
    }

    "have a select method to select single cards" in {
      val round = roundWith(handcards = List(ace, king))
      round.select(List(0)) shouldBe round.copy(selected = List(0))
    }

    "have a select method to select multiple cards" in {
      val round = roundWith(handcards = List(ace, king, king, king, ace, king))
      round.select(List(0, 1, 2, 3, 4)) shouldBe round.copy(selected = List(4, 3, 2, 1, 0))
    }

    "have a select method which does nothing if more than 5 cards are selected" in {
      val round = roundWith(handcards = List(ace, king))
      round.select(List(0, 1, 2, 3, 4, 5)) shouldBe round.copy(selected = List())
    }

    "have a select method to unselect single cards" in {
      val round = roundWith(handcards = List(ace, king), selected = List(0))
      round.select(List(0)) shouldBe round.copy(selected = List())
    }

    "have a select method to unselect multiple cards" in {
      val round = roundWith(handcards = List(ace, king), selected = List(1,0))
      round.select(List(1,0)) shouldBe round.copy(selected = List())
    }
  }
  "Round.discard" should {
    "replace the selected cards and count the discard" in {
      val rand = Random(123)
      val round = roundWith(handcards = List(ace, king), selected = List(1), rand = rand)
      val handcardsNew = List(Card(CardSymbol.CLUBS, CardRank.TEN), ace)
      val deckNew = Deck(Some(List(Card(CardSymbol.CLUBS, CardRank.TEN))), Some(round.deck.deck))

      round.discard().get shouldBe
        round.copy(handcards = handcardsNew, selected = List(), discardCounter = 1, deck = deckNew)
    }

    "fail if no cards are selected" in {
      roundWith(handcards = List(ace, king)).discard() shouldBe Failure(RoundError.NoCardsSelected)
    }

    "fail if no discards are remaining" in {
      List(4, 5).foreach { counter =>
        roundWith(handcards = List(ace, king), selected = List(1), discardCounter = counter)
          .discard() shouldBe Failure(RoundError.NoDiscardsRemaining)
      }
    }
  }

  "Round.play" should {

    "ask the evaluator, add its score and count the play" in {
      val evaluator = mock[HandEvaluatorInterface]
      val hand = mock[PokerHandsInterface]
      val rand = Random(123)
      val round = roundWith(handcards = List(ace, king), selected = List(1), rand = rand, evaluator = evaluator)
      val handcardsNew = List(Card(CardSymbol.CLUBS, CardRank.TEN), ace)
      val deckNew = Deck(Some(List(Card(CardSymbol.CLUBS, CardRank.TEN))), Some(round.deck.deck))

      (evaluator.evaluate _).expects(List(king)).returning(hand)
      (hand.scoreTotal _).expects().returning(15)

      round.play().get shouldBe
        round.copy(handcards = handcardsNew, selected = List(), handCounter = 1, score = 15, deck = deckNew)
    }

    "fail if no card is selected" in {
      roundWith(handcards = List(ace, king)).play() shouldBe Failure(RoundError.NoCardsSelected)
    }

    "fail if no plays are remaining" in {
      List(4, 5).foreach { counter =>
        roundWith(handcards = List(ace, king), selected = List(0), handCounter = counter)
          .play() shouldBe Failure(RoundError.NoPlaysRemaining)
      }
    }
  }

  "Round.currentHand" should {

    "hand the selected cards to the evaluator and return its result" in {
      val evaluator = mock[HandEvaluatorInterface]
      val hand = mock[PokerHandsInterface]
      val round = roundWith(handcards = List(ace, king), selected = List(0, 1), evaluator = evaluator)

      (evaluator.evaluate _).expects(List(ace, king)).returning(hand)

      round.currentHand() shouldBe hand
    }

    "hand an empty list to the evaluator if nothing is selected" in {
      val evaluator = mock[HandEvaluatorInterface]
      val hand = mock[PokerHandsInterface]
      val round = roundWith(handcards = List(ace, king), evaluator = evaluator)

      (evaluator.evaluate _).expects(List()).returning(hand)

      round.currentHand() shouldBe hand
    }
  }

  "Round.sort" should {
    val ts = Card(CardSymbol.SPADES, CardRank.TWO)
    val th = Card(CardSymbol.HEARTS, CardRank.TWO)
    val ks = Card(CardSymbol.SPADES, CardRank.KING)
    val kd = Card(CardSymbol.DIAMONDS, CardRank.KING)
    val ac = Card(CardSymbol.CLUBS, CardRank.ACE)
    val cards = List(ks, th, ts, ac, kd)

    def sortRound(evaluator: HandEvaluatorInterface = mock[HandEvaluatorInterface]): Round =
      roundWith(handcards = cards, selected = List(1), handCounter = 2,
        discardCounter = 1, score = 40, evaluator = evaluator)

    "sort by rank, then symbol, when isRank is true" in {
      sortRound().sort(true).get.handcards should be(List(ts, th, ks, kd, ac))
    }

    "sort by symbol, then rank, when isRank is false" in {
      sortRound().sort(false).get.handcards should be(List(ts, ks, kd, th, ac))
    }

    "remember the chosen sort mode and change nothing else" in {
      val round = sortRound()
      round.sort(true).get should be(round.copy(handcards = List(ts, th, ks, kd, ac), isSortedRank = true))
      round.sort(false).get should be(round.copy(handcards = List(ts, ks, kd, th, ac), isSortedRank = false))
    }

    "keep sorting by symbol when cards are discarded after sort(false)" in {
      val result = sortRound().sort(false).get.discard().get
      result.handcards.size should be(5)
      result.handcards should be(result.handcards.sortBy(c => (c.symbol.ordinal, c.rank.ordinal)))
    }

    "keep sorting by symbol when cards are played after sort(false)" in {
      val evaluator = mock[HandEvaluatorInterface]
      val hand = mock[PokerHandsInterface]

      (evaluator.evaluate _).expects(*).returning(hand)
      (hand.scoreTotal _).expects().returning(0)

      val result = sortRound(evaluator).sort(false).get.play().get
      result.handcards.size shouldBe 5
      result.handcards shouldBe result.handcards.sortBy(c => (c.symbol.ordinal, c.rank.ordinal))
    }

    "keep sorting by rank when cards are discarded after sort(true)" in {
      val result = sortRound().sort(true).get.discard().get
      result.handcards.size shouldBe 5
      result.handcards shouldBe result.handcards.sortBy(c => (c.rank.ordinal, c.symbol.ordinal))
    }
  }

  "Round.start()" should {
    "deal 8 cards and start with clean counters and the small blind" in {
      val round = Round.start(Deck(), blind, mock[HandEvaluatorInterface])
      round.handcards.size shouldBe 8
      round.selected shouldBe empty
      round.handCounter shouldBe 0
      round.discardCounter shouldBe 0
      round.score shouldBe 0
      round.blind shouldBe Blind(Small, 3, 100, 1)
    }
  }

    "Round" should {
      "be won when the score reaches the blind goal" in {
        roundWith(score = blind.goal).isWon shouldBe true
        roundWith(score = blind.goal + 1).isWon shouldBe true
      }

      "not be won when the score is below the blind goal" in {
        roundWith(score = blind.goal - 1).isWon shouldBe false
      }

      "be lost when no plays are remaining" in {
        roundWith(handCounter = 4).isLost shouldBe true
      }

      "not be lost when plays are remaining" in {
        roundWith(handCounter = 3).isLost shouldBe false
      }
    }
  }