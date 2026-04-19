package com.sakshi.ecommerce.controller;

import com.sakshi.ecommerce.entity.Cart;
import com.sakshi.ecommerce.entity.Order;
import com.sakshi.ecommerce.repository.CartRepository;
import com.sakshi.ecommerce.repository.OrderRepository;
import com.sakshi.ecommerce.repository.ProductRepository;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/orders")
public class OrderController {

    private final OrderRepository orderRepository;
    private final CartRepository cartRepository;
    private final ProductRepository productRepository;

    public OrderController(OrderRepository orderRepository, CartRepository cartRepository, ProductRepository productRepository){
        this.orderRepository = orderRepository;
        this.cartRepository = cartRepository;
        this.productRepository = productRepository;
    }

    //Place Order
    @PostMapping("/place/{cartId}")
    public Order placeOrder(@PathVariable Long cartId){

        Cart cart = cartRepository.findById(cartId)
                .orElseThrow(() -> new RuntimeException("Cart not found"));

        if (cart.getItems().isEmpty()) {
            throw new RuntimeException("Cart is empty");
        }

        double total = 0;

        for (var item : cart.getItems()) {

            var product = item.getProduct();

            //Check stock
            if (product.getQuantity() < item.getQuantity()) {
                throw new RuntimeException(product.getName() + " out of stock");
            }

            //Reduce quantity
            product.setQuantity(product.getQuantity() - item.getQuantity());

            // Save updated product
            productRepository.save(product);

            // Calculate total
            total += product.getPrice() * item.getQuantity();
        }

        Order order = new Order();
        order.setUserId(cart.getUserId());
        order.setItems(new java.util.ArrayList<>(cart.getItems()));
        order.setTotalAmount(total);
        order.setStatus("Placed");

        // Clear Cart
        cart.getItems().clear();
        cartRepository.save(cart);

        return orderRepository.save(order);
    }

    //Get User Orders
    @GetMapping("/user/{userId}")
    public List<Order> getOrders(@PathVariable Long userId){
        return orderRepository.findByUserId(userId);
    }
}
