package de.htwg.se.balatro.controller.stateComponent.stateImpl

import de.htwg.se.balatro.controller.stateComponent.GameStateInterface
import de.htwg.se.balatro.model.Game
import de.htwg.se.balatro.util.Action.Restart
import de.htwg.se.balatro.util.{Action, Phase}

import scala.util.{Success, Try}

class GameOverState extends GameStateInterface {
  def phase: Phase = Phase.GameOver

  def handle(action: Action, game: Game): Try[(Game, GameStateInterface)] = action match {
    case Restart => Success((Game.start(), PlayingState()))
    case _ => Success((game, this))
  }
}