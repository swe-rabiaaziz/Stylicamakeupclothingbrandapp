package com.example.stylicamakeupclothingbrandapp.ui.admin

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import com.example.stylicamakeupclothingbrandapp.data.models.*
import com.example.stylicamakeupclothingbrandapp.data.repository.*
import com.example.stylicamakeupclothingbrandapp.ui.theme.*
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

import com.example.stylicamakeupclothingbrandapp.ui.components.AppBackground

@Composable
fun ManagementScaffold(
    title: String,
    onBack: () -> Unit,
    onAddClick: (() -> Unit)? = null,
    searchQuery: String = "",
    onSearchChange: (String) -> Unit = {},
    content: @Composable () -> Unit
) {
    AppBackground {
        Column(modifier = Modifier.fillMaxSize().statusBarsPadding()) {
            // Floating Header Card
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                shape = RoundedCornerShape(24.dp),
                colors = CardDefaults.cardColors(containerColor = AppWhite.copy(alpha = 0.95f)),
                elevation = CardDefaults.cardElevation(8.dp)
            ) {
                Column(modifier = Modifier.padding(8.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth().padding(horizontal = 4.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        IconButton(onClick = onBack) { Icon(Icons.Default.ArrowBack, null, tint = AppBlack) }
                        Text(title, fontSize = 22.sp, fontWeight = FontWeight.ExtraBold, modifier = Modifier.weight(1f), color = AppBlack)
                        if (onAddClick != null) {
                            IconButton(onClick = onAddClick) { Icon(Icons.Default.AddCircle, null, tint = YellowAccent, modifier = Modifier.size(32.dp)) }
                        }
                    }
                    if (onSearchChange != {}) {
                        TextField(
                            value = searchQuery,
                            onValueChange = onSearchChange,
                            modifier = Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 8.dp),
                            placeholder = { Text("Search records...", color = Color.Gray) },
                            leadingIcon = { Icon(Icons.Default.Search, null, tint = Color.Gray) },
                            shape = RoundedCornerShape(16.dp),
                            singleLine = true,
                            colors = TextFieldDefaults.colors(
                                focusedContainerColor = BackgroundBrown.copy(alpha = 0.1f),
                                unfocusedContainerColor = BackgroundBrown.copy(alpha = 0.1f),
                                focusedIndicatorColor = Color.Transparent,
                                unfocusedIndicatorColor = Color.Transparent
                            )
                        )
                    }
                }
            }
            
            Box(modifier = Modifier.weight(1f)) {
                content()
            }
        }
    }
}

@Composable
fun ManagementItemCard(title: String, subtitle: String, onDelete: () -> Unit, onEdit: () -> Unit) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = AppWhite.copy(alpha = 0.9f)),
        elevation = CardDefaults.cardElevation(2.dp)
    ) {
        Row(modifier = Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
            Column(modifier = Modifier.weight(1f)) {
                Text(title, fontWeight = FontWeight.Bold, fontSize = 16.sp, color = AppBlack)
                Text(subtitle, fontSize = 12.sp, color = Color.Gray)
            }
            IconButton(onClick = onEdit) { Icon(Icons.Default.Edit, null, tint = YellowAccent) }
            IconButton(onClick = onDelete) { Icon(Icons.Default.Delete, null, tint = Color.Red.copy(alpha = 0.7f)) }
        }
    }
}

