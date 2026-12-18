package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.basicMarquee
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.Logout
import androidx.compose.material.icons.outlined.AdminPanelSettings
import androidx.compose.material.icons.outlined.Assessment
import androidx.compose.material.icons.outlined.Autorenew
import androidx.compose.material.icons.outlined.Campaign
import androidx.compose.material.icons.outlined.Dashboard
import androidx.compose.material.icons.outlined.Group
import androidx.compose.material.icons.outlined.Menu
import androidx.compose.material.icons.outlined.Payments
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material.icons.outlined.PersonSearch
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material.icons.outlined.Share
import androidx.compose.material.icons.outlined.WavingHand
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalDrawerSheet
import androidx.compose.material3.NavigationDrawerItem
import androidx.compose.material3.NavigationDrawerItemDefaults
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.model.GroupSettings
import com.example.ui.navigation.DrawerSection
import com.example.ui.theme.DangerLight
import com.example.ui.theme.GoldBorder
import com.example.ui.theme.GoldPrimary
import com.example.ui.theme.GoldSoft
import com.example.ui.theme.GreenCompleted
import com.example.ui.theme.GreenEmblemNode
import com.example.ui.theme.LiveMint
import com.example.ui.theme.MutedIceBlue
import com.example.ui.theme.NavyBackground
import com.example.ui.theme.NavyCard
import com.example.ui.theme.NavyDark
import com.example.ui.theme.NavyGlowTop
import com.example.ui.theme.PlayfairDisplayFamily
import com.example.ui.theme.PlusJakartaSansFamily
import com.example.ui.theme.PureWhite
import com.example.ui.theme.TealBright
import com.example.ui.theme.TealPrimary
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

@Composable
fun ChipereganoTopBar(
    isAdminUser: Boolean,
    isCloudSynced: Boolean,
    selectedMemberFilter: String?,
    onMenuClick: () -> Unit,
    onBrandClick: () -> Unit,
    onMemberClick: () -> Unit,
    onShareClick: () -> Unit,
    onSignOutClick: () -> Unit,
) {
    Surface(
        color = NavyDark.copy(alpha = 0.96f),
        tonalElevation = 4.dp,
        modifier = Modifier.fillMaxWidth(),
    ) {
        Column(modifier = Modifier.statusBarsPadding()) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 6.dp, vertical = 6.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                IconButton(
                    onClick = onMenuClick,
                    modifier = Modifier.testTag("hamburger_menu_button"),
                ) {
                    Icon(
                        imageVector = Icons.Outlined.Menu,
                        contentDescription = "Open navigation menu",
                        tint = GoldPrimary,
                    )
                }

                Row(
                    modifier = Modifier
                        .weight(1f)
                        .clip(RoundedCornerShape(10.dp))
                        .clickable(onClick = onBrandClick)
                        .padding(vertical = 6.dp, horizontal = 4.dp)
                        .testTag("brand_home_button"),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Box(
                        modifier = Modifier
                            .size(28.dp)
                            .clip(CircleShape)
                            .background(GoldPrimary),
                        contentAlignment = Alignment.Center,
                    ) {
                        Text(
                            text = "K",
                            color = NavyDark,
                            fontWeight = FontWeight.ExtraBold,
                            fontSize = 15.sp,
                        )
                    }
                    Spacer(modifier = Modifier.width(8.dp))
                    Column {
                        Text(
                            text = stringResource(R.string.brand_header_title),
                            color = GoldPrimary,
                            style = MaterialTheme.typography.labelLarge,
                            fontWeight = FontWeight.ExtraBold,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp),
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(6.dp)
                                    .clip(CircleShape)
                                    .background(if (isCloudSynced) LiveMint else GoldSoft),
                            )
                            Text(
                                text = buildString {
                                    if (isAdminUser) append("Admin • ")
                                    if (selectedMemberFilter != null) {
                                        append("Member: $selectedMemberFilter")
                                    } else if (isCloudSynced) {
                                        append(stringResource(R.string.storage_badge_live))
                                    } else {
                                        append("Member Mode")
                                    }
                                },
                                color = if (selectedMemberFilter != null || isAdminUser) LiveMint else MutedIceBlue,
                                style = MaterialTheme.typography.labelSmall,
                                fontSize = 10.sp,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                        }
                    }
                }

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(2.dp),
                ) {
                    IconButton(
                        onClick = onMemberClick,
                        modifier = Modifier.testTag("member_filter_button"),
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.Person,
                            contentDescription = "Select member view",
                            tint = if (selectedMemberFilter != null) LiveMint else GoldPrimary,
                        )
                    }

                    IconButton(
                        onClick = onShareClick,
                        modifier = Modifier.testTag("share_schedule_button"),
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.Share,
                            contentDescription = stringResource(R.string.action_share),
                            tint = PureWhite,
                        )
                    }

                    Button(
                        onClick = onSignOutClick,
                        colors = ButtonDefaults.buttonColors(
                            containerColor = PureWhite.copy(alpha = 0.1f),
                            contentColor = PureWhite,
                        ),
                        border = BorderStroke(1.dp, GoldSoft.copy(alpha = 0.55f)),
                        shape = RoundedCornerShape(10.dp),
                        contentPadding = PaddingValues(horizontal = 10.dp, vertical = 6.dp),
                        modifier = Modifier
                            .height(48.dp)
                            .padding(vertical = 4.dp)
                            .testTag("sign_out_button"),
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Outlined.Logout,
                            contentDescription = null,
                            modifier = Modifier.size(16.dp),
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            text = stringResource(R.string.action_sign_out),
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = FontWeight.Bold,
                        )
                    }
                }
            }
            HorizontalDivider(color = GoldSoft.copy(alpha = 0.35f), thickness = 1.dp)
        }
    }
}

