scalaVersion := "3.10.1"

lazy val root = rootProject
  .settings(
    name := "Balatro",
    libraryDependencies ++= Seq(
      "org.scalactic" %% "scalactic" % "3.2.14",
      "org.scalatest" %% "scalatest" % "3.2.14" % "test",
      "org.scalafx" %% "scalafx" % "27.0.0-R39"
    ),
    coverageExcludedPackages :=
      "de\\.htwg\\.se\\.balatro\\.legacy\\..*;" +
        "de\\.htwg\\.se\\.balatro\\.util\\.FileGameStorageStrategy;" +
        "de\\.htwg\\.se\\.balatro\\.util\\.Exit;"+
        "de\\.htwg\\.se\\.balatro\\.view\\.GUI",
    coverageExcludedFiles := ".*Main",
  )