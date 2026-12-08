package de.htwg.se.balatro.model

import de.htwg.se.balatro.model.cardComponent.{Card, CardRank}
import de.htwg.se.balatro.model.gameComponent.BlindType.*
import de.htwg.se.balatro.model.gameComponent.gameImpl.{Blind, Deck, Round}
import de.htwg.se.balatro.model.handComponent.PokerHandTypes
import de.htwg.se.balatro.model.handComponent.handImpl.PokerHands
import de.htwg.se.balatro.util.CardSymbol
import de.htwg.se.balatro.util.RoundError
import org.scalatest.matchers.should.Matchers.*
import org.scalatest.wordspec.AnyWordSpec

import scala.util.{Failure, Random}

class RoundSpec extends AnyWordSpec {
  val blind = Blind(Small, 3, 100, 1)

  "Round" should {
    "have the correct play hands amount" in {
      val round = Round(List(), blind = blind)
      round.remainingPlays should be(4)
    }
  }
  "Round" should {
    "have the correct discard hands amount" in {
      val round = Round(List(), blind = blind)
      round.remainingDiscards should be(4)
    }
  }

  "Round" should {
    "have a fixed maxPlays amount" in {
      val round = Round(List(), blind = blind)
      round.maxPlays should be(4)
    }
  }
  "Round" should {
    "have a fixed maxDiscards amount" in {
      val round = Round(List(), blind = blind)
      round.maxDiscards should be(4)
    }
  }


