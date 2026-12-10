package de.htwg.se.balatro.controller.stateComponent.stateImpl

import de.htwg.se.balatro.controller.stateComponent.GameStateInterface
import de.htwg.se.balatro.model.gameComponent.GameInterface
import de.htwg.se.balatro.util.Action.*
import de.htwg.se.balatro.util.{Action, Phase}

import scala.util.{Success, Try}

class PlayingState extends GameStateInterface {
  def phase(): Phase = Phase.Playing

  def handle(action: Action, game: GameInterface): Try[(GameInterface, GameStateInterface)] = action match {
    case Select(indices) => Success((game.select(indices), this))
    case Discard => game.discard().map(next => (next, this))
    case Play =>
      game.play().map { next =>
        if next.isRoundWon() then
          if next.isFinalBlind() then (next, GameWonState())
          else (next, RoundWonState())
        else if next.isRoundLost() then (next, GameOverState())
        else (next, this)
      }
    case ViewDeck => Success((game, DeckViewState()))
    case SortRank => game.sort(true).map(next => (next, this))
    case SortSuit => game.sort(false).map(next => (next, this))
    case _ => Success((game, this))
  }
}