import React from 'react';
import { Platform, StyleSheet, View, useWindowDimensions } from 'react-native';
import { getResponsiveMetrics } from '../utils/responsive';

interface WebOnlyScrollProps {
  children: React.ReactNode;
}

// Native/mobile default: simple View to avoid any UI change on mobile
export default function WebOnlyScroll({ children }: WebOnlyScrollProps) {
  const { width } = useWindowDimensions();

  if (Platform.OS === 'web') {
    const { maxWidth, paddingHorizontal } = getResponsiveMetrics(width);

    return (
      <View style={styles.webRoot}>
        <View
          style={[
            styles.webContainer,
            {
              maxWidth: maxWidth === '100%' ? '100%' : maxWidth,
              paddingHorizontal,
            },
          ]}
        >
          {children}
        </View>
      </View>
    );
  }

  return (
    <View style={styles.nativeContainer}>
      {children}
    </View>
  );
}

const styles = StyleSheet.create({
  nativeContainer: {
    flex: 1,
  },
  webRoot: {
    flex: 1,
    width: '100%',
    alignItems: 'center',
    backgroundColor: '#000000',
  },
  webContainer: {
    flex: 1,
    width: '100%',
    alignSelf: 'center',
    paddingVertical: 24,
  },
});



