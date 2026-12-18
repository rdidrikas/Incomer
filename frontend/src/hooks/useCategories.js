import { useEffect, useState } from 'react';
import { getExpenseCategories, getIncomeCategories } from '../api';

// Loads the income and expense category names (enum names such as 'GOING_OUT') from the backend.
// status is 'loading', 'ready' or 'error'; retry() loads them again.
export function useCategories() {
    const [categories, setCategories] = useState({ income: [], expense: [] });
    const [status, setStatus] = useState('loading');
    const [attempt, setAttempt] = useState(0);

    useEffect(() => {
        // Ignore a response that arrives after the component is gone
        let ignore = false;

        Promise.all([getIncomeCategories(), getExpenseCategories()])
            .then(([income, expense]) => {
                if (ignore) return;
                setCategories({ income, expense });
                setStatus('ready');
            })
            .catch((error) => {
                if (ignore) return;
                console.error('Failed to load categories:', error);
                setStatus('error');
            });

        return () => {
            ignore = true;
        };
    }, [attempt]);

    const retry = () => {
        setStatus('loading');
        setAttempt(attempt + 1);
    };

    return { income: categories.income, expense: categories.expense, status, retry };
}
