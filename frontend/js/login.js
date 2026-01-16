/**
 * Login Page JavaScript
 */

document.addEventListener('DOMContentLoaded', function() {
    // Redirect if already logged in
    if (isAuthenticated()) {
        if (isAdmin()) {
            window.location.href = 'admin-dashboard.html';
        } else {
            window.location.href = 'voter-dashboard.html';
        }
        return;
    }

    // Handle login form submission
    const loginForm = document.getElementById('loginForm');
    loginForm.addEventListener('submit', async function(e) {
        e.preventDefault();
        
        const username = document.getElementById('username').value;
        const password = document.getElementById('password').value;

        try {
            const response = await fetch(API.LOGIN, {
                method: 'POST',
                headers: {
                    'Content-Type': 'application/json'
                },
                body: JSON.stringify({
                    username: username,
                    password: password
                })
            });

            const data = await response.json();

            if (data.success) {
                // Save user data to session
                saveUser(data.user);
                
                showMessage('message', 'Login successful! Redirecting...', 'success');
                
                // Redirect based on role
                setTimeout(() => {
                    if (data.user.role.name === 'ADMIN') {
                        window.location.href = 'admin-dashboard.html';
                    } else {
                        window.location.href = 'voter-dashboard.html';
                    }
                }, 1000);
            } else {
                showMessage('message', data.message || 'Login failed', 'error');
            }
        } catch (error) {
            console.error('Login error:', error);
            showMessage('message', 'Network error. Please check if the backend server is running.', 'error');
        }
    });
});
