import axios from 'axios';

const api = axios.create({
    baseURL: 'http://localhost:8080'
});

// Глобальный перехватчик для ВСЕХ запросов
api.interceptors.request.use(config => {
    const token = localStorage.getItem('token');
    if (token) {
        config.headers.Authorization = `Bearer ${token}`;
    } else {
        // Если токена нет, удаляем заголовок авторизации (чтобы не оставался Basic)
        delete config.headers.Authorization;
    }
    return config;
});

export default api;