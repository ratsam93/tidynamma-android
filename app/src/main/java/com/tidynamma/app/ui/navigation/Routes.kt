package com.tidynamma.app.ui.navigation

object Routes {
    const val HOME             = "home"
    const val CAMERA           = "camera"
    const val CREATE_TICKET    = "create_ticket"
    const val REVIEW_TICKET    = "review_ticket"
    const val TICKET_SUBMITTED = "ticket_submitted"
    const val MY_TICKETS       = "my_tickets"
    const val TICKET_DETAIL    = "ticket_detail/{ticketId}"

    fun ticketDetail(ticketId: Long) = "ticket_detail/$ticketId"
}
