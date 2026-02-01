import { apiServiceAxios } from '../services/api-axios';

export interface ContactInfo {
  email: string;
  phone: string;
}

function extractEmail(text: string): string | null {
  const emailRegex = /[A-Z0-9._%+-]+@[A-Z0-9.-]+\.[A-Z]{2,}/i;
  const match = text.match(emailRegex);
  return match ? match[0] : null;
}

function extractPhone(text: string): string | null {
  // Split into candidates, look for 10-15 digits, avoid yyyy-mm-dd dates
  const candidates: string[] = [];

  // Prefer lines that mention phone/contact
  const lines = text.split(/\r?\n/);
  for (const line of lines) {
    const lower = line.toLowerCase();
    if (lower.includes('phone') || lower.includes('contact')) {
      const found = line.match(/\+?[\d\s\-()]{10,}/g) || [];
      candidates.push(...found);
    }
  }

  // Fallback: search whole text
  if (candidates.length === 0) {
    candidates.push(...(text.match(/\+?[\d\s\-()]{10,}/g) || []));
  }

  // Normalize and filter
  const normalized = candidates
    .map((c) => c.trim())
    .map((c) => c.replace(/\s+/g, ' '))
    .filter((c) => !/^\d{4}-\d{2}-\d{2}$/.test(c)) // exclude dates like 2025-10-15
    .map((c) => ({
      raw: c,
      digits: (c.match(/\d/g) || []).length,
    }))
    .filter((c) => c.digits >= 10 && c.digits <= 15);

  if (normalized.length === 0) return null;

  // Prefer those starting with '+' or '0' or '91'
  const preferred = normalized.find((c) => /^(\+|0|\(?\+?91)/.test(c.raw.replace(/\s+/g, '')));
  const chosen = preferred?.raw || normalized[0].raw;
  return chosen.replace(/\s+/g, ' ').trim();
}

export async function fetchContactInfo(): Promise<ContactInfo> {
  const defaults: ContactInfo = {
    email: 'support@cqwealth.com',
    phone: '+91 1800-123-4567',
  };

  try {
    const response = await apiServiceAxios.getAllActiveTerms();
    const termsContent: string = response?.data?.terms?.content || '';
    const privacyContent: string = response?.data?.privacy?.content || '';

    const combined = `${termsContent}\n\n${privacyContent}`;
    const email = extractEmail(combined) || defaults.email;
    const phone = extractPhone(combined) || defaults.phone;

    return { email, phone };
  } catch (e) {
    return defaults;
  }
}


