import React, { useState, useEffect } from 'react';
import { StyleSheet, Text, View, TouchableOpacity, Platform, useWindowDimensions } from 'react-native';
import AntDesign from '@expo/vector-icons/AntDesign';
import { useAuth } from './AuthContext';
import { apiServiceAxios } from '../services/api-axios';
import { getResponsiveMetrics } from '../utils/responsive';

interface BottomNavigationProps {
  navigation: any;
  currentScreen: string;
}

export default function BottomNavigation({ navigation, currentScreen }: BottomNavigationProps) {
  const { user } = useAuth();
  const [availableRewardsCount, setAvailableRewardsCount] = useState(0);
  const { width } = useWindowDimensions();
  const isWeb = Platform.OS === 'web';
  const { maxWidth, paddingHorizontal } = getResponsiveMetrics(width);
  const contentMaxWidth = maxWidth === '100%' ? width : maxWidth;
  const navHorizontalInset = isWeb ? paddingHorizontal : 0;

  useEffect(() => {
    if (user?.userId) {
      loadAvailableRewardsCount();
    }
  }, [user?.userId]);

  const loadAvailableRewardsCount = async () => {
    try {
      const response = await apiServiceAxios.getAvailableRewards(Number(user.userId));
      if (response.success && response.data) {
        setAvailableRewardsCount(response.data.availableRewards?.length || 0);
      }
    } catch (error) {
      console.error('Error loading available rewards count:', error);
    }
  };
  const containerStyles = [
    styles.bottomNavContainer,
    isWeb ? styles.bottomNavContainerWeb : styles.bottomNavContainerMobile,
    isWeb ? { paddingHorizontal: navHorizontalInset } : null,
  ];

  const navStyles = [
    styles.bottomNav,
    isWeb && styles.bottomNavWeb,
    isWeb && typeof contentMaxWidth === 'number' ? { maxWidth: contentMaxWidth } : null,
  ];

  return (
    <View style={containerStyles}>
      <View style={navStyles}>
        <TouchableOpacity
          style={styles.navItem}
          onPress={() => navigation.navigate('Dashboard')}
        >
          <AntDesign
            name="home"
            size={24}
            color={currentScreen === 'Dashboard' ? '#FFD700' : '#FFFFFF'}
          />
          <Text style={currentScreen === 'Dashboard' ? styles.navTextActive : styles.navText}>
            Home
          </Text>
        </TouchableOpacity>

        <TouchableOpacity
          style={styles.navItem}
          onPress={() => navigation.navigate('TabNavigator', { screen: 'Team' })}
        >
          <AntDesign
            name="team"
            size={24}
            color={currentScreen === 'Referrals' ? '#FFD700' : '#FFFFFF'}
          />
          <Text style={currentScreen === 'Referrals' ? styles.navTextActive : styles.navText}>
            Referrals
          </Text>
        </TouchableOpacity>

        <TouchableOpacity
          style={styles.navItem}
          onPress={() => navigation.navigate('Earnings')}
        >
          <AntDesign
            name="linechart"
            size={24}
            color={currentScreen === 'Earnings' ? '#FFD700' : '#FFFFFF'}
          />
          <Text style={currentScreen === 'Earnings' ? styles.navTextActive : styles.navText}>
            Earnings
          </Text>
        </TouchableOpacity>

        <TouchableOpacity
          style={styles.navItem}
          onPress={() => navigation.navigate(availableRewardsCount > 0 ? 'ReferralRewards' : 'Products')}
        >
          <View style={styles.iconContainer}>
            <AntDesign
              name={availableRewardsCount > 0 ? 'gift' : 'shoppingcart'}
              size={24}
              color={currentScreen === 'Products' || currentScreen === 'ReferralRewards' ? '#FFD700' : '#FFFFFF'}
            />
            {availableRewardsCount > 0 && (
              <View style={styles.notificationBadge}>
                <Text style={styles.notificationText}>{availableRewardsCount}</Text>
              </View>
            )}
          </View>
          <Text style={currentScreen === 'Products' || currentScreen === 'ReferralRewards' ? styles.navTextActive : styles.navText}>
            {availableRewardsCount > 0 ? 'Rewards' : 'Products'}
          </Text>
        </TouchableOpacity>
      </View>
    </View>
  );
}

const styles = StyleSheet.create({
  bottomNavContainer: {
    width: '100%',
  },
  bottomNavContainerMobile: {
    alignSelf: 'stretch',
  },
  bottomNavContainerWeb: {
    position: 'absolute',
    bottom: 0,
    left: 0,
    right: 0,
    alignItems: 'center',
    paddingBottom: 0,
    pointerEvents: 'box-none',
    zIndex: 20,
  },
  bottomNav: {
    width: '100%',
    flexDirection: 'row',
    backgroundColor: '#1A1A1A',
    paddingVertical: 10,
    paddingHorizontal: 20,
    borderTopWidth: 1,
    borderTopColor: '#333333',
  },
  bottomNavWeb: {
    borderTopWidth: StyleSheet.hairlineWidth,
    borderColor: '#333333',
    borderRadius: 16,
    paddingVertical: 16,
    paddingHorizontal: 32,
    shadowColor: '#000000',
    shadowOpacity: 0.2,
    shadowOffset: { width: 0, height: -4 },
    shadowRadius: 12,
    backgroundColor: '#1A1A1A',
    elevation: 12,
  },
  navItem: {
    flex: 1,
    alignItems: 'center',
  },
  iconContainer: {
    position: 'relative',
  },
  notificationBadge: {
    position: 'absolute',
    top: -8,
    right: -8,
    backgroundColor: '#FF4444',
    borderRadius: 10,
    minWidth: 20,
    height: 20,
    justifyContent: 'center',
    alignItems: 'center',
    borderWidth: 2,
    borderColor: '#1A1A1A',
  },
  notificationText: {
    color: '#FFFFFF',
    fontSize: 10,
    fontWeight: 'bold',
  },
  navText: {
    color: '#FFFFFF',
    fontSize: 12,
  },
  navTextActive: {
    color: '#FFD700',
    fontSize: 12,
    fontWeight: 'bold',
  },
});
