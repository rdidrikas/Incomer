import React, {useState} from 'react';
import {useNavigate} from 'react-router';
import {Eye, EyeOff, Mail, Lock, User, ArrowRight} from 'lucide-react';
import axios from 'axios';

const InputField = ({icon: Icon, ...props}) => (
    <div className="relative mb-4">
        <div className="absolute inset-y-0 left-0 pl-3 flex items-center pointer-events-none text-gray-400">
            <Icon size={18}/>
        </div>
        <input
            className="w-full pl-10 pr-4 py-2.5 border border-gray-200 rounded-lg focus:outline-none focus:ring-2 focus:ring-blue-500/50 focus:border-blue-500 transition-all duration-200 bg-gray-50 text-gray-800 placeholder-gray-400 text-sm"
            {...props}
        />
    </div>
);

const AuthPage = () => {
    // State to toggle between Login (true) and Register (false) views
    const [isLoginView, setIsLoginView] = useState(true);
    // State to toggle password visibility
    const [showPassword, setShowPassword] = useState(false);

    const navigate = useNavigate();


    // Single state object for form data
    const [formData, setFormData] = useState({
        name: '',
        email: '',
        password: '',
    });

    // Handle input changes
    const handleChange = (e) => {
        setFormData({...formData, [e.target.name]: e.target.value});
    };

    // Handle form submission (placeholder for now)
    const handleSubmit = async (e) => {
        e.preventDefault();
        const endpoint = isLoginView ? '/api/user/login' : '/api/user/register';
        console.log(`Submitting to ${endpoint} with data:`, formData);
        // Send name only during registration
        const payload = isLoginView
            ? {
                email: formData.email.trim().toLowerCase(),
                password: formData.password,
            }
            : {
                name: formData.name.trim(),
                email: formData.email.trim().toLowerCase(),
                password: formData.password,
            };
        try {
            const response = await axios.post(endpoint, payload);
            console.log("Server Response:", response.data);
            alert(`${isLoginView ? 'Logging in' : 'Registering'} with ${formData.email}`);
            localStorage.setItem('isLoggedIn', 'true');
            localStorage.setItem('userEmail', response.data.email);
            localStorage.setItem('userId', response.data.id);
            navigate(`/`);
        } catch (error) {
            const serverError = error.response?.data;
            const errorMessage = serverError?.message || "Something went wrong";
            console.error("Auth Error:", serverError);
            alert(`Error ${serverError?.errorCode}: ${errorMessage}`);
        }
    };

    return (
        // Full-screen container centered with a minimalist gray background
        <div className="min-h-screen flex items-center justify-center bg-gray-100 p-4">

            {/* The Card */}
            <div className="bg-white w-full max-w-md rounded-2xl shadow-xl overflow-hidden p-8">

                {/* Header Section */}
                <div className="text-center mb-8">
                    <h2 className="text-3xl font-bold text-gray-800">
                        {isLoginView ? 'Welcome Back' : 'Create Account'}
                    </h2>
                    <p className="text-gray-500 mt-2 text-sm">
                        {isLoginView
                            ? 'Enter your credentials to access your account.'
                            : 'Sign up to get started with your budget.'}
                    </p>
                </div>

                {/* The Form */}
                <form onSubmit={handleSubmit}>

                    {/* Username Field - Only show in Register view */}
                    {!isLoginView && (
                        <InputField
                            icon={User}
                            type="text"
                            name="name"
                            placeholder="Full Name"
                            value={formData.name}
                            onChange={handleChange}
                            required
                        />
                    )}

                    {/* Email Field */}
                    <InputField
                        icon={Mail}
                        type="email"
                        name="email"
                        placeholder="name@example.com"
                        value={formData.email}
                        onChange={handleChange}
                        required
                    />

                    {/* Password Field with Visibility Toggle */}
                    <div className="relative mb-6">
                        <div
                            className="absolute inset-y-0 left-0 pl-3 flex items-center pointer-events-none text-gray-400">
                            <Lock size={18}/>
                        </div>
                        <input
                            type={showPassword ? 'text' : 'password'}
                            name="password"
                            placeholder="Password"
                            value={formData.password}
                            onChange={handleChange}
                            required
                            className="w-full pl-10 pr-12 py-2.5 border border-gray-200 rounded-lg focus:outline-none focus:ring-2 focus:ring-blue-500/50 focus:border-blue-500 transition-all duration-200 bg-gray-50 text-gray-800 placeholder-gray-400 text-sm"
                        />
                        {/* Toggle Button icon */}
                        <button
                            type="button"
                            onClick={() => setShowPassword(!showPassword)}
                            className="absolute inset-y-0 right-0 pr-3 flex items-center text-gray-400 hover:text-gray-600 transition-colors"
                        >
                            {showPassword ? <EyeOff size={18}/> : <Eye size={18}/>}
                        </button>
                    </div>

                    {/* Submit Button */}
                    <button
                        type="submit"
                        className="w-full flex items-center justify-center gap-2 bg-blue-600 hover:bg-blue-700 text-white font-semibold py-2.5 rounded-lg transition-all duration-200 transform hover:scale-[1.01] active:scale-[0.98] focus:outline-none focus:ring-2 focus:ring-blue-500 focus:ring-offset-2"
                    >
                        {isLoginView ? 'Sign In' : 'Create Account'}
                        <ArrowRight size={18}/>
                    </button>
                </form>

                {/* Toggle View Footer */}
                <div className="mt-6 text-center text-sm text-gray-500">
                    {isLoginView ? "Don't have an account? " : "Already have an account? "}
                    <button
                        onClick={() => {
                            setIsLoginView(!isLoginView);
                            setFormData({name: '', email: '', password: ''}); // Reset form on toggle
                        }}
                        className="text-blue-600 font-semibold hover:underline focus:outline-none"
                    >
                        {isLoginView ? 'Sign Up' : 'Log In'}
                    </button>
                </div>
            </div>
        </div>
    );
};

export default AuthPage;