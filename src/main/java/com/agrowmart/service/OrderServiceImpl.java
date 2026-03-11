
package com.agrowmart.service;

import com.agrowmart.admin_orders_management.AdminOrderDetailDTO;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.http.MediaType;
import com.agrowmart.admin_orders_management.AdminOrderOverviewDTO;
import com.agrowmart.admin_orders_management.AdminOrderStatusUpdateDTO;
import com.agrowmart.admin_orders_management.CustomerSummaryDTO;
import com.agrowmart.admin_orders_management.MerchantSummaryDTO;
import com.agrowmart.admin_orders_management.OrderItemSummaryDTO;
import com.agrowmart.admin_orders_management.StatusHistorySummaryDTO;
import com.agrowmart.dto.auth.order.*;
import com.agrowmart.entity.*;
import com.agrowmart.entity.Product.ProductStatus;
import com.agrowmart.entity.AgriProduct.BaseAgriProduct;
import com.agrowmart.entity.customer.Customer;
import com.agrowmart.entity.customer.CustomerAddress;
import com.agrowmart.entity.order.*;
import com.agrowmart.entity.order.Order.OrderStatus;
import com.agrowmart.enums.DeliveryMode;
import com.agrowmart.enums.VendorAcceptThenCancelReason;
import com.agrowmart.enums.VendorCancelReason;
import com.agrowmart.exception.AuthExceptions.AuthenticationFailedException;
import com.agrowmart.exception.AuthExceptions.BusinessValidationException;
import com.agrowmart.exception.ForbiddenException;
import com.agrowmart.exception.ResourceNotFoundException;
import com.agrowmart.repository.*;
import com.agrowmart.entity.customer.Cart;
import com.agrowmart.entity.customer.CartItem;
import com.agrowmart.repository.customer.CartRepository;

import org.hibernate.Hibernate;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;


import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.io.IOException;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.*;
import java.util.stream.Collectors;
@Service
public class OrderServiceImpl implements OrderService {

	private static final Logger log = LoggerFactory.getLogger(OrderServiceImpl.class);
	
	
    private final OrderWebSocketService orderWebSocketService;
    private final OrderRepository orderRepository;
    private final OrderItemRepository orderItemRepository;
    private final OrderStatusHistoryRepository statusHistoryRepository;
    private final UserRepository userRepository;
    private final ProductRepository productRepository;
    private final VegetableDetailRepository vegetableDetailRepository;
    private final DairyDetailRepository dairyDetailRepository;
    private final MeatDetailRepository meatDetailRepository;
    private final WomenProductRepository womenProductRepository;
    private final OfferRepository offerRepository;
    private final OfferUsageRepository offerUsageRepository;
    private final NotificationService notificationService;
    private final CartRepository cartRepository;
    private final AgriProductRepository agriProductRepository;
    private final CloudinaryService cloudinaryService;

    private final ShopRepository shopRepository;
 
    public OrderServiceImpl(
            OrderRepository orderRepository,
            OrderItemRepository orderItemRepository,
            OrderStatusHistoryRepository statusHistoryRepository,
            UserRepository userRepository,
            ProductRepository productRepository,
            VegetableDetailRepository vegetableDetailRepository,
            DairyDetailRepository dairyDetailRepository,
            MeatDetailRepository meatDetailRepository,
            WomenProductRepository womenProductRepository,
            OfferRepository offerRepository,
            OfferUsageRepository offerUsageRepository,
            NotificationService notificationService,
            OrderWebSocketService  orderWebSocketService,
            CartRepository cartRepository,
            AgriProductRepository agriProductRepository,
            CloudinaryService cloudinaryService,
            ShopRepository shopRepository   // ← ADD THIS
    		) {
        this.orderRepository = orderRepository;
        this.orderItemRepository = orderItemRepository;
        this.statusHistoryRepository = statusHistoryRepository;
        this.userRepository = userRepository;
        this.productRepository = productRepository;
        this.vegetableDetailRepository = vegetableDetailRepository;
        this.dairyDetailRepository = dairyDetailRepository;
        this.meatDetailRepository = meatDetailRepository;
        this.womenProductRepository = womenProductRepository;
        this.offerRepository = offerRepository;
        this.offerUsageRepository = offerUsageRepository;
        this.notificationService = notificationService;
        this.orderWebSocketService=orderWebSocketService;
        this.cartRepository = cartRepository;
        this.agriProductRepository = agriProductRepository;
        this.shopRepository = shopRepository;
        this.cloudinaryService =cloudinaryService;
        
    }

//------------  Single order code 
  //  @Override
  //  @Transactional
//    public OrderResponseDTO createOrder(Customer customer, OrderRequestDTO request) {
//        User merchant = userRepository.findById(request.merchantId())
//                .orElseThrow(() -> new ResourceNotFoundException("Merchant (vendor) not found"));
//
//        Order order = new Order();
//        order.setCustomer(customer);
//        order.setMerchant(merchant);
//        order.setPaymentMode(request.paymentMode());
//        order.setDeliveryMode(request.deliveryMode() != null ? request.deliveryMode() : DeliveryMode.SELF_DELIVERY);
//        order.setPaymentStatus("PENDING");
//        order.setSettlementStatus("PENDING");
//
//        // Scheduling logic
//        if (request.scheduledDate() != null && request.scheduledDate().isAfter(LocalDate.now())) {
//            order.setScheduled(true);
//            order.setScheduledDate(request.scheduledDate());
//            order.setScheduledSlot(request.scheduledSlot());
//            order.setStatus(Order.OrderStatus.SCHEDULED);
//        } else {
//            order.setStatus(Order.OrderStatus.PENDING);
//        }
//
//        order.setCreatedAt(LocalDateTime.now());
//        order.setUpdatedAt(LocalDateTime.now());
//
//        BigDecimal subtotal = BigDecimal.ZERO;
//
//        for (OrderItemRequestDTO reqItem : request.items()) {
//            Long productId = reqItem.productId();
//            Product normalProduct = productRepository.findById(productId).orElse(null);
//            WomenProduct womenProduct = null;
//            BigDecimal price;
//            double availableStock;
//            String productType = null;
//
//            if (normalProduct != null) {
//                productType = "NORMAL";
//                price = getProductPrice(normalProduct);
//                availableStock = normalProduct.getStockQuantity() != null ? normalProduct.getStockQuantity() : 0.0;
//            } else {
//                womenProduct = womenProductRepository.findById(productId).orElse(null);
//                if (womenProduct == null) {
//                    throw new ResourceNotFoundException("Product not found with ID: " + productId);
//                }
//                productType = "WOMEN";
//                price = womenProduct.getMinPrice();
//                availableStock = womenProduct.getStock() != null ? womenProduct.getStock() : 0;
//            }
//
//            if (availableStock < reqItem.quantity()) {
//                String name = normalProduct != null ? normalProduct.getProductName() :
//                        (womenProduct != null ? womenProduct.getName() : "Unknown");
//                throw new IllegalStateException("Not enough stock for: " + name);
//            }
//
//            BigDecimal itemTotal = price.multiply(BigDecimal.valueOf(reqItem.quantity()));
//            OrderItem orderItem = new OrderItem();
//            orderItem.setOrder(order);
//            orderItem.setQuantity(reqItem.quantity());
//            orderItem.setPricePerUnit(price);
//            orderItem.setTotalPrice(itemTotal);
//
//            if ("NORMAL".equals(productType)) {
//                orderItem.setProduct(normalProduct);
//                normalProduct.updateStock(reqItem.quantity());
//                productRepository.save(normalProduct);
//            } else {
//                orderItem.setWomenProduct(womenProduct);
//                womenProduct.setStock(womenProduct.getStock() - reqItem.quantity());
//                womenProductRepository.save(womenProduct);
//            }
//
//            order.getItems().add(orderItem);
//            subtotal = subtotal.add(itemTotal);
//        }
//
//        order.setSubtotal(subtotal);
//
//        // Promo code logic
//        BigDecimal discount = BigDecimal.ZERO;
//        String appliedOfferCode = null;
//        if (request.promoCode() != null && !request.promoCode().trim().isBlank()) {
//            String code = request.promoCode().trim().toUpperCase();
//            Offer offer = offerRepository.findActiveOfferByCodeAndMerchant(code, merchant.getId(), LocalDate.now())
//                    .orElse(null);
//            if (offer != null && isOfferApplicable(offer, customer, merchant, subtotal)) {
//                if (offerUsageRepository.existsByCustomerAndOffer(customer, offer)) {
//                    throw new IllegalStateException("Coupon already used");
//                }
//                discount = calculateDiscount(offer, subtotal);
//                appliedOfferCode = offer.getCode();
//                OfferUsage usage = new OfferUsage();
//                usage.setCustomer(customer);
//                usage.setOffer(offer);
//                usage.setOrder(order);
//                offerUsageRepository.save(usage);
//            }
//        }
//
//        order.setDiscountAmount(discount);
//        order.setPromoCode(appliedOfferCode);
//
//        BigDecimal afterDiscount = subtotal.subtract(discount);
//        BigDecimal deliveryCharge = afterDiscount.compareTo(BigDecimal.valueOf(100)) < 0
//                ? BigDecimal.valueOf(25) : BigDecimal.ZERO;
//
//        order.setDeliveryCharge(deliveryCharge);
//        order.setTotalPrice(afterDiscount.add(deliveryCharge));
//
//     // ──────────────────────────────────────────────
//        // IMPORTANT: Validate and set delivery address
//        // ──────────────────────────────────────────────
//        if (request.deliveryAddressId() == null) {
//            throw new IllegalArgumentException("Delivery address ID is required");
//        }
//
//        Hibernate.initialize(customer.getAddresses());
//        CustomerAddress deliveryAddress = customer.getAddresses().stream()
//                .filter(addr -> addr.getId().equals(request.deliveryAddressId()))
//                .findFirst()
//                .orElseThrow(() -> new IllegalArgumentException(
//                        "Invalid or unauthorized delivery address ID: " + request.deliveryAddressId()
//                ));
//
//        // Set it now - guaranteed not null
//        order.setDeliveryAddress(deliveryAddress);
//        order = orderRepository.save(order);
//        addStatusHistory(order, order.getStatus().name());
//        
//        
//        
//        // Notify vendor (merchant)
//        notificationService.sendNotification(
//                merchant.getId(),
//                "New Order Received",
//                "Order #" + order.getId() + " | ₹" + order.getTotalPrice() + " | " + order.getPaymentMode(),
//                Map.of("type", "new_order", "orderId", order.getId())
//        );
//        notifyOrderUpdate(order, "New order placed!", "NEW_ORDER");
//        
//  
//        return mapToResponse(order);
//    }
//    
//  
    @Override
    @Transactional
    public OrderResponseDTO createOrder(Customer customer, OrderRequestDTO request) {
        // Validate common address
    	if (customer == null) {
            throw new AuthenticationFailedException("Customer must be authenticated");
        }

        if (request.deliveryAddressId() == null) {
            throw new BusinessValidationException("Delivery address ID is required");
        }
        Hibernate.initialize(customer.getAddresses());
        CustomerAddress deliveryAddress = customer.getAddresses().stream()
                .filter(addr -> addr.getId().equals(request.deliveryAddressId()))
                .findFirst()
                .orElseThrow(() -> new BusinessValidationException(
                        "Invalid delivery address ID: " + request.deliveryAddressId()
                ));

        Order createdOrder; // We'll return this one

        // Case 1: Single vendor (old format)
        if (request.merchantId() != null && request.items() != null && !request.items().isEmpty()) {
            createdOrder = createSingleVendorOrder(customer, request.merchantId(), request.items(), request, deliveryAddress);
        } 
        // Case 2: Multi-vendor (new format)
        else if (request.vendorGroups() != null && !request.vendorGroups().isEmpty()) {
            List<Order> allOrders = new ArrayList<>();
            for (var group : request.vendorGroups()) {
                Order multiOrder = createSingleVendorOrder(customer, group.merchantId(), group.items(), request, deliveryAddress);
                allOrders.add(multiOrder);
            }
            // Return the first created order (or you can change to return a summary)
            createdOrder = allOrders.get(0);
        } 
        else {
            throw new BusinessValidationException("Either merchantId+items or vendorGroups must be provided");
        }

        return mapToResponse(createdOrder);
    }

