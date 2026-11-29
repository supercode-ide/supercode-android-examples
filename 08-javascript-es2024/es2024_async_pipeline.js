// SuperCode IDE — Offline JavaScript ES2024 Async Pipeline & Formatter
// Docs: https://supercode-ide.github.io/javascript-ide.html

const tasks = [
  { id: 1, lang: "python", status: "ok", ms: 24 },
  { id: 2, lang: "cpp20", status: "ok", ms: 18 },
  { id: 3, lang: "python", status: "ok", ms: 31 },
  { id: 4, lang: "sqlite", status: "ok", ms: 7 },
];

async function summarize(items) {
  const grouped = new Map();
  for (const item of items) {
    const entry = grouped.get(item.lang) ?? { count: 0, totalMs: 0 };
    entry.count += 1;
    entry.totalMs += item.ms;
    grouped.set(item.lang, entry);
  }
  return Object.fromEntries(
    Array.from(grouped.entries()).map(([lang, s]) => [
      lang,
      { runs: s.count, avgMs: Number((s.totalMs / s.count).toFixed(1)) },
    ])
  );
}

summarize(tasks).then((report) => {
  console.log("=== SuperCode ES2024 Summary ===");
  console.log(JSON.stringify(report, null, 2));
});
