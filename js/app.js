// Student App Router & Screen Controller
(function (global) {
  const screens = {
    home: document.getElementById('screen-home'),
    setup: document.getElementById('screen-setup'),
    game: document.getElementById('screen-game'),
    result: document.getElementById('screen-result')
  };

  let selectedSpeed = 'Medium';
  let selectedCategory = '';

  function showScreen(name) {
    Object.keys(screens).forEach((key) => {
      screens[key].classList.toggle('hidden', key !== name);
    });
  }

  function refreshHomeStats() {
    const words = global.PBData.getWords();
    const stats = global.PBData.getStats();
    document.getElementById('home-total-words').textContent = words.length;
    document.getElementById('home-high-score').textContent = stats.highScore || 0;
    document.getElementById('home-best-accuracy').textContent = `${stats.bestAccuracy || 0}%`;
  }

  function renderSetupScreen() {
    const settings = global.PBData.getSettings();
    selectedSpeed = settings.defaultSpeed || 'Medium';

    // Update speed durations on buttons
    ['Slow', 'Medium', 'Fast'].forEach((sp) => {
      const span = document.querySelector(`[data-speed-sec="${sp}"]`);
      if (span) span.textContent = `${settings.speedDurations[sp]}s`;
    });
    updateSpeedButtons();

    // Populate categories
    const cats = global.PBData.getCategories();
    const words = global.PBData.getWords();
    const container = document.getElementById('category-selector');
    container.innerHTML = '';

    const availableCats = cats.filter((c) =>
      words.some((w) => w.category.toLowerCase() === c.toLowerCase())
    );

    if (availableCats.length === 0) {
      container.innerHTML =
        '<div class="col-span-full text-center text-rose-600 font-bold py-4">No word sets available yet.</div>';
      selectedCategory = '';
      return;
    }

    if (!availableCats.includes(selectedCategory)) {
      selectedCategory = availableCats[0];
    }

    availableCats.forEach((cat) => {
      const count = words.filter((w) => w.category.toLowerCase() === cat.toLowerCase()).length;
      const btn = document.createElement('button');
      btn.type = 'button';
      btn.dataset.category = cat;
      btn.className =
        'cat-btn btn-3d text-left p-3.5 rounded-2xl border-3 font-extrabold transition cursor-pointer flex items-center justify-between';
      btn.innerHTML = `
        <span class="truncate pr-2">${escapeHtml(cat)}</span>
        <span class="shrink-0 whitespace-nowrap text-xs px-2.5 py-1 rounded-full bg-white/80 text-slate-700">${count} words</span>
      `;
      btn.addEventListener('click', () => {
        global.PBAudio.playClick();
        selectedCategory = cat;
        updateCategoryButtons();
      });
      container.appendChild(btn);
    });

    updateCategoryButtons();

    const speechWarning = document.getElementById('speech-warning');
    speechWarning.classList.toggle('hidden', global.PBSpeech.isSupported());
  }

  function updateSpeedButtons() {
    document.querySelectorAll('.speed-btn').forEach((btn) => {
      const active = btn.dataset.speed === selectedSpeed;
      btn.classList.toggle('bg-sky-500', active);
      btn.classList.toggle('text-white', active);
      btn.classList.toggle('border-sky-700', active);
      btn.classList.toggle('bg-sky-50', !active);
      btn.classList.toggle('text-sky-900', !active);
      btn.classList.toggle('border-sky-200', !active);
    });
  }

  function updateCategoryButtons() {
    document.querySelectorAll('.cat-btn').forEach((btn) => {
      const active = btn.dataset.category === selectedCategory;
      btn.classList.toggle('bg-emerald-500', active);
      btn.classList.toggle('text-white', active);
      btn.classList.toggle('border-emerald-700', active);
      btn.classList.toggle('bg-slate-50', !active);
      btn.classList.toggle('text-slate-800', !active);
      btn.classList.toggle('border-slate-200', !active);
    });
  }

  function escapeHtml(str) {
    const div = document.createElement('div');
    div.textContent = str;
    return div.innerHTML;
  }

  global.onGameFinished = function ({ score, accuracy, correctWords, livesLeft }) {
    document.getElementById('result-title').textContent =
      livesLeft > 0 ? 'Awesome Blast!' : 'Nice Try!';
    document.getElementById('result-subtitle').textContent =
      livesLeft > 0 ? 'You finished all 10 words!' : 'You ran out of lives — try again!';

    let starsCount = 1;
    if (accuracy >= 80) starsCount = 3;
    else if (accuracy >= 50) starsCount = 2;
    else if (accuracy === 0) starsCount = 1;

    document.getElementById('result-stars').textContent =
      '⭐'.repeat(starsCount) + '☆'.repeat(3 - starsCount);

    document.getElementById('result-score').textContent = score;
    document.getElementById('result-accuracy').textContent = `${accuracy}%`;
    document.getElementById('result-correct-count').textContent = correctWords.length;

    const listEl = document.getElementById('result-correct-list');
    listEl.innerHTML = '';
    if (correctWords.length === 0) {
      listEl.innerHTML = '<span class="text-slate-500 font-bold text-sm">No words blasted this round.</span>';
    } else {
      correctWords.forEach((w) => {
        const pill = document.createElement('span');
        pill.className = 'bg-emerald-100 text-emerald-800 border border-emerald-300 font-extrabold text-sm px-3 py-1 rounded-full';
        pill.textContent = w;
        listEl.appendChild(pill);
      });
    }

    showScreen('result');
  };

  function bindEvents() {
    document.getElementById('btn-go-setup').addEventListener('click', () => {
      global.PBAudio.playClick();
      renderSetupScreen();
      showScreen('setup');
    });

    document.getElementById('btn-setup-back').addEventListener('click', () => {
      global.PBAudio.playClick();
      refreshHomeStats();
      showScreen('home');
    });

    document.querySelectorAll('.speed-btn').forEach((btn) => {
      btn.addEventListener('click', () => {
        global.PBAudio.playClick();
        selectedSpeed = btn.dataset.speed;
        updateSpeedButtons();
      });
    });

    document.getElementById('btn-start-game').addEventListener('click', () => {
      global.PBAudio.playClick();
      if (!selectedCategory) return;
      showScreen('game');
      const started = global.PBGame.start({
        category: selectedCategory,
        speedName: selectedSpeed
      });
      if (!started) showScreen('setup');
    });

    document.getElementById('btn-quit-game').addEventListener('click', () => {
      global.PBAudio.playClick();
      global.PBGame.stop();
      refreshHomeStats();
      showScreen('home');
    });

    document.getElementById('btn-play-again').addEventListener('click', () => {
      global.PBAudio.playClick();
      showScreen('game');
      global.PBGame.start({
        category: selectedCategory,
        speedName: selectedSpeed
      });
    });

    document.getElementById('btn-result-home').addEventListener('click', () => {
      global.PBAudio.playClick();
      refreshHomeStats();
      showScreen('home');
    });
  }

  function registerPWA() {
    if ('serviceWorker' in navigator) {
      navigator.serviceWorker.register('./sw.js').catch(() => {});
    }
  }

  document.addEventListener('DOMContentLoaded', () => {
    refreshHomeStats();
    bindEvents();
    registerPWA();
  });
})(window);
