package controller

import model.*
import java.time.{LocalDateTime, LocalDate}

final case class IntakeController(private var store: Store):
  def addIntake(user: User, title: String, calories: Int, when: LocalDateTime, category: String): IntakeLog =
    val log = Intake.log(user.id, title, calories, when, category)
    store = store.withIntake(log)
    Store.save(store)
    log

  def dailyTotal(user: User, day: LocalDate): Int =
    store.intakeLogs.filter(l => l.userId == user.id && l.takenAt.toLocalDate == day).map(_.calories).sum

  def history(user: User, days: Int = 14): Vector[(LocalDate, Int)] =
    val end = LocalDate.now()
    val start = end.minusDays(days.toLong - 1)
    val grouped = store.intakeLogs.filter(_.userId == user.id).groupBy(_.takenAt.toLocalDate).view.mapValues(_.map(_.calories).sum).toMap
    (0 until days).toVector.map: i =>
      val d = start.plusDays(i)
      d -> grouped.getOrElse(d, 0)

  def advise(total: Int, target: Int = 2000): String = HealthAdvice.dailyAdvice(total, target)

  def currentStore: Store = store