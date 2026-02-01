import { Alert, AlertButton, Platform } from 'react-native';

type DialogButton = AlertButton & {
  /**
   * Optional flag to force this button to run when the user cancels
   * a confirm dialog on web (window.confirm returns false).
   */
  isCancel?: boolean;
};

type AlertOptions = {
  confirm?: boolean;
  cancelable?: boolean;
};

function runButtonAction(button?: DialogButton) {
  try {
    button?.onPress?.();
  } catch (error) {
    console.error('[alert] button handler error:', error);
  }
}

/**
 * Presents a platform-aware alert dialog. On native platforms we defer to
 * `Alert.alert`. On web we fall back to `window.alert`/`window.confirm`
 * so that the experience matches the APK behaviour.
 */
export function showAlert(
  title: string,
  message?: string,
  buttons?: DialogButton[],
  options?: AlertOptions
) {
  const confirm = options?.confirm;
  const cancelable = options?.cancelable ?? true;

  if (Platform.OS !== 'web') {
    Alert.alert(title, message, buttons, { cancelable });
    return;
  }

  if (typeof window === 'undefined') {
    // During SSR or non-browser environments just log for safety.
    console.warn('[alert] window is undefined, skipping dialog:', title, message);
    runButtonAction(buttons?.[0]);
    return;
  }

  const composedMessage = title ? `${title}\n\n${message ?? ''}` : message ?? '';

  if (confirm || (buttons && buttons.length > 1)) {
    // Mimic a confirm dialog where the first non-cancel button is treated as "OK".
    const cancelButton =
      buttons?.find((btn) => btn.isCancel || btn.style === 'cancel' || /cancel/i.test(btn.text ?? '')) ??
      buttons?.[1];
    const okButton =
      buttons?.find((btn) => !btn.isCancel && btn.style !== 'cancel') ?? buttons?.[0];

    const confirmed = window.confirm(composedMessage);
    if (confirmed) {
      runButtonAction(okButton);
    } else {
      runButtonAction(cancelButton);
    }
    return;
  }

  window.alert(composedMessage);
  runButtonAction(buttons?.[0]);
}

/**
 * Convenience helper for confirm dialogs, ensuring consistent behaviour.
 */
export function showConfirm(
  title: string,
  message: string,
  onConfirm: () => void,
  onCancel?: () => void
) {
  showAlert(
    title,
    message,
    [
      { text: 'Cancel', style: 'cancel', isCancel: true, onPress: onCancel },
      { text: 'OK', onPress: onConfirm },
    ],
    { confirm: true }
  );
}

