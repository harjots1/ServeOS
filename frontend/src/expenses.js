// The values must match ExpenseCategory.java. The labels can change without touching saved data.
// blankLabel is what an unanswered "Which one?" means. Without it, people must choose.
// monthly categories are usually one bill for the whole month, so splitting starts turned on.
export const CATEGORIES = [
  {
    value: 'FOOD',
    label: 'Groceries',
    items: ['Meat and seafood', 'Vegetables and fruit', 'Dairy', 'Rice, flour and spices', 'Drinks'],
    blankLabel: 'All groceries (one total)',
  },
  { value: 'STAFF', label: 'Staff', items: [] },
  { value: 'RENT', label: 'Rent', items: [], monthly: true },
  {
    value: 'UTILITIES',
    label: 'Utilities',
    items: ['Electricity', 'Gas', 'Water and sewer', 'Internet and phone', 'Trash pickup', 'Pest control'],
    monthly: true,
  },
  { value: 'OTHER', label: 'Other', items: [] },
];

export function findCategory(value) {
  return CATEGORIES.find((category) => category.value === value);
}

// RENT becomes "Rent"
export function categoryLabel(value) {
  return findCategory(value)?.label ?? value;
}

// Electricity and gas can cost the same on the same day, so the item must match too.
export function isSameExpense(first, second) {
  return (
    first.date === second.date &&
    first.amount === second.amount &&
    first.category === second.category &&
    first.item === second.item
  );
}
