package de.htwg.se.balatro.view

import de.htwg.se.balatro.controller.Controller
import de.htwg.se.balatro.util.Action.{Discard, Play, Select}
import de.htwg.se.balatro.util.{CardSnapshot, Observer}
import scalafx.Includes.*
import scalafx.application.JFXApp3.PrimaryStage
import scalafx.application.{JFXApp3, Platform}
import scalafx.scene.Scene
import scalafx.scene.control.{Button, Label, Labeled}
import scalafx.scene.input.{KeyCode, KeyEvent}
import scalafx.scene.layout.{BorderPane, ColumnConstraints, GridPane, HBox, VBox}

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
  }
  lazy val handTypeLabel = new Label {
    text = "handTypeLabel"
  }
  lazy val chipsLabel = new Label {
    text = "chipsLabel"
  }
  lazy val multiplyerLabel = new Label {
    text = "multiplyerLabel"
  }
  lazy val handLabel = new Label {
    text = "handLabel"
  }
  lazy val discardLabel = new Label {
    text = "discardLabel"
  }
  lazy val moneyLabel = new Label {
    text = "moneyLabel"
  }
  lazy val anteLabel = new Label {
    text = "anteLabel"
  }
  lazy val roundLabel = new Label {
    text = "roundLabel"
  }

  lazy val playButton = new Button {
    text = "playBtn"
    id = "playButton"
    onAction = _ => controller.handle(Play)
  }
  lazy val sortRankButton = new Button {
    text = "sortRankbtn"
    id = "sortRankButton"
    //todo action
  }
  lazy val sortSuitButton = new Button {
    text = "sortSuitbtn"
    id = "sortSuitButton"
    //todo action
  }
  lazy val discardButton = new Button {
    text = "discardbtn"
    id = "discardButton"
    onAction = _ => controller.handle(Discard)
  }

  lazy val cardHolderBox = new HBox {
    id = "cardHolderBox"
  }


  override def start(): Unit = {
    stage = new PrimaryStage {
      title = "Balatro"
      alwaysOnTop = true
      scene = new Scene(1100, 400) {
        stylesheets += getClass.getResource("/style.css").toExternalForm

        def fill(nodes: Labeled*): Unit = nodes.foreach { n =>
          n.maxWidth = Double.MaxValue
          n.maxHeight = Double.MaxValue
        }

        fill(blindLabel, scoreLabel, rewardLabel, currentScoreLabel, handTypeLabel,
          chipsLabel, multiplyerLabel, handLabel, discardLabel, moneyLabel,
          anteLabel, roundLabel,
          playButton, sortRankButton, sortSuitButton, discardButton)
        root = new BorderPane {
          left = new GridPane {
            hgap = 10;
            vgap = 10
            prefWidth = 80
            add(blindLabel, 0, 0, 2, 1)
            add(scoreLabel, 0, 1)
            add(rewardLabel, 1, 1)
            add(currentScoreLabel, 0, 2, 2, 1)
            add(handTypeLabel, 0, 3, 2, 1)
            add(chipsLabel, 0, 4)
            add(multiplyerLabel, 1, 4)
            add(handLabel, 0, 5)
            add(discardLabel, 1, 5)
            add(moneyLabel, 0, 6, 2, 1)
            add(anteLabel, 0, 7)
            add(roundLabel, 1, 7)
          }
          center = new VBox {
            children += cardHolderBox
            children += new GridPane {
              hgap = 10
              columnConstraints = Seq.fill(6)(new ColumnConstraints {
                percentWidth = 100.0 / 6
              })
              add(playButton, 0, 0, 2, 1)
              add(sortRankButton, 2, 0, 1, 1)
              add(sortSuitButton, 3, 0, 1, 1)
              add(discardButton, 4, 0, 2, 1)
            }
          }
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

  override def update(): Unit = {
    Platform.runLater {
      blindLabel.text = controller.gameSnapshot.blindName
      scoreLabel.text = controller.gameSnapshot.goal.toString
      rewardLabel.text = controller.gameSnapshot.reward.toString
      currentScoreLabel.text = controller.gameSnapshot.score.toString
      handTypeLabel.text = controller.gameSnapshot.handName
      chipsLabel.text = controller.gameSnapshot.chips.toString
      multiplyerLabel.text = controller.gameSnapshot.multiplier.toString
      handLabel.text = controller.gameSnapshot.hands.toString
      discardLabel.text = controller.gameSnapshot.discards.toString
      moneyLabel.text = controller.gameSnapshot.money.toString
      anteLabel.text = controller.gameSnapshot.ante.toString
      roundLabel.text = controller.gameSnapshot.roundCounter.toString
      cardHolderBox.children.clear()
      controller.gameSnapshot.handcards.zipWithIndex.foreach { case (card, index) =>
        cardHolderBox.children += createCard(card, index)
      }

    }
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
}