@Composable
fun HorizontalTopNavBar(
    activeSection: DrawerSection,
    onSelectSection: (DrawerSection) -> Unit,
) {
    val barSections = remember { DrawerSection.entries.filter { it.showInHorizontalBar } }
    val scrollState = rememberScrollState()

    Surface(
        color = NavyDark,
        modifier = Modifier.fillMaxWidth(),
    ) {
        Column {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(scrollState)
                    .padding(horizontal = 10.dp, vertical = 2.dp),
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                barSections.forEach { section ->
                    val selected = section == activeSection
                    val icon = sectionIcon(section)
                    Box(
                        modifier = Modifier
                            .height(48.dp)
                            .clip(RoundedCornerShape(10.dp))
                            .clickable { onSelectSection(section) }
                            .testTag("top_nav_${section.name.lowercase()}"),
                        contentAlignment = Alignment.Center,
                    ) {
                        Surface(
                            shape = RoundedCornerShape(10.dp),
                            color = if (selected) GoldPrimary else NavyCard,
                            border = BorderStroke(
                                1.dp,
                                if (selected) GoldPrimary else GoldBorder,
                            ),
                            modifier = Modifier.height(34.dp),
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 11.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(5.dp),
                            ) {
                                Icon(
                                    imageVector = icon,
                                    contentDescription = null,
                                    tint = if (selected) NavyDark else GoldPrimary,
                                    modifier = Modifier.size(15.dp),
                                )
                                Text(
                                    text = section.title,
                                    color = if (selected) NavyDark else PureWhite,
                                    style = MaterialTheme.typography.labelMedium,
                                    fontWeight = if (selected) FontWeight.ExtraBold else FontWeight.SemiBold,
                                    maxLines = 1,
                                    softWrap = false,
                                )
                            }
                        }
                    }
                }
            }
            HorizontalDivider(color = GoldSoft.copy(alpha = 0.3f), thickness = 1.dp)
        }
    }
}

private fun sectionIcon(section: DrawerSection) = when (section) {
    DrawerSection.DASHBOARD -> Icons.Outlined.Dashboard
    DrawerSection.MEMBERS -> Icons.Outlined.Group
    DrawerSection.CONTRIBUTIONS -> Icons.Outlined.Payments
    DrawerSection.PAYOUTS -> Icons.Outlined.Autorenew
    DrawerSection.ANNOUNCEMENTS -> Icons.Outlined.Campaign
    DrawerSection.VIEW_MEMBER -> Icons.Outlined.PersonSearch
    DrawerSection.AUTO_REPORTS -> Icons.Outlined.Assessment
    DrawerSection.ADMIN_PANEL -> Icons.Outlined.AdminPanelSettings
    DrawerSection.SETTINGS -> Icons.Outlined.Settings
}

