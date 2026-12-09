import { RESOURCES, filterResources } from './data.js';
import { t, SUPPORTED_LANGUAGES } from './i18n.js';
import { speakText, stopSpeaking, startVoiceRecognition } from './speech.js';

const STORAGE_KEYS = {
  lang: 'saksham_lang',
  contrast: 'saksham_contrast',
  simple: 'saksham_simple',
  fontScale: 'saksham_font_scale',
  saved: 'saksham_saved_ids',
};

const state = {
  lang: 'en',
  category: 'all',
  need: 'all',
  query: '',
  highContrast: false,
  simpleMode: false,
  fontScale: 1,
  savedIds: [],
  isReadingPage: false,
  activeRecognition: null,
};

const CATEGORY_LABEL_KEY = {
  employment: 'catEmployment',
  education: 'catEducation',
  skills: 'catSkills',
  schemes: 'catSchemes',
  support: 'catSupport',
};

const NEED_LABEL_KEY = {
  visual: 'needVisual',
  hearing: 'needHearing',
  mobility: 'needMobility',
  cognitive: 'needCognitive',
};

function loadPreferences() {
  try {
    const lang = localStorage.getItem(STORAGE_KEYS.lang);
    if (lang && SUPPORTED_LANGUAGES.includes(lang)) state.lang = lang;

    state.highContrast = localStorage.getItem(STORAGE_KEYS.contrast) === 'true';
    state.simpleMode = localStorage.getItem(STORAGE_KEYS.simple) === 'true';

    const scale = parseFloat(localStorage.getItem(STORAGE_KEYS.fontScale));
    if (!Number.isNaN(scale) && scale >= 0.85 && scale <= 1.5) {
      state.fontScale = scale;
    }

    const saved = JSON.parse(localStorage.getItem(STORAGE_KEYS.saved) || '[]');
    if (Array.isArray(saved)) state.savedIds = saved;
  } catch {
    // Ignore storage errors in restricted environments
  }
}

function savePreference(key, value) {
  try {
    localStorage.setItem(key, typeof value === 'string' ? value : JSON.stringify(value));
  } catch {
    // Ignore storage errors
  }
}

function announce(message) {
  const announcer = document.getElementById('sr-announcer');
  if (announcer) {
    announcer.textContent = '';
    setTimeout(() => {
      announcer.textContent = message;
    }, 50);
  }
}

function applyThemeAndFont() {
  const root = document.documentElement;
  root.lang = state.lang;
  root.style.setProperty('--font-scale', String(state.fontScale));

  if (state.highContrast) {
    root.setAttribute('data-contrast', 'high');
  } else {
    root.removeAttribute('data-contrast');
  }

  if (state.simpleMode) {
    root.setAttribute('data-simple', 'true');
  } else {
    root.removeAttribute('data-simple');
  }

  document.getElementById('btn-contrast')?.setAttribute('aria-pressed', String(state.highContrast));
  document.getElementById('btn-simple')?.setAttribute('aria-pressed', String(state.simpleMode));

  const langSelect = document.getElementById('lang-select');
  if (langSelect) langSelect.value = state.lang;
}

function applyTranslations() {
  document.querySelectorAll('[data-i18n]').forEach((el) => {
    const key = el.getAttribute('data-i18n');
    el.textContent = t(state.lang, key);
  });

  document.querySelectorAll('[data-i18n-placeholder]').forEach((el) => {
    const key = el.getAttribute('data-i18n-placeholder');
    el.setAttribute('placeholder', t(state.lang, key));
  });

  const readBtnLabel = document.querySelector('#btn-read-page [data-i18n]');
  if (readBtnLabel) {
    readBtnLabel.textContent = t(state.lang, state.isReadingPage ? 'stopReading' : 'readAloud');
  }
}

function updateSavedCount() {
  const badge = document.getElementById('saved-count');
  if (badge) badge.textContent = String(state.savedIds.length);
}

function toggleSaved(id) {
  const idx = state.savedIds.indexOf(id);
  if (idx >= 0) {
    state.savedIds.splice(idx, 1);
  } else {
    state.savedIds.push(id);
  }
  savePreference(STORAGE_KEYS.saved, state.savedIds);
  updateSavedCount();
  renderResources();
}

