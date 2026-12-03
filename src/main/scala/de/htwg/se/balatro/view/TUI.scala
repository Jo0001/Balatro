package de.htwg.se.balatro.view

import de.htwg.se.balatro.controller.Controller
import de.htwg.se.balatro.util.CardColor.*
import de.htwg.se.balatro.util.CardSymbol.*
import de.htwg.se.balatro.util.Result.*
import de.htwg.se.balatro.util.*
import de.htwg.se.balatro.util.Phase.*

import scala.annotation.tailrec
import scala.io.StdIn.readLine

class TUI(controller: Controller) extends Observer {

  controller.add(this)

  def createRender(gameSnapshot: GameSnapshot): String = {
    gameSnapshot.phase match {
      case Playing => {
        val statusbar = createStatusbar(gameSnapshot.score, gameSnapshot.goal, gameSnapshot.reward, gameSnapshot.ante, gameSnapshot.maxAnte, gameSnapshot.roundCounter)
        val remaining = createRemaining(gameSnapshot.discards, gameSnapshot.hands)
        val livescore = createLiveScore(gameSnapshot.chips, gameSnapshot.multiplier, gameSnapshot.handName)
        val error = gameSnapshot.lastError.map(err => "\n" + err.getMessage.toUpperCase).getOrElse("")
        s"${createTitle(gameSnapshot.blindName, statusbar.length, Console.BLUE_B)}\n$statusbar\n${useSpace(statusbar.length, List(livescore, remaining))}\n\n${createHandView(statusbar.length, gameSnapshot.handcards)}\n\n${createMenu()}$error"
      }
      case RoundWon => createRoundWonMessage()
      case GameOver => createGameOverMessage()
      case GameWon => createGameWonMessage()
      case DeckView => createDeckView()
    }
  }

  def createTitle(title: String, statusbarLength: Int, color: String): String = {
    val spaces = statusbarLength / 2 - title.length / 2
    " " * spaces + Console.UNDERLINED + color + title + Console.RESET //use space x-times and add title
  }

  def createStatusbar(current: Int, goal: Int, reward: Int, ante: Int, maxAnte: Int, round: Int): String =
    s"<Score $current/$goal> || <Reward $reward$$> || <Ante $ante/$maxAnte> || <Round $round>"

  def createLiveScore(chips: Int, mult: Int, name: String): String =
    s"${Console.BLUE_B}$chips${Console.RESET}x${Console.RED_B}$mult${Console.RESET} $name"

  def createRemaining(discardCounter: Int, handCounter: Int): String =
    s"Hands:${Console.BLUE_B}$handCounter${Console.RESET} Discards:${Console.RED_B}$discardCounter${Console.RESET}"

  def createMenu(): String =
    s"""${Console.UNDERLINED}Menu${Console.RESET}
       |Use 'select <cardnumber>' or 'select <cardnumberA cardnumberB ...> to select cards
       |Selecting the same card again will unselect it
       |Card numbers are starting with 1 (to not confuse non techy users)
       |Use 'play' to ... well play your selected cards
       |Use 'discard' to discard your selected cards
       |Use 'undo' to take back your last action
       |Use 'redo' to repeat what you took back
       |Use 'view deck' to view the remaining cards in the deck""".stripMargin

  def createHandView(statusbarLength: Int, cardSnapshots: List[CardSnapshot]): String =
    useSpace(statusbarLength, cardSnapshots.map(card => createCardRender(card)))

  def createCardRender(cardSnapshot: CardSnapshot): String =
    if (cardSnapshot.selected) {
      s"[${color2ConsoleColor(cardSnapshot.color)}${cardSnapshot.rank.toLowerCase.capitalize}${symbol2String(cardSnapshot.symbol)}${Console.RESET}]"
    } else {
      s"${color2ConsoleColor(cardSnapshot.color)}${cardSnapshot.rank.toLowerCase.capitalize}${symbol2String(cardSnapshot.symbol)}${Console.RESET}"
    }

  def createCommandErrorMessage(misspelled: String): String =
    s"${Console.RED}Unknown or misspelled command '$misspelled' ${Console.RESET}"

  def createRoundWonMessage(): String =
    "You have won this round. Start the next round with 'next'"

  def createGameOverMessage(): String =
    "Game over :( Restart with the 'restart' command"

  def createGameWonMessage(): String =
    s"${Console.GREEN}You have won the game! Congratulations!${Console.RESET} Start a new run with the 'restart' command"
    
  def createDeckView(): String =
    val snap = controller.gameSnapshot
    val spadesPortion = for (i <- 0 to 12)
      yield if snap.deckView(i)._2 == 1 then s"[${createCardRender(snap.deckView(i)._1)}]" else s"${createCardRender(snap.deckView(i)._1)}"
    val heartsPortion = for (i <- 13 to 25)
      yield if snap.deckView(i)._2 == 1 then s"[${createCardRender(snap.deckView(i)._1)}]" else s"${createCardRender(snap.deckView(i)._1)}"
    val diamondsPortion = for (i <- 26 to 38)
      yield if snap.deckView(i)._2 == 1 then s"[${createCardRender(snap.deckView(i)._1)}]" else s"${createCardRender(snap.deckView(i)._1)}"
    val clubsPortion = for (i <- 39 to 51)
      yield if snap.deckView(i)._2 == 1 then s"[${createCardRender(snap.deckView(i)._1)}]" else s"${createCardRender(snap.deckView(i)._1)}"
    val instruct = "use 'back' to return to the game"
    s"${spadesPortion}\n ${heartsPortion}\n ${diamondsPortion}\n ${clubsPortion}\n ${instruct}"
    

  def useSpace(length: Int, elements: List[String]): String =
    val ansiRegex = "\u001B\\[[0-?]*[ -/]*[@-~]"
    val visibleLength = elements.map(_.replaceAll(ansiRegex, "").length).sum
    val spaces = length - visibleLength
    val gaps = elements.length - 1
    val spacesPerGap = if (gaps > 0) spaces / gaps else 0

    elements.zipWithIndex.map { (element, i) =>
      element + (if (i < gaps) " " * spacesPerGap else "")
    }.mkString


  def symbol2String(symbol: CardSymbol): String =
    symbol match {
      case DIAMONDS =>
        "♦"
      case SPADES =>
        "♠"
      case HEARTS =>
        "♥"
      case CLUBS =>
        "♣"
    }

  def color2ConsoleColor(cardColor: CardColor): String = {
    cardColor match {
      case BLUE => Console.BLUE
      case YELLOW => Console.YELLOW
      case RED => Console.RED
      case BLACK => Console.BLACK + Console.WHITE_B
    }
  }

  // $COVERAGE-OFF$
  @SuppressWarnings(Array("stryker4s.mutation.StringLiteral"))
  override def update(): Unit = {
    println(createRender(controller.gameSnapshot))
    print(">")
  }

  val parser = Parser()

  def run(): Unit = {
    update() //initial render
    runloop()
  }

  @SuppressWarnings(Array("stryker4s.mutation.StringLiteral"))
  @tailrec
  final def runloop(): Unit =
    val line = readLine()
    parser.parse(line) match {
      case Err(message) =>
        println(createCommandErrorMessage(line))
        print(">")
      case Ok(action) =>
        controller.handle(action)
    }
    runloop()
}

// $COVERAGE-ON$