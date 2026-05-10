const contextPath = document.querySelector('meta[name="context-path"]').getAttribute('content').replace(/\/$/, '');

function changeBattleMode() {
    document.getElementById('modeModal').style.display = 'flex';
}

function closeModeModal() {
    document.getElementById('modeModal').style.display = 'none';
}

function deleteVoto(btn) {
    const ragazzoId = btn.getAttribute('data-ragazzo');
    const ragazzoNome = btn.getAttribute('data-ragazzo-nome');
    const giudice = btn.getAttribute('data-giudice');
    
    const modal = document.getElementById('deleteModal');
    const modalMsg = document.getElementById('modalMsg');
    const confirmBtn = document.getElementById('confirmDelete');
    
    modalMsg.innerText = `Vuoi eliminare definitivamente il voto di ${giudice} per ${ragazzoNome}?`;
    modal.style.display = 'flex';
    
    confirmBtn.onclick = function() {
        const formData = new FormData();
        formData.append('ragazzo', ragazzoId);
        formData.append('giudice', giudice);
        
        fetch(contextPath + '/admin/finale-battle/remove', {
            method: 'POST',
            body: formData
        }).then(response => {
            if (response.ok) {
                window.location.reload();
            } else {
                alert('Errore durante l\'eliminazione del voto.');
            }
        }).catch(err => {
            console.error(err);
            alert('Errore di connessione.');
        });
    };
}

function closeModal() {
    document.getElementById('deleteModal').style.display = 'none';
}

document.addEventListener('DOMContentLoaded', function() {
    const confirmModeBtn = document.getElementById('confirmMode');
    if (confirmModeBtn) {
        confirmModeBtn.addEventListener('click', function() {
            fetch(contextPath + '/admin/finale-battle/change-mode', {
                method: 'POST'
            }).then(response => {
                if (response.ok) {
                    window.location.reload();
                } else {
                    alert('Errore durante il cambio modalità.');
                }
            }).catch(err => {
                console.error(err);
                alert('Errore di connessione.');
            });
        });
    }
});
