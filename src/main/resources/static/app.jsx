const { useState, useEffect, useRef, useMemo } = React;

// ---------------------------------------------------------------------------
// SVG Icons
// ---------------------------------------------------------------------------
function ZapIcon({ className = "w-5 h-5" }) {
  return (
    <svg className={className} fill="none" viewBox="0 0 24 24" stroke="currentColor">
      <polygon points="13 2 3 14 12 14 11 22 21 10 12 10 13 2" strokeWidth="2" strokeLinecap="round" strokeLinejoin="round" />
    </svg>
  );
}

function FlameIcon({ className = "w-5 h-5" }) {
  return (
    <svg className={className} fill="none" viewBox="0 0 24 24" stroke="currentColor">
      <path strokeLinecap="round" strokeLinejoin="round" strokeWidth="2" d="M17.657 18.657A8 8 0 016.343 7.343S7 9 9 10c0-2 .5-5 2.986-7C14 5 16.09 5.777 17.656 7.343A7.975 7.975 0 0120 13a7.975 7.975 0 01-2.343 5.657z" />
      <path strokeLinecap="round" strokeLinejoin="round" strokeWidth="2" d="M9.879 16.121A3 3 0 1012.015 11L11 14H9c0 .768.293 1.536.879 2.121z" />
    </svg>
  );
}

function ClockIcon({ className = "w-5 h-5" }) {
  return (
    <svg className={className} fill="none" viewBox="0 0 24 24" stroke="currentColor">
      <circle cx="12" cy="12" r="10" strokeWidth="2" />
      <polyline points="12 6 12 12 16 14" strokeWidth="2" strokeLinecap="round" strokeLinejoin="round" />
    </svg>
  );
}

function LayersIcon({ className = "w-5 h-5" }) {
  return (
    <svg className={className} fill="none" viewBox="0 0 24 24" stroke="currentColor">
      <polygon points="12 2 2 7 12 12 22 7 12 2" strokeWidth="2" strokeLinecap="round" strokeLinejoin="round" />
      <polyline points="2 17 12 22 22 17" strokeWidth="2" strokeLinecap="round" strokeLinejoin="round" />
      <polyline points="2 12 12 17 22 12" strokeWidth="2" strokeLinecap="round" strokeLinejoin="round" />
    </svg>
  );
}

function CheckCircleIcon({ className = "w-5 h-5" }) {
  return (
    <svg className={className} fill="none" viewBox="0 0 24 24" stroke="currentColor">
      <path strokeLinecap="round" strokeLinejoin="round" strokeWidth="2" d="M9 12l2 2 4-4m6 2a9 9 0 11-18 0 9 9 0 0118 0z" />
    </svg>
  );
}

function XCircleIcon({ className = "w-5 h-5" }) {
  return (
    <svg className={className} fill="none" viewBox="0 0 24 24" stroke="currentColor">
      <path strokeLinecap="round" strokeLinejoin="round" strokeWidth="2" d="M10 14l2-2m0 0l2-2m-2 2l-2-2m2 2l2 2m7-2a9 9 0 11-18 0 9 9 0 0118 0z" />
    </svg>
  );
}

function FileTextIcon({ className = "w-5 h-5" }) {
  return (
    <svg className={className} fill="none" viewBox="0 0 24 24" stroke="currentColor">
      <path strokeLinecap="round" strokeLinejoin="round" strokeWidth="2" d="M9 12h6m-6 4h6m2 5H7a2 2 0 01-2-2V5a2 2 0 012-2h5.586a1 1 0 01.707.293l5.414 5.414a1 1 0 01.293.707V19a2 2 0 01-2 2z" />
    </svg>
  );
}

function SparklesIcon({ className = "w-5 h-5" }) {
  return (
    <svg className={className} fill="none" viewBox="0 0 24 24" stroke="currentColor">
      <path strokeLinecap="round" strokeLinejoin="round" strokeWidth="2" d="M5 3v4M3 5h4M6 17v4m-2-2h4m5-16l2.286 6.857L21 12l-5.714 2.143L13 21l-2.286-6.857L5 12l5.714-2.143L13 3z" />
    </svg>
  );
}

function ArrowRightIcon({ className = "w-4 h-4" }) {
  return (
    <svg className={className} fill="none" viewBox="0 0 24 24" stroke="currentColor">
      <path strokeLinecap="round" strokeLinejoin="round" strokeWidth="2" d="M14 5l7 7m0 0l-7 7m7-7H3" />
    </svg>
  );
}

function CopyIcon({ className = "w-4 h-4" }) {
  return (
    <svg className={className} fill="none" viewBox="0 0 24 24" stroke="currentColor">
      <rect x="9" y="9" width="13" height="13" rx="2" ry="2" strokeWidth="2" />
      <path d="M5 15H4a2 2 0 01-2-2V4a2 2 0 012-2h9a2 2 0 012 2v1" strokeWidth="2" />
    </svg>
  );
}

function RefreshIcon({ className = "w-4 h-4" }) {
  return (
    <svg className={className} fill="none" viewBox="0 0 24 24" stroke="currentColor">
      <path strokeLinecap="round" strokeLinejoin="round" strokeWidth="2" d="M4 4v5h.582m15.356 2A8.001 8.001 0 004.582 9m0 0H9m11 11v-5h-.581m0 0a8.003 8.003 0 01-15.357-2m15.357 2H15" />
    </svg>
  );
}

function DatabaseIcon({ className = "w-5 h-5" }) {
  return (
    <svg className={className} fill="none" viewBox="0 0 24 24" stroke="currentColor">
      <ellipse cx="12" cy="5" rx="9" ry="3" strokeWidth="2" />
      <path d="M21 12c0 1.66-4 3-9 3s-9-1.34-9-3" strokeWidth="2" />
      <path d="M3 5v14c0 1.66 4 3 9 3s9-1.34 9-3V5" strokeWidth="2" />
    </svg>
  );
}

// ---------------------------------------------------------------------------
// Sentence Card — one evaluated sentence with its BM25 relevance score
// ---------------------------------------------------------------------------
function SentenceCard({ sentence, idx }) {
  const kept = sentence.kept;
  const scorePct = Math.round(Math.max(0, Math.min(1, sentence.bm25Score)) * 100);
  const reason = String(sentence.reason || (kept ? "kept" : "removed")).replace(/_/g, " ").toUpperCase();

  return (
    <div
      className={`rounded-lg border p-3 transition-all ${
        kept ? "bg-emerald-500/5 border-emerald-500/25" : "bg-rose-500/5 border-rose-500/25"
      }`}
    >
      <div className="flex items-start gap-2.5">
        <span
          className={`mt-0.5 w-5 h-5 rounded-md flex items-center justify-center text-[10px] font-mono font-bold shrink-0 ${
            kept ? "bg-emerald-500/15 text-emerald-300" : "bg-rose-500/15 text-rose-300"
          }`}
        >
          {idx + 1}
        </span>
        <div className="flex-1 min-w-0">
          <p className="text-xs md:text-sm text-slate-200 leading-relaxed">{sentence.text}</p>
          <div className="flex flex-wrap items-center gap-2 mt-2">
            <span
              className={`text-[10px] font-mono px-1.5 py-0.5 rounded font-semibold ${
                kept ? "bg-emerald-500/15 text-emerald-300" : "bg-rose-500/15 text-rose-300"
              }`}
            >
              Score {sentence.bm25Score.toFixed(2)}
            </span>
            <span className="flex-1 h-1 bg-slate-800 rounded overflow-hidden min-w-[40px]">
              <span
                className={`block h-full ${kept ? "bg-emerald-400" : "bg-rose-400"}`}
                style={{ width: `${scorePct}%` }}
              ></span>
            </span>
            <span
              className={`text-[10px] font-mono uppercase tracking-wide ${
                kept ? "text-emerald-300" : "text-rose-300"
              }`}
            >
              {reason}
            </span>
          </div>
        </div>
      </div>
    </div>
  );
}

