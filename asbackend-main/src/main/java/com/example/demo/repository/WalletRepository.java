package com.example.demo.repository;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import com.example.demo.entity.Users;
import com.example.demo.entity.Wallet;

public interface WalletRepository extends JpaRepository<Wallet, Long> {
	// Find wallet by user entity
	Optional<Wallet> findByUser(Users user);

	@Query("SELECT w FROM Wallet w WHERE w.isAdmin = true")
	Optional<Wallet> findAdminWallet();

}