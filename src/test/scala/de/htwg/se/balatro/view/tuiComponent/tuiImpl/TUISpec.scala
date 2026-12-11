package de.htwg.se.balatro.view.tuiComponent.tuiImpl

import de.htwg.se.balatro.controller.controllerComponent.ControllerInterface
import de.htwg.se.balatro.util.*
import de.htwg.se.balatro.util.CardColor.*
import de.htwg.se.balatro.util.CardSymbol.*
import de.htwg.se.balatro.util.Phase.*
import org.scalamock.scalatest.MockFactory
import org.scalatest.matchers.should.Matchers
import org.scalatest.wordspec.AnyWordSpec

class TUISpec extends AnyWordSpec with Matchers with MockFactory {

  private def tuiWith(controller: ControllerInterface): TUI = {
    (controller.add _).expects(*).once()
    new TUI(using controller)
  }

  private def tui(): TUI = tuiWith(mock[ControllerInterface])

  private val snapshot = GameSnapshot(
    blindName = "Small", score = 50, goal = 100, reward = 3, ante = 1, maxAnte = 8,
    roundCounter = 2, hands = 3, discards = 2, chips = 10, multiplier = 2,
    chipsTotal = 20, handName = "Pair",
    handcards = List(
      CardSnapshot(selected = false, rank = "ACE", color = CardColor.BLACK, symbol = CardSymbol.SPADES),
      CardSnapshot(selected = true, rank = "KING", color = CardColor.RED, symbol = CardSymbol.HEARTS)
    ),
    phase = Playing,
    deckView = List()
  )

  private val fullDeckView: List[(CardSnapshot, Int)] =
    for {
      symbol <- CardSymbol.values.toList
      i <- (1 to 13).toList
    } yield (CardSnapshot(false, s"R$i", CardColor.values(symbol.ordinal % 4), symbol), i % 2)

  private val deckHint = "Use 'view deck' to view the remaining cards in the deck"

  "TUI" should {

    "register itself as an observer at the controller" in {
      val controller = mock[ControllerInterface]
      (controller.add _).expects(*).once()
      new TUI(using controller)
    }

    "have a title with correct indentation" in {
      val title = "Small Blind"
      val fullTitle = tui().createTitle(title, "<Score 20/300> || <Reward 3$> || <Ante 1/8> || <Round 1>".length, Console.RESET)
      val indentationSpaces = fullTitle.count(_ == ' ') - title.count(_ == ' ')
      indentationSpaces shouldBe 23
    }

    "have a statusbar" in {
      val bar = tui().createStatusbar(20, 300, 3, 1, 8, 1)
      bar shouldBe "<Score 20/300> || <Reward 3$> || <Ante 1/8> || <Round 1>"
    }

    "have a livescore" in {
      val score = tui().createLiveScore(10, 2, "Pair")
      score shouldBe s"${Console.BLUE_B}10${Console.RESET}x${Console.RED_B}2${Console.RESET} Pair"
    }

    "have a RoundWon message" in {
      val message = tui().createRoundWonMessage()
      message shouldBe "You have won this round. Start the next round with 'next'"
    }

    "have a GameOver message" in {
      val message = tui().createGameOverMessage()
      message shouldBe "Game over :( Restart with the 'restart' command"
    }

    "have a GameWon message" in {
      tui().createGameWonMessage() shouldBe
        s"${Console.GREEN}You have won the game! Congratulations!${Console.RESET} Start a new run with the 'restart' command"
    }

    "have a menu" in {
      tui().createMenu() shouldBe
        s"""${Console.UNDERLINED}Menu${Console.RESET}
           |Use 'select <cardnumber>' or 'select <cardnumberA cardnumberB ...> to select cards
           |Selecting the same card again will unselect it
           |Card numbers are starting with 1 (to not confuse non techy users)
           |Use 'play' to ... well play your selected cards
           |Use 'discard' to discard your selected cards
           |Use 'undo' to take back your last action
           |Use 'redo' to repeat what you took back
           |Use 'view deck' to view the remaining cards in the deck
           |Use 'sort by rank' to sort the hand cards by rank
           |use 'sort by suit' to sort the hand cards by suit""".stripMargin
    }

    List(DIAMONDS -> "♦", SPADES -> "♠", HEARTS -> "♥", CLUBS -> "♣").foreach { (symbol, text) =>
      s"render $symbol as $text" in {
        tui().symbol2String(symbol) shouldBe text
      }
    }

    List(BLUE -> Console.BLUE, YELLOW -> Console.YELLOW, RED -> Console.RED,
      BLACK -> (Console.BLACK + Console.WHITE_B)).foreach { (color, console) =>
      s"map $color to its console color" in {
        tui().color2ConsoleColor(color) shouldBe console
      }
    }

    "render an unselected card" in {
      val card = CardSnapshot(selected = false, symbol = DIAMONDS, color = YELLOW, rank = "Ace")
      tui().createCardRender(card) shouldBe s"${Console.YELLOW}Ace♦${Console.RESET}"
    }

    "render a selected card in brackets" in {
      val card = CardSnapshot(selected = true, symbol = DIAMONDS, color = YELLOW, rank = "Ace")
      tui().createCardRender(card) shouldBe s"[${Console.YELLOW}Ace♦${Console.RESET}]"
    }

    "render the hand view with the cards spread over the statusbar width" in {
      val cards = List(
        CardSnapshot(selected = true, symbol = DIAMONDS, color = YELLOW, rank = "Ace"),
        CardSnapshot(selected = false, symbol = HEARTS, color = RED, rank = "King")
      )
      val bar = tui().createStatusbar(20, 300, 3, 1, 8, 1)
      // statusbar is 56 wide, the two cards need 11 -> 45 spaces in between
      tui().createHandView(bar.length, cards) shouldBe
        s"[${Console.YELLOW}Ace♦${Console.RESET}]" + " " * 45 + s"${Console.RED}King♥${Console.RESET}"
    }

    "have an unknown command error" in {
      tui().createCommandErrorMessage("ply") shouldBe
        s"${Console.RED}Unknown or misspelled command 'ply' ${Console.RESET}"
    }

    "have remaining hands/discards view" in {
      tui().createRemaining(3, 2) shouldBe s"Hands:${Console.BLUE_B}2${Console.RESET} Discards:${Console.RED_B}3${Console.RESET}"
    }

    "have util method to distribute spaces (which ignores Console colors)" in {
      //yes those spaces have to be there!
      tui().useSpace(20, List(s"Hands:${Console.BLUE_B}2${Console.RESET}", s"Discards:${Console.RED_B}3${Console.RESET}")) should be(s"Hands:${Console.BLUE_B}2${Console.RESET}   Discards:${Console.RED_B}3${Console.RESET}")
    }

    "have util method to distribute spaces (which works with single elements too)" in {
      //yes those spaces have to be there!
      tui().useSpace(20, List(s"test")) should be(s"test")
    }
  }

