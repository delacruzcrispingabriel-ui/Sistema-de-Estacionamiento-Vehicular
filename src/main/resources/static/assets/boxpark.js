const entry = document.querySelector('[data-entry-form]');
if (entry) {
    const vehicle = entry.elements.vehicle;
    const spot = entry.elements.spot;
    const filter = () => {
        const type = vehicle.selectedOptions[0]?.dataset.type;
        for (const option of spot.options) {
            const size = option.dataset.size;
            const fits = !size || !type || (type === 'Moto' ? size === 'MOTO'
                : ['Miniván', 'Camioneta'].includes(type) ? size === 'AMPLIA' : size !== 'MOTO');
            option.hidden = !fits;
            option.disabled = !fits;
            if (!fits && option.selected) {
                spot.value = '';
            }
        }
    };
    vehicle.addEventListener('change', filter);
    filter();
}
document.querySelector('[data-print]')?.addEventListener('click', () => window.print());
