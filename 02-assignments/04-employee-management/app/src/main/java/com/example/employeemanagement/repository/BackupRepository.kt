package com.example.employeemanagement.repository

import android.content.Context
import android.util.Log
import com.example.employeemanagement.data.Employee
import com.example.employeemanagement.data.FirestoreProperties
import java.io.File

class BackupRepository(private val context: Context) {
    fun save(employees: List<Employee>): Boolean {
        try {
            context
                .openFileOutput(FirestoreProperties.BACKUP_FILE_NAME, Context.MODE_PRIVATE)
                .use { fileOutputStream ->
                    var content = ""
                    for (employee in employees) {
                        content += "${employee.cpf};${employee.name};${employee.age};${employee.salary};${employee.sector}\n"
                    }

                    fileOutputStream.write(content.toByteArray())
                    return true
                }
        } catch (e: Exception) {
            Log.e("TEST-DEV", "Something went wrong! Error: $e")
            return false
        }
    }

    fun read(): List<Employee> {
        val backupFile = File(context.filesDir, FirestoreProperties.BACKUP_FILE_NAME)
        val employees = mutableListOf<Employee>()

        if (!backupFile.exists()) {
            Log.i("TEST-DEV", "The backup file does not exist!")
            return emptyList()
        }

        backupFile.readLines().forEach { line ->
            if (line.isBlank()) {
                return@forEach
            }

            val parts = line.split(";")
            if (parts.size != 5) {
                return@forEach
            }

            val age = parts[2].toIntOrNull()
            val salary = parts[3].toDoubleOrNull()

            if (age == null || salary == null) {
                return@forEach
            }

            val employee = Employee(
                parts[0],
                parts[1],
                age,
                salary,
                parts[4]
            )

            employees.add(employee)
        }

        return employees
    }
}