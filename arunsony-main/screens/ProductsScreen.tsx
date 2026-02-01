import React, { useState, useEffect } from 'react';
import {
  View,
  Text,
  StyleSheet,
  FlatList,
  TouchableOpacity,
  RefreshControl,
  Platform,
  useWindowDimensions,
  ScrollView,
} from 'react-native';
import { SafeAreaView } from 'react-native-safe-area-context';
import { useNavigation } from '@react-navigation/native';
import AntDesign from '@expo/vector-icons/AntDesign';
import { useAuth } from '../components/AuthContext';
import { apiService } from '../services/apiService';
import LoadingSpinner from '../components/LoadingSpinner';
import FullscreenLoader from '../components/FullscreenLoader';
import FallbackImage from '../components/FallbackImage';
import { getResponsiveMetrics } from '../utils/responsive';
import { showAlert } from '../utils/alert';

interface Product {
  id: number;
  name: string;
  productName?: string; // Keep for backward compatibility
  price: number;
  description?: string;
  isActive: boolean;
  category?: string;
  stockQuantity?: number;
  imageUrl?: string;
}

interface CartItem {
  productId: number;
  quantity: number;
}

const ProductsScreen: React.FC = () => {
  const navigation = useNavigation();
  const { user } = useAuth();
  const [products, setProducts] = useState<Product[]>([]);
  const [loading, setLoading] = useState(true);
  const [refreshing, setRefreshing] = useState(false);
  const [cart, setCart] = useState<CartItem[]>([]);
  const [isFirstOrder, setIsFirstOrder] = useState(true);
  const initialViewMode: 'list' | 'grid' =
    Platform.OS === 'web' && typeof window !== 'undefined' && window.innerWidth >= 1024 ? 'grid' : 'list';
  const [viewMode, setViewMode] = useState<'list' | 'grid'>(initialViewMode);
  const [userToggledView, setUserToggledView] = useState(false);
  const { width } = useWindowDimensions();
  const isWeb = Platform.OS === 'web';
  const { maxWidth, paddingHorizontal } = getResponsiveMetrics(width);
  const contentMaxWidth = maxWidth === '100%' ? width : maxWidth;
  const horizontalPadding = isWeb ? paddingHorizontal : 20;
  const listBottomPadding = isWeb ? 160 : 140;
  const isDesktopWeb = isWeb && typeof contentMaxWidth === 'number' && contentMaxWidth >= 960;
  const desktopGridGap = isDesktopWeb ? 24 : 16;

  const calculateGridColumns = () => {
    if (viewMode !== 'grid') {
      return 1;
    }

    if (!isWeb) {
      // Preserve existing behaviour for APK (mobile)
      return 2;
    }

    const numericWidth = typeof contentMaxWidth === 'number' ? contentMaxWidth : width;

    if (numericWidth >= 1280) return 4;
    if (numericWidth >= 1024) return 4;
    if (numericWidth >= 768) return 2;
    if (numericWidth >= 600) return 2;
    return 2;
  };

  const columns = calculateGridColumns();
  const activeColumns = viewMode === 'grid' ? columns : 1;
  const isMobileLikeLayout = !isWeb || width <= 600;

  const calculateCardWidth = (columnCount: number) => {
    if (!isDesktopWeb || typeof contentMaxWidth !== 'number' || columnCount <= 0) {
      return undefined;
    }
    const totalGap = desktopGridGap * (columnCount - 1);
    return (contentMaxWidth - totalGap) / columnCount;
  };
  const productCardDesktopWidth = calculateCardWidth(columns);

  useEffect(() => {
    loadProducts();
    checkUserStatus();
  }, []);

  useEffect(() => {
    if (isWeb && width >= 1024) {
      if (!userToggledView && viewMode !== 'grid') {
        setViewMode('grid');
      }
    } else {
      setUserToggledView(false);
    }
  }, [isWeb, width, viewMode, userToggledView]);

  const loadProducts = async () => {
    try {
      setLoading(true);
      console.log('Loading products...');
      const response = await apiService.getProducts();
      console.log('Products response:', response);
      const productsData: Product[] = Array.isArray(response?.data) ? response.data : [];
      console.log(
        'Products with images:',
        productsData.map(product => ({
          id: product.id,
          name: product.name,
          imageUrl: product.imageUrl,
        }))
      );
      setProducts(productsData);
    } catch (error: unknown) {
      console.error('Error loading products:', error);
      const message = error instanceof Error ? error.message : 'Unknown error';
      showAlert('Error', `Failed to load products: ${message}`);
    } finally {
      setLoading(false);
    }
  };

  const checkUserStatus = async () => {
    try {
      if (user?.userId) {
        const response = await apiService.getUserPaymentStatus(Number(user.userId));
        const statusData = response?.data as { isFirstOrder?: boolean } | undefined;
        if (statusData && typeof statusData.isFirstOrder === 'boolean') {
          setIsFirstOrder(statusData.isFirstOrder);
        }
      }
    } catch (error: unknown) {
      console.error('Error checking user status:', error);
    }
  };

  const onRefresh = async () => {
    setRefreshing(true);
    await loadProducts();
    await checkUserStatus();
    setRefreshing(false);
  };

  const addToCart = (productId: number) => {
    console.log('Adding product to cart:', productId);
    console.log('Current cart:', cart);
    console.log('Is first order:', isFirstOrder);
    
    if (isFirstOrder) {
      // For first order, user must buy all 4 products
      if (cart.length >= 4) {
        showAlert('First Order', 'You must purchase exactly 4 products for your first order (CQ Wealth activation).');
        return;
      }
      
      const existingItem = cart.find(item => item.productId === productId);
      if (existingItem) {
        showAlert('Already Added', 'This product is already in your cart.');
        return;
      }
      
      const newCart = [...cart, { productId, quantity: 1 }];
      console.log('New cart after adding:', newCart);
      setCart(newCart);
    } else {
      // For subsequent orders, normal cart behavior
      const existingItem = cart.find(item => item.productId === productId);
      if (existingItem) {
        setCart(cart.map(item => 
          item.productId === productId 
            ? { ...item, quantity: item.quantity + 1 }
            : item
        ));
      } else {
        setCart([...cart, { productId, quantity: 1 }]);
      }
    }
  };

  const removeFromCart = (productId: number) => {
    setCart(cart.filter(item => item.productId !== productId));
  };

  const updateQuantity = (productId: number, quantity: number) => {
    if (quantity <= 0) {
      removeFromCart(productId);
      return;
    }
    
    setCart(cart.map(item => 
      item.productId === productId 
        ? { ...item, quantity }
        : item
    ));
  };

  const getTotalPrice = () => {
    return cart.reduce((total, item) => {
      const product = products.find(p => p.id === item.productId);
      return total + (product ? product.price * item.quantity : 0);
    }, 0);
  };

  const proceedToCheckout = () => {
    if (cart.length === 0) {
      showAlert('Empty Cart', 'Please add products to your cart first.');
      return;
    }

    // Check if first order requirements are met
    const isFirstOrderComplete = isFirstOrder && cart.length === 4 && getTotalPrice() >= 1000;
    const canCheckout = !isFirstOrder || isFirstOrderComplete;

    if (!canCheckout) {
      if (isFirstOrder && cart.length !== 4) {
        showAlert(
          'First Order Requirement',
          `For your first order (CQ Wealth activation), you must purchase exactly 4 products worth ₹1000 or more.\n\nCurrent: ${cart.length} products, ₹${getTotalPrice()}`,
          [
            { text: 'OK', style: 'default' }
          ]
        );
        return;
      }

      if (isFirstOrder && getTotalPrice() < 1000) {
        showAlert(
          'First Order Amount',
          `Your first order must be ₹1000 or more.\n\nCurrent total: ₹${getTotalPrice()}\nNeed: ₹${1000 - getTotalPrice()} more`,
          [
            { text: 'OK', style: 'default' }
          ]
        );
        return;
      }
    }

    // Navigate to checkout with cart data
    (navigation as any).navigate('Checkout', {
      cart,
      totalPrice: getTotalPrice(),
      isFirstOrder,
    });
  };

  const renderProduct = ({ item }: { item: Product }) => {
    const cartItem = cart.find(cartItem => cartItem.productId === item.id);
    const isInCart = !!cartItem;

    // Helper function to get full image URL with fallback
    const getImageUrl = (imageUrl: string | null | undefined, productName: string) => {
      // Get default image based on product name
      const getDefaultImage = (name: string) => {
        const defaultImages: { [key: string]: string } = {
          'Watch': 'https://images.unsplash.com/photo-1523275335684-37898b6baf30?w=400&h=400&fit=crop&crop=center',
          'Growth Package': 'https://images.unsplash.com/photo-1556742049-0cfed4f6a45d?w=400&h=400&fit=crop&crop=center',
          'Eliteeeee Package': 'https://images.unsplash.com/photo-1460925895917-afdab827c52f?w=400&h=400&fit=crop&crop=center',
          'Cap': 'https://images.unsplash.com/photo-1588850561407-ed78c282e89b?w=400&h=400&fit=crop&crop=center',
          'car': 'https://images.unsplash.com/photo-1549317336-206569e8475c?w=400&h=400&fit=crop&crop=center',
          'Bag': 'https://images.unsplash.com/photo-1553062407-98eeb64c6a62?w=400&h=400&fit=crop&crop=center',
          'AC': 'https://images.unsplash.com/photo-1631679706909-1844bbd07221?w=400&h=400&fit=crop&crop=center'
        };
        return defaultImages[name] || 'https://images.unsplash.com/photo-1560472354-b33ff0c44a43?w=400&h=400&fit=crop&crop=center';
      };

      console.log('🖼️ Processing image for', productName, ':', imageUrl);

      if (!imageUrl || imageUrl.trim() === '') {
        const defaultUrl = getDefaultImage(productName);
        console.log('📷 Using default image for', productName, ':', defaultUrl);
        return defaultUrl;
      }
      
      if (imageUrl.startsWith('http')) {
        console.log('🌐 Using external URL for', productName, ':', imageUrl);
        return imageUrl;
      }
      
      // Handle both old format (/uploads/products/...) and new format (/api/products/image/...)
      if (imageUrl.startsWith('/uploads/products/')) {
        const filename = imageUrl.split('/').pop();
        const newUrl = `https://asmlmbackend-production.up.railway.app/api/products/image/${filename}`;
        console.log('🔄 Converting old format URL for', productName, ':', imageUrl, '->', newUrl);
        return newUrl;
      }
      
      const finalUrl = `https://asmlmbackend-production.up.railway.app${imageUrl}`;
      console.log('🔗 Using backend URL for', productName, ':', finalUrl);
      return finalUrl;
    };

  return (
      <View
        style={[
          styles.productCard,
          viewMode === 'grid' ? styles.productCardGrid : styles.productCardList,
          isDesktopWeb && typeof productCardDesktopWidth === 'number'
            ? { width: productCardDesktopWidth }
            : viewMode === 'grid'
            ? styles.productCardGridMobile
            : styles.productCardListMobile,
        ]}
      >
        {/* Product Image Section */}
        <View style={styles.imageSection}>
          <View style={styles.productImageContainer}>
            <FallbackImage
              source={{ uri: getImageUrl(item.imageUrl, item.name) }}
              fallbackUri={getImageUrl(null, item.name)}
              productName={item.name}
              style={styles.productImage}
            resizeMode="contain"
            />
          </View>
          
          {/* Category Badge */}
          {item.category && (
            <View style={styles.categoryBadge}>
              <Text style={styles.categoryBadgeText}>{item.category}</Text>
            </View>
          )}
        </View>
        
        {/* Product Info Section */}
        <View style={styles.productInfo}>
          <Text style={styles.productName} numberOfLines={2}>
            {item.name || item.productName || `Product ${item.id}`}
          </Text>
          
          {item.description && (
            <Text style={styles.productDescription} numberOfLines={2}>
              {item.description}
            </Text>
          )}
          
          <View style={styles.priceSection}>
            <Text style={styles.productPrice}>₹{item.price}</Text>
            {item.stockQuantity !== undefined && (
              <Text style={styles.stockText}>
                {item.stockQuantity > 0 ? `${item.stockQuantity} in stock` : 'Out of stock'}
              </Text>
            )}
          </View>
        </View>

        {/* Action Section */}
        <View style={styles.actionSection}>
          {isInCart ? (
            <View style={styles.quantityControls}>
              <TouchableOpacity
                style={styles.quantityButton}
                onPress={() => updateQuantity(item.id, cartItem.quantity - 1)}
              >
                <AntDesign name="minus" size={14} color="#FFD700" />
              </TouchableOpacity>
              
              <Text style={styles.quantityText}>{cartItem.quantity}</Text>

              <TouchableOpacity 
                style={styles.quantityButton}
                onPress={() => updateQuantity(item.id, cartItem.quantity + 1)}
              >
                <AntDesign name="plus" size={14} color="#FFD700" />
              </TouchableOpacity>
            </View>
          ) : (
            <TouchableOpacity
              style={[styles.addButton, item.stockQuantity === 0 && styles.addButtonDisabled]}
              onPress={() => item.stockQuantity !== 0 && addToCart(item.id)}
              disabled={item.stockQuantity === 0}
            >
              <AntDesign name="shoppingcart" size={16} color="#000000" />
              <Text style={styles.addButtonText}>
                {item.stockQuantity === 0 ? 'Out of Stock' : 'Add to Cart'}
              </Text>
            </TouchableOpacity>
          )}
        </View>
      </View>
    );
  };

  const renderCartSummary = () => {
    if (cart.length === 0) {
      return null;
    }

    const isFirstOrderComplete = isFirstOrder && cart.length === 4 && getTotalPrice() >= 1000;
    const canCheckout = !isFirstOrder || isFirstOrderComplete;

    const summaryBody = (
      <>
        <View style={styles.cartInfo}>
          <Text style={styles.cartText}>
            {cart.length} item{cart.length !== 1 ? 's' : ''} in cart
          </Text>
          <Text style={styles.totalPrice}>Total: ₹{getTotalPrice()}</Text>
          {isFirstOrder && !isFirstOrderComplete && (
            <Text style={styles.requirementText}>
              {cart.length < 4
                ? `Need ${4 - cart.length} more products for activation`
                : `Need ₹${1000 - getTotalPrice()} more for activation`}
            </Text>
          )}
          {isFirstOrderComplete && (
            <Text style={styles.successText}>✓ Ready for CQ Wealth activation!</Text>
          )}
        </View>

        <TouchableOpacity
          style={[
            styles.checkoutButton,
            !canCheckout && styles.checkoutButtonDisabled,
            isFirstOrderComplete && styles.checkoutButtonHighlighted,
            isMobileLikeLayout && styles.checkoutButtonMobile,
          ]}
          onPress={proceedToCheckout}
          disabled={!canCheckout}
        >
          <Text
            style={[
              styles.checkoutButtonText,
              !canCheckout && styles.checkoutButtonTextDisabled,
              isFirstOrderComplete && styles.checkoutButtonTextHighlighted,
            ]}
          >
            Checkout
          </Text>
        </TouchableOpacity>
      </>
    );

    const summaryBaseStyle: any[] = [
      styles.cartSummaryBase,
      typeof contentMaxWidth === 'number' ? { maxWidth: contentMaxWidth } : null,
    ].filter(Boolean);

    if (isWeb && !isMobileLikeLayout) {
      const summaryWebStyle = [...summaryBaseStyle, styles.cartSummaryWeb, styles.cartSummaryDesktop];
      return (
        <View
          style={[
            styles.cartSummaryContainer,
            styles.cartSummaryWebSpacing,
            { paddingHorizontal: horizontalPadding },
          ]}
        >
          <ScrollView
            horizontal
            contentContainerStyle={styles.cartSummaryScrollContent}
            showsHorizontalScrollIndicator={false}
          >
            <View style={summaryWebStyle}>{summaryBody}</View>
          </ScrollView>
        </View>
      );
    }

    const summaryMobileStyle = [...summaryBaseStyle, styles.cartSummaryMobile];
    return (
      <View
        style={[
          styles.cartSummaryContainer,
          { paddingHorizontal: horizontalPadding, marginBottom: 96 },
        ]}
      >
        <View style={summaryMobileStyle}>{summaryBody}</View>
      </View>
    );
  };

  if (loading) {
    return (
      <SafeAreaView style={styles.container}>
        <FullscreenLoader
          visible={loading}
          title="Loading Products..."
          message="Fetching the latest product catalog. Please wait..."
        />
      </SafeAreaView>
    );
  }

  const headerContainerStyle = [
    styles.headerContainer,
    { paddingHorizontal: horizontalPadding },
  ];
  const headerContentStyle = [
    styles.header,
    typeof contentMaxWidth === 'number' ? { maxWidth: contentMaxWidth } : null,
  ].filter(Boolean) as any;
  const listContentStyle = [
    styles.productsList,
    { paddingHorizontal: horizontalPadding, paddingBottom: listBottomPadding },
    viewMode === 'grid' ? styles.productsGrid : null,
    viewMode === 'grid' && columns > 1 ? { alignItems: 'stretch' } : null,
    typeof contentMaxWidth === 'number' ? { maxWidth: contentMaxWidth, alignSelf: 'center' } : null,
  ].filter(Boolean) as any;
  const columnWrapperStyle =
    viewMode === 'grid' && columns > 1
      ? [
          styles.columnWrapper,
          isDesktopWeb ? { columnGap: desktopGridGap } : null,
        ].filter(Boolean) as any
      : undefined;

  return (
    <SafeAreaView style={styles.container}>
      <View style={headerContainerStyle}>
        <View style={headerContentStyle}>
          <View style={styles.headerTop}>
            <Text style={styles.title}>Products</Text>
            <TouchableOpacity
              style={styles.viewToggle}
              onPress={() => {
                setUserToggledView(true);
                setViewMode(viewMode === 'list' ? 'grid' : 'list');
              }}
            >
              <AntDesign
                name={viewMode === 'list' ? 'appstore1' : 'bars'}
                size={20}
                color="#FFD700"
              />
            </TouchableOpacity>
          </View>
          {isFirstOrder && (
            <View style={styles.firstOrderBanner}>
              <AntDesign name="gift" size={16} color="#FFD700" />
              <Text style={styles.firstOrderText}>
                First Order: Buy 4 products (₹1000) to activate CQ Wealth
              </Text>
            </View>
          )}
        </View>
      </View>

      <FlatList
        data={products}
        renderItem={renderProduct}
        keyExtractor={(item) => item.id.toString()}
        contentContainerStyle={listContentStyle}
        columnWrapperStyle={columnWrapperStyle}
        numColumns={activeColumns}
        key={`${viewMode}-${activeColumns}`}
        refreshControl={
          <RefreshControl
            refreshing={refreshing}
            onRefresh={onRefresh}
            tintColor="#FFD700"
          />
        }
      />

      {renderCartSummary()}
    </SafeAreaView>
  );
};

