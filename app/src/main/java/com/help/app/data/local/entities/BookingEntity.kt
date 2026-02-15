package com.help.app.data.local.entities

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "bookings")
data class BookingEntity(
  @PrimaryKey(autoGenerate = true)
  val id: Int = 0,
  val serviceId: String,
  val serviceName: String,
  val dateMillis: Long,
  val hour: Int,
  val minute: Int,
  val totalPrice: Double,
  val isCompleted: Boolean = false
)
