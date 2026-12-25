// QR versión 1 (21×21), corrección M, máscara 0: suficiente para el código de fichaje, solo números.
const SIZE = 21;
const DATA_BYTES = 16;
const CHECK_BYTES = 10;
const FORMAT_BITS = "101010000010010";

const multiply = (a, b) => {
    let product = 0;
    for (let bit = 7; bit >= 0; bit--) {
        product = ((product << 1) ^ (product >>> 7) * 0x11d) ^ (((b >>> bit) & 1) * a);
    }
    return product & 0xff;
};

// Bytes de corrección Reed-Solomon.
function checkBytes(data) {
    let divisor = [1];
    for (let i = 0, root = 1; i < CHECK_BYTES; i++, root = multiply(root, 2)) {
        divisor = [...divisor, 0].map((value, index) => value ^ (index ? multiply(divisor[index - 1], root) : 0));
    }
    const rest = [...data, ...Array(CHECK_BYTES).fill(0)];
    for (let i = 0; i < data.length; i++) {
        const factor = rest[i];
        divisor.forEach((value, index) => rest[i + index] ^= multiply(value, factor));
    }
    return rest.slice(data.length);
}

function dataBytes(digits) {
    const binary = (value, length) => value.toString(2).padStart(length, "0");
    let bits = "0001" + binary(digits.length, 10);
    for (let i = 0; i < digits.length; i += 3) {
        const group = digits.slice(i, i + 3);
        bits += binary(Number(group), group.length * 3 + 1);
    }
    bits += "0000";
    bits = bits.padEnd(Math.ceil(bits.length / 8) * 8, "0");
    const bytes = bits.match(/.{8}/g).map(byte => parseInt(byte, 2));
    for (let pad = 0; bytes.length < DATA_BYTES; pad++) bytes.push(pad % 2 ? 0x11 : 0xec);
    return bytes;
}

// Matriz de booleanos (true = negro) de un texto de hasta 34 dígitos.
export function qrMatrix(digits) {
    const modules = Array.from({length: SIZE}, () => Array(SIZE).fill(null));
    const set = (row, column, dark) => {
        if (row >= 0 && row < SIZE && column >= 0 && column < SIZE) modules[row][column] = dark;
    };

    // Los tres cuadrados de las esquinas, con su margen blanco.
    for (const [top, left] of [[0, 0], [0, SIZE - 7], [SIZE - 7, 0]]) {
        for (let y = -1; y <= 7; y++) {
            for (let x = -1; x <= 7; x++) {
                const ring = Math.max(Math.abs(y - 3), Math.abs(x - 3));
                set(top + y, left + x, ring !== 2 && ring !== 4);
            }
        }
    }
    for (let i = 8; i < SIZE - 8; i++) {
        set(6, i, i % 2 === 0);
        set(i, 6, i % 2 === 0);
    }

    // Información de formato, repetida en dos sitios.
    const format = [...FORMAT_BITS].reverse().map(bit => bit === "1");
    format.forEach((dark, i) => {
        set(i < 6 ? i : i < 8 ? i + 1 : SIZE - 15 + i, 8, dark);
        set(8, i < 8 ? SIZE - 1 - i : i === 8 ? 7 : 14 - i, dark);
    });
    set(SIZE - 8, 8, true);

    // Datos en zigzag desde abajo a la derecha, saltando lo ya ocupado.
    const data = dataBytes(digits);
    const stream = [...data, ...checkBytes(data)].flatMap(byte => [...byte.toString(2).padStart(8, "0")].map(Number));
    let next = 0;
    let upwards = true;
    for (let right = SIZE - 1; right > 0; right -= 2) {
        if (right === 6) right = 5;
        for (let step = 0; step < SIZE; step++) {
            const row = upwards ? SIZE - 1 - step : step;
            for (const column of [right, right - 1]) {
                if (modules[row][column] !== null) continue;
                modules[row][column] = Boolean((stream[next++] ?? 0) ^ ((row + column) % 2 === 0));
            }
        }
        upwards = !upwards;
    }
    return modules;
}
