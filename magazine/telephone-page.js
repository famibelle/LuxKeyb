// La mise en page téléphone elle-même, en DOM pur : aucune dépendance, elle
// tourne aussi bien sous Playwright (telephone.js, pour fabriquer les images du
// site) que dans la WebView d'un téléphone, sur la page du site comme sur la
// page XHTML d'un EPUB, qui sont le même HTML.
//
//   Telephone.mettreEnPage(n, largeurMM, échelle)  refait la page n à cette largeur
//   Telephone.repli()                      remet en vue ce qui n'a pas pu se replier
//   Telephone.pageEntiere(largeur, hauteur, côté)  la page telle quelle, dans la fenêtre
//   Telephone.alertes()                    ce qui reste à regarder à l'œil
//
// Les règles et leurs raisons sont commentées dans le corps, et le mode d'emploi
// général est en tête de telephone.js.

window.Telephone = {

  /**
   * La largeur de l'écran en millimètres CSS, mesurée et non calculée.
   * Le rapport entre `mm` et pixel CSS vaut 96/25,4 sur un navigateur de
   * bureau, mais une WebView peut le prendre ailleurs : on pose donc une
   * règle de 100 mm et on la lit.
   *
   * Elle remet aussi la fenêtre d'affichage à la largeur de l'écran : une
   * page d'EPUB en pages fixes annonce `<meta viewport width=794>`, et la
   * page serait alors bâtie à la largeur d'un A4, donc montrée au tiers,
   * coupée sur la droite.
   */
  largeurEcranMM() {
    var m = document.querySelector('meta[name=viewport]');
    if (m) m.setAttribute('content', 'width=device-width, initial-scale=1');
    else {
      m = document.createElement('meta'); m.name = 'viewport';
      m.content = 'width=device-width, initial-scale=1';
      document.head.appendChild(m);
    }
    var regle = document.createElement('div');
    regle.style.cssText = 'width:100mm;height:0;position:absolute;left:-200mm;visibility:hidden';
    document.body.appendChild(regle);
    var parMM = regle.getBoundingClientRect().width / 100;
    regle.remove();
    return document.documentElement.clientWidth / (parMM || 3.7795);
  },

  mettreEnPage(n, LARG, echelle) {
    const FIXES = ['cx', 'fc', 'tel', 'pans', 'une', 'colonne', 'cartapp'];  // ne se replient pas
    const SAUTE = ['folio'];
    const pg = document.querySelectorAll('.page')[n - 1];
    const r = pg.getBoundingClientRect(), k = 210 / r.width;      // mm par px
    const mm = e => { const b = e.getBoundingClientRect();
      return { x: (b.left - r.left) * k, y: (b.top - r.top) * k, w: b.width * k, h: b.height * k }; };
    const enfants = [...pg.children];
    const cls = e => (e.getAttribute('class') || '').split(/\s+/);
    const grosDessin = e => [...e.querySelectorAll('svg,img')].some(d => {
      const z = mm(d); return z.w > 26 || z.h > 26; });   // sous 26 mm, c'est une vignette ou un flashcode
    const texte = e => !grosDessin(e) && !cls(e).some(c => FIXES.includes(c))
                       && (e.innerText || '').trim().length > 15;
    const items = [];
    const decors = [];
    let rang = 0, pleine = false;
    for (const e of enfants) {
      if (cls(e).some(c => SAUTE.includes(c))) { e.dataset.saute = 1; continue; }
      const z = mm(e);
      if (texte(e)) { e.dataset.texte = 1; items.push({ t: 'txt', el: e, n: rang++, ...z }); }
      else if (e.tagName.toLowerCase() === 'svg' && z.w > 0.95 * 210) e.dataset.calque = 1;  // illustration qui déborde
      else if (z.w * z.h >= 0.9 * 210 * 297) { e.dataset.calque = 1;   // pleine page : un fond,
        if ((e.innerText || '').trim().length > 50) pleine = true; }   // ou, s'il y est écrit, une composition comme une couverture
      else if (z.h > 150 && z.w < 105 && !(e.innerText || '').trim()) continue;  // colonne décorative : au mur sur papier, de trop sur l'écran
      else if ((z.w > 110 && z.h > 120 && e.children.length > 1) || (z.h < 2 && e.children.length)) {
        const descendre = (p) => { for (const f of p.children) {
          const y = mm(f);
          if (y.w * y.h >= 0.9 * 210 * 297) { f.dataset.calque = 1; continue; }   // un fond pleine page reste un fond
          if (y.h < 2 && f.children.length) descendre(f); else decors.push({ ...y, n: rang++ }); } };
        descendre(e);                                   // trop grand d'un bloc, ou simple enveloppe : ses pièces une à une
      }
      else if (z.w * z.h < 0.9 * 210 * 297) decors.push({ ...z, n: rang++ });
      else e.dataset.calque = 1;
    }
    // fusionner les décors qui se touchent
    const T = 8;   // un repère posé au bord d'un dessin en fait partie, même séparé de quelques millimètres
    const proche = (a, c) => a.x < c.x + c.w + T && c.x < a.x + a.w + T && a.y < c.y + c.h + T && c.y < a.y + a.h + T;
    let f = true;
    while (f) { f = false;
      for (let i = 0; i < decors.length && !f; i++) for (let j = i + 1; j < decors.length && !f; j++)
        if (proche(decors[i], decors[j])) {
          const a = decors[i], c = decors[j];
          const x = Math.min(a.x, c.x), y = Math.min(a.y, c.y);
          decors[i] = { x, y, w: Math.max(a.x + a.w, c.x + c.w) - x, h: Math.max(a.y + a.h, c.y + c.h) - y, n: Math.min(a.n, c.n) };
          decors.splice(j, 1); f = true;
        } }
    // un bloc de texte entièrement contenu dans une vue y reste, il n'est pas répété
    const dedans_de = (a, c) => a.x >= c.x - 1 && a.y >= c.y - 1 && a.x + a.w <= c.x + c.w + 1 && a.y + a.h <= c.y + c.h + 1;
    for (let i = items.length - 1; i >= 0; i--)
      if (decors.some(d => dedans_de(items[i], d))) { delete items[i].el.dataset.texte; items.splice(i, 1); }
    for (const d of decors)
      if (d.h > 2 && d.w > 2 && !(d.w < 20 && d.h < 20))   // une pastille seule n'est pas une vue : sa place est sur le dessin
        items.push({ t: 'img', ...d });
    items.sort((a, c) => a.n - c.n);   // l'ordre d'écriture de construire.py est l'ordre de lecture
    const couvert = items.reduce((t, i) => t + i.w * i.h, 0);
    if (pleine || (!items.some(i => i.t === 'txt') && couvert < 0.6 * 210 * 297)) {  // page toute en dessin, ou composition pleine page : la montrer entière
      items.length = 0; items.push({ t: 'img', x: 0, y: 0, w: 210, h: 297, n: 0 });
    }
    window.__plan = items.map(i => ({ t: i.t, x: +i.x.toFixed(1), y: +i.y.toFixed(1), w: +i.w.toFixed(1), h: +i.h.toFixed(1) }));

    // construire la page téléphone
    const hote = document.createElement('div'); hote.id = 'tel';
    const faireVue = (it) => {
      const B = 3;
      const bx = Math.max(0, it.x - B), by = Math.max(0, it.y - B);
      const vue = { x: bx, y: by, w: Math.min(210 - bx, it.w + 2 * B), h: it.h + 2 * B };
      const kk = LARG / vue.w;
      const cadre = document.createElement('div');
      cadre.className = 'vue';
      cadre.style.cssText = `width:${LARG}mm;height:${vue.h * kk}mm;overflow:hidden;position:relative`;
      const dedans = document.createElement('div');
      dedans.style.cssText = `position:absolute;left:0;top:0;width:210mm;height:297mm;transform:scale(${kk}) translate(${-vue.x}mm,${-vue.y}mm);transform-origin:0 0`;
      const copie = pg.cloneNode(true);
      copie.style.cssText = 'position:absolute;left:0;top:0;margin:0';
      for (const e of copie.querySelectorAll('[data-texte],[data-saute]')) e.style.visibility = 'hidden';
      dedans.appendChild(copie); cadre.appendChild(dedans);
      return cadre;
    };
    window.__vue = faireVue;
    window.__items = items;
    for (const it of items) {
      if (it.t === 'txt') {
        const c = it.el.cloneNode(true);
        // les grosses capitales d'une A4 deviennent énormes à 1:1 sur un écran
        for (const e of [c, ...c.querySelectorAll('*')]) {
          const pt = parseFloat(getComputedStyle(e).fontSize) * k / 25.4 * 72;
          if (pt > 22) e.style.fontSize = (22 + (pt - 22) * 0.25).toFixed(1) + 'pt';
        }
        hote.appendChild(c); continue;
      }
      hote.appendChild(faireVue(it));
    }
    document.body.innerHTML = '';
    // une page d'EPUB en pages fixes porte body{width:794px;height:1123px;overflow:hidden} :
    // sans la relâcher, la page téléphone est bâtie à la largeur du A4 et déborde de l'écran
    document.documentElement.style.cssText = 'width:auto;height:auto;overflow:visible';
    document.body.style.cssText = 'margin:0;background:#fff;width:auto;height:auto;overflow:visible';
    document.body.appendChild(hote);
    const s = document.createElement('style');
    s.textContent = `#tel{width:${LARG}mm;display:flex;flex-direction:column;gap:3mm;padding-bottom:4mm;box-sizing:border-box}
      #tel > *:not(.vue){display:block!important;position:relative!important;left:auto!important;top:auto!important;right:auto!important;bottom:auto!important;
        width:${LARG - 6}mm!important;height:auto!important;min-height:0!important;margin:0 3mm!important;
        padding:5mm 4mm 4mm!important;box-sizing:border-box;overflow:visible!important}
      #tel .six{display:grid!important;grid-template-columns:1fr!important;gap:2mm!important}
      #tel .six > *{width:auto!important;min-width:0!important;padding:2mm 1mm!important}
      #tel h2{margin-top:0!important}
      /* ce qui a été dessiné pour 90 mm de papier et doit tenir dans 64 mm d'écran */
      #tel > *:not(.vue) *{min-width:0!important}            /* les grilles 1fr refusent de se réduire sans ça */
      #tel > *:not(.vue) table{width:100%!important;table-layout:fixed!important}
      #tel > *:not(.vue) h1,#tel > *:not(.vue) h2,#tel > *:not(.vue) td,#tel > *:not(.vue) th{white-space:normal!important}
      #tel > *:not(.vue) .lig i{flex:1 1 auto!important;min-width:10mm!important}
      #tel > *:not(.vue) img,#tel > *:not(.vue) svg{max-width:100%!important}`;
    document.head.appendChild(s);

    // La taille du texte, quand le lecteur l'a demandée plus grande ou que le
    // téléphone est réglé sur une grande police. Les tailles se lisent toutes
    // avant d'en écrire une seule : poser celle d'un parent change la taille
    // calculée de ses enfants, et une page entière doublerait de proche en
    // proche. Les vues ne sont pas touchées : ce sont des morceaux de la page
    // à l'échelle, leur texte est un dessin.
    if (echelle > 0 && Math.abs(echelle - 1) > 0.01) {
      const cibles = [];
      for (const b of hote.children) {
        if (b.classList.contains('vue')) continue;
        for (const e of [b, ...b.querySelectorAll('*')])
          cibles.push([e, parseFloat(getComputedStyle(e).fontSize)]);
      }
      for (const [e, px] of cibles)
        if (px > 0) e.style.fontSize = (px * echelle).toFixed(2) + 'px';
    }
  },
  repli() {
    const hote = document.getElementById('tel'), faits = [];
    const enfants = [...hote.children];
    for (let i = 0; i < enfants.length; i++) {
      const e = enfants[i];
      if (e.classList.contains('vue') || e.scrollWidth <= e.clientWidth + 2) continue;
      const it = window.__items.filter(x => x.t === 'txt')[enfants.slice(0, i).filter(y => !y.classList.contains('vue')).length];
      if (!it) continue;
      hote.replaceChild(window.__vue(it), e);
      faits.push((e.innerText || '').trim().split('\n')[0].slice(0, 30));
    }
    return faits;
  },
  /**
   * La page entière, telle qu'elle est dessinée, ramenée dans la fenêtre :
   * c'est la double page du mode paysage. On ne refait rien, on met à
   * l'échelle, et le pincement sert à entrer dans la page.
   *
   * Le viewport des pages fixes de l'EPUB (width=794, height=1123) donne la
   * taille du papier : on la lit avant de le remplacer, sinon il faudrait
   * deviner un format.
   */
  pageEntiere(largeur, hauteur, cote) {
    const m = document.querySelector('meta[name=viewport]');
    let L = 794, H = 1123;
    if (m) {
      const cl = /width=(\d+)/.exec(m.content), ch = /height=(\d+)/.exec(m.content);
      if (cl) L = +cl[1];
      if (ch) H = +ch[1];
    }
    // La fenêtre est donnée, jamais mesurée : changer le viewport ne se voit
    // pas dans innerWidth tout de suite, et on calculait l'échelle d'après
    // l'ancienne page, d'où une double page coupée en bas et à droite.
    if (!(largeur > 0) || !(hauteur > 0)) { largeur = window.innerWidth; hauteur = window.innerHeight; }
    if (m) m.setAttribute('content', 'width=' + Math.round(largeur) + ', initial-scale=1');
    const k = Math.min(largeur / L, hauteur / H);
    // Une double page se touche au milieu : la page de gauche se range à
    // droite de sa moitié d'écran, celle de droite à gauche de la sienne.
    const reste = Math.max(0, largeur - L * k);
    const marge = cote === 'gauche' ? reste : cote === 'droite' ? 0 : reste / 2;
    document.body.style.cssText =
      `margin:0;width:${L}px;height:${H}px;overflow:hidden;` +
      `transform:scale(${k});transform-origin:0 0`;
    document.documentElement.style.cssText =
      `margin:0 0 0 ${marge}px;width:${L * k}px;height:${H * k}px;` +
      'overflow:hidden;background:#fff';
    return k;
  },
  alertes() {
    const a = [];
    for (const v of window.__plan)
      if (v.t === 'img' && v.w > 120 && v.y > 8) a.push(`vue large de ${v.w} mm : le détail y sera petit`);  // le bandeau de titre, lui, supporte la réduction
    for (const e of document.querySelectorAll('#tel > *:not(.vue)'))
      if (e.scrollWidth > e.clientWidth + 2) a.push(`débordement : ${(e.innerText || '').trim().slice(0, 36)}`);
    const h = document.getElementById('tel').getBoundingClientRect().height;
    if (h > 3200) a.push(`page longue : ${Math.round(h / 265 * 70)} mm de défilement`);
    return a;
  }
};
