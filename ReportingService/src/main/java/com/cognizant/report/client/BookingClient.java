package com.cognizant.report.client;

import com.cognizant.report.dto.BookingDTO;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import java.util.List;

@FeignClient(name = "tourismgov-app")
public interface BookingClient {
    @GetMapping("/tourismgov/v1/bookings")
    List<BookingDTO> getAllBookings();
}
