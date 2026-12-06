// Lista akcji w sidebarze. Nowy endpoint = nowy wpis tutaj.
//   inputs: 1 albo 2 pola wejściowe (2 = np. diff, pola jedno nad drugim)
//   properties: czy pokazać pole z listą pól (filtry)
//   body: buduje treść żądania z wpisanego tekstu
//
// JSON od użytkownika jest wklejany do body jako tekst, bez JSON.parse,
// żeby nie zgubić precyzji liczb ani zduplikowanych kluczy (backend je odrzuca).
const ACTIONS = [
    {
        id: 'minimize',
        label: 'Minify',
        url: '/api/minimize',
        inputs: 1,
        body: (a) => a,
    },
    {
        id: 'filter-include',
        label: 'Filtr: zostaw pola',
        url: '/api/filter/include',
        inputs: 1,
        properties: true,
        body: (a, b, props) => '{"data":' + a + ',"properties":' + JSON.stringify(props) + '}',
    },
    {
        id: 'filter-exclude',
        label: 'Filtr: usuń pola',
        url: '/api/filter/exclude',
        inputs: 1,
        properties: true,
        body: (a, b, props) => '{"data":' + a + ',"properties":' + JSON.stringify(props) + '}',
    },
];

const el = (id) => document.getElementById(id);
let current = ACTIONS[0];

function renderSidebar() {
    const list = el('actions');
    for (const action of ACTIONS) {
        const button = document.createElement('button');
        button.textContent = action.label;
        button.title = 'POST ' + action.url;
        button.dataset.id = action.id;
        button.addEventListener('click', () => select(action));
        const item = document.createElement('li');
        item.appendChild(button);
        list.appendChild(item);
    }
}

function select(action) {
    current = action;
    for (const button of el('actions').querySelectorAll('button')) {
        button.classList.toggle('active', button.dataset.id === action.id);
    }
    el('action-title').textContent = action.label + ' (POST ' + action.url + ')';
    el('input-field-2').hidden = action.inputs < 2;
    el('input-label-1').textContent = action.inputs < 2 ? 'Dane wejściowe' : 'Pierwszy JSON';
    el('properties-field').hidden = !action.properties;
    el('output').value = '';
}

function parseProperties(text) {
    return text.split(',').map((p) => p.trim()).filter((p) => p.length > 0);
}

async function run() {
    const body = current.body(el('input-1').value, el('input-2').value, parseProperties(el('properties').value));
    const output = el('output');
    output.value = '...';
    try {
        const response = await fetch(current.url, {
            method: 'POST',
            headers: { 'Content-Type': 'application/json' },
            body: body,
        });
        const text = await response.text();
        output.value = response.ok ? text : 'Błąd ' + response.status + ': ' + errorMessage(text);
    } catch (e) {
        output.value = 'Brak połączenia z API: ' + e.message;
    }
}

function errorMessage(text) {
    try {
        const error = JSON.parse(text);
        return error.message || error.error || text;
    } catch (e) {
        return text;
    }
}

renderSidebar();
select(current);
el('run').addEventListener('click', run);
