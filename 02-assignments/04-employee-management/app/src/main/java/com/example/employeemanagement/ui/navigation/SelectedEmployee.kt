package com.example.employeemanagement.ui.navigation

import com.example.employeemanagement.data.Employee

// Shared "box" to pass the chosen employee from one screen to another
// - null     -> the form opens empty to register a new employee
// - employee -> the form opens filled to edit this employee
object SelectedEmployee {
    var employee: Employee? = null
}
