package com.serey.karpiaelearningapi.user.entity

import com.serey.karpiaelearningapi.shared.enum.Gender
import jakarta.persistence.Column
import jakarta.persistence.Entity
import jakarta.persistence.EnumType
import jakarta.persistence.Enumerated
import jakarta.persistence.GeneratedValue
import jakarta.persistence.GenerationType
import jakarta.persistence.Id
import jakarta.persistence.PreUpdate
import jakarta.persistence.Table
import java.time.LocalDateTime

@Entity
@Table(name = "users")
class UserEntity(

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    val id: Long? = null,
    @Column(name = "username",nullable = false, length = 100)
    var username: String,
    @Column(name = "email",nullable = false, unique = true, length = 150)
    var email: String,
    @Column(name = "password",nullable = false, length = 255)
    var password: String?,
    @Column(name = "google_id", unique = true, nullable = true)
    var googleId: String? = null,
    @Enumerated(EnumType.STRING)
    @Column(name = "gender", length = 20)
    var gender: Gender? = null,
    @Column(name = "is_active",nullable = false)
    var active: Boolean = true,
    @Column(name = "created_at",nullable = false, updatable = false)
    var createdAt: LocalDateTime = LocalDateTime.now(),
    @Column( name = "updated_at",nullable = false)
    var updatedAt: LocalDateTime = LocalDateTime.now(),
)