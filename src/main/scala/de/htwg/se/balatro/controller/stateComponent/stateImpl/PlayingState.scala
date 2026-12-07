package de.htwg.se.balatro.controller.stateComponent.stateImpl

import de.htwg.se.balatro.controller.stateComponent.GameStateInterface
import de.htwg.se.balatro.model.Game
import de.htwg.se.balatro.util.Action.*
import de.htwg.se.balatro.util.{Action, Phase}

import scala.util.{Success, Try}

class PlayingState extends GameStateInterface {
  def phase: Phase = Phase.Playing

  def handle(action: Action, game: Game): Try[(Game, GameStateInterface)] = action match {
    case Select(indices) => Success((game.select(indices), this))
    case Discard => game.discard().map(next => (next, this))
    case Play =>
      game.play().map { next =>
        val round = next.currentRound
        if round.score >= round.blind.goal then
          if next.isFinalBlind then (next, GameWonState())
          else (next, RoundWonState())
        else if round.remainingPlays == 0 then (next, GameOverState())
        else (next, this)
      }
    case ViewDeck => Success((game, DeckViewState()))
    case SortRank => game.sort(true).map(next => (next, this))
    case SortSuit => game.sort(false).map(next => (next, this))
    case _ => Success((game, this))
  }
}