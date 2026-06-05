/* AuraTrack — Production JS v2.0 */
document.addEventListener('DOMContentLoaded', function () {

  /* ── Notification Panel ─────────────────────────────────────────────────── */
  var notifBtn   = document.getElementById('pd-notif-btn');
  var notifPanel = document.getElementById('pd-notif-panel');
  if (notifBtn && notifPanel) {
    notifBtn.addEventListener('click', function (e) { e.stopPropagation(); notifPanel.classList.toggle('open'); });
    document.addEventListener('click', function () { if (notifPanel) notifPanel.classList.remove('open'); });
    notifPanel.addEventListener('click', function (e) { e.stopPropagation(); });
  }

  /* ── Mark All Notifications Read (AJAX) ─────────────────────────────────── */
  document.querySelectorAll('.at-mark-read-btn, .pd-notif-mark').forEach(function (btn) {
    btn.addEventListener('click', function () {
      var url = btn.getAttribute('data-url') || '/api/notifications/mark-read';
      fetch(url, {
        method: 'POST',
        headers: { 'X-CSRF-TOKEN': getCsrf(), 'Content-Type': 'application/x-www-form-urlencoded' }
      }).then(function () {
        document.querySelectorAll('.pd-notif-dot, .pd-badge').forEach(function (b) { b.style.display = 'none'; });
        document.querySelectorAll('.pd-notif-item.unread, .pd-notif-item').forEach(function (i) { i.classList.remove('unread'); });
        document.querySelectorAll('.pd-notif-mark, .at-mark-read-btn').forEach(function (b) { b.style.display = 'none'; });
      }).catch(function (e) { console.warn('Mark read failed:', e); });
    });
  });

  /* ── Mobile Sidebar ─────────────────────────────────────────────────────── */
  var menuBtn = document.getElementById('pd-menu-btn');
  if (menuBtn) {
    menuBtn.style.display = 'flex';
    menuBtn.addEventListener('click', function (e) {
      e.stopPropagation();
      var sb = document.getElementById('pd-sidebar');
      if (sb) sb.classList.toggle('open');
    });
    document.addEventListener('click', function (e) {
      var sb = document.getElementById('pd-sidebar');
      if (sb && !sb.contains(e.target) && e.target !== menuBtn) sb.classList.remove('open');
    });
  }

  /* ── Auto-dismiss Alerts ────────────────────────────────────────────────── */
  document.querySelectorAll('.pd-alert').forEach(function (a) {
    var close = document.createElement('button');
    close.innerHTML = '&times;';
    close.style.cssText = 'background:none;border:none;font-size:18px;cursor:pointer;margin-left:auto;opacity:.6;line-height:1;padding:0 2px;flex-shrink:0;';
    close.addEventListener('click', function () { dismissEl(a); });
    a.style.display = 'flex'; a.style.alignItems = 'flex-start';
    a.appendChild(close);
    setTimeout(function () { dismissEl(a); }, 6000);
  });
  function dismissEl(el) {
    el.style.transition = 'opacity .4s'; el.style.opacity = '0';
    setTimeout(function () { if (el.parentNode) el.parentNode.removeChild(el); }, 400);
  }

  /* ── Modal Open/Close ───────────────────────────────────────────────────── */
  document.querySelectorAll('[data-modal]').forEach(function (btn) {
    btn.addEventListener('click', function () {
      var m = document.getElementById(btn.getAttribute('data-modal'));
      if (m) { m.classList.add('open'); var fi = m.querySelector('.pd-input,input,textarea,select'); if (fi) fi.focus(); }
    });
  });
  document.querySelectorAll('.pd-modal-close').forEach(function (btn) {
    btn.addEventListener('click', function () { var o = btn.closest('.pd-modal-overlay'); if (o) o.classList.remove('open'); });
  });
  document.querySelectorAll('.pd-modal-overlay').forEach(function (o) {
    o.addEventListener('click', function (e) { if (e.target === o) o.classList.remove('open'); });
  });
  document.addEventListener('keydown', function (e) {
    if (e.key === 'Escape') document.querySelectorAll('.pd-modal-overlay.open').forEach(function (o) { o.classList.remove('open'); });
  });

  /* ── Confirm Dialogs ────────────────────────────────────────────────────── */
  document.querySelectorAll('[data-confirm]').forEach(function (btn) {
    btn.addEventListener('click', function (e) { if (!confirm(btn.getAttribute('data-confirm'))) e.preventDefault(); });
  });

  /* ── Attendance Class Selector ──────────────────────────────────────────── */
  var csSelect  = document.getElementById('at-cs-select');
  var dateInput = document.getElementById('at-date-input');
  if (csSelect) {
    csSelect.addEventListener('change', function () {
      if (!this.value) return;
      var date = dateInput ? dateInput.value : new Date().toISOString().split('T')[0];
      showLoadingOverlay();
      window.location.href = '/teacher/mark-attendance?csId=' + this.value + '&date=' + date;
    });
  }
  if (dateInput && csSelect && csSelect.value) {
    dateInput.addEventListener('change', function () {
      showLoadingOverlay();
      window.location.href = '/teacher/mark-attendance?csId=' + csSelect.value + '&date=' + this.value;
    });
  }

  /* ── Attendance Radio Coloring ──────────────────────────────────────────── */
  var COLORS = {
    'PRESENT':    { bg:'#ebfbee', border:'#2f9e44', color:'#2f9e44' },
    'ABSENT':     { bg:'#fff5f5', border:'#c92a2a', color:'#c92a2a' },
    'LATE':       { bg:'#fff3bf', border:'#e67700', color:'#e67700' },
    'ON_LEAVE':   { bg:'#e8edff', border:'#3b5bdb', color:'#3b5bdb' },
    'DUTY_LEAVE': { bg:'#f3f0ff', border:'#6741d9', color:'#6741d9' }
  };
  function applyRadio(radio) {
    document.querySelectorAll('input[name="' + radio.name + '"]').forEach(function (r) {
      var lbl = document.querySelector('label[for="' + r.id + '"]');
      if (lbl) { lbl.style.background=''; lbl.style.borderColor=''; lbl.style.color=''; }
    });
    if (radio.checked) {
      var lbl = document.querySelector('label[for="' + radio.id + '"]');
      if (lbl) {
        var c = COLORS[radio.value] || { bg:'#f1f3f5', border:'#868e96', color:'#868e96' };
        lbl.style.background = c.bg; lbl.style.borderColor = c.border; lbl.style.color = c.color;
      }
    }
  }
  document.querySelectorAll('input[type="radio"][name^="status_"]').forEach(function (r) {
    r.addEventListener('change', function () { applyRadio(r); });
    if (r.checked) applyRadio(r);
  });

  /* ── Bulk Mark ──────────────────────────────────────────────────────────── */
  var allP = document.getElementById('at-all-present');
  if (allP) allP.addEventListener('click', function () {
    document.querySelectorAll('input[type="radio"][name^="status_"]').forEach(function (r) {
      if (r.value === 'PRESENT') { r.checked = true; applyRadio(r); }
    });
  });
  var allA = document.getElementById('at-all-absent');
  if (allA) allA.addEventListener('click', function () {
    document.querySelectorAll('input[type="radio"][name^="status_"]').forEach(function (r) {
      if (r.value === 'ABSENT') { r.checked = true; applyRadio(r); }
    });
  });

  /* ── Attendance Form Confirm ────────────────────────────────────────────── */
  var attForm = document.getElementById('at-att-form');
  if (attForm) {
    attForm.addEventListener('submit', function (e) {
      if (!confirm('Submit attendance? This will permanently lock the session.')) { e.preventDefault(); return; }
      var btn = attForm.querySelector('button[type="submit"]');
      if (btn) { btn.disabled = true; btn.textContent = 'Submitting...'; }
    });
  }

  /* ── Form Loading State ─────────────────────────────────────────────────── */
  document.querySelectorAll('form:not(#at-att-form)').forEach(function (form) {
    form.addEventListener('submit', function () {
      setTimeout(function () {
        form.querySelectorAll('button[type="submit"]').forEach(function (btn) {
          if (!btn.getAttribute('data-confirm')) btn.disabled = true;
        });
      }, 0);
    });
  });

  /* ── Loading Overlay ────────────────────────────────────────────────────── */
  function showLoadingOverlay() {
    var overlay = document.createElement('div');
    overlay.style.cssText = 'position:fixed;inset:0;background:rgba(255,255,255,.7);z-index:9999;display:flex;align-items:center;justify-content:center;backdrop-filter:blur(2px);';
    overlay.innerHTML = '<div style="background:#fff;padding:24px 36px;border-radius:12px;box-shadow:0 4px 24px rgba(0,0,0,.12);text-align:center;border:1px solid rgba(17,24,39,.09);"><div style="font-size:24px;margin-bottom:10px">&#9201;</div><div style="font-size:14px;color:#6b7280;font-weight:600">Loading...</div></div>';
    document.body.appendChild(overlay);
  }

  /* ── Report Download ────────────────────────────────────────────────────── */
  window.atDownloadReport = function (type, classId, subjectId, from, to) {
    var url = '/api/reports/' + type + '?';
    if (classId)   url += 'classId='   + classId   + '&';
    if (subjectId) url += 'subjectId=' + subjectId + '&';
    if (from)      url += 'from='      + from       + '&';
    if (to)        url += 'to='        + to;
    var btn = event.currentTarget;
    if (btn) { var orig = btn.textContent; btn.textContent = 'Generating...'; setTimeout(function(){btn.textContent=orig;}, 2500); }
    window.open(url, '_blank');
  };
});

function getCsrf() {
  var m = document.querySelector('meta[name="_csrf"]');
  return m ? m.getAttribute('content') : '';
}
