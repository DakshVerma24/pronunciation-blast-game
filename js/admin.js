// Admin Panel Controller (Hidden route: /admin123)
(function (global) {
  let pendingCSVWords = [];
  let searchQuery = '';

  function escapeHtml(str) {
    const div = document.createElement('div');
    div.textContent = str || '';
    return div.innerHTML;
  }

  function showFlash(el, text) {
    el.textContent = text;
    el.classList.remove('hidden');
    setTimeout(() => el.classList.add('hidden'), 3000);
  }

  function refreshDashboard() {
    const words = global.PBData.getWords();
    const cats = global.PBData.getCategories();
    const stats = global.PBData.getStats();

    document.getElementById('stat-total-words').textContent = words.length;
    document.getElementById('stat-total-categories').textContent = cats.length;
    document.getElementById('stat-total-plays').textContent = stats.totalPlays || 0;

    renderCategoryDropdowns(cats);
    renderCategoriesList(cats, words);
    renderWordsTable(words);
    loadSettingsForm();
  }

  function renderCategoryDropdowns(cats) {
    ['input-category', 'edit-category'].forEach((id) => {
      const select = document.getElementById(id);
      const current = select.value;
      select.innerHTML = '';
      cats.forEach((c) => {
        const opt = document.createElement('option');
        opt.value = c;
        opt.textContent = c;
        select.appendChild(opt);
      });
      if (current && cats.includes(current)) {
        select.value = current;
      }
    });
  }

  function renderCategoriesList(cats, words) {
    const container = document.getElementById('categories-list');
    container.innerHTML = '';
    cats.forEach((cat) => {
      const count = words.filter((w) => w.category.toLowerCase() === cat.toLowerCase()).length;
      const chip = document.createElement('div');
      chip.className = 'inline-flex items-center gap-2 bg-sky-50 border-2 border-sky-200 rounded-full px-3.5 py-1.5 text-sm font-extrabold text-sky-900';
      chip.innerHTML = `
        <span>${escapeHtml(cat)} <span class="text-xs text-sky-600">(${count})</span></span>
        <button type="button" data-del-cat="${escapeHtml(cat)}" class="text-rose-500 hover:text-rose-700 font-black cursor-pointer" title="Delete Category">&times;</button>
      `;
      chip.querySelector('button').addEventListener('click', () => {
        if (confirm(`Delete category "${cat}"? (Existing words in this category will remain until deleted.)`)) {
          global.PBData.deleteCategory(cat);
          refreshDashboard();
        }
      });
      container.appendChild(chip);
    });
  }

  function renderWordsTable(words) {
    const tbody = document.getElementById('words-table-body');
    const q = searchQuery.trim().toLowerCase();
    const filtered = q
      ? words.filter(
          (w) =>
            w.word.toLowerCase().includes(q) ||
            w.category.toLowerCase().includes(q) ||
            (w.pronunciation_guide || '').toLowerCase().includes(q)
        )
      : words;

    tbody.innerHTML = '';
    if (filtered.length === 0) {
      tbody.innerHTML =
        '<tr><td colspan="7" class="p-6 text-center text-slate-400">No matching words found.</td></tr>';
      return;
    }

    filtered.forEach((w) => {
      const tr = document.createElement('tr');
      tr.className = 'hover:bg-sky-50/50';
      tr.innerHTML = `
        <td class="p-3 font-extrabold text-slate-800">${escapeHtml(w.word)}</td>
        <td class="p-3 text-slate-600">${escapeHtml(w.syllable_breakdown)}</td>
        <td class="p-3 text-orange-600">${escapeHtml(w.pronunciation_guide)}</td>
        <td class="p-3"><span class="inline-block whitespace-nowrap bg-sky-100 text-sky-800 px-2.5 py-0.5 rounded-full text-xs">${escapeHtml(w.category)}</span></td>
        <td class="p-3">${escapeHtml(w.difficulty)}</td>
        <td class="p-3">${escapeHtml(w.speed)}</td>
        <td class="p-3 text-right whitespace-nowrap space-x-2">
          <button type="button" class="btn-edit bg-amber-100 hover:bg-amber-200 text-amber-900 px-3 py-1 rounded-full text-xs font-extrabold cursor-pointer">Edit</button>
          <button type="button" class="btn-delete bg-rose-100 hover:bg-rose-200 text-rose-800 px-3 py-1 rounded-full text-xs font-extrabold cursor-pointer">Delete</button>
        </td>
      `;
      tr.querySelector('.btn-edit').addEventListener('click', () => openEditModal(w));
      tr.querySelector('.btn-delete').addEventListener('click', () => {
        if (confirm(`Delete word "${w.word}"?`)) {
          global.PBData.deleteWord(w.id);
          refreshDashboard();
        }
      });
      tbody.appendChild(tr);
    });
  }

  function openEditModal(w) {
    document.getElementById('edit-id').value = w.id;
    document.getElementById('edit-word').value = w.word;
    document.getElementById('edit-syllables').value = w.syllable_breakdown || '';
    document.getElementById('edit-guide').value = w.pronunciation_guide || '';
    document.getElementById('edit-category').value = w.category;
    document.getElementById('edit-difficulty').value = w.difficulty || 'Medium';
    document.getElementById('edit-speed').value = w.speed || 'Medium';
    document.getElementById('edit-modal').classList.remove('hidden');
  }

  function loadSettingsForm() {
    const s = global.PBData.getSettings();
    document.getElementById('setting-default-speed').value = s.defaultSpeed || 'Medium';
    document.getElementById('setting-slow-sec').value = s.speedDurations.Slow;
    document.getElementById('setting-medium-sec').value = s.speedDurations.Medium;
    document.getElementById('setting-fast-sec').value = s.speedDurations.Fast;
  }

  function bindEvents() {
    // Login Gate
    document.getElementById('admin-login-form').addEventListener('submit', (e) => {
      e.preventDefault();
      const entered = document.getElementById('admin-password-input').value;
      const actual = global.PBData.getSettings().adminPassword || 'admin123';
      if (entered === actual) {
        global.PBAudio.playClick();
        document.getElementById('admin-login-error').classList.add('hidden');
        document.getElementById('admin-login-screen').classList.add('hidden');
        document.getElementById('admin-dashboard').classList.remove('hidden');
        refreshDashboard();
      } else {
        global.PBAudio.playWrong();
        document.getElementById('admin-login-error').classList.remove('hidden');
      }
    });

    document.getElementById('btn-admin-logout').addEventListener('click', () => {
      document.getElementById('admin-password-input').value = '';
      document.getElementById('admin-dashboard').classList.add('hidden');
      document.getElementById('admin-login-screen').classList.remove('hidden');
    });

    // Add Word Form
    document.getElementById('add-word-form').addEventListener('submit', (e) => {
      e.preventDefault();
      const word = document.getElementById('input-word').value.trim();
      if (!word) return;
      global.PBData.addWord({
        word,
        syllable_breakdown: document.getElementById('input-syllables').value.trim(),
        pronunciation_guide: document.getElementById('input-guide').value.trim(),
        category: document.getElementById('input-category').value,
        difficulty: document.getElementById('input-difficulty').value,
        speed: document.getElementById('input-speed').value
      });
      e.target.reset();
      global.PBAudio.playClick();
      showFlash(document.getElementById('add-word-msg'), `Added "${word}"!`);
      refreshDashboard();
    });

    // Download Sample CSV
    document.getElementById('btn-download-sample').addEventListener('click', () => {
      const csv = global.PBData.getSampleCSV();
      const blob = new Blob([csv], { type: 'text/csv;charset=utf-8;' });
      const url = URL.createObjectURL(blob);
      const a = document.createElement('a');
      a.href = url;
      a.download = 'sample-pronunciation-words.csv';
      a.click();
      URL.revokeObjectURL(url);
    });

    // CSV File Upload + Preview
    document.getElementById('csv-file-input').addEventListener('change', (e) => {
      const file = e.target.files[0];
      if (!file) return;
      document.getElementById('csv-file-name').textContent = file.name;
      const reader = new FileReader();
      reader.onload = (ev) => {
        pendingCSVWords = global.PBData.parseCSV(ev.target.result || '');
        const previewBody = document.getElementById('csv-preview-body');
        previewBody.innerHTML = '';
        pendingCSVWords.slice(0, 50).forEach((w) => {
          const tr = document.createElement('tr');
          tr.innerHTML = `
            <td class="p-2">${escapeHtml(w.word)}</td>
            <td class="p-2">${escapeHtml(w.syllable_breakdown)}</td>
            <td class="p-2">${escapeHtml(w.pronunciation_guide)}</td>
            <td class="p-2">${escapeHtml(w.category)}</td>
            <td class="p-2">${escapeHtml(w.difficulty)}</td>
            <td class="p-2">${escapeHtml(w.speed)}</td>
          `;
          previewBody.appendChild(tr);
        });
        document.getElementById('csv-preview-count').textContent = pendingCSVWords.length;
        document.getElementById('csv-preview-box').classList.toggle('hidden', pendingCSVWords.length === 0);
      };
      reader.readAsText(file);
    });

    document.getElementById('btn-csv-cancel').addEventListener('click', () => {
      pendingCSVWords = [];
      document.getElementById('csv-file-input').value = '';
      document.getElementById('csv-file-name').textContent = 'No file selected';
      document.getElementById('csv-preview-box').classList.add('hidden');
    });

    document.getElementById('btn-csv-confirm').addEventListener('click', () => {
      if (pendingCSVWords.length === 0) return;
      const added = global.PBData.addWordsBulk(pendingCSVWords);
      pendingCSVWords = [];
      document.getElementById('csv-file-input').value = '';
      document.getElementById('csv-file-name').textContent = 'No file selected';
      document.getElementById('csv-preview-box').classList.add('hidden');
      global.PBAudio.playClick();
      showFlash(document.getElementById('csv-msg'), `Imported ${added.length} words successfully!`);
      refreshDashboard();
    });

    // Add Category
    document.getElementById('add-category-form').addEventListener('submit', (e) => {
      e.preventDefault();
      const input = document.getElementById('input-new-category');
      if (global.PBData.addCategory(input.value)) {
        input.value = '';
        global.PBAudio.playClick();
        refreshDashboard();
      }
    });

    // Settings Form
    document.getElementById('settings-form').addEventListener('submit', (e) => {
      e.preventDefault();
      const updates = {
        defaultSpeed: document.getElementById('setting-default-speed').value,
        speedDurations: {
          Slow: Number(document.getElementById('setting-slow-sec').value) || 12,
          Medium: Number(document.getElementById('setting-medium-sec').value) || 8,
          Fast: Number(document.getElementById('setting-fast-sec').value) || 4
        }
      };
      const newPw = document.getElementById('setting-new-password').value.trim();
      if (newPw) {
        updates.adminPassword = newPw;
        document.getElementById('setting-new-password').value = '';
      }
      global.PBData.saveSettings(updates);
      global.PBAudio.playClick();
      showFlash(document.getElementById('settings-msg'), 'Settings saved!');
    });

    // Search Words
    document.getElementById('words-search').addEventListener('input', (e) => {
      searchQuery = e.target.value;
      renderWordsTable(global.PBData.getWords());
    });

    // Edit Modal
    document.getElementById('btn-edit-cancel').addEventListener('click', () => {
      document.getElementById('edit-modal').classList.add('hidden');
    });

    document.getElementById('edit-word-form').addEventListener('submit', (e) => {
      e.preventDefault();
      const id = document.getElementById('edit-id').value;
      global.PBData.updateWord(id, {
        word: document.getElementById('edit-word').value.trim(),
        syllable_breakdown: document.getElementById('edit-syllables').value.trim(),
        pronunciation_guide: document.getElementById('edit-guide').value.trim(),
        category: document.getElementById('edit-category').value,
        difficulty: document.getElementById('edit-difficulty').value,
        speed: document.getElementById('edit-speed').value
      });
      document.getElementById('edit-modal').classList.add('hidden');
      global.PBAudio.playClick();
      refreshDashboard();
    });
  }

  document.addEventListener('DOMContentLoaded', bindEvents);
})(window);
