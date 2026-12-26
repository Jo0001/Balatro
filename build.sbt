scalaVersion := "3.10.1"

// must match the JavaFX version ScalaFX 27.0.0-R39 depends on
lazy val javafxVersion = "27"

lazy val root = rootProject
  .settings(
    name := "Balatro",
    exportJars := false,
    assembly / mainClass := Some("de.htwg.se.balatro.Main"),
    assembly / assemblyMergeStrategy := {
      case PathList("META-INF", "services", _*) => MergeStrategy.concat
      case PathList("META-INF", _*) => MergeStrategy.discard
      case _ => MergeStrategy.first
    },

    libraryDependencies ++= Seq(
      "org.scalactic" %% "scalactic" % "3.2.20",
      "org.scalatest" %% "scalatest" % "3.2.20" % "test",
      "org.scalafx" %% "scalafx" % "27.0.0-R39"
    ),

    resolvers += "arcspec-tmp" at "https://arcspec-repo-tmp.jwebservices.de/",

    libraryDependencies ++= Seq(
      "io.gitlab.marko.boger" %% "arcspec-core" % "0.1.0-custom" % Test,
      "io.gitlab.marko.boger" %% "arcspec-scalatest" % "0.1.0-custom" % Test,
      "com.tngtech.archunit" % "archunit" % "1.5.1" % Test
    ),
    libraryDependencies += "net.codingwell" %% "scala-guice" % "7.0.0",

    libraryDependencies += "org.scalamock" %% "scalamock-scalatest" % "7.6.3" % Test,

    libraryDependencies += "com.lihaoyi" %% "cask" % "0.11.3",

    libraryDependencies += "org.scala-lang.modules" %% "scala-xml" % "2.5.0",
    libraryDependencies += "org.playframework" %% "play-json" % "3.0.6",

    libraryDependencies ++= {
      for {
        m <- Seq("base", "graphics", "controls")
        os <- Seq("win", "linux")
      } yield "org.openjfx" % s"javafx-$m" % javafxVersion classifier os
    },

    resolvers += "FDD Maven" at "https://maven.firstdark.dev/releases",

    libraryDependencies ++= Seq(
      "dev.firstdark.discordrpc" % "discord-rpc" % "1.0.6",
      "com.google.code.gson" % "gson" % "2.15.0",
      "org.slf4j" % "slf4j-api" % "2.0.20",
    ),
    coverageExcludedPackages :=
      "de\\.htwg\\.se\\.balatro\\.legacy\\..*;" +
        "de\\.htwg\\.se\\.balatro\\.controller\\.storageComponent\\.impl\\.FileGameStorage;" +
        "de\\.htwg\\.se\\.balatro\\.controller\\.storageComponent\\.impl\\.JsonGameStorage;" +
        "de\\.htwg\\.se\\.balatro\\.controller\\.storageComponent\\.impl\\.XmlGameStorage;" +
        "de\\.htwg\\.se\\.balatro\\.util\\.Exit;" +
        "de\\.htwg\\.se\\.balatro\\.view\\.discordPresenceComponent\\..*;" +
        "de\\.htwg\\.se\\.balatro\\.view\\.guiComponent\\..*;" +
        "de\\.htwg\\.se\\.balatro\\.view\\.webServerComponent\\..*",
    coverageExcludedFiles := ".*Main;.*BalatroModul;.*BalatroModulServer;.*BalatroModulViews;.*BalatroModulClient;" +
      ".*ControllerRemote;.*ControllerMaster",
  )