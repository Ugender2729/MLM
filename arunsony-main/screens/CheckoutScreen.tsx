import React, { useState, useEffect } from 'react';
import {
  View,
  Text,
  StyleSheet,
  ScrollView,
  TouchableOpacity,
  ActivityIndicator,
  TextInput,
} from 'react-native';
import { SafeAreaView } from 'react-native-safe-area-context';
import { useNavigation, useRoute } from '@react-navigation/native';
import AntDesign from '@expo/vector-icons/AntDesign';
// Use unified razorpayService which resolves to web/native automatically
import { razorpayService } from '../services/razorpayService';
import AsyncStorage from '@react-native-async-storage/async-storage';
import { useAuth } from '../components/AuthContext';
import { apiService } from '../services/apiService';
import { apiServiceAxios } from '../services/api-axios';
import SimpleSuccessModal from '../components/SimpleSuccessModal';
import FullscreenLoader from '../components/FullscreenLoader';
import { showAlert } from '../utils/alert';

interface CartItem {
  productId: number;
  quantity: number;
}

interface Product {
  id: number;
  productName: string;
  name: string;
  price: number;
}

interface RouteParams {
  cart: CartItem[];
  totalPrice: number;
  isFirstOrder: boolean;
}

const CheckoutScreen: React.FC = () => {
  const navigation = useNavigation();
  const route = useRoute();
  const { user, updatePaymentStatus } = useAuth();
  const { cart, totalPrice, isFirstOrder } = route.params as RouteParams;
  
  const [products, setProducts] = useState<Product[]>([]);
  const [shippingName, setShippingName] = useState('');
  const [shippingPhone, setShippingPhone] = useState('');
  const [shippingAddress, setShippingAddress] = useState('');
  const [shippingCity, setShippingCity] = useState('');
  const [shippingState, setShippingState] = useState('');
  const [shippingPincode, setShippingPincode] = useState('');
  const [loading, setLoading] = useState(false);
  const [processingPayment, setProcessingPayment] = useState(false);
  const [showPaymentSuccess, setShowPaymentSuccess] = useState(false);
  const [shippingErrors, setShippingErrors] = useState({
    name: '',
    phone: '',
    address: '',
    city: '',
    state: '',
    pincode: '',
  });

  type ShippingField = keyof typeof shippingErrors;

  const handleShippingChange = (field: ShippingField, value: string) => {
    switch (field) {
      case 'name':
        setShippingName(value);
        break;
      case 'phone':
        setShippingPhone(value);
        break;
      case 'address':
        setShippingAddress(value);
        break;
      case 'city':
        setShippingCity(value);
        break;
      case 'state':
        setShippingState(value);
        break;
      case 'pincode':
        setShippingPincode(value);
        break;
      default:
        break;
    }

    if (shippingErrors[field]) {
      setShippingErrors(prev => ({ ...prev, [field]: '' }));
    }
  };

  useEffect(() => {
    loadProducts();
  }, []);

  const loadProducts = async () => {
    try {
      const response = await apiService.getProducts();
      setProducts((response.data as Product[]) || []);
    } catch (error) {
      console.error('Error loading products:', error);
      setProducts([]);
    }
  };

  const getProductDetails = (productId: number) => {
    return products?.find(p => p.id === productId);
  };

  const createOrder = async () => {
    try {
      setLoading(true);
      
      const orderItems = cart.map(item => ({
        productId: item.productId,
        quantity: item.quantity
      }));

      const userId = Number(user?.userId || user?.id || 0);
      console.log('Creating order with userId:', userId, 'User object:', user);
      
      // Use new backend endpoint with Razorpay integration
      const response = await apiServiceAxios.createOrderWithRazorpay(
        orderItems,
        userId,
        shippingAddress,
        shippingName,
        shippingPhone,
        shippingCity,
        shippingState,
        shippingPincode
      );

      console.log('Order created with Razorpay:', response.data);
      return response.data;
    } catch (error) {
      console.error('Error creating order:', error);
      throw error;
    } finally {
      setLoading(false);
    }
  };

  const createPaymentOrder = async (testMode: boolean = false) => {
    try {
      if (testMode) {
        throw new Error('Test mode disabled');
      } else {
        const response = await apiService.createActivationPaymentOrder(Number(user?.userId || user?.id || 0));
        console.log('Payment order created:', response.data);
        return response.data;
      }
    } catch (error) {
      console.error('Error creating payment order:', error);
      throw error;
    }
  };

  // Removed ₹1 test order helper

  // Removed ₹1 test payment flow

  const validateShippingDetails = () => {
    const trimmedName = shippingName.trim();
    const trimmedPhone = shippingPhone.trim();
    const trimmedAddress = shippingAddress.trim();
    const trimmedCity = shippingCity.trim();
    const trimmedState = shippingState.trim();
    const trimmedPincode = shippingPincode.trim();

    const newErrors = {
      name: '',
      phone: '',
      address: '',
      city: '',
      state: '',
      pincode: '',
    };

    if (!trimmedName) {
      newErrors.name = 'Recipient name is required.';
    } else if (trimmedName.length < 3) {
      newErrors.name = 'Name must be at least 3 characters.';
    }

    if (!trimmedPhone) {
      newErrors.phone = 'Phone number is required.';
    } else if (!/^[6-9]\d{9}$/.test(trimmedPhone)) {
      newErrors.phone = 'Enter a valid 10-digit phone number.';
    }

    if (!trimmedAddress) {
      newErrors.address = 'Full address is required.';
    } else if (trimmedAddress.length < 10) {
      newErrors.address = 'Address should be at least 10 characters.';
    }

    if (!trimmedCity) {
      newErrors.city = 'City is required.';
    }

    if (!trimmedState) {
      newErrors.state = 'State is required.';
    }

    if (!trimmedPincode) {
      newErrors.pincode = 'Pincode is required.';
    } else if (!/^\d{6}$/.test(trimmedPincode)) {
      newErrors.pincode = 'Enter a valid 6-digit pincode.';
    }

    setShippingErrors(newErrors);

    const hasErrors = Object.values(newErrors).some(Boolean);
    if (hasErrors) {
      showAlert(
        'Shipping Details Required',
        'Please fix the highlighted fields before proceeding to payment.',
        [{ text: 'OK', style: 'cancel', isCancel: true }]
      );
      return false;
    }

    return true;
  };

  const processPayment = async () => {
    if (!validateShippingDetails()) {
      return;
    }

    try {
      setProcessingPayment(true);

      // Step 1: Create order in backend (this creates PENDING order)
      const order = await createOrder();
      console.log('Order created successfully:', order);

      // Check if order requires payment
      if (order && order.requiresPayment && order.activationStatus === 'PENDING_PAYMENT') {
        // Step 2: Use Razorpay order from createOrder response (already created with correct amount)
        const razorpayOrder = order.razorpayOrder;
        console.log('Razorpay order from createOrder:', razorpayOrder);

        // Validate Razorpay order
        if (!razorpayOrder || !razorpayOrder.id || !razorpayOrder.amount) {
          throw new Error('Invalid Razorpay order response from server');
        }

        // Step 3: Open Razorpay Checkout via platform-specific service (web uses Checkout.js)
        const paymentResult = await razorpayService.openRazorpayCheckout(
          {
            // minimal shape to satisfy the service; key is taken from config on the client
            orderId: order.orderId?.toString?.() || '',
            razorpayOrderId: razorpayOrder.id,
            currency: razorpayOrder.currency || 'INR',
            amount: Number(razorpayOrder.amount),
            key: '',
            status: 'created',
            message: 'Order created',
          } as any,
          {
            name: user?.name || '',
            email: user?.email || '',
            contact: (user as any)?.phoneNumber || (user as any)?.phone || '',
          },
          isFirstOrder ? 'CQ Wealth Activation Payment' : 'Product Purchase'
        );

        if (!paymentResult?.success) {
          throw new Error('Payment cancelled or failed');
        }
        console.log('Payment result:', paymentResult);

        // Step 4: Complete payment in backend with Razorpay details (this activates user)
        const completePaymentResponse = await fetch(
          `https://asmlmbackend-production.up.railway.app/api/orders/${order.orderId}/complete-razorpay-payment?userId=${user?.userId}`,
          {
            method: 'POST',
            headers: {
              'Content-Type': 'application/json',
              'Authorization': `Bearer ${(user as any)?.token || ''}`
            },
            body: JSON.stringify({
              razorpay_order_id: (paymentResult as any).data?.razorpay_order_id,
              razorpay_payment_id: (paymentResult as any).data?.razorpay_payment_id,
              razorpay_signature: (paymentResult as any).data?.razorpay_signature
            })
          }
        );

        if (completePaymentResponse.ok) {
          const paymentResult = await completePaymentResponse.json();
          console.log('Payment completion result:', paymentResult);

          // Update payment status in AuthContext
          if (user?.userId) {
            await updatePaymentStatus(true);
            console.log('Payment status updated to true - user now has full access');
            
            // Update user context with real referral code from payment result
            if (paymentResult.referralCode) {
              console.log('Storing real referral code in user context:', paymentResult.referralCode);
              // Store the real referral code in AsyncStorage for persistence
              await AsyncStorage.setItem('userReferralCode', paymentResult.referralCode);
              // Update the user object with the real referral code
              if (user) {
                user.refer = paymentResult.referralCode;
                user.referralCode = paymentResult.referralCode;
              }
            }
          }

          // Show success modal
          setShowPaymentSuccess(true);
        } else {
          throw new Error('Failed to complete payment in backend');
        }
      } else {
        throw new Error('Order creation failed or payment not required');
      }

    } catch (error: any) {
      console.error('Payment error:', error);
      
      if (error.code === 'PAYMENT_CANCELLED') {
        showAlert('Payment Cancelled', 'Payment was cancelled by user.', [{ text: 'OK', style: 'cancel', isCancel: true }]);
      } else if (error.message?.includes('Invalid payment order')) {
        showAlert(
          'Payment Setup Error',
          'Failed to create payment order. Please try again.',
          [{ text: 'OK', style: 'cancel', isCancel: true }]
        );
      } else if (error.message?.includes('Cannot read property')) {
        showAlert(
          'Data Error',
          'There was an issue with the payment data. Please try again.',
          [{ text: 'OK', style: 'cancel', isCancel: true }]
        );
      } else {
        showAlert(
          'Payment Error',
          `Error: ${error.message || 'An error occurred during payment processing.'}`,
          [{ text: 'OK', style: 'cancel', isCancel: true }]
        );
      }
    } finally {
      setProcessingPayment(false);
    }
  };

  const renderOrderSummary = () => {
    return (
      <View style={styles.orderSummary}>
        <Text style={styles.sectionTitle}>Order Summary</Text>
        
        {cart.map((item) => {
          const product = getProductDetails(item.productId);
          if (!product) return null;
          
          return (
            <View key={item.productId} style={styles.orderItem}>
              <View style={styles.itemInfo}>
                <Text style={styles.itemName}>
                  {product.name || product.productName || `Product ${product.id}`}
                </Text>
                <Text style={styles.itemQuantity}>Qty: {item.quantity}</Text>
              </View>
              <Text style={styles.itemPrice}>
                ₹{product.price * item.quantity}
              </Text>
            </View>
          );
        })}
        
        <View style={styles.totalRow}>
          <Text style={styles.totalLabel}>Total Amount:</Text>
          <Text style={styles.totalAmount}>₹{totalPrice}</Text>
        </View>
        
        {isFirstOrder && (
          <View style={styles.activationNote}>
            <AntDesign name="gift" size={16} color="#FFD700" />
            <Text style={styles.activationText}>
              This is your CQ Wealth activation order. After payment, you'll receive your referral code!
            </Text>
          </View>
        )}
      </View>
    );
  };

  return (
    <SafeAreaView style={styles.container}>
      <View style={styles.header}>
        <TouchableOpacity
          style={styles.backButton}
          onPress={() => navigation.goBack()}
        >
          <AntDesign name="arrowleft" size={24} color="#FFFFFF" />
        </TouchableOpacity>
        <Text style={styles.title}>Checkout</Text>
      </View>

      <ScrollView style={styles.content} showsVerticalScrollIndicator={false}>
        {renderOrderSummary()}

        <View style={styles.shippingSection}>
          <Text style={styles.sectionTitle}>Shipping Details</Text>

          <View style={styles.fieldWrapper}>
            <TextInput
              style={[styles.input, shippingErrors.name && styles.inputError]}
              placeholder="Recipient Name *"
              placeholderTextColor="#666666"
              value={shippingName}
              onChangeText={(value) => handleShippingChange('name', value)}
            />
            {shippingErrors.name ? (
              <Text style={styles.errorText}>{shippingErrors.name}</Text>
            ) : null}
          </View>

          <View style={styles.fieldWrapper}>
            <TextInput
              style={[styles.input, shippingErrors.phone && styles.inputError]}
              placeholder="Phone Number *"
              placeholderTextColor="#666666"
              value={shippingPhone}
              onChangeText={(value) => handleShippingChange('phone', value)}
              keyboardType="phone-pad"
            />
            {shippingErrors.phone ? (
              <Text style={styles.errorText}>{shippingErrors.phone}</Text>
            ) : null}
          </View>

          <View style={styles.fieldWrapper}>
            <TextInput
              style={[styles.addressInput, shippingErrors.address && styles.inputError]}
              placeholder="Full Address *"
              placeholderTextColor="#666666"
              value={shippingAddress}
              onChangeText={(value) => handleShippingChange('address', value)}
              multiline
              numberOfLines={3}
              textAlignVertical="top"
            />
            {shippingErrors.address ? (
              <Text style={styles.errorText}>{shippingErrors.address}</Text>
            ) : null}
          </View>

          <View style={styles.row}>
            <View style={[styles.fieldWrapper, styles.halfWidth]}>
              <TextInput
                style={[styles.input, shippingErrors.city && styles.inputError]}
                placeholder="City *"
                placeholderTextColor="#666666"
                value={shippingCity}
                onChangeText={(value) => handleShippingChange('city', value)}
              />
              {shippingErrors.city ? (
                <Text style={styles.errorText}>{shippingErrors.city}</Text>
              ) : null}
            </View>

            <View style={[styles.fieldWrapper, styles.halfWidth]}>
              <TextInput
                style={[styles.input, shippingErrors.state && styles.inputError]}
                placeholder="State *"
                placeholderTextColor="#666666"
                value={shippingState}
                onChangeText={(value) => handleShippingChange('state', value)}
              />
              {shippingErrors.state ? (
                <Text style={styles.errorText}>{shippingErrors.state}</Text>
              ) : null}
            </View>
          </View>

          <View style={styles.fieldWrapper}>
            <TextInput
              style={[styles.input, shippingErrors.pincode && styles.inputError]}
              placeholder="Pincode *"
              placeholderTextColor="#666666"
              value={shippingPincode}
              onChangeText={(value) => handleShippingChange('pincode', value)}
              keyboardType="number-pad"
              maxLength={6}
            />
            {shippingErrors.pincode ? (
              <Text style={styles.errorText}>{shippingErrors.pincode}</Text>
            ) : null}
          </View>
        </View>

        <View style={styles.paymentSection}>
          <Text style={styles.sectionTitle}>Payment Method</Text>
          <View style={styles.paymentMethod}>
            <AntDesign name="creditcard" size={24} color="#FFD700" />
            <Text style={styles.paymentMethodText}>Razorpay (Cards, UPI, Net Banking)</Text>
          </View>
        </View>
      </ScrollView>

      <View style={styles.footer}>
        <View style={styles.totalSection}>
          <Text style={styles.footerTotalLabel}>Total Amount:</Text>
          <Text style={styles.footerTotalAmount}>₹{totalPrice}</Text>
        </View>
        
        <TouchableOpacity
          style={[
            styles.payButton,
            (loading || processingPayment) && styles.payButtonDisabled
          ]}
          onPress={processPayment}
          disabled={loading || processingPayment}
        >
          {loading || processingPayment ? (
            <ActivityIndicator size="small" color="#000000" />
          ) : (
            <>
              <AntDesign name="creditcard" size={20} color="#000000" />
              <Text style={styles.payButtonText}>
                {isFirstOrder ? 'Activate CQ Wealth - Pay ₹1000' : `Pay ₹${totalPrice}`}
              </Text>
            </>
          )}
        </TouchableOpacity>

        {/* Test payment button removed */}
      </View>

      {/* Payment Success Modal */}
      <SimpleSuccessModal
        visible={showPaymentSuccess}
        onClose={() => {
          setShowPaymentSuccess(false);
          if (isFirstOrder) {
            navigation.navigate('ReferralCodeGenerated' as never);
          } else {
            navigation.navigate('Orders' as never);
          }
        }}
        title="Payment Successful!"
        message={isFirstOrder 
          ? `Your CQ Wealth account has been activated! You can now start earning through referrals.`
          : `Your order has been placed successfully! Amount: ₹${totalPrice.toLocaleString()}`}
        duration={3000}
      />

      {/* Payment Processing Loading Overlay */}
      <FullscreenLoader
        visible={processingPayment}
        title="Processing Payment..."
        message={isFirstOrder 
          ? "Activating your CQ Wealth account. Please wait..."
          : "Processing your order payment. Please wait..."}
      />
    </SafeAreaView>
  );
};

