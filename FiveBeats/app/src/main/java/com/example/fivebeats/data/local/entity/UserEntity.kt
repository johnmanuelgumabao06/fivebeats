package com.example.fivebeats.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "user_profile")
data class UserEntity(
    @PrimaryKey
    val id: Int = 1, // Single-user app — always row 1

    // Personal
    val lastName: String = "",
    val firstName: String = "",
    val middleName: String = "",
    val nameExtension: String = "",
    val birthdate: String = "",

    // Contact
    val gmail: String = "",
    val contactNumber: String = "",
    val homeAddress: String = "",

    // Credentials
    val affiliations: String = "",

    // Auth (store hashed in production — plain here for demo)
    val passwordHash: String = ""
)
