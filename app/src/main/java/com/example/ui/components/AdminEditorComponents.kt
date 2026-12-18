package com.example.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Add
import androidx.compose.material.icons.outlined.Check
import androidx.compose.material.icons.outlined.DeleteOutline
import androidx.compose.material.icons.outlined.ExpandLess
import androidx.compose.material.icons.outlined.ExpandMore
import androidx.compose.material.icons.outlined.RestartAlt
import androidx.compose.material.icons.outlined.Visibility
import androidx.compose.material.icons.outlined.VisibilityOff
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CheckboxDefaults
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuAnchorType
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.data.model.ContributionRecord
import com.example.data.model.GroupSettings
import com.example.data.model.PayoutMonth
import com.example.domain.MonthReport
import com.example.domain.ReportCalculator
import com.example.ui.theme.DangerLight
import com.example.ui.theme.DangerRed
import com.example.ui.theme.GoldBorder
import com.example.ui.theme.GoldPrimary
import com.example.ui.theme.GoldSoft
import com.example.ui.theme.GreenCompleted
import com.example.ui.theme.LiveMint
import com.example.ui.theme.MutedIceBlue
import com.example.ui.theme.NavyDark
import com.example.ui.theme.NavySubCard
import com.example.ui.theme.PureWhite
import com.example.ui.theme.TealBright
import com.example.ui.theme.TealPrimary

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun AdminControlBar(
    previewMemberView: Boolean,
    adminEmail: String,
    onTogglePreview: () -> Unit,
    onResetDefaults: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        color = Color.Transparent,
        border = BorderStroke(2.dp, GoldPrimary),
    ) {
        Column(
            modifier = Modifier
                .background(
                    Brush.linearGradient(colors = listOf(Color(0xFF133F87), NavyDark)),
                )
                .padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            Surface(
                shape = RoundedCornerShape(999.dp),
                color = GoldPrimary,
            ) {
                Text(
                    text = if (previewMemberView) {
                        "Previewing Member View"
                    } else {
                        "Admin Mode ($adminEmail)"
                    },
                    color = NavyDark,
                    style = MaterialTheme.typography.labelMedium,
                    fontWeight = FontWeight.ExtraBold,
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 5.dp),
                )
            }

            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                Button(
                    onClick = onTogglePreview,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = TealPrimary,
                        contentColor = PureWhite,
                    ),
                    border = BorderStroke(1.dp, TealBright),
                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 8.dp),
                    modifier = Modifier
                        .height(48.dp)
                        .testTag("toggle_preview_button"),
                ) {
                    Icon(
                        imageVector = if (previewMemberView) Icons.Outlined.VisibilityOff else Icons.Outlined.Visibility,
                        contentDescription = null,
                        modifier = Modifier.size(16.dp),
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(if (previewMemberView) "Back to Admin Panel" else "Preview Member View")
                }

                OutlinedButton(
                    onClick = onResetDefaults,
                    border = BorderStroke(1.dp, GoldSoft),
                    colors = ButtonDefaults.outlinedButtonColors(contentColor = PureWhite),
                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 8.dp),
                    modifier = Modifier
                        .height(48.dp)
                        .testTag("reset_defaults_button"),
                ) {
                    Icon(
                        imageVector = Icons.Outlined.RestartAlt,
                        contentDescription = null,
                        modifier = Modifier.size(16.dp),
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Reset Defaults")
                }
            }

            Text(
                text = "Changes save & sync live via Cloud Firestore across every signed-in member's phone.",
                color = MutedIceBlue,
                style = MaterialTheme.typography.bodySmall,
            )
        }
    }
}

