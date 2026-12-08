package de.htwg.se.balatro.view.tuiComponent.tuiImpl

import de.htwg.se.balatro.controller.controllerComponent.controllerImpl.Controller
import de.htwg.se.balatro.model.cardComponent.{Card, CardRank}
import de.htwg.se.balatro.model.gameComponent.gameImpl.{Game, Round}
import de.htwg.se.balatro.util.CardColor.*
import de.htwg.se.balatro.util.CardSymbol.*
import de.htwg.se.balatro.util.Phase.*
import de.htwg.se.balatro.util.*
import de.htwg.se.balatro.view.tuiComponent.tuiImpl.TUI
import org.scalatest.matchers.should.Matchers.*
import org.scalatest.wordspec.AnyWordSpec

class TUISpec extends AnyWordSpec {
  val controller = Controller()
  "TUI" should {
    "have a title with correct indentation" in {
      val title = "Small Blind"
      val tui = TUI(controller)
      val fullTitle = tui.createTitle(title, "<Score 20/300> || <Reward 3$> || <Ante 1/8> || <Round 1>".length, Console.RESET)
      val indentationSpaces = fullTitle.count(_ == ' ') - title.count(_ == ' ')
      indentationSpaces should be(23)
    }
  }
  "TUI" should {
    "have a statusbar" in {
      val tui = TUI(controller)
      val bar = tui.createStatusbar(20, 300, 3, 1, 8, 1)
      bar should be("<Score 20/300> || <Reward 3$> || <Ante 1/8> || <Round 1>")
    }
  }
  "TUI" should {
    "have a livescore" in {
      val tui = TUI(controller)
      val score = tui.createLiveScore(10, 2, "Pair")
      score should be(s"${Console.BLUE_B}10${Console.RESET}x${Console.RED_B}2${Console.RESET} Pair")
    }
  }
  "TUI" should {
    "have a RoundWon message" in {
      val tui = TUI(controller)
      val message = tui.createRoundWonMessage()
      message should be("You have won this round. Start the next round with 'next'")
    }
  }
  "TUI" should {
    "have a GameOver message" in {
      val tui = TUI(controller)
      val message = tui.createGameOverMessage()
      message should be("Game over :( Restart with the 'restart' command")
    }
  }
  "TUI" should {
    "have a menu" in {
      val tui = TUI(controller)
      tui.createMenu() should be(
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
           |use 'sort by suit' to sort the hand cards by suit""".stripMargin)
    }
  }
  "TUI" should {
    "have a diamond render" in {
      val tui = TUI(controller)
      tui.symbol2String(DIAMONDS) should be("♦")
    }
  }
  "TUI" should {
    "have a spades render" in {
      val tui = TUI(controller)
      tui.symbol2String(SPADES) should be("♠")
    }
  }
  "TUI" should {
    "have a hearts render" in {
      val tui = TUI(controller)
      tui.symbol2String(HEARTS) should be("♥")
    }
  }
  "TUI" should {
    "have a clubs render" in {
      val tui = TUI(controller)
      tui.symbol2String(CLUBS) should be("♣")
    }
  }

  "TUI" should {
    "have a mapping for the blue color render" in {
      val tui = TUI(controller)
      tui.color2ConsoleColor(BLUE) should be(Console.BLUE)
    }
  }
  "TUI" should {
    "have a mapping for the yellow color render" in {
      val tui = TUI(controller)
      tui.color2ConsoleColor(YELLOW) should be(Console.YELLOW)
    }
  }
  "TUI" should {
    "have a mapping for the red color render" in {
      val tui = TUI(controller)
      tui.color2ConsoleColor(RED) should be(Console.RED)
    }
  }
  "TUI" should {
    "have a mapping for the black color render" in {
      val tui = TUI(controller)
      tui.color2ConsoleColor(BLACK) should be(Console.BLACK + Console.WHITE_B)
    }
  }

  "TUI" should {
    "have a printable Yellow Diamonds Card" in {
      val tui = TUI(controller)
      val cardSnapshot = CardSnapshot(selected = false, symbol = CardSymbol.DIAMONDS, color = CardColor.YELLOW, rank = "Ace")
      tui.createCardRender(cardSnapshot) should be(s"${Console.YELLOW}Ace♦${Console.RESET}")
    }
  }
  "TUI" should {
    "have a printable selected Yellow Diamonds Card" in {
      val tui = TUI(controller)
      val cardSnapshot = CardSnapshot(selected = true, symbol = CardSymbol.DIAMONDS, color = CardColor.YELLOW, rank = "Ace")
      tui.createCardRender(cardSnapshot) should be(s"[${Console.YELLOW}Ace♦${Console.RESET}]")
    }
  }

  "TUI" should {
    "have a printable deck render" in {
      val tui = TUI(controller)
      val cards = List(
        CardSnapshot(selected = true, symbol = CardSymbol.DIAMONDS, color = CardColor.YELLOW, rank = "Ace"),
        CardSnapshot(selected = false, symbol = CardSymbol.HEARTS, color = CardColor.RED, rank = "King")
      )
      val bar = tui.createStatusbar(20, 300, 3, 1, 8, 1)
      //yes those spaces have to be there!
      tui.createHandView(bar.length, cards) should be(s"[${Console.YELLOW}Ace♦${Console.RESET}]                                             ${Console.RED}King♥${Console.RESET}")
    }
  }

  "TUI" should {
    "have a unknown command error" in {
      val tui = TUI(controller)
      tui.createCommandErrorMessage("ply") should be(s"${Console.RED}Unknown or misspelled command 'ply' ${Console.RESET}")
    }
  }
  "TUI" should {
    "have remaining hands/discards view" in {
      val tui = TUI(controller)
      tui.createRemaining(3, 2) should be(s"Hands:${Console.BLUE_B}2${Console.RESET} Discards:${Console.RED_B}3${Console.RESET}")
    }
  }
  "TUI" should {
    "have util method to distribute spaces (which ignores Console colors)" in {
      val tui = TUI(controller)
      //yes those spaces have to be there!
      tui.useSpace(20, List(s"Hands:${Console.BLUE_B}2${Console.RESET}", s"Discards:${Console.RED_B}3${Console.RESET}")) should be(s"Hands:${Console.BLUE_B}2${Console.RESET}   Discards:${Console.RED_B}3${Console.RESET}")
    }
  }
  "TUI" should {
    "have util method to distribute spaces (which works with single elements too)" in {
      val tui = TUI(controller)
      //yes those spaces have to be there!
      tui.useSpace(20, List(s"test")) should be(s"test")
    }
  }

  private val snapshot = GameSnapshot(
    blindName = "Small", score = 50, goal = 100, reward = 3, ante = 1, maxAnte = 8,
    roundCounter = 2, hands = 3, discards = 2, chips = 10, multiplier = 2,
    chipsTotal = 20, handName = "Pair",
    handcards = List(
      CardSnapshot(selected = false, rank = "ACE", color = CardColor.BLACK, symbol = CardSymbol.SPADES),
      CardSnapshot(selected = true, rank = "KING", color = CardColor.RED, symbol = CardSymbol.HEARTS)
    ), phase = Playing,
    deckView = controller.gameSnapshot.deckView
  )

  // ---------- createRender ----------
  "TUI.createRender" should {
    val tui = TUI(controller)
    val rendered = tui.createRender(snapshot)

    "show blind-names and Statusbar with all values if in PLAYING state" in {
      rendered should include("<Score 50/100>")
      rendered should include("<Reward 3$>")
      rendered should include("<Ante 1/8>")
      rendered should include("<Round 2>")
    }


    "have the menu" in {
      rendered should include("Menu")
      rendered should include("'play'")
      rendered should include("'discard'")
    }

    "return the same result on rerender of the same snapshot" in {
      tui.createRender(snapshot) shouldBe tui.createRender(snapshot)
    }
    "not show any error text when no error is set" in {
      val rendered = tui.createRender(snapshot.copy(lastError = None))
      RoundError.values.foreach { error =>
        rendered should not include error.getMessage.toUpperCase
      }
    }

    RoundError.values.foreach { error =>
      s"show the uppercase message for $error when it is set" in {
        val rendered = tui.createRender(snapshot.copy(lastError = Some(error)))
        rendered should include("\n" + error.getMessage.toUpperCase)
      }
    }

    "not append anything when no error is set" in {
      val rendered = tui.createRender(snapshot.copy(lastError = None))
      rendered should endWith(tui.createMenu())
    }
  }

  "TUI.createRender" should {
    val tui = TUI(controller)
    val rendered = tui.createRender(snapshot.copy(phase = GameOver))
    "show GameOver if in GAMEOVER state" in {
      rendered should be("Game over :( Restart with the 'restart' command")
    }
  }
  "TUI.createRender" should {
    val tui = TUI(controller)
    val rendered = tui.createRender(snapshot.copy(phase = RoundWon))
    "show Round Won message if in RoundWon state" in {
      rendered should be("You have won this round. Start the next round with 'next'")
    }
  }
  "TUI.createRender" should {
    val tui = TUI(controller)
    val rendered = tui.createRender(snapshot.copy(phase = GameWon))
    "show Game Won message if in GameWon state" in {
      rendered should be(s"${Console.GREEN}You have won the game! Congratulations!${Console.RESET} Start a new run with the 'restart' command")
    }
  }

  "TUI.createRender" should {
    val tui = TUI(controller)
    val rendered = tui.createRender(snapshot.copy(phase = DeckView))
    "show the deckview if in DeckView state" in {
      rendered should endWith("Use 'view deck' to view the remaining cards in the deck")
    }
  }

  "TUI" should {
    "have a deck view that ends with the hint" in {
      val tui = TUI(controller)
      tui.createDeckView() should endWith("\nUse 'view deck' to view the remaining cards in the deck")
    }
  }
  "TUI" should {
    "have a deck view that shows the cards in rows of 13" in {
      val tui = TUI(controller)
      val deckLines = tui.createDeckView().split("\n").toList.dropRight(1)
      val cardCount = controller.gameSnapshot.deckView.size
      deckLines.size should be((cardCount + 12) / 13)
      val cardsPerRow = deckLines.map(line => line.sliding(Console.RESET.length).count(_ == Console.RESET))
      cardsPerRow.dropRight(1).foreach(_ should be(13))
      cardsPerRow.last should be(cardCount - 13 * (deckLines.size - 1))
    }
  }
  "TUI" should {
    "have a deck view that brackets available cards" in {
      val tui = TUI(controller)
      val deckView = tui.createDeckView()
      controller.gameSnapshot.deckView.foreach { case (card, available) =>
        val render = tui.createCardRender(card)
        if available == 1 then deckView should include(s"[$render]")
        else deckView should include(s" $render ")
      }
    }
  }
  "TUI" should {
    "have a deck view that matches the expected layout" in {
      val tui = TUI(controller)
      val expectedCards = controller.gameSnapshot.deckView
        .map { case (card, available) =>
          val render = tui.createCardRender(card)
          if available == 1 then s"[$render]" else s" $render "
        }
        .grouped(13)
        .map(_.mkString(" "))
        .mkString("\n")
      tui.createDeckView() should be(expectedCards + "\nUse 'view deck' to view the remaining cards in the deck")
    }
  }

}
