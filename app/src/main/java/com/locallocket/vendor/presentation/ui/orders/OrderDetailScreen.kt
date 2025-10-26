package com.locallocket.vendor.presentation.ui.orders

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import com.locallocket.vendor.data.model.Order
import com.locallocket.vendor.data.model.OrderItem
import com.locallocket.vendor.presentation.viewmodel.OrderDetailViewModel
import com.locallocket.vendor.util.Constants
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun OrderDetailScreen(
    orderId: Long,
    onNavigateBack: () -> Unit,
    viewModel: OrderDetailViewModel = hiltViewModel()
) {
    val state by viewModel.state.collectAsState()
    val snackbarHostState = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()
    var showStatusDialog by remember { mutableStateOf(false) }

    LaunchedEffect(orderId) {
        viewModel.loadOrderDetail(orderId)
    }

    LaunchedEffect(state.error) {
        state.error?.let { error ->
            scope.launch {
                snackbarHostState.showSnackbar(error)
            }
            viewModel.clearError()
        }
    }

    LaunchedEffect(state.successMessage) {
        state.successMessage?.let { message ->
            scope.launch {
                snackbarHostState.showSnackbar(message)
            }
            viewModel.clearSuccessMessage()
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        text = state.order?.let { "Order #${it.orderNumber}" } ?: "Order Details",
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                },
                navigationIcon = {
                    IconButton(onClick = onNavigateBack) {
                        Icon(Icons.Default.ArrowBack, contentDescription = "Back")
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.primary,
                    titleContentColor = MaterialTheme.colorScheme.onPrimary,
                    navigationIconContentColor = MaterialTheme.colorScheme.onPrimary
                )
            )
        },
        snackbarHost = { SnackbarHost(snackbarHostState) }
    ) { paddingValues ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
        ) {
            when {
                state.isLoading -> {
                    Box(
                        modifier = Modifier.fillMaxSize(),
                        contentAlignment = Alignment.Center
                    ) {
                        CircularProgressIndicator()
                    }
                }
                state.order == null -> {
                    Box(
                        modifier = Modifier.fillMaxSize(),
                        contentAlignment = Alignment.Center
                    ) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Icon(
                                Icons.Default.ErrorOutline,
                                contentDescription = null,
                                modifier = Modifier.size(64.dp),
                                tint = MaterialTheme.colorScheme.error
                            )
                            Spacer(modifier = Modifier.height(16.dp))
                            Text("Order not found", style = MaterialTheme.typography.titleLarge)
                        }
                    }
                }
                else -> {
                    OrderDetailContent(
                        order = state.order!!,
                        onUpdateStatus = { showStatusDialog = true },
                        isUpdatingStatus = state.isUpdatingStatus
                    )
                }
            }
        }

        // Status Update Dialog
        if (showStatusDialog) {
            state.order?.let { order ->
                UpdateStatusDialog(
                    currentStatus = order.status,
                    onDismiss = { showStatusDialog = false },
                    onConfirm = { action, reason, minutes ->
                        when (action) {
                            "ACCEPT" -> viewModel.acceptOrder(order.id, minutes ?: 30)
                            "REJECT" -> viewModel.rejectOrder(order.id, reason ?: "")
                            "START_PREP" -> viewModel.startPreparation(order.id)
                            "MARK_READY" -> viewModel.markReady(order.id)
                            "OUT_FOR_DELIVERY" -> viewModel.markOutForDelivery(order.id)
                            "MARK_DELIVERED" -> viewModel.markDelivered(order.id)
                        }
                        showStatusDialog = false
                    }
                )
            }
        }

    }
}