function createCardElement(item) {
  const card = document.createElement('article');
  card.className = 'resource-card';
  card.setAttribute('aria-labelledby', `title-${item.id}`);

  const isSaved = state.savedIds.includes(item.id);
  const catLabel = t(state.lang, CATEGORY_LABEL_KEY[item.category] || 'catAll');

  const header = document.createElement('div');
  header.className = 'card-header';

  const titleWrap = document.createElement('div');
  const title = document.createElement('h3');
  title.id = `title-${item.id}`;
  title.className = 'card-title';
  title.textContent = item.title;

  const org = document.createElement('p');
  org.className = 'card-org';
  org.textContent = item.organisation;

  titleWrap.append(title, org);

  const catTag = document.createElement('span');
  catTag.className = 'card-category-tag';
  catTag.textContent = catLabel;

  header.append(titleWrap, catTag);

  const summary = document.createElement('p');
  summary.className = 'card-summary';
  summary.textContent = item.summary;

  const meta = document.createElement('div');
  meta.className = 'card-meta';

  const eligPill = document.createElement('span');
  eligPill.className = 'meta-pill';
  eligPill.textContent = `${t(state.lang, 'eligibilityPrefix')} ${item.eligibility}`;

  const locPill = document.createElement('span');
  locPill.className = 'meta-pill';
  locPill.textContent = `${t(state.lang, 'locationPrefix')} ${item.location}`;

  meta.append(eligPill, locPill);

  item.needs.forEach((need) => {
    const needPill = document.createElement('span');
    needPill.className = 'meta-pill';
    needPill.textContent = t(state.lang, NEED_LABEL_KEY[need] || need);
    meta.append(needPill);
  });

  const actions = document.createElement('div');
  actions.className = 'card-actions';

  const listenBtn = document.createElement('button');
  listenBtn.type = 'button';
  listenBtn.className = 'btn-action btn-secondary';
  listenBtn.innerHTML = `<span aria-hidden="true">🔊</span> <span>${t(state.lang, 'listenCard')}</span>`;
  listenBtn.setAttribute('aria-label', `${t(state.lang, 'listenCard')}: ${item.title}`);
  listenBtn.addEventListener('click', () => {
    const spokenText = `${item.title}. ${item.organisation}. ${item.summary}. ${t(state.lang, 'eligibilityPrefix')} ${item.eligibility}`;
    speakText(spokenText, state.lang);
  });

  const saveBtn = document.createElement('button');
  saveBtn.type = 'button';
  saveBtn.className = 'btn-action btn-secondary';
  saveBtn.setAttribute('aria-pressed', String(isSaved));
  saveBtn.innerHTML = `<span aria-hidden="true">${isSaved ? '★' : '☆'}</span> <span>${t(state.lang, isSaved ? 'savedCard' : 'saveCard')}</span>`;
  saveBtn.addEventListener('click', () => toggleSaved(item.id));

  actions.append(listenBtn, saveBtn);

  if (item.phone) {
    const callLink = document.createElement('a');
    callLink.href = `tel:${item.phone}`;
    callLink.className = 'btn-action btn-primary';
    callLink.innerHTML = `<span aria-hidden="true">📞</span> <span>${t(state.lang, 'callHelpline')}</span>`;
    actions.append(callLink);
  }

  if (item.url) {
    const openLink = document.createElement('a');
    openLink.href = item.url;
    openLink.target = '_blank';
    openLink.rel = 'noopener noreferrer';
    openLink.className = 'btn-action btn-primary';
    openLink.textContent = t(state.lang, 'openResource');
    actions.append(openLink);
  }

  card.append(header, summary, meta, actions);
  return card;
}

function renderResources() {
  const listEl = document.getElementById('resources-list');
  const countEl = document.getElementById('results-count');
  if (!listEl || !countEl) return;

  const filtered = filterResources(RESOURCES, {
    category: state.category,
    need: state.need,
    query: state.query,
    savedIds: state.savedIds,
  });

  countEl.textContent = t(state.lang, 'showingCount', { count: filtered.length });
  listEl.innerHTML = '';

  if (filtered.length === 0) {
    const empty = document.createElement('div');
    empty.className = 'empty-state';
    empty.textContent = t(state.lang, 'emptyResults');
    listEl.append(empty);
    return;
  }

  const fragment = document.createDocumentFragment();
  filtered.forEach((item) => fragment.append(createCardElement(item)));
  listEl.append(fragment);
}

