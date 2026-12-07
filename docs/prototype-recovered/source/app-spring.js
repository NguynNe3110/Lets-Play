// E / F: independent 3D spring helix experiments (X-axis & Y-axis). Implementations A–D remain untouched.
(function () {
  'use strict';
  const VARIANT = 'spring';
  const URL_PARAMS = new URLSearchParams(window.location.search);
  const INITIAL_AXIS = URL_PARAMS.get('axis') === 'y' ? 'y' : 'x';
  const LONG_HISTORY = URL_PARAMS.get('long') === '1';
  const D = window.KeoDomain, Scenes = window.KeoScenes, KEY = 'keo-photo-spring.v1.' + VARIANT + (LONG_HISTORY ? '.long' : '.short') + (window.location?.search?.includes('test=1') ? '.test' : window.location?.search?.includes('catalog=1') ? '.catalog' : '');
  let state;
  try { state = JSON.parse(localStorage.getItem(KEY)); if (!state || state.version !== 1 || !Array.isArray(state.rooms)) state = D.seed(); } catch { state = D.seed(); }

  if (LONG_HISTORY && !state.photoVariantsFixture) {
    const offset = state.clockOffset;
    try {
      for (let i = 0; i < 60; i++) {
        const actor = ['an', 'binh', 'dung', 'linh'][i % 4];
        state.clockOffset = offset - (i + 1) * 12 * D.HOUR;
        D.publish(state, actor, { key: 'photo-variants-fixture-v1-' + i, scene: ['cafe', 'forest', 'city', 'window', 'sea', 'food'][i % 6], caption: 'Ảnh mẫu ' + (i + 1) + ' · Một khoảnh khắc của tụi mình.', destinations: { personal: D.audience(state, actor, 'ALL_FRIENDS_SNAPSHOT') } });
      }
      state.photoVariantsFixture = 1;
    } finally { state.clockOffset = offset; }
  }
  const view = { page: 'camera', historyGrid: false, historyId: null, springAxis: INITIAL_AXIS, experience: 'desk', memoryGrid: false, roomId: 'dalat', roomTab: 'plan', planPanel: '', author: '', albumAuthor: '', month: '', libraryMonth: '', roomFilter: 'ACTIVE', chatPeer: null, referenceId: null, scene: 'cafe', captured: false, cameraRoomId: null, uploadBusy: false, uploadToken: 0, orderDrafts: {}, finalOrderDrafts: {}, uploadFailure: false, unknownResult: false };
  let stream = null, cameraStarting = false, toastTimer, previousFocus = null;
  const $ = id => document.getElementById(id);
  const esc = value => String(value ?? '').replace(/[&<>"']/g, c => ({ '&': '&amp;', '<': '&lt;', '>': '&gt;', '"': '&quot;', "'": '&#39;' }[c]));
  const u = () => state.currentUser;
  const person = id => D.user(state, id) || { id, name: 'Tài khoản đã xóa', color: '#eee' };
  const cash = n => `${Number(n || 0).toLocaleString('vi-VN')}đ`;
  const date = (n, full = false) => n ? new Intl.DateTimeFormat('vi-VN', { timeZone: 'Asia/Ho_Chi_Minh', day: '2-digit', month: '2-digit', ...(full ? { year: 'numeric', hour: '2-digit', minute: '2-digit' } : {}) }).format(new Date(n)) : '';
  const ago = n => { const mins = Math.max(0, Math.floor((D.now(state) - n) / 60000)); return mins < 1 ? 'Vừa xong' : mins < 60 ? `${mins} phút` : mins < 1440 ? `${Math.floor(mins / 60)} giờ` : `${Math.floor(mins / 1440)} ngày`; };
  const token = () => window.crypto?.randomUUID?.() || `${Date.now()}-${Math.random().toString(36).slice(2)}`;
  const svgPaths = {
    home: '<path d="m3 11 9-8 9 8M5 10v11h5v-7h4v7h5V10"/>', camera: '<path d="M4 7h4l2-3h4l2 3h4a1 1 0 0 1 1 1v12H3V8a1 1 0 0 1 1-1Z"/><circle cx="12" cy="13" r="4"/>', rooms: '<rect x="3" y="5" width="18" height="16" rx="4"/><path d="M7 3v4m10-4v4M3 11h18m-13 5h2m4 0h2"/>', gallery: '<rect x="3" y="3" width="18" height="18" rx="4"/><path d="m3 16 6-6 5 5 3-3 4 4"/><circle cx="16" cy="8" r="1"/>', chat: '<path d="M21 11a8 8 0 0 1-8 8H8l-5 3 1-6a8 8 0 1 1 17-5Z"/><path d="M8 10h8m-8 4h5"/>', bell: '<path d="M5 16h14l-2-4V8a5 5 0 0 0-10 0v4Zm5 4h4"/>', plus: '<path d="M12 5v14M5 12h14"/>', arrow: '<path d="M5 12h14m-5-5 5 5-5 5"/>', back: '<path d="M19 12H5m5-5-5 5 5 5"/>', close: '<path d="m6 6 12 12M6 18 18 6"/>', check: '<path d="m5 12 4 4L19 6"/>', users: '<circle cx="9" cy="7" r="3"/><path d="M2 21v-4a7 7 0 0 1 14 0v4m1-17a3 3 0 0 1 0 6m2 4a6 6 0 0 1 3 5"/>', lock: '<rect x="5" y="10" width="14" height="11" rx="3"/><path d="M8 10V7a4 4 0 0 1 8 0v3m-4 5v2"/>', heart: '<path d="m12 21-8-8C-3 5 7-1 12 7c5-8 15-2 8 6Z"/>', clock: '<circle cx="12" cy="12" r="9"/><path d="M12 6v6l4 2"/>', pin: '<path d="M19 9c0 6-7 12-7 12S5 15 5 9a7 7 0 0 1 14 0Z"/><circle cx="12" cy="9" r="2"/>', wallet: '<path d="M4 6h15v15H4a2 2 0 0 1-2-2V6a2 2 0 0 1 2-2h13v2m-2 6h7v5h-7Z"/>', settings: '<path d="M4 6h16M4 12h16M4 18h16"/><circle cx="9" cy="6" r="2" fill="currentColor"/><circle cx="15" cy="12" r="2" fill="currentColor"/><circle cx="8" cy="18" r="2" fill="currentColor"/>', more: '<circle cx="5" cy="12" r="1"/><circle cx="12" cy="12" r="1"/><circle cx="19" cy="12" r="1"/>', leaf: '<path d="M20 3c1 12-5 20-13 15C0 13 7 2 20 3ZM4 21 16 7"/>', up: '<path d="m6 15 6-6 6 6"/>', down: '<path d="m6 9 6 6 6-6"/>', trash: '<path d="M3 6h18M9 6V3h6v3M5 6l1 15h12l1-15M9 10v7m6-7v7"/>', send: '<path d="m3 3 19 8-9 3-3 8L3 3Zm0 0 10 11"/>', logout: '<path d="M10 4H4v16h6m4-13 5 5-5 5M8 12h12"/>', refresh: '<path d="M20 8a9 9 0 1 0 1 8m-1-8V3m0 5h-5"/>', sun: '<circle cx="12" cy="12" r="4"/><path d="M12 1v2m0 18v2M1 12h2m18 0h2M4 4l2 2m12 12 2 2M4 20l2-2M18 6l2-2"/>', flag: '<path d="M5 22V3m0 0c5-5 9 5 15 0v11c-6 5-10-5-15 0"/>', link: '<path d="m10 14 4-4M8 16l-2 2a4 4 0 0 1-6-6l6-6a4 4 0 0 1 6 0m4 2 2-2a4 4 0 0 1 6 6l-6 6a4 4 0 0 1-6 0" transform="translate(2 0) scale(.83 1)"/>', car: '<path d="m4 10 2-6h12l2 6M3 10h18v9H3Zm2 9v2m14-2v2M6 14h2m8 0h2"/>', info: '<circle cx="12" cy="12" r="9"/><path d="M12 11v6m0-10v1"/>', eye: '<path d="M2 12s4-8 10-8 10 8 10 8-4 8-10 8S2 12 2 12Z"/><circle cx="12" cy="12" r="3"/>', download: '<path d="M12 3v12m-5-5 5 5 5-5M4 17v4h16v-4"/>', star: '<path d="m12 2 3 7 7 1-5 5 1 7-6-4-6 4 1-7-5-5 7-1Z"/>', bolt: '<path d="m13 2-9 12h7l-1 8 10-13h-8Z"/>', grid: '<rect x="3" y="3" width="7" height="7" rx="2"/><rect x="14" y="3" width="7" height="7" rx="2"/><rect x="3" y="14" width="7" height="7" rx="2"/><rect x="14" y="14" width="7" height="7" rx="2"/>', edit: '<path d="m15 4 5 5M4 20l5-1L21 7l-5-5L4 14Z"/>', cloud: '<path d="M6 18a5 5 0 1 1 1-10 6 6 0 0 1 12 3 4 4 0 0 1-1 7ZM3 3l18 18"/>'
  };
  function icon(name, size = 20) { return `<svg width="${size}" height="${size}" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="1.7" stroke-linecap="round" stroke-linejoin="round" aria-hidden="true">${svgPaths[name] || svgPaths.leaf}</svg>`; }
  function avatar(id, cls = '') { const p = person(id); return `<span class="avatar ${cls}" style="background:${esc(p.color)}" aria-hidden="true">${esc(p.name.charAt(0))}</span>`; }
  function btn(label, act, cls = '', attrs = '') { return `<button type="button" class="btn ${cls}" data-act="${act}" ${attrs}>${label}</button>`; }
  function ib(name, label, act, attrs = '') { return `<button type="button" class="icon-btn" aria-label="${esc(label)}" title="${esc(label)}" data-act="${act}" ${attrs}>${icon(name)}</button>`; }
  function toast(text) { clearTimeout(toastTimer); $('toast').textContent = text; $('toast').classList.add('show'); toastTimer = setTimeout(() => $('toast').classList.remove('show'), 4500); }
  function save() { try { localStorage.setItem(KEY, JSON.stringify(state)); } catch { toast('Bộ nhớ trình duyệt đã đầy. Thay đổi hiện chỉ giữ trong phiên này.'); } }
  function commit(text) { save(); render(); if (text) toast(text); }
  function online() { D.check(state.online, 'OFFLINE', 'Bạn đang thử chế độ mất mạng. Nội dung chưa gửi, hãy kết nối lại để tiếp tục.'); }
  function openModal(title, body, wide = false) { previousFocus = document.activeElement; const modal = $('modal'); if (modal.open) modal.close(); modal.className = wide ? 'wide' : ''; modal.innerHTML = `<header class="modal-header"><h2 id="modalTitle">${esc(title)}</h2>${ib('close', 'Đóng', 'close')}</header><div class="modal-body">${body}</div>`; modal.showModal(); }
  function closeModal() { $('modal').close(); previousFocus?.isConnected && previousFocus.focus(); }
  function error(e) { const node = $('formError'); if (node) { node.textContent = e.message || 'Chưa thực hiện được thao tác.'; node.setAttribute('tabindex', '-1'); node.focus(); } else toast(e.message || 'Chưa thực hiện được thao tác.'); }
  function formEnd(label) { return `<p class="form-error" role="alert" id="formError"></p><div class="modal-actions">${btn('Để sau', 'close') }<button class="btn primary" type="submit">${label}</button></div>`; }
  function selected(a, b) { return a === b ? 'selected' : ''; }
  function image(m) { return m.imageUri && /^data:image\/jpeg;base64,/.test(m.imageUri) ? m.imageUri : Scenes.image(m.scene); }
  function stopCamera() { stream?.getTracks().forEach(t => t.stop()); stream = null; }
  function go(page, extra = {}) { if (page !== 'camera') stopCamera(); Object.assign(view, { page }, extra); render(); window.scrollTo?.(0, 0); }
  function roomGo(id, tab = 'plan') { go('room', { roomId: id, roomTab: tab, planPanel: '', albumAuthor: '', month: '' }); }
  function shell(content) {
    const unseen = state.notifications.filter(n => n.userId === u() && !n.read).length;
    const messagesUnread = state.conversations.filter(c => c.users.includes(u())).reduce((n, c) => n + D.unread(state, u(), c), 0);
    const items = [['camera', 'home', 'Home'], ['rooms', 'rooms', 'Kèo'], ['inbox', 'chat', 'Tin nhắn'], ['library', 'clock', 'Thời gian']];
    const active = view.page === 'room' ? 'rooms' : view.page === 'feed' ? 'camera' : view.page;
    const isChat = view.page === 'inbox' && view.chatPeer;
    const friends = state.users.filter(p => p.id !== u() && D.friends(state, u(), p.id) && !D.blocked(state, u(), p.id));
    const preview = window.location?.search?.includes('preview=1');
    const heading = view.page==='camera' && view.captured ? `<button class="friends-pill" data-act="capture-destinations">Gửi đến… ${icon('down',15)}</button>` : view.page === 'camera' ? `<button class="friends-pill" data-act="profile">${icon('users', 19)} ${friends.length} bạn bè</button>` : view.page === 'feed' ? `<button class="friends-pill" data-act="history-filter" aria-haspopup="dialog" aria-expanded="false">${view.author === u() ? 'Bạn' : view.author ? esc(person(view.author).name) : 'Tất cả bạn bè'} ${icon('down', 15)}</button>` : `<h1>${{ rooms: 'Kèo của mình', room: 'Kèo', library: 'Thời gian', inbox: 'Trò chuyện' }[view.page] || 'Kèo'}</h1>`;
    return `<div class="app-shell page-${view.page} ${isChat ? 'is-chat' : ''} ${view.page==='camera' && view.captured ? 'is-capture-preview' : ''} ${preview ? 'is-preview' : ''}">${preview ? `<div class="device-status" aria-hidden="true"><span>9:41</span><span class="status-island"></span><span class="status-icons">▮▮▮ ${icon('sun', 12)} <i></i></span></div>` : ''}${!state.online ? '<div class="offline-banner" role="status">Đang offline · thay đổi chưa được gửi</div>' : ''}<header class="app-header">${ib(view.page === 'feed' ? 'back' : 'bell', view.page === 'feed' ? 'Về chụp ảnh' : 'Thông báo', view.page === 'feed' ? 'nav' : 'notifications', view.page === 'feed' ? 'data-page="camera"' : '').replace('</button>', `${view.page !== 'feed' && unseen ? '<span class="notification-dot"></span>' : ''}</button>`)}<div class="header-center">${heading}</div><button class="profile-button" aria-label="Tài khoản và bạn bè" data-act="profile">${avatar(u())}</button></header><main id="main" tabindex="-1">${content}</main><nav class="mobile-nav" aria-label="Điều hướng chính">${items.map(([page, ic, label]) => `<button data-act="nav" data-page="${page}" class="${active === page ? 'active' : ''}" aria-label="${label}" ${active === page ? 'aria-current="page"' : ''}><span class="nav-symbol">${icon(ic, 23)}${page === 'inbox' && messagesUnread ? `<i class="nav-badge">${messagesUnread}</i>` : ''}</span><span class="nav-label">${label}</span></button>`).join('')}</nav></div>`;
  }
  const emoji = { HEART: '❤️', LAUGH: '😂', WOW: '😮', FIRE: '🔥', SAD: '😢' };
  function reactions(p, compact = false) {
    const list = state.reactions.filter(x => x.placementId === p.id && !D.blocked(state, u(), x.userId));
    const mine = list.find(x => x.userId === u());
    const open = p.kind === 'PERSONAL' || D.writable(D.room(state, p.roomId), D.now(state)).open;
    return `<div class="reaction-row">${(compact ? ['HEART', 'FIRE', 'LAUGH'] : D.REACTIONS).map(type => { const count = list.filter(x => x.type === type).length; return `<button class="reaction ${mine?.type === type ? 'mine' : ''}" data-act="react" data-id="${p.id}" data-type="${type}" aria-label="${{ HEART: 'Yêu thích', LAUGH: 'Vui', WOW: 'Ngạc nhiên', FIRE: 'Tuyệt quá', SAD: 'Buồn' }[type]}${count ? `, ${count} người` : ''}" aria-pressed="${mine?.type === type}" ${!open && mine?.type !== type ? 'disabled' : ''}>${emoji[type]}${count ? `<small>${count}</small>` : ''}</button>`; }).join('')}</div>`;
  }
  function photoCard(p, compact) {
    const m = D.moment(state, p.momentId);
    return `<article class="photo-card"><div class="photo-top"><div class="row gap-sm">${avatar(m.ownerId)}<span><strong>${esc(person(m.ownerId).name)}</strong><small>${ago(p.createdAt)}</small></span></div>${ib('more', 'Các lựa chọn ảnh', 'photo', `data-id="${p.id}"`)}</div><button class="photo-link" data-act="photo" data-id="${p.id}" aria-label="Xem ảnh của ${esc(person(m.ownerId).name)}"><img class="photo-image" src="${image(m)}" alt="${esc(m.caption || 'Khoảnh khắc được chia sẻ')}" ${compact ? 'loading="lazy"' : ''}>${!m.imageUri ? '<span class="sample-label">Ảnh minh họa</span>' : ''}</button><div class="photo-footer"><p>${esc(m.caption)}</p><div class="photo-actions">${reactions(p, compact)}${m.ownerId !== u() ? `<button class="reply-btn" data-act="reply" data-id="${p.id}">${icon('chat', 16)} Trả lời riêng</button>` : `<button class="reply-btn" data-act="manage" data-id="${m.id}">Quản lý ảnh</button>`}</div></div></article>`;
  }
  function empty(title, text, action = '') { return `<div class="empty">${icon('leaf', 32)}<h3>${esc(title)}</h3><p>${esc(text)}</p>${action}</div>`; }
  function photoDesk(places, index) {
    const p = places[index], m = p && D.moment(state, p.momentId);
    return `<section class="photo-desk">
      <div class="desk-heading"><div><h2>Bàn ảnh</h2><p class="tiny">Chọn một khoảnh khắc để nhìn kỹ.</p></div><button class="icon-btn" data-act="history-layout" aria-label="Xem tất cả ảnh dạng lưới">${icon('grid')}</button></div>
      ${p ? `<article class="desk-selected" aria-label="Ảnh đang chọn"><button class="desk-photo" data-act="photo" data-id="${p.id}" aria-label="Xem chi tiết ảnh của ${esc(person(m.ownerId).name)}"><img src="${image(m)}" alt="${esc(m.caption || 'Khoảnh khắc')}"></button><div class="desk-photo-meta">${avatar(m.ownerId, 'small')}<strong>${esc(person(m.ownerId).name)}</strong><span>${ago(p.createdAt)}</span></div><p class="desk-caption">${esc(m.caption || 'Một khoảnh khắc muốn giữ lại.')}</p></article>
      <div class="desk-selection-label"><span>${date(m.createdAt)} · <span role="status">Ảnh ${index + 1} / ${places.length}</span></span><span>Kéo để tìm · chạm để chọn</span></div>
      <div class="desk-filmstrip" aria-label="Chọn ảnh để xem">${places.map((place, i) => { const moment = D.moment(state, place.momentId); return `<button class="desk-thumb ${place.id === p.id ? 'selected' : ''}" data-act="desk-select" data-id="${place.id}" aria-pressed="${place.id === p.id}" aria-label="Ảnh ${i + 1}, ${esc(person(moment.ownerId).name)}, ${esc(moment.caption || 'khoảnh khắc')}"><img src="${image(moment)}" alt="" draggable="false" loading="lazy"></button>`; }).join('')}</div>
      <div class="desk-actions">${m.ownerId !== u() ? btn(icon('chat', 18) + ' Nhắn riêng', 'reply', 'soft', `data-id="${p.id}"`) : btn(icon('more', 18) + ' Quản lý', 'manage', 'soft', `data-id="${m.id}"`)}${btn(icon('camera', 19) + ' Chụp ảnh', 'nav', 'primary', 'data-page="camera"')}</div>` : empty('Chưa có ảnh ở đây', 'Thử chọn người khác hoặc chụp một tấm mới.', btn('Chụp ảnh', 'nav', 'primary', 'data-page="camera"'))}
    </section>`;
  }

  function springAxis() { return view.springAxis === 'y' ? 'y' : 'x'; }
  function variantPlaces() { return D.photos(state, u()).filter(p => !view.author || D.moment(state, p.momentId).ownerId === view.author); }
  function variantMeta(p) {
    const m = D.moment(state, p.momentId);
    return `${avatar(m.ownerId, 'small')}<strong>${esc(person(m.ownerId).name)}</strong><span>${ago(p.createdAt)}</span>`;
  }
  function variantFeed(places, index) {
    const p = places[index], m = p && D.moment(state, p.momentId), axis = springAxis();
    const card = (place, slot) => {
      if (!place) return '';
      const moment = D.moment(state, place.momentId), active = slot === 0;
      return `<div class="spring-card" data-slot="${slot}" ${active ? '' : 'aria-hidden="true" inert'}><button class="spring-photo" data-act="photo" data-id="${place.id}" aria-label="Xem chi tiết ảnh của ${esc(person(moment.ownerId).name)}" ${active ? '' : 'tabindex="-1"'}><img class="${active ? 'variant-current-image' : ''}" src="${image(moment)}" alt="${active ? esc(moment.caption || 'Khoảnh khắc') : ''}" draggable="false">${moment.caption ? `<span class="photo-caption">${esc(moment.caption)}</span>` : ''}</button></div>`;
    };
    return `<section class="variant-viewer variant-spring" data-axis="${axis}">
      <header class="spring-toolbar">
        <div class="spring-axis-switch" role="group" aria-label="Chọn trục cuộn lò xo 3D">
          <button type="button" data-act="spring-axis" data-axis="x" class="${axis === 'x' ? 'active' : ''}" aria-pressed="${axis === 'x'}">Trục X</button>
          <button type="button" data-act="spring-axis" data-axis="y" class="${axis === 'y' ? 'active' : ''}" aria-pressed="${axis === 'y'}">Trục Y</button>
        </div>
        ${ib('grid', 'Mở lưới ảnh', 'history-layout')}
      </header>
      ${!p ? empty('Chưa có ảnh ở đây', 'Thử đổi bộ lọc hoặc chụp một tấm mới.', btn('Chụp ảnh', 'nav', 'primary', 'data-page="camera"')) : `
      <article class="variant-selected spring-selected">
        <div class="spring-window"><div class="spring-stage" data-axis="${axis}" aria-label="${axis === 'y' ? 'Vuốt ngang để cuộn ảnh theo lò xo trục Y' : 'Vuốt ngang để cuộn ảnh theo lò xo trục X'}" data-phase="rest" data-progress="0">${card(places[index - 1], -1)}${card(p, 0)}${card(places[index + 1], 1)}</div></div>
        <div class="moment-author spring-author">${variantMeta(p)}</div>
      </article>
      ${m.ownerId === u() ? ownActivityBar(p) : `<div class="history-reply spring-reply"><button data-act="reply" data-id="${p.id}">Gửi lời nhắn… ${icon('chat',19)}</button>${reactions(p,true)}</div>`}
      <div class="history-paging spring-paging"><button class="icon-btn" data-act="variant-prev" aria-label="Ảnh trước" ${index === 0 ? 'disabled' : ''}>${icon('back')}</button><span class="spring-paging-info" role="status"><strong class="variant-position">${index + 1} / ${places.length}</strong><span class="variant-date">${axis === 'y' ? 'Vuốt ngang · trục Y' : 'Vuốt ngang · trục X'} · ${date(m.createdAt)}</span></span><button class="icon-btn" data-act="variant-next" aria-label="Ảnh tiếp theo" ${index === places.length - 1 ? 'disabled' : ''}>${icon('arrow')}</button></div>`}
    </section>`;
  }

  function feed() {
    const places = D.photos(state, u()).filter(p => !view.author || D.moment(state, p.momentId).ownerId === view.author);
    if (!places.some(p => p.id === view.historyId)) view.historyId = places[0]?.id || null;
    const index = places.findIndex(p => p.id === view.historyId);
    if (!view.historyGrid) return variantFeed(places, index);
    const visible = view.historyGrid ? places : places.slice(index, index + 1);
    return `<section class="history-screen ${view.historyGrid ? 'is-grid' : 'is-pager'}"><div class="history-toolbar"><span class="tiny">Những ngày của tụi mình</span><button class="icon-btn ${view.historyGrid ? 'selected' : ''}" data-act="history-layout" aria-label="${view.historyGrid ? 'Xem từng khoảnh khắc' : 'Xem lưới ảnh'}" aria-pressed="${view.historyGrid}">${icon(view.historyGrid ? 'gallery' : 'grid')}</button></div><div class="${view.historyGrid ? 'history-grid' : 'history-stack'}">${visible.map(p => { const m = D.moment(state, p.momentId); return view.historyGrid ? `<button class="photo-tile" data-act="history-open" data-id="${p.id}" aria-label="${esc(m.caption || 'Xem khoảnh khắc')}"><img src="${image(m)}" alt="${esc(m.caption || 'Ảnh minh họa')}" loading="lazy"></button>` : `<article class="history-moment" tabindex="0" aria-label="Khoảnh khắc ${index + 1} trên ${places.length}. Vuốt lên hoặc xuống để đổi ảnh."><button class="history-photo" data-act="photo" data-id="${p.id}" aria-label="Xem ảnh của ${esc(person(m.ownerId).name)}"><img src="${image(m)}" alt="${esc(m.caption || 'Khoảnh khắc')}">${m.caption ? `<span class="photo-caption">${esc(m.caption)}</span>` : ''}</button><div class="moment-author">${avatar(m.ownerId, 'small')}<strong>${esc(person(m.ownerId).name)}</strong><span>${ago(p.createdAt)}</span></div><div class="history-reply">${m.ownerId !== u() ? `<button data-act="reply" data-id="${p.id}">Gửi lời nhắn… ${icon('chat', 19)}</button>` : `<button data-act="manage" data-id="${m.id}">Ảnh của bạn ${icon('more', 19)}</button>`}${reactions(p, true)}</div></article>`; }).join('')}</div>${!places.length ? empty('Chưa có khoảnh khắc', 'Ảnh bạn bè chia sẻ sẽ xuất hiện ở đây.', btn('Chụp tấm đầu tiên', 'nav', 'primary', 'data-page="camera"')) : view.historyGrid ? '' : `<div class="history-paging"><button class="icon-btn" data-act="history-prev" aria-label="Ảnh trước" ${index <= 0 ? 'disabled' : ''}>${icon('up')}</button><span class="tiny" role="status">${index + 1} / ${places.length} · Vuốt để xem ảnh</span><button class="icon-btn" data-act="history-next" aria-label="Ảnh kế tiếp" ${index >= places.length - 1 ? 'disabled' : ''}>${icon('down')}</button></div>`}</section>`;
  }
  function phaseLabel(r) { return r.lifecycle === 'ENDED' ? 'Đã kết thúc' : r.lifecycle === 'ARCHIVED' ? 'Đã lưu trữ' : (r.planVersion > 0 ? 'Đang đi · v' + r.planVersion : 'Đang lên kèo'); }
  function roomList() {
    const all = state.rooms.filter(r => D.member(state, u(), r));
    const counts = { ACTIVE: all.filter(r => r.lifecycle === 'ACTIVE').length, ENDED: all.filter(r => r.lifecycle === 'ENDED').length, ARCHIVED: all.filter(r => r.lifecycle === 'ARCHIVED').length };
    const list = all.filter(r => view.roomFilter === 'ARCHIVED' ? r.lifecycle === 'ARCHIVED' : view.roomFilter === 'ENDED' ? r.lifecycle === 'ENDED' : r.lifecycle === 'ACTIVE');
    return `<section class="rooms-screen">
      <div class="rooms-head">
        <div class="rooms-filter-wrap">
          <select id="roomFilterSelect" class="rooms-filter-select" aria-label="Lọc trạng thái kèo">
            <option value="ACTIVE" ${selected(view.roomFilter, 'ACTIVE')}>Đang hoạt động (${counts.ACTIVE})</option>
            <option value="ENDED" ${selected(view.roomFilter, 'ENDED')}>Đã kết thúc (${counts.ENDED})</option>
            <option value="ARCHIVED" ${selected(view.roomFilter, 'ARCHIVED')}>Lưu trữ (${counts.ARCHIVED})</option>
          </select>
        </div>
        <div class="rooms-head-actions">
          ${btn(icon('link', 16) + ' Nhập mã', 'join-room', 'small')}
          <button class="create-circle" data-act="create-room" aria-label="Tạo kèo mới">${icon('plus', 23)}</button>
        </div>
      </div>
      <div class="room-grid">${list.map(r => {
        const photoCount = D.photos(state, u(), r.id).length;
        const metaParts = [r.region || 'Chưa chọn điểm hẹn', r.time || 'Chưa chốt giờ'];
        return `<button class="room-card" data-act="room" data-id="${r.id}">
          <div class="room-cover">
            <img class="room-art" src="${Scenes.image(r.id === 'sea' ? 'sea' : r.id === 'dinner' ? 'food' : r.id === 'chill' ? 'window' : 'forest')}" alt="">
            <span class="room-cover-status">${phaseLabel(r)}</span>
          </div>
          <div class="room-card-body">
            <div class="room-card-top"><h2>${esc(r.name)}</h2></div>
            <p class="room-card-meta">${icon('pin', 13)} ${esc(metaParts.join(' · '))}</p>
            <div class="room-footer">
              <div class="avatar-stack">${r.members.slice(0, 5).map(id => avatar(id, 'small')).join('')}</div>
              <span class="room-footer-right">${photoCount ? `${photoCount} ảnh` : `${r.members.length} thành viên`} ${icon('arrow', 14)}</span>
            </div>
          </div>
        </button>`;
      }).join('')}</div>
      ${!list.length ? empty('Chưa có kèo ở mục này', 'Tạo một cuộc hẹn mới hoặc nhập mã để tham gia cùng bạn bè.', btn(icon('plus', 16) + ' Tạo kèo', 'create-room', 'primary')) : ''}
    </section>`;
  }
  function attendanceLabel(val) { return { GOING: 'Mình sẽ đi', MAYBE: 'Đang cân nhắc', NOT_GOING: 'Hẹn dịp khác' }[val] || 'Chưa chọn'; }
  function roomHeader(r) {
    const isOpen = r.lifecycle === 'ACTIVE', myAtt = r.attendance[u()] || 'MAYBE', pendingNotes = r.notes.filter(n => !n.handled).length;
    const photoCount = D.photos(state, u(), r.id).length;
    const expenseCount = r.expenses.filter(e => e.state !== 'DELETED').length;
    const activeTab = ['plan', 'ideas', 'money', 'album'].includes(view.roomTab) ? view.roomTab : 'plan';
    return `<div class="room-topbar">
      <button class="room-topbar-back" data-act="nav" data-page="rooms">${icon('back', 18)} Kèo của mình</button>
      <div class="room-topbar-actions">
        <button class="room-members-trigger" data-act="open-members" aria-label="Thành viên và cài đặt kèo">
          ${icon('users', 16)}
          <span>Thành viên - ${r.members.length}</span>
        </button>
        ${ib('link', 'Mời bạn vào kèo', 'invite')}
      </div>
    </div>
    <section class="room-summary">
      <div class="room-summary-title">
        <h1>${esc(r.name)}</h1>
        <span class="room-status-dot ${isOpen ? '' : 'closed'}">${phaseLabel(r)}</span>
      </div>
      <div class="room-meta-line">
        <span>${icon('pin', 14)} ${esc(r.region || 'Chưa chọn nơi hẹn')}</span>
        <span>${icon('clock', 14)} ${esc(r.time || 'Chưa chốt giờ')}</span>
      </div>
      <div class="room-quick-strip">
        <button class="room-quick-btn" data-act="open-schedule">
          ${icon('clock', 18)}
          <span class="quick-text"><strong>Hẹn giờ & đi cùng</strong><small>${attendanceLabel(myAtt)} · ${r.availability.length} khung giờ</small></span>
        </button>
        <button class="room-quick-btn" data-act="open-notes">
          ${icon('info', 18)}
          <span class="quick-text"><strong>Lưu ý nhóm</strong><small>${r.notes.length ? `${r.notes.length} ghi chú` : 'Nhắc nhau ở đây'}</small></span>
          ${pendingNotes ? `<span class="room-quick-count">${pendingNotes}</span>` : ''}
        </button>
      </div>
    </section>
    <nav class="room-tabs" aria-label="Các mục chính trong kèo">
      ${[['plan', 'Lịch trình', ''], ['ideas', 'Đề xuất', r.ideas.length ? String(r.ideas.length) : ''], ['money', 'Chia tiền', expenseCount ? String(expenseCount) : ''], ['album', 'Album', photoCount ? String(photoCount) : '']].map(([id, label, count]) => `<button data-act="room-tab" data-id="${id}" class="room-tab ${activeTab === id ? 'active' : ''}" aria-current="${activeTab === id ? 'page' : 'false'}">${label}${count ? ` <span class="room-tab-count">${count}</span>` : ''}</button>`).join('')}
    </nav>`;
  }
  function proposalCard(r, i) {
    const mine = i.ownerId === u(), value = i.votes[u()], vals = Object.values(i.votes), totals = [2, 1, 0].map(v => vals.filter(x => x === v).length);
    const open = r.lifecycle === 'ACTIVE', inPlan = r.planVersion > 0 && r.order.includes(i.id);
    const meta = [i.cost == null ? '' : cash(i.cost) + '/người', i.duration == null ? '' : i.duration + ' phút'].filter(Boolean);
    return `<article class="idea-card">
      <div class="idea-head">
        <h3>${esc(i.title)}</h3>
        <div class="idea-tags">${inPlan ? '<span class="pill green">Trong lịch</span>' : ''}${mine ? '<span class="pill">Của bạn</span>' : ''}</div>
      </div>
      ${i.note ? `<p class="idea-note">${esc(i.note)}</p>` : ''}
      ${meta.length ? `<div class="idea-meta">${i.cost != null ? `<span>${icon('wallet', 13)} ${cash(i.cost)}/người</span>` : ''}${i.duration != null ? `<span>${icon('clock', 13)} ${i.duration} phút</span>` : ''}</div>` : ''}
      ${open ? `<div class="votes">${[[2, 'Rất muốn'], [1, 'Đi được'], [0, 'Dịp khác']].map(([v, label]) => `<button class="vote ${value === v ? 'active' : ''}" aria-pressed="${value === v}" data-act="vote" data-id="${i.id}" data-value="${v}">${label}</button>`).join('')}</div>` : ''}
      <div class="idea-foot">
        <div class="idea-tally"><span>${totals[0]} rất muốn</span><span>${totals[1]} đi được</span><span>${totals[2]} dịp khác</span></div>
        ${open ? `<div class="idea-inline-actions">${mine ? (inPlan ? '' : `<button class="idea-inline-btn" data-act="idea-form" data-id="${i.id}">Sửa</button><button class="idea-inline-btn" data-act="delete-idea" data-id="${i.id}" aria-label="Xóa ý tưởng">${icon('trash', 14)}</button>`) : `<button class="idea-inline-btn ${i.endorsements.includes(u()) ? 'active' : ''}" data-act="endorse" data-id="${i.id}">${icon('heart', 14)} ${i.endorsements.length || ''}</button>`}</div>` : ''}
      </div>
    </article>`;
  }
  function arrangePlanModal(r) {
    const host = D.host(state, u(), r), key = `${r.id}:${u()}`;
    const list = view.orderDrafts[key] || r.ballots[u()] || [...r.selected]; view.orderDrafts[key] = list;
    const final = view.finalOrderDrafts[r.id] || D.ranked(r).map(x => x.id);
    const rows = (items, actionName) => items.map((id, index) => `<div class="order-row"><span class="tiny">${index + 1}</span><strong>${esc(r.ideas.find(i => i.id === id)?.title)}</strong><button data-act="${actionName}" data-index="${index}" data-dir="-1" aria-label="Đưa lên" ${!index ? 'disabled' : ''}>${icon('up', 15)}</button><button data-act="${actionName}" data-index="${index}" data-dir="1" aria-label="Đưa xuống" ${index === items.length - 1 ? 'disabled' : ''}>${icon('down', 15)}</button></div>`).join('');
    const shortlistHtml = r.ideas.map(i => {
      const vals = Object.values(i.votes), score = 2 * vals.filter(x => x === 2).length + vals.filter(x => x === 1).length;
      const picked = r.selected.includes(i.id);
      return `<div class="shortlist-row">
        <div class="grow"><strong>${esc(i.title)}</strong><small class="tiny" style="display:block">${score} điểm bình chọn</small></div>
        ${host ? `<button type="button" data-act="select-idea" data-id="${i.id}" class="btn ${picked ? 'primary' : ''} small" ${r.shortlistLocked ? 'disabled' : ''}>${picked ? icon('check', 14) + ' Đã chọn' : 'Chọn'}</button>` : `<span class="tiny">${picked ? 'Đã chọn' : 'Chưa chọn'}</span>`}
      </div>`;
    }).join('') || '<p class="sub">Chưa có đề xuất nào để đưa vào lịch.</p>';
    const body = `<div class="popup-section">
      <div class="popup-section-head"><h3>1. Chọn hoạt động đưa vào lịch</h3>${host && r.ideas.length ? btn(r.shortlistLocked ? 'Mở chọn lại' : 'Khóa danh sách', 'lock-shortlist', 'soft small') : ''}</div>
      ${shortlistHtml}
    </div>
    ${r.shortlistLocked ? `<div class="popup-section">
      <div class="popup-section-head"><h3>2. Thứ tự bạn đề xuất</h3></div>
      <p class="sub mb-sm">Xếp thứ tự các chặng rồi gửi phiếu góp ý của bạn.</p>
      ${rows(list, 'move-order')}
      ${btn(r.ballots[u()] ? 'Cập nhật thứ tự của tôi' : 'Gửi thứ tự của tôi', 'submit-order', 'primary wide mt')}
    </div>
    ${host ? `<div class="popup-section">
      <div class="popup-section-head"><h3>3. Chốt lịch chung</h3><span class="tiny">${Object.keys(r.ballots).length}/${r.members.length} đã gửi</span></div>
      <details class="modal-inline-details"><summary>Xem gợi ý Borda (${D.ranked(r).length} chặng) ${icon('down', 15)}</summary>${D.ranked(r).map((x, i) => `<div class="list-row"><span class="tiny">${i + 1}</span><strong class="grow">${esc(r.ideas.find(a => a.id === x.id)?.title)}</strong><span class="pill">${x.score}đ</span></div>`).join('')}</details>
      <div class="mt">${rows(final, 'move-plan-order')}</div>
      ${btn('Dùng lại thứ tự gợi ý', 'use-ranked-order', 'text small')}
      <label class="field">Lý do nếu chỉnh khác gợi ý<input id="planReason" maxlength="500" value="${esc(r.planOverrideReason || '')}" placeholder="Ví dụ: đổi chặng để kịp giờ đóng cửa"></label>
      <label class="field">Giờ bắt đầu (tùy chọn)<input type="time" id="planStart" value="${r.time}"></label>
      ${btn(r.planVersion ? 'Chốt bản cập nhật lịch' : 'Chốt lịch cho cả nhóm', 'seal-plan', 'primary wide mt')}
    </div>` : ''}` : '<p class="callout">Chủ phòng cần khóa danh sách hoạt động trước khi mọi người xếp thứ tự.</p>'}`;
    openModal(r.planVersion ? 'Cập nhật lịch trình' : 'Sắp lịch cho nhóm', body);
    $('modal').dataset.roomModal = 'arrange';
  }
  function notesModal(r) {
    const open = r.lifecycle === 'ACTIVE';
    const body = `${open ? `<div class="popup-section"><form data-form="note"><label class="field" style="margin-top:0">Thêm lưu ý mới<textarea name="text" required maxlength="500" placeholder="Ngân sách, món không ăn, giờ cần về…"></textarea></label><div class="row between wrap"><label class="inline-check"><input type="checkbox" name="anonymous" checked>Ẩn tên</label><button class="btn primary small" type="submit">Thêm lưu ý</button></div><p class="form-error" role="alert" id="formError"></p></form></div>` : ''}
    <div class="popup-section">
      <div class="popup-section-head"><h3>Danh sách lưu ý (${r.notes.length})</h3></div>
      ${r.notes.length ? r.notes.map(n => `<div class="note-item ${n.handled ? 'done' : ''}"><p>${esc(n.text)}</p><div class="row between"><span class="tiny">${n.ownerId === u() ? 'Của bạn' : n.anonymous ? 'Ẩn tên' : esc(person(n.ownerId).name)}</span>${D.host(state, u(), r) && open ? `<button class="btn text small" data-act="note-handled" data-id="${n.id}">${n.handled ? 'Mở lại' : 'Đã xử lý'}</button>` : ''}</div></div>`).join('') : '<p class="sub">Chưa có lưu ý nào. Mọi người có thể nhắc nhau chuyện ăn uống, giờ về ở đây.</p>'}
    </div>`;
    openModal('Lưu ý cho nhau', body);
    $('modal').dataset.roomModal = 'notes';
  }
  function scheduleModal(r) {
    const open = r.lifecycle === 'ACTIVE', chosen = r.availabilityVotes[u()] || [], attendance = r.attendance[u()] || 'MAYBE', prefs = r.preferences[u()] || {}, ride = r.rides[u()] || {};
    const vehicles = r.members.filter(id => r.rides[id]?.hasVehicle);
    const body = `<div class="popup-section">
      <div class="popup-section-head"><h3>Bạn có tham gia không?</h3><span class="tiny">${r.members.filter(id => r.attendance[id] === 'GOING').length}/${r.members.length} sẽ đi</span></div>
      <div class="attendance-row">${[['GOING', 'Mình sẽ đi'], ['MAYBE', 'Cân nhắc'], ['NOT_GOING', 'Dịp khác']].map(([value, label]) => `<button data-act="attendance" data-value="${value}" class="${attendance === value ? 'active' : ''}" ${open ? '' : 'disabled'}>${label}</button>`).join('')}</div>
    </div>
    <div class="popup-section">
      <div class="popup-section-head"><h3>Khung giờ rảnh</h3>${open ? btn(icon('plus', 14) + ' Góp giờ', 'slot-form', 'soft small') : ''}</div>
      ${r.availability.map(slot => { const count = Object.values(r.availabilityVotes).filter(ids => ids.includes(slot.id)).length; return `<div class="availability-slot ${r.chosenSlot === slot.id ? 'selected' : ''}"><label class="row"><input type="checkbox" data-slot="${slot.id}" ${chosen.includes(slot.id) ? 'checked' : ''} ${open ? '' : 'disabled'}><span class="grow"><strong>${date(slot.startsAt, true)}</strong><small class="tiny" style="display:block">${count} người chọn${r.chosenSlot === slot.id ? ' · Giờ đã chốt' : ''}</small></span></label><div class="row between" style="margin-top:8px"><button class="btn text small" data-act="slot-comments" data-id="${slot.id}">Thảo luận ẩn tên</button>${D.host(state, u(), r) && open ? btn('Chọn giờ này', 'choose-slot', 'small', `data-id="${slot.id}"`) : ''}</div></div>`; }).join('') || '<p class="sub">Chưa có khung giờ nào được góp.</p>'}
    </div>
    <div class="popup-section">
      <div class="popup-section-head"><h3>Đi cùng nhau (${vehicles.length} xe)</h3></div>
      ${vehicles.map(id => `<div class="list-row">${avatar(id, 'small')}<span class="grow"><strong>${esc(person(id).name)} · ${r.rides[id].seats} chỗ trống</strong><small>${esc(r.rides[id].pickup || 'Chưa ghi điểm đón')}</small></span>${icon('car', 18)}</div>`).join('') || '<p class="sub">Chưa ai đăng ký xe.</p>'}
      ${open ? `<details class="modal-inline-details"><summary>Cập nhật phương tiện của bạn ${icon('down', 15)}</summary><form data-form="ride"><label class="choice"><input type="checkbox" name="hasVehicle" ${ride.hasVehicle ? 'checked' : ''}><span><strong>Mình có xe</strong><small>Chia sẻ số chỗ trống trong kèo.</small></span></label><div class="form-grid"><label class="field">Số chỗ trống<input name="seats" type="number" min="0" max="20" value="${ride.seats || 0}"></label><label class="field">Khu vực đón<input name="pickup" maxlength="160" value="${esc(ride.pickup || '')}" placeholder="Ví dụ: Quận 3"></label></div><button class="btn soft wide" type="submit">Lưu thông tin đi lại</button></form></details>` : ''}
    </div>
    <div class="popup-section">
      <details class="modal-inline-details" style="margin-top:0"><summary>Ngân sách & sở thích cá nhân ${icon('down', 15)}</summary><form data-form="preferences"><div class="form-grid"><label class="field">Tối thiểu<input type="number" name="budgetMin" min="0" step="1" value="${prefs.budgetMin ?? ''}" placeholder="VND"></label><label class="field">Tối đa<input type="number" name="budgetMax" min="0" step="1" value="${prefs.budgetMax ?? ''}" placeholder="VND"></label></div><label class="field">Ghi chú sở thích<textarea name="text" maxlength="1000">${esc(prefs.text || '')}</textarea></label><button class="btn soft wide" type="submit">Lưu lựa chọn</button></form></details>
      ${btn(icon('download', 15) + ' Tải lịch .ics', 'calendar', 'wide mt')}
    </div>`;
    openModal('Hẹn giờ & đi cùng', body);
    $('modal').dataset.roomModal = 'schedule';
  }
  function membersModal(r) {
    const host = D.host(state, u(), r), open = r.lifecycle === 'ACTIVE';
    const body = `<div class="popup-section">
      <div class="popup-section-head"><h3>Thành viên (${r.members.length})</h3>${btn(icon('link', 14) + ' Mời bạn', 'invite', 'soft small')}</div>
      ${r.members.map(id => `<div class="member-card">${avatar(id, 'small')}<span class="grow"><strong>${esc(person(id).name)}${id === u() ? ' · Bạn' : ''}</strong><small class="tiny" style="display:block">${r.hostId === id ? 'Chủ phòng' : 'Thành viên'}${r.attendance[id] === 'GOING' ? ' · Sẽ đi' : ''}</small></span>${id !== u() ? `<button class="icon-btn" aria-label="Nhắn riêng ${esc(person(id).name)}" data-act="chat-peer" data-id="${id}">${icon('chat', 18)}</button>${host ? btn('Quản lý', 'member-actions', 'small', `data-id="${id}"`) : ''}` : ''}</div>`).join('')}
      ${r.hostTransfer?.to === u() ? `<div class="callout"><strong>${esc(person(r.hostId).name)} muốn chuyển quyền chủ phòng cho bạn</strong>${btn('Nhận quyền chủ phòng', 'accept-host', 'primary small')}</div>` : ''}
    </div>
    <div class="popup-section">
      <div class="popup-section-head"><h3>Trạng thái kèo</h3></div>
      <div class="row wrap">
        ${host && open && r.planVersion ? btn('Kết thúc kèo', 'lifecycle', '', 'data-action="end"') : ''}
        ${host && !open ? btn(r.lifecycle === 'ARCHIVED' ? 'Khôi phục kèo' : 'Mở lại kèo', 'lifecycle', 'soft', `data-action="${r.lifecycle === 'ARCHIVED' ? 'restore' : 'reopen'}"`) : ''}
        ${host && r.lifecycle !== 'ARCHIVED' ? btn('Lưu trữ phòng', 'lifecycle', '', 'data-action="archive"') : ''}
        ${!host ? btn('Rời phòng', 'leave', 'danger') : btn('Xóa phòng chung', 'lifecycle', 'danger', 'data-action="delete"')}
      </div>
      ${host ? `<div class="mt">${btn('Rời phòng', 'leave', 'text small')}</div>` : ''}
      <p class="tiny mt">Rời phòng không xóa ảnh bạn đã chụp trong thư viện cá nhân.</p>
    </div>`;
    openModal('Thành viên & kèo', body);
    $('modal').dataset.roomModal = 'members';
  }
  function planning(r) {
    const open = r.lifecycle === 'ACTIVE', host = D.host(state, u(), r);
    const readonlyBanner = !open ? `<div class="room-readonly-strip"><span>${icon('lock', 15)} Kèo đang ở chế độ chỉ đọc</span>${host ? btn(r.lifecycle === 'ARCHIVED' ? 'Khôi phục' : 'Mở lại', 'lifecycle', 'small', `data-action="${r.lifecycle === 'ARCHIVED' ? 'restore' : 'reopen'}"`) : ''}</div>` : '';
    return `${readonlyBanner}<section>
      <div class="room-section-head">
        <div><h2>${r.planVersion ? `Lịch trình · v${r.planVersion}` : 'Lịch trình'}</h2></div>
        <div class="row gap-sm">
          ${r.history.length ? btn('Lịch sử', 'plan-history', 'text small') : ''}
          ${open && r.ideas.length ? btn(r.planVersion ? 'Sắp lại' : 'Sắp lịch', 'open-arrange', 'soft small') : ''}
        </div>
      </div>
      ${r.planVersion ? `<div class="timeline-list">${timeline(r, open)}</div>` : empty('Chưa chốt lịch trình', 'Cùng góp ý ở tab Đề xuất rồi sắp thứ tự khi cả nhóm sẵn sàng.', open ? btn(r.ideas.length ? 'Sắp lịch cho nhóm' : 'Sang tab Đề xuất', r.ideas.length ? 'open-arrange' : 'room-tab', 'primary small', r.ideas.length ? '' : 'data-id="ideas"') : '')}
      ${r.planVersion && open && host ? `<div class="plan-footer-actions">${btn('Kết thúc kèo', 'lifecycle', 'small', 'data-action="end"')}</div>` : ''}
    </section>`;
  }
  function ideasTab(r) {
    const open = r.lifecycle === 'ACTIVE', host = D.host(state, u(), r), answered = r.ideas.filter(i => i.votes[u()] !== undefined).length;
    const readonlyBanner = !open ? `<div class="room-readonly-strip"><span>${icon('lock', 15)} Kèo đang ở chế độ chỉ đọc</span>${host ? btn(r.lifecycle === 'ARCHIVED' ? 'Khôi phục' : 'Mở lại', 'lifecycle', 'small', `data-action="${r.lifecycle === 'ARCHIVED' ? 'restore' : 'reopen'}"`) : ''}</div>` : '';
    return `${readonlyBanner}<section>
      <div class="room-section-head">
        <div><h2>Đề xuất (${r.ideas.length})</h2>${open && r.ideas.length ? `<p class="sub">Đã bình chọn ${answered}/${r.ideas.length} · tên người gửi được giữ kín</p>` : ''}</div>
        ${open ? btn(icon('plus', 15) + ' Thêm ý', 'idea-form', 'primary small') : ''}
      </div>
      ${r.ideas.length ? `<div class="idea-list">${r.ideas.map(i => proposalCard(r, i)).join('')}</div>` : empty('Chưa có đề xuất nào', 'Góp một quán ăn, điểm đi chơi hoặc hoạt động bạn thích.', open ? btn(icon('plus', 15) + ' Thêm ý đầu tiên', 'idea-form', 'primary small') : '')}
      ${open && r.ideas.length && !r.submitted.includes(u()) ? `<div class="mt">${btn('Đánh dấu đã xem hết các ý', 'submit-votes', 'wide')}</div>` : ''}
    </section>`;
  }
  function timeline(r, editable) { let minutes = Number((r.time || '08:00').split(':')[0]) * 60 + Number((r.time || '08:00').split(':')[1]); return r.order.map((id, index) => { const i = r.ideas.find(i => i.id === id); if (!i) return ''; const time = `${String(Math.floor(minutes / 60) % 24).padStart(2, '0')}:${String(minutes % 60).padStart(2, '0')}`; minutes += (i.duration || 30) + 15; return `<div class="timeline-item ${i.completed ? 'done' : ''}"><div class="timeline-number">${i.completed ? icon('check', 15) : index + 1}</div><div class="timeline-body"><span class="timeline-time">${r.time ? time : 'Linh hoạt'}${i.duration ? ` · ${i.duration} phút` : ''}</span><h3>${esc(i.title)}</h3>${i.note ? `<p class="sub">${esc(i.note)}</p>` : ''}<div class="timeline-foot"><span class="tiny">${i.cost == null ? '' : cash(i.cost) + '/người'}</span>${editable ? btn(i.completed ? 'Đã xong' : 'Xong chặng', 'complete', i.completed ? 'soft small' : 'small', `data-id="${i.id}"`) : ''}</div></div></div>`; }).join(''); }
  function albumPhotos(r) {
    return D.photos(state, u(), r.id).filter(p => (!view.albumAuthor || D.moment(state, p.momentId).ownerId === view.albumAuthor) && (!view.month || new Date(p.createdAt + 7 * D.HOUR).toISOString().startsWith(view.month)));
  }
  function albumCardStyle(pos) {
    let tx = 0, ty = 0, sc = 1, rot = 0, op = 1;
    if (pos >= 0) {
      if (pos <= 1) { tx = pos * 24; ty = pos * 4; sc = 1 - pos * 0.075; rot = pos * 2.2; op = 1 - pos * 0.08; }
      else { const k = pos - 1; tx = 24 + k * 18; ty = 4 + k * 5; sc = Math.max(0.82, 0.925 - k * 0.065); rot = 2.2 + k * 1.8; op = Math.max(0, 0.92 - k * 0.48); }
    } else {
      const a = Math.min(1.4, -pos);
      tx = pos * 290; ty = a * 6; sc = 1 - a * 0.06; rot = pos * 7; op = Math.max(0, 1 - a * 0.85);
    }
    const z = pos < -0.5 ? 5 : Math.max(1, Math.round(40 - Math.abs(pos) * 10));
    return `transform:translate3d(${tx.toFixed(1)}px,${ty.toFixed(1)}px,0) scale(${sc.toFixed(4)}) rotate(${rot.toFixed(2)}deg);opacity:${op.toFixed(3)};z-index:${z}`;
  }
  function albumDiscussionModal(r) {
    const w = D.writable(r, D.now(state)), list = D.comments(state, u(), 'ALBUM', r.id);
    (view.albumSeenComments ||= {})[r.id] = list.length;
    const body = `<p class="sub mb-sm">Thảo luận chung cho cả album · khác với bình luận từng ảnh.</p>
      <div class="detail-comments">${commentList('ALBUM', r.id)}</div>
      ${w.open ? commentForm('ALBUM', r.id) : '<p class="tiny mt">Album chỉ xem lại. Bạn vẫn xóa được bình luận của mình.</p>'}`;
    openModal(`Thảo luận album (${list.length})`, body);
    $('modal').dataset.roomModal = 'album-discussion';
  }
  function album(r) {
    const w = D.writable(r, D.now(state));
    const all = D.photos(state, u(), r.id), contributors = [...new Set(all.map(p => D.moment(state, p.momentId).ownerId))];
    const list = albumPhotos(r);
    if (!list.some(p => p.id === view.albumPhotoId)) view.albumPhotoId = list[0]?.id || null;
    const idx = Math.max(0, list.findIndex(p => p.id === view.albumPhotoId));
    const active = list[idx], activeMoment = active && D.moment(state, active.momentId);
    const showStatus = !w.open || Boolean(w.deadline);
    const albumComments = D.comments(state, u(), 'ALBUM', r.id);
    const seen = (view.albumSeenComments ||= {})[r.id] || 0;
    const unreadDiscussion = Math.max(0, albumComments.length - seen);
    const photoComments = active ? D.comments(state, u(), 'PHOTO', active.id) : [];
    const stackSlots = [-1, 0, 1, 2].map(slot => {
      const p = list[idx + slot];
      if (!p) return '';
      const m = D.moment(state, p.momentId);
      return `<div class="album-card" data-slot="${slot}" style="${albumCardStyle(slot)}" ${slot === 0 ? '' : 'aria-hidden="true"'}>
        <img src="${image(m)}" alt="${slot === 0 ? esc(m.caption || 'Ảnh trong album') : ''}" draggable="false">
        ${slot === 0 ? `<button class="album-card-more" data-act="photo" data-id="${p.id}" aria-label="Chi tiết ảnh">${icon('more', 18)}</button>` : ''}
        ${slot === 0 && m.caption ? `<span class="album-card-caption">${esc(m.caption)}</span>` : ''}
      </div>`;
    }).join('');
    return `<section class="album-screen">
      <div class="album-toolbar">
        <div class="album-toolbar-filter">
          ${all.length ? `<select id="albumAuthor" aria-label="Lọc theo người chụp"><option value="">Tất cả (${all.length} ảnh)</option>${contributors.map(id => `<option value="${id}" ${selected(view.albumAuthor, id)}>${esc(person(id).name)}</option>`).join('')}</select>` : `<span class="tiny">${all.length} ảnh trong album</span>`}
        </div>
        <div class="album-toolbar-actions">
          ${w.open ? ib('camera', 'Chụp ảnh vào album', 'capture-room') : ''}
          ${all.length ? `<button type="button" class="icon-btn ${view.albumGrid ? 'active' : ''}" data-act="album-layout" aria-label="${view.albumGrid ? 'Xem dạng xếp chồng' : 'Xem dạng lưới'}" aria-pressed="${Boolean(view.albumGrid)}">${icon(view.albumGrid ? 'gallery' : 'grid', 18)}</button>` : ''}
          ${D.host(state, u(), r) ? ib('settings', 'Chính sách album sau kết thúc', 'policy') : ''}
        </div>
      </div>
      ${showStatus ? `<div class="album-status-note ${w.open ? '' : 'closed'}">${icon(w.open ? 'clock' : 'lock', 16)}<span>${w.open ? `Mở góp ảnh đến ${date(w.deadline, true)}` : esc(w.reason)}</span></div>` : ''}
      ${!list.length ? empty(all.length ? 'Không có ảnh khớp bộ lọc' : 'Album chưa có ảnh', w.open ? 'Chụp một khoảnh khắc hoặc nhấn nút thư viện góc phải để thêm ảnh.' : 'Album đang ở chế độ chỉ xem lại.', w.open ? btn(icon('camera', 15) + ' Chụp ảnh', 'capture-room', 'primary small') : '') : view.albumGrid ? `<div class="photo-grid">${list.map(p => { const m = D.moment(state, p.momentId); return `<button class="photo-tile" data-act="album-pick" data-id="${p.id}" aria-label="${esc(m.caption || 'Xem ảnh')}"><img src="${image(m)}" alt="${esc(m.caption || 'Ảnh minh họa')}" loading="lazy"><span class="tile-info"><span class="row gap-sm">${avatar(m.ownerId, 'small')}${esc(person(m.ownerId).name)}</span><span>${date(p.createdAt)}</span></span></button>`; }).join('')}</div>` : `
      <div class="album-deck">
        <div class="album-deck-viewport">
          <div class="album-stage" id="albumStage" data-index="${idx}" data-total="${list.length}" aria-label="Vuốt ngang để xem các ảnh trong album">${stackSlots}</div>
        </div>
        <div class="album-deck-nav">
          <div class="album-deck-meta">${avatar(activeMoment.ownerId, 'small')}<div><strong>${esc(person(activeMoment.ownerId).name)}</strong><span>${ago(active.createdAt)}</span></div></div>
          <div class="album-deck-pager">
            <button type="button" class="icon-btn" data-act="album-prev" aria-label="Ảnh trước" ${idx <= 0 ? 'disabled' : ''}>${icon('back', 15)}</button>
            <span class="album-deck-count" role="status">${idx + 1} / ${list.length}</span>
            <button type="button" class="icon-btn" data-act="album-next" aria-label="Ảnh tiếp theo" ${idx >= list.length - 1 ? 'disabled' : ''}>${icon('arrow', 15)}</button>
          </div>
        </div>
        <div class="album-photo-reacts">${reactions(active, true)}${activeMoment.ownerId !== u() ? `<button class="idea-inline-btn" data-act="reply" data-id="${active.id}">${icon('chat', 14)} Nhắn riêng</button>` : ''}</div>
        <div class="album-inline-comments">
          <div class="album-inline-comments-head"><span>Bình luận ảnh (${photoComments.length})</span></div>
          <div class="album-inline-comments-list">
            ${photoComments.map(c => `<div class="album-inline-comment">${avatar(c.authorId, 'small')}<div class="album-inline-comment-body"><strong>${esc(person(c.authorId).name)}</strong><span>${esc(c.text)}</span><small>${ago(c.createdAt)}</small></div>${c.authorId === u() || D.host(state, u(), r) ? `<button data-act="delete-comment" data-id="${c.id}" class="tiny" aria-label="Xóa bình luận">${icon('trash', 13)}</button>` : ''}</div>`).join('') || '<p class="tiny" style="margin:2px 0">Chưa có bình luận cho ảnh này.</p>'}
          </div>
          ${w.open ? `<form class="album-inline-form" data-form="comment" data-kind="PHOTO" data-id="${active.id}" data-inline="1"><input name="text" required maxlength="1500" placeholder="Bình luận về ảnh này…" aria-label="Bình luận về ảnh này"><button class="btn primary" type="submit" aria-label="Gửi bình luận">${icon('send', 15)}</button></form>` : ''}
        </div>
      </div>`}
      <div class="album-fabs" aria-label="Thao tác nhanh album">
        ${w.open ? `<button type="button" class="album-fab secondary" data-act="add-from-library" aria-label="Thêm ảnh từ thư viện vào album" title="Thêm từ thư viện">${icon('gallery', 20)}</button>` : ''}
        <button type="button" class="album-fab primary" data-act="open-album-discussion" aria-label="Thảo luận chung album${unreadDiscussion ? `, ${unreadDiscussion} bình luận mới` : ''}" title="Thảo luận chung">${icon('chat', 21)}${unreadDiscussion ? `<span class="album-fab-badge">${unreadDiscussion}</span>` : ''}</button>
      </div>
    </section>`;
  }
  function tile(p, owned) { const m = owned ? p : D.moment(state, p.momentId); return `<button class="photo-tile" data-act="${owned ? 'manage' : 'photo'}" data-id="${owned ? m.id : p.id}" aria-label="${esc(m.caption || 'Mở khoảnh khắc')}"><img src="${image(m)}" alt="${esc(m.caption || 'Ảnh minh họa')}" loading="lazy"><span class="tile-info">${owned ? `<span>${date(m.createdAt)}</span>` : `<span class="row gap-sm">${avatar(m.ownerId, 'small')}${esc(person(m.ownerId).name)}</span><span>${date(p.createdAt)}</span>`}</span></button>`; }
  function commentList(kind, targetId) { const list = D.comments(state, u(), kind, targetId); return list.map(c => `<div class="comment-item">${avatar(c.authorId, 'small')}<div class="grow"><div class="row between"><strong>${esc(person(c.authorId).name)}</strong>${c.authorId === u() || D.host(state, u(), D.room(state, kind === 'PHOTO' ? D.placement(state, targetId)?.roomId : targetId)) ? `<button data-act="delete-comment" data-id="${c.id}" class="tiny" aria-label="${c.authorId === u() ? 'Xóa bình luận của bạn' : 'Gỡ bình luận nhóm'}">${icon('trash', 13)}</button>` : ''}</div><p>${esc(c.text)}</p><small>${ago(c.createdAt)}</small></div></div>`).join('') || '<p class="tiny mt">Chưa có bình luận. Mở một câu chuyện nhỏ nhé.</p>'; }
  function commentForm(kind, targetId) { return `<form class="comment-form" data-form="comment" data-kind="${kind}" data-id="${targetId}"><label class="grow" style="margin:0"><span class="tiny">${kind === 'PHOTO' ? 'Bình luận ảnh trong nhóm' : 'Bình luận chung album'}</span><textarea name="text" required maxlength="1500" aria-label="${kind === 'PHOTO' ? 'Bình luận ảnh trong nhóm' : 'Bình luận chung album'}" placeholder="Viết điều bạn muốn chia sẻ với nhóm…"></textarea></label><button class="btn primary" type="submit" aria-label="Gửi bình luận">${icon('send', 17)}</button></form>`; }
  function money(r) {
    const b = D.balances(r), approved = r.expenses.filter(e => e.state === 'APPROVED');
    const total = approved.reduce((n, e) => n + e.amount, 0), paid = approved.reduce((n, e) => n + (e.payers[u()] || 0), 0), bal = b[u()] || 0;
    const activeExpenses = r.expenses.filter(e => e.state !== 'DELETED'), debtsList = D.debts(r);
    return `<section class="money-summary">
      <div class="money-summary-top">
        <div><small>${bal >= 0 ? 'Bạn còn được nhận' : 'Bạn còn cần trả'}</small><strong>${cash(Math.abs(bal))}</strong></div>
        ${r.lifecycle !== 'ARCHIVED' ? `<button class="money-add-btn" data-act="expense-form">${icon('plus', 15)} Thêm chi</button>` : ''}
      </div>
      <div class="money-summary-sub">
        <div><span>Cả nhóm đã chi (${approved.length})</span><b>${cash(total)}</b></div>
        <div><span>Bạn đã ứng</span><b>${cash(paid)}</b></div>
      </div>
    </section>
    <div class="room-section-head"><h2>Cần thanh toán</h2></div>
    <div class="money-list">${debtsList.map(t => {
      const pending = r.settlements.find(x => x.from === t.from && x.to === t.to && x.amount === t.amount && x.state === 'PENDING');
      return `<div class="list-row">${avatar(t.from, 'small')}<div class="grow"><strong>${esc(person(t.from).name)} ${icon('arrow', 12)} ${esc(person(t.to).name)}</strong><small>${cash(t.amount)}</small></div>${pending ? btn('Chờ nhận', 'settlement-detail', 'soft small', `data-id="${pending.id}"`) : t.from === u() && r.lifecycle !== 'ARCHIVED' ? btn('Đã chuyển', 'settlement-form', 'small', `data-to="${t.to}" data-amount="${t.amount}"`) : '<span class="tiny">Chờ người trả</span>'}</div>`;
    }).join('') || '<div class="list-row"><span class="sub">Cả nhóm đã cân bằng.</span></div>'}</div>
    <div class="room-section-block">
      <div class="room-section-head"><h2>Các khoản chi (${activeExpenses.length})</h2></div>
      <div class="money-list">${activeExpenses.map(e => `<button class="list-row" data-act="expense-detail" data-id="${e.id}"><span class="avatar small" style="background:var(--pale)">${icon('wallet', 15)}</span><span class="grow"><strong>${esc(e.title)}</strong><small>${Object.keys(e.payers).filter(id => e.payers[id] > 0).map(id => esc(person(id).name)).join(', ')} ứng · ${Object.keys(e.shares).length} người</small>${e.state === 'PENDING' ? '<span class="pill orange">Chờ xác nhận</span>' : e.state === 'REJECTED' ? '<span class="pill orange">Đã từ chối</span>' : e.adjustment ? '<span class="pill purple">Chờ điều chỉnh</span>' : ''}</span><span class="amount">${cash(e.amount)}</span>${icon('arrow', 14)}</button>`).join('') || '<div class="list-row"><span class="sub">Chưa ghi khoản chi nào.</span></div>'}</div>
    </div>
    <details class="money-drawer"><summary>Số dư từng người (${Object.keys(b).length}) ${icon('down', 16)}</summary><div class="money-drawer-body">${Object.entries(b).map(([id, n]) => `<div class="list-row">${avatar(id, 'small')}<strong class="grow">${esc(person(id).name)}</strong><span class="amount ${n >= 0 ? 'positive' : 'negative'}">${n > 0 ? '+' : ''}${cash(n)}</span></div>`).join('')}</div></details>
    <details class="money-drawer"><summary>Lịch sử thanh toán (${r.settlements.length}) ${icon('down', 16)}</summary><div class="money-drawer-body">${r.settlements.map(t => `<button class="list-row" data-act="settlement-detail" data-id="${t.id}"><span class="grow"><strong>${esc(person(t.from).name)} gửi ${esc(person(t.to).name)}</strong><small>${{ PENDING: 'Chờ người nhận xác nhận', CONFIRMED: 'Đã xác nhận', REJECTED: 'Đã từ chối', CANCELLED: 'Đã hủy', REVERSED: 'Đã đảo hai bên' }[t.state]}${t.reverseRequestedBy && t.state === 'CONFIRMED' ? ' · Yêu cầu đảo' : ''}</small></span><span class="amount">${cash(t.amount)}</span></button>`).join('') || '<p class="tiny">Chưa có khoản chuyển nào.</p>'}</div></details>`;
  }
  function refreshOpenRoomModal(r) {
    if (!$('modal').open) return;
    const kind = $('modal').dataset.roomModal;
    if (kind === 'arrange') arrangePlanModal(r);
    else if (kind === 'notes') notesModal(r);
    else if (kind === 'schedule') scheduleModal(r);
    else if (kind === 'members') membersModal(r);
    else if (kind === 'album-discussion') albumDiscussionModal(r);
  }
  function roomPage() {
    const r = D.room(state, view.roomId);
    if (!D.member(state, u(), r)) return empty('Bạn không còn trong phòng này', 'Ảnh bạn chụp vẫn có trong thư viện của mình. Nội dung nhóm không còn truy cập được.', btn('Về kỷ niệm của tôi', 'nav', 'primary', 'data-page="library"'));
    return roomHeader(r) + ({ plan: planning, ideas: ideasTab, money, album }[view.roomTab] || planning)(r);
  }
  function library() {
    const all = D.ownMoments(state, u());
    const monthKey = n => new Date(n + 7 * D.HOUR).toISOString().slice(0, 7);
    const currentMonth = monthKey(D.now(state));
    const months = [...new Set([currentMonth, ...all.map(m => monthKey(m.createdAt))])].sort().reverse();
    const visibleMonths = view.libraryMonth ? months.filter(m => m === view.libraryMonth) : months;
    const calendar = key => {
      const [year, month] = key.split('-').map(Number);
      const days = new Date(Date.UTC(year, month, 0)).getUTCDate();
      const offset = (new Date(Date.UTC(year, month - 1, 1)).getUTCDay() + 6) % 7;
      const photos = all.filter(m => monthKey(m.createdAt) === key);
      return `<section class="memory-month"><div class="row between"><h2>Tháng ${month} <span>${year}</span></h2><span class="tiny">${photos.length} ảnh</span></div><div class="weekdays" aria-hidden="true">${['T2', 'T3', 'T4', 'T5', 'T6', 'T7', 'CN'].map(d => `<span>${d}</span>`).join('')}</div><div class="memory-calendar">${Array.from({ length: offset }, () => '<span class="calendar-gap"></span>').join('')}${Array.from({ length: days }, (_, index) => { const day = index + 1; const items = photos.filter(m => new Date(m.createdAt + 7 * D.HOUR).getUTCDate() === day); const today = key === currentMonth && day === new Date(D.now(state) + 7 * D.HOUR).getUTCDate(); return items.length ? `<button class="memory-day has-photo ${today ? 'today' : ''}" data-act="memory-day" data-id="${key}-${String(day).padStart(2, '0')}" aria-label="Ngày ${day} tháng ${month}: ${items.length} ảnh"><img src="${image(items[0])}" alt=""><span class="day-number">${day}</span>${items.length > 1 ? `<span class="day-count">${items.length}</span>` : ''}</button>` : `<span class="memory-day ${today ? 'today' : ''} ${key === currentMonth && day > new Date(D.now(state) + 7 * D.HOUR).getUTCDate() ? 'future' : ''}"><span>${day}</span></span>`; }).join('')}</div></section>`;
    };
    const list = all.filter(m => !view.libraryMonth || monthKey(m.createdAt) === view.libraryMonth);
    return `<section class="memories-screen"><div class="memories-intro"><span>${all.length} khoảnh khắc của bạn</span><button class="icon-btn" data-act="memory-layout" aria-label="${view.memoryGrid ? 'Xem lịch kỷ niệm' : 'Xem tất cả ảnh dạng lưới'}" aria-pressed="${view.memoryGrid}">${icon(view.memoryGrid ? 'rooms' : 'grid')}</button></div><label class="memory-month-filter"><span>Xem theo tháng</span><input type="month" id="libraryMonth" value="${view.libraryMonth}"></label>${view.libraryMonth ? btn('Xem mọi tháng', 'memory-clear', 'text small') : ''}${view.memoryGrid ? `<div class="history-grid memory-grid">${list.map(m => tile(m, true)).join('')}</div>` : visibleMonths.map(calendar).join('<div class="month-connector" aria-hidden="true"></div>')}${!list.length ? '<p class="memory-empty">Chụp một tấm hôm nay để lần sau còn nhìn lại.</p>' : ''}<p class="memory-footer">${icon('lock', 13)} Góc riêng của bạn · lưu cả ảnh đã góp vào kèo</p></section>`;
  }
  function composerValues() { const f = $('composerForm'); if (!f || !state.draft || view.uploadBusy || state.draft.unknownResult) return; const data = new FormData(f); Object.assign(state.draft, { caption: data.get('caption') || '', personalEnabled: data.has('personalEnabled'), audienceMode: data.get('audienceMode') || 'OWNER', roomId: data.get('roomId') || '', selectedFriends: data.getAll('friends') }); save(); }

  function photoActivity(p) {
    return state.reactions.filter(item => item.placementId === p.id && item.userId !== u() && !D.blocked(state, u(), item.userId));
  }
  function ownActivityBar(p) {
    const items = photoActivity(p);
    return `<div class="spring-own-activity"><button class="activity-summary" data-act="photo-activity" data-id="${p.id}">${icon('star', 18)}<strong>Hoạt động</strong><span class="avatar-stack">${items.slice(0,3).map(item=>avatar(item.userId,'small')).join('')}</span><span class="tiny">${items.length ? items.length + ' cảm xúc' : 'Chưa có cảm xúc'}</span></button>${ib('more','Quản lý ảnh của bạn','manage',`data-id="${p.momentId}"`)}</div>`;
  }
  function openActivity(id) {
    const p = D.placement(state,id), m = p && D.moment(state,p.momentId);
    D.check(p && D.visible(state,u(),p) && m.ownerId===u(),'NO_ACCESS','Chỉ xem hoạt động trên ảnh của bạn.');
    const items = photoActivity(p), names = {HEART:'Yêu thích',LAUGH:'Vui',WOW:'Ngạc nhiên',FIRE:'Tuyệt quá',SAD:'Buồn'};
    openModal('Hoạt động', `<div class="activity-list">${items.map(item=>`<div class="activity-person">${avatar(item.userId)}<span><strong>${esc(person(item.userId).name)}</strong><small>Đã thả ${names[item.type] || 'cảm xúc'}</small></span><span class="activity-emoji" aria-label="${names[item.type] || 'Cảm xúc'}">${emoji[item.type] || '❤️'}</span></div>`).join('') || '<div class="empty"><p>Chưa có cảm xúc nào.</p><span class="tiny">Cảm xúc bạn bè gửi cho ảnh này sẽ xuất hiện ở đây.</span></div>'}</div>`);
    $('modal').classList.add('activity-sheet');
  }
  function openFriendsMenu() {
    const peers = state.users.filter(p=>p.id!==u() && D.friends(state,u(),p.id) && !D.blocked(state,u(),p.id));
    const list = [{id:'',name:'Tất cả bạn bè'}, {id:u(),name:'Ảnh của tôi'}, ...peers];
    const photos = D.photos(state,u()), anchor = document.querySelector('[data-act="history-filter"]');
    const rect = anchor.getBoundingClientRect(), width = Math.min(320,window.innerWidth-32);
    openModal('Chọn ảnh muốn xem', `<div class="friends-menu-list">${list.map(item=>`<button class="friend-filter-row" data-act="history-author" data-id="${item.id}" aria-pressed="${view.author===item.id}">${item.id ? avatar(item.id) : '<span class="avatar all-friends-avatar">'+icon('users')+'</span>'}<span><strong>${esc(item.name)}</strong><small>${photos.filter(p=>!item.id || D.moment(state,p.momentId).ownerId===item.id).length} ảnh</small></span>${icon(view.author===item.id?'check':'arrow',18)}</button>`).join('')}</div>`);
    const modal=$('modal'); modal.classList.add('friends-menu');
    modal.style.setProperty('--friends-top',Math.min(rect.bottom+10,window.innerHeight-160)+'px');
    modal.style.setProperty('--friends-left',Math.max(16,Math.min(window.innerWidth-width-16,(rect.left+rect.right-width)/2))+'px');
    modal.style.setProperty('--friends-width',width+'px');
    anchor.setAttribute('aria-expanded','true');
  }
  function compactComposer(draft, rooms, peers) {
    const locked = view.uploadBusy || draft.unknownResult, sent = view.publishDone;
    const caption = draft.caption || '';
    const target = draft.personalEnabled ? {OWNER:'Chỉ mình tôi',ALL_FRIENDS_SNAPSHOT:'Tất cả bạn bè',SELECTED_FRIENDS:draft.selectedFriends.length+' bạn đã chọn'}[draft.audienceMode] : 'Chỉ album kèo';
    return `<form id="composerForm" class="quick-composer" data-form="publish">
      <input type="hidden" name="roomId" value="${esc(draft.roomId || '')}">
      ${draft.personalEnabled ? '<input type="hidden" name="personalEnabled" value="on">' : ''}
      <input type="hidden" name="audienceMode" value="${esc(draft.audienceMode)}">
      ${draft.selectedFriends.map(id=>`<input type="hidden" name="friends" value="${esc(id)}">`).join('')}
      <div class="quick-photo-space"><div class="quick-photo"><img src="${image(draft)}" alt="Ảnh vừa chụp"><label class="quick-caption"><span class="sr-only">Chú thích ảnh</span><textarea name="caption" rows="1" maxlength="280" placeholder="Thêm một lời nhắn…" ${locked?'readonly':''}>${esc(caption)}</textarea></label></div></div>
      <p id="uploadStatus" class="quick-status" role="status">${sent?'Đã gửi thành công':view.uploadBusy?'Đang gửi ảnh…':draft.unknownResult?'Chưa xác nhận kết quả. Thử lại để kiểm tra.':esc(target)+(draft.roomId?' · Album '+esc(D.room(state,draft.roomId)?.name || ''):'')}</p>
      <p class="form-error" role="alert" id="formError"></p>
      <div class="quick-send-row">${ib('close','Chụp lại','retake',locked?'disabled':'')}<button class="quick-send" type="submit" aria-label="${draft.pendingInput?'Kiểm tra hoặc thử lại':'Gửi ảnh'}" ${view.uploadBusy?'disabled':''}>${icon(sent?'check':'send',28)}<span>${sent?'Đã gửi':view.uploadBusy?'Đang gửi':draft.pendingInput?'Thử lại':'Gửi ảnh'}</span></button>${ib('settings','Chọn nơi đăng','capture-destinations',locked?'disabled':'')}</div>
      <div class="quick-recipients" aria-label="Chọn người xem ảnh"><button type="button" data-act="capture-audience" data-id="OWNER" aria-pressed="${draft.personalEnabled && draft.audienceMode==='OWNER'}" ${locked?'disabled':''}>${icon('lock',22)}<span>Chỉ mình tôi</span></button><button type="button" data-act="capture-audience" data-id="ALL_FRIENDS_SNAPSHOT" aria-pressed="${draft.personalEnabled && draft.audienceMode==='ALL_FRIENDS_SNAPSHOT'}" ${locked?'disabled':''}>${icon('users',22)}<span>Tất cả</span></button>${peers.map(p=>`<button type="button" data-act="capture-peer" data-id="${p.id}" aria-pressed="${draft.personalEnabled && (draft.audienceMode==='ALL_FRIENDS_SNAPSHOT' || draft.audienceMode==='SELECTED_FRIENDS' && draft.selectedFriends.includes(p.id))}" ${locked?'disabled':''}>${avatar(p.id,'small')}<span>${esc(p.name.split(' ')[0])}</span></button>`).join('')}</div>
      <button type="button" class="btn text small quick-save" data-act="save-draft" ${view.uploadBusy?'disabled':''}>Giữ nháp và để sau</button>
    </form>`;
  }
  function openCaptureDestinations() {
    composerValues();
    const draft=state.draft; D.check(draft && !view.uploadBusy && !draft.unknownResult,'IN_PROGRESS','Chưa thể thay đổi nơi đăng.');
    const rooms=state.rooms.filter(r=>D.member(state,u(),r)&&D.writable(r,D.now(state)).open), peers=state.users.filter(p=>p.id!==u()&&D.friends(state,u(),p.id)&&!D.blocked(state,u(),p.id));
    openModal('Gửi ảnh đến đâu?',`<form data-form="capture-dest"><label class="field">Album kèo<select name="roomId"><option value="">Không thêm vào album</option>${rooms.map(r=>`<option value="${r.id}" ${selected(draft.roomId,r.id)}>${esc(r.name)}</option>`).join('')}</select></label><label class="choice"><input type="checkbox" name="personalEnabled" ${draft.personalEnabled?'checked':''}>Chia sẻ cá nhân</label><label class="field">Người xem<select name="audienceMode"><option value="OWNER" ${selected(draft.audienceMode,'OWNER')}>Chỉ mình tôi</option><option value="ALL_FRIENDS_SNAPSHOT" ${selected(draft.audienceMode,'ALL_FRIENDS_SNAPSHOT')}>Tất cả bạn bè hiện tại</option><option value="SELECTED_FRIENDS" ${selected(draft.audienceMode,'SELECTED_FRIENDS')}>Các bạn được chọn bên dưới</option></select></label><div class="check-grid">${peers.map(p=>`<label class="choice"><input type="checkbox" name="friends" value="${p.id}" ${draft.selectedFriends.includes(p.id)?'checked':''}>${esc(p.name)}</label>`).join('')}</div>${formEnd('Xong')}</form>`);
  }

  function camera() {
    let draft = state.draft;
    if (draft && (draft.userId !== u() || D.now(state) - draft.createdAt >= 24 * D.HOUR)) { state.draft = null; draft = null; }
    if (!view.captured || !draft) {
      const recent = D.ownMoments(state, u())[0];
      return `<section class="camera-shell camera-home"><div class="camera-stage"><img src="${Scenes.image(view.scene)}" alt="Khung cảnh mẫu; chọn Dùng camera để mở máy ảnh"><video id="cameraVideo" autoplay playsinline muted hidden></video><div class="camera-top">${ib('bolt', 'Flash', 'camera-light')}<span id="cameraSourceStatus" class="camera-sample-label">${stream ? 'Camera đang mở' : 'Ảnh mẫu'}</span></div>${view.cameraRoomId ? `<span class="camera-context">${icon('users', 14)} ${esc(D.room(state, view.cameraRoomId)?.name || 'Album kèo')}</span>` : ''}</div><div class="camera-bottom"><button class="camera-thumbnail" data-act="nav" data-page="${view.experience === 'desk' ? 'feed' : 'library'}" aria-label="${view.experience === 'desk' ? 'Xem ảnh' : 'Mở ảnh của bạn'}"><img src="${recent ? image(recent) : Scenes.image('window')}" alt=""></button><button class="shutter" data-act="capture" aria-label="Chụp khoảnh khắc"></button>${ib('refresh', 'Đổi camera trước sau', 'camera-flip')}</div><div class="camera-source">${btn(icon('camera', 15) + (stream ? ' Camera đang mở' : ' Dùng camera'), 'camera-live', 'small')}${btn('Đổi ảnh mẫu', 'camera-scene', 'text small')}</div>${draft ? btn('Tiếp tục ảnh nháp', 'resume-draft', 'soft small resume-draft') : ''}<button class="history-entry" data-act="nav" data-page="feed">${view.experience === 'desk' ? icon('gallery', 18) + ' Xem ảnh ' + icon('arrow', 17) : 'Lịch sử ' + icon('down', 17)}</button></section>`;
    }
    const own = draft.attachMomentId && D.moment(state, draft.attachMomentId), source = own || draft;
    const rooms = state.rooms.filter(r => D.member(state, u(), r) && D.writable(r, D.now(state)).open);
    const peers = state.users.filter(v => v.id !== u() && D.friends(state, u(), v.id) && !D.blocked(state, u(), v.id));
    if (!own) return compactComposer(draft, rooms, peers);
    return `<div class="camera-shell"><div class="page-heading"><div><div class="eyebrow">Chọn đúng người, đúng nơi</div><h1>${own ? 'Chia sẻ thêm' : 'Một tấm'} <span class="serif">${own ? 'kỷ niệm.' : 'thật vui.'}</span></h1><p class="sub">${view.uploadBusy ? 'Đang mô phỏng đăng ảnh. Chưa báo thành công trước khi lưu xong.' : 'Kiểm tra nơi đăng trước khi chia sẻ.'}</p></div>${btn('Giữ nháp & quay lại', 'save-draft', 'small')}</div><div class="camera-preview"><img src="${image(source)}" alt="Ảnh chuẩn bị chia sẻ"></div><form id="composerForm" class="composer" data-form="publish"><label class="field">Chú thích${own ? `<p class="sub">${esc(own.caption || 'Không có chú thích')}</p>` : `<textarea name="caption" placeholder="Hôm nay có gì đáng nhớ?" maxlength="500" ${draft.unknownResult ? 'readonly' : ''}>${esc(draft.caption || '')}</textarea><span class="hint">Tối đa 280 ký tự sau chuẩn hóa. Chú thích giữ nguyên sau đăng trong bản đầu.</span>`}</label><h3>Đăng ở đâu?</h3><label class="field">Album của kèo<select name="roomId" ${view.uploadBusy || draft.unknownResult ? 'disabled' : ''}><option value="">Không góp vào album</option>${rooms.map(r => `<option value="${r.id}" ${selected(draft.roomId, r.id)}>${esc(r.name)}</option>`).join('')}</select></label>${draft.roomId && !rooms.some(r => r.id === draft.roomId) ? '<div class="callout warn">Album đã đóng hoặc bạn mất quyền. Chọn lại nơi đăng trước khi gửi.</div>' : ''}<label class="choice"><input type="checkbox" name="personalEnabled" ${draft.personalEnabled ? 'checked' : ''} ${view.uploadBusy || draft.unknownResult ? 'disabled' : ''}><span><strong>Thêm vào dòng cá nhân</strong><small>Bạn vẫn chọn riêng ai được xem. Không tự chia sẻ với tất cả bạn bè.</small></span></label>${draft.personalEnabled ? `<label class="field">Ai nhận phần chia sẻ cá nhân?<select name="audienceMode" ${view.uploadBusy || draft.unknownResult ? 'disabled' : ''}><option value="OWNER" ${selected(draft.audienceMode, 'OWNER')}>Chỉ mình tôi</option><option value="ALL_FRIENDS_SNAPSHOT" ${selected(draft.audienceMode, 'ALL_FRIENDS_SNAPSHOT')}>Tất cả bạn bè hiện tại (${peers.length})</option><option value="SELECTED_FRIENDS" ${selected(draft.audienceMode, 'SELECTED_FRIENDS')}>Chọn bạn cụ thể</option></select></label>${draft.audienceMode === 'SELECTED_FRIENDS' ? `<div class="check-grid">${peers.map(v => `<label class="choice"><input type="checkbox" name="friends" value="${v.id}" ${(draft.selectedFriends || []).includes(v.id) ? 'checked' : ''} ${view.uploadBusy || draft.unknownResult ? 'disabled' : ''}><span>${esc(v.name)}</span></label>`).join('')}</div>` : ''}` : ''}${draft.unknownResult ? '<div class="callout warn">Kết quả lần đăng trước chưa được xác nhận. Kiểm tra / thử lại cùng thao tác trước khi sửa ảnh hoặc nơi đăng.</div>' : ''}<div class="callout">${draft.roomId ? `Ảnh trong album dành cho thành viên hiện tại và người tham gia phòng sau này. Bình luận nhóm và tin nhắn riêng được giữ riêng.` : 'Chưa chọn album. Bạn có thể chỉ giữ ảnh cho mình hoặc chia sẻ cá nhân.'}</div>${view.uploadBusy ? '<div class="upload-progress"><span id="progressBar" style="width:15%"></span></div><p class="tiny" id="uploadStatus">Đang tải ảnh mẫu…</p>' : ''}<p class="form-error" role="alert" id="formError"></p><div class="row wrap mt">${!own ? btn('Chụp lại', 'retake', '', view.uploadBusy || draft.unknownResult ? 'disabled' : '') : ''}<button class="btn primary grow" type="submit" ${view.uploadBusy ? 'disabled' : ''}>${icon('send', 16)} ${draft.pendingInput ? 'Kiểm tra / thử lại cùng thao tác' : own ? 'Xác nhận chia sẻ thêm' : 'Đăng khoảnh khắc'}</button>${view.uploadBusy ? btn('Dừng trước khi đăng', 'cancel-upload', 'small') : ''}</div></form></div>`;
  }
  function inbox() {
    const list = state.conversations.filter(c => c.users.includes(u())).sort((a, b) => b.updatedAt - a.updatedAt);
    const peer = view.chatPeer; const c = peer && D.conversation(state, u(), peer);
    const msgs = c ? D.messages(state, u(), c.id) : [];
    const can = peer && D.canMessage(state, u(), peer);
    if (c) D.markRead(state, u(), c.id, c.sequence);
    return `<div class="inbox-layout ${peer ? 'chat-open' : ''}"><section class="inbox-list" aria-label="Danh sách hội thoại">${list.map(x => { const id = x.users.find(id => id !== u()), last = state.messages.filter(m => m.conversationId === x.id).slice(-1)[0], n = D.unread(state, u(), x); return `<button class="conversation-item ${peer === id ? 'active' : ''}" data-act="chat-peer" data-id="${id}">${avatar(id, n ? 'unread-avatar' : '')}<span class="grow"><strong>${esc(person(id).name)}</strong><small>${esc(last?.state === 'RECALLED' ? 'Tin nhắn đã thu hồi' : last?.text || 'Chưa có tin nhắn')}</small></span><span class="conversation-meta"><small>${last ? ago(last.createdAt) : ''}</small>${n ? `<span class="unread-indicator" aria-label="${n} tin chưa đọc"></span>` : ''}</span></button>`; }).join('') || '<div class="empty">Trả lời riêng một ảnh để bắt đầu câu chuyện.</div>'}<button class="new-chat" data-act="new-chat" aria-label="Tin nhắn mới">${icon('edit', 23)}</button></section><section class="chat-panel">${peer ? `<header class="chat-header"><button class="icon-btn" data-act="chat-back" aria-label="Về danh sách hội thoại">${icon('back', 18)}</button>${avatar(peer)}<div class="grow"><strong>${esc(person(peer).name)}</strong><small class="tiny" style="display:block">Chỉ hai bạn đọc được · chủ phòng không xem</small></div>${ib('more', 'Quản lý người dùng', 'person-actions', `data-id="${peer}"`)}</header><div class="chat-messages" id="chatMessages">${msgs.map(m => `<div class="message ${m.senderId === u() ? 'mine' : ''}">${m.referenceId && m.state !== 'RECALLED' ? reference(m.referenceId) : ''}<div class="bubble">${m.state === 'RECALLED' ? '<em>Tin nhắn đã được thu hồi</em>' : esc(m.text)}</div><div class="tiny"><span>${ago(m.createdAt)}</span>${m.senderId === u() && m.state === 'SENT' ? `<button data-act="recall" data-id="${m.id}">Thu hồi</button>` : m.senderId !== u() && m.state === 'SENT' ? `<button data-act="report" data-type="MESSAGE" data-id="${m.id}">Báo cáo</button>` : ''}</div></div>`).join('') || '<p class="tiny">Bắt đầu bằng một lời chào. Tin nhắn này không được gửi vào album.</p>'}</div>${view.referenceId ? `<div class="pending-reference">${D.visible(state, u(), D.placement(state, view.referenceId)) ? `<img src="${image(D.moment(state, D.placement(state, view.referenceId).momentId))}" alt="Ảnh đang trả lời">` : ''}<span class="grow">Đang trả lời riêng một ảnh</span>${ib('close', 'Bỏ tham chiếu ảnh', 'clear-reference')}</div>` : ''}${!can ? '<div class="callout warn" style="margin:12px">Chưa thể nhắn mới: cần là bạn bè hoặc cùng phòng, và không chặn nhau. Lịch sử chữ vẫn được giữ.</div>' : ''}<form class="chat-compose" data-form="message"><label class="grow"><span class="tiny">Tin nhắn riêng cho ${esc(person(peer).name)}</span><textarea name="text" required placeholder="Gửi tin nhắn…" ${can ? '' : 'disabled'}></textarea></label><button class="btn primary" type="submit" aria-label="Gửi tin nhắn riêng" ${can ? '' : 'disabled'}>${icon('send', 18)}</button></form>` : empty('Một góc trò chuyện riêng', 'Chọn hội thoại hoặc trả lời riêng từ một khoảnh khắc.', btn('Chọn người để nhắn', 'new-chat', 'soft'))}</section></div>`;
  }
  function reference(id) { const p = D.placement(state, id); return D.visible(state, u(), p) ? `<button class="message-reference" data-act="photo" data-id="${id}" aria-label="Mở ảnh được trả lời"><img src="${image(D.moment(state, p.momentId))}" alt="Ảnh tham chiếu trong tin nhắn"></button>` : '<div class="reference-unavailable">Ảnh không còn khả dụng với bạn.</div>'; }
  function render() {
    resetSpring();
    $('app').innerHTML = shell(({ feed, rooms: roomList, room: roomPage, library, camera, inbox }[view.page] || feed)());
    paintSpring(0);
    if (view.liveCamera && view.page === 'camera' && !view.captured && !stream && !cameraStarting) {
      startCamera(view.facing).catch(e => { view.liveCamera = false; toast(e.message || 'Không mở được camera. Bạn vẫn dùng được ảnh mẫu.'); });
    }
    if (stream && view.page === 'camera' && !view.captured) { const video = $('cameraVideo'); if (video) { video.hidden = false; video.srcObject = stream; } }
    const selectedThumb = document.querySelector?.('.desk-thumb.selected');
    const filmstrip = document.querySelector?.('.desk-filmstrip');
    if (selectedThumb && filmstrip) filmstrip.scrollLeft = Math.max(0, selectedThumb.offsetLeft - filmstrip.offsetLeft - filmstrip.clientWidth / 2 + selectedThumb.clientWidth / 2);
    if (view.page === 'inbox') { const panel = $('chatMessages'); if (panel) panel.scrollTop = panel.scrollHeight; save(); }
  }
  function photoDetail(id) {
    const p = D.placement(state, id); D.check(D.visible(state, u(), p), 'NO_ACCESS', 'Ảnh không còn khả dụng.');
    const m = D.moment(state, p.momentId), r = p.kind === 'ROOM' && D.room(state, p.roomId), w = r && D.writable(r, D.now(state));
    openModal(p.kind === 'ROOM' ? 'Khoảnh khắc trong album nhóm' : 'Khoảnh khắc chia sẻ cá nhân', `<div class="photo-detail-grid"><div><div class="detail-media"><img src="${image(m)}" alt="${esc(m.caption)}"></div><p class="tiny mt">${m.imageUri ? 'Ảnh chụp trong prototype' : 'Ảnh minh họa'} · ${date(m.createdAt, true)}</p>${p.kind === 'ROOM' ? `<button class="btn text small" data-act="open-album" data-id="${r.id}">${icon('gallery', 16)} Album ${esc(r.name)}</button>` : '<p class="tiny">Phần chia sẻ cá nhân không hiển thị thông tin album nhóm.</p>'}</div><div><div class="detail-author">${avatar(m.ownerId)}<span class="grow"><strong>${esc(person(m.ownerId).name)}</strong><small class="tiny" style="display:block">${ago(p.createdAt)}</small></span>${m.ownerId === u() ? ib('settings', 'Quản lý nơi chia sẻ', 'manage', `data-id="${m.id}"`) : ib('flag', 'Báo cáo ảnh', 'report', `data-type="PLACEMENT" data-id="${p.id}"`)}</div><p class="detail-caption">${esc(m.caption || 'Một khoảnh khắc muốn giữ lại.')}</p>${reactions(p)}${m.ownerId !== u() ? btn(icon('chat', 16) + ' Trả lời riêng cho ' + esc(person(m.ownerId).name), 'reply', 'soft wide mt', `data-id="${p.id}" ${D.canMessage(state, u(), m.ownerId) ? '' : 'disabled'}`) : ''}<div class="detail-interactions">${p.kind === 'ROOM' ? `<div class="row between"><h3>Bình luận trong nhóm</h3><span class="tiny">${D.comments(state, u(), 'PHOTO', p.id).length}</span></div><div class="detail-comments">${commentList('PHOTO', p.id)}</div>${w.open ? commentForm('PHOTO', p.id) : `<p class="tiny mt">${esc(w.reason)}. Bình luận đã gửi vẫn xem được.</p>`}` : '<p class="sub">Muốn nói riêng với tác giả? Dùng Trả lời riêng. Phần cá nhân không có bình luận nhóm.</p>'}</div>${r && D.host(state, u(), r) && m.ownerId !== u() ? btn('Gỡ ảnh khỏi album', 'remove-place', 'danger small mt', `data-id="${p.id}"`) : ''}</div></div>`, true);
    $('modal').dataset.photoId = id;
  }
  function manageMoment(id) {
    const m = D.moment(state, id); D.check(m?.ownerId === u() && m.status === 'PUBLISHED', 'NO_ACCESS', 'Không tìm thấy ảnh của bạn.');
    const list = state.placements.filter(p => p.momentId === id && p.status === 'ACTIVE');
    openModal('Ảnh của bạn đang được chia sẻ ở đâu?', `<div class="camera-preview" style="max-width:220px"><img src="${image(m)}" alt="${esc(m.caption)}"></div><p>${esc(m.caption || 'Không có chú thích')}</p>${list.map(p => `<div class="manage-place">${icon(p.kind === 'ROOM' ? 'users' : 'eye', 19)}<span class="grow"><strong>${p.kind === 'ROOM' ? 'Album ' + esc(p.roomNameAtPlacement) : { OWNER: 'Chỉ mình tôi', SELECTED_FRIENDS: 'Chia sẻ cho bạn đã chọn', ALL_FRIENDS_SNAPSHOT: 'Bạn bè tại thời điểm đăng' }[p.audienceMode]}</strong><small class="tiny" style="display:block">${p.kind === 'ROOM' ? D.member(state, u(), D.room(state, p.roomId)) ? 'Nội dung nhóm có quyền riêng' : 'Bạn đã rời phòng · vẫn quản lý được ảnh của mình' : 'Không cấp quyền vào album nhóm'}</small></span>${btn('Gỡ', 'remove-place', 'small', `data-id="${p.id}"`)}</div>`).join('') || '<div class="callout">Ảnh đang chỉ còn trong thư viện của bạn.</div>'}<div class="row wrap mt">${btn('Chia sẻ thêm nơi khác', 'attach', 'soft', `data-id="${m.id}"`)}${btn('Xóa ảnh ở mọi nơi', 'delete-moment', 'danger', `data-id="${m.id}"`)}</div><p class="tiny mt">Gỡ một nơi không xóa ảnh gốc. Xóa mọi nơi thu hồi cả ảnh tham chiếu trong tin nhắn, còn đoạn chữ đã gửi vẫn giữ.</p>`);
  }
  function confirm(title, text, act, attrs = '', danger = false) { openModal(title, `<p class="sub">${esc(text)}</p><div class="modal-actions">${btn('Để sau', 'close')}${btn(title, act, danger ? 'danger' : 'primary', attrs)}</div>`); }
  function policyForm() {
    const r = D.room(state, view.roomId); D.requireHost(state, u(), r);
    const w = D.writable(r, D.now(state));
    openModal('Album sau khi kèo kết thúc', `<p class="sub">Bạn chọn cách cả nhóm tiếp tục đóng góp ảnh, bình luận và cảm xúc. Xóa dữ liệu của chính mình vẫn được phép.</p><form data-form="policy" class="policy-options">${[['VIEW_ONLY', 'Chỉ xem lại', 'Giữ nguyên kỷ niệm, không thêm ảnh, bình luận hoặc cảm xúc mới.'], ['OPEN', 'Tiếp tục đóng góp', 'Mọi người có thể bổ sung cho đến khi bạn đổi thiết lập hoặc lưu trữ chung.'], ['WINDOWED', 'Đóng góp trong một khoảng thời gian', 'Hạn tính từ thời điểm kèo kết thúc; không tính từ lần sửa thiết lập.']].map(([value, name, text]) => `<label class="choice"><input type="radio" name="mode" value="${value}" ${r.policy.mode === value ? 'checked' : ''}><span><strong>${name}</strong><small>${text}</small></span></label>`).join('')}<label class="field">Thời hạn nếu chọn có giới hạn (giờ)<input name="hours" type="number" min="1" max="720" step="1" value="${r.policy.windowHours || 72}"><span class="hint">72 giờ = 3 ngày · từ 1 đến 720 giờ là giới hạn đề xuất để review.</span></label>${r.endedAt ? `<div class="callout">Kèo đã kết thúc lúc ${date(r.endedAt, true)} (GMT+7). Nếu hạn mới đã qua, album khóa đóng góp ngay.${w.deadline ? ` Hạn hiện tại: ${date(w.deadline, true)}.` : ''}</div>` : '<p class="tiny">Kèo đang hoạt động nên album vẫn mở. Chế độ này có hiệu lực khi bạn kết thúc kèo.</p>'}${formEnd('Lưu thiết lập')}</form>`);
  }
  function expenseForm(id) {
    const r = D.room(state, view.roomId); D.requireMember(state, u(), r); const e = id ? r.expenses.find(x => x.id === id) : null;
    if (e) D.check(e.createdBy === u() && e.state === 'APPROVED', 'NO_ACCESS', 'Chỉ sửa khoản đã xác nhận do chính bạn tạo.');
    const payerIds = e ? Object.keys(e.payers).filter(id => e.payers[id] > 0) : [u()];
    openModal(e ? 'Điều chỉnh khoản chi' : 'Ghi một khoản chi', `<form data-form="expense" data-id="${id || ''}" id="expenseForm"><label class="field">Tên khoản chi<input name="title" required maxlength="160" value="${esc(e?.title || '')}" placeholder="Ví dụ: Cà phê sáng"></label><label class="field">Tổng số tiền (VND)<input name="amount" type="number" required min="1" max="100000000" step="1" value="${e?.amount || ''}" placeholder="280000"></label><label class="field">Ai đã trả?<select name="payer">${r.members.map(id => `<option value="${id}" ${selected(payerIds[0], id)}>${esc(person(id).name)}</option>`).join('')}</select></label><label class="inline-check"><input type="checkbox" name="multi" ${payerIds.length > 1 ? 'checked' : ''}>Có nhiều người cùng ứng tiền</label><div id="payersInputs" ${payerIds.length > 1 ? '' : 'hidden'}>${r.members.map(id => `<div class="field-inline"><label for="pay_${id}">${esc(person(id).name)} đã ứng</label><input class="split-input" id="pay_${id}" name="pay_${id}" type="number" min="0" step="1" value="${e?.payers[id] || 0}" aria-label="Số tiền ${esc(person(id).name)} đã ứng"></div>`).join('')}</div><label class="field">Cách chia<select name="method"><option value="equal">Chia đều, phần lẻ theo ID cố định</option><option value="custom" ${e ? 'selected' : ''}>Nhập phần riêng từng người</option></select></label><p class="tiny">Người đã trả không bắt buộc nằm trong tập sử dụng.</p>${r.members.map(id => `<div class="field-inline"><label class="row"><input type="checkbox" name="people" value="${id}" ${!e || Object.hasOwn(e.shares, id) ? 'checked' : ''}>${esc(person(id).name)}</label><input name="share_${id}" type="number" min="0" step="1" value="${e?.shares[id] || 0}" class="split-input share-input" ${e ? '' : 'hidden'} aria-label="Phần tiền của ${esc(person(id).name)}"></div>`).join('')}<p class="tiny" id="splitPreview">Tổng phần chia phải khớp đúng tổng khoản chi.</p><label class="field">Ghi chú<textarea name="note" maxlength="1000">${esc(e?.note || '')}</textarea></label><div class="callout">Nếu ghi hộ người đã ứng, khoản chi chờ chính người đó xác nhận trước khi tính sổ.${e && r.settlements.some(t => ['CONFIRMED', 'REVERSED'].includes(t.state)) ? ' Đã có thanh toán: thay đổi cần các bên liên quan đồng ý, bản cũ vẫn có hiệu lực đến lúc đó.' : ''}</div>${formEnd(e ? 'Gửi điều chỉnh' : 'Lưu khoản chi')}</form>`);
  }
  function expenseDetail(id) {
    const r = D.room(state, view.roomId), e = r.expenses.find(x => x.id === id); D.requireMember(state, u(), r); D.check(e, 'NO_ACCESS', 'Không tìm thấy khoản chi.');
    openModal(e.title, `<div class="stat accent"><small>Tổng khoản chi</small><strong>${cash(e.amount)}</strong><span>${e.state === 'APPROVED' ? 'Đã tính vào số dư' : 'Chưa tính vào số dư'}</span></div><h3 class="mt">Người đã ứng</h3>${Object.entries(e.payers).filter(([, n]) => n > 0).map(([id, n]) => `<div class="list-row">${avatar(id, 'small')}<strong class="grow">${esc(person(id).name)}</strong><span>${cash(n)}</span></div>`).join('')}<h3 class="mt">Phần mỗi người</h3>${Object.entries(e.shares).map(([id, n]) => `<div class="list-row">${avatar(id, 'small')}<strong class="grow">${esc(person(id).name)}</strong><span>${cash(n)}</span></div>`).join('')}<p class="sub mt">${esc(e.note)}</p>${e.state === 'PENDING' ? `<div class="callout warn">Chờ người ứng tiền xác nhận: ${e.required.filter(id => !e.approvals.includes(id)).map(id => esc(person(id).name)).join(', ')}.</div>${e.required.includes(u()) && !e.approvals.includes(u()) ? `<div class="row wrap">${btn('Tôi xác nhận khoản ghi hộ', 'expense-approve', 'primary', `data-id="${e.id}" data-value="yes"`)}${btn('Từ chối', 'expense-approve', 'danger', `data-id="${e.id}" data-value="no"`)}</div>` : ''}` : ''}${e.adjustment ? `<div class="callout warn"><strong>Đang đề nghị điều chỉnh thành ${cash(e.adjustment.data.amount)}</strong>Chờ: ${e.adjustment.required.filter(id => !e.adjustment.approvals.includes(id)).map(id => esc(person(id).name)).join(', ')}. Sổ vẫn tính bản đang có.</div>${e.adjustment.required.includes(u()) && !e.adjustment.approvals.includes(u()) ? btn('Đồng ý điều chỉnh', 'adjustment-approve', 'primary', `data-id="${e.id}"`) : ''}` : ''}${e.createdBy === u() && e.state === 'APPROVED' && r.lifecycle !== 'ARCHIVED' ? btn('Sửa / đề nghị điều chỉnh', 'expense-form', 'soft mt', `data-id="${e.id}"`) : ''}${e.createdBy === u() && !r.settlements.some(t => ['CONFIRMED', 'REVERSED'].includes(t.state)) ? btn('Xóa khoản do tôi tạo', 'expense-delete', 'danger mt', `data-id="${e.id}"`) : ''}<p class="tiny mt">${e.history.length} bản sửa trước được giữ trong lịch sử.</p>`);
  }
  function settlementDetail(id) {
    const r = D.room(state, view.roomId), t = r.settlements.find(x => x.id === id); D.requireMember(state, u(), r); D.check(t, 'NO_ACCESS', 'Khoản chuyển không còn khả dụng.');
    openModal('Ghi nhận thanh toán', `<div class="row mb">${avatar(t.from)}<strong>${esc(person(t.from).name)}</strong>${icon('arrow', 18)}${avatar(t.to)}<strong>${esc(person(t.to).name)}</strong></div><div class="stat accent"><small>Số tiền ghi nhận</small><strong>${cash(t.amount)}</strong><span>${t.state}</span></div><div class="callout mt">App không chuyển tiền. Chỉ người nhận tự xác nhận sau khi đã nhận tiền thực tế; chủ phòng không có quyền xác nhận thay.</div>${t.state === 'PENDING' ? `<div class="row wrap mt">${t.to === u() ? `${btn('Tôi đã nhận đủ tiền', 'settlement-action', 'primary', `data-id="${id}" data-action="confirm"`)}${btn('Chưa nhận / từ chối', 'settlement-action', '', `data-id="${id}" data-action="reject"`)}` : ''}${t.from === u() ? btn('Hủy ghi nhận đang chờ', 'settlement-action', 'danger', `data-id="${id}" data-action="cancel"`) : ''}</div>` : ''}${t.state === 'CONFIRMED' && [t.from, t.to].includes(u()) ? t.reverseRequestedBy ? `<div class="callout warn">${esc(person(t.reverseRequestedBy).name)} yêu cầu đảo khoản này. Lịch sử vẫn được giữ.</div>${t.reverseRequestedBy !== u() ? btn('Đồng ý đảo giao dịch', 'settlement-action', 'danger', `data-id="${id}" data-action="reverse-confirm"`) : ''}` : btn('Đề nghị đảo vì ghi nhầm', 'settlement-action', 'danger mt', `data-id="${id}" data-action="reverse-request"`) : ''}`);
  }
  function profile() {
    openModal('Bạn bè và quyền riêng tư', `<div class="row mb">${avatar(u(), 'large')}<span><h2>${esc(person(u()).name)}</h2><span class="tiny">Danh tính mẫu để thử tương tác và phân quyền</span></span></div><details class="prototype-tools"><summary>Công cụ prototype</summary><p class="tiny">Dữ liệu giả, chỉ lưu trên trình duyệt.</p><label class="field" for="demoUser">Xem với vai<select id="demoUser">${state.users.map(p => `<option value="${p.id}" ${selected(u(), p.id)}>${esc(p.name)}</option>`).join('')}</select></label>${btn('Thử tình huống', 'scenarios', 'wide')}</details><h3>Lời mời đang nhận</h3>${state.friendRequests.filter(x => x.to === u()).map(x => `<div class="list-row">${avatar(x.from)}<strong class="grow">${esc(person(x.from).name)}</strong>${btn('Chấp nhận', 'relation', 'soft small', `data-id="${x.from}" data-action="accept"`)}</div>`).join('') || '<p class="tiny">Chưa có lời mời mới.</p>'}<h3 class="mt">Bạn bè và người quen</h3>${state.users.filter(p => p.id !== u()).map(p => { const blocking = state.blocks.some(b => b.from === u() && b.to === p.id); return `<div class="list-row">${avatar(p.id)}<span class="grow"><strong>${esc(p.name)}</strong><small>${blocking ? 'Bạn đang chặn' : D.friends(state, u(), p.id) ? 'Bạn bè' : 'Chưa kết bạn'}</small></span>${btn('Tùy chọn', 'person-actions', 'small', `data-id="${p.id}"`)}</div>`; }).join('')}<div class="callout">Hủy kết bạn thu hồi phần chia sẻ cá nhân cũ. Ảnh nhóm xét quyền phòng riêng. Chặn còn ẩn nội dung hai chiều trong album chung; không xóa dữ liệu của người thứ ba.</div>`);
  }
  function tour() { openModal('Thử một vòng Kèo', `<p class="sub">Các thao tác ở đây chỉ thay dữ liệu trên trình duyệt. Mở avatar → Công cụ prototype → Xem với vai để chuyển người, không cần tài khoản thật.</p>${[['1', 'Tạo kèo và mời bạn', 'Tạo phòng mới rỗng, hoặc dùng DALAT26 / TOINAY / BIEN26 để tham gia dữ liệu mẫu.'], ['2', 'Thêm ý và bình chọn xuyên suốt', 'Còn đang đi chơi vẫn thêm ý, đổi phiếu. Chủ phòng cập nhật lịch thành phiên bản mới, giữ lịch cũ và các chặng đã hoàn thành.'], ['3', 'Chia tiền và xác nhận', 'Ghi chi đều/riêng, một hay nhiều người ứng. Đổi vai người trả để duyệt ghi hộ; người nhận mới được xác nhận nhận tiền.'], ['4', 'Chụp cho album và bạn bè', 'Từ album chọn Chụp: album có sẵn, cá nhân tắt. Bật cá nhân rồi tự chọn người nhận để thử đăng cả hai.'], ['5', 'Bình luận chung khác với nhắn riêng', 'Mở ảnh nhóm để bình luận; Trả lời riêng mở inbox hai người. Cảm xúc không dùng chung hai nơi đăng.'], ['6', 'Kết thúc và hạn đóng góp', 'Host thiết lập Chỉ xem / Tiếp tục / Có hạn. Dùng Thử tình huống để tăng 96 giờ và quan sát album đóng.'], ['7', 'Rời nhóm, gỡ ảnh và chặn', 'Người rời mất album nhưng giữ ảnh mình trong thư viện. Gỡ một nơi khác với xóa mọi nơi.']].map(([n, title, text]) => `<div class="tour-step"><span class="tour-number">${n}</span><span><strong>${title}</strong><p>${text}</p></span></div>`).join('')}<div class="modal-actions">${btn('Bắt đầu ở kèo Đà Lạt', 'tour-start', 'primary')}</div>`); }
  function scenarios() { openModal('Thử quyền và các tình huống biên', `<p class="sub">Các công cụ này thuộc bản prototype, không là thao tác trong app thật.</p><div class="list-row"><div class="grow"><strong>Đồng hồ mô phỏng</strong><small>Hiện lệch ${state.clockOffset / D.HOUR} giờ so với thời gian thiết bị.</small></div>${btn('+96 giờ', 'clock-shift', 'small', 'data-hours="96"')}${btn('Về giờ thật', 'clock-reset', 'small')}</div><div class="list-row"><div class="grow"><strong>Mất mạng</strong><small>Không báo gửi thành công khi offline; ảnh vẫn là nháp.</small></div>${btn(state.online ? 'Thử mất mạng' : 'Kết nối lại', 'network', 'small')}</div><label class="choice"><input type="checkbox" id="simulateUploadFail" ${view.uploadFailure ? 'checked' : ''}><span><strong>Lần đăng kế tiếp tải lỗi</strong><small>Nháp được giữ, không có bài đăng một phần.</small></span></label><label class="choice"><input type="checkbox" id="simulateUnknown" ${view.unknownResult ? 'checked' : ''}><span><strong>Mất phản hồi sau khi đã đăng</strong><small>Thử lại cùng thao tác sẽ trả đúng ảnh cũ, không đăng trùng.</small></span></label><div class="callout"><strong>Cần biết khi review</strong>Prototype làm việc với dữ liệu mô phỏng. Camera cần trình duyệt và quyền thiết bị. Không có đăng nhập thật, đồng bộ liên máy, push, storage hay Google Calendar thật.</div>${btn('Xem hướng dẫn các luồng', 'tour', 'soft wide')}<div class="danger-zone">${btn('Đặt lại dữ liệu prototype', 'reset-prompt', 'danger wide')}</div>`); }
  function roomForm(join) { openModal(join ? 'Tham gia một kèo' : 'Bắt đầu một kèo mới', `<form data-form="${join ? 'join-room' : 'create-room'}"><p class="sub">Bạn đang là ${esc(person(u()).name)}. Không tự thêm thành viên hoặc dữ liệu mẫu vào phòng mới.</p><label class="field">${join ? 'Mã phòng' : 'Tên kèo'}<input name="name" required maxlength="100" placeholder="${join ? 'DALAT26' : 'Ví dụ: một tối thứ Sáu cùng nhau'}"></label>${join ? '<p class="tiny">Mã mẫu có thể thử: DALAT26, TOINAY, BIEN26.</p>' : '<label class="field">Khu vực hẹn (tùy chọn)<input name="region" maxlength="120" placeholder="Ví dụ: Quận 3, TP. Hồ Chí Minh"></label>'}${formEnd(join ? 'Xem và tham gia phòng mẫu' : 'Tạo kèo')}</form>`); }
  function beginCapture(rid, attachId) {
    stopCamera(); view.cameraRoomId = rid || null;
    if (attachId) { state.draft = { userId: u(), createdAt: D.now(state), attachMomentId: attachId, roomId: rid || '', personalEnabled: false, audienceMode: 'OWNER', selectedFriends: [] }; view.captured = true; }
    else view.captured = false;
    go('camera');
  }
  async function startCamera(facing = 'environment') {
    D.check(navigator.mediaDevices?.getUserMedia, 'CAMERA_UNAVAILABLE', 'Camera chưa khả dụng trong trình duyệt này. Bạn vẫn dùng ảnh mẫu để thử luồng.');
    if (cameraStarting) return;
    cameraStarting = true; stopCamera();
    try {
      const acquired = await navigator.mediaDevices.getUserMedia({ video: { facingMode: { ideal: facing } }, audio: false });
      if (view.page !== 'camera' || view.captured) { acquired.getTracks().forEach(t => t.stop()); return; }
      stream = acquired; view.liveCamera = true; view.facing = facing;
      const video = $('cameraVideo');
      if (video) { video.hidden = false; video.srcObject = stream; await video.play(); if ($('cameraSourceStatus')) $('cameraSourceStatus').textContent = 'Camera đang mở'; }
    } finally { cameraStarting = false; }
  }
  function capture() {
    const video = $('cameraVideo'); let imageUri = null;
    if (stream && video?.videoWidth) { const canvas = document.createElement('canvas'); canvas.width = 1024; canvas.height = 1024; const side = Math.min(video.videoWidth, video.videoHeight); canvas.getContext('2d').drawImage(video, (video.videoWidth - side) / 2, (video.videoHeight - side) / 2, side, side, 0, 0, 1024, 1024); imageUri = canvas.toDataURL('image/jpeg', 0.82); }
    stopCamera(); state.draft = { userId: u(), createdAt: D.now(state), scene: view.scene, imageUri, caption: '', roomId: view.cameraRoomId || '', personalEnabled: !view.cameraRoomId, audienceMode: 'OWNER', selectedFriends: [] }; view.captured = true; save(); render();
  }
  async function publish() {
    composerValues(); D.check(!view.uploadBusy, 'IN_PROGRESS', 'Thao tác đang được xử lý.'); online(); const draft = state.draft; D.check(draft, 'NO_DRAFT', 'Hãy chụp một ảnh trước.');
    let input = draft.pendingInput;
    if (!input) { const destinations = {}; if (draft.roomId) destinations.roomId = draft.roomId; if (draft.personalEnabled) destinations.personal = D.audience(state, u(), draft.audienceMode, draft.selectedFriends); input = { key: token(), destinations, ...(draft.attachMomentId ? { momentId: draft.attachMomentId } : { caption: draft.caption, scene: draft.scene, imageUri: draft.imageUri }) }; }
    draft.pendingInput = input; const actor = u(), operation = ++view.uploadToken; view.uploadBusy = true; render();
    try {
      await new Promise(resolve => setTimeout(resolve, 500)); if (operation !== view.uploadToken) return;
      if (view.uploadFailure) { view.uploadFailure = false; D.fail('UPLOAD_FAILED', 'Tải ảnh chưa thành công. Nháp vẫn giữ, chưa chia sẻ cho ai.'); }
      if ($('progressBar')) $('progressBar').style.width = '70%'; if ($('uploadStatus')) $('uploadStatus').textContent = 'Đang kiểm tra nơi đăng, người nhận và thời hạn…';
      await new Promise(resolve => setTimeout(resolve, 600)); if (operation !== view.uploadToken) return; online(); D.check(actor === u(), 'ACCOUNT_CHANGED', 'Đã đổi người dùng, thao tác chưa tiếp tục.');
      const result = draft.attachMomentId ? D.attach(state, actor, input) : D.publish(state, actor, input); save();
      if (view.unknownResult) { view.unknownResult = false; D.fail('UNKNOWN_RESULT', 'Chưa nhận được phản hồi. Giữ nguyên thao tác và chọn Kiểm tra / thử lại; không tạo ảnh mới.'); }
      view.publishDone = true; render();
      await new Promise(resolve=>setTimeout(resolve,300)); if (operation !== view.uploadToken) return;
      view.publishDone = false; view.uploadBusy = false; state.draft = null; view.captured = false; save();
      if (view.experience === 'desk' && !draft.attachMomentId) {
        const visible = D.photos(state, u()).find(p => result.placementIds.includes(p.id));
        view.historyId = visible?.id || view.historyId;
        view.author = ''; view.historyGrid = false;
        if (visible) go('feed'); else if (input.destinations.roomId) roomGo(input.destinations.roomId,'album'); else go('library');
      } else if (input.destinations.roomId) roomGo(input.destinations.roomId, 'album'); else go('library'); toast(`Đã đăng thành công ${result.placementIds.length} nơi. Thư viện giữ một ảnh.`);
    } catch (e) { view.uploadBusy = false; if (e.code === 'UNKNOWN_RESULT') draft.unknownResult = true; save(); render(); error(e); }
  }
  function formData(form) { return new FormData(form); }
  async function submit(form) {
    const data = formData(form), type = form.dataset.form, r = D.room(state, view.roomId), id = form.dataset.id;
    if (type === 'publish') return publish();
    if (type === 'capture-dest') {
      D.check(state.draft && !view.uploadBusy && !state.draft.unknownResult,'IN_PROGRESS','Chưa thể thay đổi nơi đăng.');
      Object.assign(state.draft,{roomId:data.get('roomId')||'',personalEnabled:data.has('personalEnabled'),audienceMode:data.get('audienceMode'),selectedFriends:data.getAll('friends')});
      save(); closeModal(); return render();
    }
    online();
    if (type === 'create-room') { const created = D.createRoom(state, u(), data.get('name'), data.get('region')); closeModal(); save(); roomGo(created.id); return toast('Đã tạo phòng mẫu rỗng. Mã mời chỉ dùng trong dữ liệu trình duyệt này.'); }
    if (type === 'join-room') { const joined = D.joinRoom(state, u(), data.get('name')); closeModal(); save(); roomGo(joined.id); return toast('Đã tham gia dữ liệu phòng mẫu.'); }
    if (type === 'idea') D.addIdea(state, u(), r.id, { title: data.get('title'), note: data.get('note'), cost: data.get('cost') === '' ? null : Number(data.get('cost')), duration: data.get('duration') === '' ? null : Number(data.get('duration')) }, id || null);
    if (type === 'note') { D.requireMember(state, u(), r); D.check(r.lifecycle === 'ACTIVE', 'INVALID_STATE', 'Phòng hiện chỉ đọc.'); r.notes.push({ id: D.uid(state, 'note'), ownerId: u(), text: D.clean(data.get('text'), 500), anonymous: data.has('anonymous'), handled: false }); save(); render(); notesModal(r); return toast('Đã thêm lưu ý.'); }
    if (type === 'comment') { const cid = D.comment(state, u(), { key: token(), text: data.get('text'), kind: form.dataset.kind, targetId: id }); save(); if (form.dataset.kind === 'PHOTO') { if (!form.dataset.inline && $('modal').open) photoDetail(id); render(); return toast('Đã gửi bình luận trong nhóm.'); } (view.albumSeenComments ||= {})[r.id] = D.comments(state, u(), 'ALBUM', r.id).length; render(); if ($('modal').open && $('modal').dataset.roomModal === 'album-discussion') albumDiscussionModal(r); return toast('Đã gửi bình luận album.'); }
    if (type === 'policy') { D.setPolicy(state, u(), r.id, data.get('mode'), Number(data.get('hours'))); closeModal(); return commit('Đã lưu thiết lập album. Hạn luôn tính từ thời điểm kết thúc kèo.'); }
    if (type === 'expense') {
      const amount = Number(data.get('amount')), participants = data.getAll('people'); const payers = data.has('multi') ? Object.fromEntries(r.members.map(id => [id, Number(data.get(`pay_${id}`) || 0)]).filter(([, n]) => n > 0)) : { [data.get('payer')]: amount };
      const shares = data.get('method') === 'equal' ? D.allocations(amount, participants) : Object.fromEntries(participants.map(id => [id, Number(data.get(`share_${id}`))]));
      const input = { title: data.get('title'), note: data.get('note'), amount, payers, shares };
      if (id) D.editExpense(state, u(), r.id, id, input); else D.addExpense(state, u(), r.id, input);
    }
    if (type === 'settlement') D.settle(state, u(), r.id, form.dataset.to, Number(data.get('amount')));
    if (type === 'message') { D.send(state, u(), { key: token(), peerId: view.chatPeer, referenceId: view.referenceId, text: data.get('text') }); view.referenceId = null; commit('Đã gửi tin nhắn riêng, không đăng vào bình luận nhóm.'); return; }
    if (type === 'slot') { D.requireMember(state, u(), r); D.check(r.lifecycle === 'ACTIVE' && r.availability.length < 30, 'INVALID_STATE', 'Khung giờ không còn mở hoặc đã đủ 30 lựa chọn.'); const n = Date.parse(data.get('startsAt')); D.check(Number.isFinite(n), 'VALIDATION', 'Chọn thời gian hợp lệ.'); r.availability.push({ id: D.uid(state, 'slot'), startsAt: new Date(n).toISOString() }); save(); render(); scheduleModal(r); return toast('Đã thêm khung giờ.'); }
    if (type === 'slot-comment') { D.requireMember(state, u(), r); D.check(r.lifecycle === 'ACTIVE', 'INVALID_STATE', 'Thảo luận lịch rảnh đã đóng.'); r.slotComments.push({ id: D.uid(state, 'slotcomment'), slotId: id, ownerId: u(), text: D.clean(data.get('text'), 500) }); save(); render(); scheduleModal(r); return toast('Đã gửi thảo luận ẩn tên.'); }
    if (type === 'preferences') { D.requireMember(state, u(), r); D.check(r.lifecycle === 'ACTIVE', 'INVALID_STATE', 'Phòng hiện chỉ đọc.'); const min = data.get('budgetMin') === '' ? null : Number(data.get('budgetMin')), max = data.get('budgetMax') === '' ? null : Number(data.get('budgetMax')); D.check([min, max].every(n => n === null || Number.isInteger(n) && n >= 0) && (min === null || max === null || max >= min), 'VALIDATION', 'Ngân sách là số đồng nguyên không âm, mức tối đa không thấp hơn tối thiểu.'); r.preferences[u()] = { budgetMin: min, budgetMax: max, text: D.clean(data.get('text'), 1000, false) }; save(); render(); scheduleModal(r); return toast('Đã lưu sở thích và ngân sách.'); }
    if (type === 'ride') { D.requireMember(state, u(), r); D.check(r.lifecycle === 'ACTIVE', 'INVALID_STATE', 'Phòng hiện chỉ đọc.'); const seats = Number(data.get('seats')); D.check(Number.isInteger(seats) && seats >= 0 && seats <= 20, 'VALIDATION', 'Số chỗ phải là số nguyên từ 0 đến 20.'); r.rides[u()] = { hasVehicle: data.has('hasVehicle'), seats, pickup: D.clean(data.get('pickup'), 160, false) }; save(); render(); scheduleModal(r); return toast('Đã lưu thông tin đi lại.'); }
    if (type === 'remove-place') { D.removePlace(state, u(), id, data.get('reason')); closeModal(); return commit('Đã gỡ nơi đăng. Ảnh gốc và nơi chia sẻ khác vẫn giữ.'); }
    if (type === 'report') { const target = form.dataset.target; if (target === 'PLACEMENT') D.check(D.visible(state, u(), D.placement(state, id)), 'NO_ACCESS', 'Ảnh không còn khả dụng.'); else if (target === 'MESSAGE') { const m = state.messages.find(x => x.id === id); D.messages(state, u(), m?.conversationId); } const reason = data.get('reason'); if (!state.reports.some(x => x.targetId === id && x.userId === u() && x.reason === reason)) state.reports.push({ id: D.uid(state, 'report'), userId: u(), targetId: id, targetType: target, reason, text: D.clean(data.get('text'), 2000, false), createdAt: D.now(state) }); closeModal(); commit('Đã ghi báo cáo mẫu. Prototype chưa gửi tới đội vận hành thật.'); return; }
    closeModal(); commit('Đã lưu thay đổi.');
  }
  async function action(el) {
    const act = el.dataset.act, id = el.dataset.id, r = D.room(state, view.roomId), value = el.dataset.value;
    if (act === 'photo-activity') return openActivity(id);
    if (act === 'capture-destinations') return openCaptureDestinations();
    if (act === 'capture-audience' || act === 'capture-peer') {
      composerValues(); const draft=state.draft;
      D.check(draft && !view.uploadBusy && !draft.unknownResult,'IN_PROGRESS','Chưa thể đổi người nhận.');
      draft.personalEnabled=true;
      if (act==='capture-audience') { draft.audienceMode=id; draft.selectedFriends=[]; }
      else {
        const list=new Set(draft.audienceMode==='SELECTED_FRIENDS'?draft.selectedFriends:[]);
        list.has(id)?list.delete(id):list.add(id);
        draft.selectedFriends=[...list]; draft.audienceMode=list.size?'SELECTED_FRIENDS':'OWNER';
      }
      save(); return render();
    }
    if (act === 'spring-axis') { const nextAxis = el.dataset.axis === 'y' ? 'y' : 'x'; if (view.springAxis !== nextAxis) { resetSpring(); view.springAxis = nextAxis; render(); } return; }
    if (act === 'variant-prev' || act === 'variant-next') return moveVariant(act === 'variant-next' ? 1 : -1);
    if (act === 'close') return closeModal();
    if (act === 'nav') { if (el.dataset.page === 'camera') { composerValues(); if (view.page === 'camera') return; return beginCapture(null); } return go(el.dataset.page, { chatPeer: null, referenceId: null }); }
    if (act === 'room') return roomGo(id);
    if (act === 'open-arrange' || act === 'reopen-plan') return arrangePlanModal(r);
    if (act === 'open-notes') return notesModal(r);
    if (act === 'open-schedule') return scheduleModal(r);
    if (act === 'open-members') return membersModal(r);
    if (act === 'open-album-discussion') { (view.albumSeenComments ||= {})[r.id] = D.comments(state, u(), 'ALBUM', r.id).length; render(); return albumDiscussionModal(r); }
    if (act === 'album-layout') { view.albumGrid = !view.albumGrid; return render(); }
    if (act === 'album-pick') { view.albumPhotoId = id; view.albumGrid = false; return render(); }
    if (act === 'album-prev' || act === 'album-next') return stepAlbum(act === 'album-next' ? 1 : -1);
    if (act === 'plan-panel') { if (id === 'order') return arrangePlanModal(r); if (id === 'ideas') return go('room', { roomTab: 'ideas' }); view.planPanel = id; return render(); }
    if (act === 'plan-history') return openModal('Các phiên bản lịch trước', [...r.history].reverse().map(h => `<section class="card"><h3>Phiên bản ${h.version}</h3><p class="tiny">${esc(h.time || 'Giờ linh hoạt')}</p>${(h.items || h.order.map(id => r.ideas.find(i => i.id === id)).filter(Boolean)).map((i, n) => `<div class="list-row"><span class="tiny">${n + 1}</span><span class="grow"><strong>${esc(i.title)}</strong><small>${i.completed ? 'Đã hoàn thành ở phiên bản này' : 'Chưa hoàn thành'}</small></span></div>`).join('')}${h.reason ? `<p class="tiny">${esc(h.reason)}</p>` : ''}</section>`).join('') || '<p class="sub">Chưa có phiên bản cũ.</p>');
    if (act === 'room-tab') { if (id === 'members') return membersModal(r); if (id === 'schedule') return scheduleModal(r); return go('room', { roomTab: id, albumAuthor: '', month: '' }); }
    if (act === 'desk-select') {
      const strip = document.querySelector('.desk-filmstrip'), left = strip?.scrollLeft || 0;
      view.historyId = id; render();
      const next = document.querySelector('.desk-filmstrip');
      if (next) next.scrollLeft = left;
      const thumb = document.querySelector('.desk-thumb.selected');
      thumb?.focus({ preventScroll: true });
      return;
    }
    if (act === 'history-open') { view.historyId = id; view.historyGrid = false; return render(); }
    if (act === 'history-next' || act === 'history-prev') return stepHistory(act === 'history-next' ? 1 : -1);
    if (act === 'history-layout') { view.historyGrid = !view.historyGrid; return render(); }
    if (act === 'memory-layout') { view.memoryGrid = !view.memoryGrid; return render(); }
    if (act === 'memory-clear') { view.libraryMonth = ''; return render(); }
    if (act === 'memory-day') {
      const photos = D.ownMoments(state, u()).filter(m => new Date(m.createdAt + 7 * D.HOUR).toISOString().startsWith(id));
      if (photos.length === 1) return manageMoment(photos[0].id);
      return openModal(`Kỷ niệm ngày ${id.slice(8)}/${id.slice(5, 7)}`, `<div class="photo-grid">${photos.map(m => tile(m, true)).join('')}</div>`);
    }
    if (act === 'history-filter') return openFriendsMenu();
    if (act === 'history-author') { view.author = id; closeModal(); return render(); }
    if (act === 'filter-author') { view.author = id; return render(); }
    if (act === 'room-filter') { view.roomFilter = id; return render(); }
    if (act === 'tour') return tour();
    if (act === 'tour-start') { closeModal(); return roomGo('dalat'); }
    if (act === 'scenarios') return scenarios();
    if (act === 'profile') return profile();
    if (act === 'network') { state.online = !state.online; composerValues(); commit(state.online ? 'Đã kết nối lại mô phỏng.' : 'Đang mô phỏng mất mạng.'); if ($('modal').open && $('modalTitle').textContent.includes('Thử quyền')) scenarios(); return; }
    if (act === 'clock-shift' || act === 'clock-reset') { composerValues(); state.clockOffset = act === 'clock-reset' ? 0 : state.clockOffset + Number(el.dataset.hours) * D.HOUR; commit('Đã thay đổi đồng hồ mô phỏng; quyền đóng góp được tính lại.'); return scenarios(); }
    if (act === 'reset-prompt') return confirm('Đặt lại dữ liệu prototype', 'Chỉ xóa thao tác mẫu trong trình duyệt này, không ảnh hưởng backend hoặc website thật.', 'reset-confirm', '', true);
    if (act === 'reset-confirm') { closeModal(); stopCamera(); view.uploadToken++; view.uploadBusy = false; state = D.seed(); Object.assign(view, { page: 'camera', captured: false, cameraRoomId: null, chatPeer: null, referenceId: null, orderDrafts: {} }); return commit('Đã đặt lại toàn bộ dữ liệu mẫu.'); }
    if (act === 'create-room' || act === 'join-room') return roomForm(act === 'join-room');
    if (act === 'invite') { D.requireMember(state, u(), r); return openModal('Mời bạn vào kèo', `<h2 style="font-size:34px;letter-spacing:3px;text-align:center">${r.code}</h2><p class="sub">Mã này chỉ dùng trong prototype trên cùng trình duyệt. Đổi người dùng ở thanh công cụ rồi chọn Tham gia bằng mã.</p><p class="callout">Người tham gia sau xem được lịch sử ảnh album còn tồn tại. Việc vào phòng không tự kết bạn hoặc cấp quyền ảnh cá nhân.</p>${D.host(state, u(), r) ? btn(r.inviteLocked ? 'Mở lại mã mời mẫu' : 'Khóa mã mời mẫu', 'invite-lock', 'wide') : ''}`); }
    if (act === 'photo') return photoDetail(id);
    if (act === 'manage') return manageMoment(id);
    if (act === 'open-album') { closeModal(); return roomGo(id, 'album'); }
    if (act === 'capture-room') { D.requireWrite(state, u(), r); return beginCapture(r.id); }
    if (act === 'camera-scene') { view.scene = Scenes.ids[(Scenes.ids.indexOf(view.scene) + 1) % Scenes.ids.length]; return render(); }
    if (act === 'camera-light') return toast('Bản mẫu dùng ánh sáng có sẵn trong ảnh. Flash native cần kiểm trên app thiết bị.');
    if (act === 'camera-live') return startCamera().catch(e => toast(e.name === 'NotAllowedError' ? 'Chưa được cấp quyền camera. Bạn vẫn dùng được ảnh mẫu.' : e.message));
    if (act === 'camera-flip') return stream ? startCamera(view.facing === 'user' ? 'environment' : 'user').catch(error) : toast('Mở camera thiết bị để đổi camera; ảnh mẫu đổi bằng nút bên trái.');
    if (act === 'capture') return capture();
    if (act === 'resume-draft') { view.captured = true; return go('camera'); }
    if (act === 'retake') { view.publishDone=false; state.draft = null; view.captured = false; save(); return render(); }
    if (act === 'save-draft') { composerValues(); view.uploadToken++; view.uploadBusy = false; return go('library'); }
    if (act === 'cancel-upload') { view.uploadToken++; view.uploadBusy = false; save(); render(); return toast('Đã dừng trước khi đăng. Nháp vẫn giữ.'); }
    if (act === 'attach') { closeModal(); return beginCapture(null, id); }
    if (act === 'add-from-library') { const list = D.ownMoments(state, u()).filter(m => !state.placements.some(p => p.momentId === m.id && p.kind === 'ROOM' && p.status === 'ACTIVE')); return openModal('Chọn ảnh của bạn trong Kèo', `<p class="sub">Không upload lại; không lấy ảnh chỉ được người khác chia sẻ.</p><div class="photo-grid mt">${list.map(m => `<button class="photo-tile" data-act="attach-to-room" data-id="${m.id}" aria-label="Thêm ${esc(m.caption)} vào album"><img src="${image(m)}" alt="${esc(m.caption)}"></button>`).join('')}</div>${!list.length ? '<div class="callout">Chưa có ảnh riêng phù hợp. Ảnh đã có nơi đăng nhóm cần được gỡ khỏi nơi cũ trước.</div>' : ''}`); }
    if (act === 'attach-to-room') { closeModal(); return beginCapture(r.id, id); }
    if (act === 'reply') { const p = D.placement(state, id); D.check(D.visible(state, u(), p), 'NO_ACCESS', 'Ảnh không còn khả dụng.'); const m = D.moment(state, p.momentId); D.check(D.canMessage(state, u(), m.ownerId), 'MESSAGING_NOT_ALLOWED', 'Cần có tình bạn hoặc phòng chung, và không chặn nhau.'); closeModal(); return go('inbox', { chatPeer: m.ownerId, referenceId: id }); }
    if (act === 'chat-peer') { closeModal(); return go('inbox', { chatPeer: id, referenceId: null }); }
    if (act === 'chat-back') return go('inbox', { chatPeer: null, referenceId: null });
    if (act === 'clear-reference') { view.referenceId = null; return render(); }
    if (act === 'new-chat') return openModal('Chọn người để nhắn riêng', state.users.filter(p => D.canMessage(state, u(), p.id)).map(p => `<button class="list-row" data-act="chat-peer" data-id="${p.id}">${avatar(p.id)}<strong class="grow">${esc(p.name)}</strong>${icon('arrow', 15)}</button>`).join('') || '<p class="sub">Chưa có bạn bè hoặc người cùng phòng để nhắn.</p>');
    if (act === 'policy') return policyForm();
    if (act === 'idea-form') { const i = id && r.ideas.find(x => x.id === id); return openModal(i ? 'Sửa ý của bạn' : 'Mình muốn…', `<form data-form="idea" data-id="${id || ''}"><label class="field">Mình muốn làm gì?<input required name="title" maxlength="100" value="${esc(i?.title || '')}" placeholder="Một quán mới, một buổi dạo quanh…"></label><label class="field">Ghi chú<textarea name="note" maxlength="500">${esc(i?.note || '')}</textarea></label><div class="form-grid"><label class="field">Chi phí mỗi người (VND)<input type="number" name="cost" min="0" step="1" value="${i?.cost ?? ''}" placeholder="Chưa biết để trống"></label><label class="field">Thời lượng (phút)<input type="number" name="duration" min="1" step="1" value="${i?.duration ?? ''}" placeholder="Chưa biết để trống"></label></div><p class="callout">Mọi người, kể cả chủ phòng, không thấy tên người đề xuất. Đây là mô phỏng giao diện; dữ liệu local không là bảo mật server.</p>${formEnd('Lưu ý tưởng')}</form>`); }
    if (act === 'note-form') return openModal('Nhắc nhau một chút', `<form data-form="note"><label class="field">Lưu ý của bạn<textarea name="text" required maxlength="500" placeholder="Ngân sách, món không ăn, giờ cần về…"></textarea></label><label class="inline-check"><input type="checkbox" name="anonymous" checked>Ẩn tên trong bảng lưu ý</label>${formEnd('Thêm lưu ý')}</form>`);
    if (act === 'seal-plan') { const final = view.finalOrderDrafts[r.id] || D.ranked(r).map(x => x.id), changed = JSON.stringify(final) !== JSON.stringify(D.ranked(r).map(x => x.id)), reason = $('planReason')?.value.trim() || ''; D.check(!changed || reason.length > 0, 'REASON_REQUIRED', 'Ghi lý do khi lịch cuối khác thứ tự gợi ý.'); return confirm('Chốt kế hoạch chung', `Còn ${r.members.length - Object.keys(r.ballots).length} người chưa gửi thứ tự, ${r.notes.filter(n => !n.handled).length} lưu ý chưa đánh dấu đã trao đổi.${changed ? ' Chủ phòng đã chỉnh khác gợi ý: ' + reason : ' Dùng thứ tự gợi ý Borda.'} Chốt phiên bản ${r.planVersion + 1}.`, 'seal-plan-confirm', `data-time="${esc($('planStart')?.value || '')}" data-reason="${esc(reason)}"`); }
    if (act === 'move-order') { const key = `${r.id}:${u()}`, list = [...(view.orderDrafts[key] || r.selected)], i = Number(el.dataset.index), j = i + Number(el.dataset.dir); if (j >= 0 && j < list.length) [list[i], list[j]] = [list[j], list[i]]; view.orderDrafts[key] = list; return refreshOpenRoomModal(r); }
    if (act === 'move-plan-order') { D.requireHost(state, u(), r); const list = [...(view.finalOrderDrafts[r.id] || D.ranked(r).map(x => x.id))], i = Number(el.dataset.index), j = i + Number(el.dataset.dir); if (j >= 0 && j < list.length) [list[i], list[j]] = [list[j], list[i]]; view.finalOrderDrafts[r.id] = list; return refreshOpenRoomModal(r); }
    if (act === 'use-ranked-order') { delete view.finalOrderDrafts[r.id]; return refreshOpenRoomModal(r); }
    if (act === 'lifecycle') { const name = { end: 'Kết thúc kèo', reopen: 'Mở lại kèo', archive: 'Lưu trữ chung phòng', restore: 'Khôi phục phòng', delete: 'Xóa phòng chung' }[el.dataset.action]; return confirm(name, el.dataset.action === 'end' ? `Album sau kết thúc: ${r.policy.mode === 'OPEN' ? 'tiếp tục đóng góp' : r.policy.mode === 'VIEW_ONLY' ? 'chỉ xem lại' : `đóng góp ${r.policy.windowHours} giờ từ lúc kết thúc`}. Không tự quyết toán công nợ.` : el.dataset.action === 'delete' ? 'Mọi thành viên mất album. Ảnh gốc vẫn thuộc từng tác giả trong thư viện; không tự xóa ảnh cá nhân.' : el.dataset.action === 'archive' ? 'Đây là lưu trữ chung do chủ phòng: album và sổ chuyển sang chỉ đọc, không chỉ ẩn phòng của riêng bạn.' : el.dataset.action === 'reopen' ? 'Lần kết thúc tiếp theo có thời điểm mới và tính lại hạn góp ảnh. Lịch sử kết thúc cũ vẫn giữ.' : 'Khôi phục đúng trạng thái và thời điểm kết thúc cũ; không reset hạn đã qua.', 'lifecycle-confirm', `data-action="${el.dataset.action}"`, el.dataset.action === 'delete'); }
    if (act === 'delete-moment') return confirm('Xóa ảnh ở mọi nơi', 'Ảnh biến mất khỏi dòng cá nhân, album và tham chiếu trong tin nhắn. Đoạn chữ tin nhắn vẫn còn. Không khôi phục trong bản đầu.', 'delete-moment-confirm', `data-id="${id}"`, true);
    if (act === 'remove-place') { const p = D.placement(state, id), m = D.moment(state, p.momentId); if (m.ownerId === u()) return confirm(p.kind === 'ROOM' ? 'Gỡ ảnh khỏi album' : 'Ngừng chia sẻ cá nhân', 'Chỉ gỡ nơi đăng này, ảnh gốc vẫn trong thư viện của bạn; tương tác ở nơi đã gỡ không được khôi phục khi thêm lại.', 'remove-place-confirm', `data-id="${id}"`, true); return openModal('Gỡ ảnh khỏi album nhóm', `<form data-form="remove-place" data-id="${id}"><label class="field">Lý do gỡ (chỉ quyền chủ phòng)<textarea required name="reason" maxlength="500"></textarea></label><p class="sub">Không xóa ảnh gốc hoặc phần chia sẻ cá nhân của tác giả.</p>${formEnd('Gỡ khỏi album')}</form>`); }
    if (act === 'report') return openModal('Báo cáo nội dung', `<form data-form="report" data-target="${el.dataset.type}" data-id="${id}"><label class="field">Lý do<select name="reason"><option value="PRIVACY">Quyền riêng tư</option><option value="HARASSMENT">Quấy rối</option><option value="INAPPROPRIATE">Nội dung không phù hợp</option><option value="SPAM">Spam</option><option value="OTHER">Khác</option></select></label><label class="field">Mô tả thêm<textarea name="text" maxlength="2000"></textarea></label><p class="tiny">Báo cáo mẫu không công khai với nhóm. Chủ phòng không được đọc tin nhắn riêng bị báo cáo.</p>${formEnd('Ghi nhận báo cáo mẫu')}</form>`);
    if (act === 'expense-form') return expenseForm(id);
    if (act === 'expense-detail') return expenseDetail(id);
    if (act === 'settlement-detail') return settlementDetail(id);
    if (act === 'settlement-form') return openModal('Ghi nhận bạn đã chuyển tiền', `<form data-form="settlement" data-to="${el.dataset.to}"><p class="sub">${esc(person(u()).name)} → ${esc(person(el.dataset.to).name)}. Chỉ ghi sổ, không chuyển tiền thật.</p><label class="field">Số tiền thực tế đã chuyển<input type="number" name="amount" required min="1" step="1" value="${el.dataset.amount}"></label><p class="callout">Có thể ghi một phần. Số dư chưa đổi cho đến khi người nhận xác nhận.</p>${formEnd('Báo đã chuyển, chờ xác nhận')}</form>`);
    if (act === 'member-actions') return openModal(`Thành viên ${person(id).name}`, `<div class="row wrap">${btn('Đề nghị chuyển quyền chủ phòng', 'request-host', 'soft', `data-id="${id}"`)}${btn('Mời ra khỏi phòng', 'kick-prompt', 'danger', `data-id="${id}"`)}</div><p class="tiny mt">Chuyển quyền chỉ có hiệu lực khi người nhận đồng ý. Mời ra khỏi phòng thu hồi quyền album, không tự xóa ảnh tác giả.</p>`);
    if (act === 'kick-prompt') return confirm('Mời thành viên ra khỏi phòng', `${person(id).name} mất quyền nhóm. Ảnh họ đã góp vẫn giữ, họ vẫn quản lý được ảnh của chính họ trong thư viện.`, 'kick-confirm', `data-id="${id}"`, true);
    if (act === 'leave') return confirm('Rời phòng', 'Bạn mất quyền nội dung nhóm, còn ảnh của bạn vẫn ở thư viện. Rời phòng không làm mất nghĩa vụ số dư còn lại; quy trình đối soát cựu thành viên cần backend xác nhận riêng.', 'leave-confirm', '', true);
    if (act === 'person-actions') { const b = state.blocks.some(x => x.from === u() && x.to === id), f = D.friends(state, u(), id); return openModal(`Tùy chọn với ${person(id).name}`, `<div class="row mb">${avatar(id, 'large')}<strong>${esc(person(id).name)}</strong></div><div style="display:grid;gap:10px">${!b ? btn(f ? 'Hủy kết bạn' : state.friendRequests.some(x => x.to === u() && x.from === id) ? 'Chấp nhận lời mời' : 'Gửi lời mời kết bạn', 'relation', '', `data-id="${id}" data-action="${f ? 'unfriend' : state.friendRequests.some(x => x.to === u() && x.from === id) ? 'accept' : 'request'}"`) : ''}${btn(b ? 'Bỏ chặn' : 'Chặn người dùng', 'relation', b ? '' : 'danger', `data-id="${id}" data-action="${b ? 'unblock' : 'block'}"`)}</div><p class="tiny mt">Hủy bạn/bỏ chặn không tự phục hồi quyền xem ảnh cá nhân cũ. Nội dung album còn xét membership và block hiện tại.</p>`); }
    if (act === 'notifications') { const list = state.notifications.filter(n => n.userId === u()); return openModal('Thông báo của bạn', list.map(n => `<button class="notice-item ${n.read ? '' : 'unread'}" style="width:100%;text-align:left" data-act="open-notification" data-id="${n.id}">${icon(n.targetType === 'PHOTO' ? 'gallery' : 'chat', 19)}<span><p>${esc(n.title)}</p><small class="tiny">${ago(n.createdAt)} · chạm để xem, quyền luôn được kiểm lại</small></span></button>`).join('') || '<p class="sub">Chưa có thông báo.</p>'); }
    if (act === 'slot-form') return openModal('Góp một khung giờ', `<form data-form="slot"><label class="field">Ngày và giờ bạn đề xuất<input type="datetime-local" name="startsAt" required></label><p class="tiny">Thêm giờ không xóa lựa chọn hoặc thảo luận đang có.</p>${formEnd('Thêm khung giờ')}</form>`);
    if (act === 'slot-comments') return openModal('Thảo luận khung giờ ẩn tên', `${r.slotComments.filter(x => x.slotId === id).map(c => `<div class="comment-item"><span class="grow"><strong>${c.ownerId === u() ? 'Bạn' : 'Thành viên ẩn tên'}</strong><p>${esc(c.text)}</p></span></div>`).join('')}<form data-form="slot-comment" data-id="${id}"><label class="field">Ý kiến về khung giờ<textarea name="text" required maxlength="500"></textarea></label>${formEnd('Gửi thảo luận ẩn tên')}</form>`);
    if (act === 'calendar') { const start = new Date(`${r.date}T${r.time}:00+07:00`); D.check(Number.isFinite(start.getTime()), 'VALIDATION', 'Chọn ngày và giờ hợp lệ trước.'); const stamp = n => new Date(n).toISOString().replace(/[-:]/g, '').replace(/\.\d{3}/, ''); const ics = ['BEGIN:VCALENDAR', 'VERSION:2.0', 'PRODID:-//Keo Prototype//VI', 'BEGIN:VEVENT', `UID:${r.id}-prototype@keo.local`, `DTSTAMP:${stamp(Date.now())}`, `DTSTART:${stamp(start.getTime())}`, `DTEND:${stamp(start.getTime() + 2 * D.HOUR)}`, `SUMMARY:${r.name.replace(/[\r\n;,]/g, ' ')}`, `LOCATION:${r.region.replace(/[\r\n;,]/g, ' ')}`, 'END:VEVENT', 'END:VCALENDAR'].join('\r\n'); const url = URL.createObjectURL(new Blob([ics], { type: 'text/calendar;charset=utf-8' })); const a = document.createElement('a'); a.href = url; a.download = 'keo-cuoc-hen.ics'; a.click(); setTimeout(() => URL.revokeObjectURL(url), 5000); return toast('Đã tạo tệp lịch để bạn tự thêm vào ứng dụng lịch.'); }
    online();
    if (act === 'invite-lock') { D.requireHost(state, u(), r); r.inviteLocked = !r.inviteLocked; closeModal(); }
    else if (act === 'react') { D.react(state, u(), id, el.dataset.type); save(); if ($('modal').open && $('modal').dataset.photoId === id) photoDetail(id); render(); return; }
    else if (act === 'delete-comment') { const c = state.comments.find(x => x.id === id), targetId = c.targetId, kind = c.kind; D.deleteComment(state, u(), id, c.authorId !== u() ? 'Chủ phòng gỡ trong prototype' : null); save(); if (kind === 'PHOTO' && $('modal').open) photoDetail(targetId); else if (kind === 'ALBUM' && $('modal').open && $('modal').dataset.roomModal === 'album-discussion') albumDiscussionModal(r); render(); return; }
    else if (act === 'remove-place-confirm') { D.removePlace(state, u(), id); closeModal(); }
    else if (act === 'delete-moment-confirm') { D.deleteMoment(state, u(), id); closeModal(); }
    else if (act === 'relation') { D.changeRelation(state, u(), id, el.dataset.action); closeModal(); }
    else if (act === 'recall') D.recall(state, u(), id);
    else if (act === 'vote') D.vote(state, u(), r.id, id, Number(value));
    else if (act === 'submit-votes') D.submitVotes(state, u(), r.id);
    else if (act === 'delete-idea') D.deleteIdea(state, u(), r.id, id);
    else if (act === 'endorse') { D.requireMember(state, u(), r); D.check(r.lifecycle === 'ACTIVE', 'INVALID_STATE', 'Kèo đã kết thúc hoặc lưu trữ.'); const i = r.ideas.find(x => x.id === id); D.check(i.ownerId !== u(), 'NO_ACCESS', 'Không tự hưởng ứng ý của mình.'); i.endorsements = i.endorsements.includes(u()) ? i.endorsements.filter(v => v !== u()) : [...i.endorsements, u()]; }
    else if (act === 'select-idea') { D.selectIdea(state, u(), r.id, id); view.orderDrafts = {}; view.finalOrderDrafts = {}; save(); render(); arrangePlanModal(r); return toast('Đã cập nhật danh sách dự kiến.'); }
    else if (act === 'lock-shortlist') { D.lockShortlist(state, u(), r.id); view.orderDrafts = {}; view.finalOrderDrafts = {}; save(); render(); arrangePlanModal(r); return toast(r.shortlistLocked ? 'Đã khóa danh sách để góp thứ tự.' : 'Đã mở chỉnh danh sách.'); }
    else if (act === 'submit-order') { D.submitOrder(state, u(), r.id, view.orderDrafts[`${r.id}:${u()}`] || r.selected); save(); render(); arrangePlanModal(r); return toast('Đã gửi thứ tự của bạn.'); }
    else if (act === 'seal-plan-confirm') { const order = view.finalOrderDrafts[r.id] || D.ranked(r).map(x => x.id); D.publishPlan(state, u(), r.id, { order, time: el.dataset.time, reason: el.dataset.reason || '' }); view.planPanel = 'timeline'; closeModal(); }
    else if (act === 'complete') { D.requireMember(state, u(), r); D.check(r.planVersion > 0 && r.order.includes(id) && r.lifecycle === 'ACTIVE', 'INVALID_STATE', 'Hoạt động không thuộc lịch đang đi hoặc kèo đã đóng.'); const i = r.ideas.find(i => i.id === id); i.completed = !i.completed; i.completedBy = u(); }
    else if (act === 'note-handled') { D.requireHost(state, u(), r); D.check(r.lifecycle === 'ACTIVE', 'INVALID_STATE', 'Kèo hiện chỉ đọc.'); const n = r.notes.find(n => n.id === id); n.handled = !n.handled; save(); render(); notesModal(r); return toast('Đã cập nhật lưu ý.'); }
    else if (act === 'lifecycle-confirm') { D.lifecycle(state, u(), r.id, el.dataset.action); closeModal(); }
    else if (act === 'leave-confirm') { D.leave(state, u(), r.id); closeModal(); view.page = 'rooms'; }
    else if (act === 'kick-confirm') { D.leave(state, u(), r.id, id); closeModal(); }
    else if (act === 'request-host') { D.requireHost(state, u(), r); D.check(r.members.includes(id), 'NO_ACCESS', 'Người nhận phải còn trong phòng.'); r.hostTransfer = { to: id, from: u() }; closeModal(); }
    else if (act === 'accept-host') { D.requireMember(state, u(), r); D.check(r.hostTransfer?.to === u(), 'NO_ACCESS', 'Không có lời chuyển quyền cho bạn.'); r.hostId = u(); delete r.hostTransfer; save(); render(); membersModal(r); return toast('Bạn đã nhận quyền chủ phòng.'); }
    else if (act === 'expense-approve') { D.approveExpense(state, u(), r.id, id, value === 'yes'); save(); render(); return expenseDetail(id); }
    else if (act === 'adjustment-approve') { D.approveAdjustment(state, u(), r.id, id); save(); render(); return expenseDetail(id); }
    else if (act === 'expense-delete') { const e = r.expenses.find(x => x.id === id); D.requireMember(state, u(), r); D.check(e?.createdBy === u() && r.lifecycle !== 'ARCHIVED' && !r.settlements.some(t => ['CONFIRMED', 'REVERSED'].includes(t.state)), 'NO_ACCESS', 'Khoản đã có thanh toán cần điều chỉnh có lịch sử, không xóa trực tiếp.'); e.state = 'DELETED'; closeModal(); }
    else if (act === 'settlement-action') { D.settlementAction(state, u(), r.id, id, el.dataset.action); save(); render(); return settlementDetail(id); }
    else if (act === 'attendance') { D.requireMember(state, u(), r); D.check(r.lifecycle === 'ACTIVE' && ['GOING', 'MAYBE', 'NOT_GOING'].includes(value), 'INVALID_STATE', 'Kèo hiện chỉ đọc.'); r.attendance[u()] = value; save(); render(); scheduleModal(r); return toast('Đã cập nhật trạng thái tham gia.'); }
    else if (act === 'choose-slot') { D.requireHost(state, u(), r); D.check(r.lifecycle === 'ACTIVE', 'INVALID_STATE', 'Kèo hiện chỉ đọc.'); const slot = r.availability.find(s => s.id === id); r.chosenSlot = id; const t = new Date(Date.parse(slot.startsAt) + 7 * D.HOUR); r.date = t.toISOString().slice(0, 10); r.time = t.toISOString().slice(11, 16); save(); render(); scheduleModal(r); return toast('Đã chọn khung giờ hẹn.'); }
    else if (act === 'open-notification') { const n = state.notifications.find(x => x.id === id && x.userId === u()); D.check(n, 'NO_ACCESS', 'Thông báo không khả dụng.'); n.read = true; save(); closeModal(); if (n.targetType === 'PHOTO') return photoDetail(n.targetId); return roomGo(n.targetId, 'album'); }
    else return;
    commit('Đã cập nhật dữ liệu mẫu.');
  }



  let springGesture = null, springBusy = false, springTimer = 0, springToken = 0, springSuppressClick = false;
  let springAnimations = [], springWheel = 0, springWheelLocked = false, springWheelTimer;
  const reducedSpring = () => window.matchMedia('(prefers-reduced-motion: reduce)').matches;

  function homeAvailable() { return view.page==='camera' && !view.captured && !$('modal').open; }
  function enterFeedFromCamera(direction) {
    const camera=document.querySelector('.camera-stage'), video=$('cameraVideo');
    let snapshot=camera?.querySelector('img')?.src || Scenes.image(view.scene);
    if (stream && video?.videoWidth) {
      const canvas=document.createElement('canvas'); canvas.width=canvas.height=512;
      const side=Math.min(video.videoWidth,video.videoHeight);
      canvas.getContext('2d').drawImage(video,(video.videoWidth-side)/2,(video.videoHeight-side)/2,side,side,0,0,512,512);
      snapshot=canvas.toDataURL('image/jpeg',.7);
    }
    go('feed',{historyGrid:false});
    const stage=document.querySelector('.spring-stage');
    if (!stage || reducedSpring()) return;
    const active=stage.querySelector('[data-slot="0"]'), old=document.createElement('div');
    old.className='home-camera-exit'; old.setAttribute('aria-hidden','true'); old.innerHTML=`<img src="${snapshot}" alt="">`; stage.appendChild(old);
    const width=stage.clientWidth,height=stage.clientHeight,token=++springToken;
    springBusy=true; active.style.visibility='visible';
    const frames=(incoming)=>Array.from({length:33},(_,i)=>({...springPose(incoming ? direction*(1-i/32) : -direction*i/32,width,height),offset:i/32}));
    springAnimations.push(active.animate(frames(true),{duration:380,easing:'cubic-bezier(.16,1,.3,1)',fill:'forwards'}));
    springAnimations.push(old.animate(frames(false),{duration:380,easing:'cubic-bezier(.16,1,.3,1)',fill:'forwards'}));
    springTimer=setTimeout(()=>{ if(token!==springToken)return; old.remove(); resetSpring(); paintSpring(0); },380);
  }

  function variantAvailable() { return view.page === 'feed' && !view.historyGrid && !$('modal').open; }
  function resetSpring() {
    springToken++; clearTimeout(springTimer); springTimer = 0; springBusy = false;
    springAnimations.forEach(animation => animation.cancel()); springAnimations = [];
    springGesture = null;
  }
  function springPose(q, width, height, axis = springAxis()) {
    const theta = q * 100 * Math.PI / 180;
    const fade = Math.max(0, Math.min(1, (1 - Math.abs(q)) / .38));
    const opacity = fade * fade * (3 - 2 * fade);
    if (axis === 'y') {
      const radius = width * .58;
      const x = Math.sin(theta) * radius, y = q * height * .50, z = (Math.cos(theta) - 1) * radius;
      return { transform: `translate3d(${x}px, ${y}px, ${z}px) rotateY(${q * 100}deg)`, opacity };
    }
    const radius = height * .58;
    const x = q * width * .50, y = Math.sin(theta) * radius, z = (Math.cos(theta) - 1) * radius;
    return { transform: `translate3d(${x}px, ${y}px, ${z}px) rotateX(${-q * 100}deg)`, opacity };
  }
  function paintSpring(progress, phase = 'rest') {
    const stage = document.querySelector('.spring-stage');
    if (!stage) return;
    const axis = springAxis();
    stage.dataset.axis = axis;
    stage.dataset.progress = String(progress); stage.dataset.phase = phase;
    const width = stage.clientWidth, height = stage.clientHeight, reduce = reducedSpring();
    stage.querySelectorAll('.spring-card').forEach(card => {
      const slot = Number(card.dataset.slot), q = slot - progress, distance = Math.abs(q), pose = springPose(q, width, height, axis);
      card.style.visibility = (reduce ? slot === 0 : distance < .99999) ? 'visible' : 'hidden';
      card.style.opacity = reduce ? (slot === 0 ? '1' : '0') : String(pose.opacity);
      card.style.transform = reduce ? 'none' : pose.transform;
      card.style.zIndex = String(Math.round(100 - Math.min(distance, 3) * 30));
      card.style.willChange = phase === 'rest' ? 'auto' : 'transform, opacity';
    });
  }
  function settleSpring(target, from = 0) {
    if (!variantAvailable()) return;
    const stage = document.querySelector('.spring-stage'), startId = view.historyId, axis = springAxis();
    if (!stage) return;
    const places = variantPlaces(), index = places.findIndex(p => p.id === startId);
    const next = target ? places[index + target] : null;
    if (target && !next) target = 0;
    const token = ++springToken; springBusy = true;
    const finish = () => {
      if (token !== springToken) return;
      if (!stage.isConnected || !variantAvailable() || view.historyId !== startId || springAxis() !== axis) { resetSpring(); paintSpring(0); return; }
      springBusy = false; springTimer = 0;
      if (target && next) {
        view.historyId = next.id; render();
        if (reducedSpring()) document.querySelector('.spring-card[data-slot="0"]')?.animate([{ opacity: .6 }, { opacity: 1 }], { duration: 120 });
      } else {
        springAnimations.forEach(animation => animation.cancel()); springAnimations = []; paintSpring(0);
      }
    };
    if (reducedSpring()) return finish();
    const duration = target ? 380 : 220, width = stage.clientWidth, height = stage.clientHeight;
    stage.dataset.phase = 'settle';
    // Sample the curved path for compositor animation; input/drag remains direct manipulation.
    stage.querySelectorAll('.spring-card').forEach(card => {
      const slot = Number(card.dataset.slot);
      card.style.visibility = 'visible'; card.style.willChange = 'transform, opacity';
      const frames = Array.from({ length: 33 }, (_, i) => {
        const progress = from + (target - from) * i / 32;
        return { ...springPose(slot - progress, width, height, axis), offset: i / 32 };
      });
      springAnimations.push(card.animate(frames, { duration, easing: 'cubic-bezier(.16,1,.3,1)', fill: 'forwards' }));
    });
    springTimer = setTimeout(finish, duration);
  }
  function moveVariant(direction) {
    if (springBusy || !variantAvailable()) return;
    settleSpring(direction);
  }
  document.addEventListener('pointerdown', event => {
    const home = homeAvailable() && event.target.closest('.camera-home') && !event.target.closest('button,input,textarea,select');
    const winBox = event.target.closest('.spring-window');
    const stage = home ? document.querySelector('.camera-stage') : winBox?.querySelector('.spring-stage');
    if (!stage || !(home || variantAvailable()) || !event.isPrimary || event.button !== 0) return;
    if (springBusy) { event.preventDefault(); return; }
    springGesture = { stage, home: Boolean(home), id: event.pointerId, x: event.clientX, y: event.clientY, started: event.timeStamp, progress: 0, horizontal: false, vertical: false };
  });
  document.addEventListener('pointermove', event => {
    const g = springGesture;
    if (!g || g.id !== event.pointerId || g.vertical) return;
    const dx = event.clientX - g.x, dy = event.clientY - g.y;
    if (!g.horizontal && Math.abs(dy) > 12 && Math.abs(dy) > Math.abs(dx)) { g.vertical = true; return; }
    if (!g.horizontal && Math.abs(dx) > 7 && Math.abs(dx) > Math.abs(dy) * 1.2) {
      g.horizontal = true; try { g.stage.setPointerCapture?.(event.pointerId); } catch {}
    }
    if (!g.horizontal) return;
    if(g.home) {
      g.progress=Math.max(-1,Math.min(1,-dx/(Math.max(1,g.stage.clientWidth)*.75)));
      g.stage.style.transform=springPose(-g.progress*.45,g.stage.clientWidth,g.stage.clientHeight).transform; return;
    }
    const places = variantPlaces(), index = places.findIndex(p => p.id === view.historyId);
    let progress = -dx / (Math.max(1, g.stage.clientWidth) * .75);
    if ((progress < 0 && index === 0) || (progress > 0 && index === places.length - 1)) progress *= .20;
    g.progress = Math.max(-1, Math.min(1, progress));
    paintSpring(g.progress, 'drag');
  });
  document.addEventListener('pointerup', event => {
    const g = springGesture;
    if (!g || g.id !== event.pointerId) return;
    springGesture = null;
    const dx = event.clientX - g.x, dy = event.clientY - g.y;
    if (Math.abs(dx) > 10 || Math.abs(dy) > 10) {
      springSuppressClick = true; setTimeout(() => { springSuppressClick = false; }, 0);
    }
    if (g.vertical || (!g.horizontal && Math.abs(dx) <= 10 && Math.abs(dy) <= 10)) return;
    const speed = Math.abs(dx) / Math.max(1, event.timeStamp - g.started);
    const committed = Math.abs(dx) > Math.abs(dy) * 1.2 && (Math.abs(dx) >= Math.max(42, g.stage.clientWidth * .16) || (Math.abs(dx) > 22 && speed > .55));
    if(g.home) {
      const transform=g.stage.style.transform; g.stage.style.transform='';
      if(committed) enterFeedFromCamera(dx<0?1:-1);
      else if(g.horizontal && !reducedSpring()) g.stage.animate([{transform},{transform:'none'}],{duration:180});
      return;
    }
    settleSpring(committed ? (dx < 0 ? 1 : -1) : 0, g.progress);
  });
  document.addEventListener('pointercancel', () => {
    const g = springGesture; springGesture = null;
    if(g?.home) g.stage.style.transform='';
    else if (g && !g.vertical) settleSpring(0, g.progress);
  });
  document.addEventListener('click', event => {
    if ((springSuppressClick || springBusy) && event.target.closest('.spring-window,.camera-home')) {
      event.preventDefault(); event.stopImmediatePropagation();
    }
  }, true);
  document.addEventListener('keydown', event => {
    if (homeAvailable() && !event.target.closest('input,textarea,select') && ['ArrowLeft','ArrowRight'].includes(event.key)) { event.preventDefault(); if(!event.repeat) enterFeedFromCamera(event.key==='ArrowLeft'?1:-1); return; }
    if (!variantAvailable() || event.target.closest('input,textarea,select') || !['ArrowLeft', 'ArrowRight'].includes(event.key)) return;
    event.preventDefault();
    if (!event.repeat) moveVariant(event.key === 'ArrowRight' ? 1 : -1);
  });
  document.addEventListener('wheel', event => {
    if (!variantAvailable() || !event.target.closest('.spring-window')) return;
    event.preventDefault(); clearTimeout(springWheelTimer);
    springWheelTimer = setTimeout(() => { springWheelLocked = false; springWheel = 0; }, 220);
    if (springWheelLocked || springBusy) return;
    springWheel += event.deltaX || event.deltaY;
    if (Math.abs(springWheel) > 45) { springWheelLocked = true; moveVariant(springWheel > 0 ? 1 : -1); }
  }, { passive: false });

  function stepHistory(direction) {
    if (view.page !== 'feed' || view.historyGrid || $('modal').open) return;
    const places = D.photos(state, u()).filter(p => !view.author || D.moment(state, p.momentId).ownerId === view.author);
    const index = places.findIndex(p => p.id === view.historyId);
    const next = places[index + direction];
    if (!next) return;
    view.historyId = next.id;
    render();
    const card = document.querySelector?.('.history-moment');
    if (card && !window.matchMedia('(prefers-reduced-motion: reduce)').matches) {
      card.animate([{ transform: `translateY(${direction * 70}px)`, opacity: .5 }, { transform: 'translateY(0)', opacity: 1 }], { duration: 220, easing: 'cubic-bezier(.16,1,.3,1)' });
    }
  }
  let deskDrag = null, suppressDeskClick = false;
  document.addEventListener('pointerdown', event => {
    const strip = event.target.closest('.desk-filmstrip');
    if (strip && event.pointerType === 'mouse' && event.button === 0) deskDrag = { strip, id: event.pointerId, x: event.clientX, left: strip.scrollLeft, moved: false };
  });
  document.addEventListener('pointermove', event => {
    if (!deskDrag || deskDrag.id !== event.pointerId) return;
    const dx = event.clientX - deskDrag.x;
    if (Math.abs(dx) > 6) {
      deskDrag.moved = true;
      deskDrag.strip.setPointerCapture(event.pointerId);
      deskDrag.strip.scrollLeft = deskDrag.left - dx;
    }
  });
  document.addEventListener('pointerup', () => {
    if (deskDrag?.moved) { suppressDeskClick = true; setTimeout(() => { suppressDeskClick = false; }, 0); }
    deskDrag = null;
  });
  document.addEventListener('pointercancel', () => { deskDrag = null; });
  document.addEventListener('click', event => {
    if (suppressDeskClick && event.target.closest('.desk-filmstrip')) { event.preventDefault(); event.stopImmediatePropagation(); }
  }, true);
  document.addEventListener('wheel', event => {
    const strip = event.target.closest('.desk-filmstrip');
    if (!strip) return;
    event.preventDefault();
    strip.scrollLeft += (event.deltaX || event.deltaY) * (event.deltaMode === 1 ? 16 : 1);
  }, { passive: false });
  let historyGesture = null, suppressHistoryClick = false, wheelLocked = false, wheelDistance = 0, wheelTimer;
  document.addEventListener('pointerdown', event => {
    if (!event.isPrimary || event.button !== 0 || $('modal').open) return;
    const card = event.target.closest('.history-moment');
    if (view.experience === 'desk' || !card || event.target.closest('.history-reply')) return;
    historyGesture = { id: event.pointerId, x: event.clientX, y: event.clientY, card };
  });
  document.addEventListener('pointermove', event => {
    const g = historyGesture;
    if (!g || g.id !== event.pointerId) return;
    const dy = event.clientY - g.y;
    if (Math.abs(dy) > 10 && Math.abs(dy) > Math.abs(event.clientX - g.x)) {
      g.card.style.transform = `translateY(${Math.max(-100, Math.min(100, dy * .4))}px)`;
      g.card.setPointerCapture(event.pointerId);
    }
  });
  document.addEventListener('pointerup', event => {
    const g = historyGesture;
    if (!g || g.id !== event.pointerId) return;
    historyGesture = null;
    g.card.style.transform = '';
    const dy = event.clientY - g.y;
    if (Math.abs(dy) > 12) {
      suppressHistoryClick = true;
      setTimeout(() => { suppressHistoryClick = false; }, 0);
    }
    if (Math.abs(dy) >= 45 && Math.abs(dy) > Math.abs(event.clientX - g.x) * 1.2) stepHistory(dy < 0 ? 1 : -1);
  });
  document.addEventListener('pointercancel', () => {
    if (historyGesture) historyGesture.card.style.transform = '';
    historyGesture = null;
  });
  document.addEventListener('wheel', event => {
    if (!event.target.closest('.is-pager') || $('modal').open) return;
    event.preventDefault();
    clearTimeout(wheelTimer);
    wheelTimer = setTimeout(() => { wheelLocked = false; wheelDistance = 0; }, 180);
    if (wheelLocked) return;
    wheelDistance += event.deltaY * (event.deltaMode === 1 ? 16 : event.deltaMode === 2 ? 400 : 1);
    if (Math.abs(wheelDistance) >= 45) {
      wheelLocked = true;
      stepHistory(wheelDistance > 0 ? 1 : -1);
    }
  }, { passive: false });
  document.addEventListener('keydown', event => {
    if (view.experience === 'desk' || view.page !== 'feed' || view.historyGrid || $('modal').open || event.target.closest('input, textarea, select')) return;
    if (['ArrowDown', 'ArrowUp', 'PageDown', 'PageUp'].includes(event.key)) {
      event.preventDefault();
      if (!event.repeat) stepHistory(['ArrowDown', 'PageDown'].includes(event.key) ? 1 : -1);
    }
  });
  let albumGesture = null, albumAnimBusy = false, albumSuppressClick = false;
  function applyAlbumStack(stage, progress, animate = false) {
    stage.querySelectorAll('.album-card').forEach(card => {
      card.classList.toggle('is-animating', animate);
      const slot = Number(card.dataset.slot);
      card.setAttribute('style', albumCardStyle(slot - progress));
    });
  }
  function stepAlbum(direction) {
    if (albumAnimBusy || view.page !== 'room' || view.roomTab !== 'album' || view.albumGrid || $('modal').open) return;
    const r = D.room(state, view.roomId), list = albumPhotos(r);
    const idx = list.findIndex(p => p.id === view.albumPhotoId), next = list[idx + direction];
    const stage = $('albumStage');
    if (!next) { if (stage) applyAlbumStack(stage, 0, true); return; }
    if (!stage || window.matchMedia('(prefers-reduced-motion: reduce)').matches) { view.albumPhotoId = next.id; return render(); }
    albumAnimBusy = true;
    applyAlbumStack(stage, direction, true);
    setTimeout(() => { view.albumPhotoId = next.id; albumAnimBusy = false; render(); }, 235);
  }
  document.addEventListener('pointerdown', event => {
    if (!event.isPrimary || event.button !== 0 || $('modal').open || albumAnimBusy) return;
    const stage = event.target.closest('#albumStage');
    if (!stage || event.target.closest('button')) return;
    albumGesture = { id: event.pointerId, x: event.clientX, y: event.clientY, stage, t: performance.now(), locked: false, progress: 0 };
  });
  document.addEventListener('pointermove', event => {
    const g = albumGesture;
    if (!g || g.id !== event.pointerId) return;
    const dx = event.clientX - g.x, dy = event.clientY - g.y;
    if (!g.locked) {
      if (Math.abs(dx) < 8 && Math.abs(dy) < 8) return;
      if (Math.abs(dy) > Math.abs(dx)) { albumGesture = null; return; }
      g.locked = true;
      g.stage.classList.add('dragging');
      try { g.stage.setPointerCapture(event.pointerId); } catch {}
    }
    const idx = Number(g.stage.dataset.index), total = Number(g.stage.dataset.total);
    let raw = -dx / Math.max(220, g.stage.clientWidth * 0.85);
    if ((idx <= 0 && raw < 0) || (idx >= total - 1 && raw > 0)) raw *= 0.25;
    g.progress = Math.max(-1, Math.min(1, raw));
    applyAlbumStack(g.stage, g.progress, false);
  });
  document.addEventListener('pointerup', event => {
    const g = albumGesture;
    if (!g || g.id !== event.pointerId) return;
    albumGesture = null;
    g.stage.classList.remove('dragging');
    if (!g.locked) return;
    albumSuppressClick = true;
    setTimeout(() => { albumSuppressClick = false; }, 0);
    const dt = Math.max(1, performance.now() - g.t), dx = event.clientX - g.x, vx = Math.abs(dx) / dt;
    const idx = Number(g.stage.dataset.index), total = Number(g.stage.dataset.total);
    const dir = g.progress > 0 ? 1 : -1;
    const canMove = (dir === 1 && idx < total - 1) || (dir === -1 && idx > 0);
    if (canMove && (Math.abs(g.progress) > 0.22 || (vx > 0.45 && Math.abs(dx) > 24))) stepAlbum(dir);
    else applyAlbumStack(g.stage, 0, true);
  });
  document.addEventListener('pointercancel', () => {
    if (albumGesture?.locked) { albumGesture.stage.classList.remove('dragging'); applyAlbumStack(albumGesture.stage, 0, true); }
    albumGesture = null;
  });
  document.addEventListener('click', event => { if (albumSuppressClick && event.target.closest('#albumStage')) { event.preventDefault(); event.stopImmediatePropagation(); } }, true);
  document.addEventListener('click', event => { if (suppressHistoryClick && event.target.closest('.history-moment')) { event.preventDefault(); event.stopImmediatePropagation(); } }, true);
  document.addEventListener('click', event => { const el = event.target.closest('[data-act]'); if (el && !el.disabled) Promise.resolve().then(() => action(el)).catch(error); });
  document.addEventListener('submit', event => { const form = event.target.closest('[data-form]'); if (!form) return; event.preventDefault(); Promise.resolve().then(() => submit(form)).catch(error); });
  document.addEventListener('change', event => {
    const el = event.target;
    try {
      if (el.id === 'demoUser') { composerValues(); stopCamera(); view.uploadToken++; view.uploadBusy = false; state.draft = null; state.currentUser = el.value; view.chatPeer = null; view.referenceId = null; view.captured = false; if ($('modal').open) closeModal(); return commit('Đã đổi người dùng để kiểm tra quyền.'); }
      if (el.id === 'roomFilterSelect') { view.roomFilter = el.value; return render(); }
      if (el.id === 'albumAuthor') { view.albumAuthor = el.value; return render(); }
      if (el.id === 'albumMonth') { view.month = el.value; return render(); }
      if (el.id === 'libraryMonth') { view.libraryMonth = el.value; return render(); }
      if (el.id === 'simulateUploadFail') { view.uploadFailure = el.checked; return; }
      if (el.id === 'simulateUnknown') { view.unknownResult = el.checked; return; }
      if (el.closest('#composerForm') && state.draft?.unknownResult) return;
      if (el.closest('#composerForm') && ['roomId', 'personalEnabled', 'audienceMode'].includes(el.name)) { composerValues(); delete state.draft.pendingInput; return render(); }
      if (el.closest('#composerForm')) return composerValues();
      if (el.dataset.slot) { online(); const r = D.room(state, view.roomId); D.requireMember(state, u(), r); D.check(r.lifecycle === 'ACTIVE', 'INVALID_STATE', 'Kèo hiện chỉ đọc.'); const list = new Set(r.availabilityVotes[u()] || []); el.checked ? list.add(el.dataset.slot) : list.delete(el.dataset.slot); r.availabilityVotes[u()] = [...list]; save(); render(); scheduleModal(r); return toast('Đã lưu lựa chọn giờ của riêng bạn.'); }
      if (el.closest('#expenseForm')) {
        const form = $('expenseForm'), data = new FormData(form); $('payersInputs').hidden = !data.has('multi'); form.querySelectorAll('.share-input').forEach(x => { x.hidden = data.get('method') !== 'custom'; });
        try { const parts = D.allocations(Number(data.get('amount')), data.getAll('people')); $('splitPreview').textContent = data.get('method') === 'equal' ? Object.entries(parts).map(([id, amount]) => `${person(id).name}: ${cash(amount)}`).join(' · ') : `Đã nhập ${cash(data.getAll('people').reduce((n, id) => n + Number(data.get('share_' + id) || 0), 0))} / ${cash(data.get('amount'))}`; } catch { $('splitPreview').textContent = 'Nhập số tiền và chọn ít nhất một người tham gia.'; }
      }
    } catch (e) { error(e); render(); }
  });
  document.addEventListener('input', event => { if (event.target.closest('#composerForm') && event.target.name === 'caption' && !state.draft?.unknownResult) { composerValues(); if (state.draft.pendingInput) delete state.draft.pendingInput; } });
  $('modal').addEventListener('click',event=>{
    if(event.target!==$('modal'))return;
    const rect=$('modal').getBoundingClientRect();
    if(event.clientX<rect.left || event.clientX>rect.right || event.clientY<rect.top || event.clientY>rect.bottom) closeModal();
  });
  $('modal').addEventListener('close',()=>document.querySelector('[data-act="history-filter"]')?.setAttribute('aria-expanded','false'));
  $('modal').addEventListener('close', () => { if (!$('modal').open) { delete $('modal').dataset.photoId; delete $('modal').dataset.roomModal; } });
  window.addEventListener('beforeunload', () => { composerValues(); stopCamera(); save(); });
  render();
  // Exposed for deterministic domain checks and manual prototype inspection; never an authorization boundary.
  async function openScreen(id) {
    const screen = window.KeoScreens?.find(x => x.id === id);
    D.check(screen, 'SCREEN_NOT_FOUND', 'Không có màn hình mẫu này.');
    stopCamera(); if ($('modal').open) closeModal();
    // Catalog fixtures never use the normal prototype storage key.
    D.check(KEY.endsWith('.catalog') || KEY.endsWith('.test'), 'CATALOG_ONLY', 'Mở màn hình mẫu từ danh mục để giữ riêng dữ liệu trải nghiệm.');
    state = D.seed();
    Object.assign(view, { page: screen.page, roomId: screen.roomId || 'dalat', roomTab: ['plan', 'ideas', 'money', 'album'].includes(screen.tab) ? screen.tab : (screen.panel === 'ideas' ? 'ideas' : 'plan'), planPanel: screen.panel || '', chatPeer: screen.chatPeer || null, referenceId: screen.referenceId || null, captured: false, cameraRoomId: screen.cameraRoomId || null, uploadBusy: false, historyGrid: Boolean(screen.historyGrid), memoryGrid: Boolean(screen.memoryGrid), libraryMonth: '', author: '', roomFilter: screen.roomFilter || 'ACTIVE', orderDrafts: {}, finalOrderDrafts: {}, uploadFailure: false, unknownResult: false });
    if (screen.user) state.currentUser = screen.user;
    const r = D.room(state, view.roomId), fixture = screen.fixture;
    let actionId = screen.actionId || '';
    if (fixture === 'archived') { const sea = D.room(state, 'sea'); sea.lifecycle = 'ARCHIVED'; }
    if (fixture === 'unlocked') r.shortlistLocked = false;
    if (fixture === 'new-idea') r.ideas.push({ id: 'catalog-idea', ownerId: u(), title: 'Ghé ăn kem trên đường về', note: 'Vừa đi ngang thấy quán này hay quá.', cost: 35000, duration: 30, votes: {}, endorsements: [], completed: false });
    if (fixture === 'history') D.publishPlan(state, u(), r.id, { order: [...r.selected], time: '08:30', reason: '' });
    if (fixture === 'slot') { const slot = { id: 'catalog-slot', startsAt: '2026-11-14T01:00:00.000Z' }; r.availability.push(slot); actionId = slot.id; }
    if (fixture === 'album-closed') { r.lifecycle = 'ENDED'; r.endedAt = D.now(state); r.policy = { mode: 'VIEW_ONLY', windowHours: null }; }
    if (fixture === 'reference-unavailable') D.removePlace(state, u(), 'm1_personal');
    if (fixture === 'offline') state.online = false;
    if (fixture === 'expense-pending') {
      const e = D.addExpense(state, 'binh', r.id, { title: 'Bình ghi hộ tiền cà phê', amount: 100000, payers: { an: 100000 }, shares: { an: 50000, binh: 50000 } }); actionId = e.id;
    }
    if (fixture === 'settlement-pending' || fixture === 'settlement-confirmed') {
      const t = D.settle(state, 'binh', r.id, 'an', 70000); actionId = t.id;
      if (fixture === 'settlement-confirmed') D.settlementAction(state, 'an', r.id, t.id, 'confirm');
    }
    if (['draft', 'composer', 'composer-room', 'composer-both', 'uploading', 'upload-error', 'upload-unknown'].includes(fixture)) {
      state.draft = { userId: u(), createdAt: D.now(state), scene: 'cafe', caption: 'Một chặng vui bất chợt.', roomId: fixture === 'composer-room' || fixture === 'composer-both' ? 'dalat' : '', personalEnabled: fixture !== 'composer-room', audienceMode: fixture === 'composer-both' ? 'ALL_FRIENDS_SNAPSHOT' : 'OWNER', selectedFriends: [] };
      view.captured = fixture !== 'draft';
      view.uploadBusy = fixture === 'uploading';
      if (fixture === 'upload-unknown') { state.draft.unknownResult = true; state.draft.pendingInput = { key: 'catalog-pending' }; }
    }
    render();
    if (!screen.action && screen.tab === 'members') membersModal(r);
    else if (!screen.action && screen.tab === 'schedule') scheduleModal(r);
    else if (!screen.action && screen.panel === 'order') arrangePlanModal(r);
    if (screen.action) await action({ dataset: { act: screen.action, id: actionId, ...screen.actionData } });
    if (fixture === 'upload-error') { const message = $('formError'); if (message) message.textContent = 'Tải ảnh chưa thành công. Nháp vẫn giữ, chưa chia sẻ cho ai.'; }
    return screen.id;
  }
  window.KeoPrototype = { variant: VARIANT, getAxis: () => springAxis(), getState: () => state, getView: () => view, render, openScreen };
  if (window.location?.search?.includes('catalog=1')) {
    const screenId = new URL(window.location.href).searchParams.get('screen');
    if (screenId) openScreen(screenId).catch(error);
  }
})();