    // Helper method (same as before, but now reusable)
    @Transactional
    private Order createSingleVendorOrder(Customer customer, Long merchantId, List<OrderItemRequestDTO> items,
                                          OrderRequestDTO request, CustomerAddress deliveryAddress) {
        User merchant = userRepository.findById(merchantId)
                .orElseThrow(() -> new ResourceNotFoundException("Merchant not found"));

        Order order = new Order();
        order.setCustomer(customer);
        order.setMerchant(merchant);
        order.setPaymentMode(request.paymentMode());
        order.setDeliveryMode(request.deliveryMode());
        order.setDeliveryAddress(deliveryAddress);
        order.setPaymentStatus("PENDING");
        order.setSettlementStatus("PENDING");

        // Scheduling
        if (request.scheduledDate() != null && request.scheduledDate().isAfter(LocalDate.now())) {
            order.setScheduled(true);
            order.setScheduledDate(request.scheduledDate());
            order.setScheduledSlot(request.scheduledSlot());
            order.setStatus(Order.OrderStatus.SCHEDULED);
        } else {
            order.setStatus(Order.OrderStatus.PENDING);
        }

        order.setCreatedAt(LocalDateTime.now());
        order.setUpdatedAt(LocalDateTime.now());

        BigDecimal subtotal = BigDecimal.ZERO;

        // Process items for this vendor
//        for (OrderItemRequestDTO reqItem : items) {
//            Long productId = reqItem.productId();
//            Product normalProduct = productRepository.findById(productId).orElse(null);
//            WomenProduct womenProduct = null;
//            BigDecimal price;
//            double availableStock;
//            String productType = null;
//
//            if (normalProduct != null) {
//                productType = "NORMAL";
//                price = getProductPrice(normalProduct);
//                availableStock = normalProduct.getStockQuantity() != null ? normalProduct.getStockQuantity() : 0.0;
//            } else {
//                womenProduct = womenProductRepository.findById(productId).orElse(null);
//                if (womenProduct == null) {
//                    throw new ResourceNotFoundException("Product not found with ID: " + productId);
//                }
//                productType = "WOMEN";
//                price = womenProduct.getMinPrice();
//                availableStock = womenProduct.getStock() != null ? womenProduct.getStock() : 0;
//            }
//
//            if (availableStock < reqItem.quantity()) {
//                String name = normalProduct != null ? normalProduct.getProductName() :
//                        (womenProduct != null ? womenProduct.getName() : "Unknown");
//                throw new IllegalStateException("Not enough stock for: " + name);
//            }
//
//            BigDecimal itemTotal = price.multiply(BigDecimal.valueOf(reqItem.quantity()));
//            OrderItem orderItem = new OrderItem();
//            orderItem.setOrder(order);
//            orderItem.setQuantity(reqItem.quantity());
//            orderItem.setPricePerUnit(price);
//            orderItem.setTotalPrice(itemTotal);
//
//            if ("NORMAL".equals(productType)) {
//                orderItem.setProduct(normalProduct);
//                normalProduct.updateStock(reqItem.quantity());
//                productRepository.save(normalProduct);
//            } else {
//                orderItem.setWomenProduct(womenProduct);
//                womenProduct.setStock(womenProduct.getStock() - reqItem.quantity());
//                womenProductRepository.save(womenProduct);
//            }
//
//            order.getItems().add(orderItem);
//            subtotal = subtotal.add(itemTotal);
//        }
        
        //21 Jan 
     // Process items for this vendor
//        for (OrderItemRequestDTO reqItem : items) {
//
//            Long productId = reqItem.productId();
//
//            BigDecimal price;
//            double availableStock;
//            String productType;
//            
//         // Try normal product
//            Product normalProduct =
//            	    productRepository
//            	        .findByIdAndMerchantIdAndStatusAndApprovalStatus(
//            	            productId,
//            	            merchantId,
//            	            ProductStatus.ACTIVE,
//            	            ApprovalStatus.APPROVED
//            	        )
//            	        .orElse(null);
//
//            WomenProduct womenProduct = null;
//            BaseAgriProduct agriProduct = null;
//            if (normalProduct != null) {
//
//                // ✅ NORMAL PRODUCT (SAFE)
//                productType = "NORMAL";
//                price = getProductPrice(normalProduct);
//                availableStock = normalProduct.getStockQuantity() != null
//                        ? normalProduct.getStockQuantity()
//                        : 0.0;
//
//            } else {
//            	
//            	// restore logic 
//            	womenProduct =
//            		    womenProductRepository
//            		        .findByIdAndSeller_IdAndStatusAndApprovalStatus(
//            		            productId,
//            		            merchantId,
//            		            ProductStatus.ACTIVE,
//            		            ApprovalStatus.APPROVED
//            		        )
//            		        .orElseThrow(() ->
//            		            new ForbiddenException(
//            		                "Product is not approved / not active / deleted / does not belong to this merchant"
//            		            )
//            		        );
//
//              
//                productType = "WOMEN";
//                price = womenProduct.getMinPrice();
//                availableStock = womenProduct.getStock() != null
//                        ? womenProduct.getStock()
//                        : 0;
//            }
        for (OrderItemRequestDTO reqItem : items) {
            Long productId = reqItem.productId();
            BigDecimal price;
            double availableStock;
            String productType;

            // Try normal product
            Product normalProduct = productRepository
                    .findByIdAndMerchantIdAndStatusAndApprovalStatus(
                            productId,
                            merchantId,
                            ProductStatus.ACTIVE,
                            ApprovalStatus.APPROVED
                    )
                    .orElse(null);

            WomenProduct womenProduct = null;
            BaseAgriProduct agriProduct = null;

            if (normalProduct != null) {
                productType = "NORMAL";
                price = getProductPrice(normalProduct);
                availableStock = normalProduct.getStockQuantity() != null ? normalProduct.getStockQuantity() : 0.0;
            } else {
                // Try women product
                womenProduct = womenProductRepository
                        .findByIdAndSeller_IdAndStatusAndApprovalStatus(
                                productId,
                                merchantId,
                                ProductStatus.ACTIVE,
                                ApprovalStatus.APPROVED
                        )
                        .orElse(null);

                if (womenProduct != null) {
                    productType = "WOMEN";
                    price = womenProduct.getMinPrice();
                    availableStock = womenProduct.getStock() != null ? womenProduct.getStock() : 0.0;
                } else {
                    // Try agri product
                    agriProduct = agriProductRepository.findById(productId).orElse(null);
                    if (agriProduct != null && agriProduct.getVendor().getId().equals(merchantId)) {
                        productType = "AGRI";
                        price = agriProduct.getAgriprice();
                        availableStock = agriProduct.getAgriquantity() != null ? agriProduct.getAgriquantity() : 0.0;
                    } else {
                        throw new ResourceNotFoundException("Product not found or not approved/active for this merchant");
                    }
                }
            }

            // ✅ STOCK CHECK
            if (availableStock < reqItem.quantity()) {
                String name = normalProduct != null
                        ? normalProduct.getProductName()
                        : womenProduct.getName();
                throw new BusinessValidationException("Not enough stock for: " + name);
            }

            BigDecimal itemTotal =
                    price.multiply(BigDecimal.valueOf(reqItem.quantity()));

            OrderItem orderItem = new OrderItem();
            orderItem.setOrder(order);
            orderItem.setQuantity(reqItem.quantity());
            orderItem.setPricePerUnit(price);
            orderItem.setTotalPrice(itemTotal);
//
//            if ("NORMAL".equals(productType)) {
//                orderItem.setProduct(normalProduct);
//                normalProduct.updateStock(reqItem.quantity());
//                productRepository.save(normalProduct);
//            } else {
//                orderItem.setWomenProduct(womenProduct);
//                womenProduct.setStock(womenProduct.getStock() - reqItem.quantity());
//                womenProductRepository.save(womenProduct);
//            }

         // Attach correct product & reduce stock
            if ("NORMAL".equals(productType)) {
                orderItem.setProduct(normalProduct);
                normalProduct.updateStock(reqItem.quantity());
                productRepository.save(normalProduct);
            } else if ("WOMEN".equals(productType)) {
                orderItem.setWomenProduct(womenProduct);
                womenProduct.setStock(womenProduct.getStock() - reqItem.quantity());
                womenProductRepository.save(womenProduct);
            } else if ("AGRI".equals(productType)) {
                orderItem.setAgriProduct(agriProduct);
                agriProduct.setAgriquantity(agriProduct.getAgriquantity() - reqItem.quantity());
                agriProductRepository.save(agriProduct);
            }
            
            order.getItems().add(orderItem);
            subtotal = subtotal.add(itemTotal);
        }


//
        order.setSubtotal(subtotal);

        // Promo code & discount (per order)
        BigDecimal discount = BigDecimal.ZERO;
        String appliedOfferCode = null;
        if (request.promoCode() != null && !request.promoCode().trim().isBlank()) {
            String code = request.promoCode().trim().toUpperCase();
            Offer offer = offerRepository.findActiveOfferByCodeAndMerchant(code, merchant.getId(), LocalDate.now())
                    .orElse(null);
            if (offer != null && isOfferApplicable(offer, customer, merchant, subtotal)) {
                if (offerUsageRepository.existsByCustomerAndOffer(customer, offer)) {
                    throw new BusinessValidationException("Coupon already used");
                }
                discount = calculateDiscount(offer, subtotal);
                appliedOfferCode = offer.getCode();
                OfferUsage usage = new OfferUsage();
                usage.setCustomer(customer);
                usage.setOffer(offer);
                usage.setOrder(order);
                offerUsageRepository.save(usage);
            }
        }

        order.setDiscountAmount(discount);
        order.setPromoCode(appliedOfferCode);

        BigDecimal afterDiscount = subtotal.subtract(discount);
        BigDecimal deliveryCharge = afterDiscount.compareTo(BigDecimal.valueOf(100)) < 0
                ? BigDecimal.valueOf(25) : BigDecimal.ZERO;

        order.setDeliveryCharge(deliveryCharge);
        order.setTotalPrice(afterDiscount.add(deliveryCharge));

        // Save this order
        order = orderRepository.save(order);
        addStatusHistory(order, order.getStatus().name());

        // Notify this specific vendor + WebSocket
        notificationService.sendNotification(
                merchant.getId(),
                "New Order Received",
                "Order #" + order.getId() + " | ₹" + order.getTotalPrice() + " | " + order.getPaymentMode(),
                Map.of("type", "new_order", "orderId", order.getId())
        );

        notifyOrderUpdate(order, "New order placed!", "NEW_ORDER");

        return order;
        }

