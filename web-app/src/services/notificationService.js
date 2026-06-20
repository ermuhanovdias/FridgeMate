import { updateProfile } from './profileService';

const DAILY_WINDOW = { start: { hour: 10, minute: 0 }, end: { hour: 18, minute: 0 } };
const RANDOM_WINDOW = { start: { hour: 1, minute: 0 }, end: { hour: 23, minute: 0 } };

export function isNotificationSupported() {
  return typeof window !== 'undefined' && 'Notification' in window;
}

export function getNotificationPermission() {
  if (!isNotificationSupported()) return 'unsupported';
  return Notification.permission;
}

export async function requestNotificationPermission() {
  if (!isNotificationSupported()) return 'unsupported';
  if (Notification.permission === 'granted') return 'granted';
  if (Notification.permission === 'denied') return 'denied';
  return Notification.requestPermission();
}

export function truncateText(text, maxLen = 120) {
  if (!text || text.length <= maxLen) return text || '';
  return `${text.slice(0, maxLen - 1).trim()}…`;
}

export function showRecipeNotification({ title, body, recipeId }) {
  if (!isNotificationSupported() || Notification.permission !== 'granted') return;

  const url = `${window.location.origin}/app/recipe/${recipeId}`;
  const notification = new Notification(title, {
    body: truncateText(body),
    icon: "data:image/svg+xml,<svg xmlns='http://www.w3.org/2000/svg' viewBox='0 0 100 100'><text y='.9em' font-size='90'>🍳</text></svg>",
    tag: `fridgemate-${recipeId}-${Date.now()}`,
    data: { url, recipeId },
  });

  notification.onclick = () => {
    window.focus();
    window.location.assign(url);
    notification.close();
  };
}

export async function enableNotifications(userId) {
  const permission = await requestNotificationPermission();
  if (permission !== 'granted') {
    if (userId) await updateProfile(userId, { notificationsEnabled: false });
    return false;
  }
  if (userId) await updateProfile(userId, { notificationsEnabled: true });
  return true;
}

export async function disableNotifications(userId) {
  if (userId) await updateProfile(userId, { notificationsEnabled: false });
}

export { DAILY_WINDOW, RANDOM_WINDOW };
