const form = document.getElementById('loanForm');
const button = document.getElementById('submitBtn');
const result = document.getElementById('result');
const tbody = document.getElementById('historyBody');

const dt = n => Number(n).toLocaleString('fr-FR') + ' DT';

// textContent (et non innerHTML) : évite l'injection de HTML via le nom
function element(tag, text, className) {
  const e = document.createElement(tag);
  e.textContent = text;
  if (className) e.className = className;
  return e;
}

function showDecision(r) {
  result.className = r.accepted ? 'accepted' : 'rejected';
  const civilite = r.sexe === 'F' ? 'Mme' : 'M.';
  result.replaceChildren(
      element('strong', `${civilite} ${r.prenom} ${r.nom} – Demande ${r.accepted ? 'ACCEPTÉE' : 'REFUSÉE'}.`),
      element('p', 'Raison : ' + r.reason),
      element('p', r.accepted ? `Mensualité indicative : ${dt(r.mensualite)}` : 'Aucune mensualité calculée pour une demande refusée.'),
      element('p', r.rateFallback
          ? 'Taux de change indisponible pour le moment.'
          : `Salaire équivalent : ${(r.salaire * r.exchangeRate).toFixed(2)} EUR (1 DT = ${r.exchangeRate} EUR).`)
  );
}

// Jauge : montant demandé par rapport à la limite renvoyée par le serveur
function showGauge(r) {
  if (!r.limit) return; // refus pour âge ou salaire : pas de limite calculée
  const gauge = element('div', '', 'gauge');
  const fill = element('span', '');
  fill.style.width = Math.min(100, r.montant / r.limit * 100) + '%';
  gauge.append(fill);
  result.append(element('p', `Montant ${dt(r.montant)} sur une limite de ${dt(r.limit)}`), gauge);
}

function showError(message) {
  result.className = 'rejected';
  result.textContent = message;
}

async function getJson(url, options) {
  const response = await fetch(url, options);
  const data = await response.json().catch(() => ({}));
  if (!response.ok) throw new Error(data.error || 'Erreur HTTP ' + response.status);
  return data;
}

async function loadHistory() {
  try {
    const [rows, stats] = await Promise.all([getJson('api/loan/history'), getJson('api/loan/stats')]);
    tbody.replaceChildren(...rows.map(r => {
      const tr = document.createElement('tr');
      tr.append(
          element('td', `${r.prenom} ${r.nom}`),
          element('td', r.typePret),
          element('td', r.dureeMois + ' mois'),
          element('td', dt(r.montant)),
          element('td', r.statut, r.accepted ? 'accepted' : 'rejected'),
          element('td', new Date(r.createdAt).toLocaleString('fr-FR'))
      );
      return tr;
    }));
    if (!rows.length) tbody.innerHTML = '<tr><td colspan="6">Aucune demande.</td></tr>';
    const tiles = [['Demandes', stats.total], ['Acceptées', stats.accepted],
      ['Refusées', stats.rejected], ["Taux d'acceptation", stats.acceptanceRate + ' %']];
    document.getElementById('stats').replaceChildren(...tiles.map(([label, value]) => {
      const tile = element('div', label, 'tile');
      tile.prepend(element('b', value));
      return tile;
    }));
    document.getElementById('barAccepted').style.width = stats.acceptanceRate + '%';
    document.getElementById('barRejected').style.width = (stats.total ? 100 - stats.acceptanceRate : 0) + '%';
  } catch (e) {
    tbody.innerHTML = '<tr><td colspan="6">Historique indisponible.</td></tr>';
  }
}

form.addEventListener('submit', async event => {
  event.preventDefault();
  const data = Object.fromEntries(new FormData(form));
  ['age', 'salaire', 'montant', 'dureeMois'].forEach(k => data[k] = Number(data[k]));

  button.disabled = true;
  button.textContent = 'Chargement...';
  try {
    const lastDecision = await getJson('api/loan/request', {
      method: 'POST',
      headers: { 'Content-Type': 'application/json' },
      body: JSON.stringify(data)
    });
    showDecision(lastDecision);
    showGauge(lastDecision);
    await loadHistory();
  } catch (e) {
    showError(e.message);
  } finally {
    button.disabled = false;
    button.textContent = 'Soumettre';
    document.getElementById('resultat').scrollIntoView();
    activate('resultat');
  }
});

loadHistory();

// Boutons d'exemple : remplissent le formulaire (âge, salaire, montant)
document.querySelectorAll('[data-demo]').forEach(b => b.addEventListener('click', () => {
  const [age, salaire, montant] = b.dataset.demo.split(',');
  const values = { nom: 'Fouleni', prenom: 'Flen', sexe: 'M', age, salaire, montant };
  Object.entries(values).forEach(([name, value]) => form.elements[name].value = value);
}));

// Menu : surligne la rubrique où l'on se trouve
function activate(id) {
  document.querySelectorAll('nav a').forEach(a => a.classList.toggle('active', a.getAttribute('href') === '#' + id));
}
document.querySelectorAll('nav a[href^="#"]').forEach(a =>
    a.addEventListener('click', () => activate(a.getAttribute('href').slice(1))));
document.querySelectorAll('main section').forEach(section => {
  section.addEventListener('click', () => activate(section.id));
  section.addEventListener('focusin', () => activate(section.id));
});
activate(location.hash.slice(1) || 'demande');