function setupEventListeners() {
  document.getElementById('lang-select')?.addEventListener('change', (e) => {
    state.lang = e.target.value;
    savePreference(STORAGE_KEYS.lang, state.lang);
    applyThemeAndFont();
    applyTranslations();
    renderResources();
  });

  document.getElementById('btn-contrast')?.addEventListener('click', () => {
    state.highContrast = !state.highContrast;
    savePreference(STORAGE_KEYS.contrast, String(state.highContrast));
    applyThemeAndFont();
  });

  document.getElementById('btn-simple')?.addEventListener('click', () => {
    state.simpleMode = !state.simpleMode;
    savePreference(STORAGE_KEYS.simple, String(state.simpleMode));
    applyThemeAndFont();
  });

  document.getElementById('btn-font-inc')?.addEventListener('click', () => {
    state.fontScale = Math.min(1.5, Number((state.fontScale + 0.1).toFixed(2)));
    savePreference(STORAGE_KEYS.fontScale, String(state.fontScale));
    applyThemeAndFont();
  });

  document.getElementById('btn-font-dec')?.addEventListener('click', () => {
    state.fontScale = Math.max(0.85, Number((state.fontScale - 0.1).toFixed(2)));
    savePreference(STORAGE_KEYS.fontScale, String(state.fontScale));
    applyThemeAndFont();
  });

  document.getElementById('btn-font-reset')?.addEventListener('click', () => {
    state.fontScale = 1;
    savePreference(STORAGE_KEYS.fontScale, '1');
    applyThemeAndFont();
  });

  const readPageBtn = document.getElementById('btn-read-page');
  readPageBtn?.addEventListener('click', () => {
    if (state.isReadingPage) {
      stopSpeaking();
      state.isReadingPage = false;
      readPageBtn.setAttribute('aria-pressed', 'false');
      applyTranslations();
      return;
    }

    const filtered = filterResources(RESOURCES, {
      category: state.category,
      need: state.need,
      query: state.query,
      savedIds: state.savedIds,
    });

    const summaryText = [
      t(state.lang, 'appTitle'),
      t(state.lang, 'showingCount', { count: filtered.length }),
      ...filtered.slice(0, 5).map((r) => `${r.title}. ${r.summary}`),
    ].join('. ');

    state.isReadingPage = true;
    readPageBtn.setAttribute('aria-pressed', 'true');
    applyTranslations();

    speakText(summaryText, state.lang, () => {
      state.isReadingPage = false;
      readPageBtn.setAttribute('aria-pressed', 'false');
      applyTranslations();
    });
  });

  document.getElementById('search-form')?.addEventListener('submit', (e) => {
    e.preventDefault();
  });

  document.getElementById('search-input')?.addEventListener('input', (e) => {
    state.query = e.target.value;
    renderResources();
  });

  const voiceBtn = document.getElementById('btn-voice-search');
  const voiceStatus = document.getElementById('voice-status');
  voiceBtn?.addEventListener('click', () => {
    if (state.activeRecognition) {
      state.activeRecognition.stop();
      return;
    }

    if (voiceStatus) voiceStatus.textContent = t(state.lang, 'listening');
    voiceBtn.classList.add('listening');

    const rec = startVoiceRecognition({
      lang: state.lang,
      onResult: (transcript) => {
        const input = document.getElementById('search-input');
        if (input) input.value = transcript;
        state.query = transcript;
        renderResources();
        announce(transcript);
      },
      onError: () => {
        if (voiceStatus) voiceStatus.textContent = t(state.lang, 'voiceError');
      },
      onEnd: () => {
        state.activeRecognition = null;
        voiceBtn.classList.remove('listening');
        if (voiceStatus && voiceStatus.textContent === t(state.lang, 'listening')) {
          voiceStatus.textContent = '';
        }
      },
    });

    if (!rec) {
      voiceBtn.classList.remove('listening');
      if (voiceStatus) voiceStatus.textContent = t(state.lang, 'voiceUnsupported');
    } else {
      state.activeRecognition = rec;
    }
  });

  document.querySelectorAll('.cat-btn').forEach((btn) => {
    btn.addEventListener('click', () => {
      document.querySelectorAll('.cat-btn').forEach((b) => {
        b.classList.remove('active');
        b.setAttribute('aria-selected', 'false');
      });
      btn.classList.add('active');
      btn.setAttribute('aria-selected', 'true');
      state.category = btn.getAttribute('data-category') || 'all';
      renderResources();
    });
  });

  document.getElementById('support-filter')?.addEventListener('change', (e) => {
    state.need = e.target.value;
    renderResources();
  });

  const offlineBanner = document.getElementById('offline-banner');
  const syncOnlineStatus = () => {
    if (offlineBanner) {
      offlineBanner.hidden = navigator.onLine;
    }
  };
  window.addEventListener('online', syncOnlineStatus);
  window.addEventListener('offline', syncOnlineStatus);
  syncOnlineStatus();
}

function registerServiceWorker() {
  if ('serviceWorker' in navigator) {
    navigator.serviceWorker.register('./sw.js').catch(() => {
      // Service worker registration is optional in non-HTTPS local previews
    });
  }
}

document.addEventListener('DOMContentLoaded', () => {
  loadPreferences();
  applyThemeAndFont();
  applyTranslations();
  updateSavedCount();
  setupEventListeners();
  renderResources();
  registerServiceWorker();
});
