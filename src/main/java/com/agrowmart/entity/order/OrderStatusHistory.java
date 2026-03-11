package com.agrowmart.entity.order;



import jakarta.persistence.*;

import java.time.LocalDateTime;

import com.fasterxml.jackson.annotation.JsonIgnore;

@Entity
@Table(name = "order_status_history",
    indexes = {
        @Index(name = "idx_history_order_id", columnList = "order_id"),
        @Index(name = "idx_history_changed_at", columnList = "changedAt")
    }
)
public class OrderStatusHistory {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne
	@JsonIgnore
    @JoinColumn(name = "order_id")
    private Order order;

    public Long getId() {
		return id;
	}
	public void setId(Long id) {
		this.id = id;
	}
	public Order getOrder() {
		return order;
	}
	public void setOrder(Order order) {
		this.order = order;
	}
	public String getStatus() {
		return status;
	}
	public void setStatus(String status) {
		this.status = status;
	}
	public LocalDateTime getChangedAt() {
		return changedAt;
	}
	public void setChangedAt(LocalDateTime changedAt) {
		this.changedAt = changedAt;
	}
	private String status;
    private LocalDateTime changedAt = LocalDateTime.now();
}