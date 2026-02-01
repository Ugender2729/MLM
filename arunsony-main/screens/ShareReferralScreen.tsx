import React, { useState, useEffect } from 'react';
import { StyleSheet, Text, View, TouchableOpacity, ScrollView, Clipboard, Share, ActivityIndicator, Linking, Platform } from 'react-native';
import { SafeAreaView } from 'react-native-safe-area-context';
import AntDesign from '@expo/vector-icons/AntDesign';
import { useAuth } from '../components/AuthContext';
import { apiServiceAxios } from '../services/api-axios';
import FullscreenLoader from '../components/FullscreenLoader';
import { fetchAppConfig, buildShareMessage } from '../utils/appConfig';
import { showAlert } from '../utils/alert';

interface ShareReferralScreenProps {
  navigation: any;
}

interface ReferralStats {
  totalReferrals: number;
  totalEarned: string;
  activeMembers: number;
  thisMonthReferrals: number;
}

export default function ShareReferralScreen({ navigation }: ShareReferralScreenProps) {
  const [copied, setCopied] = useState(false);
  const [loading, setLoading] = useState(true);
  const [stats, setStats] = useState<ReferralStats>({
    totalReferrals: 0,
    totalEarned: '₹0',
    activeMembers: 0,
    thisMonthReferrals: 0,
  });
  const { user } = useAuth();
  
  const [apkUrl, setApkUrl] = useState<string>('https://expo.dev/accounts/arun-j/projects/MLMApp/builds/c55b55cb-c3d4-4b60-bcc4-2c79e6433976');
  const [shareTemplate, setShareTemplate] = useState<string>('');

  const sharePlatforms = [
    { name: 'WhatsApp', icon: 'message1', color: '#25D366' },
    { name: 'Telegram', icon: 'message1', color: '#0088cc' },
    { name: 'Facebook', icon: 'facebook-square', color: '#1877f2' },
    { name: 'Instagram', icon: 'instagram', color: '#e4405f' },
    { name: 'Twitter', icon: 'twitter', color: '#1da1f2' },
    { name: 'Email', icon: 'mail', color: '#ea4335' },
    { name: 'SMS', icon: 'message1', color: '#34c759' },
    { name: 'Copy Link', icon: 'copy1', color: '#ff9500' },
  ];

  // Get actual referral code from user data
  const referralCode = user?.referralCode || user?.refer || `CQ${user?.userId || '12345'}`;
  const referralUrl = `${apkUrl}?ref=${referralCode}`;
  const shareMessage = shareTemplate ? buildShareMessage(shareTemplate, referralCode, referralUrl) : `Join CQ Wealth and start earning! Use my referral code: ${referralCode}\n\nDownload APK: ${referralUrl}\n\nAfter installing, use referral code: ${referralCode}`;

  // Fetch referral stats and app config
  useEffect(() => {
    fetchAppConfig().then(config => {
      setApkUrl(config.apkDownloadUrl);
      if (config.shareMessageTemplate) {
        setShareTemplate(config.shareMessageTemplate);
      }
    });
    fetchReferralStats();
  }, []);

  const fetchReferralStats = async () => {
    try {
      setLoading(true);
      
      if (!user?.userId) {
        console.log('No user ID available');
        setLoading(false);
        return;
      }

      // Fetch referral data and earnings data in parallel
      const [referralsResponse, balanceResponse] = await Promise.all([
        apiServiceAxios.getUserReferrals(user.userId),
        apiServiceAxios.getApprovedWalletBalance()
      ]);

      if (referralsResponse.success && referralsResponse.data) {
        const referrals = referralsResponse.data.referrals || [];
        const totalReferrals = referrals.length;
        
        // Count active members (those who paid activation)
        const activeMembers = referrals.filter((ref: any) => ref.hasPaidActivation === true).length;
        
        // Count this month's referrals
        const currentDate = new Date();
        const currentMonth = currentDate.getMonth();
        const currentYear = currentDate.getFullYear();
        
        const thisMonthReferrals = referrals.filter((ref: any) => {
          if (!ref.createdAt) return false;
          const refDate = new Date(ref.createdAt);
          return refDate.getMonth() === currentMonth && refDate.getFullYear() === currentYear;
        }).length;

        // Get total earned - use same source as Dashboard's lifetime earnings
        let totalEarned = '₹0';
        if (balanceResponse.success && balanceResponse.data) {
          const earnings = balanceResponse.data.totalEarnings || 0;
          totalEarned = `₹${earnings.toFixed(0)}`;
          console.log('✅ ShareReferral - Lifetime earnings:', earnings);
        }

        setStats({
          totalReferrals,
          totalEarned,
          activeMembers,
          thisMonthReferrals,
        });
        
        console.log('📊 ShareReferral - Stats updated:', {
          totalReferrals,
          totalEarned,
          activeMembers,
          thisMonthReferrals
        });
      }
    } catch (error) {
      console.error('Error fetching referral stats:', error);
      showAlert('Error', 'Failed to load referral statistics');
    } finally {
      setLoading(false);
    }
  };

  const copyToClipboard = () => {
    try {
      Clipboard.setString(referralUrl);
      setCopied(true);
      showAlert('Copied!', 'Referral link copied to clipboard');
      setTimeout(() => setCopied(false), 2000);
    } catch (error) {
      showAlert('Error', 'Failed to copy to clipboard');
    }
  };

  const shareReferral = async () => {
    try {
      const result = await Share.share({
        message: shareMessage,
        url: referralUrl,
        title: 'Join CQ Wealth',
      });

      if (result.action === Share.sharedAction) {
        if (result.activityType) {
          // Shared with activity type of result.activityType
          console.log('Shared with activity type:', result.activityType);
        } else {
          // Shared
          console.log('Shared successfully');
        }
      } else if (result.action === Share.dismissedAction) {
        // Dismissed
        console.log('Share dismissed');
      }
    } catch (error) {
      showAlert('Error', 'Failed to share referral');
    }
  };

  const shareViaPlatform = async (platform: string) => {
    const encodedMessage = encodeURIComponent(shareMessage);
    const encodedUrl = encodeURIComponent(referralUrl);

    const tryOpenUrls = async (urls: string[]) => {
      for (const url of urls) {
        try {
          const supported = await Linking.canOpenURL(url);
          if (supported) {
            await Linking.openURL(url);
            return true;
          }
        } catch (e) {
          // continue to next url
        }
      }
      return false;
    };

    try {
      switch (platform) {
        case 'WhatsApp': {
          const urls = [
            `whatsapp://send?text=${encodedMessage}`,
            `https://wa.me/?text=${encodedMessage}`,
          ];
          const opened = await tryOpenUrls(urls);
          if (!opened) showAlert('Not installed', 'WhatsApp is not available on this device.');
          break;
        }
        case 'Telegram': {
          const urls = [
            `tg://msg?text=${encodedMessage}`,
            `tg://share?text=${encodedMessage}`,
            `https://t.me/share/url?url=${encodedUrl}&text=${encodedMessage}`,
          ];
          const opened = await tryOpenUrls(urls);
          if (!opened) showAlert('Not installed', 'Telegram is not available on this device.');
          break;
        }
        case 'Facebook': {
          const urls = [
            `fb://facewebmodal/f?href=https://www.facebook.com/sharer/sharer.php?u=${encodedUrl}`,
            `https://www.facebook.com/sharer/sharer.php?u=${encodedUrl}`,
          ];
          const opened = await tryOpenUrls(urls);
          if (!opened) showAlert('Unavailable', 'Facebook share is not available.');
          break;
        }
        case 'Instagram': {
          // Instagram does not allow prefilled text; open app and copy message as a helper
          Clipboard.setString(shareMessage);
          const opened = await tryOpenUrls([
            'instagram://app',
            'https://www.instagram.com/',
          ]);
          if (!opened) showAlert('Unavailable', 'Instagram is not available on this device.');
          else showAlert('Copied', 'Message copied. Paste in Instagram.');
          break;
        }
        case 'Twitter': {
          const urls = [
            `twitter://post?message=${encodedMessage}`,
            `twitter://tweet?text=${encodedMessage}`,
            `https://twitter.com/intent/tweet?text=${encodedMessage}`,
          ];
          const opened = await tryOpenUrls(urls);
          if (!opened) showAlert('Unavailable', 'Twitter/X is not available.');
          break;
        }
        case 'Email': {
          const subject = encodeURIComponent('Join CQ Wealth');
          const mailtoUrl = `mailto:?subject=${subject}&body=${encodedMessage}`;
          const opened = await tryOpenUrls([mailtoUrl]);
          if (!opened) showAlert('Unavailable', 'No email app found.');
          break;
        }
        case 'SMS': {
          const smsBodyParam = Platform.OS === 'ios' ? '&body=' : '?body=';
          const smsUrl = `sms:${smsBodyParam}${encodedMessage}`;
          const opened = await tryOpenUrls([smsUrl]);
          if (!opened) showAlert('Unavailable', 'SMS is not available on this device.');
          break;
        }
        case 'Copy Link': {
          Clipboard.setString(shareMessage);
          showAlert('Copied!', 'Share message copied to clipboard');
          break;
        }
        default: {
          // Fallback to native share sheet
          await shareReferral();
        }
      }
    } catch (error) {
      showAlert('Error', 'Failed to open the selected app');
    }
  };

  return (
    <SafeAreaView style={styles.container} edges={['top', 'left', 'right']}>
      <View style={styles.mainContainer}>
        <ScrollView style={styles.scrollView} showsVerticalScrollIndicator={false}>
          
          {/* Header */}
          <View style={styles.header}>
            <TouchableOpacity 
              style={styles.backButton}
              onPress={() => navigation.goBack()}
            >
              <AntDesign name="arrowleft" size={24} color="#FFFFFF" />
            </TouchableOpacity>
            <Text style={styles.headerTitle}>Share Referral</Text>
            <View style={styles.placeholder} />
          </View>

          {/* Referral Code Card */}
          <View style={styles.referralCard}>
            <Text style={styles.cardTitle}>Your Referral Code</Text>
            <Text style={styles.referralCode}>{referralCode}</Text>
            <Text style={styles.referralUrl}>{referralUrl}</Text>
            
            <View style={styles.copyButtons}>
              <TouchableOpacity style={styles.copyButton} onPress={copyToClipboard}>
                {copied ? (
                  <View style={styles.copiedIconContainer}>
                    <AntDesign name="checkcircle" size={18} color="#4CAF50" />
                  </View>
                ) : (
                  <AntDesign name="copy1" size={18} color="#FFD700" />
                )}
                <Text style={styles.copyButtonText}>{copied ? 'Copied!' : 'Copy Link'}</Text>
              </TouchableOpacity>
              
              <TouchableOpacity 
                style={styles.shareButton}
                onPress={shareReferral}
              >
                <AntDesign name="sharealt" size={20} color="#FFFFFF" />
                <Text style={styles.copyButtonText}>Share</Text>
              </TouchableOpacity>
            </View>
          </View>

          {/* Share Options */}
          <View style={styles.shareSection}>
            <Text style={styles.sectionTitle}>Share via</Text>
            
            <View style={styles.shareGrid}>
              {sharePlatforms.map((platform, index) => (
                <TouchableOpacity
                  key={index}
                  style={styles.shareOption}
                  onPress={() => shareViaPlatform(platform.name)}
                >
                  <View style={[styles.platformIcon, { backgroundColor: platform.color }]}>
                    <AntDesign name={platform.icon as any} size={24} color="#FFFFFF" />
                  </View>
                  <Text style={styles.platformName}>{platform.name}</Text>
                </TouchableOpacity>
              ))}
            </View>
          </View>

          {/* Share Message Preview */}
          <View style={styles.messageSection}>
            <Text style={styles.sectionTitle}>Share Message</Text>
            <View style={styles.messageCard}>
              <Text style={styles.messageText}>{shareMessage}</Text>
            </View>
          </View>

          {/* Referral Stats */}
          <View style={styles.statsSection}>
            <Text style={styles.sectionTitle}>Your Referral Stats</Text>
            <Text style={styles.statsDescription}>
              Track your referral performance and earnings from all commission levels
            </Text>
            
            {loading ? (
              <View style={styles.loadingContainer}>
                <ActivityIndicator size="large" color="#FFD700" />
                <Text style={styles.loadingText}>Loading stats...</Text>
              </View>
            ) : (
              <View style={styles.statsGrid}>
                <View style={styles.statCard}>
                  <Text style={styles.statNumber}>{stats.totalReferrals}</Text>
                  <Text style={styles.statLabel}>Total Referrals</Text>
                </View>
                
                <View style={styles.statCard}>
                  <Text style={styles.statNumber}>{stats.totalEarned}</Text>
                  <Text style={styles.statLabel}>Total Earned</Text>
                  <Text style={styles.statSubLabel}>All Level Commissions</Text>
                </View>
                
                <View style={styles.statCard}>
                  <Text style={styles.statNumber}>{stats.activeMembers}</Text>
                  <Text style={styles.statLabel}>Active Members</Text>
                </View>
                
                <View style={styles.statCard}>
                  <Text style={styles.statNumber}>{stats.thisMonthReferrals}</Text>
                  <Text style={styles.statLabel}>This Month</Text>
                </View>
              </View>
            )}
          </View>

          {/* Tips Section */}
          <View style={styles.tipsSection}>
            <Text style={styles.sectionTitle}>Sharing Tips</Text>
            
            <View style={styles.tipItem}>
              <AntDesign name="bulb1" size={20} color="#FFD700" />
              <Text style={styles.tipText}>Share on social media platforms for maximum reach</Text>
            </View>
            
            <View style={styles.tipItem}>
              <AntDesign name="bulb1" size={20} color="#FFD700" />
              <Text style={styles.tipText}>Personalize your message to increase conversion</Text>
            </View>
            
            <View style={styles.tipItem}>
              <AntDesign name="bulb1" size={20} color="#FFD700" />
              <Text style={styles.tipText}>Follow up with potential referrals</Text>
            </View>
          </View>

        </ScrollView>
      </View>

      {/* Share Referral Loading Overlay */}
      <FullscreenLoader
        visible={loading}
        title="Loading Referral Stats..."
        message="Fetching your referral performance data. Please wait..."
      />
    </SafeAreaView>
  );
}

