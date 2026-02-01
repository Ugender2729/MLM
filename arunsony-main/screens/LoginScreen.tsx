import React, { useState } from 'react';
import { StyleSheet, Text, View, TextInput, TouchableOpacity, KeyboardAvoidingView, Platform, ScrollView, Linking, useWindowDimensions } from 'react-native';
import { SafeAreaView } from 'react-native-safe-area-context';
import { useAuth } from '../components/AuthContext';
import LoadingButton from '../components/LoadingButton';
import FullscreenLoader from '../components/FullscreenLoader';
import SimpleSuccessModal from '../components/SimpleSuccessModal';
import { showAlert } from '../utils/alert';

interface LoginScreenProps {
  navigation: any;
}

export default function LoginScreen({ navigation }: LoginScreenProps) {
  const [email, setEmail] = useState('');
  const [password, setPassword] = useState('');
  const [isLoading, setIsLoading] = useState(false);
  const [showPassword, setShowPassword] = useState(false);
  const [showSuccess, setShowSuccess] = useState(false);
  const [validationErrors, setValidationErrors] = useState<{ email?: string; password?: string }>({});
  const { login } = useAuth();
  const { width } = useWindowDimensions();

  const isWeb = Platform.OS === 'web';
  const isDesktopWeb = isWeb && width >= 1024;
  const isTabletWeb = isWeb && width >= 768 && width < 1024;

  const validateForm = () => {
    const trimmedEmail = email.trim();
    const trimmedPassword = password.trim();
    const errors: { email?: string; password?: string } = {};

    if (!trimmedEmail) {
      errors.email = 'Email is required.';
    } else if (!/^[^\s@]+@[^\s@]+\.[^\s@]+$/.test(trimmedEmail)) {
      errors.email = 'Enter a valid email address.';
    }

    if (!trimmedPassword) {
      errors.password = 'Password is required.';
    } else if (trimmedPassword.length < 6) {
      errors.password = 'Password must be at least 6 characters.';
    }

    setValidationErrors(errors);
    const isValid = Object.keys(errors).length === 0;

    if (!isValid) {
      showAlert(
        'Validation Error',
        'Please fix the highlighted fields before continuing.',
        [{ text: 'OK', style: 'cancel', isCancel: true }]
      );
    }

    return isValid;
  };

  const handleLogin = async () => {
    if (!validateForm()) {
      return;
    }

    setIsLoading(true);
    try {
      const success = await login(email, password);
      if (success) {
        console.log('Login successful');
        setIsLoading(false);
        // Show simple success modal
        setShowSuccess(true);
        // Navigation will be handled automatically by the auth context
      } else {
        showAlert(
          'Login Failed',
          'Invalid email or password. Please check your credentials and try again.',
          [
            { text: 'Retry', style: 'cancel', isCancel: true },
            {
              text: 'Reset Password',
              onPress: () => navigation.navigate('ForgotPassword'),
            },
          ],
          { confirm: true }
        );
        setIsLoading(false);
      }
    } catch (error: any) {
      setIsLoading(false);
      // Check if it's a suspended account error
      if (error.message === 'ACCOUNT_SUSPENDED' || error.message?.includes('suspended')) {
        showAlert(
          'Account Suspended',
          'Your account has been suspended.\n\nSupport Contact:\n📧 info@camelq.info\n📞 +91 9059614343\n\nChoose how you want to reach our support team.',
          [
            {
              text: 'Email Support',
              style: 'cancel',
              isCancel: true,
              onPress: () => {
                Linking.openURL('mailto:info@camelq.info?subject=Account%20Suspension%20Appeal');
              }
            },
            {
              text: 'Call Support',
              onPress: () => {
                Linking.openURL('tel:+919059614343');
              }
            }
          ],
          { confirm: true }
        );
      } else if (error.message?.includes('inactive')) {
        showAlert(
          'Account Inactive',
          `${error.message || 'Your account is not active.'}\n\nSupport Contact:\n📧 info@camelq.info\n📞 +91 9059614343\n\nWould you like to contact support now?`,
          [
            {
              text: 'Call Support',
              onPress: () => {
                Linking.openURL('tel:+919059614343');
              }
            },
            {
              text: 'Email Support',
              style: 'cancel',
              isCancel: true,
              onPress: () => {
                Linking.openURL('mailto:info@camelq.info?subject=Account%20Access%20Issue');
              }
            }
          ],
          { confirm: true }
        );
      } else {
        showAlert(
          'Error',
          'An error occurred during login. Please check your connection and try again.',
          [{ text: 'OK', style: 'cancel', isCancel: true }]
        );
      }
    }
  };

  return (
    <SafeAreaView style={styles.container} edges={['top', 'left', 'right']}>
      <KeyboardAvoidingView 
        behavior={Platform.OS === 'ios' ? 'padding' : 'height'}
        style={styles.keyboardView}
      >
        <ScrollView 
          style={styles.scrollView}
          contentContainerStyle={styles.scrollContent}
          showsVerticalScrollIndicator={false}
          keyboardShouldPersistTaps="handled"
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
              <View style={[styles.header, isWeb && styles.headerWeb]}>
                <TouchableOpacity 
                  style={styles.backButton}
                  onPress={() => navigation.goBack()}
                >
                  <Text style={styles.backButtonText}>←</Text>
                </TouchableOpacity>
                <Text style={styles.headerTitle}>Login</Text>
                <View style={styles.placeholder} />
              </View>

              {/* Logo */}
              <View style={styles.logoContainer}>
                <Text style={[styles.logoIcon, isWeb && styles.logoIconWeb]}>👑</Text>
                <Text style={[styles.logoText, isWeb && styles.logoTextWeb]}>CQ Wealth</Text>
              </View>

              {/* Login Form */}
              <View style={styles.formContainer}>
                <View style={styles.inputContainer}>
                  <Text style={styles.inputLabel}>Email</Text>
                  <TextInput
                    style={[
                      styles.input,
                      validationErrors.email && styles.inputError,
                    ]}
                    placeholder="Enter your email"
                    placeholderTextColor="#666666"
                    value={email}
                    onChangeText={(value) => {
                      setEmail(value);
                      if (validationErrors.email) {
                        setValidationErrors((prev) => ({ ...prev, email: undefined }));
                      }
                    }}
                    keyboardType="email-address"
                    autoCapitalize="none"
                  />
                  {validationErrors.email && (
                    <Text style={styles.errorText}>{validationErrors.email}</Text>
                  )}
                </View>

                <View style={styles.inputContainer}>
                  <Text style={styles.inputLabel}>Password</Text>
                  <View
                    style={[
                      styles.passwordContainer,
                      validationErrors.password && styles.inputError,
                    ]}
                  >
                    <TextInput
                      style={styles.passwordInput}
                      placeholder="Enter your password"
                      placeholderTextColor="#666666"
                      value={password}
                      onChangeText={(value) => {
                        setPassword(value);
                        if (validationErrors.password) {
                          setValidationErrors((prev) => ({ ...prev, password: undefined }));
                        }
                      }}
                      secureTextEntry={!showPassword}
                    />
                    <TouchableOpacity
                      style={styles.eyeButton}
                      onPress={() => setShowPassword(!showPassword)}
                    >
                      <Text style={styles.eyeIcon}>
                        {showPassword ? '👁️' : '👁️‍🗨️'}
                      </Text>
                    </TouchableOpacity>
                  </View>
                  {validationErrors.password && (
                    <Text style={styles.errorText}>{validationErrors.password}</Text>
                  )}
                </View>

                <TouchableOpacity 
                  style={styles.forgotPassword}
                  onPress={() => navigation.navigate('ForgotPassword')}
                >
                  <Text style={styles.forgotPasswordText}>Forgot Password?</Text>
                </TouchableOpacity>

                <LoadingButton
                  title="Login"
                  onPress={handleLogin}
                  loading={isLoading}
                  loadingText="Signing you in..."
                  variant="primary"
                  size="large"
                  style={styles.loginButton}
                />

                <View style={styles.divider}>
                  <View style={styles.dividerLine} />
                  <Text style={styles.dividerText}>OR</Text>
                  <View style={styles.dividerLine} />
                </View>

                <TouchableOpacity 
                  style={styles.registerButton}
                  onPress={() => navigation.navigate('Join')}
                >
                  <Text style={styles.registerButtonText}>Create New Account</Text>
                </TouchableOpacity>
              </View>
            </View>
          </View>
        </ScrollView>
      </KeyboardAvoidingView>

      {/* Simple Success Modal */}
      <SimpleSuccessModal
        visible={showSuccess}
        onClose={() => setShowSuccess(false)}
        title="Login Successful"
        message="Welcome back to CQ Wealth!"
        duration={2000}
      />

      {/* Loading Overlay */}
      <FullscreenLoader
        visible={isLoading}
        title="Signing you in..."
        message="Please wait while we authenticate your account"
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
  scrollView: {
    flex: 1,
  },
  scrollContent: {
    flexGrow: 1,
  },
  content: {
    flex: 1,
    padding: 20,
    minHeight: '100%',
  },
  contentWeb: {
    padding: 0,
    alignItems: 'center',
    justifyContent: 'center',
    paddingVertical: 40,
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
    shadowOffset: { width: 0, height: 8 },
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
  headerWeb: {
    marginBottom: 32,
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
    marginBottom: 50,
  },
  logoIcon: {
    fontSize: 48,
    marginBottom: 10,
  },
  logoText: {
    fontSize: 24,
    fontWeight: 'bold',
    color: '#FFD700',
  },
  logoIconWeb: {
    fontSize: 56,
  },
  logoTextWeb: {
    fontSize: 28,
  },
  formContainer: {
    flex: 1,
    width: '100%',
  },
  inputContainer: {
    marginBottom: 20,
  },
  inputError: {
    borderColor: '#FF5A5F',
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
  passwordContainer: {
    flexDirection: 'row',
    alignItems: 'center',
    backgroundColor: '#1A1A1A',
    borderWidth: 1,
    borderColor: '#333333',
    borderRadius: 8,
  },
  passwordInput: {
    flex: 1,
    padding: 15,
    fontSize: 16,
    color: '#FFFFFF',
  },
  eyeButton: {
    padding: 15,
    paddingLeft: 10,
  },
  eyeIcon: {
    fontSize: 20,
  },
  errorText: {
    color: '#FF5A5F',
    marginTop: 6,
    fontSize: 12,
  },
  forgotPassword: {
    alignSelf: 'flex-end',
    marginBottom: 30,
  },
  forgotPasswordText: {
    color: '#FFD700',
    fontSize: 14,
    textDecorationLine: 'underline',
  },
  loginButton: {
    backgroundColor: '#FFD700',
    paddingVertical: 15,
    borderRadius: 8,
    alignItems: 'center',
    marginBottom: 20,
    width: '100%',
  },
  loginButtonText: {
    color: '#000000',
    fontSize: 18,
    fontWeight: 'bold',
  },
  loginButtonDisabled: {
    backgroundColor: '#333333',
    opacity: 0.7,
  },
  divider: {
    flexDirection: 'row',
    alignItems: 'center',
    marginVertical: 20,
  },
  dividerLine: {
    flex: 1,
    height: 1,
    backgroundColor: '#333333',
  },
  dividerText: {
    color: '#666666',
    marginHorizontal: 15,
    fontSize: 14,
  },
  registerButton: {
    borderWidth: 1,
    borderColor: '#FFD700',
    paddingVertical: 15,
    borderRadius: 8,
    alignItems: 'center',
    width: '100%',
  },
  registerButtonText: {
    color: '#FFD700',
    fontSize: 16,
    fontWeight: 'bold',
  },
});
