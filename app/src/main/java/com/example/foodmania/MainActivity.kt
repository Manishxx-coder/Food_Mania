@file:OptIn(ExperimentalMaterial3Api::class)

package com.example.foodmania

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.runtime.*
import androidx.navigation.NavController
import androidx.navigation.compose.*
import androidx.compose.material3.*
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.*
import androidx.compose.ui.*
import androidx.compose.ui.unit.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import coil.compose.AsyncImage
import androidx.compose.ui.res.painterResource

class MainActivity : ComponentActivity() {

    data class Food(
        val name: String,
        val price: Int,
        val image: Int,
        val category: String
    )

    // ✅ FIXED (state-based quantity)
    data class CartItem(
        val food: Food,
        var quantity: MutableState<Int>
    )

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        setContent {

            MaterialTheme(
                colorScheme = lightColorScheme(
                    primary = Color(0xFFE53935),
                    secondary = Color(0xFFFFCDD2)
                )
            ) {

                val navController = rememberNavController()
                val cartList = remember { mutableStateListOf<CartItem>() }
                val orderHistory = remember { mutableStateListOf<List<CartItem>>() }

                var userName by remember { mutableStateOf("") }
                var userPhone by remember { mutableStateOf("") }

                Scaffold(
                    bottomBar = {

                        NavigationBar {

                            NavigationBarItem(false, { navController.navigate("home") }, { Text("🏠") }, label = { Text("Home") })
                            NavigationBarItem(false, { navController.navigate("cart") }, { Text("🛒") }, label = { Text("Cart") })
                            NavigationBarItem(false, { navController.navigate("orders") }, { Text("📦") }, label = { Text("Orders") })
                            NavigationBarItem(false, { navController.navigate("profile") }, { Text("👤") }, label = { Text("Profile") })
                        }
                    }
                ) { padding ->

                    NavHost(navController, "login", Modifier.padding(padding)) {

                        composable("login") {
                            LoginScreen { name, phone ->
                                userName = name
                                userPhone = phone
                                navController.navigate("home")
                            }
                        }

                        composable("home") { HomeScreen(navController, cartList) }
                        composable("cart") { CartScreen(cartList, navController) }
                        composable("orders") { OrderHistoryScreen(orderHistory) }
                        composable("profile") { ProfileScreen(userName, userPhone, navController) }
                        composable("payment") { PaymentScreen(navController, cartList, orderHistory) }
                    }
                }
            }
        }
    }
}

/////////////////////////////////////////////////////////////

@Composable
fun LoginScreen(onLogin: (String, String) -> Unit) {

    var name by remember { mutableStateOf("") }
    var phone by remember { mutableStateOf("") }
    var error by remember { mutableStateOf("") }

    Column(Modifier.fillMaxSize().padding(20.dp), horizontalAlignment = Alignment.CenterHorizontally) {

        AsyncImage(
            model = "https://cdn-icons-png.flaticon.com/512/3075/3075977.png",
            contentDescription = "Food Mania Logo",
            modifier = Modifier.size(150.dp)
        )
        Text("Food Mania", fontSize = 30.sp)

        Spacer(Modifier.height(20.dp))

        TextField(name, { name = it }, label = { Text("Name") })

        TextField(
            phone,
            {
                if (it.all { ch -> ch.isDigit() }) phone = it
            },
            label = { Text("Phone Number") }
        )

        if (error.isNotEmpty()) Text(error, color = Color.Red)

        Spacer(Modifier.height(20.dp))

        Button({
            when {
                name.isEmpty() -> error = "Enter name"
                phone.length != 10 -> error = "Enter valid 10 digit number"
                else -> {
                    error = ""
                    onLogin(name, phone)
                }
            }
        }) { Text("Login") }
    }
}

@Composable
fun Asynclmage(x0: String, x1: Nothing?, x2: Modifier) {
    TODO("Not yet implemented")
}

/////////////////////////////////////////////////////////////

