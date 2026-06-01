import React, { useState, useEffect } from 'react';

const Profile = () => {
    const [userInfo, setUserInfo] = useState({
        firstName: '',
        lastName: '',
        phone: '',
        avatarUrl: ''
    });
    const [isLoading, setIsLoading] = useState(true);
    const [error, setError] = useState(null);

    useEffect(() => {
        const loadUserData = async () => {
            const token = localStorage.getItem('token');
            if (!token) {
                window.location.href = '/login';
                return;
            }
            try {
                const response = await fetch('http://localhost:8080/users/me', {
                    headers: { 'Authorization': `Bearer ${token}` }
                });
                if (response.status === 401 || response.status === 403) {
                    localStorage.removeItem('token');
                    window.location.href = '/login';
                    return;
                }
                if (!response.ok) throw new Error('Ошибка загрузки');
                const data = await response.json();
                setUserInfo(data);
            } catch (err) {
                setError(err.message);
            } finally {
                setIsLoading(false);
            }
        };
        loadUserData();
    }, []);

    const handleInputChange = (e) => {
        const { name, value } = e.target;
        setUserInfo(prev => ({ ...prev, [name]: value }));
    };

    const saveProfileChanges = async () => {
        const token = localStorage.getItem('token');
        try {
            const response = await fetch('http://localhost:8080/users/me', {
                method: 'PATCH',
                headers: {
                    'Authorization': `Bearer ${token}`,
                    'Content-Type': 'application/json'
                },
                body: JSON.stringify({
                    firstName: userInfo.firstName,
                    lastName: userInfo.lastName,
                    phone: userInfo.phone
                })
            });
            if (!response.ok) throw new Error('Ошибка сохранения');
            alert('Профиль обновлён');
        } catch (err) {
            console.error(err);
            alert('Ошибка сохранения');
        }
    };

    const uploadAvatar = async (event) => {
        const file = event.target.files[0];
        if (!file) return;
        const token = localStorage.getItem('token');
        const formData = new FormData();
        formData.append('avatar', file);
        try {
            const response = await fetch('http://localhost:8080/users/me/avatar', {
                method: 'PATCH',
                headers: { 'Authorization': `Bearer ${token}` },
                body: formData
            });
            if (!response.ok) throw new Error('Ошибка загрузки аватара');
            const updatedUser = await response.json();
            setUserInfo(prev => ({ ...prev, avatarUrl: updatedUser.avatarUrl }));
            alert('Аватар обновлён');
        } catch (err) {
            console.error(err);
            alert('Не удалось загрузить аватар');
        }
    };

    if (isLoading) return <div>Загрузка...</div>;
    if (error) return <div style={{ color: 'red' }}>{error}</div>;

    return (
        <div className="profile-container">
            <h2>Мой профиль</h2>
            <div className="avatar-section">
                <img src={userInfo.avatarUrl || '/default-avatar.png'} alt="Аватар" width="100" />
                <br />
                <input type="file" accept="image/*" onChange={uploadAvatar} />
            </div>
            <form>
                <label>Имя: <input name="firstName" value={userInfo.firstName} onChange={handleInputChange} /></label>
                <label>Фамилия: <input name="lastName" value={userInfo.lastName} onChange={handleInputChange} /></label>
                <label>Телефон: <input name="phone" value={userInfo.phone} onChange={handleInputChange} /></label>
                <button type="button" onClick={saveProfileChanges}>Сохранить</button>
            </form>
        </div>
    );
};

export default Profile;