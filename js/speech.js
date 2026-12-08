// Web Speech API + 80%+ pronunciation similarity matcher
(function (global) {
  const SpeechRecognition = global.SpeechRecognition || global.webkitSpeechRecognition;

  function normalizeText(str) {
    return (str || '')
      .toLowerCase()
      .replace(/[^a-z\s]/g, '')
      .replace(/\s+/g, ' ')
      .trim();
  }

  function levenshtein(a, b) {
    const m = a.length;
    const n = b.length;
    if (m === 0) return n;
    if (n === 0) return m;
    const dp = Array.from({ length: m + 1 }, () => new Array(n + 1).fill(0));
    for (let i = 0; i <= m; i++) dp[i][0] = i;
    for (let j = 0; j <= n; j++) dp[0][j] = j;
    for (let i = 1; i <= m; i++) {
      for (let j = 1; j <= n; j++) {
        const cost = a[i - 1] === b[j - 1] ? 0 : 1;
        dp[i][j] = Math.min(
          dp[i - 1][j] + 1,
          dp[i][j - 1] + 1,
          dp[i - 1][j - 1] + cost
        );
      }
    }
    return dp[m][n];
  }

  function wordSimilarity(spoken, target) {
    const s = normalizeText(spoken);
    const t = normalizeText(target);
    if (!s || !t) return 0;
    if (s === t) return 100;

    // Also compare against individual spoken tokens in case student said a short phrase
    const tokens = s.split(' ');
    let best = 0;
    for (const candidate of [s, ...tokens]) {
      const maxLen = Math.max(candidate.length, t.length);
      if (maxLen === 0) continue;
      const dist = levenshtein(candidate, t);
      const score = Math.round(((maxLen - dist) / maxLen) * 100);
      if (score > best) best = score;
    }
    return best;
  }

  function evaluateAlternatives(alternatives, targetWord) {
    let bestScore = 0;
    let bestTranscript = '';
    for (const alt of alternatives) {
      const score = wordSimilarity(alt, targetWord);
      if (score > bestScore) {
        bestScore = score;
        bestTranscript = alt;
      }
    }
    return {
      matched: bestScore >= 80,
      score: bestScore,
      transcript: bestTranscript
    };
  }

  function isSupported() {
    return Boolean(SpeechRecognition);
  }

  function createRecognizer({ onResult, onStatus, onError }) {
    if (!SpeechRecognition) {
      return {
        start: () => onError && onError('unsupported'),
        stop: () => {}
      };
    }

    let recognition = null;
    let shouldListen = false;

    function initAndStart() {
      recognition = new SpeechRecognition();
      recognition.lang = 'en-US';
      recognition.continuous = true;
      recognition.interimResults = false;
      recognition.maxAlternatives = 3;

      recognition.onstart = () => {
        if (onStatus) onStatus('listening');
      };

      recognition.onresult = (event) => {
        const lastIdx = event.results.length - 1;
        const result = event.results[lastIdx];
        if (!result || !result.isFinal) return;
        const alts = [];
        for (let i = 0; i < result.length; i++) {
          alts.push(result[i].transcript);
        }
        if (onResult) onResult(alts);
      };

      recognition.onerror = (event) => {
        if (event.error === 'not-allowed' || event.error === 'service-not-allowed') {
          shouldListen = false;
          if (onError) onError('permission-denied');
        } else if (event.error !== 'no-speech' && event.error !== 'aborted') {
          if (onError) onError(event.error);
        }
      };

      recognition.onend = () => {
        if (shouldListen) {
          setTimeout(() => {
            if (shouldListen) {
              try {
                initAndStart();
              } catch {
                // ignore rapid restart errors
              }
            }
          }, 180);
        } else if (onStatus) {
          onStatus('stopped');
        }
      };

      try {
        recognition.start();
      } catch {
        // ignore if already started
      }
    }

    return {
      start() {
        shouldListen = true;
        initAndStart();
      },
      stop() {
        shouldListen = false;
        if (recognition) {
          try {
            recognition.stop();
          } catch {
            // ignore
          }
          recognition = null;
        }
        if (onStatus) onStatus('stopped');
      }
    };
  }

  global.PBSpeech = {
    isSupported,
    wordSimilarity,
    evaluateAlternatives,
    createRecognizer
  };
})(window);
