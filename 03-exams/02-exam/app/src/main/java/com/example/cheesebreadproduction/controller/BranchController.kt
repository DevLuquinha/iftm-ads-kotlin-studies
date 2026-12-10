package com.example.cheesebreadproduction.controller

import android.util.Log
import com.example.cheesebreadproduction.model.Branch
import com.example.cheesebreadproduction.model.FirestoreProperties
import com.google.firebase.Firebase
import com.google.firebase.firestore.firestore

class BranchController {
    private val database = Firebase.firestore

    fun validate(branch: Branch): Map<String, String> {
        val resultMap = mutableMapOf<String, String>()

        if (branch.branchId.isBlank()) {
            resultMap[FirestoreProperties.FIELD_BRANCH_ID] = "The branch ID cannot be empty"
        } else if (branch.branchId.contains("/")) {
            resultMap[FirestoreProperties.FIELD_BRANCH_ID] = "The branch ID cannot contain \"/\""
        }

        if (branch.cityName.isBlank()) {
            resultMap[FirestoreProperties.FIELD_CITY_NAME] = "The city name cannot be empty"
        }

        if (branch.employeeCount <= 0) {
            resultMap[FirestoreProperties.FIELD_EMPLOYEE_COUNT] =
                "The employee count must be greater than zero"
        }

        if (branch.dailyProductionKg <= 0) {
            resultMap[FirestoreProperties.FIELD_DAILY_PRODUCTION_KG] =
                "The daily production kg must be greater than zero"
        }

        return resultMap
    }

    fun insert(branch: Branch, onSuccess: () -> Unit, onError: (Exception) -> Unit) {
        val resultMap = validate(branch)
        if (resultMap.isNotEmpty()) {
            onError(Exception(resultMap.values.first()))
            return
        }

        database.collection(FirestoreProperties.COLLECTION_BRANCHES)
            .whereEqualTo(FirestoreProperties.FIELD_BRANCH_ID, branch.branchId)
            .get()
            .addOnSuccessListener { querySnapshot ->
                if (!querySnapshot.isEmpty) {
                    onError(Exception("A branch with this ID already exists"))
                } else {
                    database.collection(FirestoreProperties.COLLECTION_BRANCHES)
                        .document(branch.branchId)
                        .set(branch)
                        .addOnSuccessListener {
                            onSuccess()
                        }
                        .addOnFailureListener { error ->
                            onError(error)
                        }
                }
            }
            .addOnFailureListener { error ->
                Log.e("TEST-DEV", "Something went wrong! Error: $error")
                onError(error)
            }
    }

    fun update(branch: Branch, onSuccess: () -> Unit, onError: (Exception) -> Unit) {
        val resultMap = validate(branch)
        if (resultMap.isNotEmpty()) {
            onError(Exception(resultMap.values.first()))
            return
        }

        database.collection(FirestoreProperties.COLLECTION_BRANCHES)
            .document(branch.branchId)
            .set(branch)
            .addOnSuccessListener {
                onSuccess()
            }
            .addOnFailureListener { error ->
                onError(error)
            }
    }

    fun findAll(onSuccess: (List<Branch>) -> Unit, onError: (Exception) -> Unit) {
        database.collection(FirestoreProperties.COLLECTION_BRANCHES)
            .get()
            .addOnSuccessListener { querySnapshot ->
                val branches = mutableListOf<Branch>()
                for (document in querySnapshot) {
                    branches.add(document.toObject(Branch::class.java))
                }

                onSuccess(branches)
            }
            .addOnFailureListener {
                onError(it)
            }
    }

    fun delete(branchId: String, onSuccess: () -> Unit, onError: (Exception) -> Unit) {
        database.collection(FirestoreProperties.COLLECTION_CHEESE_BREADS)
            .whereEqualTo(FirestoreProperties.FIELD_BRANCH_ID, branchId)
            .get()
            .addOnSuccessListener { querySnapshot ->
                if (querySnapshot.isEmpty) {
                    deleteBranchDocument(branchId, onSuccess, onError)
                } else {
                    val total = querySnapshot.size()
                    var finished = 0
                    var failed = false
                    for (document in querySnapshot) {
                        document.reference.delete()
                            .addOnSuccessListener {
                                finished++

                                if (finished == total) {
                                    deleteBranchDocument(branchId, onSuccess, onError)
                                }
                            }
                            .addOnFailureListener {
                                if (!failed) {
                                    failed = true
                                    onError(it)
                                }
                            }
                    }
                }
            }
            .addOnFailureListener { exception ->
                onError(exception)
            }
    }

    private fun deleteBranchDocument(branchId: String, onSuccess: () -> Unit, onError: (Exception) -> Unit) {
        database.collection(FirestoreProperties.COLLECTION_BRANCHES)
            .document(branchId)
            .delete()
            .addOnSuccessListener {
                onSuccess()
            }
            .addOnFailureListener { error ->
                onError(error)
            }
    }
}