  "Round" should {
    "have a select method to select single cards" in {
      val handcards = List(Card(symbol = CardSymbol.DIAMONDS, rank = CardRank.ACE), Card(symbol = CardSymbol.HEARTS, rank = CardRank.KING))
      val round = Round(handcards, blind = blind)
      round.select(List(0)) should be(Round(handcards = handcards, selected = List(0), blind = blind))
    }
  }
  "Round" should {
    "have a select method which does nothing if more than 5 cards are selected" in {
      val handcards = List(Card(symbol = CardSymbol.DIAMONDS, rank = CardRank.ACE), Card(symbol = CardSymbol.HEARTS, rank = CardRank.KING))
      val round = Round(handcards, blind = blind)
      round.select(List(0, 1, 2, 3, 4, 5)) should be(Round(handcards = handcards, selected = List(), blind = blind))
    }
  }
  "Round" should {
    "have a select method to select multiple cards" in {
      val handcards = List(Card(symbol = CardSymbol.DIAMONDS, rank = CardRank.ACE), Card(symbol = CardSymbol.HEARTS, rank = CardRank.KING), Card(symbol = CardSymbol.HEARTS, rank = CardRank.KING), Card(symbol = CardSymbol.HEARTS, rank = CardRank.KING), Card(symbol = CardSymbol.HEARTS, rank = CardRank.KING), Card(symbol = CardSymbol.HEARTS, rank = CardRank.KING))
      val round = Round(handcards, blind = blind)
      round.select(List(0, 1, 2, 3, 4)) should be(Round(handcards = handcards, selected = List(4, 3, 2, 1, 0), blind = blind))
    }
  }
  "Round" should {
    "have a select method to unselect single cards" in {
      val handcards = List(Card(symbol = CardSymbol.DIAMONDS, rank = CardRank.ACE), Card(symbol = CardSymbol.HEARTS, rank = CardRank.KING))
      val round = Round(handcards, selected = List(0), blind = blind)
      round.select(List(0)) should be(Round(handcards = handcards, selected = List(), blind = blind))
    }
  }
  "Round" should {
    "have a select method to unselect multiple cards" in {
      val handcards = List(Card(symbol = CardSymbol.DIAMONDS, rank = CardRank.ACE), Card(symbol = CardSymbol.HEARTS, rank = CardRank.KING))
      val round = Round(handcards, selected = List(1, 0), blind = blind)
      round.select(List(1, 0)) should be(Round(handcards = handcards, selected = List(), blind = blind))
    }
  }
  "Round" should {
    "have a method to discard cards" in {
      val rand = Random(123)
      val handcards = List(Card(symbol = CardSymbol.DIAMONDS, rank = CardRank.ACE), Card(symbol = CardSymbol.HEARTS, rank = CardRank.KING))
      val round = Round(handcards, selected = List(1), blind = blind, rand = rand)
      val handcardsNew = List(Card(symbol = CardSymbol.CLUBS, rank = CardRank.TEN), Card(symbol = CardSymbol.DIAMONDS, rank = CardRank.ACE))
      val deckNew = Deck(Some(List(Card(symbol = CardSymbol.CLUBS, rank = CardRank.TEN))), Some(round.deck.deck))
      round.discard().get should be(Round(handcards = handcardsNew, selected = List(), discardCounter = 1, blind = blind, rand = rand, deck = deckNew))
    }
  }
  "Round" should {
    "have a method to discard cards which does nothing if no cards are selected" in {
      val handcards = List(Card(symbol = CardSymbol.DIAMONDS, rank = CardRank.ACE), Card(symbol = CardSymbol.HEARTS, rank = CardRank.KING))
      val round = Round(handcards, selected = List(), blind = blind)
      round.discard() should be(Failure(RoundError.NoCardsSelected))
    }
  }
  "Round" should {
    "have a method to discard cards only with discardcounter < 4" in {
      val handcards = List(Card(symbol = CardSymbol.DIAMONDS, rank = CardRank.ACE), Card(symbol = CardSymbol.HEARTS, rank = CardRank.KING))
      val round = Round(handcards, selected = List(1), discardCounter = 4, blind = blind)
      round.discard() should be(Failure(RoundError.NoDiscardsRemaining))
    }
  }
  "Round" should {
    "have a method to discard cards which does nothing in illegal state" in {
      val handcards = List(Card(symbol = CardSymbol.DIAMONDS, rank = CardRank.ACE), Card(symbol = CardSymbol.HEARTS, rank = CardRank.KING))
      val round = Round(handcards, selected = List(1), discardCounter = 5, blind = blind)
      round.discard() should be(Failure(RoundError.NoDiscardsRemaining))
    }
  }
  "Round" should {
    "have a method to play the selected cards with scoring and handcard increment" in {
      val handcards = List(Card(symbol = CardSymbol.DIAMONDS, rank = CardRank.ACE), Card(symbol = CardSymbol.HEARTS, rank = CardRank.KING))
      val rand = Random(123)
      val round = Round(handcards, selected = List(1), blind = blind, rand = rand)
      val handcardsNew = List(Card(symbol = CardSymbol.CLUBS, rank = CardRank.TEN), Card(symbol = CardSymbol.DIAMONDS, rank = CardRank.ACE))
      val deckNew = Deck(Some(List(Card(symbol = CardSymbol.CLUBS, rank = CardRank.TEN))), Some(round.deck.deck))
      round.play().get should be(Round(handcards = handcardsNew, selected = List(), handCounter = 1, blind = blind, score = 15, rand = rand, deck = deckNew))
    }
  }
  "Round" should {
    "have a method to play which does nothing when no card is selected" in {
      val handcards = List(Card(symbol = CardSymbol.DIAMONDS, rank = CardRank.ACE), Card(symbol = CardSymbol.HEARTS, rank = CardRank.KING))
      val round = Round(handcards, selected = List(), blind = blind)
      round.play() should be(Failure(RoundError.NoCardsSelected))
    }
  }
  "Round" should {
    "have a method to play which does nothing when no turn is left" in {
      val handcards = List(Card(symbol = CardSymbol.DIAMONDS, rank = CardRank.ACE), Card(symbol = CardSymbol.HEARTS, rank = CardRank.KING))
      val round = Round(handcards, selected = List(0), blind = blind, handCounter = 4)
      round.play() should be(Failure(RoundError.NoPlaysRemaining))
    }
  }
  "Round" should {
    "have a method to play which does nothing turncounter is in illegal state" in {
      val handcards = List(Card(symbol = CardSymbol.DIAMONDS, rank = CardRank.ACE), Card(symbol = CardSymbol.HEARTS, rank = CardRank.KING))
      val round = Round(handcards, selected = List(0), blind = blind, handCounter = 5)
      round.play() should be(Failure(RoundError.NoPlaysRemaining))
    }
  }
  "Round" should {
    "have a method show the current hand as PokerHand" in {
      val handcards = List(Card(symbol = CardSymbol.DIAMONDS, rank = CardRank.ACE), Card(symbol = CardSymbol.HEARTS, rank = CardRank.ACE))
      val round = Round(handcards, selected = List(0, 1), blind = blind)
      round.currentHand() should be(PokerHands(handcards))
    }
  }
  "Round" should {
    "have a method show the current hand as PokerHand as empty" in {
      val round = Round(List(), selected = List(), blind = blind)
      round.currentHand() should be(PokerHands(PokerHandTypes.EMPTY, List(), List()))
    }
  }

