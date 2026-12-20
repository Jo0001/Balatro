package de.htwg.se.balatro.view.guiComponent.impl

import com.google.inject.Inject
import de.htwg.se.balatro.controller.controllerComponent.ControllerInterface
import de.htwg.se.balatro.util.*
import de.htwg.se.balatro.util.Action.*
import de.htwg.se.balatro.util.Phase.DeckView
import de.htwg.se.balatro.view.guiComponent.GUIInterface
import scalafx.Includes.*
import scalafx.animation.FadeTransition
import scalafx.application.JFXApp3.PrimaryStage
import scalafx.application.{JFXApp3, Platform}
import scalafx.geometry.Pos
import scalafx.scene.Scene
import scalafx.scene.control.*
import scalafx.scene.image.Image
import scalafx.scene.input.{ContextMenuEvent, KeyCode, KeyEvent}
import scalafx.scene.layout.*
import scalafx.stage.{Modality, Stage}
import scalafx.util.Duration


class GUI @Inject()(controller: ControllerInterface) extends GUIInterface with JFXApp3 with Observer {

  private var currentThemeUrl: String = getClass.getResource("/styles/default.css").toExternalForm

  private lazy val blindLabel = new Label {
    text = "BLINDLABEL"
    id = "blindLabel"
  }
  private lazy val scoreLabel = new Label {
    text = "SCORELABEL"
    id = "scoreLabel"
  }
  private lazy val rewardLabel = new Label {
    text = "REWARDLABEL"
    id = "rewardLabel"
  }
  private lazy val currentScoreLabel = new Label {
    text = "CURRENTSCORELABEL"
    id = "currentScoreLabel"
  }
  private lazy val handTypeLabel = new Label {
    text = "handTypeLabel"
    id = "handTypeLabel"
  }
  private lazy val chipsLabel = new Label {
    text = "chipsLabel"
    id = "chipsLabel"
  }
  private lazy val multiplyerLabel = new Label {
    text = "multiplyerLabel"
    id = "multiplyerLabel"
  }
  private lazy val multiplySign = new Label {
    text = "X"
    id = "multiplySign"
  }
  private lazy val handLabel = new Label {
    text = "handLabel"
    id = "handLabel"
  }
  private lazy val discardLabel = new Label {
    text = "discardLabel"
    id = "discardLabel"
  }
  private lazy val moneyLabel = new Label {
    text = "moneyLabel"
    id = "moneyLabel"
  }
  private lazy val anteLabel = new Label {
    text = "anteLabel"
    id = "anteLabel"
  }
  private lazy val roundLabel = new Label {
    text = "roundLabel"
    id = "roundLabel"
  }

  private lazy val playButton = new Button {
    text = "Play"
    id = "playButton"
    onAction = _ => controller.handle(Play)
  }
  private lazy val sortRankButton = new Button {
    text = "Sort (Rank)"
    id = "sortRankButton"
    onAction = _ => controller.handle(SortRank)
  }
  private lazy val sortSuitButton = new Button {
    text = "Sort (Suit)"
    id = "sortSuitButton"
    onAction = _ => controller.handle(SortSuit)
  }
  private lazy val discardButton = new Button {
    text = "Discard"
    id = "discardButton"
    onAction = _ => controller.handle(Discard)
  }

  private lazy val cardHolderBox = new HBox {
    id = "cardHolderBox"
  }
  private lazy val calcPane = new GridPane {
    id = "calcPane"
    columnConstraints = Seq(45.0, 10.0, 45.0).map(w => new ColumnConstraints {
      percentWidth = w
    })
    add(chipsLabel, 0, 0)
    add(multiplySign, 1, 0)
    add(multiplyerLabel, 2, 0)
  }