@Composable
fun ChipereganoDrawerContent(
    activeSection: DrawerSection,
    isAdminUser: Boolean,
    isCloudSynced: Boolean,
    userDisplayLabel: String,
    settings: GroupSettings,
    onSelectSection: (DrawerSection) -> Unit,
    onLogoutClick: () -> Unit,
) {
    val visibleSections = listOf(
        DrawerSection.DASHBOARD,
        DrawerSection.MEMBERS,
        DrawerSection.CONTRIBUTIONS,
        DrawerSection.PAYOUTS,
        DrawerSection.ANNOUNCEMENTS,
        DrawerSection.VIEW_MEMBER,
        DrawerSection.AUTO_REPORTS,
        DrawerSection.ADMIN_PANEL,
        DrawerSection.SETTINGS,
    )

    ModalDrawerSheet(
        drawerContainerColor = NavyDark,
        drawerContentColor = PureWhite,
        modifier = Modifier.widthIn(max = 310.dp),
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .background(
                    Brush.linearGradient(colors = listOf(NavyGlowTop, NavyDark)),
                )
                .statusBarsPadding()
                .padding(horizontal = 18.dp, vertical = 18.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                Box(
                    modifier = Modifier
                        .size(42.dp)
                        .clip(CircleShape)
                        .background(GoldPrimary),
                    contentAlignment = Alignment.Center,
                ) {
                    Text(
                        text = "K",
                        color = NavyDark,
                        fontWeight = FontWeight.ExtraBold,
                        fontSize = 22.sp,
                    )
                }
                Column {
                    Text(
                        text = "${settings.groupName} ${settings.groupSub}",
                        color = GoldPrimary,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.ExtraBold,
                    )
                    Text(
                        text = settings.periodLabel,
                        color = MutedIceBlue,
                        style = MaterialTheme.typography.labelSmall,
                    )
                }
            }
            Spacer(modifier = Modifier.height(6.dp))
            Surface(
                shape = RoundedCornerShape(999.dp),
                color = if (isAdminUser) GoldPrimary.copy(alpha = 0.2f) else TealPrimary.copy(alpha = 0.35f),
                border = BorderStroke(1.dp, if (isAdminUser) GoldPrimary else TealBright),
            ) {
                Text(
                    text = buildString {
                        append(userDisplayLabel)
                        append(if (isAdminUser) " • Admin" else if (isCloudSynced) " • Cloud" else " • Member")
                    },
                    color = if (isAdminUser) GoldPrimary else LiveMint,
                    style = MaterialTheme.typography.labelMedium,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 5.dp),
                )
            }
        }

        HorizontalDivider(color = GoldSoft.copy(alpha = 0.35f))
        Spacer(modifier = Modifier.height(6.dp))

        Column(
            modifier = Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState()),
        ) {
            visibleSections.forEach { section ->
                val selected = section == activeSection
                val icon = sectionIcon(section)
                NavigationDrawerItem(
                    selected = selected,
                    onClick = { onSelectSection(section) },
                    icon = {
                        Icon(
                            imageVector = icon,
                            contentDescription = null,
                        )
                    },
                    label = {
                        Text(
                            text = section.title,
                            fontWeight = if (selected) FontWeight.ExtraBold else FontWeight.SemiBold,
                        )
                    },
                    colors = NavigationDrawerItemDefaults.colors(
                        selectedContainerColor = GoldPrimary,
                        selectedIconColor = NavyDark,
                        selectedTextColor = NavyDark,
                        unselectedContainerColor = Color.Transparent,
                        unselectedIconColor = GoldSoft,
                        unselectedTextColor = PureWhite,
                    ),
                    modifier = Modifier
                        .padding(horizontal = 12.dp, vertical = 2.dp)
                        .testTag("drawer_item_${section.name.lowercase()}"),
                )
            }
        }

        HorizontalDivider(color = GoldSoft.copy(alpha = 0.28f))

        NavigationDrawerItem(
            selected = false,
            onClick = onLogoutClick,
            icon = {
                Icon(
                    imageVector = Icons.AutoMirrored.Outlined.Logout,
                    contentDescription = null,
                    tint = DangerLight,
                )
            },
            label = {
                Text(
                    text = "Logout",
                    color = DangerLight,
                    fontWeight = FontWeight.Bold,
                )
            },
            colors = NavigationDrawerItemDefaults.colors(
                unselectedContainerColor = Color.Transparent,
            ),
            modifier = Modifier
                .padding(horizontal = 12.dp, vertical = 10.dp)
                .testTag("drawer_item_logout"),
        )
    }
}

