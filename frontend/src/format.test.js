import { describe, expect, it } from 'vitest';

import { formatMoney, parseMoney, profitMessage, toDateText } from './format.js';

describe('formatMoney', () => {
  it('shows dollars and cents', () => {
    expect(formatMoney(1185)).toBe('$1,185.00');
    expect(formatMoney(-150.5)).toBe('-$150.50');
  });
});

describe('toDateText', () => {
  it('uses the local date, even late at night', () => {
    expect(toDateText(new Date(2026, 0, 5, 23, 30))).toBe('2026-01-05');
  });
});

describe('profitMessage', () => {
  it('says when the restaurant made money', () => {
    expect(profitMessage(1185)).toBe('You made money.');
  });

  it('says when the restaurant lost money', () => {
    expect(profitMessage(-150)).toBe('You lost money.');
  });

  it('says when the restaurant broke even', () => {
    expect(profitMessage(0)).toBe('You broke even.');
  });
});

describe('parseMoney', () => {
  it('accepts ordinary ways of typing money', () => {
    expect(parseMoney('$1,250.50')).toBe(1250.5);
    expect(parseMoney(' 850 ')).toBe(850);
  });

  it('rejects anything else', () => {
    expect(['', 'abc', '-20', '1.999', '1.2.3'].map(parseMoney)).toEqual([null, null, null, null, null]);
  });
});
