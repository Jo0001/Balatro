package de.htwg.se.balatro

import com.google.inject.{Guice, Module, ProvisionException}
import de.htwg.se.balatro.controller.controllerComponent.ControllerInterface
import de.htwg.se.balatro.controller.storageComponent.GameStorageInterface
import de.htwg.se.balatro.view.controllerMasterComponent.ControllerMasterInterface
import de.htwg.se.balatro.view.discordPresenceComponent.DiscordPresenceInterface
import de.htwg.se.balatro.view.guiComponent.GUIInterface
import de.htwg.se.balatro.view.tuiComponent.TUIInterface
import de.htwg.se.balatro.view.webServerComponent.WebServerInterface

/*
 * Every option is independent:
 *
 * Controller:
 *   (nothing)                  Run your own game in this process.
 *   -connect ws://host:8081/ws Connect to a remote master.
 *                              The game runs on the master.
 *
 * Storage:
 *   -storage json|serial|memory
 *                              Storage backend (default: json).
 *                              Defaults to memory when using -connect.
 *
 * Views:
 *   -tui -gui -web -discord    Select which views to enable.
 *                              Defaults to all views if none are specified.
 *   -headless                  Disable all views. Requires -serve or -connect.
 *
 * Remote access:
 *   -serve [port]              Allow clients to connect.
 *                              Defaults to port 8081.
 */
object Main {
  private val knownOptions = Set("connect", "storage", "tui", "gui", "web", "discord", "serve", "headless")

  def main(args: Array[String]): Unit = {
    val opts = parseArgs(args)

    val unknown = opts.keySet -- knownOptions
    if (unknown.nonEmpty) fail(s"Unknown option ${unknown.map("-" + _).mkString(", ")}. Known: ${knownOptions.map("-" + _).mkString(" ")}")

    val module: Module = opts.get("connect") match {
      case Some("") => fail("-connect needs a url, for example -connect ws://localhost:8081/ws")
      case Some(url) =>
        new BalatroModulClient(url, storage(opts.get("storage"), default = "memory"))
      case None =>
        new BalatroModul(storage(opts.get("storage"), default = "json"))
    }
    val injector = Guice.createInjector(module)

    val controller =
      try injector.getInstance(classOf[ControllerInterface])
      catch {
        case e: ProvisionException => fail(Option(e.getCause).getOrElse(e).getMessage)
      }

    val viewNames = List("tui", "gui", "web", "discord")
    val views =
      if (opts.contains("headless")) {
        if (viewNames.exists(opts.contains)) fail("-headless cannot be combined with -tui, -gui, -web or -discord")
        if (!opts.contains("serve") && !opts.contains("connect")) {
          fail("-headless needs -serve or -connect, otherwise nothing would run")
        }
        List.empty[String]
      }
      else if (viewNames.exists(opts.contains)) viewNames.filter(opts.contains)
      else viewNames

    opts.get("serve").foreach { port =>
      ControllerMasterInterface(controller, port.toIntOption.getOrElse(8081)).start()
    }
    if (views.contains("web")) injector.getInstance(classOf[WebServerInterface]).start()
    if (views.contains("discord")) background(() => injector.getInstance(classOf[DiscordPresenceInterface]).start())

    // the last view runs in the main thread and keeps the program alive, the others run in the background
    if (views.contains("gui")) {
      if (views.contains("tui")) background(() => injector.getInstance(classOf[TUIInterface]).run())
      injector.getInstance(classOf[GUIInterface]).main(args)
      sys.exit(0)
    } else if (views.contains("tui")) {
      injector.getInstance(classOf[TUIInterface]).run()
      sys.exit(0)
    } else if (views.isEmpty) {
      Thread.currentThread().join() // headless: wait until the process is stopped (Ctrl+C)
    }
    // otherwise only servers run, they keep the program alive
  }

  private def fail(message: String): Nothing = {
    System.err.println(s"[Main] $message")
    sys.exit(1)
  }

  private def storage(name: Option[String], default: String): GameStorageInterface = name.getOrElse(default) match {
    case "json" => GameStorageInterface.jsonFile()
    case "serial" => GameStorageInterface.serialFile()
    case "memory" => GameStorageInterface.memory()
    //todo add xml here
    case other => throw new IllegalArgumentException(s"Unknown storage '$other', use json, serial or memory")
  }

  private def background(task: () => Unit): Unit = {
    val thread = new Thread(() => task())
    thread.setDaemon(true)
    thread.start()
  }

  private def parseArgs(args: Array[String]): Map[String, String] =
    args.indices.collect {
      case i if args(i).startsWith("-") =>
        args(i).drop(1) -> args.lift(i + 1).filterNot(_.startsWith("-")).getOrElse("")
    }.toMap
}