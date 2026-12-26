import {test} from "node:test";
import assert from "node:assert/strict";
import {pairsOf} from "../js/application/punches.js";
import {toCsv} from "../js/application/csv.js";
import {sectionsFor} from "../js/application/sections.js";

const punch = (type, occurredAt) => ({type, occurredAt});

test("punches are paired in entry and exit, newest first", () => {
    const pairs = pairsOf([
        punch("OUT", "2026-12-14T14:00:00Z"), punch("IN", "2026-12-14T17:00:00Z"), punch("IN", "2026-12-14T10:00:00Z")
    ]);

    assert.deepEqual(pairs.map(({entry, exit}) => [entry?.occurredAt, exit?.occurredAt]), [
        ["2026-12-14T17:00:00Z", undefined],
        ["2026-12-14T10:00:00Z", "2026-12-14T14:00:00Z"]
    ]);
});

test("an exit without entry stays on its own", () => {
    const [pair] = pairsOf([punch("OUT", "2026-12-14T06:00:00Z")]);

    assert.equal(pair.entry, null);
});

test("the CSV escapes semicolons and quotes", () => {
    assert.equal(toCsv([["Ana", "a;b", 'di "hola"']]), '\uFEFFAna;"a;b";"di ""hola"""\r\n');
});

test("each role sees its own menu", () => {
    const ids = role => sectionsFor(role).map(section => section.id);

    assert.deepEqual(ids("EMPLOYEE"), ["punch", "my-day", "my-schedule", "my-profile"]);
    assert.deepEqual(ids("MANAGER"), [...ids("EMPLOYEE"), "team", "summary", "clock-code"]);
    assert.deepEqual(ids("ADMIN"), [...ids("MANAGER"), "schedules", "members"]);
});
