import React, { useState } from 'react';

const Login = () => {
    const [username, setUsername] = useState('');
    const [password, setPassword] = useState('');

    const handleSubmit = async (e) => {
        e.preventDefault();
        try {
            const response = await fetch('http://localhost:8080/auth/login', {
                method: 'POST',
                headers: { 'Content-Type': 'application/json' },
                body: JSON.stringify({ username, password })
            });
            if (response.ok) {
                const data = await response.json();
                localStorage.setItem('token', data.token);
                window.location.href = '/profile';
            } else {
                alert('Ошибка входа: неверный логин или пароль');
            }
        } catch (err) {
            console.error('Login error:', err);
            alert('Сервер недоступен');
        }
    };

    return (
        <form onSubmit={handleSubmit}>
            <input type="text" placeholder="Логин" value={username} onChange={e => setUsername(e.target.value)} />
            <input type="password" placeholder="Пароль" value={password} onChange={e => setPassword(e.target.value)} />
            <button type="submit">Войти</button>
        </form>
    );
};