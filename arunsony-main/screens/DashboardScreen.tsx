import React, { useState, useEffect } from 'react';
import { StyleSheet, Text, View, ScrollView, TouchableOpacity, Alert, Platform, useWindowDimensions } from 'react-native';
import { SafeAreaView } from 'react-native-safe-area-context';
import AntDesign from '@expo/vector-icons/AntDesign';
import { useAuth } from '../components/AuthContext';
import { apiServiceAxios, UserProgress, UserReward } from '../services/api-axios';
import FullscreenLoader from '../components/FullscreenLoader';
import { getResponsiveMetrics } from '../utils/responsive';

interface DashboardScreenProps {
  navigation: any;
  route?: {
    params?: {
      refreshData?: boolean;
    };
  };
}

export default function DashboardScreen({ navigation, route }: DashboardScreenProps) {
  const { user, hasPaid, updatePaymentStatus } = useAuth();
  const [userProgress, setUserProgress] = useState<UserProgress | null>(null);
  const [realTimePaymentStatus, setRealTimePaymentStatus] = useState<boolean | null>(null);
  const [isLoading, setIsLoading] = useState(true);
  const [thisMonthEarnings, setThisMonthEarnings] = useState<number>(0);
  const [thisMonthPercentage, setThisMonthPercentage] = useState<string>('0%');
  const [availableRewardsCount, setAvailableRewardsCount] = useState<number>(0);
  const [lifetimeEarnings, setLifetimeEarnings] = useState<number>(0);
  const [totalWithdrawals, setTotalWithdrawals] = useState<number>(0);
  const [commissionRate, setCommissionRate] = useState<string>('');
  const [progressPercentage, setProgressPercentage] = useState<string>('');
  const [nextLevelInfo, setNextLevelInfo] = useState<{
    nextLevel: number;
    referralsNeeded: number;
    currentReferrals: number;
  } | null>(null);
  const [tierRequirements, setTierRequirements] = useState<any[]>([]);
  const { width } = useWindowDimensions();
  const isWeb = Platform.OS === 'web';
  const { maxWidth, paddingHorizontal } = getResponsiveMetrics(width);
  const contentMaxWidth = maxWidth === '100%' ? width : maxWidth;
  const horizontalPadding = isWeb ? paddingHorizontal : 20;
  const scrollBottomPadding = isWeb ? 120 : 100;
  const isCompactLayout = contentMaxWidth < 520;
  const isLaptopWeb = isWeb && width >= 1024 && width < 1400;
  const shouldUseStatTwoColumn = contentMaxWidth <= 960;
  const statItemStyle = isLaptopWeb
    ? styles.desktopHalfWidthItem
    : shouldUseStatTwoColumn
    ? styles.halfWidthItem
    : styles.quarterWidthItem;
  const quickActionItemStyle = isLaptopWeb
    ? styles.desktopHalfWidthItem
    : contentMaxWidth <= 960
    ? styles.halfWidthItem
    : styles.quarterWidthItem;
  const lifetimeChangeStyle = lifetimeEarnings > 0 ? styles.positiveChange : styles.neutralChange;
  const referralsChangeStyle = userProgress?.referralCount && userProgress.referralCount > 0 ? styles.positiveChange : styles.neutralChange;
  const monthlyChangeStyle = thisMonthPercentage.includes('-')
    ? styles.negativeChange
    : thisMonthPercentage.includes('+')
    ? styles.positiveChange
    : styles.neutralChange;
  const walletChangeStyle = userProgress?.walletBalance && userProgress.walletBalance > 0 ? styles.positiveChange : styles.neutralChange;
  const isDesktopWeb = isWeb && contentMaxWidth >= 960;
  const desktopGridGap = 24;
  const calculateDesktopCardWidth = (columns: number) => {
    if (!isDesktopWeb || typeof contentMaxWidth !== 'number' || columns <= 0) {
      return undefined;
    }
    const totalGap = desktopGridGap * (columns - 1);
    return (contentMaxWidth - totalGap) / columns;
  };
  const statColumns = isLaptopWeb ? 2 : shouldUseStatTwoColumn ? 2 : 4;
  const quickActionColumns = isLaptopWeb ? 2 : contentMaxWidth <= 960 ? 2 : 4;
  const statCardDesktopWidth = calculateDesktopCardWidth(statColumns);
  const quickActionDesktopWidth = calculateDesktopCardWidth(quickActionColumns);
  const additionalActionDesktopWidth = calculateDesktopCardWidth(2);
  const statCardDesktopStyle =
    isDesktopWeb && typeof statCardDesktopWidth === 'number'
      ? isLaptopWeb
        ? styles.laptopHalfWidthItem
        : { width: statCardDesktopWidth }
      : null;
  const quickActionDesktopStyle =
    isDesktopWeb && typeof quickActionDesktopWidth === 'number'
      ? isLaptopWeb
        ? styles.laptopHalfWidthItem
        : { width: quickActionDesktopWidth }
      : null;
  const additionalActionDesktopStyle =
    isDesktopWeb && typeof additionalActionDesktopWidth === 'number'
      ? isLaptopWeb
        ? styles.laptopHalfWidthItem
        : { width: additionalActionDesktopWidth }
      : null;

  // Function to get commission rate from backend - Fully dynamic, no fallbacks
  const fetchCommissionRate = async () => {
    try {
      if (user?.userId) {
        const response = await apiServiceAxios.getUserCommissionRates(Number(user.userId));
        if (response.success && response.data) {
          const primaryRate = response.data.primaryCommissionRate;
          if (primaryRate !== undefined && primaryRate !== null) {
            setCommissionRate(`${primaryRate}%`);
            console.log('✅ Commission rate fetched from backend:', primaryRate + '%');
          }
        }
      }
    } catch (error) {
      console.error('Dashboard - Error fetching commission rate:', error);
    }
  };

  // Function to get tier requirements from backend - Fully dynamic, no fallbacks
  const fetchTierRequirements = async () => {
    try {
      const response = await apiServiceAxios.getTierRequirements();
      if (response.success && response.data) {
        setTierRequirements(response.data);
        console.log('✅ Tier requirements fetched from backend:', response.data);
      }
    } catch (error) {
      console.error('Dashboard - Error fetching tier requirements:', error);
    }
  };

  // Function to calculate progress percentage to next tier - Fully dynamic from backend
  const calculateProgressPercentage = (tierName?: string, levelNumber?: number, referralCount?: number) => {
    if (!tierName || !levelNumber || referralCount === undefined) {
      setProgressPercentage('');
      setNextLevelInfo(null);
      return;
    }

    // Check if tier requirements are loaded
    if (!tierRequirements || tierRequirements.length === 0) {
      console.log('⚠️ Tier requirements not yet loaded, skipping progress calculation');
      setProgressPercentage('');
      setNextLevelInfo(null);
      return;
    }

    // Use dynamic tier requirements from backend only - no fallbacks
    let tierMinimums: { [key: string]: number } = {};
    
    // Build tier requirements from backend data
    tierRequirements.forEach((tier: any) => {
      if (tier.name && tier.levels && tier.levels.length > 0) {
        // Get the minimum referrals for the first level of each tier
        const firstLevel = tier.levels[0];
        if (firstLevel && firstLevel.requiredReferrals) {
          tierMinimums[tier.name.toUpperCase()] = firstLevel.requiredReferrals;
        }
      }
    });
    console.log('✅ Using dynamic tier requirements from backend:', tierMinimums);

    // Get current tier minimum and next tier minimum
    const currentTierMin = tierMinimums[tierName];
    const nextTierMin = getNextTierMinimum(tierName, tierMinimums);

    if (nextTierMin === null) {
      // User is at the highest tier (DIAMOND) - show 100% progress
      setProgressPercentage('100%');
      setNextLevelInfo({
        nextLevel: levelNumber,
        referralsNeeded: 0,
        currentReferrals: referralCount
      });
      return;
    }

    // Calculate progress to next tier
    const progressToNextTier = Math.min((referralCount / nextTierMin) * 100, 100);
    const referralsNeeded = Math.max(nextTierMin - referralCount, 0);
    
    setProgressPercentage(`${Math.round(progressToNextTier)}%`);
    setNextLevelInfo({
      nextLevel: levelNumber,
      referralsNeeded: referralsNeeded,
      currentReferrals: referralCount
    });

    console.log('📊 Tier progress calculation:', {
      tierName,
      levelNumber,
      referralCount,
      currentTierMin,
      nextTierMin,
      progressToNextTier: Math.round(progressToNextTier),
      referralsNeeded
    });
  };

  // Helper function to get next tier minimum requirements
  const getNextTierMinimum = (currentTier: string, tierMinimums: { [key: string]: number }): number | null => {
    // Define the progression order
    const tierOrder = ['BRONZE', 'SILVER', 'GOLD', 'DIAMOND'];
    const currentIndex = tierOrder.indexOf(currentTier);
    
    if (currentIndex === -1 || currentIndex === tierOrder.length - 1) {
      // Current tier not found or is the highest tier
      return null;
    }
    
    const nextTier = tierOrder[currentIndex + 1];
    return tierMinimums[nextTier] || null;
  };

  // Helper function to get next tier name
  const getNextTierName = (currentTier?: string): string => {
    const tierNames: { [key: string]: string } = {
      'BRONZE': 'Silver',
      'SILVER': 'Gold',
      'GOLD': 'Diamond',
      'DIAMOND': 'Max Tier'
    };
    return tierNames[currentTier || ''] || 'Next Tier';
  };

  const fetchUserProgress = async () => {
    try {
      if (user?.userId) {
        const response = await apiServiceAxios.getUserProgress(Number(user.userId));
        if (response.success && response.data) {
          setUserProgress(response.data);
          console.log('Dashboard - User progress fetched:', response.data);
          
          // Don't calculate progress here - wait for tier requirements to be loaded
          // Progress will be calculated in refreshDashboardData after all data is fetched
        }
      }
    } catch (error) {
      console.error('Dashboard - Error fetching user progress:', error);
    }
  };

  const fetchRealTimePaymentStatus = async () => {
    try {
      if (user?.userId) {
        const response = await apiServiceAxios.getUserPaymentStatus(Number(user.userId));
        if (response.success && response.data) {
          setRealTimePaymentStatus(response.data.hasPaidActivation);
          console.log('Dashboard - Real-time payment status fetched:', response.data.hasPaidActivation);
        }
      }
    } catch (error) {
      console.error('Dashboard - Error fetching real-time payment status:', error);
    }
  };

  const fetchThisMonthEarnings = async () => {
    try {
      if (user?.userId) {
        console.log('Dashboard - Fetching APPROVED this month earnings for user:', user.userId);
        
        // Fetch commission history to calculate this month's APPROVED earnings only
        const historyResponse = await apiServiceAxios.getUserCommissionHistory(Number(user.userId));
        console.log('Dashboard - Commission history response:', historyResponse);

        if (historyResponse.success && historyResponse.data) {
          const commissionHistoryData = historyResponse.data;
          console.log('Dashboard - Commission history data:', commissionHistoryData);

          // Calculate "This Month" - ONLY show APPROVED commissions where user is the REFERRER (earned commissions)
          const currentMonth = new Date().toLocaleDateString('en-US', { month: 'short' });
          const currentMonthCommissions = commissionHistoryData.filter((commission: any) => {
            if (!commission.createdAt) return false;
            const commissionDate = new Date(commission.createdAt);
            const commissionMonth = commissionDate.toLocaleDateString('en-US', { month: 'short' });
            return commissionMonth === currentMonth;
          });
          
          // Only count APPROVED commissions where this user is the referrer (earned money)
          const approvedCommissions = currentMonthCommissions.filter((commission: any) => {
            return commission.referrerUserId === user.userId && 
                   commission.commissionStatus === 'PAID'; // Only approved/paid commissions
          });
          
          const currentMonthTotal = approvedCommissions.reduce((total: number, commission: any) => {
            return total + (parseFloat(commission.commissionAmount) || 0);
          }, 0);
          
          setThisMonthEarnings(currentMonthTotal);
          
          // Calculate percentage change (simplified for dashboard) - also only approved commissions
          const previousMonth = new Date();
          previousMonth.setMonth(previousMonth.getMonth() - 1);
          const previousMonthName = previousMonth.toLocaleDateString('en-US', { month: 'short' });
          
          const previousMonthCommissions = commissionHistoryData.filter((commission: any) => {
            if (!commission.createdAt) return false;
            const commissionDate = new Date(commission.createdAt);
            const commissionMonth = commissionDate.toLocaleDateString('en-US', { month: 'short' });
            return commissionMonth === previousMonthName;
          });
          
          const previousMonthEarnings = previousMonthCommissions
            .filter((commission: any) => 
              commission.referrerUserId === user.userId && 
              commission.commissionStatus === 'PAID' // Only approved/paid commissions
            )
            .reduce((total: number, commission: any) => {
              return total + (parseFloat(commission.commissionAmount) || 0);
            }, 0);
          
          const percentageChange = previousMonthEarnings === 0 ? 
            (currentMonthTotal > 0 ? '+100%' : '0%') :
            `${currentMonthTotal >= previousMonthEarnings ? '+' : ''}${Math.round(((currentMonthTotal - previousMonthEarnings) / previousMonthEarnings) * 100)}%`;
          
          setThisMonthPercentage(percentageChange);
          
          console.log('Dashboard - APPROVED this month earnings calculated:', {
            currentMonth,
            currentMonthTotal,
            previousMonthName,
            previousMonthEarnings,
            percentageChange,
            approvedCommissions: approvedCommissions.length,
            totalCommissions: currentMonthCommissions.length
          });
        }
      }
    } catch (error) {
      console.error('Dashboard - Error fetching approved this month earnings:', error);
    }
  };

  const refreshDashboardData = async () => {
    setIsLoading(true);
    try {
      await Promise.all([
        fetchUserProgress(),
        fetchRealTimePaymentStatus(),
        fetchThisMonthEarnings(),
        fetchAvailableRewardsCount(),
        fetchLifetimeEarnings(),
        fetchCommissionRate(),
        fetchTierRequirements()
      ]);
    } catch (error) {
      console.error('Dashboard - Error refreshing data:', error);
    } finally {
      setIsLoading(false);
    }
  };

  const fetchAvailableRewardsCount = async () => {
    try {
      if (user?.userId) {
        const response = await apiServiceAxios.getAvailableRewards(Number(user.userId));
        if (response.success && response.data) {
          const availableRewards = response.data.availableRewards || [];
          setAvailableRewardsCount(availableRewards.length);
          console.log('Dashboard - Available rewards count:', availableRewards.length);
        }
      }
    } catch (error) {
      console.error('Dashboard - Error fetching available rewards count:', error);
      setAvailableRewardsCount(0);
    }
  };

  const fetchLifetimeEarnings = async () => {
    try {
      if (user?.userId) {
        const response = await apiServiceAxios.getApprovedWalletBalance();
        if (response.success && response.data) {
          setLifetimeEarnings(response.data.totalEarnings || 0);
          setTotalWithdrawals(response.data.totalWithdrawals || 0);
          console.log('✅ Lifetime earnings updated:', response.data.totalEarnings);
          console.log('✅ Total withdrawals updated:', response.data.totalWithdrawals);
        }
      }
    } catch (error) {
      console.error('Error fetching lifetime earnings:', error);
    }
  };

  useEffect(() => {
    if (user?.userId) {
      refreshDashboardData();
    }
  }, [user?.userId]);

  // Listen for refresh parameter from navigation
  useEffect(() => {
    if (route?.params?.refreshData) {
      console.log('Dashboard - Refresh triggered from navigation');
      refreshDashboardData();
      // Clear the refresh parameter to avoid unnecessary re-renders
      navigation.setParams({ refreshData: undefined });
    }
  }, [route?.params?.refreshData]);

  // Recalculate progress when both userProgress and tierRequirements are available
  useEffect(() => {
    if (userProgress && tierRequirements.length > 0) {
      console.log('Dashboard - Recalculating progress with all data available');
      calculateProgressPercentage(
        userProgress.tierName,
        userProgress.levelNumber,
        userProgress.referralCount
      );
    }
  }, [userProgress, tierRequirements]);

  
  return (
    <SafeAreaView style={styles.container} edges={['top', 'left', 'right']}>
      <ScrollView
        style={styles.scrollView}
        showsVerticalScrollIndicator={false}
        contentContainerStyle={[
          styles.scrollContent,
          {
            paddingHorizontal: horizontalPadding,
            paddingBottom: scrollBottomPadding,
            alignItems: 'center',
          },
        ]}
      >
        <View style={[styles.contentWrapper, { maxWidth: contentMaxWidth }]}>
          {/* Header */}
          <View style={styles.header}>
            <View style={styles.headerMain}>
              <Text style={styles.dashboardTitle}>Dashboard</Text>
              <View style={styles.headerIcons}>
                <TouchableOpacity
                  style={styles.refreshButton}
                  onPress={refreshDashboardData}
                  disabled={isLoading}
                >
                  <AntDesign
                    name="reload1"
                    size={20}
                    color={isLoading ? '#666666' : '#FFD700'}
                  />
                </TouchableOpacity>
                <TouchableOpacity
                  style={styles.iconButton}
                  onPress={() => navigation.navigate('Profile')}
                >
                  <AntDesign name="user" size={30} color="#FFFFFF" />
                </TouchableOpacity>
              </View>
            </View>

            <Text style={styles.welcomeText}>
              Welcome back, {user?.name || user?.fullName}!
            </Text>
          </View>

          {/* Member Status Card - Fully Dynamic from Backend */}
          <View style={styles.goldMemberCard}>
            <View style={styles.goldMemberLeft}>
              <AntDesign name="star" size={32} color="#000000" style={styles.crownIcon} />
              <View style={styles.goldMemberInfo}>
                <Text style={styles.goldMemberTitle}>
                  {userProgress?.tierName} Member
                </Text>
                <Text style={styles.commissionRate}>
                  {commissionRate} Commission Rate
                </Text>
              </View>
            </View>
            <View style={styles.levelBadge}>
              <Text style={styles.levelText}>
                Level {userProgress?.levelNumber}
              </Text>
            </View>

            {/* Progress Bar Section - Dynamic from Backend */}
            <View style={styles.progressSection}>
              <Text style={styles.progressLabel}>
                Progress to {getNextTierName(userProgress?.tierName)}
              </Text>
              <View style={styles.progressBar}>
                <View
                  style={[
                    styles.progressFill,
                    {
                      width: progressPercentage as any,
                    },
                  ]}
                />
              </View>
              <Text style={styles.progressText}>
                {progressPercentage}
              </Text>
            </View>

            {/* Referral Progress Info */}
            {nextLevelInfo && nextLevelInfo.referralsNeeded > 0 && (
              <View style={styles.referralProgressInfo}>
                <Text style={styles.referralProgressText}>
                  {nextLevelInfo.referralsNeeded} more referral{nextLevelInfo.referralsNeeded !== 1 ? 's' : ''} needed for {getNextTierName(userProgress?.tierName)}
                </Text>
              </View>
            )}
          </View>

          {/* Statistics Section */}
          <View style={styles.statsSection}>
            <View
              style={[
                styles.statsGrid,
                isDesktopWeb && styles.desktopGrid,
                isDesktopWeb && { columnGap: desktopGridGap, rowGap: desktopGridGap },
              ]}
            >
              <View style={[styles.statCard, statItemStyle, isDesktopWeb && styles.desktopCardSpacing, statCardDesktopStyle]}>
                <View style={styles.statHeader}>
                  <AntDesign name="linechart" size={20} color="#FFD700" />
                  <Text style={[styles.statChange, lifetimeChangeStyle]}>
                    {lifetimeEarnings > 0 ? '+₹' + lifetimeEarnings.toFixed(0) : '₹0'}
                  </Text>
                </View>
                <Text style={styles.statAmount}>
                  ₹{lifetimeEarnings.toFixed(0)}
                </Text>
                <Text style={styles.statLabel}>Lifetime Earnings</Text>
              </View>

              <View style={[styles.statCard, statItemStyle, isDesktopWeb && styles.desktopCardSpacing, statCardDesktopStyle]}>
                <View style={styles.statHeader}>
                  <AntDesign name="team" size={20} color="#FFD700" />
                  <Text style={[styles.statChange, referralsChangeStyle]}>
                    {userProgress?.referralCount && userProgress.referralCount > 0 ? '+' + userProgress.referralCount : '0'}
                  </Text>
                </View>
                <Text style={styles.statAmount}>
                  {userProgress?.referralCount || 0}
                </Text>
                <Text style={styles.statLabel}>Active Referrals</Text>
              </View>

              <View style={[styles.statCard, statItemStyle, isDesktopWeb && styles.desktopCardSpacing, statCardDesktopStyle]}>
                <View style={styles.statHeader}>
                  <AntDesign name="linechart" size={20} color="#FFD700" />
                  <Text style={[styles.statChange, monthlyChangeStyle]}>
                    {thisMonthPercentage}
                  </Text>
                </View>
                <Text style={styles.statAmount}>
                  ₹{thisMonthEarnings.toFixed(0)}
                </Text>
                <Text style={styles.statLabel}>This Month</Text>
              </View>

              <View style={[styles.statCard, statItemStyle, isDesktopWeb && styles.desktopCardSpacing, statCardDesktopStyle]}>
                <View style={styles.statHeader}>
                  <AntDesign name="wallet" size={20} color="#FFD700" />
                  <Text style={[styles.statChange, walletChangeStyle]}>
                    {userProgress?.walletBalance && userProgress.walletBalance > 0 ? '₹' + userProgress.walletBalance.toFixed(0) : '₹0'}
                  </Text>
                </View>
                <Text style={styles.statAmount}>
                  ₹{userProgress?.walletBalance?.toFixed(2) || '0.00'}
                </Text>
                <Text style={styles.statLabel}>Available Balance</Text>
              </View>
            </View>
          </View>

          {/* Quick Actions */}
          <View style={styles.quickActionsSection}>
            <Text style={styles.sectionTitle}>Quick Actions</Text>
            <View
              style={[
                styles.quickActionsGrid,
                isDesktopWeb && styles.desktopGrid,
                isDesktopWeb && { columnGap: desktopGridGap, rowGap: desktopGridGap },
              ]}
            >
              <TouchableOpacity
                style={[
                  styles.actionButton,
                  quickActionItemStyle,
                  isDesktopWeb && styles.desktopCardSpacing,
                  quickActionDesktopStyle,
                ]}
                onPress={() => navigation.navigate('ShareReferral')}
              >
                <AntDesign name="team" size={24} color="#FFD700" style={styles.actionIcon} />
                <Text style={styles.actionText}>Share Referral</Text>
              </TouchableOpacity>

              <TouchableOpacity
                style={[
                  styles.actionButton,
                  quickActionItemStyle,
                  isDesktopWeb && styles.desktopCardSpacing,
                  quickActionDesktopStyle,
                ]}
                onPress={() => navigation.navigate('Withdraw')}
              >
                <AntDesign name="wallet" size={24} color="#FFD700" style={styles.actionIcon} />
                <Text style={styles.actionText}>Withdraw</Text>
              </TouchableOpacity>

              <TouchableOpacity
                style={[
                  styles.actionButton,
                  quickActionItemStyle,
                  isDesktopWeb && styles.desktopCardSpacing,
                  quickActionDesktopStyle,
                ]}
                onPress={() => navigation.navigate('ReferralRewards')}
              >
                <View style={styles.rewardButtonContainer}>
                  <AntDesign name="gift" size={24} color="#FFD700" style={styles.actionIcon} />
                  {availableRewardsCount > 0 && (
                    <View style={styles.rewardBadge}>
                      <Text style={styles.rewardBadgeText}>{availableRewardsCount}</Text>
                    </View>
                  )}
                </View>
                <Text style={styles.actionText}>My Rewards</Text>
              </TouchableOpacity>

              <TouchableOpacity
                style={[
                  styles.actionButton,
                  quickActionItemStyle,
                  isDesktopWeb && styles.desktopCardSpacing,
                  quickActionDesktopStyle,
                ]}
                onPress={() => navigation.navigate('Orders')}
              >
                <AntDesign name="shoppingcart" size={24} color="#FFD700" style={styles.actionIcon} />
                <Text style={styles.actionText}>My Orders</Text>
              </TouchableOpacity>
            </View>
          </View>

          {/* Additional Actions */}
          <View style={styles.additionalActionsSection}>
            <Text style={styles.sectionTitle}>More Actions</Text>
            <View
              style={[
                styles.additionalActionsGrid,
                isDesktopWeb && styles.desktopGrid,
                isDesktopWeb && { columnGap: desktopGridGap, rowGap: desktopGridGap },
              ]}
            >
              <TouchableOpacity
                style={[
                  styles.actionButton,
                  isLaptopWeb ? styles.desktopHalfWidthItem : styles.halfWidthItem,
                  isDesktopWeb && styles.desktopCardSpacing,
                  additionalActionDesktopStyle,
                ]}
                onPress={() => navigation.navigate('PaymentHistory')}
              >
                <AntDesign name="creditcard" size={24} color="#FFD700" style={styles.actionIcon} />
                <Text style={styles.actionText}>Payment History</Text>
              </TouchableOpacity>


              <TouchableOpacity
                style={[
                  styles.actionButton,
                  isLaptopWeb ? styles.desktopHalfWidthItem : styles.halfWidthItem,
                  isDesktopWeb && styles.desktopCardSpacing,
                  additionalActionDesktopStyle,
                ]}
                onPress={() => navigation.navigate('Support')}
              >
                <AntDesign name="customerservice" size={24} color="#FFD700" style={styles.actionIcon} />
                <Text style={styles.actionText}>Support</Text>
              </TouchableOpacity>
            </View>
          </View>
        </View>
      </ScrollView>

      {/* Dashboard Refresh Loading Overlay */}
      <FullscreenLoader
        visible={isLoading}
        title="Refreshing Dashboard..."
        message="Updating your dashboard data. Please wait..."
      />
    </SafeAreaView>
  );
}
 