@Composable
fun AdminProductManagementScreen(navController: NavController) {
    val context = LocalContext.current
    val repo = remember { ProductRepository(context) }
    var products by remember { mutableStateOf<List<Product>>(emptyList()) }
    var searchQuery by remember { mutableStateOf("") }
    var selectedCategory by remember { mutableStateOf("All") }
    val categories = listOf("All", "Headwear", "Eyewear", "Tops", "Bottoms", "Footwear", "Accessories", "Makeup")
    
    val scope = rememberCoroutineScope()
    var editingProduct by remember { mutableStateOf<Product?>(null) }
    var isAdding by remember { mutableStateOf(false) }

    fun loadData() {
        scope.launch(Dispatchers.IO) {
            val data = if (searchQuery.isEmpty()) {
                repo.getAllProducts() + repo.getUnapprovedProducts()
            } else {
                repo.searchProducts(searchQuery)
            }
            
            val filtered = if (selectedCategory == "All") data 
                          else data.filter { it.category.equals(selectedCategory, ignoreCase = true) || it.subCategory.equals(selectedCategory, ignoreCase = true) }
            
            withContext(Dispatchers.Main) { products = filtered.distinctBy { it.id } }
        }
    }

    LaunchedEffect(searchQuery, selectedCategory) { loadData() }

    if (editingProduct != null) {
        EditProductDialog(
            product = editingProduct!!,
            isNew = isAdding,
            onDismiss = { editingProduct = null; isAdding = false },
            onSave = { updated ->
                scope.launch(Dispatchers.IO) {
                    if (isAdding) repo.addProduct(updated)
                    else repo.updateProduct(updated)
                    loadData()
                    withContext(Dispatchers.Main) { editingProduct = null; isAdding = false }
                }
            }
        )
    }

    ManagementScaffold(
        title = "Inventory Oversight",
        onBack = { navController.popBackStack() },
        onAddClick = { 
            isAdding = true
            editingProduct = Product(
                id = System.currentTimeMillis().toString(),
                name = "",
                imageUrl = "https://images.unsplash.com/photo-1631214524020-7e18db9a8f92?w=400",
                description = "",
                price = 0.0,
                category = "Tops",
                subCategory = "",
                firstName = "Admin",
                lastName = "User",
                dateOfRegistration = "2026-05-20"
            )
        },
        searchQuery = searchQuery,
        onSearchChange = { searchQuery = it }
    ) {
        Column {
            // Category Chips
            androidx.compose.foundation.lazy.LazyRow(
                modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 8.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(categories) { cat ->
                    val isSelected = selectedCategory == cat
                    FilterChip(
                        selected = isSelected,
                        onClick = { selectedCategory = cat },
                        label = { Text(cat) },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = YellowAccent,
                            selectedLabelColor = AppBlack
                        )
                    )
                }
            }

            LazyColumn(verticalArrangement = Arrangement.spacedBy(12.dp), contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp), modifier = Modifier.weight(1f)) {
                items(products) { product ->
                    ManagementItemCard(
                        title = product.name,
                        subtitle = "${product.category} | ${product.firstName} ${product.lastName} | Reg: ${product.dateOfRegistration} | $${product.price}${if (!product.isApproved) " (PENDING)" else ""}",
                        onDelete = {
                            scope.launch(Dispatchers.IO) {
                                repo.deleteProduct(product.id)
                                loadData()
                            }
                        },
                        onEdit = { isAdding = false; editingProduct = product }
                    )
                }
                item { Spacer(modifier = Modifier.height(20.dp)) }
            }
        }
    }
}

@Composable
fun AdminAnnouncementManagementScreen(navController: NavController) {
    val context = LocalContext.current
    val repo = remember { AnnouncementRepository(context) }
    var announcements by remember { mutableStateOf<List<Announcement>>(emptyList()) }
    var searchQuery by remember { mutableStateOf("") }
    val scope = rememberCoroutineScope()
    var editingAnnouncement by remember { mutableStateOf<Announcement?>(null) }
    var isAdding by remember { mutableStateOf(false) }

    fun loadData() {
        scope.launch(Dispatchers.IO) {
            val data = if (searchQuery.isEmpty()) repo.getAllAnnouncements() else repo.searchAnnouncements(searchQuery)
            withContext(Dispatchers.Main) { announcements = data }
        }
    }

    LaunchedEffect(searchQuery) { loadData() }

    if (editingAnnouncement != null) {
        EditAnnouncementDialog(
            announcement = editingAnnouncement!!,
            isNew = isAdding,
            onDismiss = { editingAnnouncement = null; isAdding = false },
            onSave = { updated ->
                scope.launch(Dispatchers.IO) {
                    if (updated.id == null || isAdding) repo.addAnnouncement(updated)
                    else repo.updateAnnouncement(updated)
                    loadData()
                    withContext(Dispatchers.Main) { editingAnnouncement = null; isAdding = false }
                }
            }
        )
    }

    ManagementScaffold(
        title = "Announcements",
        onBack = { navController.popBackStack() },
        onAddClick = {
            isAdding = true
            editingAnnouncement = Announcement(title = "", description = "", date = "2026-05-20", type = "Sale")
        },
        searchQuery = searchQuery,
        onSearchChange = { searchQuery = it }
    ) {
        LazyColumn(verticalArrangement = Arrangement.spacedBy(12.dp), contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp)) {
            items(announcements) { item ->
                ManagementItemCard(
                    title = item.title,
                    subtitle = "${item.type} - ${item.date}",
                    onDelete = {
                        scope.launch(Dispatchers.IO) {
                            item.id?.let { repo.deleteAnnouncement(it) }
                            loadData()
                        }
                    },
                    onEdit = { isAdding = false; editingAnnouncement = item }
                )
            }
        }
    }
}

