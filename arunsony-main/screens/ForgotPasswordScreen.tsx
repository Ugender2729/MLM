import React, { useState } from 'react';
import { StyleSheet, Text, View, TextInput, TouchableOpacity, KeyboardAvoidingView, Platform, useWindowDimensions } from 'react-native';
import { SafeAreaView } from 'react-native-safe-area-context';
import { apiServiceAxios } from '../services/api-axios';
import SimpleSuccessModal from '../components/SimpleSuccessModal';
import { showAlert } from '../utils/alert';

interface ForgotPasswordScreenProps {
  navigation: any;
}

export default function ForgotPasswordScreen({ navigation }: ForgotPasswordScreenProps) {
  const [email, setEmail] = useState('');
  const [isLoading, setIsLoading] = useState(false);
  const [showOTPSentSuccess, setShowOTPSentSuccess] = useState(false);
  const { width } = useWindowDimensions();

  const isWeb = Platform.OS === 'web';
  const isDesktopWeb = isWeb && width >= 1024;
  const isTabletWeb = isWeb && width >= 768 && width < 1024;

  const handleSendOtp = async () => {
    if (!email.trim()) {
      showAlert('Error', 'Please enter your email address');
      return;
    }

    // Basic email validation
    const emailRegex = /^[^\s@]+@[^\s@]+\.[^\s@]+$/;
    if (!emailRegex.test(email)) {
      showAlert('Error', 'Please enter a valid email address');
      return;
    }

    console.log('🔐 Forgot Password: Starting OTP request for email:', email);
    setIsLoading(true);
    
    try {
      console.log('🔐 Forgot Password: Calling API service...');
      const response = await apiServiceAxios.forgotPassword(email);
      console.log('🔐 Forgot Password: API response:', response);
      
      if (response.success) {
        console.log('🔐 Forgot Password: Success! Showing success modal');
        // Show success modal
        setShowOTPSentSuccess(true);
      } else {
        console.log('🔐 Forgot Password: API returned error:', response.message);
        if (response.error === 'Email Service Error') {
          showAlert(
            'Email Service Unavailable',
            'Our email service is currently experiencing configuration issues with Gmail SMTP. This is a backend configuration problem that needs to be fixed by the development team.\n\nFor now, please choose how you would like to proceed.',
            [
              { text: 'Try Registration', onPress: () => navigation.navigate('Join') },
              {
                text: 'Contact Support',
                style: 'cancel',
                isCancel: true,
                onPress: () => navigation.navigate('Support'),
              },
            ],
            { confirm: true }
          );
        } else if (response.error === 'Service Not Found') {
          showAlert(
            'Forgot Password Service Unavailable',
            'The forgot password feature is currently being updated on our servers. Please choose how you would like to proceed.',
            [
              { text: 'Try Registration', onPress: () => navigation.navigate('Join') },
              {
                text: 'Contact Support',
                style: 'cancel',
                isCancel: true,
                onPress: () => navigation.navigate('Support'),
              },
            ],
            { confirm: true }
          );
        } else {
          showAlert('Error', response.message || 'Failed to send OTP. Please try again.');
        }
      }
    } catch (error) {
      console.log('🔐 Forgot Password: Exception caught:', error);
      showAlert('Error', 'An error occurred. Please check your connection and try again.');
    } finally {
      setIsLoading(false);
    }
  };

  return (
    <SafeAreaView style={styles.container} edges={['top', 'left', 'right']}>
      <KeyboardAvoidingView 
        behavior={Platform.OS === 'ios' ? 'padding' : 'height'}
        style={styles.keyboardView}
      >
        <View style={[styles.content, isWeb && styles.contentWeb]}>
          <View
            style={[
              styles.card,
              isWeb && styles.cardWeb,
              isTabletWeb && styles.cardTablet,
              isDesktopWeb && styles.cardDesktop,
            ]}
          >
            {/* Header */}
            <View style={styles.header}>
              <TouchableOpacity 
                style={styles.backButton}
                onPress={() => navigation.goBack()}
              >
                <Text style={styles.backButtonText}>←</Text>
              </TouchableOpacity>
              <Text style={styles.headerTitle}>Forgot Password</Text>
              <View style={styles.placeholder} />
            </View>

            {/* Logo */}
            <View style={styles.logoContainer}>
              <Text style={[styles.logoIcon, isWeb && styles.logoIconWeb]}>🔐</Text>
              <Text style={[styles.logoText, isWeb && styles.logoTextWeb]}>Reset Password</Text>
              <Text style={styles.logoSubtext}>Enter your email to receive a reset code</Text>
            </View>

            {/* Form */}
            <View style={styles.formContainer}>
              <View style={styles.inputContainer}>
                <Text style={styles.inputLabel}>Email Address</Text>
                <TextInput
                  style={styles.input}
                  placeholder="Enter your email address"
                  placeholderTextColor="#666666"
                  value={email}
                  onChangeText={setEmail}
                  keyboardType="email-address"
                  autoCapitalize="none"
                  autoCorrect={false}
                />
              </View>

              <TouchableOpacity 
                style={[styles.sendButton, isLoading && styles.sendButtonDisabled]}
                onPress={handleSendOtp}
                disabled={isLoading}
              >
                <Text style={styles.sendButtonText}>
                  {isLoading ? 'Sending...' : 'Send Reset Code'}
                </Text>
              </TouchableOpacity>

              <View style={styles.helpContainer}>
                <Text style={styles.helpText}>
                  We'll send a 6-digit verification code to your email address. 
                  This code will expire in 5 minutes.
                </Text>
              </View>
            </View>
          </View>
        </View>
      </KeyboardAvoidingView>

      {/* OTP Sent Success Modal */}
      <SimpleSuccessModal
        visible={showOTPSentSuccess}
        onClose={() => {
          setShowOTPSentSuccess(false);
          navigation.navigate('ResetPassword', { email });
        }}
        title="OTP Sent!"
        message="A 6-digit OTP has been sent to your email address. Please check your inbox."
        duration={2000}
      />
    </SafeAreaView>
  );
}

