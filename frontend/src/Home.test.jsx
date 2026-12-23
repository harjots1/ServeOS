import { cleanup, fireEvent, render, screen } from '@testing-library/react';
import { afterEach, expect, it, vi } from 'vitest';

import Home from './Home.jsx';

function reply(body, ok = true) {
  return Promise.resolve({ ok, status: ok ? 200 : 500, json: () => Promise.resolve(body) });
}

afterEach(() => {
  cleanup();
  vi.unstubAllGlobals();
});

it('shows profit, sales and expenses', async () => {
  vi.stubGlobal('fetch', vi.fn(() => reply({ sales: 1460.5, expenses: 275.5, profit: 1185 })));
  render(<Home />);

  expect(await screen.findByText('$1,185.00')).toBeTruthy();
  expect(screen.getByText('$1,460.50')).toBeTruthy();
  expect(screen.getByText('$275.50')).toBeTruthy();
});

it('asks for the month when "This month" is pressed', async () => {
  const fetch = vi.fn(() => reply({ sales: 10, expenses: 0, profit: 10 }));
  vi.stubGlobal('fetch', fetch);
  render(<Home />);

  fireEvent.click(screen.getByRole('button', { name: 'This month' }));

  await screen.findByText('Profit');
  expect(fetch.mock.lastCall[0]).toContain('period=MONTH');
});

it('explains when nothing has been added', async () => {
  vi.stubGlobal('fetch', vi.fn(() => reply({ sales: 0, expenses: 0, profit: 0 })));
  render(<Home />);

  expect(await screen.findByText(/No sales or expenses/)).toBeTruthy();
});

it('lets the person try again after an error', async () => {
  const fetch = vi.fn().mockReturnValueOnce(reply({}, false));
  fetch.mockReturnValue(reply({ sales: 10, expenses: 0, profit: 10 }));
  vi.stubGlobal('fetch', fetch);
  render(<Home />);

  fireEvent.click(await screen.findByRole('button', { name: 'Try again' }));

  expect(await screen.findByText('Profit')).toBeTruthy();
});
