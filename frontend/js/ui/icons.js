const PATHS = {
    clock: "M12 3a9 9 0 1 0 0 18a9 9 0 0 0 0-18zM12 7v5l3.5 2",
    calendar: "M4 6h16v14H4zM4 10h16M8 3v5M16 3v5",
    person: "M12 4a4 4 0 1 0 0 8a4 4 0 0 0 0-8zM4 21c1-4 4-6 8-6s7 2 8 6",
    team: "M9 5a3.5 3.5 0 1 0 0 7a3.5 3.5 0 0 0 0-7zM2 20c.8-3.5 3.4-5 7-5s6.2 1.5 7 5M16 5.5a3 3 0 0 1 0 6M18 15c2.2.6 3.5 2.3 4 5",
    code: "M4 4h6v6H4zM14 4h6v6h-6zM4 14h6v6H4zM14 14h2v2h-2zM18 18h2v2h-2zM18 14h2M14 20h1",
    schedule: "M4 5h16v15H4zM4 9h16M8 13h3M13 13h3M8 16.5h3",
    add: "M10 4a4 4 0 1 0 0 8a4 4 0 0 0 0-8zM3 21c.8-4 3.4-6 7-6c1.5 0 2.8.3 3.9 1M18 14v7M14.5 17.5h7",
    home: "M3 11l9-8l9 8M5 9.5V21h14V9.5M10 21v-6h4v6",
    building: "M5 21V4h10v17M15 9h4v12M3 21h18M8 8h4M8 12h4M8 16h4"
};

export function icon(name) {
    const namespace = "http://www.w3.org/2000/svg";
    const svg = document.createElementNS(namespace, "svg");
    const attributes = {viewBox: "0 0 24 24", fill: "none", stroke: "currentColor", "stroke-width": "1.8",
        "stroke-linecap": "round", "stroke-linejoin": "round", "aria-hidden": "true"};
    Object.entries(attributes).forEach(([key, value]) => svg.setAttribute(key, value));
    const path = document.createElementNS(namespace, "path");
    path.setAttribute("d", PATHS[name]);
    svg.append(path);
    return svg;
}