@Composable
fun HomeScreen(navController: NavController, cartList: MutableList<MainActivity.CartItem>) {

    var search by remember { mutableStateOf("") }
    var selectedCategory by remember { mutableStateOf("All") }

    val categories = listOf("All", "Fast Food", "Drinks", "Food", "Sweets", "Snacks")

    val foodList = listOf(
        MainActivity.Food("Burger",120,R.drawable.burger,"Fast Food"),
        MainActivity.Food("Pizza",250,R.drawable.pizza,"Fast Food"),
        MainActivity.Food("Cake",300,R.drawable.cake,"Sweets"),
        MainActivity.Food("Coca Cola",50,R.drawable.coco,"Drinks"),
        MainActivity.Food("Fries",100,R.drawable.fries,"Snacks"),
        MainActivity.Food("Sandwich",150,R.drawable.sandwich,"Snacks"),
        MainActivity.Food("Ice Cream",120,R.drawable.ice_cream,"Sweets"),
        MainActivity.Food("Biryani",200,R.drawable.biryani,"Food"),
        MainActivity.Food("Khichadi",170,R.drawable.khichadi,"Food"),
        MainActivity.Food("Lassi",80,R.drawable.lassi,"Drinks")
    )

    val filtered = foodList.filter {
        (selectedCategory == "All" || it.category == selectedCategory) &&
                it.name.contains(search, true)
    }

    Column {

        TopAppBar(
            title = { Text("Food Mania 🍔") },
            actions = {
                Text("👤", Modifier.padding(10.dp).clickable { navController.navigate("profile") })
            }
        )

        LazyRow(Modifier.padding(10.dp)) {
            items(categories) { cat ->
                Text(
                    cat,
                    Modifier.padding(8.dp)
                        .background(if (selectedCategory == cat) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.secondary)
                        .padding(10.dp)
                        .clickable { selectedCategory = cat },
                    color = Color.White
                )
            }
        }

        TextField(search, { search = it }, placeholder = { Text("Search food") }, modifier = Modifier.fillMaxWidth().padding(8.dp))

        LazyColumn {
            items(filtered) { food ->

                Card(Modifier.padding(10.dp).fillMaxWidth()) {

                    Column {

                        Image(
                            painter = painterResource(id = food.image),
                            contentDescription = null,
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(150.dp)
                        )

                        Column(Modifier.padding(10.dp)) {

                            Text(food.name)
                            Text("₹${food.price}")

                            Button({
                                val existing = cartList.find { it.food.name == food.name }

                                if (existing != null) {
                                    existing.quantity.value++
                                } else {
                                    cartList.add(MainActivity.CartItem(food, mutableStateOf(1)))
                                }

                            }) {
                                Text("Add to Cart")
                            }
                        }
                    }
                }
            }
        }
    }
}

/////////////////////////////////////////////////////////////

@Composable
fun CartScreen(cartList: MutableList<MainActivity.CartItem>, navController: NavController) {

    val total = cartList.sumOf { it.food.price * it.quantity.value }

    Column(Modifier.fillMaxSize().background(Color(0xFFF8F8F8))) {

        Text("My Cart 🛒", fontSize = 26.sp, modifier = Modifier.padding(16.dp))

        if (cartList.isEmpty()) {
            Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                Text("Cart is empty 😢")
            }
        } else {

            LazyColumn(Modifier.weight(1f)) {

                items(cartList) { item ->

                    Card(Modifier.padding(10.dp).fillMaxWidth(), elevation = CardDefaults.cardElevation(8.dp)) {

                        Row(Modifier.padding(12.dp), verticalAlignment = Alignment.CenterVertically) {

                            Image(
                                painter = painterResource(id = item.food.image),
                                contentDescription = item.food.name,
                                modifier = Modifier.size(80.dp)
                            )

                            Column(Modifier.weight(1f).padding(10.dp)) {
                                Text(item.food.name, fontSize = 18.sp)
                                Text("₹${item.food.price}")
                            }

                            Row(verticalAlignment = Alignment.CenterVertically) {

                                Button({
                                    if (item.quantity.value > 1) item.quantity.value--
                                    else cartList.remove(item)
                                }) { Text("-") }

                                Text("${item.quantity.value}", Modifier.padding(8.dp))

                                Button({ item.quantity.value++ }) { Text("+") }
                            }
                        }
                    }
                }
            }

            Card(Modifier.fillMaxWidth().padding(10.dp)) {
                Column(Modifier.padding(16.dp)) {
                    Text("Items Total: ₹$total", fontSize = 18.sp)
                }
            }

            Button(
                { navController.navigate("payment") },
                Modifier.fillMaxWidth().padding(10.dp)
            ) {
                Text("Proceed to Payment")
            }
        }
    }
}

