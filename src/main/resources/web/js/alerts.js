// Native browser alert and HTML dialog examples.
document.getElementById('show-alert').onclick = () => {
    alert('Inventory notification');
    document.getElementById('lab-result').textContent = 'Alert accepted';
};

document.getElementById('show-modal').onclick = () => {
    document.getElementById('lab-modal').showModal();
};

document.getElementById('close-modal').onclick = () => {
    document.getElementById('lab-modal').close();
    document.getElementById('lab-result').textContent = 'Modal closed';
};
