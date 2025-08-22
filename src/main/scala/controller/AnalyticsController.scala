package controller

import model.*

final case class AnalyticsController(private var store: Store):
  def totalWastagePreventedUnits(): Int = store.purchases.size
  def totalMoneySaved(): BigDecimal = store.purchases.map(_.saved).foldLeft(BigDecimal(0))(_ + _)
  def totalSpent(): BigDecimal = store.purchases.map(_.spent).foldLeft(BigDecimal(0))(_ + _)

  def userSavings(user: User): (BigDecimal, BigDecimal) =
    val ups = store.purchases.filter(_.userId == user.id)
    val saved = ups.map(_.saved).foldLeft(BigDecimal(0))(_ + _)
    val spent = ups.map(_.spent).foldLeft(BigDecimal(0))(_ + _)
    (saved, spent)

  def currentStore: Store = store