  private lazy val overlayTitle = new Label {
    id = "overlayTitle"
  }
  private lazy val overlaySub = new Label {
    id = "overlaySub"
  }
  private lazy val overlayButton = new Button {
    id = "overlayButton"
  }
  private lazy val toastLabel = new Label {
    id = "toastLabel"
    opacity = 0
    mouseTransparent = true
  }
  private lazy val overlay = new VBox {
    id = "overlay"
    alignment = Pos.Center
    spacing = 15
    visible = false
    children = Seq(overlayTitle, overlaySub, overlayButton)
  }
  private lazy val deckViewButton = new Button {
    text = "View Deck"
    id = "deckViewButton"
    onAction = _ => {
      controller.handle(ViewDeck)
    }
  }

  override def start(): Unit = {
    stage = new PrimaryStage {
      title = "Balatro"
      resizable = false
      onCloseRequest = event => {
        controller.handle(Action.Exit)
      }
      icons += new Image(getClass.getResourceAsStream("/icon.jpeg"))
      scene = new Scene(1220, 450) {
        stylesheets += getClass.getResource("/styles/style.css").toExternalForm
        stylesheets += getClass.getResource("/styles/default.css").toExternalForm

        val cssFiles = Seq("/styles/default.css", "/styles/neon.css", "/styles/gray.css", "/styles/retro.css")

        val menu = new ContextMenu()

        val themes = cssFiles.map { resourcePath =>
          val cssUrl = Option(getClass.getResource(resourcePath))
            .getOrElse(throw new IllegalArgumentException(s"CSS resource not found: $resourcePath"))
            .toExternalForm

          val name = resourcePath.split('/').last.stripSuffix(".css")

          val item = new MenuItem() {
            style = "-fx-text-fill: black;"
          }

          (cssUrl, name, item)
        }

        def refresh(): Unit = themes.foreach { case (cssUrl, name, item) =>
          item.text = (if (stylesheets.contains(cssUrl)) "✓ " else "    ") + name
        }

        themes.foreach { case (cssUrl, _, item) =>
          item.onAction = _ => {
            themes.foreach { case (otherUrl, _, _) => stylesheets -= otherUrl }
            stylesheets += cssUrl
            currentThemeUrl = cssUrl
            refresh()
          }
          menu.items.add(item)
        }

        refresh()


        def fill(nodes: Labeled*): Unit = nodes.foreach { n =>
          n.maxWidth = Double.MaxValue
          n.maxHeight = Double.MaxValue
        }

        fill(blindLabel, scoreLabel, rewardLabel, currentScoreLabel, handTypeLabel,
          chipsLabel, multiplySign, multiplyerLabel, handLabel, discardLabel, moneyLabel,
          anteLabel, roundLabel,
          playButton, sortRankButton, sortSuitButton, discardButton, deckViewButton)

        Seq(blindLabel, scoreLabel, rewardLabel, currentScoreLabel, handTypeLabel,
          chipsLabel, multiplyerLabel, handLabel, discardLabel, moneyLabel,
          anteLabel, roundLabel).foreach(_.styleClass += "stat")

        val gamePane = new BorderPane {
          left = new GridPane {
            id = "leftPane"
            columnConstraints = Seq.fill(2)(new ColumnConstraints {
              percentWidth = 50
            })
            add(blindLabel, 0, 0, 2, 1)
            add(tile("Score at least", scoreLabel), 0, 1)
            add(tile("Reward", rewardLabel), 1, 1)
            add(tile("Round score", currentScoreLabel), 0, 2, 2, 1)
            add(handTypeLabel, 0, 3, 2, 1)
            add(calcPane, 0, 4, 2, 1)
            add(tile("Hands", handLabel), 0, 5)
            add(tile("Discards", discardLabel), 1, 5)
            add(moneyLabel, 0, 6, 2, 1)
            add(tile("Ante", anteLabel), 0, 7)
            add(tile("Round", roundLabel), 1, 7)
          }
          center = new VBox {
            id = "centerBox"
            VBox.setVgrow(cardHolderBox, Priority.Always)
            children += cardHolderBox
            alignment = Pos.Center
            children += new GridPane {
              hgap = 10
              maxWidth = 1160
              alignment = Pos.Center
              columnConstraints = Seq.fill(8)(new ColumnConstraints {
                percentWidth = 100.0 / 8
              })
              add(playButton, 0, 0, 2, 1)
              add(sortRankButton, 2, 0, 1, 1)
              add(sortSuitButton, 3, 0, 1, 1)
              add(discardButton, 4, 0, 2, 1)
              add(deckViewButton, 6, 0, 2, 1)
            }
            children += toastLabel
          }
        }

        val rootPane = new StackPane {
          children = Seq(gamePane, overlay) //left to right = bottom to top layer
        }
        root = rootPane

        rootPane.onContextMenuRequested = (event: ContextMenuEvent) => {
          menu.show(rootPane, event.screenX, event.screenY)
          event.consume()
        }

        onKeyPressed = (e: KeyEvent) => {
          e.code match {
            case KeyCode.P => controller.handle(Play)
            case KeyCode.D => controller.handle(Discard)
            case KeyCode.U => controller.handle(Undo)
            case KeyCode.R => controller.handle(Redo)
            case KeyCode.N => controller.handle(Next)
            case KeyCode.V => controller.handle(ViewDeck)
            case KeyCode.Digit1 | KeyCode.Numpad1 => controller.handle(Select(List(0)))
            case KeyCode.Digit2 | KeyCode.Numpad2 => controller.handle(Select(List(1)))
            case KeyCode.Digit3 | KeyCode.Numpad3 => controller.handle(Select(List(2)))
            case KeyCode.Digit4 | KeyCode.Numpad4 => controller.handle(Select(List(3)))
            case KeyCode.Digit5 | KeyCode.Numpad5 => controller.handle(Select(List(4)))
            case KeyCode.Digit6 | KeyCode.Numpad6 => controller.handle(Select(List(5)))
            case KeyCode.Digit7 | KeyCode.Numpad7 => controller.handle(Select(List(6)))
            case KeyCode.Digit8 | KeyCode.Numpad8 => controller.handle(Select(List(7)))
            case _ => ()
          }
        }
      }
    }
    controller.add(this)
    controller.notifyObservers()
  }

