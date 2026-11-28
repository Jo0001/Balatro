package de.htwg.se.balatro.view

import de.htwg.se.balatro.controller.Controller
import de.htwg.se.balatro.util.Observer
import scalafx.application.JFXApp3.PrimaryStage
import scalafx.application.{JFXApp3, Platform}
import scalafx.scene.Scene
import scalafx.scene.layout.BorderPane
import scalafx.scene.text.Text

class GUI(controller: Controller) extends JFXApp3 with Observer {

  controller.add(this)

  lazy val gameText = new Text {
    text = "Lade Spiel..."
  }


  override def start(): Unit = {
    stage = new PrimaryStage {
      title = "Balatro"
      scene = new Scene(600, 400) {
        root = new BorderPane {
          center = gameText
        }
      }
    }
    controller.notifyObservers()
  }

  override def update(): Unit = {
    Platform.runLater {
      //todo
      gameText.text = controller.gameSnapshot.toString
    }
  }
}