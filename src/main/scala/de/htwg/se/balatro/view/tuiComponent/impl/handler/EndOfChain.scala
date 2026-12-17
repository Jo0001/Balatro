package de.htwg.se.balatro.view.tuiComponent.impl.handler

import de.htwg.se.balatro.view.tuiComponent.impl.Result.*
import de.htwg.se.balatro.util.Action
import de.htwg.se.balatro.view.tuiComponent.impl.Result

class EndOfChain extends InputHandler {
  def handle(input: String): Result[Action] =
    Err(s"Unknown or misspelled command '$input'")
}
  
