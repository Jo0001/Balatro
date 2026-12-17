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
}
