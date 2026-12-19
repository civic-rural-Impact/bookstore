// Load collection, open the delete confirmation and remove books.
const user = getSession();
const rows = document.getElementById('collection-rows');
const dialog = document.getElementById('delete-dialog');
const confirmButton = document.getElementById('confirm-delete');
let selectedIsbn = null;

function renderCollection(profile) {
    document.getElementById('profile-user').textContent = 'Signed in as ' + profile.username;
    rows.replaceChildren();
    for (const book of profile.books) {
        const row = document.createElement('tr');
        row.dataset.isbn = book.isbn;
        row.insertCell().textContent = book.title;
        row.insertCell().textContent = book.isbn;
        const actions = row.insertCell();

        const remove = document.createElement('button');
        remove.type = 'button';
        remove.className = 'danger remove-book';
        remove.dataset.isbn = book.isbn;
        remove.textContent = 'Remove';
        remove.onclick = () => {
            selectedIsbn = book.isbn;
            dialog.showModal();
        };
        actions.appendChild(remove);
        rows.appendChild(row);
    }
    document.getElementById('collection-count').textContent = profile.books.length + ' saved books';
    document.getElementById('empty-collection').hidden = profile.books.length !== 0;
    document.getElementById('collection-content').hidden = false;
}

async function loadProfile() {
    if (!user) {
        location.href = '/login.html';
        return;
    }
    try {
        const profile = await request('/Account/v1/User/' + encodeURIComponent(user.userId));
        renderCollection(profile);
    } catch (error) {
        showMessage(error.message);
    }
}

document.getElementById('cancel-delete').onclick = () => dialog.close();

confirmButton.onclick = async () => {
    if (!user || !selectedIsbn) return;
    confirmButton.disabled = true;
    try {
        const updated = await request('/BookStore/v1/Book', 'DELETE', {
            userId: user.userId, isbn: selectedIsbn
        });
        renderCollection(updated);
        dialog.close();
        showMessage('Book removed', true);
    } catch (error) {
        dialog.close();
        showMessage(error.message);
    } finally {
        confirmButton.disabled = false;
    }
};
loadProfile();
