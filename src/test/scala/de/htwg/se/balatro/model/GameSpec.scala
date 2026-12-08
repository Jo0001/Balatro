package de.htwg.se.balatro.model

import de.htwg.se.balatro.model.cardComponent.{Card, CardRank}
import de.htwg.se.balatro.model.gameComponent.BlindType
import de.htwg.se.balatro.model.gameComponent.BlindType.*
import de.htwg.se.balatro.model.gameComponent.gameImpl.{Blind, Deck, Game, Round}
import de.htwg.se.balatro.util.CardSymbol
import de.htwg.se.balatro.util.CardSnapshot
import org.scalatest.matchers.should.Matchers.*
import org.scalatest.wordspec.AnyWordSpec

import scala.util.Random

class GameSpec extends AnyWordSpec {

  val blind = Blind(Small, 3, 100, 1)

  "Game.start()" should {

    "start with round 1" in {
      val game = Game.start()
      game.roundCounter shouldBe 1
    }
  }

  "Game.sort" should {
    val cards = List(
      Card(CardSymbol.SPADES, CardRank.KING),
      Card(CardSymbol.HEARTS, CardRank.TWO),
      Card(CardSymbol.CLUBS, CardRank.ACE),
      Card(CardSymbol.DIAMONDS, CardRank.FIVE)
    )
    val game = Game(currentRound = Round(handcards = cards, blind = blind), roundCounter = 3)

    "succeed and wrap the sorted round for both sort modes" in {
      List(true, false).foreach { isRank =>
        val expected = game.currentRound.sort(isRank)
        val result = game.sort(isRank)
        result.isSuccess shouldBe true
        result.get.currentRound shouldBe expected.get
      }
    }

    "keep exactly the same cards in the hand" in {
      List(true, false).foreach { isRank =>
        game.sort(isRank).get.currentRound.handcards should contain theSameElementsAs cards
      }
    }

    "leave the rest of the game untouched" in {
      val result = game.sort(true).get
      result.player shouldBe game.player
      result.roundCounter shouldBe 3
      result.ante shouldBe game.ante
    }
  }

  "Game" should {

    "be able to play" in {
      val game = Game(currentRound = Round(List(), blind = blind))
      game.play()
      game.roundCounter shouldBe 1
      game.ante shouldBe 8
    }
  }

  "Game" should {

    "have ante 8" in {
      val game = Game(currentRound = Round(List(), blind = blind))
      game.ante shouldBe 8
    }
  }

  "Game" should {

    "be able to discard" in {
      val game = Game(currentRound = Round(List(), blind = blind))
      game.discard()
      game.roundCounter shouldBe 1
      game.ante shouldBe 8
    }
  }

  "Game" should {

    "be able to select" in {
      val game = Game(currentRound = Round(List(), blind = blind))
      game.select(List(1, 2, 3))
      game.roundCounter shouldBe 1
      game.ante shouldBe 8
    }
  }

  "isFinalBlind" should {
    def gameWith(blindType: BlindType, ante: Int): Game =
      Game(currentRound = Round(handcards = Nil, blind = Blind(blindType, 1, 1, ante)))

    "be true for the boss blind of the last ante" in {
      gameWith(BlindType.Boss, 8).isFinalBlind shouldBe true
    }

    "be true for a boss blind beyond the last ante" in {
      gameWith(BlindType.Boss, 9).isFinalBlind shouldBe true
    }

    "be false for a boss blind before the last ante" in {
      gameWith(BlindType.Boss, 7).isFinalBlind shouldBe false
    }

    "be false for small and big blinds, even on the last ante" in {
      gameWith(BlindType.Small, 8).isFinalBlind shouldBe false
      gameWith(BlindType.Big, 8).isFinalBlind shouldBe false
    }
  }
  "Game.cardAvailable" should {
    val game = Game.start(new Random(42))
    val available = game.cardAvailable()
    val sortedFullDeck = Deck().deck.sortBy(c => (c.symbol.ordinal, c.rank.ordinal))
    val remaining = game.currentRound.deck.deck

    "contain every card of a full deck" in {
      available.size should be(sortedFullDeck.size)
    }
    
    "never mark a card as selected" in {
      available.foreach { case (snap, _) => snap.selected should be(false) }
    }

    "keep rank, color and symbol and sort by symbol, then rank" in {
      available.map(_._1) should be(
        sortedFullDeck.map(c => CardSnapshot(false, c.rank.toString, c.color, c.symbol))
      )
    }

    "mark exactly the cards of the current deck with 1 and all others with 0" in {
      available.map(_._2) should be(
        sortedFullDeck.map(c => if remaining.contains(c) then 1 else 0)
      )
    }

    "mark at least one card as available" in {
      available.exists(_._2 == 1) should be(true)
    }

    "mark at least one card as not available" in {
      available.exists(_._2 == 0) should be(true)
    }
  }

}