@Composable
fun WelcomeBannerCard(
    userName: String,
    isAdminUser: Boolean,
    onJoinWhatsAppGroup: () -> Unit,
    onViewReports: () -> Unit,
    onViewMember: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        color = NavyCard,
        border = BorderStroke(1.5.dp, GoldPrimary),
    ) {
        Column(
            modifier = Modifier
                .background(
                    Brush.verticalGradient(
                        colors = listOf(TealPrimary.copy(alpha = 0.36f), NavyCard),
                    ),
                )
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Row(
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Icon(
                    imageVector = Icons.Outlined.WavingHand,
                    contentDescription = null,
                    tint = GoldPrimary,
                    modifier = Modifier.size(26.dp),
                )
                Column {
                    Text(
                        text = "Welcome to Chiperegano!",
                        color = GoldPrimary,
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.ExtraBold,
                    )
                    if (userName.isNotBlank() || isAdminUser) {
                        Text(
                            text = if (isAdminUser) "Signed in as Admin ($userName)" else "Logged in as $userName",
                            color = LiveMint,
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = FontWeight.Bold,
                        )
                    }
                }
            }

            Text(
                text = "Chiperegano is a trusted rotating savings group. Every member contributes cash regularly, and each round the full contributions are given to one member, until everyone has been served. Save together, grow together, and support each other one by one.",
                color = PureWhite,
                style = MaterialTheme.typography.bodyMedium,
            )

            Button(
                onClick = onJoinWhatsAppGroup,
                colors = ButtonDefaults.buttonColors(
                    containerColor = GreenCompleted,
                    contentColor = PureWhite,
                ),
                shape = RoundedCornerShape(12.dp),
                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 10.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp)
                    .testTag("join_whatsapp_group_button"),
            ) {
                Icon(
                    imageVector = Icons.Outlined.Share,
                    contentDescription = null,
                    modifier = Modifier.size(18.dp),
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text("Join Our WhatsApp Group", fontWeight = FontWeight.ExtraBold)
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                Button(
                    onClick = onViewReports,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = GoldPrimary,
                        contentColor = NavyDark,
                    ),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier
                        .weight(1f)
                        .height(48.dp)
                        .testTag("view_reports_button"),
                ) {
                    Icon(
                        imageVector = Icons.Outlined.Assessment,
                        contentDescription = null,
                        modifier = Modifier.size(18.dp),
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("View Reports", fontWeight = FontWeight.ExtraBold)
                }

                OutlinedButton(
                    onClick = onViewMember,
                    border = BorderStroke(1.5.dp, TealBright),
                    colors = ButtonDefaults.outlinedButtonColors(contentColor = LiveMint),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier
                        .weight(1f)
                        .height(48.dp)
                        .testTag("view_member_button"),
                ) {
                    Icon(
                        imageVector = Icons.Outlined.PersonSearch,
                        contentDescription = null,
                        modifier = Modifier.size(18.dp),
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("View Member", fontWeight = FontWeight.ExtraBold)
                }
            }
        }
    }
}

@Composable
fun MarqueeBanner() {
    val motto = stringResource(R.string.marquee_motto)
    val tickerText = remember(motto) {
        val base = motto.trim()
        "$base  $base  $base"
    }

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .background(
                Brush.horizontalGradient(
                    colors = listOf(NavyDark, Color(0xFF0E3574), NavyDark),
                ),
            )
            .drawBehind {
                drawLine(
                    color = GoldPrimary.copy(alpha = 0.35f),
                    start = Offset(0f, size.height),
                    end = Offset(size.width, size.height),
                    strokeWidth = 2f,
                )
            }
            .padding(vertical = 8.dp),
        contentAlignment = Alignment.Center,
    ) {
        Text(
            text = tickerText,
            color = GoldPrimary,
            style = MaterialTheme.typography.labelSmall,
            fontWeight = FontWeight.Bold,
            letterSpacing = 1.4.sp,
            maxLines = 1,
            modifier = Modifier
                .fillMaxWidth()
                .basicMarquee(
                    iterations = Int.MAX_VALUE,
                    repeatDelayMillis = 0,
                    initialDelayMillis = 0,
                    velocity = 45.dp,
                ),
        )
    }
}

