package de.htwg.se.balatro.controller.stateComponent.stateImpl

import de.htwg.se.balatro.controller.stateComponent.GameStateInterface
import de.htwg.se.balatro.model.Game
import de.htwg.se.balatro.util.Action.Next
import de.htwg.se.balatro.util.{Action, Phase}

import scala.util.{Success, Try}

class RoundWonState extends GameStateInterface {
  def phase: Phase = Phase.RoundWon

  def handle(action: Action, game: Game): Try[(Game, GameStateInterface)] = action match {
    case Next => Success((game.nextRound(), PlayingState()))
    case _ => Success((game, this))
  }
}
