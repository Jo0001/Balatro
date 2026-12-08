package de.htwg.se.balatro.controller.stateComponent.stateImpl

import de.htwg.se.balatro.model.*
import de.htwg.se.balatro.model.gameComponent.BlindType
import de.htwg.se.balatro.model.gameComponent.gameImpl.{Blind, Game}
import de.htwg.se.balatro.util.{Action, Phase}
import org.scalatest.matchers.should.Matchers
import org.scalatest.wordspec.AnyWordSpec

import scala.util.Random

class GameWonStateSpec extends AnyWordSpec with Matchers {
  val game = Game.start(new Random(1))
  val state = GameWonState()

  "A GameWonState" should {
    "be in the GameWon phase" in {
      state.phase shouldBe Phase.GameWon
    }

    "start a fresh game in PlayingState on Restart" in {
      val result = state.handle(Action.Restart, game.copy(roundCounter = 24))
      result.isSuccess shouldBe true
      val (newGame, newState) = result.get
      newState shouldBe a[PlayingState]
      newGame.roundCounter shouldBe 1
      newGame.currentRound.blind shouldBe Blind(BlindType.Small, 3, 100, 1)
      newGame.currentRound.score shouldBe 0
    }

    "ignore every other action" in {
      val actions = List(Action.Play, Action.Discard, Action.Next, Action.Undo,
        Action.Redo, Action.Select(List(0)), Action.UnknownCommand)
      actions.foreach { action =>
        val (newGame, newState) = state.handle(action, game).get
        newGame shouldBe game
        newState should be theSameInstanceAs state
      }
    }
  }
}