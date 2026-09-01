export const formatCurrency = (amount) => {
    if (amount == null) return '€0.00';

    return Number(amount).toLocaleString('en-IE', {
        style: 'currency',
        currency: 'EUR',
        minimumFractionDigits: 2,
        maximumFractionDigits: 2,
    });
};