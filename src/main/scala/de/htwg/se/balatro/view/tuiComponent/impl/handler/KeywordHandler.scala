package de.htwg.se.balatro.view.tuiComponent.impl.handler

import de.htwg.se.balatro.util.Action
import de.htwg.se.balatro.view.tuiComponent.impl.handler.{ChainHandler, InputHandler}

class KeywordHandler(keyword: String, action: Action, next: InputHandler) extends ChainHandler(next) {
  def tryHandle(input: String): Option[Action] = Option.when(input == keyword)(action)
}

