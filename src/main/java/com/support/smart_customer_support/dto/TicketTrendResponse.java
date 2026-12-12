package com.support.smart_customer_support.dto;

import java.time.LocalDate;

public record TicketTrendResponse( LocalDate date, long ticketsCreated, long ticketsResolved) {

}
