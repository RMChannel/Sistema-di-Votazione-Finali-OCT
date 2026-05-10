let saveTimeouts = {};

document.addEventListener('DOMContentLoaded', () => {
    // Attach event listeners to all inputs for auto-save
    const tableBody = document.querySelector('#penalitaTable tbody');
    if (!tableBody) return;

    tableBody.querySelectorAll('input').forEach(input => {
        const row = input.closest('tr');
        if (!row) return;
        
        const squadraId = row.getAttribute('data-id');
        if (!squadraId) return;

        if (input.type === 'checkbox' || input.type === 'number') {
            input.addEventListener('change', () => {
                savePenalita(squadraId);
            });
        } else if (input.type === 'text') {
            input.addEventListener('input', () => {
                // Debounce text input
                if (saveTimeouts[squadraId]) {
                    clearTimeout(saveTimeouts[squadraId]);
                }
                saveTimeouts[squadraId] = setTimeout(() => {
                    savePenalita(squadraId);
                }, 1000);
            });
        }
    });
});

function filterSquadre() {
    const input = document.getElementById('squadraSearch');
    const filter = input.value.toLowerCase();
    const rows = document.querySelectorAll('.squadra-row');

    rows.forEach(row => {
        const name = row.querySelector('.squadra-name').textContent.toLowerCase();
        if (name.includes(filter)) {
            row.style.display = '';
        } else {
            row.style.display = 'none';
        }
    });
}

function sortTable(n) {
    const table = document.getElementById("penalitaTable");
    let rows, switching, i, x, y, shouldSwitch, dir, switchcount = 0;
    switching = true;
    dir = "asc";
    while (switching) {
        switching = false;
        rows = table.rows;
        for (i = 1; i < (rows.length - 1); i++) {
            shouldSwitch = false;
            x = rows[i].getElementsByTagName("TD")[n];
            y = rows[i + 1].getElementsByTagName("TD")[n];
            if (dir == "asc") {
                if (x.textContent.toLowerCase() > y.textContent.toLowerCase()) {
                    shouldSwitch = true;
                    break;
                }
            } else if (dir == "desc") {
                if (x.textContent.toLowerCase() < y.textContent.toLowerCase()) {
                    shouldSwitch = true;
                    break;
                }
            }
        }
        if (shouldSwitch) {
            rows[i].parentNode.insertBefore(rows[i + 1], rows[i]);
            switching = true;
            switchcount++;
        } else {
            if (switchcount == 0 && dir == "asc") {
                dir = "desc";
                switching = true;
            }
        }
    }
}

function showToast(message, type = 'info') {
    let toastContainer = document.getElementById('toast-container');
    if (!toastContainer) {
        toastContainer = document.createElement('div');
        toastContainer.id = 'toast-container';
        toastContainer.style.cssText = `
            position: fixed;
            bottom: 2rem;
            right: 2rem;
            z-index: 1000;
            display: flex;
            flex-direction: column;
            gap: 0.5rem;
        `;
        document.body.appendChild(toastContainer);
    }

    const toast = document.createElement('div');
    const backgroundColor = type === 'success' ? '#48bb78' : (type === 'error' ? '#f56565' : '#4299e1');
    
    toast.style.cssText = `
        background-color: ${backgroundColor};
        color: white;
        padding: 0.75rem 1.5rem;
        border-radius: 8px;
        box-shadow: 0 4px 6px rgba(0,0,0,0.1);
        display: flex;
        align-items: center;
        gap: 0.75rem;
        font-weight: 600;
        animation: slideIn 0.3s ease-out forwards;
    `;

    const icon = type === 'success' ? 'fa-check-circle' : (type === 'error' ? 'fa-exclamation-circle' : 'fa-spinner fa-spin');
    toast.innerHTML = `<i class="fas ${icon}"></i> <span>${message}</span>`;

    toastContainer.appendChild(toast);

    if (type !== 'loading') {
        setTimeout(() => {
            toast.style.animation = 'slideOut 0.3s ease-in forwards';
            setTimeout(() => toast.remove(), 300);
        }, 3000);
    }

    return toast;
}

// Add animations to document
const style = document.createElement('style');
style.textContent = `
    @keyframes slideIn {
        from { transform: translateX(100%); opacity: 0; }
        to { transform: translateX(0); opacity: 1; }
    }
    @keyframes slideOut {
        from { transform: translateX(0); opacity: 1; }
        to { transform: translateX(100%); opacity: 0; }
    }
`;
document.head.appendChild(style);

async function savePenalita(squadraId) {
    const contextPath = document.querySelector('meta[name="context-path"]').getAttribute('content');
    const penProvaTalento = document.getElementById(`penProvaTalento-${squadraId}`).checked;
    const penParlateciDi = document.getElementById(`penParlateciDi-${squadraId}`).checked;
    const penCortoInput = document.getElementById(`penCorto-${squadraId}`).value;
    const altroInput = document.getElementById(`altro-${squadraId}`).value;
    const motivazione = document.getElementById(`motivazione-${squadraId}`).value;

    const penCorto = penCortoInput === "" ? 0 : parseInt(penCortoInput);
    const altro = altroInput === "" ? 0 : parseInt(altroInput);

    const loadingToast = showToast('Salvataggio in corso...', 'loading');
    
    const formData = new URLSearchParams();
    formData.append('squadra', squadraId);
    formData.append('penProvaTalento', penProvaTalento);
    formData.append('penParlateciDi', penParlateciDi);
    formData.append('penCorto', penCorto);
    formData.append('altro', altro);
    formData.append('motivazione', motivazione);

    try {
        const response = await fetch(`${contextPath}admin/penalita/add`, {
            method: 'POST',
            headers: {
                'Content-Type': 'application/x-www-form-urlencoded',
            },
            body: formData.toString()
        });

        loadingToast.remove();

        if (response.ok) {
            // Recalculate total locally for immediate feedback
            let total = 0;
            if (penProvaTalento) total -= 10;
            if (penParlateciDi) total -= 5;
            total -= penCorto;
            total += altro;

            const totalSpan = document.getElementById(`totale-${squadraId}`);
            totalSpan.textContent = total;
            
            // Update style based on total
            if (total < 0) {
                totalSpan.classList.remove('score-total');
                totalSpan.classList.add('score-negative');
            } else {
                totalSpan.classList.remove('score-negative');
                totalSpan.classList.add('score-total');
            }

            // Visual feedback
            const row = document.getElementById(`penProvaTalento-${squadraId}`).closest('tr');
            row.style.backgroundColor = 'rgba(72, 187, 120, 0.1)';
            setTimeout(() => {
                row.style.backgroundColor = '';
            }, 1000);
            
            showToast('Penalità salvata con successo!', 'success');
        } else {
            showToast('Errore durante il salvataggio!', 'error');
        }
    } catch (error) {
        console.error('Error:', error);
        if (loadingToast) loadingToast.remove();
        showToast('Errore di rete!', 'error');
    }
}
