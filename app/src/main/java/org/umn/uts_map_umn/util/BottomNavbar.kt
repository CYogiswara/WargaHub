package org.umn.uts_map_umn.util

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.outlined.Description
import androidx.compose.material.icons.outlined.GridView
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

private val ActiveRed = Color(0xFFA32A2A)
private val InactiveGray = Color(0xFF9CA3AF)

enum class BottomNavbar(
    val route: String,
    val title: String,
    val icon: ImageVector
){
    Home("homepage", "home", Icons.Outlined.Home),
    Explore("explore", "explorer", Icons.Outlined.GridView),
    Add("add_laporan","add laporan", Icons.Default.Add),
    Laporan("laporan", "laporan", Icons.Outlined.Description),
    Account("account", "account", Icons.Outlined.Person)
}

@Composable
fun CustomBottomNavigationBar(
    currentRoute: String,
    onNavigate: (String) -> Unit
) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        color = Color.White,
        tonalElevation = 8.dp,
        shadowElevation = 12.dp
    ){
        Row(modifier = Modifier
            .fillMaxWidth()
            .height(72.dp)
            .padding(horizontal = 8.dp),
            horizontalArrangement = Arrangement.SpaceAround,
            verticalAlignment = Alignment.CenterVertically)
        {
            BottomNavbar.entries.forEach {item ->
                val isSelected = currentRoute == item.route

                if(item == BottomNavbar.Add){
                    Box(modifier = Modifier
                        .offset(y = (-8).dp) // Sedikit terangkat ke atas
                        .size(52.dp)
                        .clip(CircleShape)
                        .background(ActiveRed)
                        .clickable { onNavigate(item.route) },
                        contentAlignment = Alignment.Center)
                    {
                        Icon(
                        imageVector = Icons.Default.Add,
                        contentDescription = "Add laporan",
                        tint = Color.White,
                        modifier = Modifier.size(28.dp)
                        )
                    }
                }else{
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center,
                        modifier = Modifier
                            .weight(1f)
                            .clickable { onNavigate(item.route) }
                            .padding(vertical = 4.dp))
                    {
                        Icon(imageVector = item.icon,
                            contentDescription = item.title,
                            tint = if(isSelected)
                            {ActiveRed} else {InactiveGray},
                            modifier = Modifier.size(24.dp)
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = item.title,
                            fontSize = 11.sp,
                            fontWeight = if (isSelected) FontWeight.SemiBold else FontWeight.Normal,
                            color = if (isSelected) ActiveRed else InactiveGray
                        )
                    }
                }
            }
        }
    }
}