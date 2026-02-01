// Web-specific event bus (simple implementation)

type Listener = (payload?: any) => void;

class SimpleEventBus {
  private listeners: Map<string, Set<Listener>> = new Map();

  addListener(eventName: string, listener: Listener) {
    if (!this.listeners.has(eventName)) {
      this.listeners.set(eventName, new Set());
    }
    const set = this.listeners.get(eventName)!;
    set.add(listener);
    return {
      remove: () => {
        set.delete(listener);
      },
    };
  }

  emit(eventName: string, payload?: any) {
    const set = this.listeners.get(eventName);
    if (!set) return;
    for (const fn of Array.from(set)) {
      try {
        fn(payload);
      } catch (e) {
        // ignore listener errors to avoid breaking the bus
      }
    }
  }
}

export const eventBus = new SimpleEventBus();