  private lazy val second: Stage = new Stage {
    title = "Remaining Deck"
    initOwner(stage)
    resizable = false
    icons += new Image(getClass.getResourceAsStream("/icon.jpeg"))
    this.onHidden = () => {
      controller.handle(Back)
    }
    initModality(Modality.ApplicationModal)
  }

  private def openSecondWindow(): Unit = {
    val snap = controller.gameSnapshot()
    val returnButton = new Button("Back") {
      id = "backButton"
      maxWidth = Double.MaxValue
      onAction = _ =>
        controller.handle(Back)
    }
    val widthX = 90
    val heightX = 126
    val spadesBox = new GridPane() {
      id = "spadesBox"
      hgap = 10
      columnConstraints = Seq.fill(13)(new ColumnConstraints {
        percentWidth = 100.0 / 13
      })
      styleClass += "card"
      for (i <- 0 to 12) {
        val card = createCard(snap.deckView(i)._1, 0, widthX, heightX)
        if (snap.deckView(i)._2 == 1)
          card.style = "-fx-opacity: 1.0;"
        else {
          card.style = "-fx-opacity: 0.4;"
        }
        add(card, i, 0)
      }
    }
    val heartsBox = new GridPane() {
      id = "heartsBox"
      hgap = 10
      columnConstraints = Seq.fill(13)(new ColumnConstraints {
        percentWidth = 100.0 / 13
      })
      styleClass += "card"
      for (i <- 13 to 25)
        val card = createCard(snap.deckView(i)._1, 0, widthX, heightX)
        if (snap.deckView(i)._2 == 1)
          card.style = "-fx-opacity: 1.0;"
        else {
          card.style = "-fx-opacity: 0.4;"
        }
        add(card, i - 13, 0)
    }
    val clubsBox = new GridPane() {
      id = "clubsBox"
      hgap = 10
      columnConstraints = Seq.fill(13)(new ColumnConstraints {
        percentWidth = 100.0 / 13
      })
      styleClass += "card"
      for (i <- 26 to 38)
        val card = createCard(snap.deckView(i)._1, 0, widthX, heightX)
        if (snap.deckView(i)._2 == 1)
          card.style = "-fx-opacity: 1.0;"
        else {
          card.style = "-fx-opacity: 0.4;"
        }
        add(card, i - 26, 0)
    }
    val diamondsBox = new GridPane() {
      id = "diamondsBox"
      hgap = 10
      columnConstraints = Seq.fill(13)(new ColumnConstraints {
        percentWidth = 100.0 / 13
      })
      styleClass += "card"
      for (i <- 39 to 51)
        val card = createCard(snap.deckView(i)._1, 0, widthX, heightX)
        if (snap.deckView(i)._2 == 1)
          card.style = "-fx-opacity: 1.0;"
        else {
          card.style = "-fx-opacity: 0.4;"
        }
        add(card, i - 39, 0)
    }
    second.scene = new Scene(1310, 620) {
      stylesheets += getClass.getResource("/styles/style.css").toExternalForm
      stylesheets += currentThemeUrl
      root = new GridPane {
        id = "secondCardsGridPane"
        add(spadesBox, 0, 0, 13, 1)
        add(heartsBox, 0, 1, 13, 1)
        add(clubsBox, 0, 2, 13, 1)
        add(diamondsBox, 0, 3, 13, 1)
        add(returnButton, 0, 4, 13, 1)
      }
      onKeyPressed = (e: KeyEvent) => {
        e.code match {
          case KeyCode.B => controller.handle(Back)
          case _ => ()
        }
      }
    }
    second.show()
  }


