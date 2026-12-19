// Display selected book and add it to the signed-in user's collection.
const isbn = new URLSearchParams(location.search).get('isbn');
const addButton = document.getElementById('add-book');

async function loadBook() {
    try {
        const book = await request('/BookStore/v1/Book?ISBN=' + encodeURIComponent(isbn || ''));
        document.getElementById('book-title').textContent = book.title;
        document.getElementById('book-author').textContent = book.author;
        document.getElementById('book-isbn').textContent = book.isbn;
        document.getElementById('book-publisher').textContent = book.publisher;
        document.getElementById('book-price').textContent = '$' + Number(book.price).toFixed(2);
        document.getElementById('book-stock').textContent = book.stock_qty;
        document.getElementById('details-card').hidden = false;
    } catch (error) {
        showMessage(error.message);
    }
}

addButton.addEventListener('click', async () => {
    const user = getSession();
    if (!user) {
        location.href = '/login.html';
        return;
    }
    addButton.disabled = true;
    try {
        await request('/BookStore/v1/Books', 'POST', {
            userId: user.userId,
            collectionOfIsbns: [{ isbn }]
        });
        alert('Book added to collection');
        showMessage('Book added to collection', true);
    } catch (error) {
        showMessage(error.message);
    } finally {
        addButton.disabled = false;
    }
});
loadBook();
