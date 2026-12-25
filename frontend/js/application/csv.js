// CSV como lo abre Excel en español: separado por punto y coma, con marca UTF-8 para los acentos.
const cell = value => {
    const text = String(value);
    return /[";\r\n]/.test(text) ? `"${text.replaceAll('"', '""')}"` : text;
};

export const toCsv = rows => "\uFEFF" + rows.map(row => row.map(cell).join(";")).join("\r\n") + "\r\n";