const styles = StyleSheet.create({
  container: {
    flex: 1,
    backgroundColor: '#000000',
  },
  scrollView: {
    flex: 1,
  },
  scrollContent: {
    paddingTop: 24,
  },
  contentWrapper: {
    width: '100%',
  },
  header: {
    width: '100%',
    marginBottom: 24,
  },

  headerMain: {
    flexDirection: 'row',
    justifyContent: 'space-between',
    alignItems: 'center',
    marginBottom: 10,
  },
  dashboardTitle: {
    fontSize: 24,
    fontWeight: 'bold',
    color: '#FFFFFF',
  },
  headerIcons: {
    flexDirection: 'row',
  },
  iconButton: {
    marginLeft: 15,
  },
  refreshButton: {
    width: 40,
    height: 40,
    alignItems: 'center',
    justifyContent: 'center',
    backgroundColor: '#1A1A1A',
    borderRadius: 20,
    marginRight: 10,
  },

  welcomeText: {
    color: '#CCCCCC',
    fontSize: 16,
    marginTop: 6,
  },
  goldMemberCard: {
    backgroundColor: '#FFD700',
    width: '100%',
    padding: 20,
    borderRadius: 12,
    marginBottom: 24,
  },
  goldMemberLeft: {
    flexDirection: 'row',
    alignItems: 'center',
    marginBottom: 15,
  },
  crownIcon: {
    marginRight: 15,
  },
  goldMemberInfo: {
    flex: 1,
  },
  goldMemberTitle: {
    fontSize: 20,
    fontWeight: 'bold',
    color: '#000000',
    marginBottom: 5,
  },
  commissionRate: {
    fontSize: 14,
    color: '#333333',
  },
  levelBadge: {
    backgroundColor: '#000000',
    paddingHorizontal: 10,
    paddingVertical: 5,
    borderRadius: 15,
    alignSelf: 'flex-start',
    marginBottom: 15,
  },
  levelText: {
    color: '#FFD700',
    fontSize: 12,
    fontWeight: 'bold',
  },
  progressSection: {
    flexDirection: 'row',
    alignItems: 'center',
    justifyContent: 'space-between',
    marginTop: 12,
  },
  progressLabel: {
    color: '#000000',
    fontSize: 13,
    fontWeight: '500',
    flex: 1,
  },
  progressBar: {
    flex: 2,
    height: 8,
    backgroundColor: '#E0E0E0',
    borderRadius: 4,
    marginHorizontal: 10,
    overflow: 'hidden',
  },
  progressFill: {
    height: '100%',
    backgroundColor: '#000000',
    borderRadius: 4,
    minWidth: 2,
  },
  progressText: {
    color: '#000000',
    fontSize: 13,
    fontWeight: 'bold',
    minWidth: 40,
    textAlign: 'right',
  },
  referralProgressInfo: {
    marginTop: 8,
    paddingVertical: 6,
    paddingHorizontal: 12,
    backgroundColor: 'rgba(0, 0, 0, 0.1)',
    borderRadius: 6,
    alignItems: 'center',
  },
  referralProgressText: {
    color: '#000000',
    fontSize: 12,
    fontWeight: '500',
    textAlign: 'center',
  },
  statsSection: {
    width: '100%',
    marginBottom: 24,
  },
  statsGrid: {
    flexDirection: 'row',
    flexWrap: 'wrap',
    justifyContent: 'space-between',
  },
  statCard: {
    backgroundColor: '#1A1A1A',
    paddingVertical: 18,
    paddingHorizontal: 18,
    borderRadius: 12,
    marginBottom: 12,
    alignItems: 'flex-start',
  },
  statHeader: {
    width: '100%',
    flexDirection: 'row',
    justifyContent: 'space-between',
    alignItems: 'center',
    marginBottom: 12,
  },

  statChange: {
    fontSize: 12,
    fontWeight: 'bold',
  },
  positiveChange: {
    color: '#4CAF50',
  },
  negativeChange: {
    color: '#FF5252',
  },
  neutralChange: {
    color: '#CCCCCC',
  },
  statAmount: {
    fontSize: 20,
    fontWeight: 'bold',
    color: '#FFFFFF',
    marginBottom: 6,
  },
  statLabel: {
    fontSize: 12,
    color: '#CCCCCC',
  },
  quickActionsSection: {
    width: '100%',
    marginBottom: 24,
  },
  sectionTitle: {
    fontSize: 18,
    fontWeight: 'bold',
    color: '#FFFFFF',
    marginBottom: 15,
  },
  quickActionsGrid: {
    flexDirection: 'row',
    flexWrap: 'wrap',
    justifyContent: 'space-between',
  },
  actionButton: {
    backgroundColor: '#1A1A1A',
    paddingVertical: 18,
    paddingHorizontal: 18,
    borderRadius: 12,
    marginBottom: 12,
    alignItems: 'flex-start',
  },
  additionalActionsSection: {
    width: '100%',
    marginBottom: 32,
  },
  additionalActionsGrid: {
    flexDirection: 'row',
    flexWrap: 'wrap',
    justifyContent: 'space-between',
  },
  actionIcon: {
    marginBottom: 10,
  },
  actionText: {
    color: '#FFFFFF',
    fontSize: 14,
    fontWeight: 'bold',
    textAlign: 'left',
  },
  rewardButtonContainer: {
    position: 'relative',
  },
  rewardBadge: {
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
  rewardBadgeText: {
    color: '#FFFFFF',
    fontSize: 10,
    fontWeight: 'bold',
  },
  fullWidthItem: {
    width: '100%',
  },
  halfWidthItem: {
    width: '48%',
  },
  laptopHalfWidthItem: {
    width: '48%',
    maxWidth: 480,
  },
  desktopHalfWidthItem: {
    width: '48%',
  },
  quarterWidthItem: {
    width: '23%',
  },
  desktopGrid: {
    justifyContent: 'flex-start',
  },
  desktopCardSpacing: {
    marginBottom: 0,
  },

});
