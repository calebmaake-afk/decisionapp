package com.example.decisionapp

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            DecisionApp()
        }
    }
}

@Composable
fun DecisionApp() {
    var currentScreen by remember { mutableStateOf("home") }

    var items by remember { mutableStateOf(mutableListOf("T-Shirts and Pants", "Toothbrush", "Shoes", "Passport")) }
    var categories by remember { mutableStateOf(mutableListOf("Clothing", "Toiletries", "Clothing", "Documents")) }
    var quantities by remember { mutableStateOf(mutableListOf("5", "1", "2", "1")) }
    var comments by remember { mutableStateOf(mutableListOf("Comfortable for travel", "Essential for hygiene", "Walking and smart casual", "Don't forget this!")) }

    when (currentScreen) {
        "home" -> HomeScreen(onNavigateToList = { currentScreen = "list" })
        "list" -> PackingListScreen(
            items, categories, quantities, comments,
            onNavigateAdd = { currentScreen = "add" },
            onNavigateBack = { currentScreen = "home" },
            onReset = {
                items = mutableListOf()
                categories = mutableListOf()
                quantities = mutableListOf()
                comments = mutableListOf()
            }
        )
        "add" -> AddItemScreen(
            onCancel = { currentScreen = "list" },
            onAdd = { item, category, quantity, comment ->
                items.add(item)
                categories.add(category)
                quantities.add(quantity)
                comments.add(comment)
                currentScreen = "list"
            }
        )
    }
}

@Composable
fun HomeScreen(onNavigateToList: () -> Unit) {
    Surface(modifier = Modifier.fillMaxSize(), color = MaterialTheme.colorScheme.background) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(16.dp)
                .border(width = 22.dp, color = Color.Black, shape = RoundedCornerShape(16.dp)),
            contentAlignment = Alignment.Center
        ) {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center,
                modifier = Modifier.padding(16.dp)
            ) {
                Text("✈️ Welcome to Travel Packing Manager", fontSize = 24.sp, fontWeight = FontWeight.Bold)
                Spacer(modifier = Modifier.height(12.dp))
                Text("Plan, organize, and manage your travel packing list easily.")
                Spacer(modifier = Modifier.height(30.dp))
                Button(onClick = onNavigateToList) {
                    Text("Start Packing")
                }
            }
        }
    }
}

@Composable
fun PackingListScreen(
    items: List<String>,
    categories: List<String>,
    quantities: List<String>,
    comments: List<String>,
    onNavigateAdd: () -> Unit,
    onNavigateBack: () -> Unit,
    onReset: () -> Unit
) {
    val totalItems = minOf(items.size, categories.size, quantities.size, comments.size)
    var showDialog by remember { mutableStateOf(false) }

    Surface(modifier = Modifier.fillMaxSize(), color = MaterialTheme.colorScheme.background) {
        Column(modifier = Modifier.fillMaxSize().padding(16.dp)) {
            Text("🧳 My Packing List", fontSize = 22.sp, fontWeight = FontWeight.Bold)
            Text("Example:", fontSize = 5.sp, fontWeight = FontWeight.SemiBold)
            Spacer(modifier = Modifier.height(10.dp))

            if (totalItems == 0) {
                Text("No items added yet. Tap 'Add Item' to start.")
            } else {
                LazyColumn {
                    itemsIndexed((0 until totalItems).toList()) { index, _ ->
                        Card(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(6.dp)
                                .border(1.dp, Color.Gray, RoundedCornerShape(8.dp)),
                            elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
                        ) {
                            Column(modifier = Modifier.padding(12.dp)) {
                                Text("Item: ${items[index]}", fontWeight = FontWeight.Bold)
                                Text("Category: ${categories[index]}")
                                Text("Quantity: ${quantities[index]}")
                                Text("Comments: ${comments[index]}")
                            }
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))
            Row(
                horizontalArrangement = Arrangement.SpaceEvenly,
                modifier = Modifier.fillMaxWidth()
            ) {
                Button(onClick = onNavigateAdd) { Text("Add Item") }

                Button(
                    onClick = { showDialog = true },
                    colors = ButtonDefaults.buttonColors(MaterialTheme.colorScheme.error)
                ) {
                    Text("Reset List")
                }
            }

            Spacer(modifier = Modifier.height(20.dp))
            Button(onClick = onNavigateBack, modifier = Modifier.align(Alignment.CenterHorizontally)) {
                Text("Back to Home")
            }

            if (showDialog) {
                AlertDialog(
                    onDismissRequest = { showDialog = false },
                    confirmButton = {
                        TextButton(onClick = {
                            onReset()
                            showDialog = false
                        }) {
                            Text("Yes, Reset", color = MaterialTheme.colorScheme.error)
                        }
                    },
                    dismissButton = {
                        TextButton(onClick = { showDialog = false }) {
                            Text("Cancel")
                        }
                    },
                    title = { Text("Confirm Reset") },
                    text = { Text("Are you sure you want to clear the entire packing list? This action cannot be undone.") }
                )
            }
        }
    }
}

@Composable
fun AddItemScreen(
    onCancel: () -> Unit,
    onAdd: (String, String, String, String) -> Unit
) {
    var item by remember { mutableStateOf("") }
    var category by remember { mutableStateOf("") }
    var quantity by remember { mutableStateOf("") }
    var comment by remember { mutableStateOf("") }

    Surface(modifier = Modifier.fillMaxSize(), color = MaterialTheme.colorScheme.background) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(16.dp)
                .border(2.dp, Color.Gray, RoundedCornerShape(12.dp)),
            contentAlignment = Alignment.TopCenter
        ) {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier = Modifier.padding(16.dp)
            ) {
                Text("➕ Add New Packing Item", fontSize = 22.sp, fontWeight = FontWeight.Bold)
                Spacer(modifier = Modifier.height(10.dp))

                OutlinedTextField(value = item, onValueChange = { item = it }, label = { Text("Item Name") })
                OutlinedTextField(value = category, onValueChange = { category = it }, label = { Text("Category") })
                OutlinedTextField(value = quantity, onValueChange = { quantity = it }, label = { Text("Quantity") })
                OutlinedTextField(value = comment, onValueChange = { comment = it }, label = { Text("Comment") })

                Spacer(modifier = Modifier.height(20.dp))
                Row(
                    horizontalArrangement = Arrangement.SpaceEvenly,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Button(onClick = {
                        item = ""
                        category = ""
                        quantity = ""
                        comment = ""
                    }) {
                        Text("Clear")
                    }

                    Button(onClick = {
                        if (item.isNotBlank() && category.isNotBlank() && quantity.isNotBlank()) {
                            onAdd(item, category, quantity, comment)
                        }
                    }) {
                        Text("Add Item")
                    }
                }

                Spacer(modifier = Modifier.height(20.dp))
                Button(onClick = onCancel) {
                    Text("Back to List")
                }
            }
        }
    }
}
