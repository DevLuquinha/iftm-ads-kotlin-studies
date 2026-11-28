package com.example.employeemanagement.viewmodel

import androidx.lifecycle.ViewModel
import com.example.employeemanagement.data.Employee
import com.example.employeemanagement.repository.BackupRepository
import com.example.employeemanagement.repository.EmployeeRepository

class EmployeeViewModel(
    private val employeeRepository: EmployeeRepository,
    private val backupRepository: BackupRepository
) : ViewModel() {
    fun insert(employee: Employee, callback: (Boolean) -> Unit) {
        employeeRepository.insert(employee, callback)
    }

    fun update(employee: Employee, callback: (Boolean) -> Unit) {
        employeeRepository.update(employee, callback)
    }

    fun delete(cpf: String, callback: (Boolean) -> Unit) {
        employeeRepository.delete(cpf, callback)
    }

    fun findAll(callback: (List<Employee>) -> Unit) {
        employeeRepository.findAll(callback)
    }

    fun findByCpf(cpf: String, callback: (Employee?) -> Unit) {
        employeeRepository.findByCpf(cpf, callback)
    }

    fun findBySector(sector: String, callback: (List<Employee>) -> Unit) {
        employeeRepository.findBySector(sector, callback)
    }

    fun findByName(name: String, callback: (List<Employee>) -> Unit) {
        employeeRepository.findAll { employees ->
            callback(employees.filter { it.name.contains(name, ignoreCase = true) })
        }
    }

    fun countEmployees(callback: (Int) -> Unit) {
        employeeRepository.findAll { employees ->
            callback(employees.size)
        }
    }

    fun averageAge(callback: (Double?) -> Unit) {
        employeeRepository.findAll { employees ->
            if (employees.isEmpty()) {
                callback(null)
            } else {
                val average = employees.map { it.age }.average()
                callback(average)
            }
        }
    }

    fun highestSalary(callback: (Employee?) -> Unit) {
        // findAll, then callback(employees.maxByOrNull { it.salary })
        employeeRepository.findAll { employees ->
            callback(employees.maxByOrNull { it.salary })
        }
    }

    fun backup(callback: (Boolean) -> Unit) {
        employeeRepository.findAll { employees ->
            if (employees.isEmpty()) {
                callback(false)
            } else {
                callback(backupRepository.save(employees))
            }
        }
    }

    fun restore(callback: (Boolean) -> Unit) {
        val employees = backupRepository.read()
        if (employees.isEmpty()) {
            callback(false)
        } else {
            var finished = 0
            var allSucceeded = true

            for (employee in employees) {
                employeeRepository.update(employee) { success ->
                    finished++
                    if (!success) {
                        allSucceeded = false
                    }

                    if (finished == employees.size) {
                        callback(allSucceeded)
                    }
                }
            }
        }
    }
}