package de.htwg.se.balatro.model

import BlindType.*
import de.htwg.se.balatro.model.Game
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