// Agrupa los fichajes de un día en parejas de entrada y salida, de la más reciente a la más antigua.
export function pairsOf(punches) {
    const pairs = [];
    for (const punch of [...punches].sort((a, b) => a.occurredAt.localeCompare(b.occurredAt))) {
        const open = pairs.at(-1);
        if (punch.type === "IN") pairs.push({entry: punch, exit: null});
        else if (open && !open.exit) open.exit = punch;
        else pairs.push({entry: null, exit: punch});
    }
    return pairs.reverse();
}
