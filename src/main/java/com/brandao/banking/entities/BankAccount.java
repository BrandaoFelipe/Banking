package com.brandao.banking.entities;

import java.math.BigDecimal;
import java.time.LocalDateTime;

import com.brandao.banking.exceptions.InsufficientFundsException;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.PrePersist;
import jakarta.persistence.Table;
import jakarta.persistence.Version;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@Table(name = "bank_accounts")
@Getter
@Setter
@NoArgsConstructor
public class BankAccount {

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long id;

	@Column(nullable = false, unique = true)
	private String accountNumber;

	@Column(nullable = false)
	private String agency;

	@Setter(AccessLevel.NONE)
	@Column(nullable = false, precision = 19, scale = 2)
	private BigDecimal balance = BigDecimal.ZERO;

	@ManyToOne(fetch = FetchType.LAZY, optional = false)
	@JoinColumn(name = "client_id", nullable = false)
	private Client client;

	@Column(nullable = false, updatable = false)
	private LocalDateTime createdAt;

	@Setter(AccessLevel.NONE)
	@Version
	@Column(nullable = false)
	private Long version;

	@PrePersist
	protected void onCreate() {
		if (balance == null) {
			balance = BigDecimal.ZERO;
		}
		if (createdAt == null) {
			createdAt = LocalDateTime.now();
		}
	}

	public BankAccount(Long id, String accountNumber, String agency, Client client) {
		this.id = id;
		this.accountNumber = accountNumber;
		this.agency = agency;
		this.client = client;
	}

	public void credit(BigDecimal amount) {
		if (amount == null || amount.compareTo(BigDecimal.ZERO) <= 0) {
			throw new IllegalArgumentException("Amount must be positive");
		}
		this.balance = this.balance.add(amount);
	}

	public void debit(BigDecimal amount) {
		if (amount == null || amount.compareTo(BigDecimal.ZERO) <= 0) {
			throw new IllegalArgumentException("Amount must be positive");
		}
		if (this.balance.compareTo(amount) < 0) {
			throw new InsufficientFundsException("Not enough balance");
		}
		this.balance = this.balance.subtract(amount);
	}
}