@Composable
private fun UpdateStatusDialog(
    currentStatus: String,
    onDismiss: () -> Unit,
    onConfirm: (action: String, reason: String?, deliveryMinutes: Int?) -> Unit
) {
    var selectedAction by remember { mutableStateOf("") }
    var rejectReason by remember { mutableStateOf("") }
    var deliveryMinutes by remember { mutableStateOf("30") }

    val availableActions = when (currentStatus.uppercase()) {
        "PENDING" -> listOf(
            "ACCEPT" to "Accept Order",
            "REJECT" to "Reject Order"
        )
        "ACCEPTED" -> listOf(
            "START_PREP" to "Start Preparing"
        )
        "INPROGRESS" -> listOf(
            "MARK_READY" to "Mark as Ready"
        )
        "READY" -> listOf(
            "OUT_FOR_DELIVERY" to "Out for Delivery"
        )
        "OUTFORDELIVERY" -> listOf(
            "MARK_DELIVERED" to "Mark as Delivered"
        )
        else -> emptyList()
    }

    selectedAction = availableActions.firstOrNull()?.first ?: ""

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Update Order") },
        text = {
            Column {
                Text("Select action:")
                Spacer(modifier = Modifier.height(16.dp))

                availableActions.forEach { (action, label) ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        RadioButton(
                            selected = selectedAction == action,
                            onClick = { selectedAction = action }
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(label)
                    }
                }

                if (selectedAction == "ACCEPT") {
                    Spacer(modifier = Modifier.height(16.dp))
                    OutlinedTextField(
                        value = deliveryMinutes,
                        onValueChange = { deliveryMinutes = it.filter { char -> char.isDigit() } },
                        label = { Text("Estimated delivery (minutes)") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        modifier = Modifier.fillMaxWidth(),
                        singleLine = true
                    )
                }

                if (selectedAction == "REJECT") {
                    Spacer(modifier = Modifier.height(16.dp))
                    OutlinedTextField(
                        value = rejectReason,
                        onValueChange = { rejectReason = it },
                        label = { Text("Rejection reason *") },
                        modifier = Modifier.fillMaxWidth(),
                        maxLines = 3
                    )
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    when (selectedAction) {
                        "ACCEPT" -> {
                            val minutes = deliveryMinutes.toIntOrNull() ?: 30
                            onConfirm("ACCEPT", null, minutes)
                        }
                        "REJECT" -> {
                            if (rejectReason.isNotBlank()) {
                                onConfirm("REJECT", rejectReason, null)
                            }
                        }
                        else -> onConfirm(selectedAction, null, null)
                    }
                },
                enabled = when (selectedAction) {
                    "REJECT" -> rejectReason.isNotBlank()
                    else -> selectedAction.isNotBlank()
                }
            ) {
                Text("Confirm")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancel")
            }
        }
    )
}



@Composable
private fun OrderDetailContent(
    order: Order,
    onUpdateStatus: () -> Unit,
    isUpdatingStatus: Boolean
) {
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Order Status Card
        item {
            OrderStatusCard(
                order = order,
                onUpdateStatus = onUpdateStatus,
                isUpdatingStatus = isUpdatingStatus
            )
        }

        // Customer Info Card
        item {
            CustomerInfoCard(order = order)
        }

        // Order Items Header
        item {
            Text(
                text = "Order Items (${order.items.size})",
                style = MaterialTheme.typography.titleMedium.copy(
                    fontWeight = FontWeight.Bold
                )
            )
        }

        // Order Items List
        items(order.items) { item ->
            OrderItemCard(item = item)
        }

        // Payment Summary
        item {
            PaymentSummaryCard(order = order)
        }

        // Extra bottom padding
        item {
            Spacer(modifier = Modifier.height(16.dp))
        }
    }
}

@Composable
private fun OrderStatusCard(
    order: Order,
    onUpdateStatus: () -> Unit,
    isUpdatingStatus: Boolean
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
    ) {
        Column(
            modifier = Modifier.padding(20.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Order Status",
                    style = MaterialTheme.typography.titleMedium.copy(
                        fontWeight = FontWeight.Bold
                    )
                )
                OrderStatusBadge(status = order.status)
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Only show update button for active orders
            if (order.status != Constants.ORDER_STATUS_DELIVERED &&
                order.status != Constants.ORDER_STATUS_CANCELLED &&
                order.status != Constants.ORDER_STATUS_REJECTED
            ) {
                Button(
                    onClick = onUpdateStatus,
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp),
                    enabled = !isUpdatingStatus
                ) {
                    if (isUpdatingStatus) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(20.dp),
                            color = MaterialTheme.colorScheme.onPrimary,
                            strokeWidth = 2.dp
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("Updating...")
                    } else {
                        Icon(Icons.Default.Edit, contentDescription = null)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("Update Status")
                    }
                }
            }
        }
    }
}

