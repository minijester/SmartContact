package com.minijester.smartcontact.contact.presenter.contactDetail

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.navigation.toRoute
import com.minijester.smartcontact.app.Route
import com.minijester.smartcontact.contact.domain.model.Contact
import com.minijester.smartcontact.contact.domain.usecase.GetContactDetailUseCase
import com.minijester.smartcontact.contact.domain.usecase.UpdateFavoriteContactStatusUseCase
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
    private val getContactDetailUseCase: GetContactDetailUseCase,
    private val updateFavoriteContactStatusUseCase: UpdateFavoriteContactStatusUseCase
) : ViewModel() {
    private val _state = MutableStateFlow(ContactDetailState())
    private val contactId = savedStateHandle.toRoute<Route.ContactDetail>().contactId
    val state = _state
        .onStart {
            fetchContactDetail()
        }.stateIn(
            viewModelScope,
            SharingStarted.WhileSubscribed(),
            _state.value
        )

    fun onAction(action: ContactDetailAction) {
        when (action) {
            is ContactDetailAction.OnToggleFavoriteBook -> {
                updateFavoriteContactStatus(action.contact, action.isFavorite)
            }

            else -> {}
        }
    }

    fun fetchContactDetail() {
        viewModelScope.launch {
            val contact = getContactDetailUseCase(contactId)
            _state.update {
                it.copy(contact = contact)
            }
        }
    }

    fun updateFavoriteContactStatus(
        contact: Contact,
        isFavorite: Boolean,
    ) {
        viewModelScope.launch {
            updateFavoriteContactStatusUseCase(contact, isFavorite)
            fetchContactDetail()
        }
    }
}