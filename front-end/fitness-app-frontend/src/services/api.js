import axios from "axios"

const API_URL = "http://localhost:8887/api"

const api = axios.create({
    baseURL: API_URL
});

api.interceptors.request.use((config) => {
    const token = localStorage.getItem("token");
    if (token) {
        config.headers["Authorization"] = `Bearer ${token}`;
    }
    

    const userId = localStorage.getItem("userId");
    if (userId) {
        config.headers["X-User-Id"] = userId;
    }
    console.log("Request config:", config.headers);
    return config;
});

export const registerUser = (registerRequest) => {
    return api.post('/users/register', registerRequest, {
        headers: {
            Authorization: null // Explicitly set to null to prevent adding the token
        }
    });
};
export const getActivities = () => api.get('/activities');
export const addActivity = (activity) => api.post('/activities', activity);
export const getActivityById = (id) => api.get(`/activities/${id}`);
export const getActivityDetails = (id) => api.get(`/recommendations/activity/${id}`);