import axios from 'axios';

// Every backend call goes through this instance. Each function returns the response body;
// errors are left to the caller, which can read error.response?.data ({ status, message, errorCode }).
const api = axios.create({ baseURL: '/api' });

const multipart = { headers: { 'Content-Type': 'multipart/form-data' } };

// Users

export async function login(payload) {
    const response = await api.post('/user/login', payload);
    return response.data;
}

export async function register(payload) {
    const response = await api.post('/user/register', payload);
    return response.data;
}

// Transactions

export async function getTransactions(userId) {
    const response = await api.get('/transaction/getTransactions', { params: { userId } });
    return response.data;
}

export async function addTransaction(payload) {
    const response = await api.post('/transaction/addTransaction', payload);
    return response.data;
}

export async function deleteTransaction(id) {
    const response = await api.delete(`/transaction/${id}`);
    return response.data;
}

// formData holds the CSV file and userId
export async function previewCsv(formData) {
    const response = await api.post('/transaction/previewCsv', formData, multipart);
    return response.data;
}

// formData holds the CSV file and userId
export async function uploadCsv(formData) {
    const response = await api.post('/transaction/uploadCsv', formData, multipart);
    return response.data;
}

// Categories

// Returns the IncomeCategories enum names, e.g. ['MAIN_JOB', ...]
export async function getIncomeCategories() {
    const response = await api.get('/categories/income');
    return response.data;
}

// Returns the ExpenseCategories enum names, e.g. ['GROCERIES', ...]
export async function getExpenseCategories() {
    const response = await api.get('/categories/expense');
    return response.data;
}

export async function saveCategoryRules(rules) {
    const response = await api.post('/categories/rules/batch', rules);
    return response.data;
}
