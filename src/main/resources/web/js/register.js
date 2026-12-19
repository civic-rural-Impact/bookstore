// Registration form functionality.
document.getElementById('register-form').addEventListener('submit', async event => {
    event.preventDefault();
    const submit = document.getElementById('submit');
    submit.disabled = true;

    try {
        await request('/Account/v1/User', 'POST', getCredentials(), false);
        location.href = '/login.html?registered=1';
    } catch (error) {
        showMessage(error.message);
        submit.disabled = false;
    }
});
