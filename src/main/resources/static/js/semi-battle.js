const contextPath = document.querySelector('meta[name="context-path"]').getAttribute('content').replace(/\/$/, '');

document.addEventListener('DOMContentLoaded', function() {
    const selectionStep = document.getElementById('selectionStep');
    const votingStep = document.getElementById('votingStep');
    const votingForm = document.getElementById('votingForm');
    const rangeInputs = document.querySelectorAll('input[type="range"]');
    
    const squadraSearch = document.getElementById('squadraSearch');
    const squadraCards = document.querySelectorAll('.squadra-card');
    const squadraGrid = document.getElementById('squadraGrid');
    
    const selectedSquadraIdInput = document.getElementById('selectedSquadraId');
    const selectedSquadraDisplay = document.getElementById('selectedSquadraDisplay');
    const backToSelectionBtn = document.getElementById('backToSelection');
    
    const historyModalOverlay = document.getElementById('historyModalOverlay');
    const openHistoryBtn = document.getElementById('openHistory');
    const closeHistoryBtn = document.getElementById('closeHistory');
    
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

    // Filtering logic
    function filterSquadre() {
        const searchTerm = squadraSearch.value.toLowerCase();
        let visibleCount = 0;

        squadraCards.forEach(card => {
            const nome = card.getAttribute('data-nome').toLowerCase();
            const matchesSearch = nome.includes(searchTerm);

            if (matchesSearch) {
                card.style.display = 'flex';
                visibleCount++;
            } else {
                card.style.display = 'none';
            }
        });

        // Handle empty state for filtering
        const existingNoResults = document.getElementById('noResultsMessage');
        if (visibleCount === 0 && (searchTerm !== '')) {
            if (!existingNoResults) {
                const msg = document.createElement('div');
                msg.id = 'noResultsMessage';
                msg.style.textAlign = 'center';
                msg.style.padding = '20px';
                msg.style.gridColumn = '1 / -1';
                msg.innerHTML = '<p style="color: var(--text-muted);">Nessun risultato trovato.</p>';
                squadraGrid.appendChild(msg);
            }
        } else if (existingNoResults) {
            existingNoResults.remove();
        }
    }

    if (squadraSearch) {
        squadraSearch.addEventListener('input', filterSquadre);
    }

    // Initialize filter
    filterSquadre();

    // Selection
    squadraCards.forEach(card => {
        card.addEventListener('click', function() {
            const id = this.getAttribute('data-id');
            const nome = this.getAttribute('data-nome');
            
            selectedSquadraIdInput.value = id;
            selectedSquadraDisplay.textContent = nome;
            
            // Switch to voting step
            selectionStep.style.display = 'none';
            votingStep.style.display = 'block';
            
            // Scroll to top of voting container
            window.scrollTo({ top: 0, behavior: 'smooth' });
        });
    });

    if (backToSelectionBtn) {
        backToSelectionBtn.addEventListener('click', function() {
            selectionStep.style.display = 'block';
            votingStep.style.display = 'none';
        });
    }

    // History Modal
    if (openHistoryBtn) {
        openHistoryBtn.addEventListener('click', function() {
            historyModalOverlay.classList.add('active');
        });
    }

    if (closeHistoryBtn) {
        closeHistoryBtn.addEventListener('click', function() {
            historyModalOverlay.classList.remove('active');
        });
    }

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
                const name = card.querySelector('.metric-name').textContent;
                const value = card.querySelector('input[type="range"]').value;
                voteData.scores.push({ name, value });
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

    // Modal functions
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
            nameLabel.innerHTML = `<i class="fas fa-user"></i> ${voteData.name}`;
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
    
    // Close modals on click outside
    [modalOverlay, historyModalOverlay].forEach(overlay => {
        if (overlay) {
            overlay.addEventListener('click', function(e) {
                if (e.target === overlay) {
                    overlay.classList.remove('active');
                }
            });
        }
    });
});
