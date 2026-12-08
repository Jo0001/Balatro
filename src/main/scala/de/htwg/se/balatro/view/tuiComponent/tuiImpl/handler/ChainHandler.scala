package de.htwg.se.balatro.view.tuiComponent.tuiImpl.handler

import de.htwg.se.balatro.view.tuiComponent.tuiImpl.Result.*
import de.htwg.se.balatro.util.Action
import de.htwg.se.balatro.view.tuiComponent.tuiImpl.Result
import de.htwg.se.balatro.view.tuiComponent.tuiImpl.handler.InputHandler

abstract class ChainHandler(next: InputHandler) extends InputHandler {
  def tryHandle(input: String): Option[Action]

  def handle(input: String): Result[Action] =
    tryHandle(input) match {
      case Some(action) => Ok(action)
      case None         => next.handle(input)
    }
}
