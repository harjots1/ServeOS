// The demo restaurant. After login is added (Step 5), this will come from the signed-in user.
const RESTAURANT_ID = 1;

async function request(path, options) {
  const response = await fetch(`/api/restaurants/${RESTAURANT_ID}${path}`, options);
  if (!response.ok) {
    const error = new Error(`Request failed with status ${response.status}`);
    error.status = response.status;
    throw error;
  }
  // 204 means "done, nothing to send back"
  return response.status === 204 ? null : response.json();
}

function post(path, body) {
  return request(path, {
    method: 'POST',
    headers: { 'Content-Type': 'application/json' },
    body: JSON.stringify(body),
  });
}

export function getProfit(period, date) {
  return request(`/profit?period=${period}&date=${date}`);
}

export function getExpenses() {
  return request('/expenses');
}

export function addDailySales(sales) {
  return post('/daily-sales', sales);
}

export function addExpense(expense) {
  return post('/expenses', expense);
}

export function deleteExpense(id) {
  return request(`/expenses/${id}`, { method: 'DELETE' });
}

export function getMonths(date) {
  return request(`/profit/months?date=${date}`);
}

export function deleteDailySales(id) {
  return request(`/daily-sales/${id}`, { method: 'DELETE' });
}