    @Transactional
    public OrderResponseDTO createOrderFromCart(Customer customer, OrderRequestDTO request) {

        Cart cart = cartRepository.findByCustomer(customer)
                .orElseThrow(() -> new BusinessValidationException("Cart is empty"));

        if (cart.getItems().isEmpty()) {
            throw new BusinessValidationException("Cart has no items");
        }
        
     // Optional but recommended safety
        Long singleVendorId = getVendorIdOfCart(cart);
        if (singleVendorId == null) {
            throw new IllegalStateException("Cart is in invalid state - cannot determine vendor");
        }

        CustomerAddress deliveryAddress = customer.getAddresses().stream()
                .filter(a -> a.getId().equals(request.deliveryAddressId()))
                .findFirst()
                .orElseThrow(() -> new BusinessValidationException("Invalid delivery address"));

        Map<Long, List<CartItem>> itemsByVendor =
                cart.getItems().stream()
                        .collect(Collectors.groupingBy(this::resolveMerchantId));

        Order firstOrder = null;

        for (Map.Entry<Long, List<CartItem>> entry : itemsByVendor.entrySet()) {

            Order order = createOrderForVendor(
                    customer,
                    entry.getKey(),
                    entry.getValue(),
                    request,
                    deliveryAddress
            );

            if (firstOrder == null) {
                firstOrder = order;
            }
        }

        cart.getItems().clear();
        cartRepository.save(cart);
        
     // Notify & return
        notifyOrderUpdate(firstOrder, "New order placed from cart!", "NEW_ORDER");

        return mapToResponse(firstOrder);
    }

    private Long getVendorIdOfCart(Cart cart) {
        if (cart.getItems().isEmpty()) {
            return null;
        }
        CartItem anyItem = cart.getItems().get(0);
        return resolveMerchantId(anyItem);   // reuse your existing method
    }
    
    private Order createOrderForVendor(
            Customer customer,
            Long merchantId,
            List<CartItem> cartItems,
            OrderRequestDTO request,
            CustomerAddress deliveryAddress
    ) {

        User merchant = userRepository.findById(merchantId)
                .orElseThrow(() -> new ResourceNotFoundException("Merchant not found"));

        Order order = new Order();
        order.setCustomer(customer);
        order.setMerchant(merchant);
        order.setDeliveryAddress(deliveryAddress);
        order.setPaymentMode(request.paymentMode());
        order.setDeliveryMode(request.deliveryMode());
        order.setStatus(Order.OrderStatus.PENDING);
        order.setPaymentStatus("PENDING");
        order.setSettlementStatus("PENDING");
        order.setCreatedAt(LocalDateTime.now());
        order.setUpdatedAt(LocalDateTime.now());

        BigDecimal subtotal = BigDecimal.ZERO;

        for (CartItem cartItem : cartItems) {

            BigDecimal price = cartItem.getPriceAtAdd();
            int qty = cartItem.getQuantity();

            OrderItem orderItem = new OrderItem();
            orderItem.setOrder(order);
            orderItem.setQuantity(qty);
            orderItem.setPricePerUnit(price);
            orderItem.setTotalPrice(price.multiply(BigDecimal.valueOf(qty)));

            switch (cartItem.getProductType().toUpperCase()) {

                case "REGULAR" -> {
                    Product product = productRepository.findById(cartItem.getProductId())
                            .orElseThrow(() -> new ResourceNotFoundException("Product not found"));

                    if (!product.getMerchantId().equals(merchantId)) {
                        throw new BusinessValidationException("Product does not belong to this merchant");
                    }

                    if (product.getStockQuantity() < qty) {
                        throw new BusinessValidationException("Insufficient stock");
                    }

                    product.setStockQuantity(product.getStockQuantity() - qty);
                    productRepository.save(product);

                    orderItem.setProduct(product);
                }

                case "WOMEN" -> {
                    WomenProduct product = womenProductRepository.findById(cartItem.getProductId())
                            .orElseThrow(() -> new ResourceNotFoundException("Women product not found"));

                    if (!product.getSeller().getId().equals(merchantId)) {
                        throw new BusinessValidationException("Women product does not belong to this merchant");
                    }

                    if (product.getStock() < qty) {
                        throw new BusinessValidationException("Insufficient stock");
                    }

                    product.setStock(product.getStock() - qty);
                    womenProductRepository.save(product);

                    orderItem.setWomenProduct(product);
                }

                case "AGRI" -> {

                    BaseAgriProduct product = agriProductRepository.findById(cartItem.getProductId())
                            .orElseThrow(() -> new ResourceNotFoundException("Agri product not found"));

                    // ✅ vendor check (NOT merchant)
                    if (!product.getVendor().getId().equals(merchantId)) {
                        throw new BusinessValidationException("Agri product does not belong to this vendor");
                    }

                    Integer availableQty = product.getAgriquantity();

                    if (availableQty == null || availableQty < qty) {
                        throw new BusinessValidationException("Insufficient stock for agri product");
                    }

                    // ✅ reduce stock
                    product.setAgriquantity(availableQty - qty);
                    agriProductRepository.save(product);

                    // ✅ attach product to order item
                    orderItem.setAgriProduct(product);
                }

                default -> throw new BusinessValidationException(
                        "Invalid product type: " + cartItem.getProductType()
                );
            }

            order.getItems().add(orderItem);
            subtotal = subtotal.add(orderItem.getTotalPrice());
        }

        order.setSubtotal(subtotal);
        order.setDiscountAmount(BigDecimal.ZERO);
        order.setDeliveryCharge(BigDecimal.ZERO);
        order.setTotalPrice(subtotal);

        orderRepository.save(order);
        addStatusHistory(order, order.getStatus().name());

        notificationService.sendNotification(
                merchant.getId(),
                "New Order Received",
                "Order #" + order.getId(),
                null
        );

        return order;
    }