@Composable
fun ChipereganoLogoCard(
    settings: GroupSettings,
    modifier: Modifier = Modifier,
) {
    Box(
        modifier = modifier.fillMaxWidth(),
        contentAlignment = Alignment.Center,
    ) {
        Box(
            modifier = Modifier
                .widthIn(max = 350.dp)
                .fillMaxWidth(0.92f)
                .aspectRatio(1f)
                .clip(CircleShape)
                .background(
                    Brush.radialGradient(
                        colors = listOf(NavyGlowTop, NavyBackground, NavyDark),
                    ),
                )
                .border(BorderStroke(5.dp, GoldSoft), CircleShape)
                .padding(7.dp)
                .border(BorderStroke(2.dp, GoldPrimary), CircleShape)
                .padding(horizontal = 20.dp, vertical = 18.dp),
            contentAlignment = Alignment.Center,
        ) {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center,
            ) {
                Text(
                    text = settings.groupName,
                    color = PureWhite,
                    style = MaterialTheme.typography.headlineMedium,
                    fontWeight = FontWeight.ExtraBold,
                    letterSpacing = 2.sp,
                    textAlign = TextAlign.Center,
                    maxLines = 1,
                )
                Text(
                    text = settings.groupSub,
                    color = GoldSoft,
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.ExtraBold,
                    letterSpacing = 6.sp,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.padding(top = 2.dp),
                )

                Spacer(modifier = Modifier.height(8.dp))

                ChipereganoEmblem(
                    modifier = Modifier.size(116.dp),
                )

                Spacer(modifier = Modifier.height(8.dp))

                Surface(
                    shape = RoundedCornerShape(999.dp),
                    color = GoldPrimary,
                    shadowElevation = 4.dp,
                ) {
                    Text(
                        text = settings.periodLabel,
                        color = NavyDark,
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.ExtraBold,
                        letterSpacing = 1.sp,
                        modifier = Modifier.padding(horizontal = 18.dp, vertical = 5.dp),
                    )
                }

                Spacer(modifier = Modifier.height(8.dp))

                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(
                        text = settings.slogan,
                        color = GoldPrimary,
                        fontFamily = PlayfairDisplayFamily,
                        fontStyle = FontStyle.Italic,
                        fontWeight = FontWeight.Bold,
                        fontSize = 18.sp,
                        textAlign = TextAlign.Center,
                    )
                    Spacer(modifier = Modifier.height(3.dp))
                    Box(
                        modifier = Modifier
                            .width(150.dp)
                            .height(2.dp)
                            .background(GoldSoft),
                    )
                }
            }
        }
    }
}

@Composable
fun ChipereganoEmblem(modifier: Modifier = Modifier) {
    BoxWithConstraints(
        modifier = modifier,
        contentAlignment = Alignment.Center,
    ) {
        val fontSizeSp = (minWidth.value * 0.24f).coerceAtLeast(12f).sp
        Canvas(modifier = Modifier.matchParentSize()) {
            val center = Offset(size.width / 2f, size.height / 2f)
            val ringRadius = size.minDimension * 0.34f
            val nodeRadius = size.minDimension * 0.075f
            val innerRadius = size.minDimension * 0.185f

            drawCircle(
                color = GoldSoft,
                radius = ringRadius,
                center = center,
                style = Stroke(width = size.minDimension * 0.015f),
            )

            for (i in 0 until 10) {
                val angleRad = (-90.0 + i * 36.0) * (PI / 180.0)
                val nodeCenter = Offset(
                    x = center.x + (ringRadius * cos(angleRad)).toFloat(),
                    y = center.y + (ringRadius * sin(angleRad)).toFloat(),
                )
                val fillColor = if (i % 2 == 0) GoldPrimary else GreenEmblemNode
                drawCircle(
                    color = PureWhite,
                    radius = nodeRadius + size.minDimension * 0.012f,
                    center = nodeCenter,
                )
                drawCircle(
                    color = fillColor,
                    radius = nodeRadius,
                    center = nodeCenter,
                )
            }

            drawCircle(
                color = PureWhite,
                radius = innerRadius + size.minDimension * 0.016f,
                center = center,
            )
            drawCircle(
                color = GoldPrimary,
                radius = innerRadius,
                center = center,
            )
        }
        Text(
            text = "K",
            fontFamily = PlusJakartaSansFamily,
            fontWeight = FontWeight.ExtraBold,
            fontSize = fontSizeSp,
            color = NavyBackground,
        )
    }
}
