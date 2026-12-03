package de.htwg.se.balatro.controller

import de.htwg.se.balatro.model.Game
import de.htwg.se.balatro.util.Action.{Back, Restart}
import de.htwg.se.balatro.util.{Action, Phase}

import scala.util.{Success, Try}

class DeckViewState extends GameState {
  def phase: Phase = Phase.DeckView

  def handle(action: Action, game: Game): Try[(Game, GameState)] = action match {
    case Back => Success((game, PlayingState()))
    case _ => Success((game, this))
  }
}
