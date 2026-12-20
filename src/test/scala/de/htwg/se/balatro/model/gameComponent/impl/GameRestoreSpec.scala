package de.htwg.se.balatro.model.gameComponent.impl

import de.htwg.se.balatro.model.gameComponent.BlindType
import de.htwg.se.balatro.model.handComponent.HandEvaluatorInterface
import de.htwg.se.balatro.util.{CardColor, CardSnapshot, CardSymbol, GameSnapshot, Phase}
import org.scalamock.scalatest.MockFactory
import org.scalatest.matchers.should.Matchers
import org.scalatest.wordspec.AnyWordSpec

import scala.util.Random

class GameRestoreSpec extends AnyWordSpec with Matchers with MockFactory {

  private val two = CardSnapshot(false, "TWO", CardColor.BLACK, CardSymbol.SPADES)
  private val ace = CardSnapshot(true, "ACE", CardColor.RED, CardSymbol.HEARTS)

  private def snapshot(blindName: String = "Big", handcards: List[CardSnapshot] = List(two, ace)): GameSnapshot =
    GameSnapshot(blindName = blindName, score = 10, goal = 150, reward = 4, ante = 1, maxAnte = 8,
      roundCounter = 2, hands = 3, discards = 2, chips = 0, multiplier = 0, chipsTotal = 0,
      handName = "", handcards = handcards, phase = Phase.Playing, money = 7,
      deckView = List((ace, 1), (two, 0)))

  private def startedGame(): Game =
    Game.start(mock[HandEvaluatorInterface], new Random(42))

  "Game.restore" should {
    "rebuild the game from a snapshot" in {
      val game = startedGame().restore(snapshot()).get

      game.roundCounter() shouldBe 2
      game.score() shouldBe 10
      game.money() shouldBe 7
      game.remainingPlays() shouldBe 3
      game.remainingDiscards() shouldBe 2
      game.handCards().size shouldBe 2
      game.selected() shouldBe List(1)
      game.blindType() shouldBe BlindType.Big
      game.goal() shouldBe 150
      game.reward() shouldBe 4
    }

    "detect a hand sorted by rank" in {
      startedGame().restore(snapshot()).get.currentRound.isSortedRank shouldBe true
    }

    "detect a hand not sorted by rank" in {
      startedGame().restore(snapshot(handcards = List(ace, two))).get.currentRound.isSortedRank shouldBe false
    }

    "fail on an unknown blind" in {
      startedGame().restore(snapshot("Unknown")).isFailure shouldBe true
    }
  }
}