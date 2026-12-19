// Catalog search, pagination and dynamic book rows.
const search = document.getElementById('search');
const bookRows = document.getElementById('book-rows');
const previous = document.getElementById('prev');
const next = document.getElementById('next');

let allBooks = [];
let page = 0;
const pageSize = 5;

function renderCatalog() {
    const query = search.value.trim().toLowerCase();
    const filtered = allBooks.filter(book =>
        (book.title + ' ' + book.author + ' ' + book.isbn)
            .toLowerCase().includes(query)
    );
    const pageCount = Math.max(1, Math.ceil(filtered.length / pageSize));
    page = Math.max(0, Math.min(page, pageCount - 1));

    bookRows.replaceChildren();
    for (const book of filtered.slice(page * pageSize, (page + 1) * pageSize)) {
        const row = document.createElement('tr');
        const titleCell = row.insertCell();
        const link = document.createElement('a');
        link.className = 'book-link';
        link.href = '/book-details.html?isbn=' + encodeURIComponent(book.isbn);
        link.textContent = book.title;
        titleCell.appendChild(link);
        row.insertCell().textContent = book.author;
        row.insertCell().textContent = book.isbn;
        row.insertCell().textContent = book.stock_qty;
        bookRows.appendChild(row);
    }

    document.getElementById('result-count').textContent = filtered.length + ' books';
    document.getElementById('page-info').textContent = 'Page ' + (page + 1) + ' of ' + pageCount;
    document.getElementById('no-results').hidden = filtered.length !== 0;
    previous.disabled = page === 0;
    next.disabled = page >= pageCount - 1;
}

search.addEventListener('input', () => { page = 0; renderCatalog(); });
previous.addEventListener('click', () => { page--; renderCatalog(); });
next.addEventListener('click', () => { page++; renderCatalog(); });

async function loadCatalog() {
    try {
        const data = await request('/BookStore/v1/Books');
        allBooks = data.books;
        renderCatalog();
        document.getElementById('catalog-content').hidden = false;
    } catch (error) {
        showMessage(error.message);
    }
}
loadCatalog();
