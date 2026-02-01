// Cross-platform event bus (native implementation uses DeviceEventEmitter)
import { DeviceEventEmitter } from 'react-native';

type Listener = (payload?: any) => void;

interface SubscriptionLike {
  remove: () => void;
}

export const eventBus = {
  addListener(eventName: string, listener: Listener): SubscriptionLike {
    const sub = DeviceEventEmitter.addListener(eventName, listener);
    return { remove: () => sub.remove() };
  },
  emit(eventName: string, payload?: any) {
    DeviceEventEmitter.emit(eventName, payload);
  },
};


