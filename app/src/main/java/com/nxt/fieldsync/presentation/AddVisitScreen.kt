package com.nxt.fieldsync.presentation

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.nxt.fieldsync.R
import com.nxt.fieldsync.domain.model.VisitOutcome
import com.nxt.fieldsync.presentation.component.FieldSyncTopBar

@Composable
fun AddVisitScreen(
    state: AddVisitState,
    onBack: () -> Unit,
    onSave: (String, VisitOutcome, String) -> Unit
) {
    var shopName by remember { mutableStateOf("") }
    var note by remember { mutableStateOf("") }
    var outcome by remember { mutableStateOf<VisitOutcome?>(null) }
    var isSubmitting by remember { mutableStateOf(false) }

    LaunchedEffect(state.isSaving, state.error, state.saved) {
        if (!state.isSaving && (state.error != null || state.saved)) {
            isSubmitting = false
        }
    }

    val submitVisit = remember(shopName, outcome, note) {
        {
            if (!isSubmitting && !state.isSaving) {
                outcome?.let {
                    isSubmitting = true
                    onSave(shopName, it, note)
                }
            }
        }
    }

    Scaffold(
        topBar = {
            FieldSyncTopBar(
                title = stringResource(R.string.add_visit_title),
                onBack = onBack
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(horizontal = 20.dp, vertical = 16.dp),
            verticalArrangement = Arrangement.spacedBy(18.dp)
        ) {
            Text(
                stringResource(R.string.record_visit_title),
                style = MaterialTheme.typography.headlineSmall,
                fontWeight = FontWeight.Bold
            )
            OutlinedTextField(
                value = shopName,
                onValueChange = { shopName = it },
                label = { Text(stringResource(R.string.shop_name_required)) },
                placeholder = { Text(stringResource(R.string.shop_name_example)) },
                singleLine = true,
                isError = state.error != null && shopName.isBlank(),
                modifier = Modifier.fillMaxWidth()
            )
            Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text(stringResource(R.string.outcome_required), style = MaterialTheme.typography.titleSmall)
                VisitOutcome.entries.forEach { option ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .selectable(
                                selected = outcome == option,
                                onClick = { outcome = option },
                                role = Role.RadioButton
                            ),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        RadioButton(selected = outcome == option, onClick = null)
                        Text(
                            option.displayName(),
                            modifier = Modifier.padding(start = 4.dp),
                            style = MaterialTheme.typography.bodyLarge
                        )
                    }
                }
            }
            OutlinedTextField(
                value = note,
                onValueChange = { note = it },
                label = { Text(stringResource(R.string.visit_note_optional)) },
                placeholder = { Text(stringResource(R.string.visit_note_hint)) },
                minLines = 3,
                modifier = Modifier.fillMaxWidth()
            )
            state.error?.let { message ->
                Text(message, color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodyMedium)
            }
            Spacer(Modifier.weight(1f))
            Button(
                onClick = submitVisit,
                enabled = shopName.isNotBlank() && outcome != null && !state.isSaving && !isSubmitting,
                modifier = Modifier.fillMaxWidth().height(54.dp),
                shape = RoundedCornerShape(14.dp)
            ) {
                if (state.isSaving) {
                    CircularProgressIndicator(modifier = Modifier.size(20.dp), strokeWidth = 2.dp)
                    Spacer(Modifier.width(10.dp))
                }
                Text(stringResource(R.string.save_visit))
            }
        }
    }
}

@Composable
private fun VisitOutcome.displayName(): String = when (this) {
    VisitOutcome.SUCCESSFUL -> stringResource(R.string.outcome_successful)
    VisitOutcome.NOT_AVAILABLE -> stringResource(R.string.outcome_not_available)
    VisitOutcome.FOLLOW_UP_REQUIRED -> stringResource(R.string.outcome_follow_up_required)
}
