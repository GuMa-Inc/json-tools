// Actions listed in the sidebar. A new endpoint = a new entry here.
//   inputs: 1 or 2 input fields (2 = e.g. diff, fields stacked vertically)
//   properties: whether to show the field list input (filters)
//   body: builds the request body from the entered text
//   example / exampleProperties: sample input filled in when the action is selected
//
// The user's JSON is inserted into the body as text, without JSON.parse,
// so number precision and duplicate keys (which the backend rejects) are preserved.
const SAMPLE_USER = `{
  "id": 42,
  "name": "Jan Kowalski",
  "email": "jan@example.com",
  "password": "secret",
  "balance": 1234.50,
  "address": {
    "city": "Poznań",
    "street": "Piotrowo 3",
    "zip": "60-965"
  },
  "tags": ["admin", "beta"]
}`;

const ACTIONS = [
    {
        id: 'minimize',
        url: '/api/minimize',
        inputs: 1,
        body: (a) => a,
        example: [SAMPLE_USER],
    },
    {
        id: 'filter-include',
        url: '/api/filter/include',
        inputs: 1,
        properties: true,
        example: [SAMPLE_USER],
        exampleProperties: 'name, email, address.city',
        body: (a, b, props) => '{"data":' + a + ',"properties":' + JSON.stringify(props) + '}',
    },
    {
        id: 'filter-exclude',
        url: '/api/filter/exclude',
        inputs: 1,
        properties: true,
        example: [SAMPLE_USER],
        exampleProperties: 'password, address.zip',
        body: (a, b, props) => '{"data":' + a + ',"properties":' + JSON.stringify(props) + '}',
    },
];

const el = (id) => document.getElementById(id);
let current = ACTIONS[0];

function renderSidebar() {
    const list = el('actions');
    for (const action of ACTIONS) {
        const button = document.createElement('button');
        button.textContent = action.url.split('/').pop();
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
    el('action-title').textContent = 'POST ' + action.url;
    el('input-field-2').hidden = action.inputs < 2;
    el('input-label-1').textContent = action.inputs < 2 ? 'Input' : 'First JSON';
    el('properties-field').hidden = !action.properties;
    fillExample(el('input-1'), (action.example || [])[0]);
    fillExample(el('input-2'), (action.example || [])[1]);
    fillExample(el('properties'), action.exampleProperties);
    el('output').value = '';
    el('output').classList.remove('error');
}

// Replaces the field with the action's example, unless the user has typed their own data.
function fillExample(field, example) {
    if (field.value === '' || field.value === field.dataset.example) {
        field.value = example || '';
        field.dataset.example = field.value;
    }
}

function parseProperties(text) {
    return text.split(',').map((p) => p.trim()).filter((p) => p.length > 0);
}

async function run() {
    const body = current.body(el('input-1').value, el('input-2').value, parseProperties(el('properties').value));
    const output = el('output');
    const buttons = [el('run'), ...el('actions').querySelectorAll('button')];
    output.value = '...';
    output.classList.remove('error');
    for (const button of buttons) {
        button.disabled = true;
    }
    try {
        const response = await fetch(current.url, {
            method: 'POST',
            headers: { 'Content-Type': 'application/json' },
            body: body,
        });
        const text = await response.text();
        output.value = response.ok ? text : 'Error ' + response.status + ': ' + errorMessage(text);
        output.classList.toggle('error', !response.ok);
    } catch (e) {
        output.value = 'Could not reach the API: ' + e.message;
        output.classList.add('error');
    } finally {
        for (const button of buttons) {
            button.disabled = false;
        }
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
