package com.minijester.smartcontact.contact.presenter.contacts

import androidx.annotation.VisibleForTesting
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.minijester.smartcontact.contact.domain.model.Contact
import com.minijester.smartcontact.contact.domain.usecase.GetContactListUseCase
import com.minijester.smartcontact.contact.domain.usecase.UpdateFavoriteContactStatusUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.FlowPreview
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.debounce
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.flow.onStart
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
@OptIn(FlowPreview::class)
class ContactsViewmodel @Inject constructor(
    private val getContactListUseCase: GetContactListUseCase,
    private val updateFavoriteContactStatusUseCase: UpdateFavoriteContactStatusUseCase
) : ViewModel() {
    private var cachedContacts = emptyList<Contact>()
    private val _state = MutableStateFlow(ContactsState())
    val state = _state
        .onStart {
            if (cachedContacts.isEmpty()) {
                _state.update {
                    it.copy(isLoading = true)
                }
                getContactList()
            }
            observeSearchQuery()
        }
        .stateIn(
            viewModelScope,
            SharingStarted.WhileSubscribed(5000L),
            _state.value
        )

    fun onAction(action: ContactsAction) {
        when (action) {
            is ContactsAction.OnSearchQueryChange -> {
                _state.update {
                    it.copy(searchQuery = action.query)
                }
            }

            is ContactsAction.OnToggleFavoriteBook -> {
                viewModelScope.launch {
                    updateFavoriteContactStatusUseCase(action.contact, action.isFavorite)
                    getContactList()
                }
            }

            is ContactsAction.OnContactClick -> {}

            is ContactsAction.OnTabSelected -> {
                _state.update {
                    it.copy(selectedTabIndex = action.index)
                }
            }
        }
    }

    private suspend fun getContactList() {
        cachedContacts = getContactListUseCase()
        _state.update {
            it.copy(
                isLoading = false,
                contacts = cachedContacts,
                favoriteContacts = cachedContacts.filter { contact ->
                    contact.isFavorite
                }.toMutableList()
            )
        }
    }

    @VisibleForTesting
    private fun observeSearchQuery() {
        state
            .map { it.searchQuery }
            .distinctUntilChanged()
            .debounce(500L)
            .onEach { query ->
                when {
                    query.isBlank() -> {
                        _state.update {
                            it.copy(
                                errorMessage = null,
                                contacts = cachedContacts
                            )
                        }
                    }

                    else -> {
                        val searchContacts = cachedContacts.filter {
                            it.name.contains(query, ignoreCase = true)
                        }
                        _state.update {
                            it.copy(
                                errorMessage =
                                    if (searchContacts.isEmpty()) "e"
                                    else null,
                                contacts = searchContacts
                            )
                        }
                    }
                }
            }
            .launchIn(viewModelScope)
    }
}