// ---------------------------------------------------------------------------
// Main Application Component
// ---------------------------------------------------------------------------
function App() {
  // State
  const [health, setHealth] = useState(null);
  const [documents, setDocuments] = useState([]);
  const [presets, setPresets] = useState([]);
  const [selectedPreset, setSelectedPreset] = useState("ecommerce");
  
  const [question, setQuestion] = useState("What is the exact return window and refund process for international electronics purchases?");
  const [compareMode, setCompareMode] = useState(true);
  const [evaluateMode, setEvaluateMode] = useState(false);
  const [compressionLevel, setCompressionLevel] = useState("balanced"); // "low" | "balanced" | "aggressive"
  const [loading, setLoading] = useState(false);
  const [seeding, setSeeding] = useState(false);
  
  const [askResult, setAskResult] = useState(null);
  const [error, setError] = useState(null);
  const [activeTab, setActiveTab] = useState("comparison"); // "comparison" | "process" | "chunks" | "stats"
  const [copied, setCopied] = useState(false);
  const [uploadMessage, setUploadMessage] = useState(null);

  // File upload input ref
  const fileInputRef = useRef(null);

  // Initial Data Fetching
  useEffect(() => {
    fetchHealth();
    fetchDocuments();
    fetchPresets();
  }, []);

  const fetchHealth = async () => {
    try {
      const res = await fetch("/api/health");
      if (res.ok) setHealth(await res.json());
    } catch (e) {
      console.warn("Health check error:", e);
    }
  };

  const fetchDocuments = async () => {
    try {
      const res = await fetch("/api/documents");
      if (res.ok) setDocuments(await res.json());
    } catch (e) {
      console.warn("Documents fetch error:", e);
    }
  };

  const fetchPresets = async () => {
    try {
      const res = await fetch("/api/demo/presets");
      if (res.ok) {
        const data = await res.json();
        setPresets(data);
      }
    } catch (e) {
      console.warn("Presets fetch error:", e);
    }
  };

  // Seed Knowledge Base with a Preset
  const handleSeedPreset = async (presetId) => {
    setSeeding(true);
    setError(null);
    try {
      const res = await fetch(`/api/demo/seed/${presetId}`, { method: "POST" });
      if (!res.ok) throw new Error("Failed to seed preset dataset");
      const data = await res.json();
      setUploadMessage(`Indexed ${data.chunkCount} chunks from preset '${data.filename}'`);
      await fetchDocuments();
      
      const preset = presets.find(p => p.id === presetId);
      if (preset && preset.sampleQuestion) {
        setQuestion(preset.sampleQuestion);
      }
    } catch (err) {
      setError(err.message);
    } finally {
      setSeeding(false);
    }
  };

  // Upload Custom File
  const handleFileUpload = async (e) => {
    const file = e.target.files?.[0];
    if (!file) return;
    
    setLoading(true);
    setError(null);
    try {
      const formData = new FormData();
      formData.append("file", file);
      const res = await fetch("/api/documents/upload", {
        method: "POST",
        body: formData,
      });
      if (!res.ok) {
        const errJson = await res.json().catch(() => ({}));
        throw new Error(errJson.error || "Failed to upload document");
      }
      const data = await res.json();
      setUploadMessage(`Uploaded "${data.filename}" · Generated ${data.chunkCount} searchable chunks`);
      await fetchDocuments();
    } catch (err) {
      setError(err.message);
    } finally {
      setLoading(false);
      if (fileInputRef.current) fileInputRef.current.value = "";
    }
  };

  // Clear Database
  const handleClearDocs = async () => {
    try {
      await fetch("/api/documents", { method: "DELETE" });
      setDocuments([]);
      setAskResult(null);
      setUploadMessage("Knowledge base cleared");
    } catch (err) {
      setError("Failed to clear documents");
    }
  };

  // Submit Query to /api/ask
  const handleAsk = async (e) => {
    if (e) e.preventDefault();
    if (!question.trim()) return;

    // If no documents exist yet, auto-seed the selected preset first
    if (documents.length === 0) {
      await handleSeedPreset(selectedPreset);
    }

    setLoading(true);
    setError(null);
    try {
      const res = await fetch("/api/ask", {
        method: "POST",
        headers: { "Content-Type": "application/json" },
        body: JSON.stringify({ question: question.trim(), compare: compareMode, evaluate: evaluateMode, compressionLevel }),
      });
      if (!res.ok) {
        const errJson = await res.json().catch(() => ({}));
        throw new Error(errJson.error || "Server error processing request");
      }
      const data = await res.json();
      setAskResult(data);
    } catch (err) {
      setError(err.message);
    } finally {
      setLoading(false);
    }
  };

  // Copy answer to clipboard
  const handleCopyAnswer = () => {
    if (askResult?.answer) {
      navigator.clipboard.writeText(askResult.answer);
      setCopied(true);
      setTimeout(() => setCopied(false), 2000);
    }
  };

  // Render metrics safely from backend data
  const hasData = askResult != null;
  const originalTokens = hasData ? askResult.originalTokenCount : 0;
  const compressedTokens = hasData ? askResult.compressedTokenCount : 0;
  const tokensSaved = hasData ? askResult.tokensSaved : 0;
  const compressionPct = hasData ? askResult.compressionPercentage : 0;

  // Real latencies from backend
  const latencyWithCompression = hasData ? (askResult.comparison?.latencyWithCompressionMs ?? askResult.latencyMs) : 0;
  const latencyWithoutCompression = hasData ? (askResult.comparison?.latencyWithoutCompressionMs ?? 0) : 0;
  const latencyDiff = hasData ? (askResult.comparison?.latencyDifferenceMs ?? 0) : 0;

  // Sentences breakdown
  const sentenceEvaluations = useMemo(() => {
    return askResult?.sentenceEvaluations || [];
  }, [askResult]);

  const keptSentences = useMemo(() => sentenceEvaluations.filter(s => s.kept), [sentenceEvaluations]);
  const removedSentences = useMemo(() => sentenceEvaluations.filter(s => !s.kept), [sentenceEvaluations]);
  const keptCount = keptSentences.length;
  const removedCount = removedSentences.length;

  return (
    <div className="max-w-7xl mx-auto px-4 py-6 md:px-6 md:py-8 space-y-8">
      {/* --------------------------------------------------------------------- */}
      {/* 1. Header & Navigation Bar */}
      {/* --------------------------------------------------------------------- */}
      <header className="flex flex-col md:flex-row items-start md:items-center justify-between gap-4 pb-6 border-b border-slate-800">
        <div className="flex items-center gap-3">
          <div className="w-11 h-11 rounded-xl bg-gradient-to-tr from-emerald-500 to-teal-400 p-[2px] shadow-lg shadow-emerald-500/20">
            <div className="w-full h-full bg-[#090a0f] rounded-[10px] flex items-center justify-center">
              <FlameIcon className="w-6 h-6 text-emerald-400" />
            </div>
          </div>
          <div>
            <div className="flex items-center gap-2">
              <h1 className="text-2xl font-extrabold tracking-tight text-white flex items-center gap-1.5">
                Token<span className="text-emerald-400">Diet</span>
              </h1>
              <span className="badge-green px-2 py-0.5 rounded text-[11px] font-mono font-semibold uppercase tracking-wider">
                RAG Engine
              </span>
            </div>
            <p className="text-xs text-slate-400">Sentence-Level Token Compression & Latency Optimizer</p>
          </div>
        </div>

        {/* Status badges & Model Config */}
        <div className="flex flex-wrap items-center gap-2 text-xs">
          <div className="flex items-center gap-1.5 px-3 py-1.5 rounded-full bg-slate-900/90 border border-slate-800 text-slate-300">
            <span className="w-2 h-2 rounded-full bg-emerald-400 live-indicator"></span>
            <span>API: <strong className="text-emerald-400">{health?.status || "CONNECTED"}</strong></span>
          </div>

          <div className="px-3 py-1.5 rounded-full bg-slate-900/90 border border-slate-800 text-slate-300 font-mono">
            Model: <span className="text-blue-400">{health?.llmModel || "gpt-4o-mini"}</span>
          </div>

          <div className="px-3 py-1.5 rounded-full bg-slate-900/90 border border-slate-800 text-slate-300 font-mono">
            Tokenizer: <span className="text-purple-400">{health?.tokenizerModel || "gpt-4o (BPE)"}</span>
          </div>
        </div>
      </header>

      {/* --------------------------------------------------------------------- */}
      {/* 2. Knowledge Base & Document Selector Bar */}
      {/* --------------------------------------------------------------------- */}
      <section className="glass-panel p-4 md:p-5">
        <div className="flex flex-col lg:flex-row items-start lg:items-center justify-between gap-4">
          <div className="flex items-center gap-2 text-slate-300">
            <DatabaseIcon className="w-5 h-5 text-emerald-400 flex-shrink-0" />
            <span className="text-sm font-semibold">Knowledge Base:</span>
            <span className="text-xs px-2 py-0.5 rounded bg-slate-800 text-slate-300 font-mono">
              {documents.length} doc{documents.length === 1 ? "" : "s"} indexed
            </span>
          </div>

          {/* 1-Click Preset Knowledge Base Loaders */}
          <div className="flex flex-wrap items-center gap-2">
            <span className="text-xs text-slate-400">Load Preset:</span>
            {presets.map((preset) => (
              <button
                key={preset.id}
                type="button"
                onClick={() => {
                  setSelectedPreset(preset.id);
                  handleSeedPreset(preset.id);
                }}
                disabled={seeding || loading}
                className={`text-xs px-3 py-1.5 rounded-lg font-medium transition-all ${
                  selectedPreset === preset.id
                    ? "bg-emerald-500/20 text-emerald-300 border border-emerald-500/50 shadow-sm"
                    : "bg-slate-800/80 text-slate-300 border border-slate-700/60 hover:bg-slate-700"
                }`}
              >
                {preset.title.split(" ")[0]} ({preset.id})
              </button>
            ))}

            {/* Custom file upload */}
            <input
              type="file"
              ref={fileInputRef}
              onChange={handleFileUpload}
              accept=".txt,.md,.json,.csv"
              className="hidden"
            />
            <button
              type="button"
              onClick={() => fileInputRef.current?.click()}
              disabled={loading || seeding}
              className="text-xs px-3 py-1.5 rounded-lg bg-blue-500/10 text-blue-300 border border-blue-500/30 hover:bg-blue-500/20 transition-all flex items-center gap-1.5"
            >
              <FileTextIcon className="w-3.5 h-3.5" />
              Upload .txt / .md
            </button>

            {documents.length > 0 && (
              <button
                type="button"
                onClick={handleClearDocs}
                className="text-xs px-2.5 py-1.5 rounded-lg text-rose-400 hover:bg-rose-500/10 transition-all"
                title="Clear all stored documents"
              >
                Clear
              </button>
            )}
          </div>
        </div>

        {uploadMessage && (
          <div className="mt-3 pt-3 border-t border-slate-800/80 flex items-center justify-between text-xs text-emerald-400">
            <div className="flex items-center gap-1.5">
              <CheckCircleIcon className="w-4 h-4 text-emerald-400" />
              <span>{uploadMessage}</span>
            </div>
            <button onClick={() => setUploadMessage(null)} className="text-slate-500 hover:text-slate-300">✕</button>
          </div>
        )}
      </section>

      {/* --------------------------------------------------------------------- */}
      {/* 3. PROMINENT HERO STATS BAR (Required by user) */}
      {/* --------------------------------------------------------------------- */}
      <section className="grid grid-cols-2 md:grid-cols-5 gap-3 md:gap-4">
        {/* TOKENS SAVED */}
        <div className="glass-panel glass-panel-glow p-4 md:p-5 flex flex-col justify-between col-span-2 md:col-span-1">
          <div className="flex items-center justify-between text-slate-400 text-xs font-semibold tracking-wider uppercase">
            <span>Tokens Saved</span>
            <FlameIcon className="w-4 h-4 text-emerald-400" />
          </div>
          <div className="my-2">
            <div className="text-3xl md:text-4xl font-extrabold text-emerald-400 font-mono tracking-tight glow-text-green">
              {hasData ? tokensSaved.toLocaleString() : "—"}
            </div>
            <div className="text-[11px] text-slate-400 mt-0.5">
              {hasData ? `${compressionPct}% saved with Token-Diet` : "Run query to compute"}
            </div>
          </div>
          <div className="w-full bg-slate-800/80 h-1.5 rounded-full overflow-hidden">
            <div
              className="bg-gradient-to-r from-emerald-500 to-teal-300 h-full transition-all duration-500"
              style={{ width: `${Math.min(100, Math.max(0, compressionPct))}%` }}
            ></div>
          </div>
        </div>

        {/* COMPRESSION % */}
        <div className="glass-panel p-4 md:p-5 flex flex-col justify-between">
          <div className="flex items-center justify-between text-slate-400 text-xs font-semibold tracking-wider uppercase">
            <span>Compression %</span>
            <ZapIcon className="w-4 h-4 text-teal-400" />
          </div>
          <div className="my-2">
            <div className="text-3xl font-extrabold text-teal-300 font-mono tracking-tight">
              {hasData ? `${compressionPct}%` : "—"}
            </div>
            <div className="text-[11px] text-slate-400 mt-0.5">
              {hasData ? "Context reduction" : "Sentence filtering"}
            </div>
          </div>
          <div className="text-[11px] font-mono text-teal-400/80">
            {hasData ? `Ratio: ${(originalTokens > 0 ? (compressedTokens / originalTokens).toFixed(2) : "1.00")}x` : "Run query to compute"}
          </div>
        </div>

        {/* LATENCY SAVED */}
        <div className="glass-panel p-4 md:p-5 flex flex-col justify-between">
          <div className="flex items-center justify-between text-slate-400 text-xs font-semibold tracking-wider uppercase">
            <span>Latency Saved</span>
            <ClockIcon className="w-4 h-4 text-amber-400" />
          </div>
          <div className="my-2">
            {hasData && askResult.comparison ? (
              <div>
                <div className="text-2xl font-extrabold text-amber-300 font-mono tracking-tight">
                  {latencyWithoutCompression} ms <span className="text-slate-400 text-sm font-normal">→</span> {latencyWithCompression} ms
                </div>
                <div className="text-[11px] text-emerald-400 mt-0.5 font-medium">
                  {latencyDiff <= 0 ? `⚡ ${Math.abs(latencyDiff)} ms faster (${Math.round(Math.abs(latencyDiff) / Math.max(1, latencyWithoutCompression) * 100)}% speedup)` : `+${latencyDiff} ms`}
                </div>
              </div>
            ) : hasData ? (
              <div>
                <div className="text-2xl font-extrabold text-amber-300 font-mono tracking-tight">
                  {askResult.latencyMs} ms
                </div>
                <div className="text-[11px] text-slate-400 mt-0.5">
                  End-to-end pipeline
                </div>
              </div>
            ) : (
              <div>
                <div className="text-2xl font-extrabold text-slate-600 font-mono tracking-tight">
                  —
                </div>
                <div className="text-[11px] text-slate-500 mt-0.5">
                  Enable A/B compare to measure
                </div>
              </div>
            )}
          </div>
          <div className="text-[11px] font-mono text-slate-400">
            {hasData ? `LLM call: ${askResult.llmLatencyMs} ms` : "A/B compare enabled"}
          </div>
        </div>

        {/* ORIGINAL TOKENS */}
        <div className="glass-panel p-4 md:p-5 flex flex-col justify-between">
          <div className="flex items-center justify-between text-slate-400 text-xs font-semibold tracking-wider uppercase">
            <span>Original Tokens</span>
            <LayersIcon className="w-4 h-4 text-blue-400" />
          </div>
          <div className="my-2">
            <div className="text-3xl font-extrabold text-blue-400 font-mono tracking-tight">
              {hasData ? originalTokens.toLocaleString() : "—"}
            </div>
            <div className="text-[11px] text-slate-400 mt-0.5">
              Pre-compression retrieved
            </div>
          </div>
          <div className="text-[11px] font-mono text-blue-400/80">
            {hasData ? `${askResult.retrievedChunks?.length || 0} chunks fetched` : "Top-5 vector search"}
          </div>
        </div>

        {/* COMPRESSED TOKENS */}
        <div className="glass-panel p-4 md:p-5 flex flex-col justify-between">
          <div className="flex items-center justify-between text-slate-400 text-xs font-semibold tracking-wider uppercase">
            <span>Compressed Tokens</span>
            <SparklesIcon className="w-4 h-4 text-purple-400" />
          </div>
          <div className="my-2">
            <div className="text-3xl font-extrabold text-purple-400 font-mono tracking-tight">
              {hasData ? compressedTokens.toLocaleString() : "—"}
            </div>
            <div className="text-[11px] text-slate-400 mt-0.5">
              Sent to LLM context
            </div>
          </div>
          <div className="text-[11px] font-mono text-purple-400/80">
            {hasData ? `${askResult.sentenceEvaluations?.filter(s => s.kept).length || 0} sentences kept` : "Filtered prompt payload"}
          </div>
        </div>
      </section>

      {/* --------------------------------------------------------------------- */}
      {/* 4. SECTION 1: QUESTION INPUT & QUERY CONTROLS */}
      {/* --------------------------------------------------------------------- */}
      <section className="glass-panel p-5 md:p-6 space-y-4">
        <div className="flex flex-col lg:flex-row items-start lg:items-center justify-between gap-3">
          <div className="flex items-center gap-2 text-white font-bold text-lg">
            <span className="flex items-center justify-center w-6 h-6 rounded-full bg-emerald-500/20 text-emerald-400 text-xs font-mono">1</span>
            <h2>Question & RAG Query</h2>
          </div>

          <div className="flex flex-col sm:flex-row items-start sm:items-center gap-3">
            {/* Compression Level Control */}
            <div className="flex items-center gap-2">
              <span className="text-[11px] font-semibold uppercase tracking-wider text-slate-400">Compression</span>
              <div className="flex items-center gap-1 bg-slate-900 p-1 rounded-lg border border-slate-800">
                {[
                  { id: "low", label: "Low", desc: "Keep more context, minimal reduction" },
                  { id: "balanced", label: "Balanced", desc: "Default trade-off between context and tokens" },
                  { id: "aggressive", label: "Aggressive", desc: "Maximum reduction, keeps only high-relevance sentences" },
                ].map((lvl) => (
                  <button
                    key={lvl.id}
                    type="button"
                    title={lvl.desc}
                    onClick={() => setCompressionLevel(lvl.id)}
                    className={`px-2.5 py-1 rounded-md text-xs font-semibold transition-all ${
                      compressionLevel === lvl.id
                        ? "bg-teal-500/20 text-teal-300 shadow-sm"
                        : "text-slate-400 hover:text-slate-200"
                    }`}
                  >
                    {lvl.label}
                  </button>
                ))}
              </div>
            </div>

            {/* Mode toggles */}
            <div className="flex flex-col gap-1.5">
              {/* Compare Mode Switch */}
              <label className="flex items-center gap-2 cursor-pointer select-none text-xs text-slate-300">
                <input
                  type="checkbox"
                  checked={compareMode}
                  onChange={(e) => setCompareMode(e.target.checked)}
                  className="sr-only peer"
                />
                <div className="w-9 h-5 bg-slate-700 peer-focus:outline-none rounded-full peer peer-checked:after:translate-x-full peer-checked:after:border-white after:content-[''] after:absolute after:top-[2px] after:left-[2px] after:bg-white after:rounded-full after:h-4 after:w-4 after:transition-all peer-checked:bg-emerald-500 relative"></div>
                <span className="font-medium">A/B Compare (With vs Without Compression)</span>
              </label>

              {/* Evaluation Mode Switch */}
              <label className="flex items-center gap-2 cursor-pointer select-none text-xs text-slate-300">
                <input
                  type="checkbox"
                  checked={evaluateMode}
                  onChange={(e) => setEvaluateMode(e.target.checked)}
                  className="sr-only peer"
                />
                <div className="w-9 h-5 bg-slate-700 peer-focus:outline-none rounded-full peer peer-checked:after:translate-x-full peer-checked:after:border-white after:content-[''] after:absolute after:top-[2px] after:left-[2px] after:bg-white after:rounded-full after:h-4 after:w-4 after:transition-all peer-checked:bg-purple-500 relative"></div>
                <span className="font-medium text-purple-300">Evaluation Mode (Original vs Compressed)</span>
              </label>
            </div>
          </div>
        </div>

        <form onSubmit={handleAsk} className="space-y-3">
          <div className="relative">
            <textarea
              rows="3"
              value={question}
              onChange={(e) => setQuestion(e.target.value)}
              onKeyDown={(e) => {
                if (e.key === "Enter" && (e.ctrlKey || e.metaKey)) {
                  e.preventDefault();
                  handleAsk();
                }
              }}
              placeholder="Ask a question grounded in the ingested documents..."
              className="w-full bg-[#131622] text-slate-100 placeholder-slate-500 rounded-xl px-4 py-3.5 border border-slate-700/80 focus:outline-none focus:border-emerald-400 focus:ring-1 focus:ring-emerald-400 transition-all font-sans text-sm md:text-base resize-none"
            />
            
            <div className="absolute right-3 bottom-3 flex items-center gap-2">
              <span className="text-[11px] text-slate-500 hidden sm:inline font-mono">Ctrl + Enter</span>
              <button
                type="submit"
                disabled={loading || !question.trim()}
                className={`px-5 py-2 rounded-lg font-semibold text-sm flex items-center gap-2 transition-all shadow-lg ${
                  loading
                    ? "bg-slate-700 text-slate-400 cursor-not-allowed"
                    : "bg-gradient-to-r from-emerald-500 to-teal-500 hover:from-emerald-400 hover:to-teal-400 text-slate-950 shadow-emerald-500/25"
                }`}
              >
                {loading ? (
                  <>
                    <RefreshIcon className="w-4 h-4 animate-spin text-slate-950" />
                    <span>Running Token-Diet...</span>
                  </>
                ) : (
                  <>
                    <ZapIcon className="w-4 h-4 fill-slate-950" />
                    <span>Run Optimization</span>
                  </>
                )}
              </button>
            </div>
          </div>

          {/* Quick preset suggestions */}
          <div className="flex flex-wrap items-center gap-1.5 text-xs text-slate-400 pt-1">
            <span className="font-semibold text-slate-300">Sample Questions:</span>
            {presets.map((preset) => (
              <button
                key={preset.id}
                type="button"
                onClick={() => {
                  setSelectedPreset(preset.id);
                  setQuestion(preset.sampleQuestion);
                }}
                className="px-2.5 py-1 rounded bg-slate-800/80 hover:bg-slate-700 text-slate-300 border border-slate-700/50 transition-all"
              >
                "{preset.sampleQuestion.slice(0, 48)}..."
              </button>
            ))}
          </div>
        </form>

        {error && (
          <div className="p-3.5 rounded-xl bg-rose-500/10 border border-rose-500/30 text-rose-300 text-xs flex items-center gap-2">
            <XCircleIcon className="w-4 h-4 flex-shrink-0 text-rose-400" />
            <span>{error}</span>
          </div>
        )}
      </section>

      {/* --------------------------------------------------------------------- */}
      {/* 5. SECTION 7: FINAL LLM ANSWER */}
      {/* --------------------------------------------------------------------- */}
      {hasData && (
        <section className="glass-panel p-5 md:p-6 space-y-4 border-emerald-500/30 bg-gradient-to-b from-slate-900/90 to-[#121624]">
          <div className="flex items-center justify-between">
            <div className="flex items-center gap-2 text-white font-bold text-lg">
              <span className="flex items-center justify-center w-6 h-6 rounded-full bg-purple-500/20 text-purple-400 text-xs font-mono">7</span>
              <h2 className="flex items-center gap-2">
                <span>Final LLM Answer</span>
                <span className="badge-green text-[11px] font-mono px-2 py-0.5 rounded font-normal">
                  Grounded in {compressedTokens} Compressed Tokens
                </span>
                <span className="badge-teal text-[11px] font-mono px-2 py-0.5 rounded font-normal uppercase">
                  Level: {compressionLevel}
                </span>
              </h2>
            </div>

            <button
              type="button"
              onClick={handleCopyAnswer}
              className="text-xs px-3 py-1.5 rounded-lg bg-slate-800 hover:bg-slate-700 text-slate-300 border border-slate-700 flex items-center gap-1.5 transition-all"
            >
              <CopyIcon className="w-3.5 h-3.5" />
              <span>{copied ? "Copied!" : "Copy Answer"}</span>
            </button>
          </div>

          <div className="bg-[#0b0e17] rounded-xl p-4 md:p-5 border border-slate-800 text-slate-200 text-sm md:text-base leading-relaxed whitespace-pre-wrap font-sans">
            {askResult.answer}
          </div>

          <div className="flex flex-wrap items-center justify-between gap-2 text-xs text-slate-400 pt-1 border-t border-slate-800/80">
            <div className="flex items-center gap-3 font-mono">
              <span>Retrieval: <strong className="text-blue-400">{askResult.retrievalLatencyMs}ms</strong></span>
              <span>•</span>
              <span>Compression: <strong className="text-teal-400">{askResult.compressionLatencyMs}ms</strong></span>
              <span>•</span>
              <span>LLM: <strong className="text-purple-400">{askResult.llmLatencyMs}ms</strong></span>
            </div>

            <div className="text-slate-400">
              Total End-to-End Latency: <strong className="text-white font-mono">{askResult.latencyMs}ms</strong>
            </div>
          </div>
        </section>
      )}

      {/* --------------------------------------------------------------------- */}
      {/* EVALUATION MODE: Original vs Compressed answers + experimental metrics */}
      {/* --------------------------------------------------------------------- */}
      {hasData && askResult.evaluation && (
        <section className="glass-panel p-5 md:p-6 space-y-6 border-purple-500/30 bg-gradient-to-b from-slate-900/90 to-[#120f1d]">
          <div className="flex flex-col sm:flex-row items-start sm:items-center justify-between gap-3">
            <div>
              <h2 className="text-lg font-bold text-white flex items-center gap-2">
                <span className="flex items-center justify-center w-6 h-6 rounded-full bg-purple-500/20 text-purple-300 text-xs font-mono">E</span>
                Evaluation Mode — Original vs Compressed
              </h2>
              <p className="text-xs text-slate-400 mt-1">
                The same question answered from the full retrieved context and from Token-Diet's compressed context.
              </p>
            </div>
            <span className="badge-amber text-[11px] font-mono px-2.5 py-1 rounded uppercase tracking-wide">
              Experimental metrics
            </span>
          </div>

          {/* Side-by-side answers */}
          <div className="grid grid-cols-1 lg:grid-cols-2 gap-6">
            <div className="space-y-2">
              <div className="flex items-center justify-between text-xs text-slate-400 font-semibold uppercase tracking-wider">
                <span className="flex items-center gap-1.5">
                  <span className="w-2 h-2 rounded-full bg-blue-400"></span>
                  Answer from Original Context
                </span>
                <span className="font-mono text-blue-400">{askResult.evaluation.originalTokenCount} tokens</span>
              </div>
              <div className="p-4 rounded-xl bg-[#0b0e17] border border-blue-500/30 text-slate-200 text-sm md:text-base leading-relaxed whitespace-pre-wrap font-sans min-h-[120px]">
                {askResult.evaluation.originalAnswer || <span className="text-slate-500 italic">(empty)</span>}
              </div>
            </div>

            <div className="space-y-2">
              <div className="flex items-center justify-between text-xs text-slate-400 font-semibold uppercase tracking-wider">
                <span className="flex items-center gap-1.5">
                  <span className="w-2 h-2 rounded-full bg-emerald-400"></span>
                  Answer from Compressed Context
                </span>
                <span className="font-mono text-emerald-400">{askResult.evaluation.compressedTokenCount} tokens</span>
              </div>
              <div className="p-4 rounded-xl bg-[#0a1314] border border-emerald-500/30 text-slate-200 text-sm md:text-base leading-relaxed whitespace-pre-wrap font-sans min-h-[120px]">
                {askResult.evaluation.compressedAnswer || <span className="text-slate-500 italic">(empty)</span>}
              </div>
            </div>
          </div>

          {/* Experimental metrics */}
          <div className="grid grid-cols-2 md:grid-cols-4 gap-3">
            <div className="p-4 rounded-xl bg-slate-900/70 border border-slate-800">
              <div className="text-[11px] font-semibold uppercase tracking-wider text-slate-400">Token Reduction</div>
              <div className="text-xl md:text-2xl font-extrabold text-emerald-400 font-mono mt-1">
                {askResult.evaluation.tokensSaved.toLocaleString()}
              </div>
              <div className="text-[11px] text-slate-500 mt-0.5">
                {askResult.evaluation.originalTokenCount.toLocaleString()} → {askResult.evaluation.compressedTokenCount.toLocaleString()} tokens
              </div>
            </div>

            <div className="p-4 rounded-xl bg-slate-900/70 border border-slate-800">
              <div className="text-[11px] font-semibold uppercase tracking-wider text-slate-400">Compression</div>
              <div className="text-xl md:text-2xl font-extrabold text-teal-300 font-mono mt-1">
                {askResult.evaluation.compressionPercentage}%
              </div>
              <div className="text-[11px] text-slate-500 mt-0.5">context removed</div>
            </div>

            <div className="p-4 rounded-xl bg-slate-900/70 border border-slate-800">
              <div className="text-[11px] font-semibold uppercase tracking-wider text-slate-400">Latency</div>
              <div className="text-xl md:text-2xl font-extrabold text-amber-300 font-mono mt-1">
                {askResult.evaluation.latencyWithoutCompressionMs} → {askResult.evaluation.latencyWithCompressionMs} ms
              </div>
              <div className="text-[11px] text-slate-500 mt-0.5">
                {askResult.evaluation.latencyDifferenceMs <= 0
                  ? `${Math.abs(askResult.evaluation.latencyDifferenceMs)} ms faster with Token-Diet`
                  : `+${askResult.evaluation.latencyDifferenceMs} ms overhead`}
              </div>
            </div>

            <div className="p-4 rounded-xl bg-purple-500/10 border border-purple-500/30">
              <div className="text-[11px] font-semibold uppercase tracking-wider text-purple-300">Answer Similarity</div>
              <div className="text-xl md:text-2xl font-extrabold text-purple-300 font-mono mt-1">
                {askResult.evaluation.answerSimilarity}%
              </div>
              <div className="text-[11px] text-slate-400 mt-0.5">
                content-token Jaccard overlap — experimental
              </div>
            </div>
          </div>

          {/* Honest disclaimer */}
          <div className="p-3 rounded-lg bg-amber-500/10 border border-amber-500/25 text-[11px] md:text-xs text-amber-200/90 flex items-start gap-2">
            <span className="text-amber-400 font-bold">⚠</span>
            <span>
              Similarity is an experimental lexical heuristic, not human or LLM-graded evaluation. A lower score does
              not necessarily mean worse quality — the compressed answer may simply phrase the same facts differently.
              These metrics do not claim the two answers are identical.
            </span>
          </div>
        </section>
      )}

      {/* --------------------------------------------------------------------- */}
      {/* 6. INTERACTIVE DASHBOARD TABS (Sections 2, 3, 4, 5, 6) */}
      {/* --------------------------------------------------------------------- */}
      <section className="space-y-4">
        {/* Navigation Tabs */}
        <div className="flex items-center gap-2 border-b border-slate-800 pb-2 overflow-x-auto">
          <button
            type="button"
            onClick={() => setActiveTab("comparison")}
            className={`px-4 py-2 rounded-lg text-sm font-semibold transition-all flex items-center gap-2 whitespace-nowrap ${
              activeTab === "comparison"
                ? "bg-emerald-500/20 text-emerald-300 border border-emerald-500/40"
                : "text-slate-400 hover:text-slate-200 hover:bg-slate-800/50"
            }`}
          >
            <span className="w-5 h-5 rounded-full bg-emerald-500/30 text-emerald-300 text-xs flex items-center justify-center font-mono">4</span>
            Detailed Comparison
          </button>

          <button
            type="button"
            onClick={() => setActiveTab("process")}            className={`px-4 py-2 rounded-lg text-sm font-semibold transition-all flex items-center gap-2 whitespace-nowrap ${
              activeTab === "process"
                ? "bg-emerald-500/20 text-emerald-300 border border-emerald-500/40"
                : "text-slate-400 hover:text-slate-200 hover:bg-slate-800/50"
            }`}
          >
            <span className="w-5 h-5 rounded-full bg-teal-500/30 text-teal-300 text-xs flex items-center justify-center font-mono">3</span>
            Compression Process ({sentenceEvaluations.length} Sentences)
          </button>

          <button
            type="button"
            onClick={() => setActiveTab("chunks")}
            className={`px-4 py-2 rounded-lg text-sm font-semibold transition-all flex items-center gap-2 whitespace-nowrap ${
              activeTab === "chunks"
                ? "bg-emerald-500/20 text-emerald-300 border border-emerald-500/40"
                : "text-slate-400 hover:text-slate-200 hover:bg-slate-800/50"
            }`}
          >
            <span className="w-5 h-5 rounded-full bg-blue-500/30 text-blue-300 text-xs flex items-center justify-center font-mono">2</span>
            Retrieved Context ({askResult?.retrievedChunks?.length || 0} Chunks)
          </button>

          <button
            type="button"
            onClick={() => setActiveTab("stats")}
            className={`px-4 py-2 rounded-lg text-sm font-semibold transition-all flex items-center gap-2 whitespace-nowrap ${
              activeTab === "stats"
                ? "bg-emerald-500/20 text-emerald-300 border border-emerald-500/40"
                : "text-slate-400 hover:text-slate-200 hover:bg-slate-800/50"
            }`}
          >
            <span className="w-5 h-5 rounded-full bg-purple-500/30 text-purple-300 text-xs flex items-center justify-center font-mono">5/6</span>
            Token & Latency Stats
          </button>
        </div>

        {/* TAB 1: SECTION 4 - BEFORE VS AFTER COMPARISON */}
        {activeTab === "comparison" && (
          <div className="glass-panel p-5 md:p-6 space-y-6">
            <div className="flex flex-col sm:flex-row items-start sm:items-center justify-between gap-4">
              <div>
                <h3 className="text-base font-bold text-white flex items-center gap-2">
                  <span>Detailed Context Comparison</span>
                  <span className="badge-green text-xs px-2 py-0.5 rounded font-mono">
                    {hasData ? `${keptCount} Kept / ${removedCount} Removed` : "0 Sentences"}
                  </span>
                </h3>
                <p className="text-xs text-slate-400 mt-1">
                  Every sentence from the retrieved context, with the BM25 relevance score Token-Diet used to decide whether to keep or remove it.
                </p>
              </div>
            </div>

            {/* Explanation banner */}
            {hasData && (
              <div className="p-4 rounded-xl bg-gradient-to-r from-emerald-500/10 via-teal-500/5 to-transparent border border-emerald-500/30 text-xs md:text-sm text-slate-300 flex items-start gap-3">
                <SparklesIcon className="w-4 h-4 text-emerald-400 flex-shrink-0 mt-0.5" />
                <span>
                  <strong className="text-emerald-300">Token-Diet selected high-relevance sentences and removed low-relevance, redundant or excess context before sending it to the LLM.</strong>{" "}
                  {removedCount} of {sentenceEvaluations.length} sentences dropped — {compressionPct}% of tokens removed while keeping what the answer needs. <span className="font-mono uppercase text-teal-300">({compressionLevel} level)</span>
                </span>
              </div>
            )}

            {/* Visual Legend */}
            <div className="flex flex-wrap items-center gap-4 text-xs p-3 rounded-lg bg-slate-900/60 border border-slate-800">
              <div className="flex items-center gap-1.5">
                <span className="w-3 h-3 rounded bg-emerald-500/20 border-b-2 border-emerald-500"></span>
                <span className="text-emerald-400 font-medium">Kept — relevant &amp; unique (above BM25 threshold)</span>
              </div>
              <div className="flex items-center gap-1.5">
                <span className="w-3 h-3 rounded bg-rose-500/20 border-b-2 border-rose-500"></span>
                <span className="text-rose-400 font-medium">Removed — low relevance, redundant, or excess (capped)</span>
              </div>
              <div className="text-slate-500 ml-auto hidden sm:block">
                Higher score = stronger match to the query
              </div>
            </div>

            {!hasData ? (
              <div className="py-12 text-center text-slate-500 text-sm">
                No query run yet. Enter a question and click "Run Optimization" above to see exactly which sentences Token-Diet keeps and removes.
              </div>
            ) : (
              <div className="grid grid-cols-1 lg:grid-cols-3 gap-6">
                {/* ORIGINAL CONTEXT */}
                <div className="space-y-2">
                  <div className="flex items-center justify-between text-xs text-slate-400 font-semibold uppercase tracking-wider">
                    <span>Original Context</span>
                    <span className="font-mono text-blue-400">{originalTokens} tokens</span>
                  </div>
                  <div className="p-3 rounded-xl bg-[#0d1019] border border-slate-800 space-y-2 max-h-[560px] overflow-y-auto">
                    {sentenceEvaluations.length === 0 ? (
                      <div className="text-xs text-slate-500 italic py-4 text-center">No sentences retrieved</div>
                    ) : (
                      sentenceEvaluations.map((s, idx) => (
                        <SentenceCard key={idx} sentence={s} idx={idx} />
                      ))
                    )}
                  </div>
                </div>

                {/* COMPRESSED CONTEXT */}
                <div className="space-y-2">
                  <div className="flex items-center justify-between text-xs text-slate-400 font-semibold uppercase tracking-wider">
                    <span>Compressed Context</span>
                    <span className="font-mono text-emerald-400">{compressedTokens} tokens ({tokensSaved} saved)</span>
                  </div>
                  <div className="p-3 rounded-xl bg-[#0a1314] border border-emerald-500/30 space-y-2 max-h-[560px] overflow-y-auto">
                    {keptSentences.length === 0 ? (
                      <div className="text-xs text-slate-500 italic py-4 text-center">No sentences kept</div>
                    ) : (
                      keptSentences.map((s, idx) => (
                        <SentenceCard key={idx} sentence={s} idx={idx} />
                      ))
                    )}
                  </div>
                </div>

                {/* REMOVED CONTENT */}
                <div className="space-y-2">
                  <div className="flex items-center justify-between text-xs text-slate-400 font-semibold uppercase tracking-wider">
                    <span>Removed Content</span>
                    <span className="font-mono text-rose-400">{removedCount} sentences</span>
                  </div>
                  <div className="p-3 rounded-xl bg-[#141016] border border-rose-500/25 space-y-2 max-h-[560px] overflow-y-auto">
                    {removedSentences.length === 0 ? (
                      <div className="text-xs text-slate-500 italic py-4 text-center">Nothing removed</div>
                    ) : (
                      removedSentences.map((s, idx) => (
                        <SentenceCard key={idx} sentence={s} idx={idx} />
                      ))
                    )}
                  </div>
                </div>
              </div>
            )}
          </div>
        )}

        {/* TAB 2: SECTION 3 - COMPRESSION PROCESS */}
        {activeTab === "process" && (
          <div className="glass-panel p-5 md:p-6 space-y-6">
            <div>
              <h3 className="text-base font-bold text-white flex items-center gap-2">
                <span>Sentence Scoring & Filtering Pipeline</span>
                <span className="badge-blue text-xs px-2 py-0.5 rounded font-mono">
                  {sentenceEvaluations.length} Sentences Evaluated
                </span>
              </h3>
              <p className="text-xs text-slate-400 mt-1">
                Each sentence is independently scored with BM25 against the query terms and checked for token-set Jaccard overlap.
              </p>
            </div>

            {/* Stepper overview */}
            <div className="grid grid-cols-1 sm:grid-cols-4 gap-3 text-xs">
              <div className="p-3 rounded-lg bg-slate-900 border border-slate-800">
                <div className="text-slate-400 font-semibold">1. Sentence Splitting</div>
                <div className="text-lg font-bold text-white mt-1 font-mono">{sentenceEvaluations.length}</div>
                <div className="text-[11px] text-slate-500">Regex boundary rules</div>
              </div>

              <div className="p-3 rounded-lg bg-slate-900 border border-slate-800">
                <div className="text-slate-400 font-semibold">2. BM25 Scorer</div>
                <div className="text-lg font-bold text-teal-400 mt-1 font-mono">&ge; 0.10</div>
                <div className="text-[11px] text-slate-500">Min relevance cutoff</div>
              </div>

              <div className="p-3 rounded-lg bg-slate-900 border border-slate-800">
                <div className="text-slate-400 font-semibold">3. Redundancy Filter</div>
                <div className="text-lg font-bold text-amber-400 mt-1 font-mono">&lt; 0.75</div>
                <div className="text-[11px] text-slate-500">Jaccard token similarity</div>
              </div>

              <div className="p-3 rounded-lg bg-slate-900 border border-slate-800">
                <div className="text-slate-400 font-semibold">4. Kept Sentences</div>
                <div className="text-lg font-bold text-emerald-400 mt-1 font-mono">
                  {sentenceEvaluations.filter(s => s.kept).length}
                </div>
                <div className="text-[11px] text-slate-500">Preserved in sequence</div>
              </div>
            </div>

            {/* Sentence by sentence evaluation table */}
            <div className="overflow-x-auto">
              <table className="w-full text-left text-xs border-collapse">
                <thead>
                  <tr className="border-b border-slate-800 text-slate-400">
                    <th className="py-2.5 px-3 w-12 font-semibold">#</th>
                    <th className="py-2.5 px-3 font-semibold">Sentence Text</th>
                    <th className="py-2.5 px-3 w-28 font-semibold">BM25 Score</th>
                    <th className="py-2.5 px-3 w-32 font-semibold">Decision</th>
                  </tr>
                </thead>
                <tbody className="divide-y divide-slate-800/60 font-sans">
                  {sentenceEvaluations.length === 0 ? (
                    <tr>
                      <td colSpan="4" className="py-8 text-center text-slate-500">
                        No compression evaluation data available yet.
                      </td>
                    </tr>
                  ) : (
                    sentenceEvaluations.map((s, idx) => (
                      <tr key={idx} className={s.kept ? "bg-emerald-500/5" : "bg-rose-500/5 hover:bg-rose-500/10"}>
                        <td className="py-3 px-3 font-mono text-slate-500">{idx + 1}</td>
                        <td className="py-3 px-3 text-slate-200 leading-relaxed">{s.text}</td>
                        <td className="py-3 px-3 font-mono">
                          <span className={s.bm25Score >= 0.1 ? "text-emerald-400 font-semibold" : "text-slate-500"}>
                            {s.bm25Score.toFixed(4)}
                          </span>
                        </td>
                        <td className="py-3 px-3">
                          {s.kept ? (
                            <span className="badge-green text-[11px] font-mono px-2 py-0.5 rounded font-semibold inline-flex items-center gap-1">
                              <CheckCircleIcon className="w-3 h-3" />
                              {s.reason === "fallback" ? "KEPT (FALLBACK)" : "KEPT"}
                            </span>
                          ) : s.reason === "redundant" ? (
                            <span className="badge-amber text-[11px] font-mono px-2 py-0.5 rounded font-semibold inline-flex items-center gap-1">
                              <XCircleIcon className="w-3 h-3" />
                              REDUNDANT
                            </span>
                          ) : s.reason === "capped" ? (
                            <span className="badge-blue text-[11px] font-mono px-2 py-0.5 rounded font-semibold inline-flex items-center gap-1">
                              <XCircleIcon className="w-3 h-3" />
                              CAPPED (EXCESS)
                            </span>
                          ) : (
                            <span className="badge-red text-[11px] font-mono px-2 py-0.5 rounded font-semibold inline-flex items-center gap-1">
                              <XCircleIcon className="w-3 h-3" />
                              LOW RELEVANCE
                            </span>
                          )}
                        </td>
                      </tr>
                    ))
                  )}
                </tbody>
              </table>
            </div>
          </div>
        )}

        {/* TAB 3: SECTION 2 - RETRIEVED CONTEXT */}
        {activeTab === "chunks" && (
          <div className="glass-panel p-5 md:p-6 space-y-6">
            <div>
              <h3 className="text-base font-bold text-white flex items-center gap-2">
                <span>Vector Search Retrieved Chunks</span>
                <span className="badge-blue text-xs px-2 py-0.5 rounded font-mono">
                  Top-5 In-Memory Cosine Similarity
                </span>
              </h3>
              <p className="text-xs text-slate-400 mt-1">
                Raw chunks retrieved from the InMemoryVectorStore before sentence-level Token-Diet compression.
              </p>
            </div>

            {!hasData || !askResult.retrievedChunks || askResult.retrievedChunks.length === 0 ? (
              <div className="py-12 text-center text-slate-500 text-sm">
                No chunks retrieved yet. Submit a query to see the retrieved context chunks.
              </div>
            ) : (
              <div className="space-y-3">
                {askResult.retrievedChunks.map((chunk, idx) => (
                  <div key={chunk.chunkId || idx} className="p-4 rounded-xl bg-slate-900/80 border border-slate-800 space-y-2">
                    <div className="flex items-center justify-between text-xs">
                      <div className="flex items-center gap-2">
                        <span className="px-2 py-0.5 rounded bg-blue-500/20 text-blue-300 font-mono font-semibold">
                          Chunk #{idx + 1}
                        </span>
                        <span className="text-slate-400 font-mono text-[11px]">
                          ID: {chunk.chunkId.slice(0, 8)}...
                        </span>
                      </div>
                      <div className="font-mono text-emerald-400 text-xs">
                        Cosine Score: <strong>{chunk.similarityScore ? chunk.similarityScore.toFixed(4) : "N/A"}</strong>
                      </div>
                    </div>
                    <div className="text-xs md:text-sm text-slate-300 font-sans leading-relaxed whitespace-pre-wrap">
                      {chunk.text}
                    </div>
                  </div>
                ))}
              </div>
            )}
          </div>
        )}

        {/* TAB 4: SECTIONS 5 & 6 - TOKEN & LATENCY STATISTICS */}
        {activeTab === "stats" && (
          <div className="grid grid-cols-1 lg:grid-cols-2 gap-6">
            {/* SECTION 5: TOKEN STATISTICS */}
            <div className="glass-panel p-5 md:p-6 space-y-6">
              <div>
                <h3 className="text-base font-bold text-white flex items-center gap-2">
                  <FlameIcon className="w-5 h-5 text-emerald-400" />
                  <span>Token Statistics</span>
                </h3>
                <p className="text-xs text-slate-400 mt-1">
                  Accurate OpenAI BPE token counts via JTokkit (tiktoken), model: <span className="font-mono text-purple-400">{health?.tokenizerModel || "gpt-4o"}</span>.
                </p>
              </div>

              <div className="space-y-4">
                <div className="space-y-1.5">
                  <div className="flex justify-between text-xs">
                    <span className="text-slate-400">Original Prompt Context:</span>
                    <span className="font-mono text-blue-400 font-bold">{originalTokens.toLocaleString()} tokens</span>
                  </div>
                  <div className="w-full bg-slate-800 h-3 rounded-full overflow-hidden">
                    <div className="bg-blue-500 h-full" style={{ width: "100%" }}></div>
                  </div>
                </div>

                <div className="space-y-1.5">
                  <div className="flex justify-between text-xs">
                    <span className="text-slate-400">Compressed Token-Diet Context:</span>
                    <span className="font-mono text-emerald-400 font-bold">{compressedTokens.toLocaleString()} tokens</span>
                  </div>
                  <div className="w-full bg-slate-800 h-3 rounded-full overflow-hidden">
                    <div
                      className="bg-emerald-400 h-full transition-all duration-500"
                      style={{ width: `${originalTokens > 0 ? (compressedTokens / originalTokens * 100) : 0}%` }}
                    ></div>
                  </div>
                </div>
              </div>

              {/* Cost savings estimation */}
              <div className="p-4 rounded-xl bg-slate-900/90 border border-slate-800 space-y-2">
                <div className="text-xs font-semibold text-slate-300">Estimated Cost Savings (100k queries)</div>
                <div className="grid grid-cols-2 gap-3 pt-1">
                  <div>
                    <div className="text-[11px] text-slate-400">GPT-4o Input ($2.50 / 1M)</div>
                    <div className="text-base font-bold text-emerald-400 font-mono">
                      ${((tokensSaved * 100000 / 1000000) * 2.50).toFixed(2)}
                    </div>
                  </div>
                  <div>
                    <div className="text-[11px] text-slate-400">GPT-4o-mini ($0.15 / 1M)</div>
                    <div className="text-base font-bold text-teal-400 font-mono">
                      ${((tokensSaved * 100000 / 1000000) * 0.15).toFixed(2)}
                    </div>
                  </div>
                </div>
              </div>
            </div>

            {/* SECTION 6: LATENCY STATISTICS */}
            <div className="glass-panel p-5 md:p-6 space-y-6">
              <div>
                <h3 className="text-base font-bold text-white flex items-center gap-2">
                  <ClockIcon className="w-5 h-5 text-amber-400" />
                  <span>Latency Breakdown</span>
                </h3>
                <p className="text-xs text-slate-400 mt-1">
                  Exact execution milliseconds measured with System.nanoTime() on the backend.
                </p>
              </div>

              {hasData ? (
                <div className="space-y-4">
                  <div className="space-y-2">
                    <div className="flex justify-between text-xs">
                      <span className="text-slate-300">Vector Retrieval (Top-5 Chunks):</span>
                      <span className="font-mono text-blue-400 font-bold">{askResult.retrievalLatencyMs} ms</span>
                    </div>
                    <div className="flex justify-between text-xs">
                      <span className="text-slate-300">Token-Diet Compression:</span>
                      <span className="font-mono text-teal-400 font-bold">{askResult.compressionLatencyMs} ms</span>
                    </div>
                    <div className="flex justify-between text-xs">
                      <span className="text-slate-300">LLM Inference:</span>
                      <span className="font-mono text-purple-400 font-bold">{askResult.llmLatencyMs} ms</span>
                    </div>
                    <div className="flex justify-between text-xs pt-2 border-t border-slate-800">
                      <span className="font-semibold text-white">Total Pipeline Latency:</span>
                      <span className="font-mono text-emerald-400 font-bold">{askResult.latencyMs} ms</span>
                    </div>
                  </div>

                  {askResult.comparison && (
                    <div className="p-4 rounded-xl bg-amber-500/10 border border-amber-500/30 text-xs space-y-1.5">
                      <div className="font-semibold text-amber-300">A/B Baseline Comparison:</div>
                      <div className="text-slate-300 flex justify-between font-mono">
                        <span>Without Compression:</span>
                        <span>{askResult.comparison.latencyWithoutCompressionMs} ms</span>
                      </div>
                      <div className="text-slate-300 flex justify-between font-mono">
                        <span>With Token-Diet:</span>
                        <span className="text-emerald-400 font-bold">{askResult.comparison.latencyWithCompressionMs} ms</span>
                      </div>
                      <div className="text-emerald-400 font-semibold pt-1 border-t border-amber-500/20">
                        {latencyDiff <= 0 ? `Reduced latency by ${Math.abs(latencyDiff)} ms` : `Overhead difference: +${latencyDiff} ms`}
                      </div>
                    </div>
                  )}
                </div>
              ) : (
                <div className="py-12 text-center text-slate-500 text-sm">
                  Run a query to measure live latency stats.
                </div>
              )}
            </div>
          </div>
        )}
      </section>

      {/* --------------------------------------------------------------------- */}
      {/* 7. Footer */}
      {/* --------------------------------------------------------------------- */}
      <footer className="pt-6 border-t border-slate-800 flex flex-col sm:flex-row items-center justify-between gap-3 text-xs text-slate-500">
        <div>
          Token-Diet Engine · Built with Java 17, Spring Boot 3.5, JTokkit BPE, and React
        </div>
        <div className="flex items-center gap-4">
          <a
            href="/api/health"
            target="_blank"
            rel="noreferrer"
            className="hover:text-emerald-400 transition-colors"
          >
            /api/health
          </a>
          <a
            href="/progress.html"
            target="_blank"
            rel="noreferrer"
            className="hover:text-emerald-400 transition-colors"
          >
            progress.html
          </a>
        </div>
      </footer>
    </div>
  );
}

// Render root
const rootElement = document.getElementById("root");
if (rootElement) {
  const root = ReactDOM.createRoot(rootElement);
  root.render(<App />);
}
