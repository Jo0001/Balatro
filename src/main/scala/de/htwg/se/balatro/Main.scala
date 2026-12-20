package de.htwg.se.balatro

import com.google.inject.Guice
import de.htwg.se.balatro.controller.storageComponent.GameStorageInterface
import de.htwg.se.balatro.view.discordPresenceComponent.DiscordPresenceInterface
import de.htwg.se.balatro.view.guiComponent.GUIInterface
import de.htwg.se.balatro.view.tuiComponent.TUIInterface
import de.htwg.se.balatro.view.webServerComponent.WebServerInterface

object Main {
  def main(args: Array[String]): Unit = {
    val argSettings = parseArgs(args)

    val storage = argSettings.get("storage") match {
      case Some("serial") => GameStorageInterface.serialFile()
      case Some("memory") => GameStorageInterface.memory()
      case Some("json") => GameStorageInterface.jsonFile()
      //todo case Some("xml") => GameStorageInterface.xmlFile()
      case _ => GameStorageInterface.jsonFile()
    }

    if (argSettings.contains("webonly")) {
      val injector = Guice.createInjector(new BalatroModulServer(storage))
      injector.getInstance(classOf[WebServerInterface]).start()
    } else {
      val injector = Guice.createInjector(new BalatroModul(storage))

      val tuiThread = new Thread(() => {
        val tui = injector.getInstance(classOf[TUIInterface])
        tui.run()
      })
      tuiThread.setDaemon(true)
      tuiThread.start()

      val discordThread = new Thread(() => {
        val discordPresence = injector.getInstance(classOf[DiscordPresenceInterface])
        discordPresence.start()
      })
      discordThread.setDaemon(true)
      discordThread.start()

      injector.getInstance(classOf[WebServerInterface]).start()

      val gui = injector.getInstance(classOf[GUIInterface])
      gui.main(args)
      sys.exit(0) // the web server would keep the program running after the window is closed
    }

  }

  private def parseArgs(args: Array[String]): Map[String, String] =
    args.indices.collect {
      case i if args(i).startsWith("-") =>
        args(i).drop(1) -> args.lift(i + 1).filterNot(_.startsWith("-")).getOrElse("")
    }.toMap
}