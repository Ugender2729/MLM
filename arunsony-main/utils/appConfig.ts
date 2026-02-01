import { apiServiceAxios } from '../services/api-axios';

export interface AppConfig {
  apkDownloadUrl: string;
  shareMessageTemplate?: string;
}

const DEFAULTS: AppConfig = {
  apkDownloadUrl: 'https://cqwealth.up.railway.app/apks/CQ-Wealth-v1.0.0-production.apk',
  shareMessageTemplate: '🎉 Join CQ Wealth and start earning! 🎉\n\nUse my referral code: {referralCode}\n\n📥 Download APK: {apkUrl}\n\nAfter installing, use referral code: {referralCode}\n\n🚀 Start your wealth journey today!',
};

function parseTemplate(template: string, values: Record<string, string>): string {
  let result = template;
  for (const [key, value] of Object.entries(values)) {
    result = result.replace(new RegExp(`\\{${key}\\}`, 'g'), value);
  }
  return result;
}

export async function fetchAppConfig(): Promise<AppConfig> {
  try {
    const response = await apiServiceAxios.getAllActiveTerms();
    const termsContent: string = response?.data?.terms?.content || '';
    const privacyContent: string = response?.data?.privacy?.content || '';

    const combined = `${termsContent}\n\n${privacyContent}`;

    // Look for patterns that might indicate APK URL
    const urlPattern = /(https?:\/\/[^\s]+)/g;
    const urls = combined.match(urlPattern) || [];
    
    // Try to find an Expo or APK-related URL
    let apkUrl = DEFAULTS.apkDownloadUrl;
    const expoUrl = urls.find(url => url.includes('expo.dev') || url.includes('apk') || url.includes('download'));
    if (expoUrl) {
      apkUrl = expoUrl;
    }

    return {
      apkDownloadUrl: apkUrl,
      shareMessageTemplate: DEFAULTS.shareMessageTemplate,
    };
  } catch (e) {
    console.log('Error fetching app config, using defaults:', e);
    return DEFAULTS;
  }
}

export function buildShareMessage(template: string, referralCode: string, apkUrl: string): string {
  return parseTemplate(template, {
    referralCode,
    apkUrl,
    userName: 'you',
  });
}

