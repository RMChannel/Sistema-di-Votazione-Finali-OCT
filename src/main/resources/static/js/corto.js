const contextPath = document.querySelector('meta[name="context-path"]').getAttribute('content').replace(/\/$/, '');

document.addEventListener('DOMContentLoaded', function() {
    const searchInput = document.getElementById('squadraSearch');
    const tableGiuria = document.getElementById('giuriaTable');
    const tablePopolare = document.getElementById('popolareTable');
    
    // Search functionality for both tables
    searchInput.addEventListener('input', function() {
        const searchTerm = this.value.toLowerCase();
        [tableGiuria, tablePopolare].forEach(table => {
            if (!table) return;
            const rows = table.querySelectorAll('tbody tr');
            rows.forEach(row => {
                const squadraName = row.querySelector('.squadra-name').textContent.toLowerCase();
                row.style.display = squadraName.includes(searchTerm) ? '' : 'none';
            });
        });
    });

    // Sorting functionality for both tables
    [tableGiuria, tablePopolare].forEach(table => {
        if (!table) return;
        const headers = table.querySelectorAll('th[data-sort]');
        const tbody = table.querySelector('tbody');

        headers.forEach(header => {
            header.addEventListener('click', () => {
                const sortKey = header.getAttribute('data-sort');
                const currentOrder = header.getAttribute('data-order') || 'asc';
                const nextOrder = currentOrder === 'asc' ? 'desc' : 'asc';

                headers.forEach(h => {
                    h.removeAttribute('data-order');
                    const icon = h.querySelector('i');
                    if (icon) icon.className = 'fas fa-sort';
                });

                header.setAttribute('data-order', nextOrder);
                const icon = header.querySelector('i');
                if (icon) icon.className = `fas fa-sort-${nextOrder === 'asc' ? 'up' : 'down'}`;

                const rows = Array.from(tbody.querySelectorAll('tr'));
                rows.sort((a, b) => {
                    let valA = a.getAttribute(`data-${sortKey}`);
                    let valB = b.getAttribute(`data-${sortKey}`);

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

                rows.forEach(row => tbody.appendChild(row));
            });
        });
    });

    // Podium Ranking Logic
    document.querySelectorAll('.day-ranking ul').forEach(ul => {
        const li = Array.from(ul.querySelectorAll('li'));
        
        // Sort by score descending
        li.sort((a, b) => {
            const scoreA = parseFloat(a.getAttribute('data-score')) || 0;
            const scoreB = parseFloat(b.getAttribute('data-score')) || 0;
            return scoreB - scoreA;
        });

        // Clear and append only top 3
        ul.innerHTML = '';
        const top3 = li.slice(0, 3);
        
        if (top3.length === 0) {
            const emptyMsg = document.createElement('li');
            emptyMsg.style.fontStyle = 'italic';
            emptyMsg.style.opacity = '0.6';
            emptyMsg.style.justifyContent = 'center';
            emptyMsg.textContent = 'Nessun voto registrato';
            ul.appendChild(emptyMsg);
        } else {
            top3.forEach((item, index) => {
                const rankSpan = item.querySelector('.rank');
                if (rankSpan) {
                    let icon = '';
                    if (index === 0) icon = '<i class="fas fa-medal" style="color: #fbbf24;"></i> ';
                    else if (index === 1) icon = '<i class="fas fa-medal" style="color: #94a3b8;"></i> ';
                    else if (index === 2) icon = '<i class="fas fa-medal" style="color: #b45309;"></i> ';
                    rankSpan.innerHTML = icon + (index + 1) + '°';
                }
                ul.appendChild(item);
            });
        }
    });

    // Modal Giuria logic
    const giuriaModal = document.getElementById('giuriaModal');
    const openGiuriaBtn = document.getElementById('openGiuriaModal');
    const closeGiuriaBtn = document.getElementById('closeGiuriaModal');

    if (openGiuriaBtn && giuriaModal) {
        openGiuriaBtn.addEventListener('click', () => {
            giuriaModal.classList.add('active');
            document.body.style.overflow = 'hidden'; // Prevent scroll
        });
    }

    if (closeGiuriaBtn && giuriaModal) {
        closeGiuriaBtn.addEventListener('click', () => {
            giuriaModal.classList.remove('active');
            document.body.style.overflow = '';
        });
    }

    // Close on click outside
    if (giuriaModal) {
        giuriaModal.addEventListener('click', (e) => {
            if (e.target === giuriaModal) {
                giuriaModal.classList.remove('active');
                document.body.style.overflow = '';
            }
        });
    }
});

// Sets the global voting day for judges
function setActiveDay(day) {
    if(!confirm(`Vuoi impostare il Giorno ${day} come ATTIVO per tutta la competizione? Tutti i nuovi voti popolari verranno registrati sotto questo giorno.`)) return;

    const formData = new FormData();
    formData.append('day', day);

    fetch(contextPath + '/admin/set-active-day', {
        method: 'POST',
        body: formData
    }).then(response => {
        if (response.ok) {
            window.location.reload();
        } else {
            alert('Errore durante l\'impostazione del giorno attivo.');
        }
    }).catch(error => {
        console.error('Error:', error);
        alert('Errore di connessione.');
    });
}

// Just changes what day we are looking at in the admin panel
function changeViewDay(day) {
    const url = new URL(window.location.href);
    url.searchParams.set('viewDay', day);
    window.location.href = url.toString();
}

function deleteVoto(button) {
    const squadraId = button.getAttribute('data-squadra');
    const squadraNome = button.getAttribute('data-squadra-nome');
    const giudice = button.getAttribute('data-giudice');
    const type = button.getAttribute('data-type'); // 'giuria' or 'popolare'
    
    let endpoint = type === 'giuria' ? contextPath + '/admin/corto/remove' : contextPath + '/admin/corto-popolare/remove';
    let label = type === 'giuria' ? 'giuria di qualità' : 'commissione popolare';

    if (confirm(`Sei sicuro di voler eliminare il voto di ${giudice} (${label}) per la squadra ${squadraNome}?`)) {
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
                alert('Errore durante l\'eliminazione del voto.');
            }
        }).catch(error => {
            console.error('Error:', error);
            alert('Errore di connessione.');
        });
    }
}
