package de.htwg.se.balatro.controller.storageComponent

import de.htwg.se.balatro.model.Game

import scala.util.Try

trait GameStorageStrategyInterface {
  def save(game: Game): Try[Unit]

  def load(): Try[Game]
}
