const contextPath = document.querySelector('meta[name="context-path"]').getAttribute('content').replace(/\/$/, '');

function toggleDay(element) {
    const squadraId = element.getAttribute('data-id');
    const squadraNome = element.getAttribute('data-nome');
    
    if (confirm(`Sei sicuro di voler cambiare i giorni di esecuzione per la squadra ${squadraNome}? \n\nParlateci Di e Prova Talento verranno invertiti tra Giorno 1 e Giorno 2.`)) {
        const formData = new FormData();
        formData.append('squadra', squadraId);

        fetch(contextPath + '/admin/gestione-squadre/change-day', {
            method: 'POST',
            body: formData
        }).then(response => {
            if (response.ok) {
                window.location.reload();
            } else {
                alert('Errore durante il cambio del giorno.');
                element.checked = !element.checked; // Revert UI
            }
        }).catch(error => {
            console.error('Error:', error);
            alert('Errore di connessione.');
            element.checked = !element.checked; // Revert UI
        });
    } else {
        element.checked = !element.checked; // Revert UI
    }
}

document.addEventListener('DOMContentLoaded', function() {
    const searchInput = document.getElementById('squadraSearch');
    if (searchInput) {
        searchInput.addEventListener('input', function() {
            const searchTerm = this.value.toLowerCase();
            const rows = document.querySelectorAll('.squadra-row');
            
            rows.forEach(row => {
                const squadraNome = row.querySelector('.squadra-name').textContent.toLowerCase();
                if (squadraNome.includes(searchTerm)) {
                    row.style.display = '';
                } else {
                    row.style.display = 'none';
                }
            });
        });
    }
});

function addSquadra() {
    const nomeInput = document.getElementById('newSquadraNome');
    const nome = nomeInput.value.trim();
    if (!nome) {
        alert('Inserisci il nome della squadra.');
        return;
    }

    const formData = new FormData();
    formData.append('squadra', nome);

    fetch(contextPath + '/admin/gestione-squadre/add-squadra', {
        method: 'POST',
        body: formData
    }).then(response => {
        if (response.ok) {
            window.location.reload();
        } else {
            alert('Errore durante l\'aggiunta della squadra.');
        }
    });
}

function addSquadreBulk() {
    const input = document.getElementById('bulkSquadreNomi');
    const value = input.value.trim();
    if (!value) {
        alert('Inserisci i nomi delle squadre separati da virgola.');
        return;
    }

    // Split by comma and clean spaces
    const squadreArray = value.split(',').map(s => s.trim()).filter(s => s !== '');
    
    if (squadreArray.length === 0) {
        alert('Formato non valido.');
        return;
    }

    const formData = new FormData();
    squadreArray.forEach(s => formData.append('squadre', s));

    fetch(contextPath + '/admin/gestione-squadre/add-squadre', {
        method: 'POST',
        body: formData
    }).then(response => {
        if (response.ok) {
            window.location.reload();
        } else {
            alert('Errore durante l\'aggiunta massiva.');
        }
    }).catch(error => {
        console.error('Error:', error);
        alert('Errore di connessione.');
    });
}

function removeSquadra(element) {
    const squadraId = element.getAttribute('data-id');
    const squadraNome = element.getAttribute('data-nome');

    if (confirm(`Sei sicuro di voler ELIMINARE DEFINITIVAMENTE la squadra ${squadraNome} e tutti i suoi voti?`)) {
        const formData = new FormData();
        formData.append('squadra', squadraId);

        fetch(contextPath + '/admin/gestione-squadre/remove-squadra', {
            method: 'POST',
            body: formData
        }).then(response => {
            if (response.ok) {
                window.location.reload();
            } else {
                alert('Errore durante l\'eliminazione.');
            }
        });
    }
}

function removeAllSquadre() {
    if (confirm("Sei SICURO di voler eliminare TUTTE le squadre? Questa azione è irreversibile!")) {
        if (confirm("ATTENZIONE: Verranno eliminati anche TUTTI i voti associati a ogni squadra. Confermi ancora?")) {
            if (confirm("ULTIMA CONFERMA: Sei assolutamente certo di voler procedere con l'eliminazione totale del database squadre?")) {
                fetch(contextPath + '/admin/remove-all-squadre', {
                    method: 'POST'
                }).then(response => {
                    if (response.ok) {
                        window.location.reload();
                    } else {
                        alert('Errore durante l\'eliminazione totale.');
                    }
                }).catch(error => {
                    console.error('Error:', error);
                    alert('Errore di connessione.');
                });
            }
        }
    }
}

function updateCsvFileName(input) {
    const label = document.getElementById('csvFileName');
    if (input.files.length > 0) {
        label.textContent = input.files[0].name;
    } else {
        label.textContent = 'Scegli un file CSV...';
    }
}

function addSquadreCSV() {
    const fileInput = document.getElementById('csvFileInput');

    if (!fileInput.files || fileInput.files.length === 0) {
        alert('Seleziona un file CSV prima di procedere.');
        return;
    }

    const formData = new FormData();
    formData.append('file', fileInput.files[0]);

    fetch(contextPath + '/admin/gestione-squadre/add-squadre-csv', {
        method: 'POST',
        body: formData
    }).then(response => {
        if (response.ok) {
            window.location.reload();
        } else {
            alert('Errore durante l\'importazione del file CSV.');
        }
    }).catch(error => {
        console.error('Error:', error);
        alert('Errore di connessione.');
    });
}
