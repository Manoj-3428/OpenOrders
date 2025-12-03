package com.example.openorders.presentation.screen

import androidx.compose.animation.*
import androidx.compose.animation.core.*
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.List
import androidx.compose.material.icons.filled.ShoppingCart
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.openorders.R
import com.example.openorders.data.model.ProductDetails
import com.example.openorders.ui.theme.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ProductDetailsFormScreen(
    initialProduct: ProductDetails,
    onSubmit: (ProductDetails) -> Unit,
    onBack: () -> Unit
) {
    var productName by remember { mutableStateOf(initialProduct.productName) }
    var brand by remember { mutableStateOf(initialProduct.brand) }
    var model by remember { mutableStateOf(initialProduct.model) }
    var category by remember { mutableStateOf(initialProduct.category) }
    var color by remember { mutableStateOf(initialProduct.color) }
    var keySpecs by remember { mutableStateOf(initialProduct.keySpecifications) }
    var priceRange by remember { mutableStateOf(initialProduct.priceRange) }
    var additionalNotes by remember { mutableStateOf(initialProduct.additionalNotes) }
    
    // Update states when initialProduct changes
    LaunchedEffect(initialProduct) {
        productName = initialProduct.productName
        brand = initialProduct.brand
        model = initialProduct.model
        category = initialProduct.category
        color = initialProduct.color
        keySpecs = initialProduct.keySpecifications
        priceRange = initialProduct.priceRange
        additionalNotes = initialProduct.additionalNotes
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Product Details", fontWeight = FontWeight.Bold) },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.Default.ArrowBack, "Back", tint = TextOnBlue)
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = Blue60,
                    titleContentColor = TextOnBlue
                )
            )
        }
    ) { paddingValues ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(BackgroundBlue)
                .padding(paddingValues)
        ) {
            // Form Content
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .verticalScroll(rememberScrollState())
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                // Product Information Section
                SectionHeader("Product Information", Icons.Default.ShoppingCart)
                
                AnimatedTextField(
                    value = productName,
                    onValueChange = { productName = it },
                    label = "Product Name",
                    icon = painterResource(R.drawable.ic_shopping_bag),
                    modifier = Modifier.fillMaxWidth()
                )
                
                AnimatedTextField(
                    value = brand,
                    onValueChange = { brand = it },
                    label = "Brand",
                    icon = Icons.Default.Star,
                    modifier = Modifier.fillMaxWidth()
                )
                
                AnimatedTextField(
                    value = model,
                    onValueChange = { model = it },
                    label = "Model/Variant",
                    icon = Icons.Default.Info,
                    modifier = Modifier.fillMaxWidth()
                )
                
                AnimatedTextField(
                    value = category,
                    onValueChange = { category = it },
                    label = "Category",
                    icon = painterResource(R.drawable.ic_category),
                    modifier = Modifier.fillMaxWidth()
                )
                
                // Color Field - moved below category
                AnimatedTextField(
                    value = color,
                    onValueChange = { color = it },
                    label = "Available Colors (comma separated)",
                    icon = painterResource(R.drawable.ic_palette),
                    modifier = Modifier.fillMaxWidth()
                )
                
                AnimatedTextField(
                    value = keySpecs,
                    onValueChange = { keySpecs = it },
                    label = "Key Specifications (RAM, Storage, Camera, etc.)",
                    icon = Icons.Default.List,
                    maxLines = 6,
                    modifier = Modifier.fillMaxWidth()
                )
                
                AnimatedTextField(
                    value = priceRange,
                    onValueChange = { priceRange = it },
                    label = "Expected Price Range (₹)",
                    icon = painterResource(R.drawable.ic_attach_money),
                    modifier = Modifier.fillMaxWidth()
                )
                
                // Additional Notes
                Spacer(modifier = Modifier.height(16.dp))
                SectionHeader("Additional Information", painterResource(R.drawable.ic_note))
                
                AnimatedTextField(
                    value = additionalNotes,
                    onValueChange = { additionalNotes = it },
                    label = "Additional Notes (Optional)",
                    icon = painterResource(R.drawable.ic_edit),
                    maxLines = 4,
                    modifier = Modifier.fillMaxWidth()
                )
                
                Spacer(modifier = Modifier.height(80.dp)) // Space for button
            }
            
            // Submit Button (Fixed at bottom)
            Button(
                onClick = {
                    val finalProduct = initialProduct.copy(
                        productName = productName,
                        brand = brand,
                        model = model,
                        category = category,
                        color = color,
                        keySpecifications = keySpecs,
                        priceRange = priceRange,
                        state = "",
                        district = "",
                        village = "",
                        additionalNotes = additionalNotes
                    )
                    onSubmit(finalProduct)
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp)
                    .height(56.dp)
                    .align(Alignment.BottomCenter),
                enabled = productName.isNotBlank(),
                colors = ButtonDefaults.buttonColors(
                    containerColor = Blue60,
                    contentColor = TextOnBlue
                ),
                shape = RoundedCornerShape(16.dp)
            ) {
                Icon(
                    painter = painterResource(R.drawable.ic_send),
                    contentDescription = "Submit",
                    modifier = Modifier.padding(end = 8.dp)
                )
                Text(
                    "Send RFQ to Sellers",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )
            }
        }
    }
}

@Composable
fun SectionHeader(title: String, icon: Any) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier.padding(vertical = 8.dp)
    ) {
        when (icon) {
            is androidx.compose.ui.graphics.painter.Painter -> {
                Icon(
                    painter = icon,
                    contentDescription = null,
                    tint = Blue60,
                    modifier = Modifier.size(24.dp)
                )
            }
            is androidx.compose.ui.graphics.vector.ImageVector -> {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = Blue60,
                    modifier = Modifier.size(24.dp)
                )
            }
        }
        Spacer(modifier = Modifier.width(8.dp))
        Text(
            text = title,
            style = MaterialTheme.typography.titleLarge,
            fontWeight = FontWeight.Bold,
            color = Blue60
        )
    }
}

@Composable
fun AnimatedTextField(
    value: String,
    onValueChange: (String) -> Unit,
    label: String,
    icon: Any, // Accept both Painter and ImageVector
    modifier: Modifier = Modifier,
    maxLines: Int = 1,
    enabled: Boolean = true
) {
    var isFocused by remember { mutableStateOf(false) }
    
    OutlinedTextField(
        value = value,
        onValueChange = onValueChange,
        label = { Text(label) },
        leadingIcon = {
            when (icon) {
                is androidx.compose.ui.graphics.painter.Painter -> {
                    Icon(painter = icon, contentDescription = label, tint = if (isFocused) Blue60 else Blue40)
                }
                is androidx.compose.ui.graphics.vector.ImageVector -> {
                    Icon(imageVector = icon, contentDescription = label, tint = if (isFocused) Blue60 else Blue40)
                }
            }
        },
        modifier = modifier
            .heightIn(min = if (maxLines > 1) 80.dp else 56.dp)
            .onFocusChanged { focusState ->
                isFocused = focusState.isFocused
            },
        maxLines = maxLines,
        enabled = enabled,
        colors = OutlinedTextFieldDefaults.colors(
            focusedBorderColor = Blue60,
            unfocusedBorderColor = Blue40.copy(alpha = 0.5f),
            focusedLabelColor = Blue60,
            unfocusedLabelColor = Color.Black,
            focusedTextColor = Color.Black,
            unfocusedTextColor = Color.Black,
            cursorColor = Blue60
        ),
        shape = RoundedCornerShape(12.dp),
        textStyle = MaterialTheme.typography.bodyLarge
    )
}