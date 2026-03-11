
package com.agrowmart.service;

import com.agrowmart.admin_orders_management.AdminOrderDetailDTO;
import com.agrowmart.admin_orders_management.AdminOrderOverviewDTO;
import com.agrowmart.admin_orders_management.AdminOrderStatusUpdateDTO;
import com.agrowmart.dto.auth.order.OrderRequestDTO;
import com.agrowmart.dto.auth.order.OrderResponseDTO;
import com.agrowmart.dto.auth.order.OrderStatusResponseDTO;
import com.agrowmart.dto.auth.order.ScanRequestDTO;
import com.agrowmart.entity.customer.Customer;
import com.agrowmart.entity.order.Order;

import jakarta.validation.Valid;

import com.agrowmart.entity.User;

import java.io.IOException;
import java.time.LocalDate;
import java.util.List;

import org.springframework.data.domain.Pageable;
import org.springframework.web.multipart.MultipartFile;


public interface OrderService {
    OrderResponseDTO createOrder(Customer customer, OrderRequestDTO request);
    List<OrderResponseDTO> getCustomerOrders(Customer customer);
    List<OrderResponseDTO> getVendorPendingOrders(User vendor);
    OrderResponseDTO acceptOrder(String orderId, User vendor);
    OrderResponseDTO rejectOrder(String orderId, User vendor);
    OrderResponseDTO markAsDelivered(String orderId, User vendor);
    List<OrderResponseDTO> getAllVendorOrders(User vendor);

    OrderResponseDTO cancelOrderByCustomer(String orderId, Customer customer, String reason);
    OrderResponseDTO cancelOrderByVendor(String orderId, User vendor, String reason);
    OrderResponseDTO confirmCodCollected(String orderId, User vendor);

    
 // New - when vendor marks order as ready (key decision point)
    OrderResponseDTO markOrderReady(String orderId, User vendor);

    // Existing QR methods (keep or add)
    OrderResponseDTO generateVendorPickupQR(String orderId, User vendor);

    OrderResponseDTO scanToken(String orderId, ScanRequestDTO scanRequest, User scanner);
	Object getVendorScheduledOrders(User vendor);

    
	Order getOrderById(String orderId);
	OrderStatusResponseDTO getOrderStatus(String orderId);
	
	boolean hasPendingOrders(Long vendorId);
	Object createOrderFromCart(Customer customer, @Valid OrderRequestDTO request);
	
	
//------------ for qr
	
	Order refreshVendorPickupQR(String orderId, User vendor);

    Order refreshCustomerDeliveryQR(String orderId, Customer customer);

    OrderResponseDTO mapToResponse(Order order);
	
    //--------------------
    
  //addded by aakanksha-04-03-2026
  	List<AdminOrderOverviewDTO> getAllOrdersForAdmin(
              String statusFilter,        // optional
              Long merchantIdFilter,      // optional
              LocalDate fromDate,         // optional
              LocalDate toDate,           // optional
              Pageable pageable
      );

      AdminOrderDetailDTO getOrderDetailForAdmin(String orderId);

      OrderResponseDTO updateOrderStatusByAdmin(
              String orderId,
              AdminOrderStatusUpdateDTO request,
              User admin
      );

      OrderResponseDTO cancelOrderByAdmin(
              String orderId,
              String reason,
              User admin
      );

      // Optional – very powerful / dangerous – use with care
      void forceDeleteOrder(String orderId, User admin);
      
      Order confirmDeliveryWithOtp(String orderId, String otp, MultipartFile proofPhoto, User vendor) ;
}