  override def update(): Unit = {
    def renderButtons(snap: GameSnapshot): Unit = {
      val anySelected = snap.handcards.exists(_.selected)
      val playing = snap.phase == Phase.Playing
      playButton.disable = !playing || !anySelected || snap.hands == 0
      discardButton.disable = !playing || !anySelected || snap.discards == 0
    }

    def renderOverlay(snap: GameSnapshot): Unit = {
      overlay.visible = snap.phase != Phase.Playing && snap.phase != Phase.DeckView
      val (title, sub, btn, action) = snap.phase match
        case Phase.RoundWon => ("Round won!", s"Reward: ${snap.reward}$$", "Next round", Next)
        case Phase.GameOver => ("Game over", s"Score ${snap.score}/${snap.goal}", "Restart", Restart)
        case Phase.GameWon => ("Congratulations!", "You won the Game", "New run", Restart)
        case Phase.Playing => ("", "", "", UnknownCommand)
        case Phase.DeckView => ("", "", "", UnknownCommand)
      overlayTitle.text = title
      overlaySub.text = sub
      overlayButton.text = btn
      overlayButton.onAction = _ => controller.handle(action)
    }


    lazy val toastFade = new FadeTransition(Duration(5000), toastLabel) {
      fromValue = 1.0
      toValue = 0.0
    }

    def renderToast(snap: GameSnapshot): Unit =
      snap.lastError.foreach { e =>
        toastLabel.text = e.getMessage
        toastFade.playFromStart()
      }

    Platform.runLater {
      val snap = controller.gameSnapshot()
      blindLabel.text = s"${snap.blindName} Blind"
      blindLabel.styleClass.removeIf(c => c.toLowerCase.contains("blind-"))
      blindLabel.styleClass.add(s"blind-${snap.blindName.toLowerCase()}")
      scoreLabel.text = snap.goal.toString
      rewardLabel.text = money2Dollar(snap.reward)
      currentScoreLabel.text = snap.score.toString
      handTypeLabel.text = snap.handName
      chipsLabel.text = snap.chips.toString
      multiplyerLabel.text = snap.multiplier.toString
      handLabel.text = snap.hands.toString
      discardLabel.text = snap.discards.toString
      moneyLabel.text = money2Dollar(snap.money)
      anteLabel.text = s"${snap.ante} / ${snap.maxAnte}"
      roundLabel.text = snap.roundCounter.toString
      if (snap.phase == DeckView) {
        openSecondWindow()
      } else {
        second.close()
      }
      cardHolderBox.children.clear()
      snap.handcards.zipWithIndex.foreach { case (card, index) =>
        cardHolderBox.children += createCard(card, index, 112.5, 157.5)
      }
      renderButtons(snap)
      renderOverlay(snap)
      renderToast(snap)
    }
  }

