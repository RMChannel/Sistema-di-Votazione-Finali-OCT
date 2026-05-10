const contextPath = document.querySelector('meta[name="context-path"]').getAttribute('content').replace(/\/$/, '');

document.addEventListener('DOMContentLoaded', function() {
    const addModal = document.getElementById('addGiudiceModal');
    const editModal = document.getElementById('editGiudiceModal');
    
    // Open Add Modal
    document.querySelector('.btn-add-giudice').addEventListener('click', () => {
        addModal.querySelector('form').reset();
        addModal.classList.add('active');
    });

    // Close Modals
    document.querySelectorAll('.btn-cancel, .modal-overlay').forEach(el => {
        el.addEventListener('click', (e) => {
            if (e.target === el) {
                addModal.classList.remove('active');
                editModal.classList.remove('active');
            }
        });
    });

    // Add Giudice Form Submission
    document.getElementById('addGiudiceForm').addEventListener('submit', function(e) {
        e.preventDefault();
        const formData = new FormData(this);
        const params = new URLSearchParams();
        for(let [name, value] of formData.entries()) {
            params.append(name, value);
        }

        fetch(contextPath + '/admin/gestione-giudici/add?' + params.toString(), {
            method: 'POST'
        }).then(response => {
            if (response.ok) {
                window.location.reload();
            } else {
                alert('Errore durante la creazione del giudice.');
            }
        }).catch(err => console.error(err));
    });

    // Edit Giudice Form Submission
    document.getElementById('editGiudiceForm').addEventListener('submit', function(e) {
        e.preventDefault();
        const formData = new FormData(this);
        const params = new URLSearchParams();
        for(let [name, value] of formData.entries()) {
            params.append(name, value);
        }

        fetch(contextPath + '/admin/gestione-giudici/edit?' + params.toString(), {
            method: 'POST'
        }).then(response => {
            if (response.ok) {
                window.location.reload();
            } else {
                alert('Errore durante la modifica del giudice.');
            }
        }).catch(err => console.error(err));
    });
});

function openEditModal(btn) {
    const modal = document.getElementById('editGiudiceModal');
    const form = document.getElementById('editGiudiceForm');
    
    const username = btn.getAttribute('data-username');
    const realName = btn.getAttribute('data-nome');
    const roles = btn.getAttribute('data-ruoli').split(',');

    form.querySelector('[name="oldUsername"]').value = username;
    form.querySelector('[name="username"]').value = username;
    form.querySelector('[name="oldNome"]').value = realName;
    form.querySelector('[name="nome"]').value = realName;
    form.querySelector('[name="password"]').value = ''; // Reset password field

    const isCommissione = roles.some(r => r.startsWith('COMMISSIONE_'));
    form.querySelector('#edit-isCommissione').checked = isCommissione;

    // Reset and Set Checkboxes
    form.querySelectorAll('input[name="ruoli"]').forEach(cb => {
        const val = cb.value;
        cb.checked = roles.includes(val) || roles.includes('COMMISSIONE_' + val);
    });

    modal.classList.add('active');
}

function removeGiudice(element) {
    const username = element.getAttribute('data-username');
    if (confirm(`Sei sicuro di voler eliminare il giudice ${username}?`)) {
        const formData = new URLSearchParams();
        formData.append('giudice', username);

        fetch(contextPath + '/admin/gestione-giudici/remove', {
            method: 'POST',
            body: formData,
            headers: {
                'Content-Type': 'application/x-www-form-urlencoded'
            }
        }).then(response => {
            if (response.ok) {
                window.location.reload();
            } else {
                alert('Impossibile eliminare il giudice (potrebbe essere te stesso o non esistere).');
            }
        }).catch(err => console.error(err));
    }
}
