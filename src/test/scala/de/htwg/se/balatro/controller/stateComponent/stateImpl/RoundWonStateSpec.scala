package de.htwg.se.balatro.controller.stateComponent.stateImpl

import org.scalamock.scalatest.MockFactory
import org.scalatest.matchers.should.Matchers
import org.scalatest.wordspec.AnyWordSpec
import de.htwg.se.balatro.model.gameComponent.GameInterface
import de.htwg.se.balatro.util.Action
import de.htwg.se.balatro.util.Phase

class RoundWonStateSpec extends AnyWordSpec with Matchers with MockFactory {

  "RoundWonState" should {

    "have its phase on RoundWon" in {
      val state = RoundWonState()
      state.phase() shouldBe Phase.RoundWon
    }

    List(Action.Play, Action.Discard, Action.Select(List(0))).foreach { action =>
      s"ignore $action and wait for the player" in {
        val state = RoundWonState()
        val game = mock[GameInterface]
        val (newGame, newState) = state.handle(action, game).get
        newGame shouldBe game
        newState shouldBe state
      }
    }

    "go to PlayingState on Next" in {
      val state = RoundWonState()
      val game = mock[GameInterface]
      val newGame = mock[GameInterface]

      (game.nextRound _).expects().returning(newGame)
      val (resultGame, resultState) = state.handle(Action.Next, game).get
      resultGame shouldBe newGame
      resultState.phase() shouldBe Phase.Playing

    }
  }
}