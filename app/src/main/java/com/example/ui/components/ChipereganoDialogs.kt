package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.DefaultSeedData
import com.example.ui.theme.DangerRed
import com.example.ui.theme.GoldBorder
import com.example.ui.theme.GoldPrimary
import com.example.ui.theme.GoldSoft
import com.example.ui.theme.LiveMint
import com.example.ui.theme.MutedIceBlue
import com.example.ui.theme.NavyCard
import com.example.ui.theme.NavySubCard
import com.example.ui.theme.PureWhite

@Composable
fun MemberSelectDialog(
    selectedMember: String?,
    availableMembers: List<String>,
    onSelectMember: (String?) -> Unit,
    onDismiss: () -> Unit,
) {
    val members = remember(availableMembers) {
        if (availableMembers.isEmpty()) DefaultSeedData.defaultMemberNames else availableMembers
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = NavyCard,
        titleContentColor = GoldPrimary,
        textContentColor = PureWhite,
        title = {
            Text(
                text = "Member View",
                fontWeight = FontWeight.ExtraBold,
            )
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(
                    text = "Choose your name to highlight your monthly contribution and payout schedule (saved to your profile).",
                    color = MutedIceBlue,
                )
                LazyColumn(
                    modifier = Modifier.heightIn(max = 320.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    items(members) { memberName ->
                        val isSelected = selectedMember.equals(memberName, ignoreCase = true)
                        Surface(
                            shape = RoundedCornerShape(10.dp),
                            color = if (isSelected) GoldPrimary.copy(alpha = 0.2f) else NavySubCard,
                            border = BorderStroke(
                                1.dp,
                                if (isSelected) LiveMint else GoldBorder,
                            ),
                            modifier = Modifier
                                .fillMaxWidth()
                                .heightIn(min = 48.dp)
                                .clickable { onSelectMember(memberName) },
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 14.dp, vertical = 12.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Text(
                                    text = memberName,
                                    color = PureWhite,
                                    fontWeight = FontWeight.Bold,
                                )
                                if (isSelected) {
                                    Text(
                                        text = "Selected",
                                        color = LiveMint,
                                        fontWeight = FontWeight.ExtraBold,
                                    )
                                }
                            }
                        }
                    }
                }
            }
        },
        confirmButton = {
            if (selectedMember != null) {
                OutlinedButton(
                    onClick = { onSelectMember(null) },
                    border = BorderStroke(1.dp, GoldSoft),
                    modifier = Modifier.height(48.dp),
                ) {
                    Text("Show All", color = GoldPrimary)
                }
            }
        },
        dismissButton = {
            TextButton(
                onClick = onDismiss,
                modifier = Modifier.height(48.dp),
            ) {
                Text("Close", color = MutedIceBlue)
            }
        },
    )
}

@Composable
fun ResetDefaultsConfirmDialog(
    onConfirm: () -> Unit,
    onDismiss: () -> Unit,
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = NavyCard,
        titleContentColor = GoldPrimary,
        textContentColor = PureWhite,
        title = {
            Text(
                text = "Reset Firestore Data?",
                fontWeight = FontWeight.ExtraBold,
            )
        },
        text = {
            Text(
                text = "This will restore all 5 months (Nov 2026 - Mar 2027), member contributions, announcements, and group settings in Cloud Firestore back to defaults.",
                color = MutedIceBlue,
            )
        },
        confirmButton = {
            Button(
                onClick = onConfirm,
                colors = ButtonDefaults.buttonColors(
                    containerColor = DangerRed,
                    contentColor = PureWhite,
                ),
                modifier = Modifier.height(48.dp),
            ) {
                Text("Reset Defaults", fontWeight = FontWeight.Bold)
            }
        },
        dismissButton = {
            TextButton(
                onClick = onDismiss,
                modifier = Modifier.height(48.dp),
            ) {
                Text("Cancel", color = MutedIceBlue)
            }
        },
    )
}