@Composable
fun AdminServiceManagementScreen(navController: NavController) {
    val context = LocalContext.current
    val repo = remember { ServiceRepository(context) }
    var services by remember { mutableStateOf<List<ServiceCompany>>(emptyList()) }
    var searchQuery by remember { mutableStateOf("") }
    val scope = rememberCoroutineScope()
    var editingService by remember { mutableStateOf<ServiceCompany?>(null) }
    var isAdding by remember { mutableStateOf(false) }

    fun loadData() {
        scope.launch(Dispatchers.IO) {
            val data = if (searchQuery.isEmpty()) repo.getAllServices() else repo.searchServices(searchQuery)
            withContext(Dispatchers.Main) { services = data }
        }
    }

    LaunchedEffect(searchQuery) { loadData() }

    if (editingService != null) {
        EditServiceDialog(
            service = editingService!!,
            isNew = isAdding,
            onDismiss = { editingService = null; isAdding = false },
            onSave = { updated ->
                scope.launch(Dispatchers.IO) {
                    if (updated.id == null || isAdding) repo.addService(updated)
                    else repo.updateService(updated)
                    loadData()
                    withContext(Dispatchers.Main) { editingService = null; isAdding = false }
                }
            }
        )
    }

    ManagementScaffold(
        title = "Partners & Couriers", 
        onBack = { navController.popBackStack() }, 
        onAddClick = {
            isAdding = true
            editingService = ServiceCompany(name = "", type = "Courier", address = "", phone = "")
        },
        searchQuery = searchQuery,
        onSearchChange = { searchQuery = it }
    ) {
        LazyColumn(verticalArrangement = Arrangement.spacedBy(12.dp), contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp)) {
            items(services) { service ->
                ManagementItemCard(
                    title = service.name,
                    subtitle = "${service.type} | ${service.phone}",
                    onDelete = {
                        scope.launch(Dispatchers.IO) {
                            service.id?.let { repo.deleteService(it) }
                            loadData()
                        }
                    },
                    onEdit = { isAdding = false; editingService = service }
                )
            }
        }
    }
}

@Composable
fun AdminEmployeeManagementScreen(navController: NavController) {
    val context = LocalContext.current
    val repo = remember { EmployeeRepository(context) }
    var employees by remember { mutableStateOf<List<Employee>>(emptyList()) }
    var searchQuery by remember { mutableStateOf("") }
    val scope = rememberCoroutineScope()
    var editingEmployee by remember { mutableStateOf<Employee?>(null) }
    var isAdding by remember { mutableStateOf(false) }

    fun loadData() {
        scope.launch(Dispatchers.IO) {
            val data = if (searchQuery.isEmpty()) repo.getAllEmployees() else repo.searchEmployees(searchQuery)
            withContext(Dispatchers.Main) { employees = data }
        }
    }

    LaunchedEffect(searchQuery) { loadData() }

    if (editingEmployee != null) {
        EditEmployeeDialog(
            employee = editingEmployee!!,
            isNew = isAdding,
            onDismiss = { editingEmployee = null; isAdding = false },
            onSave = { updated ->
                scope.launch(Dispatchers.IO) {
                    if (isAdding) repo.addEmployee(updated)
                    else repo.updateEmployee(updated)
                    loadData()
                    withContext(Dispatchers.Main) { editingEmployee = null; isAdding = false }
                }
            }
        )
    }

    ManagementScaffold(
        title = "Employees Management",
        onBack = { navController.popBackStack() },
        onAddClick = {
            isAdding = true
            editingEmployee = Employee(firstName = "", lastName = "", role = "Staff", dateJoined = "2026-05-20")
        },
        searchQuery = searchQuery,
        onSearchChange = { searchQuery = it }
    ) {
        LazyColumn(verticalArrangement = Arrangement.spacedBy(12.dp), contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp)) {
            items(employees) { emp ->
                EmployeeItemCard(
                    employee = emp,
                    onDelete = {
                        scope.launch(Dispatchers.IO) {
                            emp.id?.let { repo.deleteEmployee(it) }
                            loadData()
                        }
                    },
                    onEdit = { isAdding = false; editingEmployee = emp }
                )
            }
        }
    }
}

