package com.example.employeemanagement.repository

import android.util.Log
import com.example.employeemanagement.data.Employee
import com.example.employeemanagement.data.FirestoreProperties
import com.google.firebase.firestore.FirebaseFirestore

class EmployeeRepository(private val database: FirebaseFirestore) {
    fun insert(employee: Employee, callback: (Boolean) -> Unit) {
        database.collection(FirestoreProperties.COLLECTION_EMPLOYEES)
            .whereEqualTo(FirestoreProperties.FIELD_CPF, employee.cpf)
            .get()
            .addOnSuccessListener { querySnapshot ->
                // 1. Check if the employee already exists
                if (!querySnapshot.isEmpty) {
                    callback(false)
                } else {
                    database.collection(FirestoreProperties.COLLECTION_EMPLOYEES)
                        .document(employee.cpf)
                        .set(employee)
                        .addOnSuccessListener {
                            Log.i("TEST-DEV", "A new employee was added successfully!")
                            callback(true)
                        }
                        .addOnFailureListener { error ->
                            Log.e("TEST-DEV", "Something went wrong! Error: $error")
                            callback(false)
                        }
                }
            }
            .addOnFailureListener { error ->
                Log.e("TEST-DEV", "Something went wrong! Error: $error")
                callback(false)
            }
    }

    fun update(employee: Employee, callback: (Boolean) -> Unit) {
        database.collection(FirestoreProperties.COLLECTION_EMPLOYEES)
            .document(employee.cpf)
            .set(employee)
            .addOnSuccessListener {
                Log.i("TEST-DEV", "The employee was updated successfully!")
                callback(true)
            }
            .addOnFailureListener { error ->
                Log.e("TEST-DEV", "Something went wrong! Error: $error")
                callback(false)
            }
    }

    fun delete(cpf: String, callback: (Boolean) -> Unit) {
        database.collection(FirestoreProperties.COLLECTION_EMPLOYEES)
            .document(cpf)
            .delete()
            .addOnSuccessListener {
                Log.i("TEST-DEV", "The employee was deleted successfully!")
                callback(true)
            }
            .addOnFailureListener { error ->
                Log.e("TEST-DEV", "Something went wrong! Error: $error")
                callback(false)
            }
    }

    fun findAll(callback: (List<Employee>) -> Unit) {
        database.collection(FirestoreProperties.COLLECTION_EMPLOYEES)
            .get()
            .addOnSuccessListener { querySnapshot ->
                val employees = mutableListOf<Employee>()

                for (document in querySnapshot) {
                    employees.add(document.toObject(Employee::class.java))
                }

                Log.i("TEST-DEV", "The list of employees was recovered successfully!")
                callback(employees)
            }
            .addOnFailureListener { error ->
                Log.e("TEST-DEV", "Something went wrong! Error: $error")
                callback(emptyList())
            }
    }

    fun findByCpf(cpf: String, callback: (Employee?) -> Unit) {
        database.collection(FirestoreProperties.COLLECTION_EMPLOYEES)
            .whereEqualTo(FirestoreProperties.FIELD_CPF, cpf)
            .get()
            .addOnSuccessListener { querySnapshot ->
                val employees = mutableListOf<Employee>()

                for (document in querySnapshot) {
                    employees.add(document.toObject(Employee::class.java))
                }

                Log.i("TEST-DEV", "The search of employees was done successfully!")
                callback(employees.firstOrNull())
            }
            .addOnFailureListener { error ->
                Log.e("TEST-DEV", "Something went wrong! Error: $error")
                callback(null)
            }
    }

    fun findBySector(sector: String, callback: (List<Employee>) -> Unit) {
        database.collection(FirestoreProperties.COLLECTION_EMPLOYEES)
            .whereEqualTo(FirestoreProperties.FIELD_SECTOR, sector)
            .get()
            .addOnSuccessListener { querySnapshot ->
                val employees = mutableListOf<Employee>()

                for (document in querySnapshot) {
                    employees.add(document.toObject(Employee::class.java))
                }

                Log.i("TEST-DEV", "The search of employees by sector was done successfully!")
                callback(employees)
            }
            .addOnFailureListener { error ->
                Log.e("TEST-DEV", "Something went wrong! Error: $error")
                callback(emptyList())
            }
    }
}