    private Long resolveMerchantId(CartItem item) {

        return switch (item.getProductType().toUpperCase()) {

            case "REGULAR" -> productRepository.findById(item.getProductId())
                    .map(Product::getMerchantId)
                    .orElseThrow(() ->
                            new ResourceNotFoundException("Product not found"));

            case "WOMEN" -> womenProductRepository.findById(item.getProductId())
                    .map(p -> p.getSeller().getId())
                    .orElseThrow(() ->
                            new ResourceNotFoundException("Women product not found"));

            case "AGRI" -> agriProductRepository.findById(item.getProductId())
                    .map(BaseAgriProduct::getVendor)   // ✅ vendor (not merchant)
                    .map(User::getId)
                    .orElseThrow(() ->
                            new ResourceNotFoundException("Agri product not found"));

            default -> throw new BusinessValidationException(
                    "Invalid product type: " + item.getProductType()
            );
        };
    }



    
 // ──────────────────────────────────────────────
    // Vendor marks order as ready → key decision point
    // ──────────────────────────────────────────────
//    @Override
//    @Transactional
//    public OrderResponseDTO markOrderReady(String orderId, User vendor) {
//        Order order = getOrderAndCheckOwnership(orderId, vendor);
//
//        if (order.getStatus() != Order.OrderStatus.ACCEPTED) {
//            throw new BusinessValidationException("Order must be ACCEPTED before marking as ready");
//        }
//
//        LocalDateTime now = LocalDateTime.now();
//
//        if (order.getDeliveryMode() == DeliveryMode.SELF_DELIVERY) {
//            // ─── SELF-DELIVERY FLOW ──────────────────────────────────────
//            order.setStatus(Order.OrderStatus.OUT_FOR_DELIVERY);
//            
//            // Optional: Generate delivery QR token for customer (fallback if needed)
//            String deliveryToken = UUID.randomUUID().toString();
//            order.setUserDeliveryToken(deliveryToken);
//            order.setUserDeliveryTokenExpiry(now.plusMinutes(180)); // 3 hours for self-delivery
//
//            // IMPORTANT: Send clear notification to customer
//            notificationService.sendNotification(
//                order.getCustomer().getId(),
//                "Order Ready - Self Delivery",
//                "Your order #" + order.getId() + " is ready and will be delivered by the vendor soon!",
//                null
//            );
//
//            // Optional: Notify vendor himself for tracking
//            notificationService.sendNotification(
//                vendor.getId(),
//                "Self-Delivery Order Ready",
//                "Order #" + order.getId() + " is ready for self-delivery",
//                null
//            );
//
//        } else {
//            // ─── DELIVERY_PARTNER FLOW ───────────────────────────────────
//            String pickupToken = UUID.randomUUID().toString();
//            order.setVendorPickupToken(pickupToken);
//            order.setVendorPickupTokenExpiry(now.plusMinutes(30));
//            order.setStatus(Order.OrderStatus.READY_FOR_PICKUP);
//
//            // Broadcast to all delivery partners
//            notificationService.sendNotificationToRole(
//                "DELIVERY",
//                "New Pickup Ready",
//                "Order #" + order.getId() + " is ready for pickup at vendor shop",
//                Map.of("orderId", order.getId(), "vendorId", vendor.getId().toString())
//            );
//        }
//
//        order.setUpdatedAt(now);
//        orderRepository.save(order);
//        addStatusHistory(order, order.getStatus().name());
//     // ← Real-time WebSocket update
//        notifyOrderUpdate(order, null, null);
//        return mapToResponse(order);
//    }
    
    

  //------------------ otp 
    @Override
    @Transactional
    public OrderResponseDTO markOrderReady(String orderId, User vendor) {
        Order order = getOrderAndCheckOwnership(orderId, vendor);
        
        if (order.getStatus() != Order.OrderStatus.ACCEPTED) {
            throw new BusinessValidationException("Order must be ACCEPTED before marking ready");
        }

        LocalDateTime now = LocalDateTime.now();

        if (order.getDeliveryMode() == DeliveryMode.SELF_DELIVERY) {
            // ─── OTP FLOW for SELF_DELIVERY ───────────────────────────────
            order.setStatus(Order.OrderStatus.OUT_FOR_DELIVERY);

            // Generate 6-digit OTP
            String otp = String.format("%06d", new java.security.SecureRandom().nextInt(999999));
            order.setDeliveryOtp(otp);
            order.setDeliveryOtpUsed(false);
            // No expiry as per your request

            // Save
            orderRepository.save(order);
            addStatusHistory(order, "OUT_FOR_DELIVERY_OTP_GENERATED");

            // Notify vendor (no notification to customer – OTP shown in app)
            notificationService.sendNotification(
                vendor.getId(),
                "Order Ready – OTP Generated",
                "Order #" + order.getId() + " is ready.\nAsk customer for 6-digit OTP shown in their app.",
                null
            );
        } else {
            // DELIVERY_PARTNER – keep QR logic (unchanged)
            String pickupToken = UUID.randomUUID().toString();
            order.setVendorPickupToken(pickupToken);
            order.setVendorPickupTokenExpiry(now.plusMinutes(30));
            order.setStatus(Order.OrderStatus.READY_FOR_PICKUP);
            
            notificationService.sendNotificationToRole(
                "DELIVERY",
                "New Pickup Ready",
                "Order #" + order.getId() + " ready for pickup",
                Map.of("orderId", order.getId())
            );
        }

        order.setUpdatedAt(now);
        orderRepository.save(order);
        notifyOrderUpdate(order, null, null);

        return mapToResponse(order);
    }
    
    
 // ──────────────────────────────────────────────
    // Keep your existing methods with small improvements
    // ──────────────────────────────────────────────

    @Override
    @Transactional
    public OrderResponseDTO acceptOrder(String orderId, User vendor) {
        Order order = getOrderAndCheckOwnership(orderId, vendor);
        if (order.getStatus() != Order.OrderStatus.PENDING && order.getStatus() != Order.OrderStatus.SCHEDULED) {
            throw new BusinessValidationException("Only PENDING or SCHEDULED orders can be accepted");
        }
        order.setStatus(Order.OrderStatus.ACCEPTED);
        order.setUpdatedAt(LocalDateTime.now());
        orderRepository.save(order);
        addStatusHistory(order, "ACCEPTED");

        notificationService.sendNotification(
                order.getCustomer().getId(),
                "Order Accepted",
                "Your order #" + order.getId() + " has been accepted by the vendor",
                null
        );
        return mapToResponse(order);
    }

    private Order getOrderAndCheckOwnership(String orderId, User user) {
        Order order = orderRepository.findById(orderId)
                .orElseThrow(() -> new ResourceNotFoundException("Order not found: " + orderId));
        if (!order.getMerchant().getId().equals(user.getId())) {
            throw new ForbiddenException("You are not authorized for this order");
        }
        return order;
    }

