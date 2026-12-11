// Student Game Engine: Left-to-Right word movement, 2 chances, 3 lives, 10-word round
(function (global) {
  const TOTAL_WORDS_PER_ROUND = 10;
  const MAX_LIVES = 3;
  const MAX_CHANCES = 2;

  let state = {
    words: [],
    currentIndex: 0,
    score: 0,
    stars: 0,
    lives: MAX_LIVES,
    chancesLeft: MAX_CHANCES,
    correctWords: [],
    attemptedWords: 0,
    elapsedSeconds: 0,
    speedName: 'Medium',
    durationSeconds: 8,
    category: '',
    isRunning: false,
    isTransitioning: false,
    wordStartTime: 0,
    rafId: null,
    timerId: null,
    recognizer: null
  };

  const els = {};

  function cacheElements() {
    els.score = document.getElementById('hud-score');
    els.lives = document.getElementById('hud-lives');
    els.timer = document.getElementById('hud-timer');
    els.accuracy = document.getElementById('hud-accuracy');
    els.wordNum = document.getElementById('hud-word-num');
    els.stars = document.getElementById('hud-stars');
    els.progressBar = document.getElementById('game-progress-bar');

    els.arena = document.getElementById('game-arena');
    els.card = document.getElementById('word-card');
    els.cardWord = document.getElementById('card-word');
    els.cardDiff = document.getElementById('card-difficulty');
    els.cardChances = document.getElementById('card-chances');
    els.cardHint = document.getElementById('card-hint');
    els.hintSyllables = document.getElementById('hint-syllables');
    els.hintGuide = document.getElementById('hint-guide');

    els.feedback = document.getElementById('game-feedback');
    els.blastLayer = document.getElementById('blast-layer');
    els.wordTimeLeft = document.getElementById('word-time-left');
    els.wordFlightBar = document.getElementById('word-flight-bar');
    els.micBadge = document.getElementById('mic-badge');
    els.micStatus = document.getElementById('mic-status-text');
    els.micHeard = document.getElementById('mic-heard-text');
  }

  function shuffle(arr) {
    const copy = arr.slice();
    for (let i = copy.length - 1; i > 0; i--) {
      const j = Math.floor(Math.random() * (i + 1));
      [copy[i], copy[j]] = [copy[j], copy[i]];
    }
    return copy;
  }

  function buildRoundWords(category) {
    const allWords = global.PBData.getWords().filter(
      (w) => w.category.toLowerCase() === category.toLowerCase()
    );
    if (allWords.length === 0) return [];
    let pool = shuffle(allWords);
    while (pool.length < TOTAL_WORDS_PER_ROUND) {
      pool = pool.concat(shuffle(allWords));
    }
    return pool.slice(0, TOTAL_WORDS_PER_ROUND);
  }

  function formatTime(sec) {
    const m = String(Math.floor(sec / 60)).padStart(2, '0');
    const s = String(sec % 60).padStart(2, '0');
    return `${m}:${s}`;
  }

  function getAccuracy() {
    if (state.attemptedWords === 0) return 100;
    return Math.round((state.correctWords.length / state.attemptedWords) * 100);
  }

  function updateHUD() {
    els.score.textContent = state.score;
    els.stars.textContent = state.stars;
    els.lives.textContent = state.lives > 0 ? '❤️'.repeat(state.lives) : '💔';
    els.timer.textContent = formatTime(state.elapsedSeconds);
    els.accuracy.textContent = `${getAccuracy()}%`;
    const total = state.words.length;
    const shownIdx = Math.min(state.currentIndex + 1, total);
    els.wordNum.textContent = `${shownIdx}/${total}`;
    const pct = Math.round((state.currentIndex / total) * 100);
    els.progressBar.style.width = `${pct}%`;
  }

  function showFeedback(text, type) {
    els.feedback.textContent = text;
    els.feedback.className =
      'absolute top-4 left-1/2 -translate-x-1/2 z-30 px-6 py-2.5 rounded-full font-display text-xl sm:text-2xl font-bold shadow-xl border-3 animate-pop ';
    if (type === 'success') {
      els.feedback.classList.add('bg-emerald-500', 'text-white', 'border-emerald-200');
    } else if (type === 'warn') {
      els.feedback.classList.add('bg-amber-400', 'text-amber-950', 'border-amber-100');
    } else {
      els.feedback.classList.add('bg-rose-500', 'text-white', 'border-rose-200');
    }
  }

  function hideFeedback() {
    els.feedback.classList.add('hidden');
  }

  function spawnBlastAtCard() {
    const arenaRect = els.arena.getBoundingClientRect();
    const cardRect = els.card.getBoundingClientRect();
    const cx = cardRect.left - arenaRect.left + cardRect.width / 2;
    const cy = cardRect.top - arenaRect.top + cardRect.height / 2;

    const ring = document.createElement('div');
    ring.className = 'blast-ring';
    ring.style.left = `${cx}px`;
    ring.style.top = `${cy}px`;
    els.blastLayer.appendChild(ring);

    const colors = ['#facc15', '#f97316', '#ef4444', '#22c55e', '#38bdf8', '#a855f7'];
    for (let i = 0; i < 24; i++) {
      const piece = document.createElement('div');
      piece.className = 'confetti-piece';
      const angle = (Math.PI * 2 * i) / 24 + (Math.random() - 0.5) * 0.4;
      const dist = 70 + Math.random() * 140;
      piece.style.left = `${cx}px`;
      piece.style.top = `${cy}px`;
      piece.style.backgroundColor = colors[i % colors.length];
      piece.style.setProperty('--tx', `${Math.cos(angle) * dist}px`);
      piece.style.setProperty('--ty', `${Math.sin(angle) * dist}px`);
      piece.style.setProperty('--rot', `${Math.round(Math.random() * 540 - 270)}deg`);
      els.blastLayer.appendChild(piece);
    }

    setTimeout(() => {
      els.blastLayer.innerHTML = '';
    }, 900);
  }

  function spawnCurrentWord() {
    if (!state.isRunning) return;
    if (state.currentIndex >= state.words.length || state.lives <= 0) {
      finishGame();
      return;
    }

    const item = state.words[state.currentIndex];
    state.chancesLeft = MAX_CHANCES;
    state.isTransitioning = false;

    els.card.classList.remove('hidden', 'animate-blast', 'animate-shake');
    els.card.style.left = '16px';
    els.card.style.opacity = '1';

    els.cardWord.textContent = item.word;
    els.cardDiff.textContent = item.difficulty || 'Medium';
    els.cardChances.textContent = `${state.chancesLeft} Chances`;
    els.cardChances.className = 'text-xs font-extrabold uppercase px-2.5 py-0.5 rounded-full bg-amber-100 text-amber-700';

    // Hint stays hidden until 1st wrong attempt
    els.cardHint.classList.add('hidden');
    els.hintSyllables.textContent = item.syllable_breakdown || item.word;
    els.hintGuide.textContent = item.pronunciation_guide || item.word;

    hideFeedback();
    updateWordFlightUI(0);
    updateHUD();

    state.wordStartTime = performance.now();
    cancelAnimationFrame(state.rafId);
    state.rafId = requestAnimationFrame(animateWord);
  }

  function updateWordFlightUI(progress) {
    const remaining = Math.max(0, state.durationSeconds * (1 - progress));
    if (els.wordTimeLeft) {
      els.wordTimeLeft.textContent = `${remaining.toFixed(1)}s left`;
      els.wordTimeLeft.className = 'tabular-nums ' + (
        progress < 0.5 ? 'text-emerald-700' : progress < 0.8 ? 'text-amber-600' : 'text-rose-600'
      );
    }
    if (els.wordFlightBar) {
      els.wordFlightBar.style.width = `${Math.round(progress * 100)}%`;
      els.wordFlightBar.className = 'h-full rounded-full transition-none ' + (
        progress < 0.5 ? 'bg-emerald-500' : progress < 0.8 ? 'bg-amber-400' : 'bg-rose-500'
      );
    }
  }

  function animateWord(now) {
    if (!state.isRunning || state.isTransitioning) return;

    const elapsedSec = (now - state.wordStartTime) / 1000;
    const progress = Math.min(elapsedSec / state.durationSeconds, 1);

    const arenaWidth = els.arena.clientWidth;
    const cardWidth = els.card.offsetWidth;
    const startX = 12;
    const maxX = Math.max(startX + 24, arenaWidth - cardWidth - 12);
    const currentX = startX + (maxX - startX) * progress;

    els.card.style.left = `${currentX}px`;
    updateWordFlightUI(progress);

    if (progress >= 1) {
      handleWordMissed('Time Up! -1 Life');
      return;
    }

    state.rafId = requestAnimationFrame(animateWord);
  }

  function handleWordSuccess() {
    if (!state.isRunning || state.isTransitioning) return;
    state.isTransitioning = true;
    cancelAnimationFrame(state.rafId);

    const item = state.words[state.currentIndex];
    state.score += 10;
    state.stars += 1;
    state.attemptedWords += 1;
    state.correctWords.push(item.word);

    global.PBAudio.playBlast();
    spawnBlastAtCard();
    els.card.classList.add('animate-blast');
    showFeedback('Excellent! +10', 'success');
    updateHUD();

    setTimeout(() => {
      state.currentIndex += 1;
      spawnCurrentWord();
    }, 850);
  }

  function handleWrongAttempt() {
    if (!state.isRunning || state.isTransitioning) return;
    state.chancesLeft -= 1;
    global.PBAudio.playWrong();

    els.card.classList.remove('animate-shake');
    void els.card.offsetWidth; // trigger reflow
    els.card.classList.add('animate-shake');

    if (state.chancesLeft > 0) {
      // Reveal Syllable Breakdown & Pronunciation Guide hint after 1st wrong attempt
      els.cardHint.classList.remove('hidden');
      els.cardChances.textContent = `${state.chancesLeft} Chance Left`;
      els.cardChances.className = 'text-xs font-extrabold uppercase px-2.5 py-0.5 rounded-full bg-rose-100 text-rose-700';
      showFeedback('Try Again!', 'warn');
    } else {
      handleWordMissed('Out of Chances! -1 Life');
    }
  }

  function handleWordMissed(message) {
    if (!state.isRunning || state.isTransitioning) return;
    state.isTransitioning = true;
    cancelAnimationFrame(state.rafId);

    state.lives -= 1;
    state.attemptedWords += 1;
    global.PBAudio.playWrong();
    showFeedback(message, 'error');
    updateHUD();

    setTimeout(() => {
      if (state.lives <= 0) {
        finishGame();
      } else {
        state.currentIndex += 1;
        spawnCurrentWord();
      }
    }, 950);
  }

  function onSpeechResult(alternatives) {
    if (!state.isRunning || state.isTransitioning) return;
    const item = state.words[state.currentIndex];
    if (!item) return;

    const evalRes = global.PBSpeech.evaluateAlternatives(alternatives, item.word);
    els.micHeard.textContent = `Heard: "${evalRes.transcript || alternatives[0] || ''}" (${evalRes.score}%)`;

    if (evalRes.matched) {
      handleWordSuccess();
    } else {
      handleWrongAttempt();
    }
  }

  function startSpeech() {
    if (state.recognizer) state.recognizer.stop();
    state.recognizer = global.PBSpeech.createRecognizer({
      onResult: onSpeechResult,
      onStatus: (status) => {
        if (status === 'listening') {
          els.micStatus.textContent = 'Listening... Speak the word loudly!';
          els.micBadge.classList.add('mic-listening');
        } else {
          els.micBadge.classList.remove('mic-listening');
        }
      },
      onError: (err) => {
        if (err === 'permission-denied') {
          els.micStatus.textContent = 'Microphone blocked! Please allow mic access.';
          els.micBadge.classList.remove('mic-listening');
        } else if (err === 'unsupported') {
          els.micStatus.textContent = 'Speech recognition unavailable in this browser.';
          els.micBadge.classList.remove('mic-listening');
        }
      }
    });
    state.recognizer.start();
  }

  function stopAll() {
    state.isRunning = false;
    cancelAnimationFrame(state.rafId);
    clearInterval(state.timerId);
    if (state.recognizer) {
      state.recognizer.stop();
      state.recognizer = null;
    }
  }

  function finishGame() {
    stopAll();
    els.progressBar.style.width = '100%';
    const finalAccuracy = state.attemptedWords > 0
      ? Math.round((state.correctWords.length / state.words.length) * 100)
      : 0;

    global.PBData.recordPlay(state.score, finalAccuracy);
    global.PBAudio.playWin();

    if (typeof global.onGameFinished === 'function') {
      global.onGameFinished({
        score: state.score,
        accuracy: finalAccuracy,
        correctWords: state.correctWords,
        livesLeft: state.lives,
        totalWords: state.words.length
      });
    }
  }

  function start({ category, speedName }) {
    cacheElements();
    stopAll();

    const settings = global.PBData.getSettings();
    const duration = (settings.speedDurations && settings.speedDurations[speedName]) || 8;
    const words = buildRoundWords(category);

    if (words.length === 0) {
      alert('No words found in this category! Please choose another category.');
      return false;
    }

    state = {
      words,
      currentIndex: 0,
      score: 0,
      stars: 0,
      lives: MAX_LIVES,
      chancesLeft: MAX_CHANCES,
      correctWords: [],
      attemptedWords: 0,
      elapsedSeconds: 0,
      speedName,
      durationSeconds: duration,
      category,
      isRunning: true,
      isTransitioning: false,
      wordStartTime: 0,
      rafId: null,
      timerId: null,
      recognizer: null
    };

    els.micHeard.textContent = 'Heard: —';
    updateHUD();

    state.timerId = setInterval(() => {
      if (!state.isRunning) return;
      state.elapsedSeconds += 1;
      els.timer.textContent = formatTime(state.elapsedSeconds);
    }, 1000);

    startSpeech();
    spawnCurrentWord();
    return true;
  }

  global.PBGame = {
    start,
    stop: stopAll
  };
})(window);
