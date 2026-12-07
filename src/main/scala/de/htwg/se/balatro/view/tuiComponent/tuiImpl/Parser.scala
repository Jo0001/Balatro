package de.htwg.se.balatro.view.tuiComponent.tuiImpl

import de.htwg.se.balatro.util.Action.*
import de.htwg.se.balatro.util.{Action, Result}
import de.htwg.se.balatro.view.tuiComponent.tuiImpl.handler.{EndOfChain, KeywordHandler, SelectHandler}


class Parser {
  val h12 = KeywordHandler("exit", Exit, EndOfChain())
  val h11 = KeywordHandler("sort by suit", SortSuit, h12)
  val h10 = KeywordHandler("sort by rank", SortRank, h11)
  val h9 = KeywordHandler("back", Back, h10)
  val h8 = KeywordHandler("view deck", ViewDeck, h9)
  val h7 = KeywordHandler("redo", Redo, h8)
  val h6 = KeywordHandler("undo", Undo, h7)
  val h5 = KeywordHandler("restart", Restart, h6)
  val h4 = KeywordHandler("next", Next, h5)
  val h3 = KeywordHandler("discard", Discard, h4)
  val h2 = KeywordHandler("play", Play, h3)
  val h1 = SelectHandler(h2)
  val chain = h1

  def parse(input: String): Result[Action] = {
    val cleanInput = input.toLowerCase.strip().replaceAll("\\s+", " ") //remove all unnecessary whitespaces
    chain.handle(cleanInput)
  }

}
