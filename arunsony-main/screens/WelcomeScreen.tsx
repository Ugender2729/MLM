import React, { useState, useRef, useEffect, useCallback, useMemo } from 'react';
import { StyleSheet, Text, View, TouchableOpacity, FlatList, Platform, useWindowDimensions, ViewStyle } from 'react-native';
import { SafeAreaView } from 'react-native-safe-area-context';
import AntDesign from '@expo/vector-icons/AntDesign';
import { useAuth } from '../components/AuthContext';
import { getResponsiveMetrics } from '../utils/responsive';

interface WelcomeScreenProps {
  navigation: any;
}

export default function WelcomeScreen({ navigation }: WelcomeScreenProps) {
  const [currentIndex, setCurrentIndex] = useState(0);
  const flatListRef = useRef<FlatList>(null);
  const { isAuthenticated } = useAuth();

  useEffect(() => {
    // If user is already authenticated, navigate to main app
    if (isAuthenticated) {
      navigation.replace('TabNavigator');
    }
  }, [isAuthenticated, navigation]);

  const { width: windowWidth } = useWindowDimensions();
  const isWeb = Platform.OS === 'web';
  const { maxWidth: responsiveMaxWidth, paddingHorizontal: responsivePadding } = getResponsiveMetrics(windowWidth);
  const contentMaxWidth = responsiveMaxWidth === '100%' ? windowWidth : responsiveMaxWidth;
  const slideHorizontalPadding = isWeb ? Math.max(responsivePadding, 20) : 20;
  const slideVerticalPadding = isWeb ? (windowWidth >= 992 ? 56 : windowWidth >= 768 ? 48 : 36) : 24;
  const paginationBottomOffset = isWeb ? (windowWidth <= 640 ? 32 : 48) : 100;
  const skipTopOffset = isWeb ? (windowWidth <= 640 ? 16 : 24) : 50;
  const benefitTwoColumn = true;

  const outerSlideStyle = useMemo(
    () => ({
      width: windowWidth,
      minHeight: isWeb
        ? windowWidth >= 1280
          ? 600
          : windowWidth >= 1024
          ? 580
          : windowWidth >= 768
          ? 560
          : windowWidth >= 600
          ? 540
          : 520
        : undefined,
      justifyContent: isWeb ? ('center' as const) : ('flex-start' as const),
    }),
    [windowWidth, isWeb]
  );

  const featureCardStyle = useMemo(
    () => [styles.featureCard, isWeb && styles.featureCardWeb],
    [isWeb]
  );
  const levelCardStyle = useMemo(
    () => [
      styles.levelCard,
      isWeb && styles.levelCardWeb,
      isWeb && {
        minHeight:
          windowWidth >= 1280
            ? 120
            : windowWidth >= 1024
            ? 110
            : windowWidth >= 768
            ? 100
            : 90,
        justifyContent: 'center' as const,
      },
    ],
    [isWeb, windowWidth]
  );
  const innerSlideStyle = useMemo(
    () => ({
      maxWidth: contentMaxWidth,
      paddingHorizontal: slideHorizontalPadding,
      paddingVertical: slideVerticalPadding,
      width: '100%' as const,
      alignItems: (isWeb ? 'center' : 'stretch') as 'center' | 'stretch',
      rowGap: isWeb ? 20 : 0,
      minHeight: isWeb
        ? windowWidth >= 1280
          ? 580
          : windowWidth >= 1024
          ? 560
          : windowWidth >= 768
          ? 540
          : windowWidth >= 600
          ? 520
          : 500
        : undefined,
      justifyContent: isWeb ? ('center' as const) : ('flex-start' as const),
    }),
    [contentMaxWidth, slideHorizontalPadding, slideVerticalPadding, isWeb, windowWidth]
  );
  const sectionTitleStyle = useMemo(
    () => [styles.sectionTitle, isWeb && styles.sectionTitleWeb],
    [isWeb]
  );
  const sectionSubtitleStyle = useMemo(
    () => [styles.subtitle, isWeb && styles.sectionSubtitleWeb],
    [isWeb]
  );
  const benefitsGridStyle = useMemo(() => {
    const styleArray: Array<ViewStyle | undefined> = [styles.benefitsGrid];
    styleArray.push(styles.benefitsGridTwoColumn);
    if (isWeb) {
      styleArray.push(styles.benefitsGridWeb);
    }
    return styleArray;
  }, [isWeb]);

  const heroSectionStyle = useMemo(
    () => [
      styles.heroSection,
      isWeb && styles.heroSectionWeb,
      isWeb && { minHeight: windowWidth >= 768 ? 520 : windowWidth >= 600 ? 480 : 440, justifyContent: 'center' as const },
    ],
    [isWeb, windowWidth]
  );
  const heroButtonStyle = useMemo(
    () => [styles.primaryButton, isWeb && styles.primaryButtonWeb],
    [isWeb]
  );
  const heroLoginStyle = useMemo(
    () => [styles.loginLink, isWeb && styles.loginLinkWeb],
    [isWeb]
  );

  const carouselData = [
    {
      id: '1',
      type: 'features',
      title: 'Why Choose CQ Wealth?',
      content: [
        {
          icon: 'linechart',
          title: 'Unlimited Earning Potential',
          description: 'Earn from multiple levels with our proven wealth building structure'
        },
        {
          icon: 'team',
          title: 'Build Your Network',
          description: 'Create a strong downline and watch your passive income grow.'
        },
        {
          icon: 'gift',
          title: 'Premium Products',
          description: 'Custom t-shirts, mugs, and chocolates for every member.'
        },
        {
          icon: 'star',
          title: 'Level Up System',
          description: 'Progress from Bronze to Gold with exclusive perks.'
        }
      ]
    },
    {
      id: '2',
      type: 'levels',
      title: 'Membership Levels',
      content: [
        { name: 'Bronze', earning: 'Earn 10%', color: '#CD7F32' },
        { name: 'Silver', earning: 'Earn 15%', color: '#C0C0C0' },
        { name: 'Gold', earning: 'Earn 20%', color: '#FFD700' }
      ]
    },
    {
      id: '3',
      type: 'cta',
      title: 'Exclusive Benefits Await',
      description: 'Unlock premium rewards, exclusive products, and a supportive community of successful entrepreneurs',
      content: [
        {
          icon: 'gift',
          title: 'Premium Products',
          description: 'Exclusive merchandise'
        },
        {
          icon: 'team',
          title: 'Community',
          description: 'Supportive network'
        },
        {
          icon: 'heart',
          title: 'Rewards',
          description: 'Loyalty bonuses'
        },
        {
          icon: 'star',
          title: 'VIP Access',
          description: 'Special privileges'
        }
      ]
    },
    {
      id: '4',
      type: 'hero',
      title: 'CQ Wealth',
      subtitle: 'Join the ultimate referral lifestyle club and build your financial freedom.'
    }
  ];

  const renderCarouselItem = ({ item }: { item: any }) => {
    switch (item.type) {
      case 'features':
        return (
          <View style={[styles.carouselItemWrapper, outerSlideStyle]}>
            <View style={[styles.carouselItem, innerSlideStyle]}>
              <Text style={sectionTitleStyle}>{item.title}</Text>
              {item.content.map((feature: any, index: number) => (
                <View key={index} style={featureCardStyle}>
                  <AntDesign name={feature.icon as any} size={24} color="#FFD700" style={styles.featureIcon} />
                  <View style={styles.featureContent}>
                    <Text style={styles.featureTitle}>{feature.title}</Text>
                    <Text style={styles.featureDescription}>{feature.description}</Text>
                  </View>
                </View>
              ))}
            </View>
          </View>
        );

      case 'levels':
        return (
          <View style={[styles.carouselItemWrapper, outerSlideStyle]}>
            <View style={[styles.carouselItem, innerSlideStyle]}>
              <Text style={sectionTitleStyle}>{item.title}</Text>
              <View style={styles.levelGrid}>
                {item.content.map((level: any, index: number) => (
                  <TouchableOpacity
                    key={index}
                    style={levelCardStyle}
                    onPress={() => navigation.navigate('Levels')}
                  >
                    <View style={styles.levelLeft}>
                      <AntDesign name="star" size={24} color={level.color} style={styles.levelIcon} />
                      <View style={styles.levelTextContainer}>
                        <Text style={styles.levelName}>{level.name}</Text>
                        <Text style={styles.levelEarning}>{level.earning}</Text>
                      </View>
                    </View>
                    <View style={styles.levelRight}>
                      {level.name === 'Gold' && (
                        <View style={styles.premiumBadge}>
                          <Text style={styles.premiumText}>PREMIUM</Text>
                        </View>
                      )}
                      <AntDesign name="right" size={16} color="#666" />
                    </View>
                  </TouchableOpacity>
                ))}
              </View>
            </View>
          </View>
        );

             case 'cta':
         const benefits: any[] = item.content || [];

         return (
           <View style={[styles.carouselItemWrapper, outerSlideStyle]}>
             <View style={[styles.carouselItem, innerSlideStyle]}>
               <Text style={sectionTitleStyle}>{item.title}</Text>
               <Text style={sectionSubtitleStyle}>{item.description}</Text>

               {/* Benefits Grid */}
               <View style={benefitsGridStyle}>
                {benefits.map((benefit: any, index: number) => (
                  <View
                    key={`benefit-${index}`}
                    style={[
                      styles.benefitCardBase,
                      isWeb ? styles.benefitItemHalfWeb : styles.benefitItemHalf,
                      isWeb && { minHeight: windowWidth >= 1280 ? 200 : windowWidth >= 1024 ? 180 : windowWidth >= 768 ? 160 : 140, justifyContent: 'center' as const },
                    ]}
                  >
                    <AntDesign name={benefit.icon as any} size={32} color="#FFD700" />
                    <Text style={styles.benefitTitle}>{benefit.title}</Text>
                    <Text style={styles.benefitSubtitle}>{benefit.description}</Text>
                  </View>
                ))}
               </View>
             </View>
           </View>
         );

      case 'hero':
        return (
          <View style={[styles.carouselItemWrapper, outerSlideStyle]}>
            <View style={[styles.carouselItem, innerSlideStyle]}>
              <View style={heroSectionStyle}>
                <View style={styles.logoContainer}>
                  <AntDesign name="star" size={48} color="#FFD700" />
                </View>
                <Text style={styles.mainTitle}>{item.title}</Text>
                <Text style={[styles.subtitle, isWeb && styles.sectionSubtitleWeb]}>{item.subtitle}</Text>
                
                <TouchableOpacity
                  style={heroButtonStyle}
                  onPress={() => navigation.navigate('Join')}
                >
                  <Text style={styles.primaryButtonText}>Join Now</Text>
                  <AntDesign name="arrowright" size={18} color="#000000" style={{ marginLeft: 10 }} />
                </TouchableOpacity>
                
                <TouchableOpacity
                  style={heroLoginStyle}
                  onPress={() => navigation.navigate('Login')}
                >
                  <Text style={styles.loginText}>Already a Member? Login</Text>
                </TouchableOpacity>
              </View>
            </View>
          </View>
        );

      default:
        return null;
    }
  };

  // Use useCallback to keep the function reference stable (required for web FlatList)
  // This prevents the "Changing onViewableItemsChanged on the fly is not supported" error
  const onViewableItemsChanged = useCallback(({ viewableItems }: any) => {
    if (viewableItems.length > 0 && viewableItems[0].index !== null) {
      setCurrentIndex(viewableItems[0].index);
    }
  }, []);

  // Stable viewability config (required for web - object reference must not change)
  const viewabilityConfig = useRef({
    itemVisiblePercentThreshold: 50,
  }).current;

  return (
    <SafeAreaView style={styles.container} edges={['top', 'left', 'right']}>
      <FlatList
        ref={flatListRef}
        data={carouselData}
        renderItem={renderCarouselItem}
        keyExtractor={(item) => item.id}
        horizontal
        pagingEnabled
        showsHorizontalScrollIndicator={false}
        onViewableItemsChanged={onViewableItemsChanged}
        viewabilityConfig={viewabilityConfig}
      />
      
      {/* Pagination Dots */}
      <View style={[styles.paginationContainer, { bottom: paginationBottomOffset }]}>
        {carouselData.map((_, index) => (
          <View
            key={index}
            style={[
              styles.paginationDot,
              { backgroundColor: index === currentIndex ? '#FFD700' : '#666666' }
            ]}
          />
        ))}
      </View>

      {/* Skip Button */}
      <TouchableOpacity
        style={[styles.skipButton, { top: skipTopOffset, right: slideHorizontalPadding }]}
        onPress={() => navigation.navigate('Login')}
      >
        <Text style={styles.skipText}>Skip</Text>
      </TouchableOpacity>
    </SafeAreaView>
  );
}