  private def caption(captionText: String): Label = new Label {
    text = captionText
    styleClass += "caption"
  }

  private def tile(captionText: String, value: Label): VBox = new VBox {
    styleClass += "tile"
    children = Seq(caption(captionText), value)
  }

  private def rankText(rank: String): String = rank.toUpperCase match {
    case "ACE" => "A"
    case "KING" => "K"
    case "QUEEN" => "Q"
    case "JACK" => "J"
    case "TWO" => "2";
    case "THREE" => "3";
    case "FOUR" => "4"
    case "FIVE" => "5";
    case "SIX" => "6";
    case "SEVEN" => "7"
    case "EIGHT" => "8";
    case "NINE" => "9";
    case "TEN" => "10"
    case other => other
  }

  private def suitText(symbol: CardSymbol): String = {
    symbol match {
      case CardSymbol.SPADES => "♠"
      case CardSymbol.HEARTS => "♥"
      case CardSymbol.DIAMONDS => "♦"
      case CardSymbol.CLUBS => "♣"
    }
  }

  private def createCard(cardSnapshot: CardSnapshot, index: Int, width: Double, height: Double): StackPane = {
    val colorClass = s"suit-${cardSnapshot.color.toString.toLowerCase}"

    def rankLabel() = new Label(rankText(cardSnapshot.rank)) {
      styleClass ++= Seq("card-rank", colorClass)
    }

    val rankTopLeft = rankLabel()
    val rankBottomRight = rankLabel()

    val suitLabel = new Label(suitText(cardSnapshot.symbol)) {
      styleClass ++= Seq("card-suit", colorClass)
    }

    StackPane.setAlignment(rankTopLeft, Pos.TopLeft)
    StackPane.setAlignment(rankBottomRight, Pos.BottomRight)
    StackPane.setAlignment(suitLabel, Pos.Center)

    val pane = new StackPane {
      children = Seq(rankTopLeft, rankBottomRight, suitLabel)
      styleClass += "card"
      if (cardSnapshot.selected) {
        styleClass += "selected"
      }
      onMouseClicked = _ => controller.handle(Select(List(index)))
      onKeyPressed = _ => controller.handle(Select(List(index)))
    }

    val cardWidth = width
    val cardHeight = height // Seitenverhältnis ca. 5:7

    pane.minWidth = cardWidth
    pane.prefWidth = cardWidth
    pane.maxWidth = cardWidth
    pane.minHeight = cardHeight
    pane.prefHeight = cardHeight
    pane.maxHeight = cardHeight

    rankTopLeft.style = s"-fx-font-size: ${cardHeight * 0.14}px;"
    rankBottomRight.style = s"-fx-font-size: ${cardHeight * 0.14}px;"
    suitLabel.style = s"-fx-font-size: ${cardHeight * 0.40}px;"
    pane
  }

  private def money2Dollar(money: Int): String =
    if (money >= 5) {
      money.toString + "$"
    } else if (money == 0) {
      "0$"
    }
    else {
      "$" * money
    }
}