package com.example.demo.service;

import com.example.demo.entity.TermsAndConditions;
import com.example.demo.repository.TermsAndConditionsRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

@Service
public class TermsAndConditionsService {
    
    @Autowired
    private TermsAndConditionsRepository termsRepository;
    
    /**
     * Get active terms or privacy policy
     */
    public Optional<TermsAndConditions> getActiveTerms(String type) {
        return termsRepository.findByTypeAndIsActiveTrue(type);
    }
    
    /**
     * Get all active terms and privacy policies
     */
    public List<TermsAndConditions> getAllActiveTerms() {
        return termsRepository.findByIsActiveTrue();
    }
    
    /**
     * Get all versions of a specific type
     */
    public List<TermsAndConditions> getAllVersions(String type) {
        return termsRepository.findByType(type);
    }
    
    /**
     * Create or update terms (Admin only)
     */
    @Transactional
    public TermsAndConditions createOrUpdateTerms(TermsAndConditions terms, Long adminId) {
        // Deactivate previous version of same type
        Optional<TermsAndConditions> existing = termsRepository.findByTypeAndIsActiveTrue(terms.getType());
        if (existing.isPresent()) {
            TermsAndConditions old = existing.get();
            old.setIsActive(false);
            termsRepository.save(old);
        }
        
        // Set new terms as active
        terms.setIsActive(true);
        terms.setUpdatedBy(adminId);
        
        return termsRepository.save(terms);
    }
    
    /**
     * Get specific terms by ID
     */
    public Optional<TermsAndConditions> getTermsById(Long id) {
        return termsRepository.findById(id);
    }
    
    /**
     * Initialize default terms if none exist
     */
    @Transactional
    public void initializeDefaultTerms() {
        // Check if terms already exist
        Optional<TermsAndConditions> existingTerms = termsRepository.findByTypeAndIsActiveTrue("TERMS");
        
        if (existingTerms.isEmpty()) {
            TermsAndConditions defaultTerms = new TermsAndConditions();
            defaultTerms.setType("TERMS");
            defaultTerms.setTitle("Terms & Conditions");
            defaultTerms.setContent(getDefaultTermsContent());
            defaultTerms.setVersion("1.0");
            defaultTerms.setIsActive(true);
            termsRepository.save(defaultTerms);
        }
        
        // Check if privacy policy exists
        Optional<TermsAndConditions> existingPrivacy = termsRepository.findByTypeAndIsActiveTrue("PRIVACY");
        
        if (existingPrivacy.isEmpty()) {
            TermsAndConditions defaultPrivacy = new TermsAndConditions();
            defaultPrivacy.setType("PRIVACY");
            defaultPrivacy.setTitle("Privacy Policy");
            defaultPrivacy.setContent(getDefaultPrivacyContent());
            defaultPrivacy.setVersion("1.0");
            defaultPrivacy.setIsActive(true);
            termsRepository.save(defaultPrivacy);
        }
    }
    
    private String getDefaultTermsContent() {
        return """
                By using CQ Wealth services, you agree to the following terms and conditions:
                
                1. Membership Requirements
                Membership is open to individuals aged 18 and above who comply with our eligibility criteria.
                
                2. Tax Compliance
                All earnings are subject to applicable taxes and regulatory compliance.
                
                3. Ethical Business Practices
                Members must maintain ethical business practices and comply with local wealth building regulations.
                
                4. Modification Rights
                The company reserves the right to modify terms, benefits, and compensation structure with prior notice.
                
                5. Refund Policy
                Membership fees are non-refundable except as specified in our refund policy.
                
                6. Data Accuracy
                Members are responsible for maintaining accurate personal and financial information.
                
                7. Commission Structure
                Commission rates are based on tier levels (Bronze: 10%, Silver: 15%, Gold: 20%).
                
                8. Account Termination
                We reserve the right to terminate accounts that violate our terms of service.
                
                For full terms and conditions, please contact support@cqwealth.com
                """;
    }
    
    private String getDefaultPrivacyContent() {
        return """
                We are committed to protecting your privacy and ensuring the security of your personal information.
                
                Information We Collect:
                We collect personal information including name, email, phone number, and payment details to provide our services.
                
                How We Use Information:
                Your information is used to process memberships, calculate earnings, provide support, and send important updates.
                
                Information Sharing:
                We do not sell your personal information. We may share data with trusted partners for service delivery.
                
                Data Security:
                We implement industry-standard security measures to protect your personal and financial information.
                
                Your Rights:
                You have the right to access, update, or delete your personal information by contacting our support team.
                
                Contact:
                For questions about privacy, contact us at support@cqwealth.com
                """;
    }
}