    private void addStatusHistory(Order order, String status) {
        OrderStatusHistory history = new OrderStatusHistory();
        history.setOrder(order);
        history.setStatus(status);
        history.setChangedAt(LocalDateTime.now());
        statusHistoryRepository.save(history);
    }
    
    
  //-----------
    public OrderResponseDTO mapToResponse(Order order) {
        // Map items
        List<OrderItemResponseDTO> items = order.getItems().stream()
                .map(item -> new OrderItemResponseDTO(
                        item.getId(),
                        item.getRealProductId(),
                        item.getQuantity(),
                        item.getPricePerUnit(),
                        item.getTotalPrice(),
                        item.getDisplayName()
                ))
                .toList();

        // Map delivery address (null-safe)
        OrderAddressDTO addressDto = null;
        if (order.getDeliveryAddress() != null) {
            CustomerAddress addr = order.getDeliveryAddress();
            addressDto = new OrderAddressDTO(
                    addr.getId(),
                    addr.getAddressLine(),
                    addr.getAreaDetails(),
                    addr.getLandmark(),
                    addr.getPincode(),
                    addr.getTownCity(),
                    addr.getState(),
                    addr.getLatitude(),
                    addr.getLongitude(),
                    addr.getAddressType() != null ? addr.getAddressType().name() : null,
                    addr.isDefaultAddress()
            );
        }

        // Control OTP visibility – only show to the authenticated CUSTOMER
        String otpToShow = null;
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        if (auth != null && auth.isAuthenticated()) {
            Object principal = auth.getPrincipal();
            if (principal instanceof Customer currentCustomer) {
                if (order.getCustomer() != null &&
                    order.getCustomer().getId().equals(currentCustomer.getId()) &&
                    order.getDeliveryMode() == DeliveryMode.SELF_DELIVERY &&
                    !order.isDeliveryOtpUsed() &&
                    order.getDeliveryOtp() != null) {
                    
                    otpToShow = order.getDeliveryOtp();  // Safe: only rightful customer sees it
                }
            }
        }

        // Build DTO with ALL fields in exact order of your record
        return new OrderResponseDTO(
                order.getId(),
                order.getCustomer() != null ? order.getCustomer().getId() : null,
                order.getMerchant() != null ? order.getMerchant().getId() : null,
                order.getSubtotal(),
                order.getDiscountAmount(),
                order.getDeliveryCharge(),
                order.getTotalPrice(),
                order.getPromoCode(),
                order.getStatus() != null ? order.getStatus().name() : null,
                order.getCreatedAt(),
                order.getUpdatedAt(),
                order.getDeliveredAt(),                     // NEW – delivered timestamp
                items,
                order.getCancelReason(),
                order.getCancelledBy(),
                order.getCancelledAt(),
                order.getVendorPickupToken(),
                order.getUserDeliveryToken(),
                order.getDeliveryPartner() != null ? order.getDeliveryPartner().getId() : null,
                order.getPickupTime(),
                addressDto,
                order.getDeliveryMode() != null ? order.getDeliveryMode().name() : null,  // NEW
                otpToShow,                                        // NEW – controlled OTP
                order.getDeliveryProofPhotoUrl()                  // NEW – now compiles!
        );
    }
    
    
    
    
    @Override
    @Transactional
    public OrderResponseDTO rejectOrder(String orderId, User vendor) {
        Order order = getOrderAndCheckOwnership(orderId, vendor);
        order.setStatus(Order.OrderStatus.REJECTED);
        order.setUpdatedAt(LocalDateTime.now());
        orderRepository.save(order);
        addStatusHistory(order, "REJECTED");
        notificationService.sendNotification(
                order.getCustomer().getId(),
                "Order Rejected",
                "Sorry, your Order #" + order.getId() + " was rejected",
                Map.of("type", "order_rejected")
        );
        return mapToResponse(order);
    }

    @Override
    @Transactional
    public OrderResponseDTO markAsDelivered(String orderId, User vendor) {
        Order order = getOrderAndCheckOwnership(orderId, vendor);
        if (order.getStatus() != Order.OrderStatus.ACCEPTED) {
            throw new BusinessValidationException("Order must be accepted first");
        }
        order.setStatus(Order.OrderStatus.DELIVERED);
        order.setDeliveredAt(LocalDateTime.now());
        order.setUpdatedAt(LocalDateTime.now());
        orderRepository.save(order);
        addStatusHistory(order, "DELIVERED");
        notificationService.sendNotification(
                order.getCustomer().getId(),
                "Order Delivered",
                "Your Order #" + order.getId() + " has been delivered!",
                Map.of("type", "order_delivered")
        );
        return mapToResponse(order);
    }

    @Override
    @Transactional
    public OrderResponseDTO confirmCodCollected(String orderId, User vendor) {
        Order order = getOrderAndCheckOwnership(orderId, vendor);
        if (!"COD".equals(order.getPaymentMode())) {
            throw new IllegalStateException("Only COD orders can be confirmed");
        }
        if (order.getStatus() != Order.OrderStatus.DELIVERED) {
            throw new IllegalStateException("Order must be delivered first");
        }
        order.setPaymentStatus("SUCCESS");
        order.setUpdatedAt(LocalDateTime.now());
        orderRepository.save(order);
        notificationService.sendNotification(
                order.getCustomer().getId(),
                "COD Collected",
                "Cash collected for Order #" + order.getId(),
                Map.of("type", "cod_collected")
        );
        return mapToResponse(order);
    }

    @Override
    @Transactional
    public OrderResponseDTO cancelOrderByCustomer(String orderId, Customer customer, String reason) {
        Order order = orderRepository.findById(orderId)
                .orElseThrow(() -> new ResourceNotFoundException("Order not found"));
        if (!order.getCustomer().getId().equals(customer.getId())) {
            throw new ForbiddenException("You can only cancel your own orders");
        }
        if (order.getStatus() == Order.OrderStatus.CANCELLED) {
            throw new IllegalStateException("Order already cancelled");
        }
        if (reason == null || reason.trim().isEmpty()) {
            throw new IllegalStateException("Cancellation reason required");
        }
        order.setStatus(Order.OrderStatus.CANCELLED);
        order.setCancelReason(reason);
        order.setCancelledBy("CUSTOMER");
        order.setCancelledAt(LocalDateTime.now());
        orderRepository.save(order);
        addStatusHistory(order, "CANCELLED");
        notificationService.sendNotification(
                order.getMerchant().getId(),
                "Order Cancelled",
                "Order #" + order.getId() + " cancelled by customer: " + reason,
                Map.of("type", "order_cancelled")
        );
        return mapToResponse(order);
    }

    @Override
    @Transactional
    public OrderResponseDTO cancelOrderByVendor(String orderId, User vendor, String reason) {
        Order order = getOrderAndCheckOwnership(orderId, vendor);
        if (order.getStatus() == Order.OrderStatus.CANCELLED) {
            throw new BusinessValidationException("Order already cancelled");
        }
        if (reason == null || reason.trim().isEmpty()) {
            throw new BusinessValidationException("Cancellation reason required");
        }
        if (order.getStatus() == Order.OrderStatus.PENDING) {
            try {
                order.setVendorCancelReason(VendorCancelReason.valueOf(reason));
            } catch (BusinessValidationException e) {
                throw new BusinessValidationException("Invalid reason for pending order");
            }
        } else if (order.getStatus() == Order.OrderStatus.ACCEPTED) {
            try {
                order.setVendorAcceptCancelReason(VendorAcceptThenCancelReason.valueOf(reason));
            } catch (IllegalArgumentException e) {
                throw new IllegalStateException("Invalid reason for accepted order");
            }
        } else {
            throw new IllegalStateException("Order cannot be cancelled in current state");
        }
        order.setStatus(Order.OrderStatus.CANCELLED);
        order.setCancelledBy("VENDOR");
        order.setCancelledAt(LocalDateTime.now());
        orderRepository.save(order);
        addStatusHistory(order, "CANCELLED");
        notificationService.sendNotification(
                order.getCustomer().getId(),
                "Order Cancelled by Vendor",
                "Order #" + order.getId() + " was cancelled by vendor: " + reason,
                Map.of("type", "order_cancelled")
        );
        return mapToResponse(order);
    }



    
    
    
    
    private boolean isOfferApplicable(Offer offer, Customer customer, User merchant, BigDecimal subtotal) {
        if (subtotal.compareTo(offer.getMinOrderAmount()) < 0) return false;
        if (!offer.isActive()) return false;
        LocalDate today = LocalDate.now();
        if (today.isBefore(offer.getStartDate()) || today.isAfter(offer.getEndDate())) return false;
        if (offer.getCustomerGroup() == Offer.CustomerGroup.NEW_CUSTOMER) {
            return !orderRepository.existsByCustomerAndMerchant(customer, merchant);
        }
        if (offer.getCustomerGroup() == Offer.CustomerGroup.INACTIVE_30_DAYS) {
            LocalDateTime thirtyDaysAgo = LocalDateTime.now().minusDays(30);
            return !orderRepository.existsByCustomerAndMerchantAndCreatedAtAfter(customer, merchant, thirtyDaysAgo);
        }
        return true;
    }

    private BigDecimal calculateDiscount(Offer offer, BigDecimal subtotal) {
        BigDecimal discount = BigDecimal.ZERO;
        if (offer.getDiscountType() == Offer.DiscountType.PERCENTAGE && offer.getDiscountPercent() != null) {
            discount = subtotal.multiply(BigDecimal.valueOf(offer.getDiscountPercent()))
                    .divide(BigDecimal.valueOf(100), 2, RoundingMode.HALF_UP);
        } else if (offer.getDiscountType() == Offer.DiscountType.FLAT && offer.getFlatDiscount() != null) {
            discount = offer.getFlatDiscount();
        }
        if (offer.getMaxDiscountAmount() != null && discount.compareTo(offer.getMaxDiscountAmount()) > 0) {
            discount = offer.getMaxDiscountAmount();
        }
        return discount;
    }

    private BigDecimal getProductPrice(Product product) {
        String type = determineProductType(product.getCategory());
        return switch (type) {
            case "VEGETABLE" -> vegetableDetailRepository.findByProductId(product.getId())
                    .map(VegetableDetail::getMinPrice)
                    .orElseThrow(() -> new BusinessValidationException("Price missing"));
            case "DAIRY" -> dairyDetailRepository.findByProductId(product.getId())
                    .map(DairyDetail::getMinPrice)
                    .orElseThrow(() -> new BusinessValidationException("Price missing"));
            case "MEAT" -> meatDetailRepository.findByProductId(product.getId())
                    .map(MeatDetail::getMinPrice)
                    .orElseThrow(() -> new BusinessValidationException("Price missing"));
            case "WOMEN"      -> womenProductRepository.findById(product.getId())   // ← This line
            .map(WomenProduct::getMinPrice)
            
           
                    .orElseThrow(() -> new BusinessValidationException("Price missing"));
            default -> throw new IllegalArgumentException("Unsupported category");
        };
    }

