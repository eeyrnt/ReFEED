package view

import scalafx.scene.layout.{BorderPane, VBox, HBox}
import scalafx.scene.control.{Label, Button, TextField, ComboBox, DatePicker}
import scalafx.collections.ObservableBuffer
import scalafx.geometry.Insets
import controller.*
import model.*
import java.time.{LocalDate, LocalDateTime, LocalTime}

final case class RestaurantListingForm(root: BorderPane, ctl: MarketplaceController):
  private val restaurants = ctl.restaurants()

  private val restBox = new ComboBox[String](ObservableBuffer.from(restaurants.map(r => s"${r.name} (${r.id})")))
  private val kindBox = new ComboBox[String](ObservableBuffer.from(Seq("single", "bundle")))
  private val titleField = new TextField { promptText = "Title, for example Bento Bundle" }
  private val descField  = new TextField { promptText = "Short description" }

  private val kcalField  = new TextField { promptText = "Calories" }
  private val proteinField = new TextField { promptText = "Protein g" }
  private val carbsField = new TextField { promptText = "Carbs g" }
  private val fatField   = new TextField { promptText = "Fat g" }
  private val vitaminsField = new TextField { promptText = "Vitamins CSV, A,B,C" }

  private val origField  = new TextField { promptText = "Original price RM" }
  private val discField  = new TextField { promptText = "Discounted price RM" }

  private val expDate = new DatePicker(LocalDate.now())
  private val expTime = new TextField { promptText = "Expiry HH:mm" }

  private def parseBig(s: String): BigDecimal = scala.util.Try(BigDecimal(Option(s).getOrElse("0").trim)).getOrElse(BigDecimal(0))
  private def parseInt(s: String): Int = scala.util.Try(Option(s).getOrElse("0").trim.toInt).getOrElse(0)

  val view = new VBox:
    spacing = 10
    padding = Insets(16)
    styleClass += "card"
    children = Seq(
      new Label("Create a ReFEED listing") { styleClass += "heading" },
      new HBox { spacing = 8; children = Seq(new Label("Restaurant"), restBox, new Label("Kind"), kindBox) },
      titleField, descField,
      new HBox { spacing = 8; children = Seq(kcalField, proteinField, carbsField, fatField, vitaminsField) },
      new HBox { spacing = 8; children = Seq(origField, discField) },
      new HBox { spacing = 8; children = Seq(expDate, expTime) },
      new Button("Save Listing"):
        onAction = _ =>
          val restIdx = restBox.getSelectionModel.getSelectedIndex
          val rest = if restIdx >= 0 then restaurants(restIdx) else restaurants.head
          val kind = Option(kindBox.getValue).getOrElse("single")
          val np = NutritionalProfile(
            parseInt(kcalField.getText),
            parseInt(proteinField.getText),
            parseInt(carbsField.getText),
            parseInt(fatField.getText),
            Option(vitaminsField.getText).map(_.split(',').toList.map(_.trim)).getOrElse(Nil)
          )
          val exp = Option(expTime.getText).flatMap(t => scala.util.Try(LocalTime.parse(t)).toOption).map(LocalDateTime.of(expDate.getValue, _)).getOrElse(LocalDateTime.now().plusHours(4))
          val listing: Listing = kind match
            case "bundle" => Listings.createBundle(rest.id, titleField.getText, descField.getText, np, parseBig(origField.getText), parseBig(discField.getText), exp)
            case _        => Listings.createSingle(rest.id, titleField.getText, descField.getText, np, parseBig(origField.getText), parseBig(discField.getText), exp)

          ctl.addListing(listing)
          root.center = new VBox:
            spacing = 10
            padding = Insets(16)
            styleClass += "card"
            children = Seq(
              new Label("Listing saved successfully"),
              new Button("Back to Marketplace") { onAction = _ => root.center = MarketplaceView(root, ctl).view }
            )
    )