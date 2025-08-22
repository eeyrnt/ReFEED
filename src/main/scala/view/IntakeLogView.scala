package view

import scalafx.scene.layout.{BorderPane, VBox, HBox}
import scalafx.scene.control.{Label, Button, TextField, DatePicker}
import scalafx.geometry.Insets
import controller.*
import model.*
import java.time.{LocalDate, LocalDateTime, LocalTime}

final case class IntakeLogView(root: BorderPane, ctl: IntakeController, onBack: () => Unit):
  private val user = Users.defaultUser(ctl.currentStore)

  private val titleField = new TextField { promptText = "Food name or description" }
  private val caloriesField = new TextField { promptText = "Calories, leave blank to auto-estimate" }
  private val timeField = new TextField { promptText = "Time HH:mm" }
  private val categoryField = new TextField { promptText = "Category, auto if blank" }
  private val datePicker = new DatePicker(LocalDate.now())

  private val errorLabel = new Label("") { styleClass += "error-text" }
  private def parseTime(s: String) = scala.util.Try(LocalTime.parse(s)).toOption

  val view: VBox = new VBox:
    spacing = 10
    padding = Insets(16)
    styleClass += "card"
    styleClass += "glass"
    children = Seq(
      new HBox { styleClass ++= Seq("glass", "page-header"); spacing = 8; children = Seq(new Button("◀ Back") { styleClass += "back-btn"; onAction = _ => onBack() }, new Label("Log your intake") { styleClass += "heading" }) },
      errorLabel,
      titleField, caloriesField,
      new HBox { styleClass += "field-row"; spacing = 8; children = Seq(datePicker, timeField, categoryField) },
      new Button("Save"):
        onAction = _ =>
          val title = titleField.getTextOption.getOrElse("")
          if title.isEmpty then
            errorLabel.setText("Food name is required")
          else if caloriesField.getTextOption.exists(s => !s.matches("^[0-9]+$")) then
            errorLabel.setText("Calories must be an integer if provided")
          else if timeField.getTextOption.exists(t => parseTime(t).isEmpty) then
            errorLabel.setText("Time must be HH:mm, for example 12:30")
          else
            val (autoCat, autoKcal) = Nutrition.estimateFromTitle(title)
            val cals  = caloriesField.getTextOption.flatMap(s => scala.util.Try(s.toInt).toOption).orElse(autoKcal).getOrElse(0)
            val time  = timeField.getTextOption.flatMap(parseTime)
            val when = time.map(LocalDateTime.of(datePicker.getValue, _)).getOrElse(LocalDateTime.now())
            val cat   = categoryField.getTextOption.getOrElse(autoCat)
            ctl.addIntake(user, title, cals, when, cat)
            onBack()
    )

extension (tf: TextField)
  def getTextOption: Option[String] = Option(tf.getText).map(_.trim).filter(_.nonEmpty)