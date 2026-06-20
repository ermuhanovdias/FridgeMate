import { useEffect, useState } from 'react';
import { useAuth } from '../context/AuthContext';
import { useLocale } from '../context/LocaleContext';
import { subscribeProfile } from '../services/profileService';
import {
  getNotificationPermission,
  isNotificationSupported,
} from '../services/notificationService';
import {
  startNotificationScheduler,
  stopNotificationScheduler,
} from '../services/notificationScheduler';

export function useNotificationScheduler() {
  const { userId } = useAuth();
  const { strings, languageCode } = useLocale();
  const [notificationsEnabled, setNotificationsEnabled] = useState(false);

  useEffect(() => {
    if (!userId) {
      setNotificationsEnabled(false);
      return undefined;
    }

    return subscribeProfile(userId, (profile) => {
      setNotificationsEnabled(!!profile?.notificationsEnabled);
    });
  }, [userId]);

  useEffect(() => {
    if (!userId || !notificationsEnabled) {
      stopNotificationScheduler();
      return undefined;
    }

    if (!isNotificationSupported() || getNotificationPermission() !== 'granted') {
      stopNotificationScheduler();
      return undefined;
    }

    startNotificationScheduler({ strings, languageCode });
    return () => stopNotificationScheduler();
  }, [userId, notificationsEnabled, strings, languageCode]);
}
