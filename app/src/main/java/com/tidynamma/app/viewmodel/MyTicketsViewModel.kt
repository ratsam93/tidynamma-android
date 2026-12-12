package com.tidynamma.app.viewmodel

import androidx.lifecycle.ViewModel
import com.tidynamma.app.data.repository.TicketRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject

@HiltViewModel
class MyTicketsViewModel @Inject constructor(
    ticketRepository: TicketRepository
) : ViewModel() {
    val tickets = ticketRepository.getAllTickets()
}
