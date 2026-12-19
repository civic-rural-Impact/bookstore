// Login form functionality.
if (new URLSearchParams(location.search).get('registered') === '1') {
    showMessage('Account created. Sign in.', true);
}

document.getElementById('login-form').addEventListener('submit', async event => {
    event.preventDefault();
    const submit = document.getElementById('submit');
    submit.disabled = true;

    try {
        const credentials = getCredentials();
        const result = await request('/Account/v1/GenerateToken', 'POST', credentials, false);
        sessionStorage.setItem('bookvault-session', JSON.stringify({
            userId: result.userId,
            username: credentials.userName,
            token: result.token
        }));
        location.href = '/profile.html';
    } catch (error) {
        showMessage(error.message);
        submit.disabled = false;
    }
});
