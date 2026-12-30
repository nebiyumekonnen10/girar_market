package org.yearup.controllers;

import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;
import org.yearup.models.dto.PosOrderDto;
import org.yearup.service.PosOrderService;

import java.util.List;

@RestController
@RequestMapping("/pos/orders")
@PreAuthorize("hasRole('ADMIN')")
public class PosOrderController {

    private final PosOrderService posOrderService;

    public PosOrderController(
            PosOrderService posOrderService) {

        this.posOrderService = posOrderService;
    }

    @GetMapping
    public List<PosOrderDto> getOrders() {

        return posOrderService.getAllOrders();
    }

    @GetMapping("/{id}")
    public PosOrderDto getOrder(
            @PathVariable("id") int orderId) {

        return posOrderService.getOrder(orderId)
                .orElseThrow(() ->
                        new ResponseStatusException(
                                HttpStatus.NOT_FOUND,
                                "Order not found."));
    }
}
