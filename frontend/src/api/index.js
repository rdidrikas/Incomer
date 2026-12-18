import axios from 'axios';

// Every backend call goes through this instance. Each function returns the response body;
// errors are left to the caller, which can read error.response?.data ({ status, message, errorCode }).
// The login session is an HttpOnly cookie the browser sends by itself. For POST and DELETE, axios copies
// the XSRF-TOKEN cookie into the X-XSRF-TOKEN header, which is its default for same-origin requests.
const api = axios.create({ baseURL: '/api' });

// A 401 means the session is gone (never started, expired, or the backend restarted).
// The AuthProvider sets this handler, which marks the user as logged out, so the protected pages
// send them to the login page. A failed login attempt is left to the login page to show.
let onUnauthorized = null;

export function setUnauthorizedHandler(handler) {
    onUnauthorized = handler;
}

api.interceptors.response.use(
    (response) => response,
    (error) => {
        if (error.response?.status === 401 && error.config?.url !== '/user/login' && onUnauthorized) {
            onUnauthorized();
        }
        return Promise.reject(error);
    }
);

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

export async function logout() {
    await api.post('/user/logout');
}

// Returns { id, name, email } for the logged-in user, or fails with a 401
export async function getMe() {
    const response = await api.get('/user/me');
    return response.data;
}

// Transactions

export async function getTransactions() {
    const response = await api.get('/transaction/getTransactions');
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

// formData holds the CSV file
export async function previewCsv(formData) {
    const response = await api.post('/transaction/previewCsv', formData, multipart);
    return response.data;
}

// formData holds the CSV file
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
