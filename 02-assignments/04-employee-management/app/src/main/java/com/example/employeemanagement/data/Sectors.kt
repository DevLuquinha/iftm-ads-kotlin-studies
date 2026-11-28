package com.example.employeemanagement.data

// Fixed list of sectors of the company.
// The user picks one from a menu instead of typing it, so "IT" and "it"
// never become two different sectors (the Firestore search is case-sensitive).
object Sectors {
    val ALL = listOf(
        "Administration",
        "Finance",
        "Human Resources",
        "IT",
        "Production",
        "Sales"
    )
}
