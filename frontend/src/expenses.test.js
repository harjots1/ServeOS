import { expect, it } from 'vitest';

import { isSameExpense } from './expenses.js';

const vegetables = { date: '2026-12-22', amount: 180, category: 'FOOD', item: 'Vegetables and fruit' };

it('matches when the date, amount, category and item are the same', () => {
  expect(isSameExpense(vegetables, { ...vegetables, id: 1, note: 'Different note' })).toBe(true);
});

it('does not match when any one of them is different', () => {
  expect(isSameExpense(vegetables, { ...vegetables, date: '2026-12-23' })).toBe(false);
  expect(isSameExpense(vegetables, { ...vegetables, amount: 181 })).toBe(false);
  expect(isSameExpense(vegetables, { ...vegetables, category: 'OTHER' })).toBe(false);
  expect(isSameExpense(vegetables, { ...vegetables, item: 'Dairy' })).toBe(false);
});
