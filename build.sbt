ThisBuild / scalaVersion := "3.4.2"
ThisBuild / version      := "1.0.0"
ThisBuild / organization := "org.refeed"

lazy val root = (project in file("."))
  .settings(
    name := "ReFEED",
    libraryDependencies ++= Seq(
      "org.scalafx" %% "scalafx" % "21.0.0-R32",
      "com.lihaoyi" %% "upickle" % "4.0.1"
    ),
    javaOptions ++= Seq(
      "--add-exports=javafx.graphics/com.sun.javafx.css=ALL-UNNAMED",
      "--add-exports=javafx.base/com.sun.javafx.event=ALL-UNNAMED"
    ),
    Compile / run / fork := true,
    Test / fork := true
  )