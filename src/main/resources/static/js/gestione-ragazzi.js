const contextPath = document.querySelector('meta[name="context-path"]').getAttribute('content').replace(/\/$/, '');

document.addEventListener('DOMContentLoaded', function() {
    const addModal = document.getElementById('addRagazzoModal');
    const editModal = document.getElementById('editRagazzoModal');

    // Open Add Modal
    const btnAdd = document.querySelector('.btn-add-ragazzo');
    if (btnAdd) {
        btnAdd.addEventListener('click', () => {
            const form = addModal.querySelector('form');
            if (form) form.reset();
            addModal.classList.add('active');
        });
    }

    // Close Modals
    document.querySelectorAll('.btn-cancel, .modal-overlay').forEach(el => {
        el.addEventListener('click', (e) => {
            if (e.target === el) {
                if (addModal) addModal.classList.remove('active');
                if (editModal) editModal.classList.remove('active');
            }
        });
    });

    // Add Ragazzo Form Submission
    const addForm = document.getElementById('addRagazzoForm');
    if (addForm) {
        addForm.addEventListener('submit', function(e) {
            e.preventDefault();
            const formData = new FormData(this);

            fetch(contextPath + '/admin/gestione-ragazzi/add', {
                method: 'POST',
                body: formData
            }).then(response => {
                if (response.ok) {
                    window.location.reload();
                } else {
                    alert('Errore durante la creazione del ragazzo.');
                }
            }).catch(err => console.error(err));
        });
    }

    // Edit Ragazzo Form Submission
    const editForm = document.getElementById('editRagazzoForm');
    if (editForm) {
        editForm.addEventListener('submit', function(e) {
            e.preventDefault();
            const formData = new FormData(this);

            fetch(contextPath + '/admin/gestione-ragazzi/edit', {
                method: 'POST',
                body: formData
            }).then(response => {
                if (response.ok) {
                    window.location.reload();
                } else {
                    alert('Errore durante la modifica del ragazzo.');
                }
            }).catch(err => console.error(err));
        });
    }

    // Search functionality
    const searchInput = document.getElementById('ragazzoSearch');
    if (searchInput) {
        searchInput.addEventListener('input', function() {
            const searchTerm = this.value.toLowerCase();
            const rows = document.querySelectorAll('.ragazzo-row');
            
            rows.forEach(row => {
                const nome = row.querySelector('td strong').textContent.toLowerCase();
                const cognome = row.querySelectorAll('td')[1].textContent.toLowerCase();
                if (nome.includes(searchTerm) || cognome.includes(searchTerm)) {
                    row.style.display = '';
                } else {
                    row.style.display = 'none';
                }
            });
        });
    }
});

function openEditModal(btn) {
    const modal = document.getElementById('editRagazzoModal');
    const form = document.getElementById('editRagazzoForm');
    
    const uuid = btn.getAttribute('data-uuid');
    const nome = btn.getAttribute('data-nome');
    const cognome = btn.getAttribute('data-cognome');
    const categoria = btn.getAttribute('data-categoria');
    const squadra = btn.getAttribute('data-squadra');
    const finale = btn.getAttribute('data-finale') === 'true';

    form.querySelector('[name="uuid"]').value = uuid;
    form.querySelector('[name="nome"]').value = nome;
    form.querySelector('[name="cognome"]').value = cognome;
    
    // Set squadra select
    const squadraSelect = form.querySelector('[name="squadra"]');
    if (squadraSelect) squadraSelect.value = squadra;

    // Set radio button for category
    const radio = form.querySelector(`input[name="categoria"][value="${categoria}"]`);
    if (radio) radio.checked = true;

    // Set checkbox for finale
    form.querySelector('[name="finale"]').checked = finale;

    modal.classList.add('active');
}

function removeRagazzo(element) {
    const id = element.getAttribute('data-uuid');
    const nome = element.getAttribute('data-nome');
    const cognome = element.getAttribute('data-cognome');
    if (confirm(`Sei sicuro di voler eliminare il ragazzo ${nome} ${cognome}?`)) {
        const formData = new FormData();
        formData.append('ragazzo', id);

        fetch(contextPath + '/admin/gestione-ragazzi/remove', {
            method: 'POST',
            body: formData
        }).then(response => {
            if (response.ok) {
                window.location.reload();
            } else {
                alert('Errore durante l\'eliminazione del ragazzo.');
            }
        }).catch(err => console.error(err));
    }
}
