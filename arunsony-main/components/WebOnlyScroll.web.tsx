import React from 'react';
import { ScrollView } from 'react-native';

interface WebOnlyScrollProps {
  children: React.ReactNode;
}

// Web implementation: wrap content in a vertical ScrollView
export default function WebOnlyScroll({ children }: WebOnlyScrollProps) {
  return (
    <ScrollView
      style={{ flex: 1 }}
      contentContainerStyle={{ minHeight: '100%', paddingBottom: 24 }}
      showsVerticalScrollIndicator={true}
    >
      {children}
    </ScrollView>
  );
}


