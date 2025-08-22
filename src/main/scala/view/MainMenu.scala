package view

import scalafx.scene.layout.{BorderPane, VBox}
import scalafx.scene.control.{Button, Label}
import scalafx.geometry.Insets
import controller.*

final case class MainMenu(root: BorderPane,
                          marketCtl: MarketplaceController,
                          intakeCtl: IntakeController,
                          analyticsCtl: AnalyticsController,
                          eduCtl: EducationController):

  private var onOverview: () => Unit   = () => {}
  private var onMarketplace: () => Unit = () => {}
  private var onAddListing: () => Unit = () => {}
  private var onIntake: () => Unit     = () => {}
  private var onAnalytics: () => Unit  = () => {}
  private var onSavings: () => Unit    = () => {}
  private var onEducation: () => Unit  = () => {}

  def bindNavigation(
                      onOverview: () => Unit,
                      onMarketplace: () => Unit,
                      onAddListing: () => Unit,
                      onIntakeLog: () => Unit,
                      onAnalytics: () => Unit,
                      onSavings: () => Unit,
                      onEducation: () => Unit
                    ): Unit =
    this.onOverview   = onOverview
    this.onMarketplace= onMarketplace
    this.onAddListing = onAddListing
    this.onIntake     = onIntakeLog
    this.onAnalytics  = onAnalytics
    this.onSavings    = onSavings
    this.onEducation  = onEducation

  val view: VBox = new VBox:
    spacing = 6
    padding = Insets(16)
    styleClass += "sidebar"
    children = Seq(
      new Label("ReFEED") { styleClass += "title-xl" },
      new Button("Overview")   { styleClass += "nav-btn"; onAction = _ => onOverview() },
      new Button("Marketplace"){ styleClass += "nav-btn"; onAction = _ => onMarketplace() },
      new Button("Add Listing"){ styleClass += "nav-btn"; onAction = _ => onAddListing() },
      new Button("Intake Log") { styleClass += "nav-btn"; onAction = _ => onIntake() },
      new Button("Analytics")  { styleClass += "nav-btn"; onAction = _ => onAnalytics() },
      new Button("Savings")    { styleClass += "nav-btn"; onAction = _ => onSavings() },
      new Button("Education")  { styleClass += "nav-btn"; onAction = _ => onEducation() }
    )