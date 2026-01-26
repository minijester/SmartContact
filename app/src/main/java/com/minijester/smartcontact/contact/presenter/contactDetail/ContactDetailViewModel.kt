package com.minijester.smartcontact.contact.presenter.contactDetail

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.minijester.smartcontact.contact.domain.model.Contact
import com.minijester.smartcontact.contact.domain.usecase.UpdateFavoriteContactStatusUseCase
import com.minijester.smartcontact.contact.presenter.contacts.ContactsAction
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.onStart
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class ContactDetailViewModel @Inject constructor(
    savedStateHandle: SavedStateHandle,
    private val updateFavoriteContactStatusUseCase: UpdateFavoriteContactStatusUseCase
) : ViewModel() {
    private val _state = MutableStateFlow(ContactDetailState())
    val state = _state
        .onStart {
            _state.update {
                it.copy(contact = savedStateHandle["contact"])
            }
        }.stateIn(
            viewModelScope,
            SharingStarted.WhileSubscribed(),
            _state.value
        )

    fun onAction(action: ContactDetailAction) {
        when (action) {
            is ContactDetailAction.OnButtonDialClick -> {}
            is ContactDetailAction.OnBackClick -> {}
            is ContactDetailAction.OnToggleFavoriteBook -> {
                updateFavoriteContactStatus(action.contact, action.isFavorite)
            }
        }
    }

    fun updateFavoriteContactStatus(
        contact: Contact,
        isFavorite: Boolean,
    ) {
        viewModelScope.launch {
            updateFavoriteContactStatusUseCase(contact, isFavorite)
        }
    }
}