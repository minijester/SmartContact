package com.minijester.smartcontact.contact.presenter.contactDetail

import android.content.Intent
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.core.net.toUri
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import coil3.compose.AsyncImage
import com.minijester.smartcontact.R
import com.minijester.smartcontact.contact.domain.model.Contact

@Composable
fun ContactDetailScreenRoot(
    contactDetailViewModel: ContactDetailViewModel = hiltViewModel(),
    onBackClick: () -> Unit
) {
    val state by contactDetailViewModel.state.collectAsStateWithLifecycle()
    val context = LocalContext.current
    ContactDetailScreen(
        state = state,
        onAction = { action ->
            when (action) {
                is ContactDetailAction.OnBackClick -> onBackClick()
                is ContactDetailAction.OnButtonDialClick -> {
                    val intent = Intent(Intent.ACTION_DIAL, "tel:${action.phoneNumber}".toUri())
                    context.startActivity(intent)
                }

                is ContactDetailAction.OnShareIconClick -> {
                    val shareIntent = Intent().apply {
                        this.action = Intent.ACTION_SEND
                        type = "text/plain"
                        putExtra(Intent.EXTRA_SUBJECT, "Contact: ${action.contact.name}")
                        putExtra(
                            Intent.EXTRA_TEXT,
                            "Name: ${action.contact.name}\nPhone: ${action.contact.phoneNumber}"
                        )
                    }

                    context.startActivity(Intent.createChooser(shareIntent, "Share via"))
                }

                else -> Unit
            }
            contactDetailViewModel.onAction(action)
        },
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ContactDetailScreen(
    state: ContactDetailState,
    onAction: (ContactDetailAction) -> Unit,
) {
    state.contact?.let { contact ->
        Scaffold(
            topBar = {
                TopAppBar(
                    title = {
                        Text(contact.name)
                    },
                    navigationIcon = {
                        IconButton(
                            onClick = {
                                onAction(ContactDetailAction.OnBackClick)
                            }
                        ) {
                            Icon(
                                painter = painterResource(R.drawable.ic_close),
                                contentDescription = "Close"
                            )
                        }
                    },
                    actions = {
                        IconButton(
                            onClick = {
                                onAction(ContactDetailAction.OnShareIconClick(contact = contact))
                            }
                        ) {
                            Icon(
                                painter = painterResource(R.drawable.ic_share),
                                contentDescription = "Share"
                            )
                        }
                    }
                )
            },
            bottomBar = {
                Button(
                    onClick = {
                        onAction(ContactDetailAction.OnButtonDialClick(contact.phoneNumber))
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp)
                        .navigationBarsPadding(),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = Color.Black,
                        contentColor = Color.White
                    ),
                ) {
                    Text(
                        text = stringResource(R.string.button_dial, contact.name),
                        textAlign = TextAlign.Center,
                        style = MaterialTheme.typography.labelLarge,
                    )
                }
            }
        ) { paddingValues ->
            Column(
                modifier = Modifier.padding(paddingValues)
            ) {
                Row(
                    modifier = Modifier
                        .padding(16.dp)
                        .fillMaxWidth()
                        .height(IntrinsicSize.Min),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    AsyncImage(
                        model = contact.photoUri ?: R.drawable.ic_account,
                        contentDescription = "Profile picture",
                        modifier = Modifier
                            .size(48.dp)
                            .clip(CircleShape),
                        contentScale = ContentScale.Crop
                    )
                    Column(
                        modifier = Modifier
                            .fillMaxHeight()
                            .weight(1f),
                        verticalArrangement = Arrangement.Center
                    ) {
                        Text(
                            text = contact.name,
                            style = MaterialTheme.typography.titleMedium,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = contact.phoneNumber,
                            style = MaterialTheme.typography.titleMedium,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                    IconButton(
                        onClick = {
                            onAction(
                                ContactDetailAction.OnToggleFavoriteBook(
                                    contact = contact,
                                    isFavorite = !contact.isFavorite
                                )
                            )
                        }
                    ) {
                        Icon(
                            painter =
                                if (contact.isFavorite) painterResource(R.drawable.ic_star_half)
                                else painterResource(R.drawable.ic_star),
                            contentDescription = stringResource(R.string.close_hint),
                            tint = MaterialTheme.colorScheme.onSurface
                        )
                    }
                }
            }
        }
    }
}

@Preview
@Composable
fun ContactDetailScreenPreview() {
    ContactDetailScreen(
        state = ContactDetailState(
            contact = Contact(
                id = "6",
                name = "Fav3",
                phoneNumber = "0321234233",
                isFavorite = false,
                photoUri = null
            )
        ),
        onAction = {}
    )
}