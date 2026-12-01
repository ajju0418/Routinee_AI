package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.AccountBalance
import androidx.compose.material.icons.outlined.AccountBalanceWallet
import androidx.compose.material.icons.outlined.Add
import androidx.compose.material.icons.outlined.BarChart
import androidx.compose.material.icons.outlined.CheckCircle
import androidx.compose.material.icons.outlined.Close
import androidx.compose.material.icons.outlined.Favorite
import androidx.compose.material.icons.outlined.Flag
import androidx.compose.material.icons.outlined.History
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.Payments
import androidx.compose.material.icons.outlined.PieChartOutline
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material.icons.outlined.SwapHoriz
import androidx.compose.material.icons.outlined.VerifiedUser
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.PieChart
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.preferences.UserProfileSettings
import com.example.ui.RoutineeDestination
import com.example.ui.theme.AnalyticsBorder
import com.example.ui.theme.AnalyticsSurface
import com.example.ui.theme.RoutineeCardBorder
import com.example.ui.theme.RoutineeCardWhite
import com.example.ui.theme.RoutineeDivider
import com.example.ui.theme.RoutineeDrawerBg
import com.example.ui.theme.RoutineeInkMuted
import com.example.ui.theme.RoutineeInkPrimary
import com.example.ui.theme.RoutineeInkSecondary
import com.example.ui.theme.RoutineeOrangeEnd
import com.example.ui.theme.RoutineeOrangeStart
import com.example.ui.theme.RoutineeTeal
import com.example.ui.theme.RoutineeTealSoft

@Composable
fun RoutineeFloatingBottomBar(
    currentDestination: RoutineeDestination,
    onSelectDestination: (RoutineeDestination) -> Unit,
    onAddExpenseClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val isDark = currentDestination == RoutineeDestination.ANALYTICS
    val barBg = if (isDark) AnalyticsSurface else RoutineeCardWhite
    val barBorder = if (isDark) AnalyticsBorder else RoutineeCardBorder

    Box(
        modifier = modifier
            .fillMaxWidth()
            .navigationBarsPadding()
            .padding(horizontal = 16.dp, vertical = 10.dp),
        contentAlignment = Alignment.BottomCenter
    ) {
        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .height(68.dp)
                .shadow(
                    elevation = if (isDark) 12.dp else 8.dp,
                    shape = RoundedCornerShape(30.dp),
                    ambientColor = Color.Black.copy(alpha = 0.06f),
                    spotColor = Color.Black.copy(alpha = 0.10f)
                ),
            shape = RoundedCornerShape(30.dp),
            color = barBg,
            border = BorderStroke(1.dp, barBorder)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 10.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                BottomNavSlot(
                    label = stringResource(R.string.nav_home),
                    icon = if (currentDestination == RoutineeDestination.HOME) Icons.Rounded.Home else Icons.Outlined.Home,
                    selected = currentDestination == RoutineeDestination.HOME,
                    activeColor = RoutineeTeal,
                    activePillBg = RoutineeTealSoft,
                    isDark = isDark,
                    tag = "nav_tab_home",
                    onClick = { onSelectDestination(RoutineeDestination.HOME) },
                    modifier = Modifier.weight(1f)
                )
                BottomNavSlot(
                    label = stringResource(R.string.nav_budget),
                    icon = if (currentDestination == RoutineeDestination.BUDGET) Icons.Rounded.PieChart else Icons.Outlined.PieChartOutline,
                    selected = currentDestination == RoutineeDestination.BUDGET,
                    activeColor = RoutineeTeal,
                    activePillBg = RoutineeTealSoft,
                    isDark = isDark,
                    tag = "nav_tab_budget",
                    onClick = { onSelectDestination(RoutineeDestination.BUDGET) },
                    modifier = Modifier.weight(1f)
                )
                Spacer(modifier = Modifier.width(66.dp))
                BottomNavSlot(
                    label = stringResource(R.string.nav_history),
                    icon = Icons.Outlined.History,
                    selected = currentDestination == RoutineeDestination.HISTORY,
                    activeColor = RoutineeTeal,
                    activePillBg = RoutineeTealSoft,
                    isDark = isDark,
                    tag = "nav_tab_history",
                    onClick = { onSelectDestination(RoutineeDestination.HISTORY) },
                    modifier = Modifier.weight(1f)
                )
                BottomNavSlot(
                    label = stringResource(R.string.nav_tasks),
                    icon = if (currentDestination == RoutineeDestination.TASKS || currentDestination == RoutineeDestination.GOALS) Icons.Rounded.CheckCircle else Icons.Outlined.CheckCircle,
                    selected = currentDestination == RoutineeDestination.TASKS || currentDestination == RoutineeDestination.GOALS,
                    activeColor = RoutineeTeal,
                    activePillBg = RoutineeTealSoft,
                    isDark = isDark,
                    tag = "nav_tab_tasks",
                    onClick = { onSelectDestination(RoutineeDestination.TASKS) },
                    modifier = Modifier.weight(1f)
                )
            }
        }

        // Protruding Orange Gradient Center FAB with crisp white ring halo (matches screenshots)
        Box(
            modifier = Modifier
                .align(Alignment.TopCenter)
                .offset(y = (-12).dp)
                .size(62.dp)
                .clip(CircleShape)
                .background(if (isDark) AnalyticsSurface else Color.White)
                .padding(4.dp),
            contentAlignment = Alignment.Center
        ) {
            Box(
                modifier = Modifier
                    .size(54.dp)
                    .shadow(
                        elevation = 8.dp,
                        shape = CircleShape,
                        ambientColor = RoutineeOrangeEnd.copy(alpha = 0.4f),
                        spotColor = RoutineeOrangeEnd.copy(alpha = 0.5f)
                    )
                    .clip(CircleShape)
                    .background(
                        Brush.linearGradient(listOf(RoutineeOrangeStart, RoutineeOrangeEnd))
                    )
                    .clickable(onClick = onAddExpenseClick)
                    .testTag("fab_add_expense"),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Outlined.Add,
                    contentDescription = stringResource(R.string.cd_add_expense),
                    tint = Color.White,
                    modifier = Modifier.size(28.dp)
                )
            }
        }
    }
}

