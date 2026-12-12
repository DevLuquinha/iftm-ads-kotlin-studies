package com.example.candysales.view.screens

import android.widget.Toast
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberDatePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import com.example.candysales.controller.CustomerController
import com.example.candysales.controller.OrderController
import com.example.candysales.model.firestore.Customer
import com.example.candysales.model.firestore.Order
import com.example.candysales.model.types.CandyTypes
import com.example.candysales.utils.DateUtils
import com.example.candysales.utils.ReportUtils
import com.example.candysales.view.components.AppTopBar
import com.example.candysales.view.components.DropdownSelector
import com.example.candysales.view.components.OrderCard
import com.example.candysales.view.components.formatCnpj
import com.example.candysales.view.components.formatPhone
import com.example.candysales.view.components.formatPrice
import com.example.candysales.view.navigation.Routes
import kotlin.time.ExperimentalTime

@OptIn(ExperimentalTime::class)
@Composable
fun ReportsScreen(
    navController: NavController,
    customerController: CustomerController,
    orderController: OrderController
) {
    val context = LocalContext.current

    var customers by remember { mutableStateOf<List<Customer>>(emptyList()) }
    var orders by remember { mutableStateOf<List<Order>>(emptyList()) }
    var isLoading by remember { mutableStateOf(true) }

    var selectedCandyType by remember { mutableStateOf<String?>(null) }
    var startMillis by remember { mutableStateOf<Long?>(null) }
    var endMillis by remember { mutableStateOf<Long?>(null) }
    var showStartPicker by remember { mutableStateOf(false) }
    var showEndPicker by remember { mutableStateOf(false) }

    LaunchedEffect(Unit) {
        customerController.findAll(
            onSuccess = { customerResult ->
                customers = customerResult.sortedBy { it.name }
                orderController.findAll(
                    onSuccess = { orderResult ->
                        orders = orderResult
                        isLoading = false
                    },
                    onError = { error ->
                        isLoading = false
                        Toast.makeText(context, "Error loading orders: ${error.message}", Toast.LENGTH_LONG).show()
                    }
                )
            },
            onError = { error ->
                isLoading = false
                Toast.makeText(context, "Error loading customers: ${error.message}", Toast.LENGTH_LONG).show()
            }
        )
    }

    fun customerName(cnpj: String): String? {
        return customers.find { it.cnpj == cnpj }?.name
    }

    Scaffold(
        topBar = { AppTopBar(title = "Reports", onBack = { navController.popBackStack() }) }
    ) { innerPadding ->
        if (isLoading) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding),
                contentAlignment = Alignment.Center
            ) {
                CircularProgressIndicator()
            }
        } else {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
                    .verticalScroll(rememberScrollState())
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(24.dp)
            ) {
                ReportSection(title = "a) Customers who bought a candy type (last 30 days)") {
                    DropdownSelector(
                        label = "Candy type",
                        options = CandyTypes.ALL,
                        selectedOption = selectedCandyType,
                        optionLabel = { it },
                        onOptionSelected = { selectedCandyType = it },
                        modifier = Modifier.fillMaxWidth()
                    )

                    val candyType = selectedCandyType
                    if (candyType == null) {
                        EmptyMessage(text = "Select a candy type")
                    } else {
                        val buyers = ReportUtils.customersWhoBoughtType(orders, customers, candyType)
                        if (buyers.isEmpty()) {
                            EmptyMessage(text = "No customer bought $candyType in the last 30 days")
                        }
                        for (customer in buyers) {
                            CustomerLine(customer = customer)
                        }
                    }
                }

                ReportSection(title = "b) Biggest buyer by value (last 30 days): trip to Ouro Preto-MG") {
                    val (topBuyers, highestTotal) = ReportUtils.topBuyersByValue(orders, customers)
                    if (topBuyers.isEmpty()) {
                        EmptyMessage(text = "No sales in the last 30 days")
                    } else {
                        if (topBuyers.size > 1) {
                            TieMessage(text = "Tie between ${topBuyers.size} customers")
                        }
                        TieMessage(text = "Total bought: ${formatPrice(highestTotal)}")
                        for (customer in topBuyers) {
                            CustomerLine(customer = customer)
                        }
                    }
                }

                ReportSection(title = "c) Biggest buyer by quantity (last 30 days): dinner in Delfinópolis-MG") {
                    val (topBuyers, highestQuantity) = ReportUtils.topBuyersByQuantity(orders, customers)
                    if (topBuyers.isEmpty()) {
                        EmptyMessage(text = "No sales in the last 30 days")
                    } else {
                        if (topBuyers.size > 1) {
                            TieMessage(text = "Tie between ${topBuyers.size} customers")
                        }
                        TieMessage(text = "Units bought: $highestQuantity")
                        for (customer in topBuyers) {
                            CustomerLine(customer = customer)
                        }
                    }
                }

                ReportSection(title = "d) All sales between two dates") {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        val start = startMillis
                        val end = endMillis
                        OutlinedButton(
                            onClick = { showStartPicker = true },
                            modifier = Modifier.weight(1f)
                        ) {
                            Text(text = if (start == null) "Start date" else DateUtils.formatMillis(start))
                        }
                        OutlinedButton(
                            onClick = { showEndPicker = true },
                            modifier = Modifier.weight(1f)
                        ) {
                            Text(text = if (end == null) "End date" else DateUtils.formatMillis(end))
                        }
                    }

                    val start = startMillis
                    val end = endMillis
                    if (start == null || end == null) {
                        EmptyMessage(text = "Choose the start and the end dates")
                    } else if (start > end) {
                        Text(
                            text = "The start date must be before the end date",
                            color = MaterialTheme.colorScheme.error
                        )
                    } else {
                        val sales = ReportUtils.ordersBetween(
                            orders,
                            DateUtils.startOfDay(start),
                            DateUtils.endOfDay(end)
                        )
                        if (sales.isEmpty()) {
                            EmptyMessage(text = "No sales in this period")
                        } else {
                            val periodTotal = sales.sumOf { ReportUtils.orderTotal(it) }
                            TieMessage(text = "${sales.size} sales, total of ${formatPrice(periodTotal)}")
                            for (order in sales) {
                                OrderCard(order = order, customerName = customerName(order.customerCnpj))
                            }
                        }
                    }
                }

                ReportSection(title = "e) Best-selling candy types per month (last 12 months)") {
                    val ranking = ReportUtils.monthlyRanking(orders)
                    if (ranking.isEmpty()) {
                        EmptyMessage(text = "No sales in the last 12 months")
                    }
                    for ((month, positions) in ranking) {
                        Text(text = DateUtils.formatMonth(month), style = MaterialTheme.typography.titleSmall)
                        positions.forEachIndexed { index, position ->
                            RankingLine(
                                position = index + 1,
                                text = position.first,
                                value = "${position.second} units"
                            )
                        }
                    }
                }

                ReportSection(title = "f) Average ticket per candy type") {
                    val averages = ReportUtils.averageTicketByType(orders)
                    if (averages.isEmpty()) {
                        EmptyMessage(text = "No sales yet")
                    }
                    for (candyType in averages.keys.sorted()) {
                        RankingLine(
                            position = null,
                            text = candyType,
                            value = formatPrice(averages[candyType] ?: 0.0)
                        )
                    }
                }

                ReportSection(title = "g) Customers without purchases in the last 3 months (send to the CRM)") {
                    val inactiveCustomers = ReportUtils.customersWithoutRecentPurchases(orders, customers)
                    if (inactiveCustomers.isEmpty()) {
                        EmptyMessage(text = "Every customer bought in the last 3 months")
                    }
                    for (customer in inactiveCustomers) {
                        CustomerLine(customer = customer)
                    }
                }

                ReportSection(title = "h) Customers with incomplete data") {
                    val incompleteCustomers = ReportUtils.incompleteCustomers(customers)
                    if (incompleteCustomers.isEmpty()) {
                        EmptyMessage(text = "Every customer has complete data")
                    }
                    for (customer in incompleteCustomers) {
                        CustomerLine(
                            customer = customer,
                            extraText = "Missing: ${ReportUtils.missingFields(customer).joinToString()}"
                        )
                    }
                }

                ReportSection(title = "i) Backup (Firebase to Room)") {
                    Text(
                        text = "Copy all the data from Firebase to the phone (SQLite with Room) and read the backup.",
                        style = MaterialTheme.typography.bodyMedium
                    )
                    Button(
                        onClick = { navController.navigate(Routes.BACKUP) },
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(text = "Open the backup")
                    }
                }
            }
        }
    }

    if (showStartPicker) {
        DatePickerModal(
            initialMillis = startMillis,
            onConfirm = { millis ->
                startMillis = millis
                showStartPicker = false
            },
            onDismiss = { showStartPicker = false }
        )
    }

    if (showEndPicker) {
        DatePickerModal(
            initialMillis = endMillis,
            onConfirm = { millis ->
                endMillis = millis
                showEndPicker = false
            },
            onDismiss = { showEndPicker = false }
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun DatePickerModal(initialMillis: Long?, onConfirm: (Long?) -> Unit, onDismiss: () -> Unit) {
    val datePickerState = rememberDatePickerState(initialSelectedDateMillis = initialMillis)

    DatePickerDialog(
        onDismissRequest = onDismiss,
        confirmButton = {
            TextButton(onClick = { onConfirm(datePickerState.selectedDateMillis) }) {
                Text(text = "OK")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text(text = "Cancel")
            }
        }
    ) {
        DatePicker(state = datePickerState)
    }
}

@Composable
private fun ReportSection(title: String, content: @Composable ColumnScope.() -> Unit) {
    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Text(
            text = title,
            style = MaterialTheme.typography.titleMedium,
            color = MaterialTheme.colorScheme.primary
        )
        content()
        HorizontalDivider(modifier = Modifier.padding(top = 4.dp))
    }
}

@Composable
private fun CustomerLine(customer: Customer, extraText: String? = null) {
    Column(modifier = Modifier.fillMaxWidth()) {
        Text(text = customer.name, style = MaterialTheme.typography.bodyLarge)
        Text(
            text = "CNPJ ${formatCnpj(customer.cnpj)}  •  WhatsApp ${formatPhone(customer.whatsapp).ifBlank { "-" }}",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        if (extraText != null) {
            Text(
                text = extraText,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.error
            )
        }
    }
}

@Composable
private fun RankingLine(position: Int?, text: String, value: String) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically
    ) {
        if (position != null) {
            Text(
                text = "$position.",
                style = MaterialTheme.typography.titleMedium,
                modifier = Modifier.width(36.dp)
            )
        }
        Text(text = text, style = MaterialTheme.typography.bodyLarge, modifier = Modifier.weight(1f))
        Text(text = value, style = MaterialTheme.typography.bodyLarge)
    }
}

@Composable
private fun TieMessage(text: String) {
    Text(
        text = text,
        style = MaterialTheme.typography.labelLarge,
        color = MaterialTheme.colorScheme.tertiary
    )
}

@Composable
private fun EmptyMessage(text: String) {
    Text(
        text = text,
        style = MaterialTheme.typography.bodyMedium,
        color = MaterialTheme.colorScheme.onSurfaceVariant
    )
}
