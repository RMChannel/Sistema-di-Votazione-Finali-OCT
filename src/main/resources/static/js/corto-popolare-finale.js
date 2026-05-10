const contextPath = document.querySelector('meta[name="context-path"]').getAttribute('content').replace(/\/$/, '');

document.addEventListener('DOMContentLoaded', function() {
    const votingForm = document.getElementById('votingForm');

    const modalOverlay = document.getElementById('modalOverlay');
    const closeModalBtn = document.getElementById('closeModal');

    // Form submission
    if (votingForm) {
        votingForm.addEventListener('submit', function(e) {
            e.preventDefault();
            
            const submitBtn = votingForm.querySelector('.btn-submit');
            
            // Disable button
            submitBtn.disabled = true;
            submitBtn.innerHTML = '<i class="fas fa-spinner fa-spin"></i> Invio in corso...';

            const formData = new FormData(votingForm);

            fetch(votingForm.getAttribute('action'), {
                method: 'POST',
                body: formData
            })
            .then(response => {
                if (response.ok) {
                    showModal('success', 'Votazione Salvata', 'Tutti i tuoi voti sono stati registrati con successo.');
                    setTimeout(() => {
                        window.location.href = contextPath + '/corto-popolare-finale';
                    }, 4000);
                } else {
                    showModal('error', 'Errore', 'Si è verificato un errore durante l\'invio dei voti. Potresti aver già votato.');
                    submitBtn.disabled = false;
                    submitBtn.innerHTML = '<i class="fas fa-paper-plane"></i> Invia Tutte le Votazioni Finali';
                }
            })
            .catch(error => {
                console.error('Error:', error);
                showModal('error', 'Errore di Rete', 'Impossibile connettersi al server. Controlla la tua connessione.');
                submitBtn.disabled = false;
                submitBtn.innerHTML = '<i class="fas fa-paper-plane"></i> Invia Tutte le Votazioni Finali';
            });
        });
    }

    function showModal(type, title, message) {
        const modal = document.querySelector('#modalOverlay .modal-content');
        const modalIcon = document.getElementById('modalIcon');
        const modalTitle = document.getElementById('modalTitle');
        const modalText = document.getElementById('modalText');
        const voteDetails = document.getElementById('voteDetails');

        modalOverlay.className = 'modal-overlay active';
        modal.parentElement.className = 'modal-overlay active modal-' + type;
        
        if (type === 'success') {
            modalIcon.className = 'fas fa-check-circle modal-icon';
        } else {
            modalIcon.className = 'fas fa-exclamation-triangle modal-icon';
        }
        
        modalTitle.textContent = title;
        modalText.textContent = message;
        voteDetails.classList.remove('active');
        voteDetails.innerHTML = '';
    }

    if (closeModalBtn) {
        closeModalBtn.addEventListener('click', function() {
            modalOverlay.classList.remove('active');
        });
    }
});
