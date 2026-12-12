package com.example.candysales.model.backup

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query

@Dao
interface BackupDao {
    @Insert
    suspend fun insertCustomers(customers: List<CustomerEntity>)

    @Insert
    suspend fun insertProducts(products: List<ProductEntity>)

    @Insert
    suspend fun insertOrders(orders: List<OrderEntity>)

    @Insert
    suspend fun insertOrderItems(orderItems: List<OrderItemEntity>)

    @Query("SELECT * FROM customers")
    suspend fun findAllCustomers(): List<CustomerEntity>

    @Query("SELECT * FROM products")
    suspend fun findAllProducts(): List<ProductEntity>

    @Query("SELECT * FROM orders ORDER BY orderDate")
    suspend fun findAllOrders(): List<OrderEntity>

    @Query("SELECT * FROM order_items")
    suspend fun findAllOrderItems(): List<OrderItemEntity>

    @Query("DELETE FROM order_items")
    suspend fun deleteAllOrderItems()

    @Query("DELETE FROM orders")
    suspend fun deleteAllOrders()

    @Query("DELETE FROM products")
    suspend fun deleteAllProducts()

    @Query("DELETE FROM customers")
    suspend fun deleteAllCustomers()
}