@Composable
private fun BottomNavSlot(
    label: String,
    icon: ImageVector,
    selected: Boolean,
    activeColor: Color,
    activePillBg: Color,
    isDark: Boolean,
    tag: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val inactiveColor = if (isDark) Color(0xFF94A3B8) else RoutineeInkMuted
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(14.dp))
            .clickable(onClick = onClick)
            .padding(vertical = 5.dp)
            .testTag(tag),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Box(
            modifier = Modifier
                .clip(RoundedCornerShape(10.dp))
                .background(if (selected) activePillBg.copy(alpha = if (isDark) 0.18f else 1f) else Color.Transparent)
                .padding(horizontal = 12.dp, vertical = 4.dp),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = icon,
                contentDescription = label,
                tint = if (selected) activeColor else inactiveColor,
                modifier = Modifier.size(22.dp)
            )
        }
        Spacer(modifier = Modifier.height(2.dp))
        Text(
            text = label,
            style = MaterialTheme.typography.bodySmall.copy(
                fontSize = 11.sp,
                fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium
            ),
            color = if (selected) activeColor else inactiveColor,
            maxLines = 1
        )
    }
}

@Composable
fun RoutineeDrawerContent(
    settings: UserProfileSettings,
    currentDestination: RoutineeDestination,
    onSelect: (RoutineeDestination) -> Unit,
    onClose: () -> Unit
) {
    val navItems = listOf(
        Triple(RoutineeDestination.HOME, stringResource(R.string.nav_home), Icons.Outlined.Home),
        Triple(RoutineeDestination.HISTORY, stringResource(R.string.nav_history), Icons.Outlined.History),
        Triple(RoutineeDestination.BUDGET, stringResource(R.string.nav_budget), Icons.Outlined.AccountBalanceWallet),
        Triple(RoutineeDestination.ACCOUNTS, stringResource(R.string.nav_accounts), Icons.Outlined.AccountBalance),
        Triple(RoutineeDestination.GOALS, stringResource(R.string.nav_goals), Icons.Outlined.Flag),
        Triple(RoutineeDestination.INCOME, stringResource(R.string.nav_income), Icons.Outlined.Payments),
        Triple(RoutineeDestination.SAVINGS, stringResource(R.string.nav_savings), Icons.Outlined.VerifiedUser),
        Triple(RoutineeDestination.LENT_BORROWED, stringResource(R.string.nav_lent_borrowed), Icons.Outlined.SwapHoriz),
        Triple(RoutineeDestination.ANALYTICS, stringResource(R.string.nav_analytics), Icons.Outlined.BarChart),
        Triple(RoutineeDestination.SETTINGS, stringResource(R.string.nav_settings), Icons.Outlined.Settings)
    )

    Column(
        modifier = Modifier
            .fillMaxHeight()
            .width(304.dp)
            .background(RoutineeDrawerBg)
            .statusBarsPadding()
            .navigationBarsPadding()
    ) {
        Surface(
            modifier = Modifier.fillMaxWidth(),
            color = RoutineeCardWhite,
            shape = RoundedCornerShape(bottomStart = 24.dp, bottomEnd = 24.dp),
            shadowElevation = 2.dp
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp, vertical = 18.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "MENU",
                        style = MaterialTheme.typography.labelSmall,
                        color = RoutineeInkMuted
                    )
                    IconButton(
                        onClick = onClose,
                        modifier = Modifier
                            .size(34.dp)
                            .clip(CircleShape)
                            .background(Color(0xFFF5F3EE))
                            .testTag("drawer_close_button")
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.Close,
                            contentDescription = stringResource(R.string.cd_close_menu),
                            tint = RoutineeInkSecondary,
                            modifier = Modifier.size(16.dp)
                        )
                    }
                }
                Spacer(modifier = Modifier.height(14.dp))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier
                            .size(50.dp)
                            .clip(CircleShape)
                            .background(RoutineeTealSoft),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = settings.initials,
                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                            color = RoutineeTeal
                        )
                    }
                    Spacer(modifier = Modifier.width(14.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = settings.name,
                            style = MaterialTheme.typography.titleLarge,
                            color = RoutineeInkPrimary,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        if (settings.email.isNotBlank()) {
                            Text(
                                text = settings.email,
                                style = MaterialTheme.typography.bodySmall,
                                color = RoutineeInkSecondary,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(20.dp))
        Text(
            text = "NAVIGATE",
            style = MaterialTheme.typography.labelSmall,
            color = RoutineeInkMuted,
            modifier = Modifier.padding(horizontal = 22.dp)
        )
        Spacer(modifier = Modifier.height(10.dp))

        Column(
            modifier = Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 14.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            navItems.forEach { (dest, label, icon) ->
                val isSelected = currentDestination == dest
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(18.dp))
                        .background(if (isSelected) RoutineeTealSoft else Color.Transparent)
                        .clickable {
                            onSelect(dest)
                            onClose()
                        }
                        .padding(horizontal = 10.dp, vertical = 9.dp)
                        .testTag("drawer_item_${dest.name.lowercase()}"),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Surface(
                        modifier = Modifier.size(40.dp),
                        shape = RoundedCornerShape(13.dp),
                        color = if (isSelected) RoutineeTeal else RoutineeCardWhite,
                        shadowElevation = if (isSelected) 0.dp else 2.dp
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = icon,
                                contentDescription = label,
                                tint = if (isSelected) Color.White else RoutineeInkSecondary,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                    }
                    Spacer(modifier = Modifier.width(14.dp))
                    Text(
                        text = label,
                        style = MaterialTheme.typography.titleMedium.copy(
                            fontWeight = if (isSelected) FontWeight.Bold else FontWeight.SemiBold
                        ),
                        color = if (isSelected) RoutineeTeal else RoutineeInkPrimary,
                        modifier = Modifier.weight(1f)
                    )
                    if (isSelected) {
                        Box(
                            modifier = Modifier
                                .size(7.dp)
                                .clip(CircleShape)
                                .background(RoutineeTeal)
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                    }
                }
            }
        }

        HorizontalDivider(color = RoutineeDivider)
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 14.dp),
            horizontalArrangement = Arrangement.Center,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                imageVector = Icons.Outlined.Favorite,
                contentDescription = null,
                tint = RoutineeTeal,
                modifier = Modifier.size(15.dp)
            )
            Spacer(modifier = Modifier.width(6.dp))
            Text(
                text = stringResource(R.string.app_version_footer),
                style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Medium),
                color = RoutineeInkMuted
            )
        }
    }
}

@Composable
fun SectionMicroHeader(
    microLabel: String,
    title: String,
    trailingAction: (@Composable () -> Unit)? = null
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.Bottom
    ) {
        Column {
            Text(
                text = microLabel.uppercase(),
                style = MaterialTheme.typography.labelSmall,
                color = RoutineeInkMuted
            )
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                text = title,
                style = MaterialTheme.typography.headlineSmall,
                color = RoutineeInkPrimary
            )
        }
        trailingAction?.invoke()
    }
}
