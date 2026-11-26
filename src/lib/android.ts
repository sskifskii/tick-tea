interface AndroidBridge {
  loadState(): string | null;
  saveState(state: string): boolean;
  vibrate(): void;
}

declare global {
  interface Window {
    TickTeaAndroid?: AndroidBridge;
  }
}

export function androidBridge() {
  return typeof window === "undefined" ? undefined : window.TickTeaAndroid;
}
