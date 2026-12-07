package de.htwg.se.balatro.controller.stateComponent.stateImpl

import de.htwg.se.balatro.controller.stateComponent.GameStateInterface
import de.htwg.se.balatro.model.Game
import de.htwg.se.balatro.util.Action.Back
import de.htwg.se.balatro.util.{Action, Phase}

import scala.util.{Success, Try}

class DeckViewState extends GameStateInterface {
  def phase: Phase = Phase.DeckView

  def handle(action: Action, game: Game): Try[(Game, GameStateInterface)] = action match {
    case Back => Success((game, PlayingState()))
    case _ => Success((game, this))
  }
}
