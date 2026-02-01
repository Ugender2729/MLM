package com.example.demo.service;

import java.util.Map;
import java.util.Optional;
import java.util.Random;
import java.util.concurrent.ConcurrentHashMap;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;

import com.example.demo.entity.Users;
import com.example.demo.repository.UserRepository;

@Service
public class ForgotPasswordService {

	@Autowired
	private UserRepository userRepository;

	@Autowired
	private JavaMailSender mailSender;

	@Autowired
	private SendGridEmailService sendGridEmailService;

	@Autowired
	private BCryptPasswordEncoder passwordEncoder;

	// In-memory OTP store
	private Map<String, String> otpStore = new ConcurrentHashMap<>();

	// ✅ Step 1: Send OTP for forgot password
	public String sendForgotPasswordOtp(String email) {
		try {
			Optional<Users> optionalUser = userRepository.findByEmail(email);
			if (!optionalUser.isPresent()) {
				throw new RuntimeException("User not found with email: " + email);
			}

			// Generate OTP
			String otp = String.format("%06d", new Random().nextInt(999999));
			otpStore.put(email, otp);

			// Try SendGrid first, then fallback to SMTP
			try {
				sendGridEmailService.sendOtpEmail(email, otp);
				System.out.println("✅ SendGrid email sent successfully to: " + email);
				return "OTP sent to your email.";
			} catch (Exception e) {
				System.err.println("❌ SendGrid failed for: " + email + ". Error: " + e.getMessage());
				System.err.println("🔄 Falling back to SMTP...");

				// Fallback to SMTP
				try {
					SimpleMailMessage message = new SimpleMailMessage();
					message.setTo(email);
					message.setSubject("Your OTP for Verification");
					message.setText("Dear user,\n\nYour OTP is: " + otp + "\n\nPlease verify within 5 minutes.");

					mailSender.send(message);
					System.out.println("✅ SMTP fallback email sent successfully to: " + email);
					return "OTP sent to your email.";
				} catch (Exception smtpError) {
					System.err.println(
							"❌ SMTP fallback also failed for: " + email + ". Error: " + smtpError.getMessage());
					System.err.println("⚠️ Email delivery failed, but OTP is stored for testing");
				}
			}
		} catch (Exception e) {
			System.err.println("Error in sendOtp method: " + e.getMessage());
			// Don't throw exception, just log the error
			return "error occure during sending otp";
		}

		return null;
	}

	// ✅ Step 2: Reset password using OTP
	public String resetPassword(String email, String otp, String newPassword) {
		String storedOtp = otpStore.get(email);

		if (storedOtp == null || !storedOtp.equals(otp)) {
			throw new RuntimeException("Invalid OTP");
		}

		Users user = userRepository.findByEmail(email).orElseThrow(() -> new RuntimeException("User not found"));

		// Encode new password and save
		user.setPassword(passwordEncoder.encode(newPassword));
		userRepository.save(user);

		// Remove OTP after successful reset
		otpStore.remove(email);

		return "Password reset successfully.";
	}
}
