package de.htwg.se.balatro.view.tuiComponent.impl.handler

import de.htwg.se.balatro.util.Action
import de.htwg.se.balatro.view.tuiComponent.impl.Result

trait InputHandler {
  def handle(input: String): Result[Action]
}