@Composable
fun EmployeeItemCard(employee: Employee, onDelete: () -> Unit, onEdit: () -> Unit) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = AppWhite.copy(alpha = 0.9f)),
        elevation = CardDefaults.cardElevation(2.dp)
    ) {
        Row(modifier = Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
            Surface(
                shape = CircleShape,
                color = YellowAccent.copy(alpha = 0.1f),
                modifier = Modifier.size(48.dp)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(Icons.Default.Badge, null, tint = YellowAccent)
                }
            }
            Spacer(modifier = Modifier.width(16.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text("${employee.firstName} ${employee.lastName} (ID: ${employee.id})", fontWeight = FontWeight.Bold, fontSize = 16.sp, color = AppBlack)
                Text("Role: ${employee.role} | Joined: ${employee.dateJoined}", fontSize = 12.sp, color = Color.Gray)
            }
            IconButton(onClick = onEdit) { Icon(Icons.Default.Edit, null, tint = YellowAccent) }
            IconButton(onClick = onDelete) { Icon(Icons.Default.Delete, null, tint = Color.Red.copy(alpha = 0.7f)) }
        }
    }
}

@Composable
fun EditEmployeeDialog(employee: Employee, isNew: Boolean, onDismiss: () -> Unit, onSave: (Employee) -> Unit) {
    var firstName by remember { mutableStateOf(employee.firstName) }
    var lastName by remember { mutableStateOf(employee.lastName) }
    var role by remember { mutableStateOf(employee.role) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(if (isNew) "Add New Employee" else "Edit Employee", fontWeight = FontWeight.Bold) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                OutlinedTextField(value = firstName, onValueChange = { firstName = it }, label = { Text("First Name") })
                OutlinedTextField(value = lastName, onValueChange = { lastName = it }, label = { Text("Last Name") })
                OutlinedTextField(value = role, onValueChange = { role = it }, label = { Text("Role") })
            }
        },
        confirmButton = {
            Button(onClick = { onSave(employee.copy(firstName = firstName, lastName = lastName, role = role)) }, colors = ButtonDefaults.buttonColors(containerColor = YellowAccent, contentColor = AppBlack)) {
                Text("Save")
            }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Cancel", color = Color.Gray) } }
    )
}

