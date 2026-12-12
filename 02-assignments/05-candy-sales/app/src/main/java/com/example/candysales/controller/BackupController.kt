package com.example.candysales.controller

import com.example.candysales.model.firestore.Customer
import com.example.candysales.model.firestore.Order
import com.example.candysales.model.firestore.OrderItem
import com.example.candysales.model.firestore.Product
import com.example.candysales.model.backup.BackupDao
import com.example.candysales.model.backup.CustomerEntity
import com.example.candysales.model.backup.OrderEntity
import com.example.candysales.model.backup.OrderItemEntity
import com.example.candysales.model.backup.ProductEntity
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

class BackupController(
    private val backupDao: BackupDao,
    private val customerController: CustomerController,
    private val productController: ProductController,
    private val orderController: OrderController
) {
    private val scope = CoroutineScope(Dispatchers.Main)

    fun backup(onSuccess: () -> Unit, onError: (Exception) -> Unit) {
        customerController.findAll(
            onSuccess = { customers ->
                productController.findAll(
                    onSuccess = { products ->
                        orderController.findAll(
                            onSuccess = { orders ->
                                saveBackup(customers, products, orders, onSuccess, onError)
                            },
                            onError = onError
                        )
                    },
                    onError = onError
                )
            },
            onError = onError
        )
    }

    fun readBackup(
        onSuccess: (List<Customer>, List<Product>, List<Order>) -> Unit,
        onError: (Exception) -> Unit
    ) {
        scope.launch {
            try {
                val customers = backupDao.findAllCustomers().map {
                    Customer(
                        cnpj = it.cnpj,
                        name = it.name,
                        phone = it.phone,
                        address = it.address,
                        instagram = it.instagram,
                        whatsapp = it.whatsapp
                    )
                }

                val products = backupDao.findAllProducts().map {
                    Product(
                        candyId = it.candyId,
                        candyType = it.candyType,
                        flavorStrength = it.flavorStrength,
                        texture = it.texture,
                        packagingType = it.packagingType,
                        price = it.price,
                        forExport = it.forExport
                    )
                }

                val orderItems = backupDao.findAllOrderItems()
                val orders = backupDao.findAllOrders().map { orderEntity ->
                    val items = orderItems
                        .filter { it.orderId == orderEntity.orderId }
                        .map {
                            OrderItem(
                                candyId = it.candyId,
                                candyType = it.candyType,
                                quantity = it.quantity,
                                unitPrice = it.unitPrice
                            )
                        }

                    Order(
                        orderId = orderEntity.orderId,
                        customerCnpj = orderEntity.customerCnpj,
                        orderDate = orderEntity.orderDate,
                        items = items
                    )
                }

                onSuccess(customers, products, orders)
            } catch (error: Exception) {
                onError(error)
            }
        }
    }

    private fun saveBackup(
        customers: List<Customer>,
        products: List<Product>,
        orders: List<Order>,
        onSuccess: () -> Unit,
        onError: (Exception) -> Unit
    ) {
        scope.launch {
            try {
                backupDao.deleteAllOrderItems()
                backupDao.deleteAllOrders()
                backupDao.deleteAllProducts()
                backupDao.deleteAllCustomers()

                backupDao.insertCustomers(customers.map {
                    CustomerEntity(
                        cnpj = it.cnpj,
                        name = it.name,
                        phone = it.phone,
                        address = it.address,
                        instagram = it.instagram,
                        whatsapp = it.whatsapp
                    )
                })

                backupDao.insertProducts(products.map {
                    ProductEntity(
                        candyId = it.candyId,
                        candyType = it.candyType,
                        flavorStrength = it.flavorStrength,
                        texture = it.texture,
                        packagingType = it.packagingType,
                        price = it.price,
                        forExport = it.forExport
                    )
                })

                backupDao.insertOrders(orders.map {
                    OrderEntity(
                        orderId = it.orderId,
                        customerCnpj = it.customerCnpj,
                        orderDate = it.orderDate
                    )
                })

                val orderItems = mutableListOf<OrderItemEntity>()
                for (order in orders) {
                    for (item in order.items) {
                        orderItems.add(
                            OrderItemEntity(
                                orderId = order.orderId,
                                candyId = item.candyId,
                                candyType = item.candyType,
                                quantity = item.quantity,
                                unitPrice = item.unitPrice
                            )
                        )
                    }
                }
                backupDao.insertOrderItems(orderItems)

                onSuccess()
            } catch (error: Exception) {
                onError(error)
            }
        }
    }
}
