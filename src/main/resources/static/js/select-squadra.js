const contextPath = document.querySelector('meta[name="context-path"]').getAttribute('content').replace(/\/$/, '');

document.addEventListener('DOMContentLoaded', function() {
    const searchInput = document.getElementById('squadraSearch');
    const squadraCards = document.querySelectorAll('.squadra-card');
    const votingForm = document.getElementById('votingForm');
    const selectedSquadraIdInput = document.getElementById('selectedSquadraId');
    const selectedSquadraDisplay = document.getElementById('selectedSquadraDisplay');
    const rangeInputs = document.querySelectorAll('input[type="range"]');
    const modalOverlay = document.getElementById('modalOverlay');
    const closeModalBtn = document.getElementById('closeModal');
    const totalScoreDisplay = document.getElementById('totalScoreDisplay');
    
    function updateTotalScore() {
        if (!totalScoreDisplay) return;
        let total = 0;
        rangeInputs.forEach(input => {
            total += parseFloat(input.value);
        });
        totalScoreDisplay.textContent = total % 1 === 0 ? total : total.toFixed(1);
    }

    // Update metric displays and total
    rangeInputs.forEach(input => {
        const displayId = 'display-' + input.name;
        const display = document.getElementById(displayId);
        
        input.addEventListener('input', function() {
            if (display) {
                display.textContent = this.value;
            }
            updateTotalScore();
        });
    });

    // Initial total calculation
    updateTotalScore();

    const dayButtons = document.querySelectorAll('.day-btn');
    let currentDay = 'true'; // Default to Giorno 1

    function filterSquadre() {
        const searchTerm = searchInput ? searchInput.value.toLowerCase() : '';
        let visibleCount = 0;
        
        squadraCards.forEach(card => {
            const nome = card.getAttribute('data-nome').toLowerCase();
            const giorno = card.getAttribute('data-giorno');
            
            const matchesSearch = !searchTerm || nome.includes(searchTerm);
            const matchesDay = !dayButtons.length || giorno === currentDay;
            
            const isVisible = matchesSearch && matchesDay;
            card.style.display = isVisible ? 'flex' : 'none';
            if (isVisible) visibleCount++;
        });

        // Handle empty state
        let emptyMsg = document.getElementById('noResultsMessage');
        const squadGrid = document.getElementById('squadraGrid');
        if (visibleCount === 0) {
            if (!emptyMsg && squadGrid) {
                emptyMsg = document.createElement('div');
                emptyMsg.id = 'noResultsMessage';
                emptyMsg.style.textAlign = 'center';
                emptyMsg.style.padding = '20px';
                emptyMsg.style.gridColumn = '1 / -1';
                emptyMsg.innerHTML = '<p style="color: var(--text-muted);">Nessuna squadra trovata.</p>';
                squadGrid.appendChild(emptyMsg);
            }
        } else if (emptyMsg) {
            emptyMsg.remove();
        }
    }

    // Day Selector logic
    dayButtons.forEach(btn => {
        btn.addEventListener('click', function() {
            dayButtons.forEach(b => b.classList.remove('active'));
            this.classList.add('active');
            currentDay = this.getAttribute('data-day');
            filterSquadre();
        });
    });

    // Initial filter
    filterSquadre();

    // Search/Filter logic
    if (searchInput) {
        searchInput.addEventListener('input', filterSquadre);
    }

    // Selection
    squadraCards.forEach(card => {
        card.addEventListener('click', function() {
            const id = this.getAttribute('data-id');
            const nome = this.getAttribute('data-nome');
            
            selectedSquadraIdInput.value = id;
            selectedSquadraDisplay.textContent = nome;
            
            // Switch steps
            document.getElementById('selectionStep').style.display = 'none';
            document.getElementById('votingStep').style.display = 'block';
            
            // Scroll to top
            window.scrollTo({ top: 0, behavior: 'smooth' });
        });
    });

    document.getElementById('backToSelection')?.addEventListener('click', function() {
        document.getElementById('selectionStep').style.display = 'block';
        document.getElementById('votingStep').style.display = 'none';
    });

    // Form submission
    if (votingForm) {
        votingForm.addEventListener('submit', function(e) {
            e.preventDefault();
            
            const submitBtn = votingForm.querySelector('.btn-submit');
            const originalBtnContent = submitBtn.innerHTML;
            
            submitBtn.disabled = true;
            submitBtn.innerHTML = '<i class="fas fa-spinner fa-spin"></i> Invio in corso...';
            
            const formData = new FormData(votingForm);
            const url = votingForm.getAttribute('action');

            // Collect vote data for confirmation
            const voteData = {
                name: selectedSquadraDisplay.textContent,
                scores: []
            };

            const metricCards = document.querySelectorAll('.metric-card');
            metricCards.forEach(card => {
                const nameEl = card.querySelector('.metric-name');
                const inputEl = card.querySelector('input[type="range"]');
                if (nameEl && inputEl) {
                    const name = nameEl.textContent;
                    const value = inputEl.value;
                    voteData.scores.push({ name, value });
                }
            });

            fetch(url, {
                method: 'POST',
                body: formData
            })
            .then(response => {
                if (response.ok) {
                    showModal('success', 'Votazione Salvata', 'Il tuo voto è stato registrato con successo.', voteData);
                    setTimeout(() => {
                        window.location.reload(); 
                    }, 4000); // Increased time to allow reading
                } else {
                    showModal('error', 'Errore', 'Si è verificato un errore durante il salvataggio del voto. Riprova.');
                }
            })
            .catch(error => {
                console.error('Error:', error);
                showModal('error', 'Errore di Rete', 'Impossibile connettersi al server. Controlla la tua connessione.');
            })
            .finally(() => {
                submitBtn.disabled = false;
                submitBtn.innerHTML = originalBtnContent;
            });
        });
    }

    function showModal(type, title, message, voteData = null) {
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

        // Handle vote details
        if (type === 'success' && voteData) {
            voteDetails.innerHTML = '';
            voteDetails.classList.add('active');
            
            const nameLabel = document.createElement('span');
            nameLabel.className = 'voted-item-label';
            nameLabel.innerHTML = `<i class="fas fa-users"></i> ${voteData.name}`;
            voteDetails.appendChild(nameLabel);

            voteData.scores.forEach(score => {
                const row = document.createElement('div');
                row.className = 'vote-score-row';
                row.innerHTML = `
                    <span class="vote-score-name">${score.name}</span>
                    <span class="vote-score-value">${score.value}</span>
                `;
                voteDetails.appendChild(row);
            });
        } else {
            voteDetails.classList.remove('active');
            voteDetails.innerHTML = '';
        }
    }

    if (closeModalBtn) {
        closeModalBtn.addEventListener('click', function() {
            modalOverlay.classList.remove('active');
        });
    }

    // History Modal logic if needed
    const openHistoryBtn = document.getElementById('openHistory');
    const closeHistoryBtn = document.getElementById('closeHistory');
    const historyModalOverlay = document.getElementById('historyModalOverlay');

    if (openHistoryBtn && historyModalOverlay) {
        openHistoryBtn.addEventListener('click', () => historyModalOverlay.classList.add('active'));
    }
    if (closeHistoryBtn && historyModalOverlay) {
        closeHistoryBtn.addEventListener('click', () => historyModalOverlay.classList.remove('active'));
    }
});