const styles = StyleSheet.create({
  container: {
    flex: 1,
    backgroundColor: '#000000',
  },
  keyboardView: {
    flex: 1,
  },
  content: {
    flex: 1,
    padding: 20,
  },
  contentWeb: {
    padding: 0,
    paddingVertical: 40,
    alignItems: 'center',
    justifyContent: 'center',
  },
  card: {
    width: '100%',
  },
  cardWeb: {
    backgroundColor: '#0D0D0D',
    borderRadius: 20,
    padding: 28,
    borderWidth: 1,
    borderColor: '#1F1F1F',
    shadowColor: '#000000',
    shadowOpacity: 0.25,
    shadowRadius: 12,
    shadowOffset: { width: 0, height: 10 },
  },
  cardTablet: {
    maxWidth: 520,
  },
  cardDesktop: {
    maxWidth: 560,
  },
  header: {
    flexDirection: 'row',
    alignItems: 'center',
    justifyContent: 'space-between',
    marginBottom: 40,
  },
  backButton: {
    width: 40,
    height: 40,
    alignItems: 'center',
    justifyContent: 'center',
  },
  backButtonText: {
    fontSize: 24,
    color: '#FFD700',
  },
  headerTitle: {
    fontSize: 20,
    fontWeight: 'bold',
    color: '#FFFFFF',
  },
  placeholder: {
    width: 40,
  },
  logoContainer: {
    alignItems: 'center',
    marginBottom: 40,
  },
  logoIcon: {
    fontSize: 48,
    marginBottom: 10,
  },
  logoIconWeb: {
    fontSize: 56,
  },
  logoText: {
    fontSize: 24,
    fontWeight: 'bold',
    color: '#FFD700',
    marginBottom: 5,
  },
  logoTextWeb: {
    fontSize: 28,
  },
  logoSubtext: {
    fontSize: 16,
    color: '#CCCCCC',
    textAlign: 'center',
  },
  formContainer: {
    flex: 1,
    width: '100%',
  },
  inputContainer: {
    marginBottom: 30,
  },
  inputLabel: {
    fontSize: 16,
    fontWeight: 'bold',
    color: '#FFFFFF',
    marginBottom: 8,
  },
  input: {
    backgroundColor: '#1A1A1A',
    borderWidth: 1,
    borderColor: '#333333',
    borderRadius: 8,
    padding: 15,
    fontSize: 16,
    color: '#FFFFFF',
  },
  sendButton: {
    backgroundColor: '#FFD700',
    paddingVertical: 15,
    borderRadius: 8,
    alignItems: 'center',
    marginBottom: 30,
    width: '100%',
  },
  sendButtonText: {
    color: '#000000',
    fontSize: 18,
    fontWeight: 'bold',
  },
  sendButtonDisabled: {
    backgroundColor: '#333333',
    opacity: 0.7,
  },
  helpContainer: {
    backgroundColor: '#1A1A1A',
    padding: 20,
    borderRadius: 8,
    borderWidth: 1,
    borderColor: '#333333',
    width: '100%',
  },
  helpText: {
    fontSize: 14,
    color: '#CCCCCC',
    textAlign: 'center',
    lineHeight: 20,
  },
});
