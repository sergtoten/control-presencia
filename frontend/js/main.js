import {httpClient} from "./adapters/http/httpRequest.js";
import {httpAccounts} from "./adapters/http/httpAccounts.js";
import {httpOrganizations} from "./adapters/http/httpOrganizations.js";
import {httpPeople} from "./adapters/http/httpPeople.js";
import {httpSchedules} from "./adapters/http/httpSchedules.js";
import {httpPresence} from "./adapters/http/httpPresence.js";
import {httpClockCodes} from "./adapters/http/httpClockCodes.js";
import {httpPunching} from "./adapters/http/httpPunching.js";
import {desktopQrReader} from "./adapters/local/qrReader.js";
import {httpAnalytics} from "./adapters/http/httpAnalytics.js";
import {browserSessionStore} from "./adapters/browser/sessionStore.js";
import {sessionUseCases} from "./application/session.js";
import {sectionsFor} from "./application/sections.js";
import {peopleUseCases} from "./application/people.js";
import {peopleView} from "./ui/views/people.js";
import {schedulesView} from "./ui/views/schedules.js";
import {myDayView} from "./ui/views/myDay.js";
import {myScheduleView} from "./ui/views/mySchedule.js";
import {myProfileView} from "./ui/views/myProfile.js";
import {teamView} from "./ui/views/team.js";
import {clockCodeView} from "./ui/views/clockCode.js";
import {punchView} from "./ui/views/punch.js";
import {summaryView} from "./ui/views/summary.js";
import {loginView} from "./ui/views/login.js";
import {registerView} from "./ui/views/register.js";
import {organizationsView} from "./ui/views/organizations.js";
import {menuView, pendingSectionView} from "./ui/views/menu.js";

const store = browserSessionStore();
const http = httpClient(store);
const session = sessionUseCases(httpAccounts(http), store);
const organizations = httpOrganizations(http);
const people = peopleUseCases(httpPeople(http));
const schedules = httpSchedules(http);
const presence = httpPresence(http);
const codes = httpClockCodes(http);
const punching = httpPunching(http);
const qrReader = desktopQrReader();
const analytics = httpAnalytics(http);
const VIEWS = {
    summary: summaryView,
    punch: punchView,
    "my-day": myDayView, "my-schedule": myScheduleView, "my-profile": myProfileView,
    "clock-code": clockCodeView, team: teamView, members: peopleView, schedules: schedulesView
};
const root = document.getElementById("app");

let notice = null;

function navigate(hash, message = null) {
    notice = message;
    if (location.hash === hash) render();
    else location.hash = hash;
}

async function onSignOut() {
    await session.signOut().catch(() => {});
    navigate("#/login");
}

function onExpired() {
    session.forget();
    navigate("#/login", "Tu sesión ha caducado. Vuelve a entrar.");
}

function viewFor(route) {
    const current = session.current();
    if (!current) {
        return route === "#/register" ? registerView({session, navigate}) : loginView({session, navigate, notice});
    }
    const {organization} = current;
    if (!organization || route === "#/organizations") {
        return organizationsView({session, organizations, navigate, onSignOut, onExpired});
    }
    const section = sectionsFor(organization.role).find(option => route === `#/section/${option.id}`);
    if (!section) return menuView({organization, onSignOut});
    const view = VIEWS[section.id];
    return view
        ? view({organization, personId: current.personId, people, schedules, presence, codes, punching, qrReader, analytics, navigate, onSignOut, onExpired})
        : pendingSectionView({organization, onSignOut}, section);
}

function render() {
    root.replaceChildren(...[viewFor(location.hash)].flat());
    notice = null;
}

window.addEventListener("hashchange", render);
render();
