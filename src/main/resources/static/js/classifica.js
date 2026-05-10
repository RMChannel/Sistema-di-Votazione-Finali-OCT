document.addEventListener('DOMContentLoaded', () => {
    const table = document.getElementById('classificaTable');
    const headers = table.querySelectorAll('th');
    const tableBody = table.querySelector('tbody');
    const rows = tableBody.querySelectorAll('tr');

    headers.forEach((header, index) => {
        if (index === 0) return; // Skip Pos. column
        header.addEventListener('click', () => {
            const isAscending = header.classList.contains('sort-asc');
            const direction = isAscending ? -1 : 1;

            // Reset headers
            headers.forEach(h => {
                h.classList.remove('sort-asc', 'sort-desc');
                const icon = h.querySelector('i');
                if (icon) icon.className = 'fas fa-sort';
            });

            header.classList.add(isAscending ? 'sort-desc' : 'sort-asc');
            const icon = header.querySelector('i');
            if (icon) icon.className = isAscending ? 'fas fa-sort-down' : 'fas fa-sort-up';

            const sortedRows = Array.from(rows).sort((a, b) => {
                const aColText = a.querySelector(`td:nth-child(${index + 1})`).textContent.trim().replace(',', '.');
                const bColText = b.querySelector(`td:nth-child(${index + 1})`).textContent.trim().replace(',', '.');

                const aColValue = isNaN(aColText) ? aColText.toLowerCase() : parseFloat(aColText);
                const bColValue = isNaN(bColText) ? bColText.toLowerCase() : parseFloat(bColText);

                if (aColValue < bColValue) return -1 * direction;
                if (aColValue > bColValue) return 1 * direction;
                return 0;
            });

            tableBody.append(...sortedRows);
        });
    });
});
