import React, { createContext, useContext, useState, ReactNode, useEffect, useRef } from 'react';
import AsyncStorage from '@react-native-async-storage/async-storage';
import { eventBus } from '../utils/eventBus';
import LoadingScreen from './LoadingScreen';
import { apiServiceAxios, User, LoginRequest, RegisterRequest } from '../services/api-axios';

interface AuthContextType {
  isAuthenticated: boolean;
  hasPaid: boolean;
  login: (email: string, password: string) => Promise<boolean>;
  register: (userData: RegisterRequest) => Promise<{ success: boolean; message: string; needsOtp?: boolean }>;
  logout: () => Promise<void>;
  forceLogout: () => Promise<void>;
  user: User | null;
  resetSessionTimer: () => void;
  isLoading: boolean;
  checkPaymentStatus: () => Promise<void>;
  updatePaymentStatus: (hasPaid: boolean) => void;
  updateUserBalance: (newBalance: number) => void;
}

const AuthContext = createContext<AuthContextType | undefined>(undefined);

interface AuthProviderProps {
  children: ReactNode;
}

export function AuthProvider({ children }: AuthProviderProps) {
  const [isAuthenticated, setIsAuthenticated] = useState(false);
  const [hasPaid, setHasPaid] = useState(false);
  const [user, setUser] = useState<User | null>(null);
  const [isLoading, setIsLoading] = useState(true);
  const sessionTimeoutRef = useRef<NodeJS.Timeout | null>(null);
  
  // Session timeout after 30 minutes of inactivity
  const SESSION_TIMEOUT = 30 * 60 * 1000;

  // Check for existing authentication on app start
  useEffect(() => {
    checkAuthState();
  }, []);

  // Set up session timeout when authenticated
  useEffect(() => {
    if (isAuthenticated) {
      resetSessionTimer();
    } else {
      clearSessionTimeout();
    }
  }, [isAuthenticated]);

  // Listen for suspension events from API service
  useEffect(() => {
    const suspensionListener = eventBus.addListener('FORCE_LOGOUT_SUSPENDED', async () => {
      console.log('🔴 [SUSPENSION] Received suspension event - forcing logout');
      await logout();
    });

    return () => {
      suspensionListener.remove();
    };
  }, []);

  const clearSessionTimeout = () => {
    if (sessionTimeoutRef.current) {
      clearTimeout(sessionTimeoutRef.current);
      sessionTimeoutRef.current = null;
    }
  };

  const resetSessionTimer = () => {
    clearSessionTimeout();
    if (isAuthenticated) {
      sessionTimeoutRef.current = setTimeout(async () => {
        console.log('⏱️ [SESSION] Session expired due to inactivity');
        await logout();
      }, SESSION_TIMEOUT);
    }
  };

  const checkAuthState = async () => {
    console.log('🔍 [AUTH CHECK] Checking authentication state on app start...');
    try {
      const token = await AsyncStorage.getItem('token');
      const refreshToken = await AsyncStorage.getItem('refreshToken');
      const userData = await AsyncStorage.getItem('user');
      const paymentStatus = await AsyncStorage.getItem('hasPaid');
      
      console.log('🔍 [AUTH CHECK] Storage values:', {
        hasToken: !!token,
        hasRefreshToken: !!refreshToken,
        hasUserData: !!userData,
        hasPaymentStatus: !!paymentStatus,
      });
      
      if (token && refreshToken && userData) {
        console.log('🔍 [AUTH CHECK] ✅ Found stored auth data, restoring session...');
        const parsedUser = JSON.parse(userData);
        // Add refresh token to user object
        parsedUser.refreshToken = refreshToken;
        
        console.log('🔍 [AUTH CHECK] User data:', {
          email: parsedUser.email,
          userId: parsedUser.userId,
          hasReferralCode: !!(parsedUser.refer || parsedUser.referralCode),
        });
        
        apiServiceAxios.setTokens(token, refreshToken);
        setUser(parsedUser);
        setIsAuthenticated(true);
        
        // Check payment status
        if (paymentStatus) {
          const hasPaid = JSON.parse(paymentStatus);
          setHasPaid(hasPaid);
          console.log('🔍 [AUTH CHECK] Payment status from storage:', hasPaid);
        } else {
          console.log('🔍 [AUTH CHECK] No payment status in storage, checking backend...');
          // Check payment status from backend
          await checkPaymentStatus();
        }
        
        // Log access details for debugging
        const hasReferralCode = !!(parsedUser.refer || parsedUser.referralCode);
        const currentHasPaid = paymentStatus ? JSON.parse(paymentStatus) : false;
        const hasFullAccess = currentHasPaid || hasReferralCode;
        
        console.log('🔍 [AUTH CHECK] Access Details:', {
          hasPaid: currentHasPaid,
          hasReferralCode,
          referralCode: parsedUser.refer || parsedUser.referralCode,
          hasFullAccess
        });
        console.log('🔍 [AUTH CHECK] ✅ Session restored successfully');
      } else {
        console.log('🔍 [AUTH CHECK] ❌ No stored auth data found, user needs to login');
        setIsAuthenticated(false);
        setUser(null);
        setHasPaid(false);
      }
    } catch (error) {
      console.log('🔍 [AUTH CHECK] ❌ Error checking auth state:', error);
      setIsAuthenticated(false);
      setUser(null);
      setHasPaid(false);
    } finally {
      setIsLoading(false);
      console.log('🔍 [AUTH CHECK] ✅ Auth check completed');
    }
  };

  const login = async (email: string, password: string): Promise<boolean> => {
    console.log('🔐 [LOGIN] Attempting login with email:', email);
    console.log('🔐 [LOGIN] Current state before login - isAuthenticated:', isAuthenticated);
    
    try {
      // Step 1: Verify no existing auth data (should be cleared after logout)
      console.log('🔐 [LOGIN] Step 1: Checking for existing auth data...');
      const existingToken = await AsyncStorage.getItem('token');
      const existingUser = await AsyncStorage.getItem('user');
      if (existingToken || existingUser) {
        console.log('🔐 [LOGIN] ⚠️ Warning: Found existing auth data before login:', {
          hasToken: !!existingToken,
          hasUser: !!existingUser,
        });
        console.log('🔐 [LOGIN] Clearing existing data before login...');
        await AsyncStorage.removeItem('token');
        await AsyncStorage.removeItem('refreshToken');
        await AsyncStorage.removeItem('user');
        await AsyncStorage.removeItem('hasPaid');
        console.log('🔐 [LOGIN] ✅ Existing data cleared');
      } else {
        console.log('🔐 [LOGIN] ✅ No existing auth data found (clean state)');
      }
      
      // Step 2: Call login API
      console.log('🔐 [LOGIN] Step 2: Calling login API...');
      const response = await apiServiceAxios.login({ email, password });
      
      if (response.success && response.data) {
        console.log('🔐 [LOGIN] ✅ API login successful');
        const { token, accessToken, refreshToken, ...userData } = response.data;
        
        // Use accessToken if available, otherwise fall back to token for backward compatibility
        const finalAccessToken = accessToken || token;
        console.log('🔐 [LOGIN] Tokens received:', {
          hasAccessToken: !!finalAccessToken,
          hasRefreshToken: !!refreshToken,
        });
        
        // Create user object from the response data
        const user = {
          id: userData.userId,
          userId: userData.userId, // Add userId field for compatibility
          name: userData.name,
          email: userData.email,
          phoneNumber: userData.phoneNumber,
          status: userData.status,
          refer: userData.refer,
          referralCount: userData.referralCount,
          walletBalance: userData.walletBalance,
          hasPaidActivation: userData.hasPaidActivation,
          isFirstOrder: userData.isFirstOrder,
          refreshToken: refreshToken // Include refresh token in user object
        };
        
        console.log('🔐 [LOGIN] User data:', {
          email: user.email,
          userId: user.userId,
          name: user.name,
          hasReferralCode: !!(user.refer || userData.referralCode),
        });
        
        // Step 3: Store tokens and user data
        console.log('🔐 [LOGIN] Step 3: Storing tokens and user data...');
        await AsyncStorage.setItem('token', finalAccessToken);
        if (refreshToken) {
          await AsyncStorage.setItem('refreshToken', refreshToken);
        }
        await AsyncStorage.setItem('user', JSON.stringify(user));
        
        // Verify storage
        const storedToken = await AsyncStorage.getItem('token');
        const storedUser = await AsyncStorage.getItem('user');
        console.log('🔐 [LOGIN] Storage verification:', {
          tokenStored: !!storedToken,
          userStored: !!storedUser,
        });
        
        // Step 4: Set API tokens and update state
        console.log('🔐 [LOGIN] Step 4: Setting API service tokens...');
        if (refreshToken) {
          apiServiceAxios.setTokens(finalAccessToken, refreshToken);
        } else {
          apiServiceAxios.setToken(finalAccessToken);
        }
        setUser(user);
        
        // Step 5: Set payment status
        console.log('🔐 [LOGIN] Step 5: Setting payment status...');
        const hasPaid = userData.hasPaidActivation || false;
        setHasPaid(hasPaid);
        await AsyncStorage.setItem('hasPaid', JSON.stringify(hasPaid));
        console.log('🔐 [LOGIN] Payment status set:', hasPaid);
        
        // Step 6: Load stored referral code if available
        const storedReferralCode = await AsyncStorage.getItem('userReferralCode');
        if (storedReferralCode) {
          console.log('🔐 [LOGIN] Loading stored referral code:', storedReferralCode);
          user.refer = storedReferralCode;
          user.referralCode = storedReferralCode;
          await AsyncStorage.setItem('user', JSON.stringify(user));
        }
        
        // Step 7: Check access level
        const hasReferralCode = !!(userData.refer || userData.referralCode);
        const hasFullAccess = hasPaid || hasReferralCode;
        
        if (hasFullAccess) {
          console.log('🔐 [LOGIN] ✅ User has full access - CQ Wealth activated');
          console.log('🔐 [LOGIN] Access details:', { hasPaid, hasReferralCode, referralCode: userData.refer || userData.referralCode });
        } else {
          console.log('🔐 [LOGIN] ⚠️ User needs to complete CQ Wealth activation');
        }
        
        // Step 8: Set authenticated state (with delay for UI)
        console.log('🔐 [LOGIN] Step 6: Setting authenticated state...');
        setTimeout(() => {
          setIsAuthenticated(true);
          console.log('🔐 [LOGIN] ✅ Authentication state set to true');
          console.log('🔐 [LOGIN] Final state - isAuthenticated: true, user:', user.email);
        }, 2500); // 2.5 seconds delay
        
        console.log('🔐 [LOGIN] ✅ Login successful, user authenticated');
        return true;
      } else {
        console.log('🔐 [LOGIN] ❌ Login failed:', response.message);
        // Check if it's a suspended account error
        if (response.message && (response.message.includes('suspended') || response.message.includes('inactive'))) {
          throw new Error(response.message);
        }
        return false;
      }
    } catch (error: any) {
      console.log('🔐 [LOGIN] ❌ Login error:', error);
      // Check if it's a suspended account error
      if (error.message === 'ACCOUNT_SUSPENDED' || error.message?.includes('suspended') || error.message?.includes('inactive')) {
        throw error; // Re-throw so LoginScreen can handle it
      }
      return false;
    }
  };

  const register = async (userData: RegisterRequest): Promise<{ success: boolean; message: string; needsOtp?: boolean }> => {
    console.log('Attempting registration with email:', userData.email);
    
    try {
      const response = await apiServiceAxios.register(userData);
      
      if (response.success) {
        console.log('Registration successful');
        return {
          success: true,
          message: response.message,
          needsOtp: false // OTP handling can be added later if needed
        };
      } else {
        console.log('Registration failed:', response.message);
        return {
          success: false,
          message: response.message
        };
      }
    } catch (error) {
      console.log('Registration error:', error);
      return {
        success: false,
        message: 'An error occurred during registration'
      };
    }
  };

  const refreshToken = async () => {
    try {
      console.log('🔄 Attempting to refresh JWT token...');
      const refreshToken = await AsyncStorage.getItem('refreshToken');
      if (!refreshToken) {
        console.log('❌ No refresh token found');
        return false;
      }

      const response = await fetch('https://asmlmbackend-production.up.railway.app/api/users/refresh-token', {
        method: 'POST',
        headers: {
          'Content-Type': 'application/json',
        },
        body: JSON.stringify({ refreshToken })
      });

      if (response.ok) {
        const data = await response.json();
        console.log('✅ Token refreshed successfully');
        
        // Update stored tokens
        await AsyncStorage.setItem('token', data.accessToken);
        if (data.refreshToken) {
          await AsyncStorage.setItem('refreshToken', data.refreshToken);
        }
        
        // Update API service tokens
        apiServiceAxios.setToken(data.accessToken);
        if (data.refreshToken) {
          apiServiceAxios.setRefreshToken(data.refreshToken);
        }
        
        return true;
      } else {
        console.log('❌ Token refresh failed:', response.status);
        return false;
      }
    } catch (error) {
      console.log('❌ Token refresh error:', error);
      return false;
    }
  };

  const checkPaymentStatus = async () => {
    try {
      // Check if user has made their first payment (₹1 for testing)
      if (user && user.id) {
        try {
          // Use the new payment status endpoint
          const response = await apiServiceAxios.getUserPaymentStatus(parseInt(user.id));
          if (response.success && response.data) {
            const hasPaidActivation = response.data.hasPaidActivation;
            setHasPaid(hasPaidActivation);
            await AsyncStorage.setItem('hasPaid', JSON.stringify(hasPaidActivation));
            console.log('Payment status checked from backend:', hasPaidActivation);
          } else {
            // Fallback to payment history check
            const historyResponse = await apiServiceAxios.getPaymentHistory();
            if (historyResponse.success && historyResponse.data) {
              const hasCompletedPayment = historyResponse.data.some((payment: any) => 
                payment.status === 'COMPLETED' && payment.amount >= 1
              );
              setHasPaid(hasCompletedPayment);
              await AsyncStorage.setItem('hasPaid', JSON.stringify(hasCompletedPayment));
              console.log('Payment status checked from payment history:', hasCompletedPayment);
            } else {
              // Final fallback to wallet balance check
              const hasMadePayment = user.walletBalance && user.walletBalance >= 1;
              setHasPaid(hasMadePayment);
              await AsyncStorage.setItem('hasPaid', JSON.stringify(hasMadePayment));
              console.log('Payment status checked from wallet balance (fallback):', hasMadePayment);
            }
          }
        } catch (backendError) {
          console.log('Backend payment check failed, using fallback:', backendError);
          // Fallback to wallet balance check
          const hasMadePayment = user.walletBalance && user.walletBalance >= 1;
          setHasPaid(hasMadePayment);
          await AsyncStorage.setItem('hasPaid', JSON.stringify(hasMadePayment));
          console.log('Payment status checked from wallet balance (fallback):', hasMadePayment);
        }
      }
    } catch (error) {
      console.log('Error checking payment status:', error);
    }
  };

  const updatePaymentStatus = async (paid: boolean) => {
    setHasPaid(paid);
    await AsyncStorage.setItem('hasPaid', JSON.stringify(paid));
    console.log('Payment status updated:', paid);
  };

  const updateUserBalance = (newBalance: number) => {
    if (user) {
      const updatedUser = { ...user, walletBalance: newBalance };
      setUser(updatedUser);
      AsyncStorage.setItem('user', JSON.stringify(updatedUser));
      console.log('User balance updated:', newBalance);
    }
  };

  const logout = async () => {
    console.log('🚪 [LOGOUT] ==========================================');
    console.log('🚪 [LOGOUT] LOGOUT FUNCTION CALLED!');
    console.log('🚪 [LOGOUT] Starting logout process...');
    console.log('🚪 [LOGOUT] Current state - isAuthenticated:', isAuthenticated, 'user:', user?.email);
    console.log('🚪 [LOGOUT] ==========================================');
    
    try {
      // Step 1: Clear API tokens first
      console.log('🚪 [LOGOUT] Step 1: Clearing API service tokens...');
      apiServiceAxios.clearToken();
      console.log('🚪 [LOGOUT] ✅ API tokens cleared from memory');
      
      // Step 2: Clear AsyncStorage items
      console.log('🚪 [LOGOUT] Step 2: Clearing AsyncStorage items...');
      const itemsToRemove = ['token', 'refreshToken', 'user', 'hasPaid', 'userReferralCode'];
      
      for (const item of itemsToRemove) {
        try {
          await AsyncStorage.removeItem(item);
          console.log(`🚪 [LOGOUT] ✅ Removed: ${item}`);
        } catch (error) {
          console.log(`🚪 [LOGOUT] ⚠️ Error removing ${item}:`, error);
        }
      }
      
      // Step 3: Verify storage is cleared (critical for web)
      console.log('🚪 [LOGOUT] Step 3: Verifying storage is cleared...');
      const verifyItems = await Promise.all([
        AsyncStorage.getItem('token'),
        AsyncStorage.getItem('refreshToken'),
        AsyncStorage.getItem('user'),
        AsyncStorage.getItem('hasPaid'),
      ]);
      
      const allCleared = verifyItems.every(item => item === null);
      if (allCleared) {
        console.log('🚪 [LOGOUT] ✅ Verification: All storage items cleared successfully');
      } else {
        console.log('🚪 [LOGOUT] ⚠️ Warning: Some items still in storage:', {
          token: verifyItems[0] ? 'EXISTS' : 'cleared',
          refreshToken: verifyItems[1] ? 'EXISTS' : 'cleared',
          user: verifyItems[2] ? 'EXISTS' : 'cleared',
          hasPaid: verifyItems[3] ? 'EXISTS' : 'cleared',
        });
        // Force clear all if verification failed
        try {
          await AsyncStorage.clear();
          console.log('🚪 [LOGOUT] ✅ Force cleared all storage');
        } catch (clearError) {
          console.log('🚪 [LOGOUT] ❌ Error force clearing storage:', clearError);
        }
      }
      
      // Step 4: Clear session timeout
      console.log('🚪 [LOGOUT] Step 4: Clearing session timeout...');
      clearSessionTimeout();
      console.log('🚪 [LOGOUT] ✅ Session timeout cleared');
      
      // Step 5: Reset state (must be last to prevent race conditions)
      console.log('🚪 [LOGOUT] Step 5: Resetting React state...');
      setUser(null);
      setIsAuthenticated(false);
      setHasPaid(false);
      console.log('🚪 [LOGOUT] ✅ React state reset');
      
      // Step 6: Final verification
      console.log('🚪 [LOGOUT] Step 6: Final state check...');
      const finalToken = await AsyncStorage.getItem('token');
      const finalUser = await AsyncStorage.getItem('user');
      console.log('🚪 [LOGOUT] Final verification:', {
        tokenInStorage: finalToken ? 'EXISTS' : 'cleared',
        userInStorage: finalUser ? 'EXISTS' : 'cleared',
        reactState: { isAuthenticated: false, hasPaid: false, user: null },
      });
      
      console.log('🚪 [LOGOUT] ✅ Logout completed successfully');
    } catch (error) {
      console.log('🚪 [LOGOUT] ❌ Error during logout:', error);
      // Even on error, reset state to ensure UI updates
      setUser(null);
      setIsAuthenticated(false);
      setHasPaid(false);
      apiServiceAxios.clearToken();
      clearSessionTimeout();
    }
  };

  const forceLogout = async () => {
    console.log('🔄 [FORCE LOGOUT] Starting force logout - clearing all tokens and forcing fresh login');
    console.log('🔄 [FORCE LOGOUT] Current state - isAuthenticated:', isAuthenticated, 'user:', user?.email);
    
    // First, do regular logout
    await logout();
    
    // Then force clear everything
    console.log('🔄 [FORCE LOGOUT] Force clearing ALL AsyncStorage data...');
    try {
      await AsyncStorage.clear();
      console.log('🔄 [FORCE LOGOUT] ✅ All storage cleared');
      
      // Verify everything is cleared
      const allKeys = await AsyncStorage.getAllKeys();
      console.log('🔄 [FORCE LOGOUT] Remaining keys after clear:', allKeys);
      if (allKeys.length > 0) {
        console.log('🔄 [FORCE LOGOUT] ⚠️ Warning: Some keys still remain, removing individually...');
        for (const key of allKeys) {
          await AsyncStorage.removeItem(key);
          console.log(`🔄 [FORCE LOGOUT] Removed remaining key: ${key}`);
        }
      }
      
      // Final verification
      const finalKeys = await AsyncStorage.getAllKeys();
      console.log('🔄 [FORCE LOGOUT] Final keys check:', finalKeys.length === 0 ? '✅ All cleared' : `⚠️ ${finalKeys.length} keys remain`);
      
      // Reset state again to be safe
      setUser(null);
      setIsAuthenticated(false);
      setHasPaid(false);
      apiServiceAxios.clearToken();
      clearSessionTimeout();
      
      console.log('🔄 [FORCE LOGOUT] ✅ Force logout completed');
    } catch (error) {
      console.log('🔄 [FORCE LOGOUT] ❌ Error clearing storage:', error);
    }
  };

  const value = {
    isAuthenticated,
    hasPaid,
    login,
    register,
    logout,
    forceLogout,
    user,
    refreshToken,
    resetSessionTimer,
    isLoading,
    checkPaymentStatus,
    updatePaymentStatus,
    updateUserBalance
  };

  if (isLoading) {
    return <LoadingScreen />;
  }

  return (
    <AuthContext.Provider value={value}>
      {children}
    </AuthContext.Provider>
  );
}

export function useAuth() {
  const context = useContext(AuthContext);
  if (context === undefined) {
    throw new Error('useAuth must be used within an AuthProvider');
  }
  return context;
}
