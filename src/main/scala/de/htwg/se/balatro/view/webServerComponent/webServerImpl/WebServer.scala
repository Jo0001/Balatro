package de.htwg.se.balatro.view.webServerComponent.webServerImpl

import cask.endpoints.WsChannelActor
import com.google.inject.Inject
import de.htwg.se.balatro.controller.controllerComponent.ControllerInterface
import de.htwg.se.balatro.util.Observer
import de.htwg.se.balatro.view.webServerComponent.WebServerInterface

import java.util.concurrent.ConcurrentHashMap

/** Connects any number of clients to the one shared game via the websocket /ws.
 * Also delivers the files of the web ui, which is just one of these clients.
 */
class WebServer @Inject()(controller: ControllerInterface) extends cask.MainRoutes with WebServerInterface with Observer {

  override def host: String = "0.0.0.0" // reachable for other devices in the network

  override def port: Int = 8080

  override def debugMode: Boolean = false

  override def verbose = true

  private val clients = ConcurrentHashMap.newKeySet[WsChannelActor]()

  private val webFiles = Map(
    "index.html" -> "text/html; charset=utf-8",
    "style.css" -> "text/css; charset=utf-8",
    "app.js" -> "text/javascript; charset=utf-8",
    "vue.global.prod.js" -> "text/javascript; charset=utf-8",
    "background.jpg" -> "image/jpeg",
    "icon.png" -> "image/png"
  )

  def start(): Unit =
    try {
      main(Array())
      controller.add(this)
      println(s"[Web] Running on http://localhost:$port")
    } catch {
      case e: Exception => println(s"[Web] Could not start: ${e.getMessage}")
    }

  override def update(): Unit = {
    val state = JsonProtocol.stateMessage(controller.gameSnapshot())
    clients.forEach(_.send(cask.Ws.Text(state)))
  }

  @cask.get("/")
  def index(): cask.Response[Array[Byte]] = webFile("index.html")

  @cask.get("/web/:name")
  def webFile(name: String): cask.Response[Array[Byte]] =
    webFiles.get(name) match {
      case Some(contentType) =>
        val path = if (name == "background.jpg") s"/$name" else s"/web/$name"
        val in = getClass.getResourceAsStream(path)
        val bytes = try in.readAllBytes() finally in.close()
        cask.Response(bytes, headers = Seq("Content-Type" -> contentType, "Cache-Control" -> "no-cache"))
      case None => cask.Response(Array.emptyByteArray, statusCode = 404)
    }

  @cask.websocket("/ws")
  def websocket(): cask.WebsocketResult =
    cask.WsHandler { client =>
      // one action at a time, the clients run in different threads
      controller.synchronized {
        clients.add(client)
        client.send(cask.Ws.Text(JsonProtocol.stateMessage(controller.gameSnapshot())))
      }
      cask.WsActor {
        case cask.Ws.Text(message) =>
          JsonProtocol.parseAction(message) match {
            case Right(action) => controller.synchronized(controller.handle(action))
            case Left(error) => client.send(cask.Ws.Text(JsonProtocol.errorMessage(error)))
          }
        case cask.Ws.Close(_, _) | cask.Ws.ChannelClosed() => clients.remove(client)
      }
    }

  initialize()
}
