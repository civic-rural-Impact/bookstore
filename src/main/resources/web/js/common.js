// Shared session, navigation and HTTP helpers used by the HTML pages.
function getSession() {
    try {
        return JSON.parse(sessionStorage.getItem('bookvault-session') || 'null');
    } catch {
        return null;
    }
}

function showMessage(text, success = false) {
    const message = document.getElementById('message');
    if (message) {
        message.textContent = text;
        message.className = success ? 'message ok' : 'message';
    }
}

function signOut() {
    sessionStorage.removeItem('bookvault-session');
    location.href = '/login.html';
}

async function request(url, method = 'GET', body = undefined, authenticated = true) {
    const headers = { 'Content-Type': 'application/json' };
    const user = getSession();
    if (authenticated && user) {
        headers.Authorization = 'Bearer ' + user.token;
    }

    const response = await fetch(url, {
        method,
        headers,
        body: body === undefined ? undefined : JSON.stringify(body)
    });

    const data = await response.json();
    if (!response.ok) {
        throw new Error(data.message || 'Request failed');
    }
    return data;
}

function getCredentials() {
    return {
        userName: document.getElementById('username').value,
        password: document.getElementById('password').value
    };
}

const signedIn = Boolean(getSession());
document.getElementById('logout').hidden = !signedIn;
document.getElementById('login-link').hidden = signedIn;
document.getElementById('register-link').hidden = signedIn;
document.getElementById('logout').addEventListener('click', signOut);