@Composable
fun EditProductDialog(product: Product, isNew: Boolean, onDismiss: () -> Unit, onSave: (Product) -> Unit) {
    var name by remember { mutableStateOf(product.name) }
    var price by remember { mutableStateOf(product.price.toString()) }
    var category by remember { mutableStateOf(product.category) }
    var subCategory by remember { mutableStateOf(product.subCategory) }
    var firstName by remember { mutableStateOf(product.firstName) }
    var lastName by remember { mutableStateOf(product.lastName) }
    var dateOfRegistration by remember { mutableStateOf(product.dateOfRegistration) }
    var description by remember { mutableStateOf(product.description) }
    var imageUrl by remember { mutableStateOf(product.imageUrl) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(if (isNew) "Add New Product" else "Edit Product", fontWeight = FontWeight.Bold) },
        text = {
            Column(
                verticalArrangement = Arrangement.spacedBy(12.dp),
                modifier = Modifier.verticalScroll(androidx.compose.foundation.rememberScrollState())
            ) {
                OutlinedTextField(value = name, onValueChange = { name = it }, label = { Text("Product Name") }, modifier = Modifier.fillMaxWidth())
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(value = firstName, onValueChange = { firstName = it }, label = { Text("First Name") }, modifier = Modifier.weight(1f))
                    OutlinedTextField(value = lastName, onValueChange = { lastName = it }, label = { Text("Last Name") }, modifier = Modifier.weight(1f))
                }
                OutlinedTextField(value = dateOfRegistration, onValueChange = { dateOfRegistration = it }, label = { Text("Date of Reg (YYYY-MM-DD)") }, modifier = Modifier.fillMaxWidth())
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(value = category, onValueChange = { category = it }, label = { Text("Category") }, modifier = Modifier.weight(1f))
                    OutlinedTextField(value = subCategory, onValueChange = { subCategory = it }, label = { Text("Subcategory") }, modifier = Modifier.weight(1f))
                }
                OutlinedTextField(value = price, onValueChange = { price = it }, label = { Text("Price") }, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(value = imageUrl, onValueChange = { imageUrl = it }, label = { Text("Image URL") }, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(value = description, onValueChange = { description = it }, label = { Text("Description") }, modifier = Modifier.fillMaxWidth(), minLines = 3)
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    onSave(product.copy(
                        name = name,
                        price = price.toDoubleOrNull() ?: 0.0,
                        category = category,
                        subCategory = subCategory,
                        firstName = firstName,
                        lastName = lastName,
                        dateOfRegistration = dateOfRegistration,
                        description = description,
                        imageUrl = imageUrl,
                        isApproved = true
                    ))
                },
                colors = ButtonDefaults.buttonColors(containerColor = YellowAccent, contentColor = AppBlack)
            ) {
                Text("Save")
            }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Cancel", color = Color.Gray) } }
    )
}