    private String determineProductType(Category category) {
        if (category == null) return "GENERAL";
        Category root = category;
        while (root.getParent() != null) root = root.getParent();
        String name = root.getName().toLowerCase();
        if (name.contains("vegetable") || name.contains("fruit") || name.contains("fresh")) return "VEGETABLE";
        if (name.contains("dairy") || name.contains("milk")) return "DAIRY";
        if (name.contains("meat") || name.contains("chicken") || name.contains("fish") || name.contains("seafood")) return "MEAT";
        if (name.contains("women") || name.contains("handicraft")) return "WOMEN";
        return "GENERAL";
    }

    @Override
    public List<OrderResponseDTO> getCustomerOrders(Customer customer) {
        return orderRepository.findByCustomer(customer)
                .stream()
                .map(this::mapToResponse)
                .toList();
    }

    @Override
    public List<OrderResponseDTO> getVendorPendingOrders(User vendor) {
        // Show BOTH PENDING (immediate) and SCHEDULED (future) orders
        List<Order> pendingOrders = orderRepository.findByMerchantAndStatus(vendor, Order.OrderStatus.PENDING);
        List<Order> scheduledOrders = orderRepository.findByMerchantAndStatus(vendor, Order.OrderStatus.SCHEDULED);

        List<Order> combined = new ArrayList<>();
        combined.addAll(pendingOrders);
        combined.addAll(scheduledOrders);

        // Optional: Sort by createdAt descending (newest first)
        combined.sort((o1, o2) -> o2.getCreatedAt().compareTo(o1.getCreatedAt()));

        return combined.stream()
                .map(this::mapToResponse)
                .toList();
    }

    @Override
    public List<OrderResponseDTO> getAllVendorOrders(User vendor) {
        return orderRepository.findByMerchantOrderByCreatedAtDesc(vendor)
                .stream()
                .map(this::mapToResponse)
                .toList();
    

    }
    
    @Override
    @Transactional
    public OrderResponseDTO generateVendorPickupQR(String orderId, User vendor) {
        // 1. Verify order exists and belongs to this vendor
        Order order = getOrderAndCheckOwnership(orderId, vendor);

        // 2. Must be in READY_FOR_PICKUP status
        if (order.getStatus() != Order.OrderStatus.READY_FOR_PICKUP) {
            throw new BusinessValidationException("Order must be in READY_FOR_PICKUP status to generate pickup QR");
        }

        // 3. Only allowed for DELIVERY_PARTNER mode
        if (order.getDeliveryMode() != DeliveryMode.DELIVERY_PARTNER) {
            throw new BusinessValidationException("Pickup QR can only be generated for DELIVERY_PARTNER delivery mode");
        }

        // 4. Generate new token if:
        //    - No token exists yet, or
        //    - Existing token has expired
        boolean shouldGenerateNewToken = 
            order.getVendorPickupToken() == null ||
            LocalDateTime.now().isAfter(order.getVendorPickupTokenExpiry());

        if (shouldGenerateNewToken) {
            String newToken = UUID.randomUUID().toString();
            order.setVendorPickupToken(newToken);
            order.setVendorPickupTokenExpiry(LocalDateTime.now().plusMinutes(30)); // 30 minutes expiry
            
            // Optional: you can log this regeneration
            System.out.println("Generated new pickup token for order #" + orderId + 
                              " | Vendor ID: " + vendor.getId());
            
            orderRepository.save(order);
            addStatusHistory(order, "PICKUP_QR_GENERATED");
        }

        // 5. Notify vendor (optional - useful for tracking)
        notificationService.sendNotification(
            vendor.getId(),
            "Pickup QR Generated",
            "Pickup QR for Order #" + order.getId() + " is ready. Show to delivery partner.",
            null
        );

        // 6. Return updated order (frontend will use vendorPickupToken to generate QR image)
        return mapToResponse(order);
    }
	
    
 // In OrderServiceImpl.java (already good)
    public List<OrderResponseDTO> getVendorScheduledOrders(User vendor) {
        return orderRepository.findByMerchantAndStatus(vendor, Order.OrderStatus.SCHEDULED)
                .stream()
                .map(this::mapToResponse)
                .toList();
    }


    @Override
    public Order getOrderById(String orderId) {
        return orderRepository.findById(orderId)
                .orElseThrow(() -> new ResourceNotFoundException("Order not found: " + orderId));
    }

    @Override
    public OrderStatusResponseDTO getOrderStatus(String orderId) {
        Order order = getOrderById(orderId);
        return new OrderStatusResponseDTO(
            order.getId(),
            order.getStatus().name(),
            order.getDeliveredAt(),
            order.getDeliveryPartner() != null ? order.getDeliveryPartner().getName() : null,
            order.getDeliveryMode().name()
        );
    }

    
    
 // ← New helper method for real-time notifications
    private void notifyOrderUpdate(Order order, String customMessage, String type) {
        OrderStatusUpdateDTO update = new OrderStatusUpdateDTO(
            order.getId(),
            order.getStatus().name(),
            customMessage != null ? customMessage : "Order status updated to " + order.getStatus().name(),
            LocalDateTime.now(),
            type != null ? type : "STATUS_UPDATE",
            order.getDeliveryPartner() != null ? order.getDeliveryPartner().getName() : null
        );

        // Send private update to customer
        if (order.getCustomer() != null) {
            orderWebSocketService.sendToUser(order.getCustomer().getId().toString(), update);
        }

        // Send private update to vendor
        if (order.getMerchant() != null) {
            orderWebSocketService.sendToUser(order.getMerchant().getId().toString(), update);
        }

        // Send private update to delivery partner (if assigned)
        if (order.getDeliveryPartner() != null) {
            orderWebSocketService.sendToUser(order.getDeliveryPartner().getId().toString(), update);
        }

        // Broadcast to all delivery partners when new pickup is ready
        if (Order.OrderStatus.READY_FOR_PICKUP.equals(order.getStatus())) {
            orderWebSocketService.broadcastNewPickup(update);
        }
    }
   
    
  
    @Override
    public boolean hasPendingOrders(Long vendorId) {
        return orderRepository.existsByMerchant_IdAndStatus(vendorId, OrderStatus.PENDING);
    }
    
    
 // In OrderServiceImpl.java

 // ──────────────────────────────────────────────
 // Vendor refreshes Pickup QR (DELIVERY_PARTNER mode only)
 // Called when vendor clicks "Show Pickup QR" button
 // ──────────────────────────────────────────────
 @Override
 @Transactional
 public Order refreshVendorPickupQR(String orderId, User vendor) {
     Order order = getOrderAndCheckOwnership(orderId, vendor);

     if (order.getDeliveryMode() != DeliveryMode.DELIVERY_PARTNER) {
         throw new BusinessValidationException("Pickup QR is only available in DELIVERY_PARTNER mode");
     }

     if (order.getStatus() != Order.OrderStatus.READY_FOR_PICKUP) {
         throw new BusinessValidationException("Order must be READY_FOR_PICKUP to generate pickup QR");
     }

     // Generate fresh token (old one becomes invalid)
     order.refreshVendorPickupToken();  // 10 minutes

     orderRepository.save(order);
     addStatusHistory(order, "VENDOR_PICKUP_QR_REFRESHED");

     // Optional: Notify delivery partners
     notificationService.sendNotificationToRole(
         "DELIVERY",
         "Pickup QR Ready / Refreshed",
         "Order #" + orderId + " – Pickup QR available (valid 10 min)",
         Map.of("orderId", orderId)
     );

     return order;
 }

