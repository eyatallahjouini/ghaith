// Execute la collection Postman sans Postman ni newman (Node 18+ suffit, aucune installation).
// Utilisation :  node scripts\tester-postman.js [baseUrl] [statsUrl]
//   ex :         node scripts\tester-postman.js http://localhost:8080/ghaith http://localhost:8081
// Mini-imitation de l'objet "pm" de Postman : pm.test, pm.expect, pm.response, pm.collectionVariables.
const fs = require('fs');
const path = require('path');

const collection = JSON.parse(fs.readFileSync(path.join(__dirname, '..', 'postman', 'Ghaith.postman_collection.json'), 'utf8'));
const vars = {};
collection.variable.forEach(v => { vars[v.key] = v.value; });
if (process.argv[2]) vars.baseUrl = process.argv[2];
if (process.argv[3]) vars.statsUrl = process.argv[3];
const remplacer = s => (s || '').replace(/\{\{(\w+)\}\}/g, (_, k) => (vars[k] !== undefined ? vars[k] : ''));

function expect(reel) {
  const echec = msg => { throw new Error(msg); };
  const api = {
    eql: attendu => { if (JSON.stringify(reel) !== JSON.stringify(attendu)) echec(`attendu ${JSON.stringify(attendu)}, reçu ${JSON.stringify(reel)}`); },
    include: morceau => { if (!String(reel).includes(morceau)) echec(`"${reel}" ne contient pas "${morceau}"`); },
    an: type => verifierType(type), a: type => verifierType(type),
  };
  function verifierType(type) {
    const t = Array.isArray(reel) ? 'array' : (reel === null ? 'null' : typeof reel);
    if (t !== type) echec(`attendu un(e) ${type}, reçu ${t}`);
  }
  return { to: { eql: api.eql, include: api.include, be: { an: api.an, a: api.a } } };
}

async function executer() {
  let ok = 0, ko = 0;
  for (const dossier of collection.item) {
    console.log(`\n== ${dossier.name}`);
    for (const item of dossier.item) {
      const r = item.request;
      const auth = r.auth || dossier.auth || collection.auth;
      const entetes = {};
      (r.header || []).forEach(h => { entetes[h.key] = remplacer(h.value); });
      if (auth && auth.type === 'basic') {
        const val = k => remplacer(auth.basic.find(x => x.key === k).value);
        entetes.Authorization = 'Basic ' + Buffer.from(val('username') + ':' + val('password')).toString('base64');
      }
      const corps = r.body && r.body.raw ? remplacer(r.body.raw) : undefined;
      let rep, texte;
      try {
        rep = await fetch(remplacer(r.url.raw), { method: r.method, headers: entetes, body: corps, redirect: 'manual' });
        texte = await rep.text();
      } catch (e) {
        console.log(`  ✗ ${item.name} : serveur injoignable (${e.message})`); ko++; continue;
      }
      const pm = {
        test: (nom, fn) => {
          try { fn(); ok++; console.log(`  ✓ ${item.name} — ${nom}`); }
          catch (e) { ko++; console.log(`  ✗ ${item.name} — ${nom} : ${e.message}`); }
        },
        expect,
        collectionVariables: { set: (k, v) => { vars[k] = String(v); }, get: k => vars[k] },
        response: {
          code: rep.status,
          json: () => JSON.parse(texte),
          to: { have: {
            status: c => { if (rep.status !== c) throw new Error(`code ${rep.status} au lieu de ${c} — ${texte.slice(0, 160)}`); },
            header: h => { if (!rep.headers.get(h)) throw new Error(`en-tête ${h} absent`); },
          } },
        },
      };
      const scripts = (item.event || []).filter(e => e.listen === 'test').map(e => e.script.exec.join('\n'));
      for (const s of scripts) {
        try { new Function('pm', s)(pm); }
        catch (e) { ko++; console.log(`  ✗ ${item.name} — script : ${e.message}`); }
      }
    }
  }
  console.log(`\nRésultat : ${ok} assertion(s) réussie(s), ${ko} échec(s).`);
  process.exit(ko === 0 ? 0 : 1);
}
executer();