@Composable
fun EditAnnouncementDialog(announcement: Announcement, isNew: Boolean, onDismiss: () -> Unit, onSave: (Announcement) -> Unit) {
    var title by remember { mutableStateOf(announcement.title) }
    var type by remember { mutableStateOf(announcement.type) }
    var date by remember { mutableStateOf(announcement.date) }
    var description by remember { mutableStateOf(announcement.description) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(if (isNew) "Add New Announcement" else "Edit Announcement", fontWeight = FontWeight.Bold) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                OutlinedTextField(value = title, onValueChange = { title = it }, label = { Text("Title") }, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(value = type, onValueChange = { type = it }, label = { Text("Type") }, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(value = date, onValueChange = { date = it }, label = { Text("Date (YYYY-MM-DD)") }, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(value = description, onValueChange = { description = it }, label = { Text("Description") }, modifier = Modifier.fillMaxWidth(), minLines = 3)
            }
        },
        confirmButton = {
            Button(onClick = { onSave(announcement.copy(title = title, type = type, date = date, description = description)) }, colors = ButtonDefaults.buttonColors(containerColor = YellowAccent, contentColor = AppBlack)) {
                Text("Save")
            }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Cancel", color = Color.Gray) } }
    )
}

@Composable
fun EditServiceDialog(service: ServiceCompany, isNew: Boolean, onDismiss: () -> Unit, onSave: (ServiceCompany) -> Unit) {
    var name by remember { mutableStateOf(service.name) }
    var type by remember { mutableStateOf(service.type) }
    var address by remember { mutableStateOf(service.address) }
    var phone by remember { mutableStateOf(service.phone) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(if (isNew) "Add New Partner" else "Edit Partner", fontWeight = FontWeight.Bold) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                OutlinedTextField(value = name, onValueChange = { name = it }, label = { Text("Name") }, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(value = type, onValueChange = { type = it }, label = { Text("Type (Courier/Payment/Insurance)") }, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(value = address, onValueChange = { address = it }, label = { Text("Address") }, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(value = phone, onValueChange = { phone = it }, label = { Text("Phone") }, modifier = Modifier.fillMaxWidth())
            }
        },
        confirmButton = {
            Button(onClick = { onSave(service.copy(name = name, type = type, address = address, phone = phone)) }, colors = ButtonDefaults.buttonColors(containerColor = YellowAccent, contentColor = AppBlack)) {
                Text("Save")
            }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Cancel", color = Color.Gray) } }
    )
}

@Composable
fun AdminPaymentRecordScreen(navController: NavController) {
    val context = LocalContext.current
    val repo = remember { PaymentRepository(context) }
    var payments by remember { mutableStateOf<List<PaymentRecord>>(emptyList()) }
    var searchQuery by remember { mutableStateOf("") }
    val scope = rememberCoroutineScope()
    var editingPayment by remember { mutableStateOf<PaymentRecord?>(null) }
    var isAdding by remember { mutableStateOf(false) }

    fun loadData() {
        scope.launch(Dispatchers.IO) {
            val data = if (searchQuery.isEmpty()) repo.getAllPayments() else repo.searchPayments(searchQuery)
            withContext(Dispatchers.Main) { payments = data }
        }
    }

    LaunchedEffect(searchQuery) { loadData() }

    if (editingPayment != null) {
        EditPaymentDialog(
            payment = editingPayment!!,
            isNew = isAdding,
            onDismiss = { editingPayment = null; isAdding = false },
            onSave = { updated ->
                scope.launch(Dispatchers.IO) {
                    if (updated.id == null || isAdding) repo.addPayment(updated)
                    else repo.updatePayment(updated)
                    loadData()
                    withContext(Dispatchers.Main) { editingPayment = null; isAdding = false }
                }
            }
        )
    }

    ManagementScaffold(
        title = "Payment Records",
        onBack = { navController.popBackStack() },
        onAddClick = {
            isAdding = true
            editingPayment = PaymentRecord(orderId = "ORD", userId = "USER123", amount = 0.0, date = "2026-05-20", method = "Visa", status = "Paid")
        },
        searchQuery = searchQuery,
        onSearchChange = { searchQuery = it }
    ) {
        LazyColumn(verticalArrangement = Arrangement.spacedBy(12.dp), contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp)) {
            items(payments) { item ->
                ManagementItemCard(
                    title = "Order: ${item.orderId}",
                    subtitle = "User: ${item.userId} | ${item.method} | $${item.amount} | ${item.status} | ${item.date}",
                    onDelete = {
                        scope.launch(Dispatchers.IO) {
                            item.id?.let { repo.deletePayment(it) }
                            loadData()
                        }
                    },
                    onEdit = { isAdding = false; editingPayment = item }
                )
            }
        }
    }
}

@Composable
fun EditPaymentDialog(payment: PaymentRecord, isNew: Boolean, onDismiss: () -> Unit, onSave: (PaymentRecord) -> Unit) {
    var orderId by remember { mutableStateOf(payment.orderId) }
    var userId by remember { mutableStateOf(payment.userId) }
    var amount by remember { mutableStateOf(payment.amount.toString()) }
    var method by remember { mutableStateOf(payment.method) }
    var status by remember { mutableStateOf(payment.status) }
    var date by remember { mutableStateOf(payment.date) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(if (isNew) "Add Payment Record" else "Edit Payment Record", fontWeight = FontWeight.Bold) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                OutlinedTextField(value = orderId, onValueChange = { orderId = it }, label = { Text("Order ID") }, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(value = userId, onValueChange = { userId = it }, label = { Text("User ID") }, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(value = amount, onValueChange = { amount = it }, label = { Text("Amount") }, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(value = method, onValueChange = { method = it }, label = { Text("Method (Visa/MasterCard/etc)") }, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(value = status, onValueChange = { status = it }, label = { Text("Status (Paid/Pending/Refunded)") }, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(value = date, onValueChange = { date = it }, label = { Text("Date (YYYY-MM-DD)") }, modifier = Modifier.fillMaxWidth())
            }
        },
        confirmButton = {
            Button(onClick = { 
                onSave(payment.copy(
                    orderId = orderId, 
                    userId = userId,
                    amount = amount.toDoubleOrNull() ?: 0.0, 
                    method = method, 
                    status = status,
                    date = date
                )) 
            }, colors = ButtonDefaults.buttonColors(containerColor = YellowAccent, contentColor = AppBlack)) {
                Text("Save")
            }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Cancel", color = Color.Gray) } }
    )
}

@Composable
fun AdminUserManagementScreen(navController: NavController) {
    val context = LocalContext.current
    val repo = remember { UserRepository(context) }
    var users by remember { mutableStateOf<List<User>>(emptyList()) }
    var searchQuery by remember { mutableStateOf("") }
    val scope = rememberCoroutineScope()
    var editingUser by remember { mutableStateOf<User?>(null) }
    var isAdding by remember { mutableStateOf(false) }

    fun loadData() {
        scope.launch(Dispatchers.IO) {
            val data = if (searchQuery.isEmpty()) {
                repo.getAllUsers().filter { it.role != "user" }
            } else {
                repo.searchUsers(searchQuery).filter { it.role != "user" }
            }
            withContext(Dispatchers.Main) { users = data }
        }
    }

    LaunchedEffect(searchQuery) { loadData() }

    if (editingUser != null) {
        EditUserDialog(
            user = editingUser!!,
            isNew = isAdding,
            onDismiss = { editingUser = null; isAdding = false },
            onSave = { updated ->
                scope.launch(Dispatchers.IO) {
                    if (isAdding) repo.registerUser(updated)
                    else repo.updateUser(updated)
                    loadData()
                    withContext(Dispatchers.Main) { editingUser = null; isAdding = false }
                }
            }
        )
    }

    ManagementScaffold(
        title = "Moderators Oversight", 
        onBack = { navController.popBackStack() },
        onAddClick = {
            isAdding = true
            editingUser = User(username = "", password = "password", firstName = "", lastName = "", gender = "", phone = "", address = "", domain = "Makeup", dateOfRegistration = "2026-05-21", role = "moderator")
        },
        searchQuery = searchQuery,
        onSearchChange = { searchQuery = it }
    ) {
        LazyColumn(verticalArrangement = Arrangement.spacedBy(12.dp), contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp)) {
            items(users) { user ->
                ManagementItemCard(
                    title = "${user.firstName} ${user.lastName} (@${user.username})",
                    subtitle = "Role: ${user.role} | Domain: ${user.domain} | Joined: ${user.dateOfRegistration}",
                    onDelete = {
                        scope.launch(Dispatchers.IO) {
                            user.id?.let { repo.deleteUser(it) }
                            loadData()
                        }
                    },
                    onEdit = { isAdding = false; editingUser = user }
                )
            }
        }
    }
}

@Composable
fun EditUserDialog(user: User, isNew: Boolean, onDismiss: () -> Unit, onSave: (User) -> Unit) {
    var username by remember { mutableStateOf(user.username) }
    var password by remember { mutableStateOf(user.password) }
    var firstName by remember { mutableStateOf(user.firstName) }
    var lastName by remember { mutableStateOf(user.lastName) }
    var role by remember { mutableStateOf(user.role) }
    var domain by remember { mutableStateOf(user.domain) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(if (isNew) "Add Moderator" else "Edit Moderator Profile", fontWeight = FontWeight.Bold) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp), modifier = Modifier.verticalScroll(androidx.compose.foundation.rememberScrollState())) {
                if (isNew) {
                    OutlinedTextField(value = username, onValueChange = { username = it }, label = { Text("Username") }, modifier = Modifier.fillMaxWidth())
                    OutlinedTextField(value = password, onValueChange = { password = it }, label = { Text("Password") }, modifier = Modifier.fillMaxWidth())
                }
                OutlinedTextField(value = firstName, onValueChange = { firstName = it }, label = { Text("First Name") }, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(value = lastName, onValueChange = { lastName = it }, label = { Text("Last Name") }, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(value = role, onValueChange = { role = it }, label = { Text("Role (moderator/admin)") }, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(value = domain, onValueChange = { domain = it }, label = { Text("Domain (e.g., Makeup, Clothing)") }, modifier = Modifier.fillMaxWidth())
            }
        },
        confirmButton = {
            Button(onClick = { onSave(user.copy(username = username, password = password, firstName = firstName, lastName = lastName, role = role, domain = domain)) }, colors = ButtonDefaults.buttonColors(containerColor = YellowAccent, contentColor = AppBlack)) {
                Text("Save")
            }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Cancel", color = Color.Gray) } }
    )
}

