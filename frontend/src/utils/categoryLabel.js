// Turns an enum name into a label: 'GOING_OUT' -> 'Going Out'
export const categoryLabel = (name) => name
    .toLowerCase()
    .split('_')
    .map(word => word.charAt(0).toUpperCase() + word.slice(1))
    .join(' ');
