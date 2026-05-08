package com.muthoka.chamaconnect.ui.theme.screens.home

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccountCircle
import androidx.compose.material.icons.filled.Add
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavHostController
import androidx.navigation.compose.rememberNavController
import com.muthoka.chamaconnect.R
import com.muthoka.chamaconnect.navigation.ROUTE_CREATECHAMA
import com.muthoka.chamaconnect.navigation.ROUTE_LOGIN

@Composable
fun HomeScreen(navController: NavHostController) {
    // Professional Gradient Palette
    val gradient = Brush.verticalGradient(
        colors = listOf(Color(0xFFF8F0FF), Color(0xFFFFFFFF))
    )
    val primaryPurple = Color(0xFF6A1B9A)
    val secondaryPurple = Color(0xFFE1BEE7)
    val darkPurpleText = Color(0xFF4A148C)

    Scaffold(
        modifier = Modifier.fillMaxSize()
    ) { paddingValues ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(gradient)
                .padding(paddingValues)
        ) {
            // Subtle Background Image
            Image(
                painter = painterResource(id = R.drawable.picture03),
                contentDescription = null,
                modifier = Modifier.fillMaxSize(),
                contentScale = ContentScale.Crop,
                alpha = 0.15f 
            )

            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .verticalScroll(rememberScrollState())
                    .padding(24.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Spacer(modifier = Modifier.height(40.dp))

                // App Branding
                Text(
                    text = "ChamaConnect",
                    fontSize = 36.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = primaryPurple,
                    letterSpacing = 1.sp
                )

                Spacer(modifier = Modifier.height(12.dp))

                // Professional Description
                Text(
                    text = "Streamlining group finances and member rotations with transparency and ease.",
                    fontSize = 17.sp,
                    color = Color.DarkGray,
                    textAlign = TextAlign.Center,
                    lineHeight = 26.sp,
                    modifier = Modifier.padding(horizontal = 16.dp)
                )

                Spacer(modifier = Modifier.height(48.dp))

                // Action Card: Register New Chama
                HomeActionCard(
                    title = "Register New Chama",
                    subtitle = "Start a new financial group and manage rotations effortlessly.",
                    icon = Icons.Default.Add,
                    containerColor = secondaryPurple.copy(alpha = 0.4f),
                    contentColor = primaryPurple,
                    titleColor = darkPurpleText,
                    onClick = { navController.navigate(ROUTE_CREATECHAMA) }
                )

                Spacer(modifier = Modifier.height(24.dp))

                // Action Card: Already have an account?
                HomeActionCard(
                    title = "My Dashboard",
                    subtitle = "Sign in to access your existing group and track progress.",
                    icon = Icons.Default.AccountCircle,
                    containerColor = secondaryPurple.copy(alpha = 0.4f),
                    contentColor = primaryPurple,
                    titleColor = darkPurpleText,
                    onClick = { navController.navigate(ROUTE_LOGIN) }
                )

                Spacer(modifier = Modifier.weight(1f))
                Spacer(modifier = Modifier.height(40.dp))

                Text(
                    text = "Secure • Transparent • Community",
                    fontSize = 14.sp,
                    color = Color(0xFF9C27B0),
                    fontWeight = FontWeight.SemiBold,
                    letterSpacing = 1.2.sp
                )
            }
        }
    }
}

@Composable
fun HomeActionCard(
    title: String,
    subtitle: String,
    icon: ImageVector,
    containerColor: Color,
    contentColor: Color,
    titleColor: Color,
    onClick: () -> Unit
) {
    Card(
        onClick = onClick,
        modifier = Modifier
            .fillMaxWidth()
            .height(140.dp),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = containerColor),
        elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxSize()
                .padding(24.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Surface(
                shape = RoundedCornerShape(16.dp),
                color = contentColor.copy(alpha = 0.12f),
                modifier = Modifier.size(64.dp)
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = contentColor,
                    modifier = Modifier.padding(16.dp)
                )
            }

            Spacer(modifier = Modifier.width(20.dp))

            Column {
                Text(
                    text = title,
                    fontSize = 20.sp,
                    fontWeight = FontWeight.Bold,
                    color = titleColor
                )
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = subtitle,
                    fontSize = 15.sp,
                    color = Color.DarkGray.copy(alpha = 0.8f),
                    lineHeight = 20.sp
                )
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun HomeScreenPreview() {
    HomeScreen(rememberNavController())
}
