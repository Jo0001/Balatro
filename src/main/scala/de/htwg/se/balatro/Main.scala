package de.htwg.se.balatro

import de.htwg.se.balatro.controller.Controller
import de.htwg.se.balatro.model.Game
import de.htwg.se.balatro.util.FileGameStorageStrategy
import de.htwg.se.balatro.view.{DiscordPresence, GUI, TUI}

object Main {
  def main(args: Array[String]): Unit = {
    val game = Game.start()
    val controller = Controller(game, new FileGameStorageStrategy())

    val tuiThread = new Thread(() => {
      val tui = TUI(controller)
      tui.run()
    })
    tuiThread.setDaemon(true)
    /* val guiThread = new Thread(() => {
       val gui = GUI(controller)
       gui.main(args)
     })
     guiThread.start()*/
    tuiThread.start()
    
    val discordPresence = DiscordPresence(controller)
    discordPresence.start()
   
    val gui = GUI(controller)
    gui.main(args)
  }
}