const styles = StyleSheet.create({
  container: {
    flex: 1,
    backgroundColor: '#000000',
  },
  header: {
    flexDirection: 'row',
    alignItems: 'center',
    padding: 20,
    borderBottomWidth: 1,
    borderBottomColor: '#333333',
  },
  backButton: {
    marginRight: 16,
  },
  title: {
    fontSize: 24,
    fontWeight: 'bold',
    color: '#FFFFFF',
  },
  content: {
    flex: 1,
    padding: 20,
  },
  sectionTitle: {
    fontSize: 18,
    fontWeight: 'bold',
    color: '#FFFFFF',
    marginBottom: 16,
  },
  orderSummary: {
    backgroundColor: '#1A1A1A',
    borderRadius: 12,
    padding: 16,
    marginBottom: 24,
    borderWidth: 1,
    borderColor: '#333333',
  },
  orderItem: {
    flexDirection: 'row',
    justifyContent: 'space-between',
    alignItems: 'center',
    paddingVertical: 12,
    borderBottomWidth: 1,
    borderBottomColor: '#333333',
  },
  itemInfo: {
    flex: 1,
  },
  itemName: {
    fontSize: 16,
    fontWeight: '600',
    color: '#FFFFFF',
    marginBottom: 4,
  },
  itemQuantity: {
    fontSize: 14,
    color: '#CCCCCC',
  },
  itemPrice: {
    fontSize: 16,
    fontWeight: 'bold',
    color: '#FFD700',
  },
  totalRow: {
    flexDirection: 'row',
    justifyContent: 'space-between',
    alignItems: 'center',
    paddingTop: 16,
    marginTop: 16,
    borderTopWidth: 1,
    borderTopColor: '#333333',
  },
  totalLabel: {
    fontSize: 18,
    fontWeight: 'bold',
    color: '#FFFFFF',
  },
  totalAmount: {
    fontSize: 20,
    fontWeight: 'bold',
    color: '#FFD700',
  },
  activationNote: {
    flexDirection: 'row',
    alignItems: 'center',
    backgroundColor: '#2A2A2A',
    padding: 12,
    borderRadius: 8,
    marginTop: 16,
    borderWidth: 1,
    borderColor: '#FFD700',
  },
  activationText: {
    color: '#FFD700',
    marginLeft: 8,
    fontSize: 14,
    fontWeight: '600',
    flex: 1,
  },
  shippingSection: {
    marginBottom: 24,
  },
  input: {
    backgroundColor: '#1A1A1A',
    borderRadius: 8,
    padding: 16,
    color: '#FFFFFF',
    fontSize: 16,
    borderWidth: 1,
    borderColor: '#333333',
    marginBottom: 0,
  },
  addressInput: {
    backgroundColor: '#1A1A1A',
    borderRadius: 8,
    padding: 16,
    color: '#FFFFFF',
    fontSize: 16,
    borderWidth: 1,
    borderColor: '#333333',
    minHeight: 80,
    marginBottom: 0,
  },
  row: {
    flexDirection: 'row',
    justifyContent: 'space-between',
    gap: 12,
  },
  halfWidth: {
    flex: 1,
  },
  fieldWrapper: {
    flex: 1,
    marginBottom: 12,
  },
  inputError: {
    borderColor: '#FF5A5F',
  },
  errorText: {
    color: '#FF5A5F',
    marginTop: 6,
    fontSize: 12,
  },
  paymentSection: {
    marginBottom: 24,
  },
  paymentMethod: {
    flexDirection: 'row',
    alignItems: 'center',
    backgroundColor: '#1A1A1A',
    padding: 16,
    borderRadius: 8,
    borderWidth: 1,
    borderColor: '#333333',
  },
  paymentMethodText: {
    color: '#FFFFFF',
    fontSize: 16,
    marginLeft: 12,
    fontWeight: '600',
  },
  footer: {
    backgroundColor: '#1A1A1A',
    padding: 20,
    borderTopWidth: 1,
    borderTopColor: '#333333',
  },
  totalSection: {
    flexDirection: 'row',
    justifyContent: 'space-between',
    alignItems: 'center',
    marginBottom: 16,
  },
  footerTotalLabel: {
    fontSize: 18,
    fontWeight: 'bold',
    color: '#FFFFFF',
  },
  footerTotalAmount: {
    fontSize: 20,
    fontWeight: 'bold',
    color: '#FFD700',
  },
  payButton: {
    backgroundColor: '#FFD700',
    flexDirection: 'row',
    alignItems: 'center',
    justifyContent: 'center',
    paddingVertical: 16,
    borderRadius: 8,
    marginBottom: 8,
  },
  testPayButton: {
    backgroundColor: '#00FF00',
    flexDirection: 'row',
    alignItems: 'center',
    justifyContent: 'center',
    paddingVertical: 16,
    borderRadius: 8,
  },
  payButtonDisabled: {
    backgroundColor: '#666666',
  },
  payButtonText: {
    color: '#000000',
    fontSize: 18,
    fontWeight: 'bold',
    marginLeft: 8,
  },
});

export default CheckoutScreen;
