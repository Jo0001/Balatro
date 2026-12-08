package de.htwg.se.balatro.view.tuiComponent.tuiImpl.handler

import de.htwg.se.balatro.view.tuiComponent.tuiImpl.Result.*
import de.htwg.se.balatro.util.Action
import de.htwg.se.balatro.view.tuiComponent.tuiImpl.Result

class EndOfChain extends InputHandler {
  def handle(input: String): Result[Action] =
    Err(s"Unknown or misspelled command '$input'")
}
  
