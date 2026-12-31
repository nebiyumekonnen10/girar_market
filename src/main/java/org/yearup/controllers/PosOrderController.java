package org.yearup.controllers;

import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;
import org.yearup.models.User;
import org.yearup.models.dto.PosOrderDto;
import org.yearup.models.dto.OrderStatusUpdateDto;
import org.yearup.service.PosOrderService;
import org.yearup.service.UserService;

import java.security.Principal;
import java.util.List;

@RestController
@RequestMapping("/pos/orders")
@PreAuthorize("hasRole('ADMIN')")
public class PosOrderController {

    private final PosOrderService posOrderService;
    private final UserService userService;

    public PosOrderController(
            PosOrderService posOrderService,
            UserService userService) {

        this.posOrderService = posOrderService;
        this.userService = userService;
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

    @PatchMapping("/{id}/status")
    public PosOrderDto updateStatus(
            @PathVariable("id") int orderId,
            @Valid @RequestBody OrderStatusUpdateDto request,
            Principal principal) {

        if (principal == null) {
            throw new ResponseStatusException(
                    HttpStatus.UNAUTHORIZED,
                    "Authentication required.");
        }

        User employee = userService.getByUserName(
                principal.getName());

        if (employee == null) {
            throw new ResponseStatusException(
                    HttpStatus.UNAUTHORIZED,
                    "Employee account not found.");
        }

        try {
            return posOrderService.updateStatus(
                            orderId,
                            request.status(),
                            employee.getId())
                    .orElseThrow(() ->
                            new ResponseStatusException(
                                    HttpStatus.NOT_FOUND,
                                    "Order not found."));

        } catch (PosOrderService.StatusConflictException e) {

            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    e.getMessage());
        }
    }
}
