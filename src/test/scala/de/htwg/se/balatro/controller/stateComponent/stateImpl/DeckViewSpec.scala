package de.htwg.se.balatro.controller.stateComponent.stateImpl

import org.scalamock.scalatest.MockFactory
import org.scalatest.matchers.should.Matchers
import org.scalatest.wordspec.AnyWordSpec
import de.htwg.se.balatro.model.gameComponent.GameInterface
import de.htwg.se.balatro.util.Action
import de.htwg.se.balatro.util.Phase

class DeckViewSpec extends AnyWordSpec with Matchers with MockFactory {
  "DeckViewState" should {
    "have its phase on DeckView" in {
      val state = DeckViewState()
      state.phase() shouldBe Phase.DeckView
    }
  }

  "DeckViewState" should {
    "stay unless back is used" in {
      val state = DeckViewState()
      val game = mock[GameInterface]

      val (newGame, newState) = state.handle(Action.ViewDeck, game).get
      newGame shouldBe game
      newState shouldBe state
    }
  }
  "DeckViewState" should {
    "go back to Playing if back is used" in {
      val state = DeckViewState()
      val game = mock[GameInterface]
      
      val (newGame, newState) = state.handle(Action.Back, game).get
      newGame shouldBe game
      newState.phase() shouldBe Phase.Playing
    }
  }
}
