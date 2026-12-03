package de.htwg.se.balatro.view

import de.htwg.se.balatro.controller.Controller
import de.htwg.se.balatro.util.Action.*
import de.htwg.se.balatro.util.Phase.DeckView
import de.htwg.se.balatro.util.{CardSnapshot, GameSnapshot, Observer, Phase}
import javafx.geometry.Pos
import scalafx.Includes.*
import scalafx.application.JFXApp3.PrimaryStage
import scalafx.stage.Stage
import scalafx.application.{JFXApp3, Platform}
import scalafx.scene.Scene
import scalafx.scene.control.{Button, Label, Labeled}
import scalafx.scene.input.{KeyCode, KeyEvent}
import scalafx.scene.layout.{BorderPane, ColumnConstraints, GridPane, HBox, StackPane, VBox}
import scalafx.animation.FadeTransition
import scalafx.scene.image.Image
import scalafx.util.Duration
import scalafx.stage.Modality

class GUI(controller: Controller) extends JFXApp3 with Observer {

  lazy val blindLabel = new Label {
    text = "BLINDLABEL"
    id = "blindLabel"
  }
  lazy val scoreLabel = new Label {
    text = "SCORELABEL"
    id = "scoreLabel"
  }
  lazy val rewardLabel = new Label {
    text = "REWARDLABEL"
    id = "rewardLabel"
  }
  lazy val currentScoreLabel = new Label {
    text = "CURRENTSCORELABEL"
    id = "currentScoreLabel"
  }
  lazy val handTypeLabel = new Label {
    text = "handTypeLabel"
    id = "handTypeLabel"
  }
  lazy val chipsLabel = new Label {
    text = "chipsLabel"
    id = "chipsLabel"
  }
  lazy val multiplyerLabel = new Label {
    text = "multiplyerLabel"
    id = "multiplyerLabel"
  }
  lazy val multiplySign = new Label {
    text = "X"
    id = "multiplySign"
  }
  lazy val handLabel = new Label {
    text = "handLabel"
    id = "handLabel"
  }
  lazy val discardLabel = new Label {
    text = "discardLabel"
    id = "discardLabel"
  }
  lazy val moneyLabel = new Label {
    text = "moneyLabel"
    id = "moneyLabel"
  }
  lazy val anteLabel = new Label {
    text = "anteLabel"
    id = "anteLabel"
  }
  lazy val roundLabel = new Label {
    text = "roundLabel"
    id = "roundLabel"
  }

  lazy val playButton = new Button {
    text = "Play"
    id = "playButton"
    onAction = _ => controller.handle(Play)
  }
  lazy val sortRankButton = new Button {
    text = "Sort (Rank)"
    id = "sortRankButton"
    //todo action
  }
  lazy val sortSuitButton = new Button {
    text = "Sort (Suit)"
    id = "sortSuitButton"
    //todo action
  }
  lazy val discardButton = new Button {
    text = "Discard"
    id = "discardButton"
    onAction = _ => controller.handle(Discard)
  }

  lazy val cardHolderBox = new HBox {
    id = "cardHolderBox"
  }
  lazy val calcPane = new GridPane {
    id = "calcPane"
    columnConstraints = Seq(45.0, 10.0, 45.0).map(w => new ColumnConstraints {
      percentWidth = w
    })
    add(chipsLabel, 0, 0)
    add(multiplySign, 1, 0)
    add(multiplyerLabel, 2, 0)
  }

  lazy val overlayTitle = new Label {
    id = "overlayTitle"
  }
  lazy val overlaySub = new Label {
    id = "overlaySub"
  }
  lazy val overlayButton = new Button {
    id = "overlayButton"
  }
  lazy val toastLabel = new Label {
    id = "toastLabel"
    opacity = 0
    mouseTransparent = true
  }
  lazy val overlay = new VBox {
    id = "overlay"
    alignment = Pos.CENTER
    spacing = 15
    visible = false
    children = Seq(overlayTitle, overlaySub, overlayButton)
  }
  lazy val deckViewButton = new Button {
    text = "View Deck"
    id = "viewDeck"
    onAction = _ => {
      controller.handle(ViewDeck)
    }
  }

