package de.htwg.se.balatro.controller

import de.htwg.se.balatro.controller.stateComponent.stateImpl.{DeckViewState, PlayingState}
import de.htwg.se.balatro.model.gameComponent.BlindType.Small
import de.htwg.se.balatro.model.cardComponent.CardRank.ACE
import de.htwg.se.balatro.model.cardComponent.Card
import de.htwg.se.balatro.model.gameComponent.gameImpl.Game
import de.htwg.se.balatro.model.{Blind, Round}
import de.htwg.se.balatro.util.Action.{Back, ViewDeck}
import de.htwg.se.balatro.util.CardSymbol.*
import de.htwg.se.balatro.util.Phase.DeckView
import org.scalatest.matchers.must.Matchers.be
import org.scalatest.matchers.should.Matchers.{a, should, shouldBe}
import org.scalatest.wordspec.AnyWordSpec

class DeckViewSpec extends AnyWordSpec {
  "DeckViewState" should {
    val state = DeckViewState()
    "have its phase on DeckView" in {
      state.phase should be(DeckView)
    }
  }

  "DeckViewState" should {
    val state = DeckViewState()
    val round = Round(handcards = List(Card(DIAMONDS, ACE)), blind = Blind(Small, reward = 3, goal = 1000, ante = 1), selected = List(0))
    val game = Game(currentRound = round)
    "stay unless back is used" in {
      state.handle(ViewDeck, game).get._2 shouldBe state
    }
  }
  "DeckViewState" should {
    val state = DeckViewState()
    val round = Round(handcards = List(Card(DIAMONDS, ACE)), blind = Blind(Small, reward = 3, goal = 1000, ante = 1), selected = List(0))
    val game = Game(currentRound = round)
    "go back to Playing if back is used" in {
      state.handle(Back, game).get._2 shouldBe a[PlayingState]
    }
  }

}
