import { createContext, useContext, useEffect, useState } from 'react';
import { getMe, login as loginRequest, logout as logoutRequest, setUnauthorizedHandler } from '../api';

const AuthContext = createContext(null);

// Holds the logged-in user, as the backend reports it from /api/user/me.
// user is undefined while the first check runs, null when logged out, and { id, name, email } when logged in.
export function AuthProvider({ children }) {
    const [user, setUser] = useState(undefined);

    useEffect(() => {
        // Left behind by the old localStorage login
        localStorage.removeItem('isLoggedIn');
        localStorage.removeItem('userId');
        localStorage.removeItem('userEmail');

        setUnauthorizedHandler(() => setUser(null));

        // Besides checking the session, this first request gets the XSRF-TOKEN cookie that POST requests need
        getMe()
            .then(setUser)
            .catch(() => setUser(null));
    }, []);

    const login = async (credentials) => {
        await loginRequest(credentials);
        setUser(await getMe());
    };

    const logout = async () => {
        try {
            await logoutRequest();
        } catch (error) {
            // A 401 means the session is already gone, which is what logging out wants anyway.
            // Any other failure leaves the session alive, so keep the user on the page and say so
            if (error.response?.status !== 401) {
                console.error('Logout failed:', error);
                alert(error.response?.data?.message || 'Could not log out. Please try again.');
                return;
            }
        }
        // Logout deletes the XSRF-TOKEN cookie. This request gets a new one (its expected 401 sets it too),
        // otherwise the next login would be refused with a 403
        try {
            await getMe();
        } catch {
            // A 401 is expected here
        }
        setUser(null);
    };

    return (
        <AuthContext.Provider value={{ user, login, logout }}>
            {children}
        </AuthContext.Provider>
    );
}

export function useAuth() {
    return useContext(AuthContext);
}