@Composable
fun AdminSettingsEditorCard(
    settings: GroupSettings,
    announcement: String,
    onSaveSettings: (GroupSettings, String) -> Unit,
    modifier: Modifier = Modifier,
) {
    var totalMembersText by remember(settings) { mutableStateOf(settings.totalMembers.toString()) }
    var durationText by remember(settings) { mutableStateOf(settings.duration) }
    var monthlyCollectionText by remember(settings) { mutableStateOf(settings.monthlyCollection.toString()) }
    var totalPaidOutText by remember(settings) { mutableStateOf(settings.totalPaidOut.toString()) }
    var dueDateRuleText by remember(settings) { mutableStateOf(settings.dueDateRule) }
    var announcementText by remember(announcement) { mutableStateOf(announcement) }

    val fieldColors = adminFieldColors()

    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        color = NavyDark.copy(alpha = 0.9f),
        border = BorderStroke(1.5.dp, GoldBorder),
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = "EDIT GROUP SETTINGS",
                    color = GoldPrimary,
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.ExtraBold,
                )
                Button(
                    onClick = {
                        onSaveSettings(
                            settings.copy(
                                totalMembers = totalMembersText.toLongOrNull() ?: settings.totalMembers,
                                duration = durationText.ifBlank { settings.duration },
                                monthlyCollection = monthlyCollectionText.toLongOrNull() ?: settings.monthlyCollection,
                                totalPaidOut = totalPaidOutText.toLongOrNull() ?: settings.totalPaidOut,
                                dueDateRule = dueDateRuleText,
                            ),
                            announcementText,
                        )
                    },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = GoldPrimary,
                        contentColor = NavyDark,
                    ),
                    modifier = Modifier
                        .height(48.dp)
                        .testTag("save_settings_button"),
                ) {
                    Text("Save to Cloud", fontWeight = FontWeight.ExtraBold)
                }
            }

            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                OutlinedTextField(
                    value = totalMembersText,
                    onValueChange = { totalMembersText = it.filter(Char::isDigit) },
                    label = { Text("Total Members") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    singleLine = true,
                    colors = fieldColors,
                    modifier = Modifier.weight(1f),
                )
                OutlinedTextField(
                    value = durationText,
                    onValueChange = { durationText = it },
                    label = { Text("Duration") },
                    singleLine = true,
                    colors = fieldColors,
                    modifier = Modifier.weight(1f),
                )
            }

            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                OutlinedTextField(
                    value = monthlyCollectionText,
                    onValueChange = { monthlyCollectionText = it.filter(Char::isDigit) },
                    label = { Text("Monthly Pot (K)") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    singleLine = true,
                    colors = fieldColors,
                    modifier = Modifier.weight(1f),
                )
                OutlinedTextField(
                    value = totalPaidOutText,
                    onValueChange = { totalPaidOutText = it.filter(Char::isDigit) },
                    label = { Text("Total Payout (K)") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    singleLine = true,
                    colors = fieldColors,
                    modifier = Modifier.weight(1f),
                )
            }

            OutlinedTextField(
                value = dueDateRuleText,
                onValueChange = { dueDateRuleText = it },
                label = { Text("Due Date Rule") },
                colors = fieldColors,
                modifier = Modifier.fillMaxWidth(),
            )

            OutlinedTextField(
                value = announcementText,
                onValueChange = { announcementText = it },
                label = { Text("Announcement (leave blank to hide)") },
                minLines = 2,
                colors = fieldColors,
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("announcement_input"),
            )
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AdminMonthEditorSection(
    month: PayoutMonth,
    members: List<ContributionRecord>,
    report: MonthReport,
    onUpdateMonthPot: (Long) -> Unit,
    onUpdateMonthStatus: (String) -> Unit,
    onOpenReport: () -> Unit,
    onTogglePaid: (ContributionRecord, Boolean) -> Unit,
    onSaveContribution: (ContributionRecord) -> Unit,
    onAddMember: () -> Unit,
    onDeleteMember: (ContributionRecord) -> Unit,
) {
    var potText by remember(month.monthId, month.pot) { mutableStateOf(month.pot.toString()) }
    var statusExpanded by remember { mutableStateOf(false) }
    var contributionsExpanded by remember(month.monthId) { mutableStateOf(month.status == "current") }
    val statusOptions = listOf(
        "completed" to "Completed (Paid Out)",
        "current" to "Current Month",
        "pending" to "Pending",
        "upcoming" to "Upcoming",
    )
    val paidToOptions = remember(members) { ReportCalculator.getPaidToOptions(members) }
    val fieldColors = adminFieldColors()

    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        Surface(
            shape = RoundedCornerShape(10.dp),
            color = NavySubCard.copy(alpha = 0.72f),
            border = BorderStroke(1.dp, GoldBorder),
        ) {
            Column(
                modifier = Modifier.padding(12.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    OutlinedTextField(
                        value = potText,
                        onValueChange = {
                            val clean = it.filter(Char::isDigit)
                            potText = clean
                        },
                        label = { Text("Pot Amount (K)") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        singleLine = true,
                        colors = fieldColors,
                        modifier = Modifier.weight(1f),
                    )

                    Button(
                        onClick = { potText.toLongOrNull()?.let(onUpdateMonthPot) },
                        colors = ButtonDefaults.buttonColors(
                            containerColor = GoldPrimary,
                            contentColor = NavyDark,
                        ),
                        modifier = Modifier.height(48.dp),
                    ) {
                        Text("Save Pot", fontWeight = FontWeight.Bold)
                    }
                }

                ExposedDropdownMenuBox(
                    expanded = statusExpanded,
                    onExpandedChange = { statusExpanded = !statusExpanded },
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    val currentLabel = statusOptions.firstOrNull { it.first == month.status }?.second ?: month.status
                    OutlinedTextField(
                        value = currentLabel,
                        onValueChange = {},
                        readOnly = true,
                        label = { Text("Month Status") },
                        trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = statusExpanded) },
                        colors = fieldColors,
                        modifier = Modifier
                            .menuAnchor(ExposedDropdownMenuAnchorType.PrimaryNotEditable)
                            .fillMaxWidth(),
                    )
                    DropdownMenu(
                        expanded = statusExpanded,
                        onDismissRequest = { statusExpanded = false },
                        modifier = Modifier.background(NavyDark),
                    ) {
                        statusOptions.forEach { (value, label) ->
                            DropdownMenuItem(
                                text = { Text(label, color = PureWhite) },
                                onClick = {
                                    statusExpanded = false
                                    onUpdateMonthStatus(value)
                                },
                            )
                        }
                    }
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    if (month.status != "completed") {
                        Button(
                            onClick = { onUpdateMonthStatus("completed") },
                            colors = ButtonDefaults.buttonColors(
                                containerColor = TealPrimary,
                                contentColor = PureWhite,
                            ),
                            border = BorderStroke(1.dp, TealBright),
                            modifier = Modifier
                                .weight(1f)
                                .height(48.dp)
                                .testTag("mark_completed_${month.monthId}"),
                        ) {
                            Icon(Icons.Outlined.Check, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("Mark Completed")
                        }
                    }
                    OutlinedButton(
                        onClick = onOpenReport,
                        border = BorderStroke(1.dp, GoldSoft),
                        colors = ButtonDefaults.outlinedButtonColors(contentColor = GoldPrimary),
                        modifier = Modifier
                            .weight(1f)
                            .height(48.dp),
                    ) {
                        Text("View Report")
                    }
                }
            }
        }

        OutlinedButton(
            onClick = { contributionsExpanded = !contributionsExpanded },
            border = BorderStroke(1.dp, GoldBorder),
            colors = ButtonDefaults.outlinedButtonColors(contentColor = PureWhite),
            contentPadding = PaddingValues(horizontal = 12.dp, vertical = 8.dp),
            modifier = Modifier
                .fillMaxWidth()
                .height(48.dp)
                .testTag("toggle_contributions_${month.monthId}"),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = "CONTRIBUTIONS (${report.paidCount}/${report.totalMembers} • ${report.pct}%)",
                    color = GoldPrimary,
                    style = MaterialTheme.typography.labelMedium,
                    fontWeight = FontWeight.ExtraBold,
                )
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    Text(
                        text = ReportCalculator.formatKwacha(report.totalReceived),
                        color = LiveMint,
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.Bold,
                    )
                    Icon(
                        imageVector = if (contributionsExpanded) Icons.Outlined.ExpandLess else Icons.Outlined.ExpandMore,
                        contentDescription = if (contributionsExpanded) "Collapse contributions" else "Expand contributions",
                        tint = GoldPrimary,
                        modifier = Modifier.size(18.dp),
                    )
                }
            }
        }

        if (contributionsExpanded) {
            members.forEach { member ->
                AdminMemberRow(
                    member = member,
                    paidToOptions = paidToOptions,
                    onTogglePaid = { checked -> onTogglePaid(member, checked) },
                    onSaveContribution = onSaveContribution,
                    onDelete = { onDeleteMember(member) },
                )
            }

            OutlinedButton(
                onClick = onAddMember,
                border = BorderStroke(1.dp, GoldSoft),
                colors = ButtonDefaults.outlinedButtonColors(contentColor = GoldPrimary),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp)
                    .testTag("add_member_${month.monthId}"),
            ) {
                Icon(Icons.Outlined.Add, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(modifier = Modifier.width(6.dp))
                Text("Add Member to ${month.shortName}")
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun AdminMemberRow(
    member: ContributionRecord,
    paidToOptions: List<String>,
    onTogglePaid: (Boolean) -> Unit,
    onSaveContribution: (ContributionRecord) -> Unit,
    onDelete: () -> Unit,
) {
    var expanded by remember(member.id) { mutableStateOf(false) }
    var confirmDelete by remember(member.id) { mutableStateOf(false) }
    var name by remember(member) { mutableStateOf(member.name) }
    var paidTo by remember(member) { mutableStateOf(member.paidTo) }
    var through by remember(member) { mutableStateOf(member.through) }
    var payAmountText by remember(member) { mutableStateOf(member.payAmount.toString()) }
    var beneficiary by remember(member) { mutableStateOf(member.beneficiary) }
    var receiveAmountText by remember(member) { mutableStateOf(member.receiveAmount.toString()) }
    var paidToExpanded by remember { mutableStateOf(false) }

    val fieldColors = adminFieldColors()

    Surface(
        shape = RoundedCornerShape(12.dp),
        color = if (member.paid) TealPrimary.copy(alpha = 0.22f) else NavySubCard.copy(alpha = 0.85f),
        border = BorderStroke(
            1.2.dp,
            if (member.paid) GreenCompleted.copy(alpha = 0.7f) else GoldBorder,
        ),
        modifier = Modifier.fillMaxWidth(),
    ) {
        Column(modifier = Modifier.padding(horizontal = 8.dp, vertical = 6.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.weight(1f),
                ) {
                    Checkbox(
                        checked = member.paid,
                        onCheckedChange = onTogglePaid,
                        colors = CheckboxDefaults.colors(
                            checkedColor = GreenCompleted,
                            uncheckedColor = GoldSoft,
                            checkmarkColor = PureWhite,
                        ),
                        modifier = Modifier.testTag("paid_checkbox_${member.monthId}_${member.id}"),
                    )
                    Column {
                        Text(
                            text = "${member.name} (${if (member.paid) "Paid" else "Unpaid"})",
                            color = PureWhite,
                            style = MaterialTheme.typography.bodyMedium,
                            fontWeight = FontWeight.Bold,
                        )
                        Text(
                            text = "${ReportCalculator.formatKwacha(member.payAmount)} • To ${member.paidTo}",
                            color = MutedIceBlue,
                            style = MaterialTheme.typography.bodySmall,
                        )
                    }
                }

                Row(verticalAlignment = Alignment.CenterVertically) {
                    IconButton(onClick = { expanded = !expanded }) {
                        Icon(
                            imageVector = if (expanded) Icons.Outlined.ExpandLess else Icons.Outlined.ExpandMore,
                            contentDescription = "Edit ${member.name}",
                            tint = GoldPrimary,
                        )
                    }
                    IconButton(onClick = { confirmDelete = !confirmDelete }) {
                        Icon(
                            imageVector = Icons.Outlined.DeleteOutline,
                            contentDescription = "Delete ${member.name}",
                            tint = DangerLight,
                        )
                    }
                }
            }

            if (confirmDelete) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 8.dp, vertical = 4.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(
                        text = "Remove ${member.name}?",
                        color = DangerLight,
                        style = MaterialTheme.typography.bodySmall,
                        fontWeight = FontWeight.Bold,
                    )
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedButton(
                            onClick = { confirmDelete = false },
                            modifier = Modifier.height(48.dp),
                        ) {
                            Text("Cancel")
                        }
                        Button(
                            onClick = {
                                confirmDelete = false
                                onDelete()
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = DangerRed),
                            modifier = Modifier.height(48.dp),
                        ) {
                            Text("Delete")
                        }
                    }
                }
            }

            AnimatedVisibility(visible = expanded) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(8.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    OutlinedTextField(
                        value = name,
                        onValueChange = { name = it },
                        label = { Text("Member Name") },
                        singleLine = true,
                        colors = fieldColors,
                        modifier = Modifier.fillMaxWidth(),
                    )

                    ExposedDropdownMenuBox(
                        expanded = paidToExpanded,
                        onExpandedChange = { paidToExpanded = !paidToExpanded },
                    ) {
                        OutlinedTextField(
                            value = paidTo,
                            onValueChange = {},
                            readOnly = true,
                            label = { Text("Paid To") },
                            trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = paidToExpanded) },
                            colors = fieldColors,
                            modifier = Modifier
                                .menuAnchor(ExposedDropdownMenuAnchorType.PrimaryNotEditable)
                                .fillMaxWidth(),
                        )
                        DropdownMenu(
                            expanded = paidToExpanded,
                            onDismissRequest = { paidToExpanded = false },
                            modifier = Modifier.background(NavyDark),
                        ) {
                            paidToOptions.forEach { option ->
                                DropdownMenuItem(
                                    text = { Text(option, color = PureWhite) },
                                    onClick = {
                                        paidTo = option
                                        paidToExpanded = false
                                    },
                                )
                            }
                        }
                    }

                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedTextField(
                            value = through,
                            onValueChange = { through = it },
                            label = { Text("Through (optional)") },
                            singleLine = true,
                            colors = fieldColors,
                            modifier = Modifier.weight(1f),
                        )
                        OutlinedTextField(
                            value = payAmountText,
                            onValueChange = { payAmountText = it.filter(Char::isDigit) },
                            label = { Text("Amount (K)") },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            singleLine = true,
                            colors = fieldColors,
                            modifier = Modifier.weight(1f),
                        )
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.weight(1f),
                        ) {
                            Checkbox(
                                checked = beneficiary,
                                onCheckedChange = { checked ->
                                    beneficiary = checked
                                    if (!checked) {
                                        receiveAmountText = "0"
                                    } else if ((receiveAmountText.toLongOrNull() ?: 0L) == 0L) {
                                        receiveAmountText = "500000"
                                    }
                                },
                                colors = CheckboxDefaults.colors(
                                    checkedColor = GoldPrimary,
                                    uncheckedColor = GoldSoft,
                                    checkmarkColor = NavyDark,
                                ),
                            )
                            Text("Beneficiary", color = PureWhite, style = MaterialTheme.typography.bodySmall)
                        }

                        OutlinedTextField(
                            value = receiveAmountText,
                            onValueChange = { receiveAmountText = it.filter(Char::isDigit) },
                            label = { Text("Allocation (K)") },
                            enabled = beneficiary,
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            singleLine = true,
                            colors = fieldColors,
                            modifier = Modifier.weight(1.2f),
                        )
                    }

                    Button(
                        onClick = {
                            onSaveContribution(
                                member.copy(
                                    name = name.ifBlank { member.name },
                                    paidTo = paidTo,
                                    through = through,
                                    payAmount = payAmountText.toLongOrNull() ?: member.payAmount,
                                    beneficiary = beneficiary,
                                    receiveAmount = if (beneficiary) {
                                        receiveAmountText.toLongOrNull() ?: 0L
                                    } else {
                                        0L
                                    },
                                    remainingStyle = false,
                                ),
                            )
                            expanded = false
                        },
                        colors = ButtonDefaults.buttonColors(
                            containerColor = GoldPrimary,
                            contentColor = NavyDark,
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp),
                    ) {
                        Text("Save to Cloud", fontWeight = FontWeight.ExtraBold)
                    }
                }
            }
        }
    }
}

@Composable
private fun adminFieldColors() = OutlinedTextFieldDefaults.colors(
    focusedTextColor = PureWhite,
    unfocusedTextColor = PureWhite,
    disabledTextColor = MutedIceBlue.copy(alpha = 0.5f),
    focusedBorderColor = GoldPrimary,
    unfocusedBorderColor = GoldSoft.copy(alpha = 0.55f),
    focusedLabelColor = GoldPrimary,
    unfocusedLabelColor = MutedIceBlue,
    cursorColor = GoldPrimary,
)