const styles = StyleSheet.create({
  container: {
    flex: 1,
    backgroundColor: '#000000',
  },
  headerContainer: {
    width: '100%',
    alignItems: 'center',
    paddingTop: 24,
  },
  header: {
    width: '100%',
    borderBottomWidth: 1,
    borderBottomColor: '#333333',
    paddingBottom: 16,
  },
   headerTop: {
     flexDirection: 'row',
     justifyContent: 'space-between',
     alignItems: 'center',
     marginBottom: 10,
   },
   title: {
     fontSize: 24,
     fontWeight: 'bold',
     color: '#FFFFFF',
   },
   viewToggle: {
     backgroundColor: '#333333',
     padding: 10,
     borderRadius: 8,
     borderWidth: 1,
     borderColor: '#FFD700',
   },
  firstOrderBanner: {
    flexDirection: 'row',
    alignItems: 'center',
    backgroundColor: '#1A1A1A',
    padding: 12,
    borderRadius: 8,
    borderWidth: 1,
    borderColor: '#FFD700',
    marginTop: 12,
  },
  firstOrderText: {
    color: '#FFD700',
    marginLeft: 8,
    fontSize: 14,
    fontWeight: '600',
  },
  loadingContainer: {
    flex: 1,
    justifyContent: 'center',
    alignItems: 'center',
  },
  loadingText: {
    color: '#FFFFFF',
    marginTop: 10,
    fontSize: 16,
  },
  productsList: {
    paddingTop: 24,
    paddingBottom: 0,
    width: '100%',
    alignItems: 'center',
  },
  productsGrid: {
    justifyContent: 'space-between',
  },
  cartSummaryMobileContent: {
    flexDirection: 'column',
    alignItems: 'stretch',
    gap: 12,
  },
  columnWrapper: {
    width: '100%',
    justifyContent: 'space-between',
    marginBottom: 16,
  },
  productCard: {
    backgroundColor: '#1A1A1A',
    borderRadius: 16,
    marginBottom: 16,
    borderWidth: 1,
    borderColor: '#333333',
    overflow: 'hidden',
    elevation: 3,
    shadowColor: '#000',
    shadowOffset: { width: 0, height: 2 },
    shadowOpacity: 0.1,
    shadowRadius: 4,
    marginRight: 0,
  },
  productCardList: {
    width: '100%',
    alignSelf: 'center',
  },
  productCardGrid: {
    flexGrow: 1,
  },
  productCardListMobile: {
    width: '100%',
  },
  productCardGridMobile: {
    width: '48%',
    minWidth: 150,
    marginHorizontal: '1%',
  },
  imageSection: {
    position: 'relative',
    width: '100%',
    aspectRatio: 1,
    backgroundColor: '#1F1F1F',
  },
  productImageContainer: {
    flex: 1,
    width: '100%',
    justifyContent: 'center',
    alignItems: 'center',
    backgroundColor: '#1F1F1F',
    overflow: 'hidden',
    padding: 8,
  },
  productImage: {
    width: '100%',
    height: '100%',
    alignSelf: 'center',
  },
  placeholderImage: {
    width: '100%',
    height: '100%',
    justifyContent: 'center',
    alignItems: 'center',
    backgroundColor: '#1F1F1F',
  },
  placeholderText: {
    color: '#666666',
    fontSize: 12,
    marginTop: 8,
    fontWeight: '500',
  },
  categoryBadge: {
    position: 'absolute',
    top: 12,
    left: 12,
    backgroundColor: '#FFD700',
    paddingHorizontal: 8,
    paddingVertical: 4,
    borderRadius: 12,
  },
  categoryBadgeText: {
    color: '#000000',
    fontSize: 10,
    fontWeight: 'bold',
    textTransform: 'uppercase',
    letterSpacing: 0.5,
  },
  productInfo: {
    padding: 16,
    flex: 1,
  },
  productName: {
    fontSize: 16,
    fontWeight: '600',
    color: '#FFFFFF',
    marginBottom: 6,
    lineHeight: 20,
  },
  productDescription: {
    fontSize: 13,
    color: '#CCCCCC',
    marginBottom: 12,
    lineHeight: 18,
  },
  priceSection: {
    flexDirection: 'row',
    justifyContent: 'space-between',
    alignItems: 'center',
    marginBottom: 16,
  },
  productPrice: {
    fontSize: 20,
    fontWeight: 'bold',
    color: '#FFD700',
  },
  stockText: {
    fontSize: 11,
    color: '#888888',
    fontWeight: '500',
  },
  actionSection: {
    paddingHorizontal: 16,
    paddingBottom: 16,
  },
  addButton: {
    backgroundColor: '#FFD700',
    paddingHorizontal: 20,
    paddingVertical: 12,
    borderRadius: 12,
    flexDirection: 'row',
    alignItems: 'center',
    justifyContent: 'center',
    elevation: 2,
    shadowColor: '#FFD700',
    shadowOffset: { width: 0, height: 2 },
    shadowOpacity: 0.2,
    shadowRadius: 4,
  },
  addButtonDisabled: {
    backgroundColor: '#666666',
    elevation: 0,
    shadowOpacity: 0,
  },
  addButtonText: {
    color: '#000000',
    fontWeight: 'bold',
    marginLeft: 6,
    fontSize: 14,
  },
  quantityControls: {
    flexDirection: 'row',
    alignItems: 'center',
    backgroundColor: '#333333',
    borderRadius: 12,
    padding: 4,
    justifyContent: 'center',
  },
  quantityButton: {
    backgroundColor: '#1A1A1A',
    width: 36,
    height: 36,
    borderRadius: 8,
    justifyContent: 'center',
    alignItems: 'center',
    elevation: 1,
    shadowColor: '#000',
    shadowOffset: { width: 0, height: 1 },
    shadowOpacity: 0.1,
    shadowRadius: 2,
  },
  quantityText: {
    color: '#FFFFFF',
    fontSize: 16,
    fontWeight: 'bold',
    marginHorizontal: 16,
    minWidth: 24,
    textAlign: 'center',
  },
  cartSummaryContainer: {
    width: '100%',
    alignItems: 'center',
    marginTop: 16,
    marginBottom: 40,
  },
  cartSummaryWebSpacing: {
    marginBottom: 120,
  },
  cartSummaryBase: {
    width: '100%',
    backgroundColor: '#FFD700',
    paddingHorizontal: 20,
    paddingVertical: 18,
    borderRadius: 16,
    borderWidth: 1,
    borderColor: '#FFD700',
    elevation: 4,
    shadowColor: '#FFD700',
    shadowOffset: { width: 0, height: 2 },
    shadowOpacity: 0.25,
    shadowRadius: 6,
  },
  cartSummaryWeb: {
    flexDirection: 'row',
    alignItems: 'center',
    justifyContent: 'space-between',
  },
  cartSummaryDesktop: {
    width: 'auto',
    minWidth: 520,
    paddingHorizontal: 28,
  },
  cartSummaryScrollContent: {
    paddingBottom: 4,
    paddingRight: 24,
    alignItems: 'center',
  },
  cartSummaryMobile: {
    flexDirection: 'row',
    alignItems: 'center',
    justifyContent: 'space-between',
    flexWrap: 'wrap',
    gap: 12,
    paddingHorizontal: 18,
    paddingVertical: 16,
    width: '100%',
    maxWidth: 360,
    alignSelf: 'center',
  },
  cartInfo: {
    flex: 1,
    paddingRight: 12,
  },
  cartText: {
    color: '#000000',
    fontSize: 14,
    fontWeight: '600',
  },
  totalPrice: {
    color: '#000000',
    fontSize: 16,
    fontWeight: 'bold',
    marginTop: 2,
  },
  checkoutButton: {
    backgroundColor: '#FFD700',
    paddingHorizontal: 24,
    paddingVertical: 10,
    borderRadius: 12,
    elevation: 2,
    shadowColor: '#FFD700',
    shadowOffset: { width: 0, height: 2 },
    shadowOpacity: 0.2,
    shadowRadius: 4,
    minWidth: 140,
    flexShrink: 0,
  },
  checkoutButtonMobile: {
    paddingHorizontal: 24,
    minWidth: 140,
    marginLeft: 'auto',
  },
  checkoutButtonDisabled: {
    backgroundColor: '#666666',
    elevation: 0,
    shadowOpacity: 0,
  },
  checkoutButtonHighlighted: {
    backgroundColor: '#00C851', // Green for success
    elevation: 4,
    shadowColor: '#00C851',
    shadowOpacity: 0.3,
    transform: [{ scale: 1.05 }], // Slightly larger when highlighted
  },
  checkoutButtonText: {
    color: '#000000',
    fontSize: 14,
    fontWeight: 'bold',
    textAlign: 'center',
  },
  checkoutButtonTextDisabled: {
    color: '#999999',
  },
  checkoutButtonTextHighlighted: {
    color: '#FFFFFF',
    fontWeight: '900',
    textShadowColor: 'rgba(0, 0, 0, 0.3)',
    textShadowOffset: { width: 0, height: 1 },
    textShadowRadius: 2,
  },
  requirementText: {
    color: '#FF6B6B',
    fontSize: 12,
    fontWeight: '600',
    marginTop: 2,
  },
  successText: {
    color: '#00C851',
    fontSize: 12,
    fontWeight: '600',
    marginTop: 2,
  },
});

export default ProductsScreen;