package com.example.ui.screens

import android.content.Intent
import androidx.core.net.toUri
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Call
import androidx.compose.material.icons.filled.Chat
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.core.i18n.LocalAppStrings
import com.example.data.local.entity.CaseEntity
import com.example.data.local.entity.ClientEntity
import com.example.ui.components.EmptyStateCard
import com.example.ui.components.rememberDirectCaller
import com.example.ui.theme.WhatsAppEmerald

@Composable
fun ClientsScreen(
    clients: List<ClientEntity>,
    cases: List<CaseEntity>,
    onSaveClient: (id: String?, name: String, phone: String, whatsapp: String, email: String, address: String, notes: String) -> Unit,
    onDeleteClient: (String) -> Unit,
    onOpenCase: (String) -> Unit,
    modifier: Modifier = Modifier,
) {
    val strings = LocalAppStrings.current
    val context = LocalContext.current
    val placeDirectCall = rememberDirectCaller()
    var searchQuery by remember { mutableStateOf("") }
    var editingClient by remember { mutableStateOf<ClientEntity?>(null) }
    var clientToDelete by remember { mutableStateOf<ClientEntity?>(null) }
    var showClientDialog by remember { mutableStateOf(false) }
    var expandedClientId by remember { mutableStateOf<String?>(null) }

    val casesByClient = remember(cases) { cases.filter { it.clientId != null }.groupBy { it.clientId!! } }
    val filteredClients = remember(clients, searchQuery) {
        val q = searchQuery.trim().lowercase()
        if (q.isEmpty()) clients else clients.filter {
            it.fullName.lowercase().contains(q) || it.phone.lowercase().contains(q)
        }
    }

    Box(modifier = modifier.fillMaxSize()) {
        Column(modifier = Modifier.fillMaxSize()) {
            OutlinedTextField(
                value = searchQuery,
                onValueChange = { searchQuery = it },
                placeholder = { Text(strings.searchClientsHint) },
                leadingIcon = { Icon(Icons.Filled.Search, contentDescription = null) },
                singleLine = true,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 10.dp)
                    .testTag("clients_search_input"),
            )

            if (filteredClients.isEmpty()) {
                Box(Modifier.padding(16.dp)) {
                    EmptyStateCard(icon = Icons.Filled.Person, message = strings.noDataYet)
                }
            } else {
                LazyColumn(
                    contentPadding = PaddingValues(start = 16.dp, end = 16.dp, bottom = 88.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    items(filteredClients, key = { it.id }) { client ->
                        val linkedCases = casesByClient[client.id].orEmpty()
                        val isExpanded = expandedClientId == client.id

                        Card(
                            onClick = { expandedClientId = if (isExpanded) null else client.id },
                            modifier = Modifier.fillMaxWidth(),
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                        ) {
                            Column(
                                modifier = Modifier.padding(14.dp),
                                verticalArrangement = Arrangement.spacedBy(8.dp),
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically,
                                ) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(client.fullName, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                                        Text(
                                            "${client.phone} • ${linkedCases.size} ${strings.linkedCasesCount}",
                                            style = MaterialTheme.typography.bodySmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                                        )
                                    }
                                    Row {
                                        IconButton(onClick = {
                                            editingClient = client
                                            showClientDialog = true
                                        }) {
                                            Icon(Icons.Filled.Edit, contentDescription = "Edit client")
                                        }
                                        IconButton(onClick = { clientToDelete = client }) {
                                            Icon(Icons.Filled.Delete, contentDescription = strings.delete)
                                        }
                                    }
                                }

                                if (client.address.isNotBlank()) {
                                    Text(client.address, style = MaterialTheme.typography.bodySmall)
                                }

                                // Quick Call & WhatsApp buttons (48dp height)
                                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    OutlinedButton(
                                        onClick = { placeDirectCall(client.phone) },
                                        modifier = Modifier.weight(1f).height(48.dp).testTag("call_client_${client.id}"),
                                    ) {
                                        Icon(Icons.Filled.Call, contentDescription = null, modifier = Modifier.size(18.dp))
                                        Spacer(Modifier.width(6.dp))
                                        Text(strings.callClient)
                                    }
                                    Button(
                                        onClick = {
                                            val digits = client.whatsappNumber.ifBlank { client.phone }.filter { it.isDigit() }
                                            val url = "https://wa.me/$digits"
                                            runCatching {
                                                context.startActivity(Intent(Intent.ACTION_VIEW, url.toUri()))
                                            }
                                        },
                                        colors = ButtonDefaults.buttonColors(containerColor = WhatsAppEmerald, contentColor = Color.White),
                                        modifier = Modifier.weight(1f).height(48.dp).testTag("whatsapp_client_${client.id}"),
                                    ) {
                                        Icon(Icons.Filled.Chat, contentDescription = null, modifier = Modifier.size(18.dp))
                                        Spacer(Modifier.width(6.dp))
                                        Text(strings.whatsappClient)
                                    }
                                }

                                if (isExpanded && linkedCases.isNotEmpty()) {
                                    Spacer(Modifier.height(4.dp))
                                    linkedCases.forEach { cs ->
                                        Surface(
                                            onClick = { onOpenCase(cs.id) },
                                            color = MaterialTheme.colorScheme.surfaceVariant,
                                            shape = MaterialTheme.shapes.small,
                                            modifier = Modifier.fillMaxWidth(),
                                        ) {
                                            Column(modifier = Modifier.padding(10.dp)) {
                                                Text(cs.caseTitle, style = MaterialTheme.typography.labelLarge)
                                                val ref = com.example.domain.IndiaCourtDirectory.formatCaseReference(
                                                    cs.caseType,
                                                    cs.caseNumber,
                                                    cs.caseYear,
                                                ).ifBlank { cs.cnr }
                                                Text("$ref • Next: ${com.example.core.util.AppDate.formatIsoToDisplay(cs.nextHearingDate)}", style = MaterialTheme.typography.bodySmall)
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }

        FloatingActionButton(
            onClick = {
                editingClient = null
                showClientDialog = true
            },
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .padding(16.dp)
                .testTag("add_client_fab"),
        ) {
            Icon(Icons.Filled.Add, contentDescription = strings.addClient)
        }
    }

    if (showClientDialog) {
        ClientFormDialog(
            initial = editingClient,
            onDismiss = { showClientDialog = false },
            onSave = { name, phone, whatsapp, email, address, notes ->
                onSaveClient(editingClient?.id, name, phone, whatsapp, email, address, notes)
                showClientDialog = false
            },
        )
    }

    clientToDelete?.let { target ->
        AlertDialog(
            onDismissRequest = { clientToDelete = null },
            title = { Text("Delete Client?") },
            text = { Text("Are you sure you want to remove \"${target.fullName}\"?") },
            confirmButton = {
                Button(
                    onClick = {
                        onDeleteClient(target.id)
                        clientToDelete = null
                    },
                ) { Text(strings.delete) }
            },
            dismissButton = {
                TextButton(onClick = { clientToDelete = null }) { Text(strings.cancel) }
            },
        )
    }
}

@Composable
private fun ClientFormDialog(
    initial: ClientEntity?,
    onDismiss: () -> Unit,
    onSave: (name: String, phone: String, whatsapp: String, email: String, address: String, notes: String) -> Unit,
) {
    val strings = LocalAppStrings.current
    var name by remember { mutableStateOf(initial?.fullName.orEmpty()) }
    var phone by remember { mutableStateOf(initial?.phone.orEmpty()) }
    var whatsapp by remember { mutableStateOf(initial?.whatsappNumber.orEmpty()) }
    var email by remember { mutableStateOf(initial?.email.orEmpty()) }
    var address by remember { mutableStateOf(initial?.address.orEmpty()) }
    var notes by remember { mutableStateOf(initial?.notes.orEmpty()) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(if (initial == null) strings.addClient else "Edit Client") },
        text = {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it },
                    label = { Text("Client Name") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth().testTag("client_name_input"),
                )
                OutlinedTextField(
                    value = phone,
                    onValueChange = { phone = it },
                    label = { Text("Phone Number") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth().testTag("client_phone_input"),
                )
                OutlinedTextField(
                    value = whatsapp,
                    onValueChange = { whatsapp = it },
                    label = { Text("WhatsApp Number (with 91)") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth(),
                )
                OutlinedTextField(
                    value = email,
                    onValueChange = { email = it },
                    label = { Text("Email (Optional)") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth(),
                )
                OutlinedTextField(
                    value = address,
                    onValueChange = { address = it },
                    label = { Text("Address") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth(),
                )
                OutlinedTextField(
                    value = notes,
                    onValueChange = { notes = it },
                    label = { Text("Notes") },
                    modifier = Modifier.fillMaxWidth(),
                )
            }
        },
        confirmButton = {
            Button(
                onClick = { onSave(name.trim(), phone.trim(), whatsapp.trim(), email.trim(), address.trim(), notes.trim()) },
                enabled = name.isNotBlank() && phone.isNotBlank(),
                modifier = Modifier.testTag("save_client_button"),
            ) {
                Text(strings.save)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text(strings.cancel) }
        },
    )
}
