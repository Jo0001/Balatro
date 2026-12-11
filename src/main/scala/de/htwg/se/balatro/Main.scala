package de.htwg.se.balatro

import com.google.inject.Guice
import de.htwg.se.balatro.controller.controllerComponent.controllerImpl.Controller
import de.htwg.se.balatro.controller.stateComponent.stateImpl.PlayingState
import de.htwg.se.balatro.controller.storageComponent.fileStorageImpl.FileGameStorageStrategy
import de.htwg.se.balatro.model.gameComponent.gameImpl.Game
import de.htwg.se.balatro.model.handComponent.handImpl.HandEvaluator
import de.htwg.se.balatro.view.discordPresenceComponent.discordPresenceImpl.DiscordPresence
import de.htwg.se.balatro.view.guiComponent.guiImpl.GUI
import de.htwg.se.balatro.view.tuiComponent.tuiImpl.TUI

object Main {
  def main(args: Array[String]): Unit = {
    val game = Game.start(HandEvaluator())
    val injector = Guice.createInjector(new BalatroModul)
    val controller = injector.getInstance(classOf[Controller])

    val tuiThread = new Thread(() => {
      val tui = TUI(controller)
      tui.run()
    })
    tuiThread.setDaemon(true)
    tuiThread.start()

    val discordThread = new Thread(() => {
      val discordPresence = DiscordPresence(controller)
      discordPresence.start()
    })
    discordThread.setDaemon(true)
    discordThread.start()

    val gui = GUI(controller)
    gui.main(args)
  }
}