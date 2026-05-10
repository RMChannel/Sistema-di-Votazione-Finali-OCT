const contextPath = document.querySelector('meta[name="context-path"]').getAttribute('content').replace(/\/$/, '');

document.addEventListener('DOMContentLoaded', function() {
    const searchInput = document.getElementById('squadraSearch');
    const table = document.getElementById('rankingsTable');
    const tbody = table.querySelector('tbody');
    const headers = table.querySelectorAll('th[data-sort]');

    // Search functionality
    searchInput.addEventListener('input', function() {
        const searchTerm = this.value.toLowerCase();
        const rows = tbody.querySelectorAll('tr');

        rows.forEach(row => {
            const squadraName = row.querySelector('.squadra-name').textContent.toLowerCase();
            if (squadraName.includes(searchTerm)) {
                row.style.display = '';
            } else {
                row.style.display = 'none';
            }
        });
    });

    // Sorting functionality
    headers.forEach(header => {
        header.addEventListener('click', () => {
            const sortKey = header.getAttribute('data-sort');
            const currentOrder = header.getAttribute('data-order') || 'asc';
            const nextOrder = currentOrder === 'asc' ? 'desc' : 'asc';

            // Reset all headers
            headers.forEach(h => {
                h.removeAttribute('data-order');
                const icon = h.querySelector('i');
                if (icon) icon.className = 'fas fa-sort';
            });

            // Set current header
            header.setAttribute('data-order', nextOrder);
            const icon = header.querySelector('i');
            if (icon) icon.className = `fas fa-sort-${nextOrder === 'asc' ? 'up' : 'down'}`;

            const rows = Array.from(tbody.querySelectorAll('tr'));

            rows.sort((a, b) => {
                let valA = a.getAttribute(`data-${sortKey}`);
                let valB = b.getAttribute(`data-${sortKey}`);

                // Check if numeric
                if (!isNaN(valA) && !isNaN(valB)) {
                    valA = parseFloat(valA);
                    valB = parseFloat(valB);
                } else {
                    valA = valA.toLowerCase();
                    valB = valB.toLowerCase();
                }

                if (valA < valB) return nextOrder === 'asc' ? -1 : 1;
                if (valA > valB) return nextOrder === 'asc' ? 1 : -1;
                return 0;
            });

            // Re-append rows
            rows.forEach(row => tbody.appendChild(row));
        });
    });
});

function deleteVoto(button) {
    const squadraId = button.getAttribute('data-squadra');
    const squadraNome = button.getAttribute('data-squadra-nome');
    const giudice = button.getAttribute('data-giudice');
    
    // Determine endpoint based on current path
    const path = window.location.pathname;
    let endpoint = '';
    if (path.includes('prova-talento')) {
        endpoint = contextPath + '/admin/prova-talento/remove';
    } else if (path.includes('parlateci-di')) {
        endpoint = contextPath + '/admin/parlateci-di/remove';
    }

    if (confirm(`Sei sicuro di voler eliminare il voto del giudice ${giudice} per la squadra ${squadraNome}? Questa operazione non può essere annullata.`)) {
        const formData = new FormData();
        formData.append('squadra', squadraId);
        formData.append('giudice', giudice);

        fetch(endpoint, {
            method: 'POST',
            body: formData
        }).then(response => {
            if (response.ok) {
                window.location.reload();
            } else {
                alert('Si è verificato un errore durante l\'eliminazione del voto.');
            }
        }).catch(error => {
            console.error('Error:', error);
            alert('Errore di connessione. Impossibile eliminare il voto.');
        });
    }
}

function deleteIng(button) {
    const squadraId = button.getAttribute('data-squadra');
    const squadraNome = button.getAttribute('data-squadra-nome');
    const giudice = button.getAttribute('data-giudice');

    if (confirm(`Sei sicuro di voler eliminare il bonus inglese del giudice ${giudice} per la squadra ${squadraNome}? Questa operazione non può essere annullata.`)) {
        const formData = new FormData();
        formData.append('squadra', squadraId);
        formData.append('giudice', giudice);

        fetch(contextPath + '/admin/parlateci-di/remove-ing', {
            method: 'POST',
            body: formData
        }).then(response => {
            if (response.ok) {
                window.location.reload();
            } else {
                alert('Si è verificato un errore durante l\'eliminazione del bonus inglese.');
            }
        }).catch(error => {
            console.error('Error:', error);
            alert('Errore di connessione. Impossibile eliminare il bonus.');
        });
    }
}

function addStaffetta(button) {
    const squadraId = button.getAttribute('data-squadra');
    const squadraNome = button.getAttribute('data-squadra-nome');
    const votoInput = document.getElementById('voto-' + squadraId);
    const voto = votoInput.value;

    if (!voto || parseInt(voto) < 0 || parseInt(voto) > 9) {
        alert('Inserire un voto valido da 0 a 9');
        return;
    }

    if (confirm(`Sei sicuro di voler assegnare il voto ${voto} alla squadra ${squadraNome} per la staffetta?`)) {
        const formData = new FormData();
        formData.append('squadra', squadraId);
        formData.append('voto', voto);

        fetch(contextPath + '/admin/staffetta/add', {
            method: 'POST',
            body: formData
        }).then(response => {
            if (response.ok) {
                window.location.reload();
            } else {
                alert('Si è verificato un errore durante l\'aggiunta del voto.');
            }
        }).catch(error => {
            console.error('Error:', error);
            alert('Errore di connessione. Impossibile aggiungere il voto.');
        });
    }
}

function deleteStaffetta(button) {
    const squadraId = button.getAttribute('data-squadra');
    const squadraNome = button.getAttribute('data-squadra-nome');

    if (confirm(`Sei sicuro di voler eliminare il voto della staffetta per la squadra ${squadraNome}?`)) {
        const formData = new FormData();
        formData.append('squadra', squadraId);

        fetch(contextPath + '/admin/staffetta/remove', {
            method: 'POST',
            body: formData
        }).then(response => {
            if (response.ok) {
                window.location.reload();
            } else {
                alert('Si è verificato un errore durante l\'eliminazione del voto.');
            }
        }).catch(error => {
            console.error('Error:', error);
            alert('Errore di connessione. Impossibile eliminare il voto.');
        });
    }
}