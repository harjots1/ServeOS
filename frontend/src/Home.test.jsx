import { cleanup, fireEvent, render, screen } from '@testing-library/react';
import { afterEach, expect, it, vi } from 'vitest';

import Home from './Home.jsx';

function reply(body, ok = true) {
  return Promise.resolve({ ok, status: ok ? 200 : 500, json: () => Promise.resolve(body) });
}

function summary(values) {
  return {
    from: '2026-12-22',
    to: '2026-12-22',
    sales: 0,
    expenses: 0,
    profit: 0,
    daysWithoutSales: 0,
    salesLines: [],
    expenseLines: [],
    categoryTotals: [],
    ...values,
  };
}

const rent = {
  id: 6,
  date: '2026-12-22',
  category: 'RENT',
  item: null,
  note: null,
  amount: 3100,
  spreadOverMonth: true,
  countedAmount: 100,
};

afterEach(() => {
  cleanup();
  vi.unstubAllGlobals();
});

it('shows profit, sales and expenses', async () => {
  vi.stubGlobal('fetch', vi.fn(() => reply(summary({ sales: 1460.5, expenses: 275.5, profit: 1185 }))));
  render(<Home />);

  expect(await screen.findByText('$1,185.00')).toBeTruthy();
  expect(screen.getByText('$1,460.50')).toBeTruthy();
  expect(screen.getByText('$275.50')).toBeTruthy();
});

it('asks for the month when "Month" is pressed', async () => {
  const fetch = vi.fn(() => reply(summary({ sales: 10, profit: 10 })));
  vi.stubGlobal('fetch', fetch);
  render(<Home />);

  fireEvent.click(screen.getByRole('button', { name: 'Month' }));

  await screen.findByText('Profit');
  expect(fetch.mock.lastCall[0]).toContain('period=MONTH');
});

it('explains when nothing has been added', async () => {
  vi.stubGlobal('fetch', vi.fn(() => reply(summary({}))));
  render(<Home />);

  expect(await screen.findByText(/No sales or expenses/)).toBeTruthy();
});

it('lets the person try again after an error', async () => {
  const fetch = vi.fn().mockReturnValueOnce(reply({}, false));
  fetch.mockReturnValue(reply(summary({ sales: 10, profit: 10 })));
  vi.stubGlobal('fetch', fetch);
  render(<Home />);

  fireEvent.click(await screen.findByRole('button', { name: 'Try again' }));

  expect(await screen.findByText('Profit')).toBeTruthy();
});

it('explains that missing sales make profit look lower', async () => {
  const month = summary({ from: '2026-12-01', sales: 1960.5, expenses: 2475.5, profit: -515, daysWithoutSales: 20 });
  vi.stubGlobal('fetch', vi.fn(() => reply(month)));
  render(<Home />);

  fireEvent.click(screen.getByRole('button', { name: 'Month' }));

  expect(await screen.findByText(/Sales are missing for 20 days/)).toBeTruthy();
});

it('lists each expense with its category and amount', async () => {
  vi.stubGlobal('fetch', vi.fn(() => reply(summary({ sales: 500, expenses: 100, profit: 400, expenseLines: [rent] }))));
  render(<Home />);

  expect(await screen.findByText('Rent')).toBeTruthy();
  expect(screen.getByText('$3,100.00 split across the month')).toBeTruthy();
  expect(screen.getByText('Dec 22')).toBeTruthy();
});

it('removes an expense only after asking', async () => {
  const fetch = vi.fn((url, options) =>
    options?.method === 'DELETE'
      ? Promise.resolve({ ok: true, status: 204 })
      : reply(summary({ sales: 500, expenses: 100, profit: 400, expenseLines: [rent] })),
  );
  const deletes = () => fetch.mock.calls.filter(([, options]) => options?.method === 'DELETE');
  const onMessage = vi.fn();
  vi.stubGlobal('fetch', fetch);
  render(<Home onMessage={onMessage} />);

  fireEvent.click(await screen.findByRole('button', { name: 'Remove Rent, $3,100.00' }));
  expect(deletes()).toHaveLength(0);

  fireEvent.click(screen.getByRole('button', { name: 'Yes, remove it' }));
  await vi.waitFor(() => expect(onMessage).toHaveBeenCalledWith('Expense removed.'));
  expect(deletes()[0][0]).toContain('/expenses/6');
});

it('removes a day of sales', async () => {
  const sales = { id: 2, date: '2026-12-21', total: 500 };
  const fetch = vi.fn((url, options) =>
    options?.method === 'DELETE'
      ? Promise.resolve({ ok: true, status: 204 })
      : reply(summary({ sales: 500, profit: 500, salesLines: [sales] })),
  );
  const onMessage = vi.fn();
  vi.stubGlobal('fetch', fetch);
  render(<Home onMessage={onMessage} />);

  fireEvent.click(await screen.findByRole('button', { name: 'Remove Dec 21, $500.00' }));
  fireEvent.click(screen.getByRole('button', { name: 'Yes, remove it' }));

  await vi.waitFor(() => expect(onMessage).toHaveBeenCalledWith('Sales removed.'));
  expect(fetch.mock.calls.some(([url]) => url.endsWith('/daily-sales/2'))).toBe(true);
});

it('opens a month from the year view', async () => {
  const lastYear = new Date().getFullYear() - 1;
  const fetch = vi.fn((url) =>
    reply(url.includes('/months') ? [{ month: 3, sales: 900, expenses: 200, profit: 700 }] : summary({ sales: 900, profit: 700 })),
  );
  vi.stubGlobal('fetch', fetch);
  render(<Home />);

  fireEvent.click(screen.getByRole('button', { name: 'Year' }));
  fireEvent.click(screen.getByRole('button', { name: 'Earlier' }));
  fireEvent.click(await screen.findByRole('button', { name: /March/ }));

  expect(await screen.findByText(`March ${lastYear}`)).toBeTruthy();
  expect(fetch.mock.lastCall[0]).toContain(`period=MONTH&date=${lastYear}-03-31`);
});

it('shows where the money went', async () => {
  const totals = [
    { category: 'RENT', total: 2200, percent: 90 },
    { category: 'FOOD', total: 250, percent: 10 },
  ];
  vi.stubGlobal('fetch', vi.fn(() => reply(summary({ expenses: 2450, profit: -2450, categoryTotals: totals }))));
  render(<Home />);

  expect(await screen.findByText('Where your money went')).toBeTruthy();
  expect(screen.getByText('Groceries')).toBeTruthy();
  expect(screen.getByText('90%', { exact: false })).toBeTruthy();
});
