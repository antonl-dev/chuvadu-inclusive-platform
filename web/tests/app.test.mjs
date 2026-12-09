import test from 'node:test';
import assert from 'node:assert/strict';
import { RESOURCES, CATEGORIES, filterResources } from '../js/data.js';
import { TRANSLATIONS, SUPPORTED_LANGUAGES, t } from '../js/i18n.js';

test('all resources have valid schema and categories', () => {
  assert.ok(RESOURCES.length >= 10);
  for (const item of RESOURCES) {
    assert.ok(item.id);
    assert.ok(CATEGORIES.includes(item.category), `Invalid category: ${item.category}`);
    assert.ok(item.title);
    assert.ok(item.organisation);
    assert.ok(item.summary);
    assert.ok(Array.isArray(item.needs) && item.needs.length > 0);
  }
});

test('filterResources filters by category, need, query, and savedIds', () => {
  const schemes = filterResources(RESOURCES, { category: 'schemes' });
  assert.ok(schemes.length > 0);
  assert.ok(schemes.every((r) => r.category === 'schemes'));

  const visual = filterResources(RESOURCES, { need: 'visual' });
  assert.ok(visual.length > 0);
  assert.ok(visual.every((r) => r.needs.includes('visual')));

  const udid = filterResources(RESOURCES, { query: 'UDID' });
  assert.ok(udid.some((r) => r.id === 'sch-1'));

  const saved = filterResources(RESOURCES, { category: 'saved', savedIds: ['emp-1', 'sup-1'] });
  assert.equal(saved.length, 2);
});

test('all supported languages have complete translation keys', () => {
  const baseKeys = Object.keys(TRANSLATIONS.en);
  for (const lang of SUPPORTED_LANGUAGES) {
    const langKeys = Object.keys(TRANSLATIONS[lang]);
    for (const key of baseKeys) {
      assert.ok(langKeys.includes(key), `Missing key "${key}" in language "${lang}"`);
    }
  }
  assert.equal(t('en', 'showingCount', { count: 5 }), 'Showing 5 resources');
});
