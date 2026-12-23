import { expect, it } from 'vitest';

import { toDateText } from './format.js';
import { getRange, periodTitle, shift } from './periods.js';

const now = new Date(2026, 11, 22, 23, 30);

function show(period, date) {
  const { start, end, isCurrent } = getRange(period, date, now);
  return [toDateText(start), toDateText(end), isCurrent];
}

it('stops the current period today', () => {
  expect(show('DAY', now)).toEqual(['2026-12-22', '2026-12-22', true]);
  expect(show('WEEK', now)).toEqual(['2026-12-21', '2026-12-22', true]);
  expect(show('MONTH', now)).toEqual(['2026-12-01', '2026-12-22', true]);
  expect(show('YEAR', now)).toEqual(['2026-01-01', '2026-12-22', true]);
});

it('shows earlier periods in full', () => {
  expect(show('WEEK', shift('WEEK', now, -1, now))).toEqual(['2026-12-14', '2026-12-20', false]);
  expect(show('MONTH', shift('MONTH', now, -1, now))).toEqual(['2026-11-01', '2026-11-30', false]);
  expect(show('YEAR', shift('YEAR', now, -1, now))).toEqual(['2025-01-01', '2025-12-31', false]);
});

it('handles leap years, year ends and Sundays', () => {
  expect(show('MONTH', new Date(2024, 1, 10))).toEqual(['2024-02-01', '2024-02-29', false]);
  expect(show('MONTH', shift('MONTH', new Date(2026, 0, 31), -1, now))).toEqual(['2025-12-01', '2025-12-31', false]);
  expect(show('WEEK', new Date(2026, 11, 20))).toEqual(['2026-12-14', '2026-12-20', false]);
});

it('returns to today when moving back to the current period', () => {
  const november = shift('MONTH', now, -1, now);
  expect(shift('MONTH', november, 1, now)).toBe(now);
});

it('names each period', () => {
  expect(periodTitle('MONTH', getRange('MONTH', now, now))).toBe('December 2026');
  expect(periodTitle('YEAR', getRange('YEAR', now, now))).toBe('2026');
  expect(periodTitle('DAY', getRange('DAY', now, now))).toBe('Tue, Dec 22, 2026');
});