 // ──────────────────────────────────────────────
 // Customer refreshes Delivery QR
 // Called when customer clicks "Show Delivery QR" button
 // Blocks after delivery / cancellation
 // ──────────────────────────────────────────────
 @Override
 @Transactional
 public Order refreshCustomerDeliveryQR(String orderId, Customer customer) {
     Order order = orderRepository.findById(orderId)
             .orElseThrow(() -> new ResourceNotFoundException("Order not found"));

     if (!order.getCustomer().getId().equals(customer.getId())) {
         throw new ForbiddenException("This is not your order");
     }

     // IMPORTANT: Block QR generation after final status
     if (order.getStatus() == Order.OrderStatus.DELIVERED ||
         order.getStatus() == Order.OrderStatus.CANCELLED ||
         order.getStatus() == Order.OrderStatus.REJECTED) {
         throw new BusinessValidationException("Cannot show delivery QR – order is already delivered or cancelled");
     }

     if (order.getStatus() != Order.OrderStatus.OUT_FOR_DELIVERY) {
         throw new BusinessValidationException("Cannot show delivery QR yet – order not out for delivery");
     }

     // Generate fresh token every time (old token becomes invalid automatically)
     order.refreshCustomerDeliveryToken();  // 5 minutes

     orderRepository.save(order);
     addStatusHistory(order, "CUSTOMER_DELIVERY_QR_REFRESHED");

     // Notify who will scan it
     Long scannerId = order.getDeliveryMode() == DeliveryMode.SELF_DELIVERY
             ? order.getMerchant().getId()
             : (order.getDeliveryPartner() != null ? order.getDeliveryPartner().getId() : null);

     if (scannerId != null) {
         notificationService.sendNotification(
             scannerId,
             "Customer Ready – Scan Delivery QR",
             "Customer for order #" + orderId + " has opened delivery QR (valid 5 min). Scan now.",
             Map.of("orderId", orderId)
         );
     }

     return order;
 }

 
 @Override
 @Transactional
 public OrderResponseDTO scanToken(String orderId, ScanRequestDTO scanRequest, User scanner) {
     Order order = orderRepository.findById(orderId)
             .orElseThrow(() -> new ResourceNotFoundException("Order not found"));

     String providedToken = scanRequest.token();
     String type = scanRequest.type();

     // ─── Common validations ────────────────────────────────────────
     if (providedToken == null || providedToken.trim().isEmpty()) {
         throw new BusinessValidationException("Token is required");
     }
     if (!"VENDOR_PICKUP".equals(type) && !"USER_DELIVERY".equals(type)) {
         throw new IllegalArgumentException("Invalid scan type: " + type);
     }

     // ─── VENDOR_PICKUP (Pickup from vendor shop) ───────────────────
     if ("VENDOR_PICKUP".equals(type)) {
         // Only DELIVERY_PARTNER mode has pickup QR
         if (order.getDeliveryMode() != DeliveryMode.DELIVERY_PARTNER) {
             throw new BusinessValidationException("Pickup QR scan only allowed in DELIVERY_PARTNER mode");
         }

         // Only delivery partner can scan pickup
         if (scanner.getRole() == null || !"DELIVERY".equals(scanner.getRole().getName())) {
             throw new ForbiddenException("Only delivery partners can scan vendor pickup QR");
         }

         if (!providedToken.equals(order.getVendorPickupToken())) {
             throw new BusinessValidationException("Invalid pickup token");
         }
         if (LocalDateTime.now().isAfter(order.getVendorPickupTokenExpiry())) {
             throw new BusinessValidationException("Pickup token expired");
         }
         if (order.getStatus() != Order.OrderStatus.READY_FOR_PICKUP) {
             throw new BusinessValidationException("Order not ready for pickup");
         }

         // Success
         order.setVendorPickupToken(null); // used
         order.setVendorPickupTokenExpiry(null);
         order.setDeliveryPartner(scanner);
         order.setPickupTime(LocalDateTime.now());
         order.setStatus(Order.OrderStatus.PICKED_UP);

         // Auto-create delivery QR for customer (longer expiry)
         String deliveryToken = UUID.randomUUID().toString();
         order.setUserDeliveryToken(deliveryToken);
         order.setUserDeliveryTokenExpiry(LocalDateTime.now().plusMinutes(90));

         order.setStatus(Order.OrderStatus.OUT_FOR_DELIVERY);

         orderRepository.save(order);
         addStatusHistory(order, "PICKED_UP");
         addStatusHistory(order, "OUT_FOR_DELIVERY");

         notificationService.sendNotification(
                 order.getCustomer().getId(),
                 "Order Picked Up",
                 "Your order #" + order.getId() + " is now out for delivery",
                 null
         );
     }

     // ─── USER_DELIVERY (Delivery confirmation at customer door) ─────
     else if ("USER_DELIVERY".equals(type)) {
         if (!providedToken.equals(order.getUserDeliveryToken())) {
             throw new BusinessValidationException("Invalid delivery token");
         }
         if (LocalDateTime.now().isAfter(order.getUserDeliveryTokenExpiry())) {
             throw new BusinessValidationException("Delivery token expired");
         }
         if (order.getStatus() != Order.OrderStatus.OUT_FOR_DELIVERY) {
             throw new BusinessValidationException("Order not out for delivery");
         }

         // WHO CAN SCAN? Depends on delivery mode
         if (order.getDeliveryMode() == DeliveryMode.SELF_DELIVERY) {
             // Vendor scans in self-delivery
             if (!scanner.getId().equals(order.getMerchant().getId())) {
                 throw new ForbiddenException("Only the vendor can scan delivery QR in SELF_DELIVERY mode");
             }
         } else {
             // Delivery partner scans in partner mode
             if (order.getDeliveryPartner() == null || !order.getDeliveryPartner().getId().equals(scanner.getId())) {
                 throw new ForbiddenException("You are not the assigned delivery partner");
             }
         }

         // Success - mark delivered
         order.setUserDeliveryToken(null); // used - one-time
         order.setUserDeliveryTokenExpiry(null);
         order.setStatus(Order.OrderStatus.DELIVERED);
         order.setDeliveredAt(LocalDateTime.now());
         order.setUpdatedAt(LocalDateTime.now());

         orderRepository.save(order);
         addStatusHistory(order, "DELIVERED");

         notificationService.sendNotification(
                 order.getCustomer().getId(),
                 "Order Delivered ✓",
                 "Your order #" + order.getId() + " has been successfully delivered!",
                 null
         );

         // Notify vendor too
         notificationService.sendNotification(
                 order.getMerchant().getId(),
                 "Delivery Confirmed",
                 "Order #" + order.getId() + " delivered and confirmed via QR scan",
                 null
         );
     }

     return mapToResponse(order);
 }
//------------------------------
 
 
 
//addded by aakanksha
// ──────────────────────────────────────────────
   //           ADMIN MANAGEMENT METHODS (added today)
   // ──────────────────────────────────────────────

 @Override
 public List<AdminOrderOverviewDTO> getAllOrdersForAdmin(
         String statusFilter,
         Long merchantIdFilter,
         LocalDate fromDate,
         LocalDate toDate,
         Pageable pageable) {

     Specification<Order> spec = Specification.where(null);

     if (statusFilter != null && !statusFilter.isBlank()) {
         try {
             OrderStatus status = OrderStatus.valueOf(statusFilter.toUpperCase());
             spec = spec.and((root, query, cb) ->
                     cb.equal(root.get("status"), status));
         } catch (IllegalArgumentException e) {
             throw new BusinessValidationException("Invalid status filter: " + statusFilter);
         }
     }

     if (merchantIdFilter != null) {
         spec = spec.and((root, query, cb) ->
                 cb.equal(root.get("merchant").get("id"), merchantIdFilter));
     }

     if (fromDate != null) {
         spec = spec.and((root, query, cb) ->
                 cb.greaterThanOrEqualTo(root.get("createdAt"), fromDate.atStartOfDay()));
     }

     if (toDate != null) {
         spec = spec.and((root, query, cb) ->
                 cb.lessThanOrEqualTo(root.get("createdAt"), toDate.plusDays(1).atStartOfDay()));
     }

     // Now this is correct — returns Page<Order>
     Page<Order> pageResult = orderRepository.findAll(pageable);

     // Extract the content (list of orders for current page)
     return pageResult.getContent()
             .stream()
             .map(this::toAdminOverviewDTO)
             .toList();
 }
   
   private AdminOrderOverviewDTO toAdminOverviewDTO(Order o) {
       // Shop info
       String shopName = null;
       String shopPhoto = null;
       if (o.getMerchant() != null) {
           Shop shop = shopRepository.findByUserId(o.getMerchant().getId()).orElse(null);
           shopName = (shop != null) ? shop.getShopName() : o.getMerchant().getBusinessName();
           shopPhoto = (shop != null) ? shop.getShopPhoto() : null;
       }

       // Items summary with correct product names
       List<OrderItemSummaryDTO> itemsSummary = o.getItems().stream()
               .map(item -> {
                   String productName = "Unknown Product";
                   if (item.getProduct() != null) {
                       productName = item.getProduct().getProductName();
                   } else if (item.getWomenProduct() != null) {
                       productName = item.getWomenProduct().getName();
                   } else if (item.getAgriProduct() != null) {
                       productName = item.getAgriProduct().getAgriproductName();
                   }
                   return new OrderItemSummaryDTO(
                           item.getId(),
                           productName,
                           item.getQuantity(),
                           item.getTotalPrice()
                   );
               })
               .limit(5)
               .collect(Collectors.toList());
    // Fetch histories explicitly using repository (no lazy loading problem)
       List<OrderStatusHistory> histories = statusHistoryRepository.findByOrderOrderByChangedAtDesc(o);

       // Now stream over the fetched list
       List<StatusHistorySummaryDTO> recentHistory = histories.stream()
               .limit(5)  // already sorted by repository
               .map(h -> new StatusHistorySummaryDTO(
                       h.getStatus(),
                       h.getChangedAt()
               ))
               .collect(Collectors.toList());
       
       return new AdminOrderOverviewDTO(
               o.getId(),
               o.getCustomer() != null ? o.getCustomer().getId() : null,
               o.getCustomer() != null ? o.getCustomer().getFullName() : null,
               o.getMerchant() != null ? o.getMerchant().getId() : null,
               shopName,
               shopPhoto,
               o.getStatus() != null ? o.getStatus().name() : null,
               o.getPaymentMode(),
               o.getPaymentStatus(),
               o.getTotalPrice(),
               o.getCreatedAt(),
               o.getUpdatedAt(),
               o.getDeliveredAt(),
               o.getDeliveryMode() != null ? o.getDeliveryMode().name() : null,
               o.getCancelReason(),
               o.getCancelledBy(),
               itemsSummary,
               recentHistory
       );
   }

