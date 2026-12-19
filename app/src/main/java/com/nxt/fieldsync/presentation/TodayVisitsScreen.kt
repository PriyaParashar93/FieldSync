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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.nxt.fieldsync.R
import com.nxt.fieldsync.domain.model.SyncStatus
import com.nxt.fieldsync.domain.model.Visit
import com.nxt.fieldsync.domain.model.VisitOutcome
import com.nxt.fieldsync.presentation.component.FieldSyncTopBar
import java.text.DateFormat
import java.util.Date

@Composable
fun TodayVisitsScreen(
    visits: List<Visit>,
    syncWarning: String? = null,
    onDismissSyncWarning: () -> Unit = {},
    onAddVisit: () -> Unit
) {
    Scaffold(
        topBar = {
            FieldSyncTopBar(
                title = stringResource(R.string.app_name),
                subtitle = stringResource(R.string.field_visits)
            )
        },
        floatingActionButton = {
            Button(onClick = onAddVisit) {
                Text(stringResource(R.string.add_visit_action))
            }
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(horizontal = 20.dp)
        ) {
            Spacer(Modifier.height(20.dp))
            Text(
                stringResource(R.string.todays_visits),
                style = MaterialTheme.typography.headlineMedium,
                fontWeight = FontWeight.Bold
            )
            Text(
                DateFormat.getDateInstance(DateFormat.FULL).format(Date()),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.padding(top = 4.dp, bottom = 20.dp)
            )
            syncWarning?.let { warning ->
                Row(
                    modifier = Modifier.padding(bottom = 16.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        warning,
                        color = MaterialTheme.colorScheme.error,
                        style = MaterialTheme.typography.bodyMedium,
                        modifier = Modifier.weight(1f)
                    )
                    TextButton(onClick = onDismissSyncWarning) {
                        Text(stringResource(R.string.dismiss))
                    }
                }
            }

            if (visits.isEmpty()) {
                EmptyVisitsState()
            } else {
                LazyColumn(
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                    modifier = Modifier.fillMaxSize()
                ) {
                    items(visits, key = Visit::id) { visit ->
                        VisitCard(visit)
                    }
                    item { Spacer(Modifier.height(88.dp)) }
                }
            }
        }
    }
}

@Composable
private fun EmptyVisitsState() {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(bottom = 48.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Surface(
            modifier = Modifier.size(72.dp),
            shape = CircleShape,
            color = MaterialTheme.colorScheme.secondaryContainer
        ) {
            Text(
                text = stringResource(R.string.empty_visits_icon),
                modifier = Modifier.padding(top = 13.dp),
                textAlign = TextAlign.Center,
                fontSize = 34.sp,
                color = MaterialTheme.colorScheme.onSecondaryContainer
            )
        }
        Spacer(Modifier.height(18.dp))
        Text(
            stringResource(R.string.empty_visits_title),
            style = MaterialTheme.typography.titleLarge,
            fontWeight = FontWeight.SemiBold
        )
        Text(
            stringResource(R.string.empty_visits_message),
            modifier = Modifier.padding(top = 8.dp),
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.Center,
            style = MaterialTheme.typography.bodyMedium
        )
    }
}

@Composable
private fun VisitCard(visit: Visit) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLow)
    ) {
        Column(Modifier.padding(16.dp)) {
            Row(verticalAlignment = Alignment.Top) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        visit.shopName,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.SemiBold
                    )
                    Text(
                        visit.outcome.displayName(),
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.padding(top = 4.dp)
                    )
                }
                SyncStatusBadge(visit.syncStatus)
            }
            if (visit.note.isNotBlank()) {
                Text(
                    visit.note,
                    style = MaterialTheme.typography.bodyMedium,
                    modifier = Modifier.padding(top = 12.dp)
                )
            }
            Text(
                DateFormat.getTimeInstance(DateFormat.SHORT).format(Date(visit.createdAt)),
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.padding(top = 12.dp)
            )
        }
    }
}

@Composable
private fun SyncStatusBadge(status: SyncStatus) {
    val (label, background, foreground) = when (status) {
        SyncStatus.PENDING -> Triple(
            stringResource(R.string.sync_status_pending),
            MaterialTheme.colorScheme.tertiaryContainer,
            MaterialTheme.colorScheme.onTertiaryContainer
        )
        SyncStatus.SYNCING -> Triple(
            stringResource(R.string.sync_status_syncing),
            MaterialTheme.colorScheme.secondaryContainer,
            MaterialTheme.colorScheme.onSecondaryContainer
        )
        SyncStatus.SYNCED -> Triple(
            stringResource(R.string.sync_status_synced),
            MaterialTheme.colorScheme.primaryContainer,
            MaterialTheme.colorScheme.onPrimaryContainer
        )
        SyncStatus.FAILED -> Triple(
            stringResource(R.string.sync_status_failed),
            MaterialTheme.colorScheme.errorContainer,
            MaterialTheme.colorScheme.onErrorContainer
        )
    }
    Surface(shape = RoundedCornerShape(50), color = background) {
        Text(
            label,
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
            style = MaterialTheme.typography.labelSmall,
            color = foreground,
            fontWeight = FontWeight.Bold
        )
    }
}

@Composable
private fun VisitOutcome.displayName(): String = when (this) {
    VisitOutcome.SUCCESSFUL -> stringResource(R.string.outcome_successful)
    VisitOutcome.NOT_AVAILABLE -> stringResource(R.string.outcome_not_available)
    VisitOutcome.FOLLOW_UP_REQUIRED -> stringResource(R.string.outcome_follow_up_required)
}
