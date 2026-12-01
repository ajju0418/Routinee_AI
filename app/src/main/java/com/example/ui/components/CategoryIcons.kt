package com.example.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Bolt
import androidx.compose.material.icons.outlined.Checkroom
import androidx.compose.material.icons.outlined.DirectionsBus
import androidx.compose.material.icons.outlined.DirectionsCar
import androidx.compose.material.icons.outlined.FamilyRestroom
import androidx.compose.material.icons.outlined.Flight
import androidx.compose.material.icons.outlined.GridView
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.MedicalServices
import androidx.compose.material.icons.outlined.MoreHoriz
import androidx.compose.material.icons.outlined.Movie
import androidx.compose.material.icons.outlined.Restaurant
import androidx.compose.material.icons.outlined.School
import androidx.compose.material.icons.outlined.ShoppingBag
import androidx.compose.material.icons.outlined.ShoppingCart
import androidx.compose.material.icons.outlined.Subscriptions
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.theme.CatBillsBg
import com.example.ui.theme.CatBillsIcon
import com.example.ui.theme.CatEntertainmentBg
import com.example.ui.theme.CatEntertainmentIcon
import com.example.ui.theme.CatFoodBg
import com.example.ui.theme.CatFoodIcon
import com.example.ui.theme.CatFuelBg
import com.example.ui.theme.CatFuelIcon
import com.example.ui.theme.CatGroceriesBg
import com.example.ui.theme.CatGroceriesIcon
import com.example.ui.theme.CatHealthcareBg
import com.example.ui.theme.CatHealthcareIcon
import com.example.ui.theme.CatMoreBg
import com.example.ui.theme.CatMoreIcon
import com.example.ui.theme.CatRentBg
import com.example.ui.theme.CatRentIcon
import com.example.ui.theme.CatShoppingBg
import com.example.ui.theme.CatShoppingIcon
import com.example.ui.theme.CatTransportBg
import com.example.ui.theme.CatTransportIcon
import com.example.ui.theme.CatTravelBg
import com.example.ui.theme.CatTravelIcon
import com.example.ui.theme.RoutineeTeal
import com.example.ui.theme.RoutineeTealSoft

data class CategoryVisualStyle(
    val icon: ImageVector?,
    val bgColor: Color,
    val iconColor: Color
)

object CategoryVisuals {
    fun styleFor(name: String, fallbackTintHex: Long? = null): CategoryVisualStyle {
        return when (name.trim().lowercase()) {
            "food" -> CategoryVisualStyle(Icons.Outlined.Restaurant, CatFoodBg, CatFoodIcon)
            "groceries" -> CategoryVisualStyle(Icons.Outlined.ShoppingCart, CatGroceriesBg, CatGroceriesIcon)
            "shopping" -> CategoryVisualStyle(Icons.Outlined.ShoppingBag, CatShoppingBg, CatShoppingIcon)
            "transport" -> CategoryVisualStyle(Icons.Outlined.DirectionsBus, CatTransportBg, CatTransportIcon)
            "bills" -> CategoryVisualStyle(Icons.Outlined.Bolt, CatBillsBg, CatBillsIcon)
            "entertainment" -> CategoryVisualStyle(Icons.Outlined.Movie, CatEntertainmentBg, CatEntertainmentIcon)
            "healthcare" -> CategoryVisualStyle(Icons.Outlined.MedicalServices, CatHealthcareBg, CatHealthcareIcon)
            "fuel" -> CategoryVisualStyle(Icons.Outlined.DirectionsCar, CatFuelBg, CatFuelIcon)
            "travel" -> CategoryVisualStyle(Icons.Outlined.Flight, CatTravelBg, CatTravelIcon)
            "rent" -> CategoryVisualStyle(Icons.Outlined.Home, CatRentBg, CatRentIcon)
            "clothing" -> CategoryVisualStyle(Icons.Outlined.Checkroom, Color(0xFFFCEBF3), Color(0xFFDB2777))
            "education" -> CategoryVisualStyle(Icons.Outlined.School, Color(0xFFE6F6FA), Color(0xFF0284C7))
            "subscriptions" -> CategoryVisualStyle(Icons.Outlined.Subscriptions, Color(0xFFF1F3F5), Color(0xFF475569))
            "family" -> CategoryVisualStyle(Icons.Outlined.FamilyRestroom, Color(0xFFFEF3E6), Color(0xFFD97706))
            "others" -> CategoryVisualStyle(Icons.Outlined.MoreHoriz, CatMoreBg, CatMoreIcon)
            "more" -> CategoryVisualStyle(Icons.Outlined.GridView, CatMoreBg, CatMoreIcon)
            else -> CategoryVisualStyle(
                icon = null,
                bgColor = fallbackTintHex?.let { Color(it) } ?: RoutineeTealSoft,
                iconColor = RoutineeTeal
            )
        }
    }
}

@Composable
fun CategoryIconBadge(
    categoryName: String,
    fallbackEmoji: String,
    size: Dp = 36.dp,
    iconSize: Dp = 18.dp,
    cornerRadius: Dp = 10.dp,
    selected: Boolean = false,
    tintBgOverride: Color? = null
) {
    val style = CategoryVisuals.styleFor(categoryName)
    val boxColor = when {
        selected -> Color.White.copy(alpha = 0.22f)
        tintBgOverride != null -> tintBgOverride
        else -> style.bgColor
    }
    Box(
        modifier = Modifier
            .size(size)
            .clip(RoundedCornerShape(cornerRadius))
            .background(boxColor),
        contentAlignment = Alignment.Center
    ) {
        if (style.icon != null) {
            Icon(
                imageVector = style.icon,
                contentDescription = null,
                tint = if (selected) Color.White else style.iconColor,
                modifier = Modifier.size(iconSize)
            )
        } else {
            Text(text = fallbackEmoji, fontSize = (iconSize.value).sp)
        }
    }
}
