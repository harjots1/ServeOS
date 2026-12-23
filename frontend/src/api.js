// The demo restaurant. After login is added (Step 5), this will come from the signed-in user.
const RESTAURANT_ID = 1;

export async function getProfit(period, date) {
  const response = await fetch(`/api/restaurants/${RESTAURANT_ID}/profit?period=${period}&date=${date}`);
  if (!response.ok) {
    throw new Error(`Profit request failed with status ${response.status}`);
  }
  return response.json();
}
