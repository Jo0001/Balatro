
package de.htwg.se.balatro.controller.stateComponent.stateImpl

import de.htwg.se.balatro.util.Action
import de.htwg.se.balatro.util.Phase
import org.scalamock.scalatest.MockFactory
import org.scalatest.matchers.should.Matchers
import org.scalatest.wordspec.AnyWordSpec
import de.htwg.se.balatro.model.gameComponent.GameInterface

class GameOverStateSpec extends AnyWordSpec with Matchers with MockFactory {

  "GameOverState" should {
    "have its phase on GameOver" in {
      val state = GameOverState()
      state.phase() shouldBe Phase.GameOver
    }

    List(Action.Play, Action.Discard, Action.Select(List(0))).foreach { action =>
      s"ignore $action and keep the finished game on screen" in {
        val state = GameOverState()
        val game = mock[GameInterface]

        val (newGame, newState) = state.handle(action, game).get
        newGame shouldBe game
        newState shouldBe state
      }
    }

    "start a fresh game on Restart" in {
      val state = GameOverState()
      val game = mock[GameInterface]
      val newGame = mock[GameInterface]

      (game.restart _).expects().returning(newGame)

      val (resultGame, resultState) = state.handle(Action.Restart, game).get
      resultGame shouldBe newGame
      resultState.phase() shouldBe Phase.Playing
    }
  }
}
 