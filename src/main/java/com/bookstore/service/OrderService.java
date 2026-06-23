package com.bookstore.service;

import com.bookstore.dto.OrderItemResponseDTO;
import com.bookstore.dto.OrderResponseDTO;
import com.bookstore.dto.OrderRequest;
import com.bookstore.dto.BookResponseDTO;
import com.bookstore.entity.*;
import com.bookstore.exception.BookOutOfStockException;
import com.bookstore.exception.ResourceNotFoundException;
import com.bookstore.repository.BookRepository;
import com.bookstore.repository.OrderItemRepository;
import com.bookstore.repository.OrderRepository;
import com.bookstore.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;

@Service
@RequiredArgsConstructor
public class OrderService {

    private final OrderRepository orderRepository;
    private final OrderItemRepository orderItemRepository;
    private final BookRepository bookRepository;
    private final UserRepository userRepository;

    @Transactional
    public OrderResponseDTO createOrder(String email, OrderRequest orderRequest) {
        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));

        BigDecimal totalPrice = BigDecimal.ZERO;
        List<OrderItem> orderItems = new java.util.ArrayList<>();

        for (var itemRequest : orderRequest.items()) {
            Book book = bookRepository.findById(itemRequest.bookId())
                    .orElseThrow(() -> new ResourceNotFoundException(
                            "Book not found with id: " + itemRequest.bookId()));

            if (book.getStockQuantity() < itemRequest.quantity()) {
                throw new BookOutOfStockException(
                        "Insufficient stock for book: " + book.getTitle());
            }

            // Reduce stock
            book.setStockQuantity(book.getStockQuantity() - itemRequest.quantity());
            bookRepository.save(book);

            OrderItem orderItem = OrderItem.builder()
                    .book(book)
                    .quantity(itemRequest.quantity())
                    .price(book.getPrice())
                    .build();

            orderItems.add(orderItem);
            totalPrice = totalPrice.add(orderItem.getSubtotal());
        }

        Order order = Order.builder()
                .user(user)
                .totalPrice(totalPrice)
                .status(Order.OrderStatus.PENDING)
                .build();

        Order savedOrder = orderRepository.save(order);

        for (OrderItem item : orderItems) {
            item.setOrder(savedOrder);
            orderItemRepository.save(item);
        }

        savedOrder.setOrderItems(orderItems);
        return mapToDTO(savedOrder);
    }

    @Transactional(readOnly = true)
    public Page<OrderResponseDTO> getUserOrders(String email, Pageable pageable) {
        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));

        Page<Order> orders = orderRepository.findByUserId(user.getId(), pageable);
        List<OrderResponseDTO> dtos = orders.getContent().stream()
                .map(this::mapToDTO)
                .toList();

        return new PageImpl<>(dtos, pageable, orders.getTotalElements());
    }

    @Transactional(readOnly = true)
    public OrderResponseDTO getOrderById(Long id) {
        Order order = orderRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Order not found with id: " + id));
        return mapToDTO(order);
    }

    @Transactional
    public OrderResponseDTO updateOrderStatus(Long id, String status) {
        Order order = orderRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Order not found with id: " + id));

        try {
            order.setStatus(Order.OrderStatus.valueOf(status.toUpperCase()));
            order.setUpdatedAt(System.currentTimeMillis());
        } catch (IllegalArgumentException ex) {
            throw new IllegalArgumentException("Invalid order status: " + status);
        }

        Order updatedOrder = orderRepository.save(order);
        return mapToDTO(updatedOrder);
    }

    @Transactional
    public void cancelOrder(Long id) {
        Order order = orderRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Order not found with id: " + id));

        // Restore book stock
        for (OrderItem item : order.getOrderItems()) {
            Book book = item.getBook();
            book.setStockQuantity(book.getStockQuantity() + item.getQuantity());
            bookRepository.save(book);
        }

        order.setStatus(Order.OrderStatus.CANCELLED);
        order.setUpdatedAt(System.currentTimeMillis());
        orderRepository.save(order);
    }

    private OrderResponseDTO mapToDTO(Order order) {
        List<OrderItemResponseDTO> items = order.getOrderItems().stream()
                .map(item -> new OrderItemResponseDTO(
                        item.getId(),
                        mapBookToDTO(item.getBook()),
                        item.getQuantity(),
                        item.getPrice(),
                        item.getSubtotal()
                ))
                .toList();

        return new OrderResponseDTO(
                order.getId(),
                order.getTotalPrice(),
                order.getStatus().name(),
                items,
                order.getCreatedAt()
        );
    }

    private BookResponseDTO mapBookToDTO(Book book) {
        return new BookResponseDTO(
                book.getId(),
                book.getTitle(),
                book.getAuthor(),
                book.getGenre(),
                book.getIsbn(),
                book.getPrice(),
                book.getDescription(),
                book.getStockQuantity(),
                book.getImageUrl(),
                book.getCreatedAt(),
                book.getUpdatedAt()
        );
    }
}
