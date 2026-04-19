package com.sakshi.ecommerce.controller;

import com.sakshi.ecommerce.entity.Cart;
import com.sakshi.ecommerce.entity.CartItem;
import com.sakshi.ecommerce.entity.Product;
import com.sakshi.ecommerce.repository.CartItemRepository;
import com.sakshi.ecommerce.repository.CartRepository;
import com.sakshi.ecommerce.repository.ProductRepository;
import jdk.jfr.Registered;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.ArrayList;

@RestController
@RequestMapping("/cart")
public class CartController {
    private final CartRepository cartRepository;
    private final CartItemRepository cartItemRepository;
    private final ProductRepository productRepository;

    public CartController(CartRepository cartRepository, CartItemRepository cartItemRepository, ProductRepository productRepository){
        this.cartRepository = cartRepository;
        this.cartItemRepository = cartItemRepository;
        this.productRepository = productRepository;
    }

    //Create Cart
    @PostMapping("/{userId}")
    public Cart createCart(@PathVariable Long userId){
        Cart cart = new Cart();
        cart.setUserId(userId);
        cart.setItems(new ArrayList<>());
        return cartRepository.save(cart);
    }

    //Add to Cart
    @PostMapping("/{cartId}/add/{productId}")
    public Cart addToCart(@PathVariable Long cartId, @PathVariable Long productId){
        Cart cart = cartRepository.findById(cartId).orElseThrow(()-> new RuntimeException("Cart Not found"));
        Product product = productRepository.findById(productId).orElseThrow(()-> new RuntimeException("Product Not found"));
        CartItem item = new CartItem();
        item.setProduct(product);
        item.setQuantity(1);
        cart.getItems().add(item);
        return cartRepository.save(cart);
    }
}
