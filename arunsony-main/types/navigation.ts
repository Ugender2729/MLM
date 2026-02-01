import { StackScreenProps } from '@react-navigation/stack';

export type RootStackParamList = {
  // Auth Stack
  Splash: undefined;
  Welcome: undefined;
  Login: undefined;
  Join: undefined;
  ForgotPassword: undefined;
  ResetPassword: undefined;
  OtpVerification: {
    email: string;
    fullName: string;
  };
  NetworkTest: undefined;
  Terms: undefined;
  
  // Main App Stack
  TabNavigator: undefined;
  PaymentRequired: undefined;
  Home: undefined;
  Levels: undefined;
  ShareReferral: undefined;
  ViewEarnings: undefined;
  Withdraw: undefined;
  WithdrawalHistory: undefined;
  WithdrawalDetails: {
    withdrawalId: number;
    withdrawal: any;
  };
  ActivityDetails: undefined;
  CommissionDetails: undefined;
  ReferralProfile: undefined;
  ProductDetails: undefined;
  EarningsBreakdown: undefined;
  PaymentHistory: undefined;
  Support: undefined;
  Notifications: undefined;
  Training: undefined;
  Profile: undefined;
  Orders: undefined;
  ReferralRewards: undefined;
  Checkout: undefined;
  ReferralCodeGenerated: undefined;
};

export type RootStackScreenProps<T extends keyof RootStackParamList> = StackScreenProps<RootStackParamList, T>;
