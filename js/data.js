// Shared data store & LocalStorage persistence for Pronunciation Blast Game
(function (global) {
  const KEYS = {
    WORDS: 'pb_words_v1',
    CATEGORIES: 'pb_categories_v1',
    SETTINGS: 'pb_settings_v1',
    STATS: 'pb_stats_v1'
  };

  const DEFAULT_CATEGORIES = ['After Twenty Years', 'Animals', 'Fruits'];

  const DEFAULT_SETTINGS = {
    adminPassword: 'admin123',
    defaultSpeed: 'Medium',
    speedDurations: {
      Slow: 12,
      Medium: 8,
      Fast: 4
    }
  };

  const DEFAULT_STATS = {
    highScore: 0,
    bestAccuracy: 0,
    totalPlays: 0
  };

  const DEFAULT_WORDS = [
    // After Twenty Years (12 words)
    { id: 'w1', word: 'fundamentally', syllable_breakdown: 'fun-da-men-tal-ly', pronunciation_guide: 'fun-duh-MEN-tuh-lee', category: 'After Twenty Years', difficulty: 'Hard', speed: 'Slow' },
    { id: 'w2', word: 'appointment', syllable_breakdown: 'ap-point-ment', pronunciation_guide: 'uh-POINT-munt', category: 'After Twenty Years', difficulty: 'Medium', speed: 'Medium' },
    { id: 'w3', word: 'patrolman', syllable_breakdown: 'pa-trol-man', pronunciation_guide: 'puh-TROHL-mun', category: 'After Twenty Years', difficulty: 'Medium', speed: 'Medium' },
    { id: 'w4', word: 'vicinity', syllable_breakdown: 'vi-cin-i-ty', pronunciation_guide: 'vuh-SIN-uh-tee', category: 'After Twenty Years', difficulty: 'Hard', speed: 'Slow' },
    { id: 'w5', word: 'habitual', syllable_breakdown: 'ha-bit-u-al', pronunciation_guide: 'huh-BICH-oo-ul', category: 'After Twenty Years', difficulty: 'Hard', speed: 'Slow' },
    { id: 'w6', word: 'spectators', syllable_breakdown: 'spec-ta-tors', pronunciation_guide: 'SPEK-tay-turz', category: 'After Twenty Years', difficulty: 'Medium', speed: 'Medium' },
    { id: 'w7', word: 'disappear', syllable_breakdown: 'dis-ap-pear', pronunciation_guide: 'dis-uh-PEER', category: 'After Twenty Years', difficulty: 'Easy', speed: 'Medium' },
    { id: 'w8', word: 'proposition', syllable_breakdown: 'prop-o-si-tion', pronunciation_guide: 'prop-uh-ZISH-un', category: 'After Twenty Years', difficulty: 'Hard', speed: 'Slow' },
    { id: 'w9', word: 'destiny', syllable_breakdown: 'des-ti-ny', pronunciation_guide: 'DES-tuh-nee', category: 'After Twenty Years', difficulty: 'Easy', speed: 'Medium' },
    { id: 'w10', word: 'diamond', syllable_breakdown: 'di-a-mond', pronunciation_guide: 'DY-uh-mund', category: 'After Twenty Years', difficulty: 'Easy', speed: 'Medium' },
    { id: 'w11', word: 'staunchest', syllable_breakdown: 'staunch-est', pronunciation_guide: 'STAWN-chest', category: 'After Twenty Years', difficulty: 'Hard', speed: 'Slow' },
    { id: 'w12', word: 'absurdity', syllable_breakdown: 'ab-sur-di-ty', pronunciation_guide: 'ub-SUR-duh-tee', category: 'After Twenty Years', difficulty: 'Hard', speed: 'Slow' },

    // Animals (12 words)
    { id: 'a1', word: 'elephant', syllable_breakdown: 'el-e-phant', pronunciation_guide: 'EL-uh-funt', category: 'Animals', difficulty: 'Easy', speed: 'Medium' },
    { id: 'a2', word: 'giraffe', syllable_breakdown: 'gi-raffe', pronunciation_guide: 'juh-RAF', category: 'Animals', difficulty: 'Easy', speed: 'Medium' },
    { id: 'a3', word: 'kangaroo', syllable_breakdown: 'kan-ga-roo', pronunciation_guide: 'kang-guh-ROO', category: 'Animals', difficulty: 'Medium', speed: 'Medium' },
    { id: 'a4', word: 'crocodile', syllable_breakdown: 'croc-o-dile', pronunciation_guide: 'KROK-uh-dyle', category: 'Animals', difficulty: 'Medium', speed: 'Medium' },
    { id: 'a5', word: 'butterfly', syllable_breakdown: 'but-ter-fly', pronunciation_guide: 'BUT-ur-fly', category: 'Animals', difficulty: 'Easy', speed: 'Fast' },
    { id: 'a6', word: 'penguin', syllable_breakdown: 'pen-guin', pronunciation_guide: 'PENG-gwin', category: 'Animals', difficulty: 'Easy', speed: 'Medium' },
    { id: 'a7', word: 'dolphin', syllable_breakdown: 'dol-phin', pronunciation_guide: 'DOL-fin', category: 'Animals', difficulty: 'Easy', speed: 'Fast' },
    { id: 'a8', word: 'chameleon', syllable_breakdown: 'cha-me-le-on', pronunciation_guide: 'kuh-MEE-lee-un', category: 'Animals', difficulty: 'Hard', speed: 'Slow' },
    { id: 'a9', word: 'squirrel', syllable_breakdown: 'squir-rel', pronunciation_guide: 'SKWUR-ul', category: 'Animals', difficulty: 'Hard', speed: 'Slow' },
    { id: 'a10', word: 'hedgehog', syllable_breakdown: 'hedge-hog', pronunciation_guide: 'HEJ-hog', category: 'Animals', difficulty: 'Medium', speed: 'Medium' },
    { id: 'a11', word: 'flamingo', syllable_breakdown: 'fla-min-go', pronunciation_guide: 'fluh-MING-goh', category: 'Animals', difficulty: 'Medium', speed: 'Medium' },
    { id: 'a12', word: 'rhinoceros', syllable_breakdown: 'rhi-noc-er-os', pronunciation_guide: 'ry-NOS-ur-us', category: 'Animals', difficulty: 'Hard', speed: 'Slow' },

    // Fruits (12 words)
    { id: 'f1', word: 'pineapple', syllable_breakdown: 'pine-ap-ple', pronunciation_guide: 'PYNE-ap-ul', category: 'Fruits', difficulty: 'Easy', speed: 'Medium' },
    { id: 'f2', word: 'strawberry', syllable_breakdown: 'straw-ber-ry', pronunciation_guide: 'STRAW-ber-ee', category: 'Fruits', difficulty: 'Easy', speed: 'Medium' },
    { id: 'f3', word: 'watermelon', syllable_breakdown: 'wa-ter-mel-on', pronunciation_guide: 'WAW-tur-mel-un', category: 'Fruits', difficulty: 'Medium', speed: 'Medium' },
    { id: 'f4', word: 'pomegranate', syllable_breakdown: 'pom-e-gran-ate', pronunciation_guide: 'POM-uh-gran-it', category: 'Fruits', difficulty: 'Hard', speed: 'Slow' },
    { id: 'f5', word: 'blueberry', syllable_breakdown: 'blue-ber-ry', pronunciation_guide: 'BLOO-ber-ee', category: 'Fruits', difficulty: 'Easy', speed: 'Fast' },
    { id: 'f6', word: 'banana', syllable_breakdown: 'ba-na-na', pronunciation_guide: 'buh-NAN-uh', category: 'Fruits', difficulty: 'Easy', speed: 'Fast' },
    { id: 'f7', word: 'apricot', syllable_breakdown: 'a-pri-cot', pronunciation_guide: 'AY-pruh-kot', category: 'Fruits', difficulty: 'Medium', speed: 'Medium' },
    { id: 'f8', word: 'raspberry', syllable_breakdown: 'rasp-ber-ry', pronunciation_guide: 'RAZ-ber-ee', category: 'Fruits', difficulty: 'Medium', speed: 'Medium' },
    { id: 'f9', word: 'avocado', syllable_breakdown: 'av-o-ca-do', pronunciation_guide: 'av-uh-KAH-doh', category: 'Fruits', difficulty: 'Medium', speed: 'Medium' },
    { id: 'f10', word: 'tangerine', syllable_breakdown: 'tan-ge-rine', pronunciation_guide: 'tan-juh-REEN', category: 'Fruits', difficulty: 'Hard', speed: 'Slow' },
    { id: 'f11', word: 'papaya', syllable_breakdown: 'pa-pa-ya', pronunciation_guide: 'puh-PY-uh', category: 'Fruits', difficulty: 'Easy', speed: 'Medium' },
    { id: 'f12', word: 'cantaloupe', syllable_breakdown: 'can-ta-loupe', pronunciation_guide: 'KAN-tuh-lohp', category: 'Fruits', difficulty: 'Hard', speed: 'Slow' }
  ];

  function readJSON(key, fallback) {
    try {
      const raw = localStorage.getItem(key);
      if (!raw) return null;
      return JSON.parse(raw);
    } catch {
      return null;
    }
  }

  function writeJSON(key, value) {
    localStorage.setItem(key, JSON.stringify(value));
  }

  function init() {
    if (!readJSON(KEYS.CATEGORIES)) {
      writeJSON(KEYS.CATEGORIES, DEFAULT_CATEGORIES);
    }
    if (!readJSON(KEYS.WORDS)) {
      writeJSON(KEYS.WORDS, DEFAULT_WORDS);
    }
    if (!readJSON(KEYS.SETTINGS)) {
      writeJSON(KEYS.SETTINGS, DEFAULT_SETTINGS);
    }
    if (!readJSON(KEYS.STATS)) {
      writeJSON(KEYS.STATS, DEFAULT_STATS);
    }
  }

  function getWords() {
    init();
    return readJSON(KEYS.WORDS) || [];
  }

  function saveWords(words) {
    writeJSON(KEYS.WORDS, words);
  }

  function addWord(wordObj) {
    const words = getWords();
    const newWord = {
      id: 'w_' + Date.now() + '_' + Math.random().toString(36).slice(2, 6),
      word: (wordObj.word || '').trim(),
      syllable_breakdown: (wordObj.syllable_breakdown || '').trim(),
      pronunciation_guide: (wordObj.pronunciation_guide || '').trim(),
      category: (wordObj.category || 'General').trim(),
      difficulty: wordObj.difficulty || 'Medium',
      speed: wordObj.speed || 'Medium'
    };
    words.unshift(newWord);
    saveWords(words);
    ensureCategory(newWord.category);
    return newWord;
  }

  function addWordsBulk(wordList) {
    const words = getWords();
    const added = [];
    for (const item of wordList) {
      if (!item.word || !item.word.trim()) continue;
      const newWord = {
        id: 'w_' + Date.now() + '_' + Math.random().toString(36).slice(2, 7),
        word: item.word.trim(),
        syllable_breakdown: (item.syllable_breakdown || '').trim(),
        pronunciation_guide: (item.pronunciation_guide || '').trim(),
        category: (item.category || 'General').trim(),
        difficulty: normalizeChoice(item.difficulty, ['Easy', 'Medium', 'Hard'], 'Medium'),
        speed: normalizeChoice(item.speed, ['Slow', 'Medium', 'Fast'], 'Medium')
      };
      words.unshift(newWord);
      added.push(newWord);
      ensureCategory(newWord.category);
    }
    saveWords(words);
    return added;
  }

  function updateWord(id, updates) {
    const words = getWords();
    const idx = words.findIndex((w) => w.id === id);
    if (idx === -1) return null;
    words[idx] = { ...words[idx], ...updates };
    saveWords(words);
    if (updates.category) ensureCategory(updates.category);
    return words[idx];
  }

  function deleteWord(id) {
    const words = getWords().filter((w) => w.id !== id);
    saveWords(words);
  }

  function getCategories() {
    init();
    return readJSON(KEYS.CATEGORIES) || [];
  }

  function saveCategories(cats) {
    writeJSON(KEYS.CATEGORIES, cats);
  }

  function ensureCategory(name) {
    const clean = (name || '').trim();
    if (!clean) return;
    const cats = getCategories();
    if (!cats.some((c) => c.toLowerCase() === clean.toLowerCase())) {
      cats.push(clean);
      saveCategories(cats);
    }
  }

  function addCategory(name) {
    const clean = (name || '').trim();
    if (!clean) return false;
    const cats = getCategories();
    if (cats.some((c) => c.toLowerCase() === clean.toLowerCase())) return false;
    cats.push(clean);
    saveCategories(cats);
    return true;
  }

  function deleteCategory(name) {
    const cats = getCategories().filter((c) => c !== name);
    saveCategories(cats);
  }

  function getSettings() {
    init();
    const saved = readJSON(KEYS.SETTINGS) || {};
    return {
      ...DEFAULT_SETTINGS,
      ...saved,
      speedDurations: {
        ...DEFAULT_SETTINGS.speedDurations,
        ...(saved.speedDurations || {})
      }
    };
  }

  function saveSettings(updates) {
    const current = getSettings();
    const next = {
      ...current,
      ...updates,
      speedDurations: {
        ...current.speedDurations,
        ...(updates.speedDurations || {})
      }
    };
    writeJSON(KEYS.SETTINGS, next);
    return next;
  }

  function getStats() {
    init();
    return { ...DEFAULT_STATS, ...(readJSON(KEYS.STATS) || {}) };
  }

  function recordPlay(score, accuracy) {
    const stats = getStats();
    const next = {
      totalPlays: (stats.totalPlays || 0) + 1,
      highScore: Math.max(stats.highScore || 0, score),
      bestAccuracy: Math.max(stats.bestAccuracy || 0, accuracy)
    };
    writeJSON(KEYS.STATS, next);
    return next;
  }

  function normalizeChoice(val, allowed, fallback) {
    if (!val) return fallback;
    const lower = String(val).trim().toLowerCase();
    const match = allowed.find((a) => a.toLowerCase() === lower);
    return match || fallback;
  }

  function parseCSV(text) {
    const rows = [];
    let current = [];
    let field = '';
    let inQuotes = false;

    for (let i = 0; i < text.length; i++) {
      const ch = text[i];
      if (inQuotes) {
        if (ch === '"') {
          if (text[i + 1] === '"') {
            field += '"';
            i++;
          } else {
            inQuotes = false;
          }
        } else {
          field += ch;
        }
      } else {
        if (ch === '"') {
          inQuotes = true;
        } else if (ch === ',') {
          current.push(field.trim());
          field = '';
        } else if (ch === '\r' || ch === '\n') {
          if (ch === '\r' && text[i + 1] === '\n') i++;
          current.push(field.trim());
          if (current.some((cell) => cell !== '')) rows.push(current);
          current = [];
          field = '';
        } else {
          field += ch;
        }
      }
    }
    if (field !== '' || current.length > 0) {
      current.push(field.trim());
      if (current.some((cell) => cell !== '')) rows.push(current);
    }

    if (rows.length === 0) return [];
    const header = rows[0].map((h) => h.toLowerCase().replace(/\s+/g, '_'));
    const hasHeader = header.includes('word');
    const dataRows = hasHeader ? rows.slice(1) : rows;

    return dataRows
      .filter((r) => r[0] && r[0].trim())
      .map((r) => {
        if (hasHeader) {
          const obj = {};
          header.forEach((h, idx) => {
            obj[h] = r[idx] || '';
          });
          return {
            word: obj.word || '',
            syllable_breakdown: obj.syllable_breakdown || '',
            pronunciation_guide: obj.pronunciation_guide || '',
            category: obj.category || 'General',
            difficulty: normalizeChoice(obj.difficulty, ['Easy', 'Medium', 'Hard'], 'Medium'),
            speed: normalizeChoice(obj.speed, ['Slow', 'Medium', 'Fast'], 'Medium')
          };
        }
        return {
          word: r[0] || '',
          syllable_breakdown: r[1] || '',
          pronunciation_guide: r[2] || '',
          category: r[3] || 'General',
          difficulty: normalizeChoice(r[4], ['Easy', 'Medium', 'Fast'], 'Medium'),
          speed: normalizeChoice(r[5], ['Slow', 'Medium', 'Fast'], 'Medium')
        };
      });
  }

  function getSampleCSV() {
    return [
      'word,syllable_breakdown,pronunciation_guide,category,difficulty,speed',
      'fundamentally,fun-da-men-tal-ly,fun-duh-MEN-tuh-lee,After Twenty Years,Hard,Slow',
      'butterfly,but-ter-fly,BUT-ur-fly,Animals,Easy,Fast',
      'pomegranate,pom-e-gran-ate,POM-uh-gran-it,Fruits,Hard,Slow'
    ].join('\n');
  }

  init();

  global.PBData = {
    getWords,
    saveWords,
    addWord,
    addWordsBulk,
    updateWord,
    deleteWord,
    getCategories,
    addCategory,
    deleteCategory,
    getSettings,
    saveSettings,
    getStats,
    recordPlay,
    parseCSV,
    getSampleCSV
  };
})(window);