const styles = StyleSheet.create({
  container: {
    flex: 1,
    backgroundColor: '#000000',
  },
  carouselItemWrapper: {
    flex: 1,
    justifyContent: 'center',
    alignItems: 'center',
  },
  carouselItem: {
    flex: 1,
    justifyContent: 'center',
    alignItems: 'center',
    width: '100%',
  },
  heroSection: {
    alignItems: 'center',
    padding: 20,
    paddingTop: 40,
  },
  heroSectionWeb: {
    maxWidth: 360,
    paddingHorizontal: 16,
    paddingTop: 48,
  },
  logoContainer: {
    marginBottom: 15,
  },
  mainTitle: {
    fontSize: 28,
    fontWeight: 'bold',
    color: '#FFD700',
    textAlign: 'center',
    marginBottom: 10,
  },
  subtitle: {
    fontSize: 16,
    color: '#CCCCCC',
    textAlign: 'center',
    marginBottom: 30,
    lineHeight: 22,
  },
  primaryButton: {
    backgroundColor: '#FFD700',
    paddingHorizontal: 30,
    paddingVertical: 15,
    borderRadius: 8,
    flexDirection: 'row',
    alignItems: 'center',
    marginBottom: 15,
  },
  primaryButtonWeb: {
    width: '100%',
    justifyContent: 'center',
    maxWidth: 320,
  },
  primaryButtonText: {
    color: '#000000',
    fontSize: 18,
    fontWeight: 'bold',
  },
  loginLink: {
    marginBottom: 20,
  },
  loginLinkWeb: {
    marginBottom: 28,
  },
  loginText: {
    color: '#CCCCCC',
    fontSize: 16,
    textDecorationLine: 'underline',
  },
  sectionTitle: {
    fontSize: 24,
    fontWeight: 'bold',
    color: '#FFD700',
    textAlign: 'center',
    marginBottom: 20,
  },
  sectionTitleWeb: {
    marginTop: 24,
  },
  featureCard: {
    flexDirection: 'row',
    alignItems: 'center',
    marginBottom: 16,
    padding: 15,
    backgroundColor: '#2A2A2A',
    borderRadius: 8,
    width: '100%',
  },
  featureCardWeb: {
    maxWidth: 360,
    paddingVertical: 14,
    paddingHorizontal: 14,
  },
  featureIcon: {
    marginRight: 15,
  },
  featureContent: {
    flex: 1,
  },
  featureTitle: {
    fontSize: 16,
    fontWeight: 'bold',
    color: '#FFFFFF',
    marginBottom: 5,
  },
  featureDescription: {
    fontSize: 14,
    color: '#CCCCCC',
    lineHeight: 20,
  },
  levelGrid: {
    flexDirection: 'column',
    alignItems: 'center',
    width: '100%',
    paddingHorizontal: 20,
  },
  levelCard: {
    width: '100%',
    maxWidth: 280,
    backgroundColor: '#2A2A2A',
    padding: 18,
    borderRadius: 12,
    alignItems: 'center',
    marginBottom: 12,
    borderWidth: 2,
    borderColor: '#FFD700',
    flexDirection: 'row',
    justifyContent: 'space-between',
    shadowColor: '#FFD700',
    shadowOffset: {
      width: 0,
      height: 2,
    },
    shadowOpacity: 0.3,
    shadowRadius: 8,
    elevation: 8,
  },
  levelCardWeb: {
    maxWidth: 360,
    paddingVertical: 16,
    paddingHorizontal: 16,
  },
  levelLeft: {
    flexDirection: 'row',
    alignItems: 'center',
    flex: 1,
  },
  levelTextContainer: {
    marginLeft: 12,
  },
  levelIcon: {
    marginBottom: 0,
  },
  levelName: {
    fontSize: 16,
    fontWeight: 'bold',
    color: '#FFFFFF',
    marginBottom: 2,
    textAlign: 'left',
  },
  levelEarning: {
    fontSize: 14,
    color: '#FFD700',
    fontWeight: '600',
    textAlign: 'left',
  },
  levelRight: {
    alignItems: 'center',
    justifyContent: 'center',
  },
  premiumCard: {
    borderColor: '#FFD700',
    borderWidth: 2,
    shadowColor: '#FFD700',
    shadowOpacity: 0.3,
    shadowRadius: 8,
    elevation: 8,
  },
  premiumBadge: {
    backgroundColor: '#FFD700',
    paddingHorizontal: 6,
    paddingVertical: 2,
    borderRadius: 8,
    marginTop: 4,
  },
  premiumText: {
    color: '#000000',
    fontSize: 8,
    fontWeight: 'bold',
  },
  readyDescription: {
    fontSize: 16,
    color: '#CCCCCC',
    textAlign: 'center',
    marginBottom: 20,
    lineHeight: 22,
  },
  secondaryButton: {
    backgroundColor: '#FFD700',
    paddingHorizontal: 30,
    paddingVertical: 15,
    borderRadius: 8,
    alignItems: 'center',
  },
  secondaryButtonText: {
    color: '#000000',
    fontSize: 18,
    fontWeight: 'bold',
  },
  paginationContainer: {
    flexDirection: 'row',
    justifyContent: 'center',
    alignItems: 'center',
    position: 'absolute',
    bottom: 100,
    left: 0,
    right: 0,
  },
  paginationDot: {
    width: 10,
    height: 10,
    borderRadius: 5,
    marginHorizontal: 5,
  },
  skipButton: {
    position: 'absolute',
    top: 50,
    right: 20,
    padding: 10,
  },
  skipText: {
    color: '#CCCCCC',
    fontSize: 16,
    fontWeight: '600',
  },
  benefitItem: {
    backgroundColor: '#2A2A2A',
    padding: 20,
    borderRadius: 8,
    alignItems: 'center',
    marginBottom: 15,
  },
  benefitsGrid: {
    flexDirection: 'row',
    flexWrap: 'wrap',
    justifyContent: 'space-between',
    width: '100%',
    marginTop: 20,
  },
  benefitsGridTwoColumn: {
    rowGap: 16,
  },
  benefitsGridWeb: {
    marginBottom: 32,
    maxWidth: 360,
    alignSelf: 'center',
  },
  benefitItemHalf: {
    width: '48%',
    marginBottom: 16,
  },
  benefitItemHalfWeb: {
    width: '47%',
    marginBottom: 16,
    marginHorizontal: '1.5%',
  },
  benefitCardBase: {
    backgroundColor: '#2A2A2A',
    padding: 16,
    borderRadius: 12,
    alignItems: 'center',
  },
  benefitTitle: {
    fontSize: 14,
    fontWeight: 'bold',
    color: '#FFFFFF',
    marginTop: 10,
    marginBottom: 5,
    textAlign: 'center',
  },
  benefitSubtitle: {
    fontSize: 12,
    color: '#CCCCCC',
    textAlign: 'center',
  },
  sectionSubtitleWeb: {
    marginBottom: 24,
  },
});