  override def start(): Unit = {
    stage = new PrimaryStage {
      title = "Balatro"
      alwaysOnTop = true
      icons += new Image(getClass.getResourceAsStream("/icon.jpeg"))
      scene = new Scene(1100, 500) {
        stylesheets += getClass.getResource("/style.css").toExternalForm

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
            children += cardHolderBox
            children += new GridPane {
              hgap = 10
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

        root = new StackPane {
          children = Seq(gamePane, overlay) //left to right = bottom to top layer
        }
        onKeyPressed = (e: KeyEvent) => {
          e.code match {
            case KeyCode.P => controller.handle(Play)
            case KeyCode.D => controller.handle(Discard)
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

  lazy val second = new Stage {
    title = "Remaining Deck"
    initOwner(stage)
    resizable = false
    initModality(Modality.ApplicationModal)
  }

  def openSecondWindow(): Unit = {
    val snap = controller.gameSnapshot
    val returnButton = new Button("Back") {
      id = "backButton"
      onAction = _ =>
        controller.handle(Back)
    }
    val spadesBox = new GridPane() {
      id = "spadesBox"
      hgap = 10
      columnConstraints = Seq.fill(13)(new ColumnConstraints {
        percentWidth = 100.0 / 13
      })
      styleClass += "card"
      style = s"-fx-background-color: -color-${snap.deckView(0)._1.color.toString.toLowerCase()};"
      for (i <- 0 to 12)
        if (snap.deckView(i)._2 == 1)
          add(new Label(s"[${snap.deckView(i)._1.rank} ${snap.deckView(i)._1.symbol}]"), i, 0)
        else
          add(new Label(s"${snap.deckView(i)._1.rank} ${snap.deckView(i)._1.symbol}"), i, 0)
    }
    val heartsBox = new GridPane() {
      id = "heartsBox"
      hgap = 10
      columnConstraints = Seq.fill(13)(new ColumnConstraints {
        percentWidth = 100.0 / 13
      })
      styleClass += "card"
      style = s"-fx-background-color: -color-${snap.deckView(13)._1.color.toString.toLowerCase()};"
      for (i <- 13 to 25)
        if (snap.deckView(i)._2 == 1)
          add(new Label(s"[${snap.deckView(i)._1.rank} ${snap.deckView(i)._1.symbol}]"), i - 13, 0)
        else
          add(new Label(s"${snap.deckView(i)._1.rank} ${snap.deckView(i)._1.symbol}"), i - 13, 0)
    }
    val clubsBox = new GridPane() {
      id = "clubsBox"
      hgap = 10
      columnConstraints = Seq.fill(13)(new ColumnConstraints {
        percentWidth = 100.0 / 13
      })
      styleClass += "card"
      style = s"-fx-background-color: -color-${snap.deckView(26)._1.color.toString.toLowerCase()};"
      for (i <- 26 to 38)
        if (snap.deckView(i)._2 == 1)
          add(new Label(s"[${snap.deckView(i)._1.rank} ${snap.deckView(i)._1.symbol}]"), i - 26, 0)
        else
          add(new Label(s"${snap.deckView(i)._1.rank} ${snap.deckView(i)._1.symbol}"), i - 26, 0)
    }
    val diamondsBox = new GridPane() {
      id = "diamondsBox"
      hgap = 10
      columnConstraints = Seq.fill(13)(new ColumnConstraints {
        percentWidth = 100.0 / 13
      })
      styleClass += "card"
      style = s"-fx-background-color: -color-${snap.deckView(39)._1.color.toString.toLowerCase()};"
      for (i <- 39 to 51)
        if (snap.deckView(i)._2 == 1)
          add(new Label(s"[${snap.deckView(i)._1.rank} ${snap.deckView(i)._1.symbol}]"), i - 39, 0)
        else
          add(new Label(s"${snap.deckView(i)._1.rank} ${snap.deckView(i)._1.symbol}"), i - 39, 0)
    }
    second.scene = new Scene(1600, 800) {
      stylesheets += getClass.getResource("/style.css").toExternalForm
      root = new GridPane {
        add(spadesBox, 0, 0, 13, 1)
        add(heartsBox, 0, 1, 13, 1)
        add(clubsBox, 0, 2, 13, 1)
        add(diamondsBox, 0, 3, 13, 1)
        add(returnButton, 0, 4, 13, 1)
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
      val snap = controller.gameSnapshot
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
        cardHolderBox.children += createCard(card, index)
      }
      renderButtons(snap)
      renderOverlay(snap)
      renderToast(snap)
    }
  }

  def caption(captionText: String): Label = new Label {
    text = captionText
    styleClass += "caption"
  }

  def tile(captionText: String, value: Label): VBox = new VBox {
    styleClass += "tile"
    children = Seq(caption(captionText), value)
  }

  def createCard(cardSnapshot: CardSnapshot, index: Int): Button = {
    val btn = new Button {
      styleClass += "card"
      style = s"-fx-background-color: -color-${cardSnapshot.color.toString.toLowerCase()};"
      if (cardSnapshot.selected) {
        styleClass += "selected"
      }
      text = s"${cardSnapshot.rank} ${cardSnapshot.symbol}"
      onAction = _ => controller.handle(Select(List(index)))
    }
    btn
  }

  def money2Dollar(money: Int): String =
    if (money >= 5) {
      money.toString + "$"
    } else if (money == 0) {
      "0$"
    }
    else {
      "$" * money
    }
}