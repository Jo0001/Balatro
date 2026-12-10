package de.htwg.se.balatro.controller.stateComponent.stateImpl

import de.htwg.se.balatro.util.Action
import de.htwg.se.balatro.util.Phase
import org.scalamock.scalatest.MockFactory
import org.scalatest.matchers.should.Matchers
import org.scalatest.wordspec.AnyWordSpec
import de.htwg.se.balatro.model.gameComponent.GameInterface

class GameWonStateSpec extends AnyWordSpec with Matchers with MockFactory {

  "A GameWonState" should {
    "be in the GameWon phase" in {
      val state = GameWonState()
      state.phase() shouldBe Phase.GameWon
    }

    "start a fresh game in PlayingState on Restart" in {
      val state = GameWonState()
      val game = mock[GameInterface]
      val newGame = mock[GameInterface]

      (game.restart _).expects().returning(newGame)

      val (resultGame, resultState) = state.handle(Action.Restart, game).get
      resultGame shouldBe newGame
      resultState.phase() shouldBe Phase.Playing
    }

    List(Action.Play, Action.Discard, Action.Select(List(0))).foreach { action =>
      s"ignore $action" in {
        val state = GameWonState()
        val game = mock[GameInterface]

        val (newGame, newState) = state.handle(action, game).get
        newGame shouldBe game
        newState shouldBe state
      }
    }
  }
}