package de.htwg.se.balatro.controller.stateComponent.stateImpl

import de.htwg.se.balatro.controller.stateComponent.GameStateInterface
import de.htwg.se.balatro.model.gameComponent.GameInterface
import de.htwg.se.balatro.util.Action.Restart
import de.htwg.se.balatro.util.{Action, Phase}

import scala.util.{Success, Try}

class GameOverState extends GameStateInterface {
  def phase(): Phase = Phase.GameOver

  def handle(action: Action, game: GameInterface): Try[(GameInterface, GameStateInterface)] = action match {
    case Restart => Success((game.restart(), PlayingState()))
    case _ => Success((game, this))
  }
}