const styles = StyleSheet.create({
  container: {
    flex: 1,
    backgroundColor: '#000000',
  },
  mainContainer: {
    flex: 1,
  },
  scrollView: {
    flex: 1,
  },
  header: {
    flexDirection: 'row',
    alignItems: 'center',
    justifyContent: 'space-between',
    padding: 20,
    paddingBottom: 10,
  },
  backButton: {
    width: 40,
    height: 40,
    alignItems: 'center',
    justifyContent: 'center',
  },
  headerTitle: {
    fontSize: 20,
    fontWeight: 'bold',
    color: '#FFFFFF',
  },
  placeholder: {
    width: 40,
  },
  referralCard: {
    backgroundColor: '#FFD700',
    margin: 20,
    padding: 20,
    borderRadius: 12,
    alignItems: 'center',
  },
  cardTitle: {
    fontSize: 16,
    fontWeight: 'bold',
    color: '#000000',
    marginBottom: 10,
  },
  referralCode: {
    fontSize: 28,
    fontWeight: 'bold',
    color: '#000000',
    marginBottom: 5,
  },
  referralUrl: {
    fontSize: 12,
    color: '#333333',
    marginBottom: 20,
    textAlign: 'center',
  },
  copyButtons: {
    flexDirection: 'row',
    gap: 10,
    width: '100%',
  },
  copyButton: {
    flex: 1,
    flexDirection: 'row',
    alignItems: 'center',
    justifyContent: 'center',
    backgroundColor: '#000000',
    paddingHorizontal: 15,
    paddingVertical: 12,
    borderRadius: 8,
  },
  copiedIconContainer: {
    width: 24,
    height: 24,
    alignItems: 'center',
    justifyContent: 'center',
    marginRight: 8,
  },
  shareButton: {
    flex: 1,
    flexDirection: 'row',
    alignItems: 'center',
    justifyContent: 'center',
    backgroundColor: '#2196F3',
    paddingHorizontal: 15,
    paddingVertical: 12,
    borderRadius: 8,
  },
  copiedButton: {
    backgroundColor: '#4CAF50',
  },
  copyButtonText: {
    color: '#FFFFFF',
    fontSize: 14,
    fontWeight: '600',
    marginLeft: 8,
  },
  shareSection: {
    paddingHorizontal: 20,
    marginBottom: 20,
  },
  sectionTitle: {
    fontSize: 18,
    fontWeight: 'bold',
    color: '#FFFFFF',
    marginBottom: 15,
  },
  shareGrid: {
    flexDirection: 'row',
    flexWrap: 'wrap',
    justifyContent: 'space-between',
  },
  shareOption: {
    width: '30%',
    alignItems: 'center',
    marginBottom: 20,
  },
  platformIcon: {
    width: 50,
    height: 50,
    borderRadius: 25,
    alignItems: 'center',
    justifyContent: 'center',
    marginBottom: 8,
  },
  platformName: {
    color: '#FFFFFF',
    fontSize: 12,
    textAlign: 'center',
  },
  messageSection: {
    paddingHorizontal: 20,
    marginBottom: 20,
  },
  messageCard: {
    backgroundColor: '#1A1A1A',
    padding: 15,
    borderRadius: 8,
  },
  messageText: {
    color: '#CCCCCC',
    fontSize: 14,
    lineHeight: 20,
  },
  statsSection: {
    paddingHorizontal: 20,
    marginBottom: 20,
  },
  statsDescription: {
    fontSize: 13,
    color: '#999999',
    marginBottom: 15,
    lineHeight: 18,
  },
  loadingContainer: {
    alignItems: 'center',
    justifyContent: 'center',
    padding: 30,
  },
  loadingText: {
    color: '#CCCCCC',
    fontSize: 14,
    marginTop: 10,
  },
  statsGrid: {
    flexDirection: 'row',
    flexWrap: 'wrap',
    justifyContent: 'space-between',
  },
  statCard: {
    width: '48%',
    backgroundColor: '#1A1A1A',
    padding: 15,
    borderRadius: 8,
    alignItems: 'center',
    marginBottom: 10,
  },
  statNumber: {
    fontSize: 18,
    fontWeight: 'bold',
    color: '#FFD700',
    marginBottom: 5,
  },
  statLabel: {
    fontSize: 12,
    color: '#CCCCCC',
    textAlign: 'center',
  },
  statSubLabel: {
    fontSize: 10,
    color: '#999999',
    textAlign: 'center',
    marginTop: 3,
    fontStyle: 'italic',
  },
  tipsSection: {
    paddingHorizontal: 20,
    marginBottom: 20,
  },
  tipItem: {
    flexDirection: 'row',
    alignItems: 'center',
    backgroundColor: '#1A1A1A',
    padding: 15,
    borderRadius: 8,
    marginBottom: 10,
  },
  tipText: {
    color: '#FFFFFF',
    fontSize: 14,
    marginLeft: 10,
    flex: 1,
  },
});

