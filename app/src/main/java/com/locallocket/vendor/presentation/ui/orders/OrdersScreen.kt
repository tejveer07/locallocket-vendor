package com.locallocket.vendor.presentation.ui.orders

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import com.locallocket.vendor.data.model.Order
import com.locallocket.vendor.presentation.viewmodel.OrdersViewModel
import com.locallocket.vendor.util.Constants
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun OrdersScreen(
    onNavigateBack: () -> Unit,
    onNavigateToOrderDetail: (Long) -> Unit,
    viewModel: OrdersViewModel = hiltViewModel()
) {
    val state by viewModel.state.collectAsState()
    val snackbarHostState = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()

    var selectedTab by remember { mutableIntStateOf(0) }
    val statusFilters = listOf(
        "All" to null,
        "Pending" to Constants.ORDER_STATUS_PENDING,
        "Confirmed" to Constants.ORDER_STATUS_CONFIRMED,
        "Preparing" to Constants.ORDER_STATUS_PREPARING,
        "Delivered" to Constants.ORDER_STATUS_DELIVERED
    )

    LaunchedEffect(state.error) {
        state.error?.let { error ->
            scope.launch {
                snackbarHostState.showSnackbar(error)
            }
            viewModel.clearError()
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Orders Management") },
                navigationIcon = {
                    IconButton(onClick = onNavigateBack) {
                        Icon(Icons.Default.ArrowBack, contentDescription = "Back")
                    }
                },
                actions = {
                    IconButton(onClick = { viewModel.loadOrders(state.selectedStatus) }) {
                        Icon(Icons.Default.Refresh, contentDescription = "Refresh")
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.primary,
                    titleContentColor = MaterialTheme.colorScheme.onPrimary,
                    navigationIconContentColor = MaterialTheme.colorScheme.onPrimary,
                    actionIconContentColor = MaterialTheme.colorScheme.onPrimary
                )
            )
        },
        snackbarHost = { SnackbarHost(snackbarHostState) }
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
        ) {
            // Filter Tabs
            ScrollableTabRow(
                selectedTabIndex = selectedTab,
                containerColor = MaterialTheme.colorScheme.surface,
                contentColor = MaterialTheme.colorScheme.primary,
                edgePadding = 16.dp
            ) {
                statusFilters.forEachIndexed { index, (label, status) ->
                    Tab(
                        selected = selectedTab == index,
                        onClick = {
                            selectedTab = index
                            viewModel.loadOrders(status)
                        },
                        text = {
                            Text(
                                text = label,
                                fontWeight = if (selectedTab == index) FontWeight.Bold else FontWeight.Normal
                            )
                        }
                    )
                }
            }

            Divider()

            // Orders List
            when {
                state.isLoading && state.orders.isEmpty() -> {
                    Box(
                        modifier = Modifier.fillMaxSize(),
                        contentAlignment = Alignment.Center
                    ) {
                        CircularProgressIndicator()
                    }
                }
                state.orders.isEmpty() -> {
                    EmptyOrdersState()
                }
                else -> {
                    LazyColumn(
                        modifier = Modifier.fillMaxSize(),
                        contentPadding = PaddingValues(16.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        if (state.isLoading) {
                            item {
                                Box(
                                    modifier = Modifier.fillMaxWidth(),
                                    contentAlignment = Alignment.Center
                                ) {
                                    CircularProgressIndicator(modifier = Modifier.size(24.dp))
                                }
                            }
                        }

                        items(
                            items = state.orders,
                            key = { it.id }
                        ) { order ->
                            OrderListItem(
                                order = order,
                                onClick = { onNavigateToOrderDetail(order.id) }
                            )
                        }
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun OrderListItem(
    order: Order,
    onClick: () -> Unit
) {
    Card(
        onClick = onClick,
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(12.dp),
        elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
    ) {
        Column(
            modifier = Modifier.padding(16.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Top
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "Order #${order.orderNumber}",
                        style = MaterialTheme.typography.titleMedium.copy(
                            fontWeight = FontWeight.Bold
                        ),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            Icons.Default.Person,
                            contentDescription = null,
                            modifier = Modifier.size(16.dp),
                            tint = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            text = order.customerName,
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }

                OrderStatusBadge(status = order.status)
            }

            Spacer(modifier = Modifier.height(12.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        text = "${order.totalItems} items • ₹${order.totalAmount}",
                        style = MaterialTheme.typography.bodyMedium.copy(
                            fontWeight = FontWeight.SemiBold
                        ),
                        color = MaterialTheme.colorScheme.primary
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = formatDate(order.createdAt),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }

                Icon(
                    Icons.Default.ChevronRight,
                    contentDescription = "View details",
                    tint = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}


@Composable
fun OrderStatusBadge(status: String) {
    val (backgroundColor, textColor, text) = when (status.uppercase()) {
        Constants.ORDER_STATUS_PENDING -> Triple(
            Color(0xFFFF9800).copy(alpha = 0.15f),
            Color(0xFFFF9800),
            "Pending"
        )
        Constants.ORDER_STATUS_ACCEPTED -> Triple(
            Color(0xFF4CAF50).copy(alpha = 0.15f),
            Color(0xFF4CAF50),
            "Accepted"
        )
        Constants.ORDER_STATUS_CONFIRMED -> Triple(
            Color(0xFF2196F3).copy(alpha = 0.15f),
            Color(0xFF2196F3),
            "Confirmed"
        )
        "INPROGRESS", Constants.ORDER_STATUS_PREPARING -> Triple(  // Handle both
            Color(0xFF9C27B0).copy(alpha = 0.15f),
            Color(0xFF9C27B0),
            "Preparing"
        )
        "READY", Constants.ORDER_STATUS_READY -> Triple(  // ✅ Added READY
            Color(0xFFFF9800).copy(alpha = 0.15f),
            Color(0xFFFF9800),
            "Ready"
        )
        "OUTFORDELIVERY", Constants.ORDER_STATUS_OUT_FOR_DELIVERY -> Triple(  // Handle both formats
            Color(0xFF00BCD4).copy(alpha = 0.15f),
            Color(0xFF00BCD4),
            "Out for Delivery"
        )
        Constants.ORDER_STATUS_DELIVERED -> Triple(
            Color(0xFF4CAF50).copy(alpha = 0.15f),
            Color(0xFF4CAF50),
            "Delivered"
        )
        Constants.ORDER_STATUS_CANCELLED -> Triple(
            Color(0xFFF44336).copy(alpha = 0.15f),
            Color(0xFFF44336),
            "Cancelled"
        )
        Constants.ORDER_STATUS_REJECTED -> Triple(
            Color(0xFFF44336).copy(alpha = 0.15f),
            Color(0xFFF44336),
            "Rejected"
        )
        else -> Triple(
            MaterialTheme.colorScheme.surfaceVariant,
            MaterialTheme.colorScheme.onSurfaceVariant,
            status
        )
    }

    Surface(
        shape = RoundedCornerShape(12.dp),
        color = backgroundColor
    ) {
        Text(
            text = text,
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 4.dp),
            style = MaterialTheme.typography.bodySmall.copy(
                fontWeight = FontWeight.SemiBold
            ),
            color = textColor
        )
    }
}




//@Composable
//private fun OrderStatusBadge(status: String) {
//    val (backgroundColor, textColor, text) = when (status.uppercase()) {
//        Constants.ORDER_STATUS_PENDING -> Triple(
//            Color(0xFFFF9800).copy(alpha = 0.15f),
//            Color(0xFFFF9800),
//            "Pending"
//        )
//        Constants.ORDER_STATUS_CONFIRMED -> Triple(
//            Color(0xFF2196F3).copy(alpha = 0.15f),
//            Color(0xFF2196F3),
//            "Confirmed"
//        )
//        Constants.ORDER_STATUS_PREPARING -> Triple(
//            Color(0xFF9C27B0).copy(alpha = 0.15f),
//            Color(0xFF9C27B0),
//            "Preparing"
//        )
//        Constants.ORDER_STATUS_OUT_FOR_DELIVERY -> Triple(
//            Color(0xFF00BCD4).copy(alpha = 0.15f),
//            Color(0xFF00BCD4),
//            "Out for Delivery"
//        )
//        Constants.ORDER_STATUS_DELIVERED -> Triple(
//            Color(0xFF4CAF50).copy(alpha = 0.15f),
//            Color(0xFF4CAF50),
//            "Delivered"
//        )
//        Constants.ORDER_STATUS_CANCELLED -> Triple(
//            Color(0xFFF44336).copy(alpha = 0.15f),
//            Color(0xFFF44336),
//            "Cancelled"
//        )
//        Constants.ORDER_STATUS_REJECTED -> Triple(
//            Color(0xFFF44336).copy(alpha = 0.15f),
//            Color(0xFFF44336),
//            "Rejected"
//        )
//        else -> Triple(
//            MaterialTheme.colorScheme.surfaceVariant,
//            MaterialTheme.colorScheme.onSurfaceVariant,
//            status
//        )
//    }
//
//    Surface(
//        shape = RoundedCornerShape(12.dp),
//        color = backgroundColor
//    ) {
//        Text(
//            text = text,
//            modifier = Modifier.padding(horizontal = 12.dp, vertical = 4.dp),
//            style = MaterialTheme.typography.bodySmall.copy(
//                fontWeight = FontWeight.SemiBold
//            ),
//            color = textColor
//        )
//    }
//}

@Composable
private fun EmptyOrdersState() {
    Box(
        modifier = Modifier.fillMaxSize(),
        contentAlignment = Alignment.Center
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier.padding(32.dp)
        ) {
            Icon(
                Icons.Default.ShoppingCart,
                contentDescription = null,
                modifier = Modifier.size(80.dp),
                tint = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.6f)
            )
            Spacer(modifier = Modifier.height(16.dp))
            Text(
                text = "No orders found",
                style = MaterialTheme.typography.titleLarge.copy(
                    fontWeight = FontWeight.Bold
                )
            )
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = "Orders will appear here when customers place them",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

private fun formatDate(dateString: String): String {
    return try {
        // Simplified date formatting
        val parts = dateString.split("T")[0].split("-")
        "${parts[2]}/${parts[1]}/${parts[0]}"
    } catch (e: Exception) {
        dateString
    }
}
