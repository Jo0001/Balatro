package de.htwg.se.balatro

import com.google.inject.Guice
import de.htwg.se.balatro.view.discordPresenceComponent.discordPresenceImpl.DiscordPresence
import de.htwg.se.balatro.view.guiComponent.guiImpl.GUI
import de.htwg.se.balatro.view.tuiComponent.tuiImpl.TUI

object Main {
  def main(args: Array[String]): Unit = {
    val injector = Guice.createInjector(new BalatroModul)

    val tuiThread = new Thread(() => {
      val tui = injector.getInstance(classOf[TUI])
      tui.run()
    })
    tuiThread.setDaemon(true)
    tuiThread.start()

    val discordThread = new Thread(() => {
      val discordPresence = injector.getInstance(classOf[DiscordPresence])
      discordPresence.start()
    })
    discordThread.setDaemon(true)
    discordThread.start()

    val gui = injector.getInstance(classOf[GUI])
    gui.main(args)
  }
}