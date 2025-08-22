package view

import scalafx.geometry.{Insets, Pos}
import scalafx.scene.Node
import scalafx.scene.chart.{LineChart, NumberAxis, XYChart, CategoryAxis, BarChart}
import scalafx.scene.control.{Button, Label, ProgressBar}
import scalafx.scene.layout.{BorderPane, VBox, HBox, Priority, Region}
import controller.*
import model.*
import java.time.LocalDate

final case class ModernShell(root: BorderPane,
                             marketCtl: MarketplaceController,
                             intakeCtl: IntakeController,
                             analyticsCtl: AnalyticsController,
                             eduCtl: EducationController):

  private val user = Users.defaultUser(marketCtl.currentStore)

  // screens
  private val marketplace  = MarketplaceView(root, marketCtl).view
  private val listingForm  = RestaurantListingForm(root, marketCtl).view
  private val intakeLog = IntakeLogView(root, intakeCtl, () => root.setCenter(dashboard)).view
  private val dashboard    = fancyDashboard()
  private val analytics    = AnalyticsView(root, analyticsCtl).view
  private val savings      = SavingsView(root, analyticsCtl).view
  private val education    = EducationView(root, eduCtl).view

  // spacer for header
  private val spacer = new Region()
  HBox.setHgrow(spacer, Priority.ALWAYS)

  // header
  private val header = new HBox:
    spacing = 12
    padding = Insets(18, 18, 18, 18)
    styleClass += "glass"
    alignment = Pos.CenterRight
    children = Seq(
      new Label("ReFEED") { styleClass += "title-xl" },
      spacer,
      new Label(s"Hello, ${user.name}") { styleClass += "muted" },
      new Button("New Listing"):
        styleClass ++= Seq("primary-btn")
        onAction = _ => root.setCenter(listingForm)
    )

  // nav maker
  private def navBtn(text: String, action: => Unit) =
    new Button(text):
      styleClass += "nav-btn"
      maxWidth = Double.MaxValue
      onAction = _ => action

  // sidebar
  private val sidebar = new VBox:
    spacing = 8
    padding = Insets(18)
    styleClass += "glass"
    prefWidth = 240
    children = Seq(
      new Label("Dashboard") { styleClass += "title-md" },
      navBtn("Overview",   root.setCenter(dashboard)),
      navBtn("Marketplace",root.setCenter(marketplace)),
      navBtn("Add Listing",root.setCenter(listingForm)),
      navBtn("Intake Log", root.setCenter(intakeLog)),
      navBtn("Analytics",  root.setCenter(analytics)),
      navBtn("Savings",    root.setCenter(savings)),
      navBtn("Education",  root.setCenter(education))
    )

  // layout
  val view: BorderPane = new BorderPane:
    styleClass += "app-bg"
    padding = Insets(20)
    top = header
    left = sidebar
    center = dashboard

  // dashboard content
  private def fancyDashboard(): Node =
    val money = analyticsCtl.totalMoneySaved()
    val spent = analyticsCtl.totalSpent()
    val units = analyticsCtl.totalWastagePreventedUnits()

    // intake history line chart
    val history = intakeCtl.history(user, 14)
    val xAxis = CategoryAxis()
    val yAxis = NumberAxis()
    val line = LineChart(xAxis, yAxis)
    line.setLegendVisible(false)
    line.setAnimated(false)
    line.setCreateSymbols(false)
    line.setHorizontalGridLinesVisible(false)
    line.setVerticalGridLinesVisible(false)

    val s1 = new XYChart.Series[String, Number]()
    history.foreach { case (d, c) =>
      s1.getData.add(XYChart.Data[String, Number](d.getDayOfMonth.toString, c))
    }
    line.getData.add(s1)
    line.setMinHeight(220)

    // savings vs spent bar chart
    val bx = CategoryAxis()
    val by = NumberAxis()
    val bar = BarChart(bx, by)
    bar.setLegendVisible(false)
    bar.setAnimated(false)
    val bSeries = new XYChart.Series[String, Number]()
    bSeries.getData.add(XYChart.Data[String, Number]("Saved", money.toDouble))
    bSeries.getData.add(XYChart.Data[String, Number]("Spent", spent.toDouble))
    bar.getData.add(bSeries)
    bar.setMinHeight(220)

    // card helper
    def card(title: String, content: Node): VBox =
      new VBox:
        styleClass += "glass"
        spacing = 10
        padding = Insets(16)
        children = Seq(
          new Label(title) { styleClass += "title-md" },
          content
        )

    // KPI row
    val kpiRow = new HBox:
      spacing = 16
      children = Seq(
        card("Total saved", new Label(f"RM${money.toDouble}%.2f") { styleClass += "accent" }),
        card("Total spent", new Label(f"RM${spent.toDouble}%.2f") { styleClass += "muted" }),
        card("Meals rescued", new Label(units.toString) { styleClass += "muted" })
      )

    // goal progress
    val goalsBox = new VBox:
      spacing = 10
      children = Seq(
        new Label("Progress to daily goal") { styleClass += "title-md" },
        {
          val totalToday = intakeCtl.dailyTotal(user, LocalDate.now())
          val pb = new ProgressBar:
            prefWidth = 360
            progress = math.min(1.0, totalToday / 2000.0)
            styleClass += "progress"
          val lab = new Label(s"${totalToday} / 2000 kcal") { styleClass += "muted" }
          new VBox { spacing = 6; children = Seq(pb, lab) }
        }
      )

    // composed dashboard
    new VBox:
      spacing = 16
      padding = Insets(10)
      children = Seq(
        kpiRow,
        new HBox:
          spacing = 16
          children = Seq(
            card("Intake history, last 14 days", line),
            card("Savings overview", bar),
            card("Goal", goalsBox)
          )
      )