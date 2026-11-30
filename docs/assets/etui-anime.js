/* L'étui animé (voir etui-anime.css). Il se joue une fois quand il entre à
   l'écran, et de nouveau à chaque clic ou toucher. Sans JavaScript, l'image
   <noscript> de la page reste affichée. */
(function () {
  function rejouer(el) {
    el.classList.remove('joue');
    void el.offsetWidth;            // relance les animations CSS
    el.classList.add('joue');
  }
  function monter(el) {
    var base = el.getAttribute('data-images');
    var cartes = (el.getAttribute('data-cartes') || '').split(',');
    var img = function (src) { return '<img src="' + src + '" alt="" draggable="false">'; };
    var h = '<div class="ea-ombre"></div><div class="ea-boite">'
      + '<div class="ea-fond"></div><div class="ea-arriere"></div><div class="ea-gauche"></div>';
    cartes.forEach(function (c, i) { h += '<div class="ea-carte ea-c' + (i + 1) + '">' + img(c.trim()) + '</div>'; });
    h += '<div class="ea-droite">' + img(base + 'cote.webp') + '</div>'
      + '<div class="ea-avant">' + img(base + 'face.webp') + '</div>'
      + '<div class="ea-couvercle"><div class="ea-dessus">' + img(base + 'couvercle.webp') + '</div>'
      + '<div class="ea-dessous"></div><div class="ea-languette"></div></div></div>';
    el.innerHTML = h;
    el.addEventListener('click', function () { rejouer(el); });
    el.addEventListener('keydown', function (e) {
      if (e.key === 'Enter' || e.key === ' ') { e.preventDefault(); rejouer(el); }
    });
    if ('IntersectionObserver' in window) {
      var io = new IntersectionObserver(function (entrees) {
        if (entrees[0].isIntersecting) { rejouer(el); io.disconnect(); }
      }, { threshold: 0.5 });
      io.observe(el);
    } else {
      rejouer(el);
    }
  }
  function tout() { document.querySelectorAll('.etui-anime[data-images]').forEach(monter); }
  if (document.readyState === 'loading') document.addEventListener('DOMContentLoaded', tout);
  else tout();
})();
