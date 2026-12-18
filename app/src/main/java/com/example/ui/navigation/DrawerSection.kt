package com.example.ui.navigation

enum class DrawerSection(
    val title: String,
    val showInHorizontalBar: Boolean = true,
) {
    DASHBOARD("Dashboard"),
    MEMBERS("Members"),
    CONTRIBUTIONS("Contributions"),
    PAYOUTS("Payouts / Rotation"),
    VIEW_MEMBER("View Member"),
    AUTO_REPORTS("View Reports"),
    ANNOUNCEMENTS("Announcements"),
    ADMIN_PANEL("Admin Panel"),
    SETTINGS("Settings"),
}
