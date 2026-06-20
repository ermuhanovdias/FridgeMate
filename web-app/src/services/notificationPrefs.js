const PREFIX = 'fm_notify_';

function key(name) {
  return `${PREFIX}${name}`;
}

export function getPlan(type) {
  try {
    const raw = localStorage.getItem(key(`${type}_plan`));
    return raw ? JSON.parse(raw) : null;
  } catch {
    return null;
  }
}

export function setPlan(type, dayKey, fireAt) {
  localStorage.setItem(key(`${type}_plan`), JSON.stringify({ dayKey, fireAt }));
}

export function getSentDay(type) {
  return localStorage.getItem(key(`${type}_sent`)) || '';
}

export function setSentDay(type, dayKey) {
  localStorage.setItem(key(`${type}_sent`), dayKey);
}

export function clearSchedule() {
  ['daily', 'random'].forEach((type) => {
    localStorage.removeItem(key(`${type}_plan`));
    localStorage.removeItem(key(`${type}_sent`));
  });
}
