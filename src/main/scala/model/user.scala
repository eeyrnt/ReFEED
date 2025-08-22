package model

import java.time.LocalDateTime
import java.util.UUID

object Users:
  def defaultUser(store: Store): User = store.users.headOption.getOrElse(User("u-default", "Guest"))

object Purchases:
  def record(userId: String, listingId: String, spent: BigDecimal, saved: BigDecimal): Purchase =
    Purchase(UUID.randomUUID().toString, userId, listingId, spent, saved, LocalDateTime.now())

object Intake:
  def log(userId: String, title: String, calories: Int, takenAt: LocalDateTime, category: String): IntakeLog =
    IntakeLog(UUID.randomUUID().toString, userId, title, calories, takenAt, category)

object HealthAdvice:
  def dailyAdvice(totalCalories: Int, target: Int = 2000): String =
    if totalCalories < target * 0.8 then "Intake looks low, consider a nutritious snack"
    else if totalCalories > target * 1.2 then "Intake is high, consider some light exercise"
    else "Nice job, intake is within a reasonable range"