@Composable
private fun CustomerInfoCard(order: Order) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
    ) {
        Column(
            modifier = Modifier.padding(20.dp)
        ) {
            Text(
                text = "Customer Information",
                style = MaterialTheme.typography.titleMedium.copy(
                    fontWeight = FontWeight.Bold
                )
            )
            Spacer(modifier = Modifier.height(16.dp))

            InfoRow(
                icon = Icons.Default.Person,
                label = "Name",
                value = order.customerName
            )
            Spacer(modifier = Modifier.height(12.dp))
            InfoRow(
                icon = Icons.Default.Phone,
                label = "Phone",
                value = order.customerPhone
            )
            Spacer(modifier = Modifier.height(12.dp))
            InfoRow(
                icon = Icons.Default.LocationOn,
                label = "Delivery Address",
                value = order.deliveryAddress
            )

            if (!order.specialInstructions.isNullOrBlank()) {
                Spacer(modifier = Modifier.height(12.dp))
                InfoRow(
                    icon = Icons.Default.Notes,
                    label = "Special Instructions",
                    value = order.specialInstructions
                )
            }
        }
    }
}

@Composable
private fun InfoRow(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    label: String,
    value: String
) {
    Row(
        verticalAlignment = Alignment.Top
    ) {
        Icon(
            icon,
            contentDescription = null,
            modifier = Modifier.size(20.dp),
            tint = MaterialTheme.colorScheme.primary
        )
        Spacer(modifier = Modifier.width(12.dp))
        Column {
            Text(
                text = label,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Text(
                text = value,
                style = MaterialTheme.typography.bodyMedium.copy(
                    fontWeight = FontWeight.Medium
                )
            )
        }
    }
}

@Composable
private fun OrderItemCard(item: OrderItem) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceVariant
        )
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = item.productName,
                    style = MaterialTheme.typography.bodyMedium.copy(
                        fontWeight = FontWeight.SemiBold
                    ),
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = "₹${item.priceAtTime} × ${item.quantity}",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            Text(
                text = "₹${item.totalPrice}",
                style = MaterialTheme.typography.titleSmall.copy(
                    fontWeight = FontWeight.Bold
                ),
                color = MaterialTheme.colorScheme.primary
            )
        }
    }
}

@Composable
private fun PaymentSummaryCard(order: Order) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
    ) {
        Column(
            modifier = Modifier.padding(20.dp)
        ) {
            Text(
                text = "Payment Summary",
                style = MaterialTheme.typography.titleMedium.copy(
                    fontWeight = FontWeight.Bold
                )
            )
            Spacer(modifier = Modifier.height(16.dp))

            PaymentRow("Subtotal", order.subtotal.toString())
            PaymentRow("Platform Fee", order.platformFee.toString())
            PaymentRow("Delivery Fee", order.deliveryFee.toString())

            HorizontalDivider(modifier = Modifier.padding(vertical = 12.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = "Total Amount",
                    style = MaterialTheme.typography.titleMedium.copy(
                        fontWeight = FontWeight.Bold
                    )
                )
                Text(
                    text = "₹${order.totalAmount}",
                    style = MaterialTheme.typography.titleMedium.copy(
                        fontWeight = FontWeight.Bold
                    ),
                    color = MaterialTheme.colorScheme.primary
                )
            }

            Spacer(modifier = Modifier.height(8.dp))

            Surface(
                shape = RoundedCornerShape(8.dp),
                color = MaterialTheme.colorScheme.primaryContainer
            ) {
                Text(
                    text = "Payment Method: ${order.paymentMethod ?: "COD"}",
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                    style = MaterialTheme.typography.bodySmall.copy(
                        fontWeight = FontWeight.Medium
                    ),
                    color = MaterialTheme.colorScheme.onPrimaryContainer
                )
            }
        }
    }
}

@Composable
private fun PaymentRow(label: String, amount: String) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Text(
            text = "₹$amount",
            style = MaterialTheme.typography.bodyMedium
        )
    }
    Spacer(modifier = Modifier.height(8.dp))
}
