package com.example.fakestoreapp.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil3.compose.AsyncImage
import com.example.fakestoreapp.models.Product
import com.example.fakestoreapp.models.Rating
import com.example.fakestoreapp.services.ProductsService
import com.example.fakestoreapp.ui.theme.FakeStoreAppTheme
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.async
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory

private val Orange = Color(0xFFE65100)
private val LightGray = Color(0xFFF5F5F5)
private val ChipGray = Color(0xFFEEEEEE)
private val TextDark = Color(0xFF212121)
private val TextMedium = Color(0xFF616161)
private val TextLight = Color(0xFF9E9E9E)
private val StarEmpty = Color(0xFFBDBDBD)
private val DividerColor = Color(0xFFEEEEEE)

@Composable
fun ProductDetailScreen(id: Int) {
    val BASE_URL = "https://fakestoreapi.com/"
    var product by remember { mutableStateOf<Product?>(null) }
    var isLoading by remember { mutableStateOf(true) }

    // de esto directamente no me acuerdo, claude se encargó de que al menos compilara
    LaunchedEffect(key1 = true) {
        try {
            val retrofit = Retrofit.Builder()
                .baseUrl(BASE_URL)
                .addConverterFactory(GsonConverterFactory.create())
                .build()
            val result = async(Dispatchers.IO) {
                val productService = retrofit.create(ProductsService::class.java)
                productService.getProductById(id)
            }
            product = result.await()
        } catch (e: Exception) {
            // ignored
        } finally {
            isLoading = false
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.White)
    ) {
        // cosa mientras carga y la pantalla por si no hay producto
        when {
            isLoading -> {
                CircularProgressIndicator(
                    modifier = Modifier.align(Alignment.Center),
                    color = Orange
                )
            }
            product == null -> {
                Text(
                    text = "Producto no encontrado",
                    modifier = Modifier.align(Alignment.Center),
                    color = TextLight,
                    fontSize = 16.sp
                )
            }
            else -> {
                ProductDetailContent(product = product!!)
            }
        }
    }
}

// Al menos de esta parte si me acuerdo
@Composable
private fun ProductDetailContent(product: Product) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
    ) {
        // Image section
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(300.dp)
                .background(LightGray),
            contentAlignment = Alignment.Center
        ) {
            AsyncImage(
                model = product.image,
                contentDescription = product.title,
                modifier = Modifier
                    .fillMaxHeight()
                    .padding(40.dp),
                contentScale = ContentScale.Fit
            )
        }

        // Content section
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 24.dp, vertical = 20.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            // Category
            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(20.dp))
                    .background(ChipGray)
                    .padding(horizontal = 14.dp, vertical = 5.dp)
            ) {
                Text(
                    text = product.category.replaceFirstChar { it.uppercase() },
                    fontSize = 12.sp,
                    color = TextMedium,
                    fontWeight = FontWeight.Medium
                )
            }

            // Title
            Text(
                text = product.title,
                fontSize = 19.sp,
                fontWeight = FontWeight.Bold,
                color = TextDark,
                lineHeight = 26.sp
            )

            // Price
            Text(
                text = "$" + "%.2f".format(product.price),
                fontSize = 30.sp,
                fontWeight = FontWeight.ExtraBold,
                color = Orange
            )

            // Rating row
            Row(
                verticalAlignment = Alignment.CenterVertically
            ) {
                StarRow(rate = product.rating.rate)
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = product.rating.rate.toString(),
                    fontSize = 14.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = TextDark
                )
                Spacer(modifier = Modifier.width(4.dp))
                Text(
                    text = "(${product.rating.count} reseñas)",
                    fontSize = 13.sp,
                    color = TextLight
                )
            }

            HorizontalDivider(color = DividerColor, thickness = 1.dp)

            // Description label
            Text(
                text = "Descripción",
                fontSize = 15.sp,
                fontWeight = FontWeight.SemiBold,
                color = TextDark
            )

            // Description body
            Text(
                text = product.description,
                fontSize = 14.sp,
                color = TextMedium,
                lineHeight = 22.sp
            )

            Spacer(modifier = Modifier.height(8.dp))
        }
    }
}

// función adicional generada por claude para que pueda hacer lo de las estrellitas, lo usa rating
@Composable
private fun StarRow(rate: Double) {
    Row {
        repeat(5) { index ->
            val filled = index < rate.toInt()
            val half = !filled && index < (rate + 0.5).toInt()
            Text(
                text = if (filled || half) "★" else "☆",
                fontSize = 18.sp,
                color = if (filled || half) Orange else StarEmpty
            )
        }
    }
}

// pues me recomendó usar un preview pero en realidad es medio inútil
@Preview(showSystemUi = true, showBackground = true)
@Composable
fun ProductDetailScreenPreview() {
    FakeStoreAppTheme {
        ProductDetailContent(
            product = Product(
                id = 1,
                title = "Fjallraven - Foldsack No. 1 Backpack, Fits 15 Laptops",
                price = 109.95,
                description = "Your perfect pack for everyday use and walks in the forest. Stash your laptop (up to 15 inches) in the padded sleeve, your everyday",
                category = "men's clothing",
                image = "https://fakestoreapi.com/img/81fAn1m2gL._AC_UY879_.jpg",
                rating = Rating(rate = 3.9, count = 120)
            )
        )
    }
}