   @Override
   public AdminOrderDetailDTO getOrderDetailForAdmin(String orderId) {
       Order order = orderRepository.findById(orderId)
               .orElseThrow(() -> new ResourceNotFoundException("Order not found: " + orderId));

       // Fetch shop name safely (most important fix)
       String merchantShopName = null;
       if (order.getMerchant() != null) {
           Shop shop = shopRepository.findByUserId(order.getMerchant().getId()).orElse(null);
           merchantShopName = (shop != null) ? shop.getShopName() : order.getMerchant().getBusinessName();
       }

       return new AdminOrderDetailDTO(
               order.getId(),

               // Customer summary
               new CustomerSummaryDTO(
                       order.getCustomer() != null ? order.getCustomer().getId() : null,
                       order.getCustomer() != null ? order.getCustomer().getFullName() : null,
                       order.getCustomer() != null ? order.getCustomer().getPhone() : null
               ),

               // Merchant summary — fixed shop name
               new MerchantSummaryDTO(
                       order.getMerchant() != null ? order.getMerchant().getId() : null,
                       merchantShopName,  // ← now correct & safe
                       order.getMerchant() != null ? order.getMerchant().getPhone() : null
               ),

               // Order basic fields
               order.getStatus() != null ? order.getStatus().name() : null,
               order.getPaymentMode(),
               order.getPaymentStatus(),
               order.getSubtotal(),
               order.getDiscountAmount(),
               order.getDeliveryCharge(),
               order.getTotalPrice(),
               order.getPromoCode(),
               order.getCreatedAt(),
               order.getUpdatedAt(),
               order.getDeliveredAt(),
               order.getDeliveryMode() != null ? order.getDeliveryMode().name() : null,

               // Address — pass directly (matches your record)
               order.getDeliveryAddress(),

               // Items — assuming mapToOrderItemResponseDTO is correct
               order.getItems().stream()
                       .map(this::mapToOrderItemResponseDTO)
                       .collect(Collectors.toList()),

               // Cancellation fields
               order.getCancelReason(),
               order.getCancelledBy(),
               order.getCancelledAt(),

               // Delivery partner
               order.getDeliveryPartner() != null ? order.getDeliveryPartner().getId() : null,

               order.getPickupTime()
       );
   }

   @Override
   @Transactional
   public OrderResponseDTO updateOrderStatusByAdmin(
           String orderId,
           AdminOrderStatusUpdateDTO request,
           User admin) {

       Order order = orderRepository.findById(orderId)
               .orElseThrow(() -> new ResourceNotFoundException("Order not found"));

       OrderStatus newStatus;
       try {
           newStatus = OrderStatus.valueOf(request.newStatus().toUpperCase());
       } catch (Exception e) {
           throw new BusinessValidationException("Invalid status: " + request.newStatus());
       }

       if (order.getStatus() == OrderStatus.DELIVERED && newStatus != OrderStatus.DELIVERED) {
           throw new BusinessValidationException("Cannot change status after DELIVERED");
       }

       order.setStatus(newStatus);
       order.setUpdatedAt(LocalDateTime.now());

       addStatusHistory(order, "ADMIN_CHANGED_TO_" + newStatus.name() +
               (request.reason() != null ? " (" + request.reason() + ")" : ""));

       orderRepository.save(order);

       notificationService.sendNotification(
               order.getCustomer().getId(),
               "Order Status Updated by Admin",
               "Order #" + order.getId() + " status changed to " + newStatus,
               Map.of("type", "admin_action", "orderId", order.getId())
       );

       notifyOrderUpdate(order, "Status updated by admin", "ADMIN_UPDATE");

       return mapToResponse(order);
   }

   @Override
   @Transactional
   public OrderResponseDTO cancelOrderByAdmin(String orderId, String reason, User admin) {
       if (reason == null || reason.trim().isBlank()) {
           throw new BusinessValidationException("Cancellation reason is required");
       }

       Order order = orderRepository.findById(orderId)
               .orElseThrow(() -> new ResourceNotFoundException("Order not found"));

       if (order.getStatus() == OrderStatus.CANCELLED) {
           throw new BusinessValidationException("Order is already cancelled");
       }

       if (order.getStatus() == OrderStatus.DELIVERED) {
           throw new BusinessValidationException("Cannot cancel delivered order");
       }

       order.setStatus(OrderStatus.CANCELLED);
       order.setCancelReason(reason);
       order.setCancelledBy("ADMIN");
       order.setCancelledAt(LocalDateTime.now());
       orderRepository.save(order);

       addStatusHistory(order, "CANCELLED_BY_ADMIN");

       notificationService.sendNotification(
               order.getCustomer().getId(),
               "Order Cancelled by Admin",
               "Order #" + order.getId() + " was cancelled by admin: " + reason,
               null
       );

       notificationService.sendNotification(
               order.getMerchant().getId(),
               "Order Cancelled by Admin",
               "Order #" + order.getId() + " cancelled by admin: " + reason,
               null
       );

       return mapToResponse(order);
   }

   @Override
   @Transactional
   public void forceDeleteOrder(String orderId, User admin) {
       Order order = orderRepository.findById(orderId)
               .orElseThrow(() -> new ResourceNotFoundException("Order not found"));

       // 1. Restore stock for all items (your existing logic – keep it)
       for (OrderItem item : order.getItems()) {
           if (item.getProduct() != null) {
               Product p = item.getProduct();
               p.updateStock(-item.getQuantity()); // add back
               productRepository.save(p);
           }
           if (item.getWomenProduct() != null) {
               WomenProduct wp = item.getWomenProduct();
               wp.setStock(wp.getStock() + item.getQuantity());
               womenProductRepository.save(wp);
           }
           if (item.getAgriProduct() != null) {
               BaseAgriProduct ap = item.getAgriProduct();
               ap.setAgriquantity(ap.getAgriquantity() + item.getQuantity());
               agriProductRepository.save(ap);
           }
       }

       // 2. MOST IMPORTANT: Delete all status history entries first
       statusHistoryRepository.deleteByOrder(order);

       // 3. Now it's safe to delete the order itself
       orderRepository.delete(order);

       log.warn("Order {} force deleted by admin {}. History records also removed.",
                orderId, admin != null ? admin.getId() : "unknown");
   }

   // ──────────────────────────────────────────────
   //             HELPER MAPPING METHODS
   // ──────────────────────────────────────────────

   private OrderAddressDTO mapToOrderAddressDTO(CustomerAddress addr) {
       if (addr == null) return null;
       return new OrderAddressDTO(
               addr.getId(),
               addr.getAddressLine(),
               addr.getAreaDetails(),
               addr.getLandmark(),
               addr.getPincode(),
               addr.getTownCity(),
               addr.getState(),
               addr.getLatitude(),
               addr.getLongitude(),
               addr.getAddressType() != null ? addr.getAddressType().name() : null,
               addr.isDefaultAddress()
       );
   }

   private OrderItemResponseDTO mapToOrderItemResponseDTO(OrderItem item) {
       return new OrderItemResponseDTO(
               item.getId(),
               item.getRealProductId(),
               item.getQuantity(),
               item.getPricePerUnit(),
               item.getTotalPrice(),
               item.getDisplayName()
       );
   }
   
   
   
   
 //----- otp 
   
   @Override
   @Transactional
   public Order confirmDeliveryWithOtp(String orderId, String otp, MultipartFile proofPhoto, User vendor){
       Order order = getOrderAndCheckOwnership(orderId, vendor);

       if (order.getDeliveryMode() != DeliveryMode.SELF_DELIVERY) {
           throw new BusinessValidationException("OTP confirmation only for SELF_DELIVERY");
       }

       if (order.getStatus() != Order.OrderStatus.OUT_FOR_DELIVERY) {
           throw new BusinessValidationException("Order not out for delivery");
       }

       if (order.isDeliveryOtpUsed()) {
           throw new BusinessValidationException("OTP already used");
       }

       if (!order.getDeliveryOtp().equals(otp)) {
           throw new BusinessValidationException("Incorrect OTP");
       }

       // Upload proof photo
       String photoUrl = cloudinaryService.upload(proofPhoto);
       order.setDeliveryProofPhotoUrl(photoUrl);

       // Confirm delivery
       order.setDeliveryOtpUsed(true);
       order.setStatus(Order.OrderStatus.DELIVERED);
       order.setDeliveredAt(LocalDateTime.now());
       order.setOtpUsedAt(LocalDateTime.now());
       order.setDeliveryOtp(null); // clear

       orderRepository.save(order);
       addStatusHistory(order, "DELIVERED_VIA_OTP_PHOTO");

       // Notifications
       notificationService.sendNotification(order.getCustomer().getId(), "Delivered", "Order #" + orderId + " delivered", null);
       notificationService.sendNotification(vendor.getId(), "Confirmed", "Order #" + orderId + " delivered with photo", null);

       return order;
   }
}