import { cleanup, fireEvent, render, screen } from '@testing-library/react';
import { afterEach, beforeEach, expect, it, vi } from 'vitest';

import App from './App.jsx';

let savedExpenses;
let salesStatus;
let posts;

beforeEach(() => {
  savedExpenses = [];
  salesStatus = 201;
  posts = [];
  vi.stubGlobal('fetch', async (url, options) => {
    if (options?.method === 'POST') {
      posts.push({ url, body: JSON.parse(options.body) });
      const status = url.endsWith('/daily-sales') ? salesStatus : 201;
      return { ok: status < 400, status, json: async () => ({}) };
    }
    const body = url.endsWith('/expenses') ? savedExpenses : { sales: 10, expenses: 0, profit: 10, daysWithoutSales: 0, salesLines: [], expenseLines: [], categoryTotals: [] };
    return { ok: true, status: 200, json: async () => body };
  });
  render(<App />);
});

afterEach(() => {
  cleanup();
  vi.unstubAllGlobals();
});

function press(name) {
  fireEvent.click(screen.getByRole('button', { name }));
}

function type(label, value) {
  fireEvent.change(screen.getByLabelText(label), { target: { value } });
}

it('adds up and saves daily sales', async () => {
  press('Add sales');
  type('Cash', '400');
  type('Card', '850.25');
  expect(screen.getByText('$1,250.25')).toBeTruthy();
  press('Save sales');

  expect(await screen.findByText('Sales saved.')).toBeTruthy();
  expect(posts[0].body).toMatchObject({ cashSales: 400, cardSales: 850.25, deliverySales: 0 });
});

it('explains when sales for the day already exist', async () => {
  salesStatus = 409;
  press('Add sales');
  type('Cash', '400');
  press('Save sales');

  expect(await screen.findByText('Sales for this day were already added.')).toBeTruthy();
});

it('does not send amounts that are not money', () => {
  press('Add sales');
  type('Cash', 'abc');
  press('Save sales');

  expect(screen.getByRole('alert').textContent).toContain('Enter amounts as numbers');
  expect(posts).toEqual([]);
});

it('splits rent across the month unless told otherwise', async () => {
  press('Add expense');
  type('Amount', '3000');
  type('What was it for?', 'RENT');
  press('Save expense');

  await screen.findByText('Expense saved.');
  expect(posts[0].body).toMatchObject({ amount: 3000, category: 'RENT', spreadOverMonth: true });
});

it('can split monthly groceries too', async () => {
  press('Add expense');
  type('Amount', '620');
  fireEvent.click(screen.getByLabelText(/Split evenly/));
  press('Save expense');

  await screen.findByText('Expense saved.');
  expect(posts[0].body).toMatchObject({ category: 'FOOD', spreadOverMonth: true });
});

it('warns before adding the same expense twice', async () => {
  press('Add expense');
  savedExpenses = [{ id: 1, date: screen.getByLabelText('Date').value, amount: 95.5, category: 'FOOD', item: null }];
  type('Amount', '95.50');
  press('Save expense');

  expect(await screen.findByText(/You already added \$95\.50/)).toBeTruthy();
  expect(posts).toEqual([]);
  press('Add it again');
  await screen.findByText('Expense saved.');
  expect(posts).toHaveLength(1);
});

it('saves which utility was paid', async () => {
  press('Add expense');
  type('Amount', '95.50');
  type('What was it for?', 'UTILITIES');
  type('Which one?', 'Electricity');
  press('Save expense');

  await screen.findByText('Expense saved.');
  expect(posts[0].body).toMatchObject({ category: 'UTILITIES', item: 'Electricity', spreadOverMonth: true });
});

it('lets people type their own utility', async () => {
  press('Add expense');
  type('Amount', '60');
  type('What was it for?', 'UTILITIES');
  type('Which one?', 'custom');
  type('Name', 'Propane tank');
  press('Save expense');

  await screen.findByText('Expense saved.');
  expect(posts[0].body).toMatchObject({ category: 'UTILITIES', item: 'Propane tank' });
});

it('saves groceries as one total unless told otherwise', async () => {
  press('Add expense');
  type('Amount', '620');
  press('Save expense');

  await screen.findByText('Expense saved.');
  expect(posts[0].body).toMatchObject({ category: 'FOOD', item: null });
});
