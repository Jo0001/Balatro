package de.htwg.se.balatro.controller.stateComponent

import de.htwg.se.balatro.controller.stateComponent.impl.PlayingState
import de.htwg.se.balatro.model.gameComponent.GameInterface
import de.htwg.se.balatro.util.*

import scala.util.Try

trait GameStateInterface {
  def phase(): Phase
  def handle(action: Action, game: GameInterface): Try[(GameInterface, GameStateInterface)]
}

object GameStateInterface {
  def apply(): GameStateInterface = {
    new impl.PlayingState
  }

  def fromPhase(phase: Phase): GameStateInterface = phase match {
    case Phase.Playing => new impl.PlayingState
    case Phase.RoundWon => new impl.RoundWonState
    case Phase.GameOver => new impl.GameOverState
    case Phase.GameWon => new impl.GameWonState
    case Phase.DeckView => new impl.DeckViewState
  }
}
