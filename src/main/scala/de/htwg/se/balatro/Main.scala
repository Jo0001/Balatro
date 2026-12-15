package de.htwg.se.balatro

import com.google.inject.Guice
import de.htwg.se.balatro.view.discordPresenceComponent.discordPresenceImpl.DiscordPresence
import de.htwg.se.balatro.view.guiComponent.guiImpl.GUI
import de.htwg.se.balatro.view.tuiComponent.tuiImpl.TUI
import de.htwg.se.balatro.view.webServerComponent.WebServerInterface

object Main {
  def main(args: Array[String]): Unit = {
    val webOnly = args.toList.contains("-webonly")
    if (webOnly) {
      val injector = Guice.createInjector(new BalatroModulServer)
      injector.getInstance(classOf[WebServerInterface]).start()
    } else {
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

      injector.getInstance(classOf[WebServerInterface]).start()

      val gui = injector.getInstance(classOf[GUI])
      gui.main(args)
      sys.exit(0) // the web server would keep the program running after the window is closed
    }

  }
}