  "Round.sort" should {
    val ts = Card(CardSymbol.SPADES, CardRank.TWO)
    val th = Card(CardSymbol.HEARTS, CardRank.TWO)
    val ks = Card(CardSymbol.SPADES, CardRank.KING)
    val kd = Card(CardSymbol.DIAMONDS, CardRank.KING)
    val ac = Card(CardSymbol.CLUBS, CardRank.ACE)
    val handcards = List(ks, th, ts, ac, kd)
    val round = Round(handcards = handcards, selected = List(1), handCounter = 2,
      discardCounter = 1, score = 40, blind = blind, rand = Random(123))

    "sort by rank, then symbol, when isRank is true" in {
      round.sort(true).get.handcards should be(List(ts, th, ks, kd, ac))
    }

    "sort by symbol, then rank, when isRank is false" in {
      round.sort(false).get.handcards should be(List(ts, ks, kd, th, ac))
    }

    "remember the chosen sort mode and change nothing else" in {
      round.sort(true).get should be(round.copy(handcards = List(ts, th, ks, kd, ac), isSortedRank = true))
      round.sort(false).get should be(round.copy(handcards = List(ts, ks, kd, th, ac), isSortedRank = false))
    }

    "keep sorting by symbol when cards are discarded after sort(false)" in {
      val result = round.sort(false).get.discard().get
      result.handcards.size should be(5)
      result.handcards should be(result.handcards.sortBy(c => (c.symbol.ordinal, c.rank.ordinal)))
    }

    "keep sorting by symbol when cards are played after sort(false)" in {
      val result = round.sort(false).get.play().get
      result.handcards.size should be(5)
      result.handcards should be(result.handcards.sortBy(c => (c.symbol.ordinal, c.rank.ordinal)))
    }

    "keep sorting by rank when cards are discarded after sort(true)" in {
      val result = round.sort(true).get.discard().get
      result.handcards.size should be(5)
      result.handcards should be(result.handcards.sortBy(c => (c.rank.ordinal, c.symbol.ordinal)))
    }
  }

  "Round.start()" should {
    val round = Round.start(Deck(), blind)

    "have 8 hand cards" in {
      round.handcards.size shouldBe 8
    }
    "have no selected cards and all counters on 0" in {
      round.selected shouldBe empty
      round.handCounter shouldBe 0
      round.discardCounter shouldBe 0
      round.score shouldBe 0
    }
    "start with the small blind" in {
      round.blind shouldBe Blind(Small, 3, 100, 1)
    }

    "Round" should {
      "be won when the score reaches the blind goal" in {
        val round = Round(List(), blind = blind, score = blind.goal)
        round.isWon should be(true)
      }
    }
    "Round" should {
      "be won when the score exceeds the blind goal" in {
        val round = Round(List(), blind = blind, score = blind.goal + 1)
        round.isWon should be(true)
      }
    }
    "Round" should {
      "not be won when the score is below the blind goal" in {
        val round = Round(List(), blind = blind, score = blind.goal - 1)
        round.isWon should be(false)
      }
    }
    "Round" should {
      "be lost when no plays are remaining" in {
        val round = Round(List(), blind = blind, handCounter = 4)
        round.isLost should be(true)
      }
    }
    "Round" should {
      "not be lost when plays are remaining" in {
        val round = Round(List(), blind = blind, handCounter = 3)
        round.isLost should be(false)
      }
    }
  }
}