/////////////////////////////////////////////////////////////

@Composable
fun OrderHistoryScreen(orderHistory: List<List<MainActivity.CartItem>>) {

    Column {

        Text("My Orders 📦", fontSize = 26.sp, modifier = Modifier.padding(10.dp))

        LazyColumn {

            items(orderHistory) { order ->

                Card(Modifier.padding(10.dp).fillMaxWidth()) {

                    Column(Modifier.padding(10.dp)) {

                        var total = 0

                        order.forEach {
                            total += it.food.price * it.quantity.value
                            Text("${it.food.name} x${it.quantity.value}")
                        }

                        Text("Total: ₹$total")
                    }
                }
            }
        }
    }
}

/////////////////////////////////////////////////////////////

@Composable
fun ProfileScreen(name: String, phone: String, navController: NavController) {

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .background(Color(0xFFF5F5F5))
    ) {

        // 🔥 TOP HEADER
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(MaterialTheme.colorScheme.primary)
                .padding(20.dp)
        ) {

            Row(verticalAlignment = Alignment.CenterVertically) {

                AsyncImage(
                    model = "https://cdn-icons-png.flaticon.com/512/847/847969.png",
                    contentDescription = null,
                    modifier = Modifier.size(80.dp)
                )

                Column(Modifier.padding(start = 16.dp)) {
                    Text(name, color = Color.White, fontSize = 20.sp)
                    Text(phone, color = Color.White)
                }
            }
        }

        Spacer(modifier = Modifier.height(20.dp))

        // 🔥 PROFILE DETAILS CARD
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .padding(10.dp),
            elevation = CardDefaults.cardElevation(6.dp)
        ) {

            Column(Modifier.padding(16.dp)) {

                Text("Account Info", fontSize = 18.sp)

                Spacer(modifier = Modifier.height(10.dp))

                Text("Name: $name")
                Text("Phone: $phone")

                Spacer(modifier = Modifier.height(10.dp))

                Button(
                    onClick = { /* future edit */ },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text("Edit Profile")
                }
            }
        }

        // 🔥 OPTIONS SECTION
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .padding(10.dp),
            elevation = CardDefaults.cardElevation(6.dp)
        ) {

            Column {

                ProfileOption("📦 My Orders") {
                    navController.navigate("orders")
                }

                ProfileOption("⚙️ Settings") { }

                ProfileOption("❓ Help & Support") { }
            }
        }

        Spacer(modifier = Modifier.height(20.dp))

        // 🔥 LOGOUT BUTTON
        Button(
            onClick = {
                navController.navigate("login") {
                    popUpTo("home")
                }
            },
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            colors = ButtonDefaults.buttonColors(containerColor = Color.Red)
        ) {
            Text("Logout", color = Color.White)
        }
    }
}

/////////////////////////////////////////////////////////////

@Composable
fun ProfileOption(title: String, onClick: () -> Unit) {

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onClick() }
            .padding(16.dp)
    ) {

        Text(title, fontSize = 16.sp)
    }
}

/////////////////////////////////////////////////////////////

@Composable
fun PaymentScreen(
    navController: NavController,
    cartList: MutableList<MainActivity.CartItem>,
    orderHistory: MutableList<List<MainActivity.CartItem>>
) {

    Column(Modifier.fillMaxSize(), Arrangement.Center, Alignment.CenterHorizontally) {

        Text("Payment Successful 🎉")

        Button({
            orderHistory.add(
                cartList.map {
                    MainActivity.CartItem(it.food, mutableStateOf(it.quantity.value))
                }
            )
            cartList.clear()
            navController.navigate("orders")
        }) {
            Text("View Orders")
        }
    }
}