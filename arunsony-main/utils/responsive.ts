export interface ResponsiveMetrics {
  maxWidth: number | '100%';
  paddingHorizontal: number;
}

const BREAKPOINTS = {
  desktopXl: 1440,
  desktop: 1200,
  laptop: 992,
  tablet: 768,
  largeMobile: 600,
};

export function getResponsiveMetrics(windowWidth: number): ResponsiveMetrics {
  if (windowWidth >= BREAKPOINTS.desktopXl) {
    return { maxWidth: 1280, paddingHorizontal: 72 };
  }

  if (windowWidth >= BREAKPOINTS.desktop) {
    return { maxWidth: 1100, paddingHorizontal: 56 };
  }

  if (windowWidth >= BREAKPOINTS.laptop) {
    return { maxWidth: 960, paddingHorizontal: 40 };
  }

  if (windowWidth >= BREAKPOINTS.tablet) {
    return { maxWidth: 720, paddingHorizontal: 32 };
  }

  if (windowWidth >= BREAKPOINTS.largeMobile) {
    return { maxWidth: 600, paddingHorizontal: 24 };
  }

  return { maxWidth: '100%', paddingHorizontal: 16 };
}

export function getContentMaxWidth(windowWidth: number): number {
  const metrics = getResponsiveMetrics(windowWidth);

  if (metrics.maxWidth === '100%') {
    return windowWidth;
  }

  return metrics.maxWidth;
}