  // ---------- createRender ----------
  "TUI.createRender" should {

    "show blind-names and Statusbar with all values if in PLAYING state" in {
      val rendered = tui().createRender(snapshot)
      rendered should include("<Score 50/100>")
      rendered should include("<Reward 3$>")
      rendered should include("<Ante 1/8>")
      rendered should include("<Round 2>")
    }


    "have the menu" in {
      val rendered = tui().createRender(snapshot)
      rendered should include("Menu")
      rendered should include("'play'")
      rendered should include("'discard'")
    }

    "return the same result on rerender of the same snapshot" in {
      val t = tui()
      t.createRender(snapshot) shouldBe t.createRender(snapshot)
    }
    "not show any error text when no error is set" in {
      val rendered = tui().createRender(snapshot.copy(lastError = None))
      RoundError.values.foreach { error =>
        rendered should not include error.getMessage.toUpperCase
      }
      rendered should endWith(tui().createMenu())
    }

    RoundError.values.foreach { error =>
      s"show the uppercase message for $error when it is set" in {
        val rendered = tui().createRender(snapshot.copy(lastError = Some(error)))
        rendered should include("\n" + error.getMessage.toUpperCase)
      }
    }

    "show GameOver if in GAMEOVER state" in {
      val rendered = tui().createRender(snapshot.copy(phase = GameOver))
      rendered shouldBe "Game over :( Restart with the 'restart' command"
    }

    "show Round Won message if in RoundWon state" in {
      val rendered = tui().createRender(snapshot.copy(phase = RoundWon))
      rendered shouldBe "You have won this round. Start the next round with 'next'"
    }

    "show the GameWon message in the GameWon phase" in {
      tui().createRender(snapshot.copy(phase = GameWon)) shouldBe
        s"${Console.GREEN}You have won the game! Congratulations!${Console.RESET} Start a new run with the 'restart' command"
    }

    "show the deck view in the DeckView phase" in {
      val controller = mock[ControllerInterface]
      val t = tuiWith(controller)
      (controller.gameSnapshot _).expects().returning(snapshot.copy(deckView = fullDeckView))

      t.createRender(snapshot.copy(phase = DeckView)) should endWith(deckHint)
    }
  }

  "TUI.createDeckView" should {
    "have a deck view that ends with the hint" in {
      val controller = mock[ControllerInterface]
      val t = tuiWith(controller)
      (controller.gameSnapshot _).expects().returning(snapshot.copy(deckView = fullDeckView))

      t.createDeckView() should endWith("\n" + deckHint)
    }

    "have a deck view that shows the cards in rows of 13" in {
      val controller = mock[ControllerInterface]
      val t = tuiWith(controller)
      (controller.gameSnapshot _).expects().returning(snapshot.copy(deckView = fullDeckView))

      val deckLines = t.createDeckView().split("\n").toList.dropRight(1)
      deckLines.size shouldBe 4
      deckLines.foreach { line =>
        line.sliding(Console.RESET.length).count(_ == Console.RESET) shouldBe 13
      }
    }

    "bracket available cards and pad unavailable ones" in {
      val controller = mock[ControllerInterface]
      val t = tuiWith(controller)
      (controller.gameSnapshot _).expects().returning(snapshot.copy(deckView = fullDeckView))

      val deckView = t.createDeckView()
      fullDeckView.foreach { (card, available) =>
        val render = t.createCardRender(card)
        if available == 1 then deckView should include(s"[$render]")
        else deckView should include(s" $render ")
      }
    }

    "have a deck view that matches the expected layout" in {
      val controller = mock[ControllerInterface]
      val t = tuiWith(controller)
      (controller.gameSnapshot _).expects().returning(snapshot.copy(deckView = fullDeckView))

      val expectedCards = fullDeckView
        .map { (card, available) =>
          val render = t.createCardRender(card)
          if available == 1 then s"[$render]" else s" $render "
        }
        .grouped(13)
        .map(_.mkString(" "))
        .mkString("\n")

      t.createDeckView() shouldBe expectedCards + "\n" + deckHint
    }
  }
}
