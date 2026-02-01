-- Create Terms and Conditions table
CREATE TABLE IF NOT EXISTS terms_and_conditions (
    id BIGSERIAL PRIMARY KEY,
    type VARCHAR(50) NOT NULL,
    title VARCHAR(255) NOT NULL,
    content TEXT NOT NULL,
    version VARCHAR(20),
    is_active BOOLEAN DEFAULT TRUE,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_by BIGINT,
    CONSTRAINT fk_updated_by FOREIGN KEY (updated_by) REFERENCES users(user_id)
);

-- Create indexes for better performance
CREATE INDEX idx_terms_type ON terms_and_conditions(type);
CREATE INDEX idx_terms_active ON terms_and_conditions(is_active);
CREATE INDEX idx_terms_type_active ON terms_and_conditions(type, is_active);

-- Insert default Terms & Conditions
INSERT INTO terms_and_conditions (type, title, content, version, is_active)
VALUES (
    'TERMS',
    'Terms & Conditions',
    'By using CQ Wealth services, you agree to the following terms and conditions:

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

For full terms and conditions, please contact support@cqwealth.com',
    '1.0',
    TRUE
) ON CONFLICT DO NOTHING;

-- Insert default Privacy Policy
INSERT INTO terms_and_conditions (type, title, content, version, is_active)
VALUES (
    'PRIVACY',
    'Privacy Policy',
    'We are committed to protecting your privacy and ensuring the security of your personal information.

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
For questions about privacy, contact us at support@cqwealth.com',
    '1.0',
    TRUE
) ON CONFLICT DO NOTHING;

-- Grant permissions (adjust based on your database user)
-- GRANT SELECT ON terms_and_conditions TO your_app_user;
-- GRANT INSERT, UPDATE ON terms_and_conditions TO your_admin_user;

