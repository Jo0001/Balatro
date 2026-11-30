package de.htwg.se.balatro.model

import BlindType.*
import de.htwg.se.balatro.model.Game
import org.scalatest.matchers.should.Matchers.*
import org.scalatest.wordspec.AnyWordSpec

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
      game.select(List(1,2,3))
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
  
}