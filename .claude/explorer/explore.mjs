// Headless exploration helper for the exploratory-tester subagent.
//
// Usage:
//   node explore.mjs <url> [--actions <file.json>] [--out <dir>] [--headed]
//
// Without --actions it opens <url> and prints one snapshot.
// With --actions it runs the steps in order on one page and prints a snapshot
// after every "snapshot" step and at the end. Steps (JSON array):
//   {"action":"goto","url":"https://..."}
//   {"action":"click","selector":"text=Log in"}          // any Playwright selector
//   {"action":"fill","selector":"#loginusername","value":"user"}
//   {"action":"press","selector":"#loginpassword","key":"Enter"}
//   {"action":"select","selector":"#country","value":"EG"}
//   {"action":"check","selector":"#terms"}
//   {"action":"hover","selector":".menu"}
//   {"action":"wait","ms":1500}
//   {"action":"waitFor","selector":".success"}           // wait until visible
//   {"action":"back"} / {"action":"reload"}
//   {"action":"snapshot","name":"after-login"}
//
// Output (stdout, JSON): snapshots with url, title, headings, links, buttons,
// form fields, visible dialogs/modals, text excerpt and screenshot path, plus
// every native dialog (alert/confirm/prompt) message, console errors and
// failed network requests seen during the run. A failing step is reported
// and the run continues with the next step.

import { chromium } from 'playwright';
import fs from 'node:fs';
import path from 'node:path';

const args = process.argv.slice(2);
const url = args.find(a => !a.startsWith('--') && !args[args.indexOf(a) - 1]?.startsWith('--'));
const opt = name => { const i = args.indexOf(name); return i >= 0 ? args[i + 1] : undefined; };
if (!url) { console.error('usage: node explore.mjs <url> [--actions file.json] [--out dir] [--headed]'); process.exit(2); }

const outDir = path.resolve(opt('--out') ?? 'runs');
fs.mkdirSync(outDir, { recursive: true });
const steps = opt('--actions') ? JSON.parse(fs.readFileSync(opt('--actions'), 'utf8')) : [];

const result = { startUrl: url, steps: [], snapshots: [], dialogs: [], consoleErrors: [], failedRequests: [] };

const browser = await chromium.launch({ headless: !args.includes('--headed') });
const page = await (await browser.newContext({ viewport: { width: 1366, height: 900 } })).newPage();
page.setDefaultTimeout(10000);

page.on('dialog', async d => { result.dialogs.push({ type: d.type(), message: d.message(), atUrl: page.url() }); await d.accept(); });
page.on('console', m => { if (m.type() === 'error') result.consoleErrors.push(m.text().slice(0, 300)); });
page.on('response', r => { if (r.status() >= 400) result.failedRequests.push(`${r.status()} ${r.request().method()} ${r.url()}`); });
page.on('requestfailed', r => result.failedRequests.push(`FAILED ${r.method()} ${r.url()} ${r.failure()?.errorText ?? ''}`));

async function snapshot(name) {
  await page.waitForLoadState('networkidle', { timeout: 8000 }).catch(() => {});
  const file = path.join(outDir, `${String(result.snapshots.length + 1).padStart(2, '0')}-${name.replace(/[^\w-]+/g, '_')}.png`);
  await page.screenshot({ path: file, fullPage: true }).catch(() => {});
  const data = await page.evaluate(() => {
    const vis = el => { const s = getComputedStyle(el); const r = el.getBoundingClientRect(); return s.display !== 'none' && s.visibility !== 'hidden' && r.width > 0 && r.height > 0; };
    const txt = el => (el.innerText || el.value || el.getAttribute('aria-label') || el.title || '').trim().replace(/\s+/g, ' ').slice(0, 80);
    const sel = el => el.id ? `#${el.id}` : el.name ? `[name="${el.name}"]` : null;
    const labelFor = el => {
      if (el.id) { const l = document.querySelector(`label[for="${el.id}"]`); if (l) return l.innerText.trim(); }
      const p = el.closest('label'); if (p) return p.innerText.trim();
      const prev = el.previousElementSibling; return prev && prev.tagName === 'LABEL' ? prev.innerText.trim() : '';
    };
    const uniq = arr => [...new Map(arr.map(o => [JSON.stringify(o), o])).values()];
    return {
      url: location.href,
      title: document.title,
      headings: uniq([...document.querySelectorAll('h1,h2,h3,h4,h5')].filter(vis).map(h => `${h.tagName}: ${txt(h)}`)).slice(0, 40),
      links: uniq([...document.querySelectorAll('a')].filter(vis).map(a => ({ text: txt(a), href: a.getAttribute('href') }))).slice(0, 80),
      buttons: uniq([...document.querySelectorAll('button,input[type=submit],input[type=button],[role=button]')].filter(vis).map(b => ({ text: txt(b), selector: sel(b), disabled: !!b.disabled }))).slice(0, 60),
      fields: [...document.querySelectorAll('input,textarea,select')].filter(vis).filter(f => !['submit', 'button', 'hidden'].includes(f.type)).map(f => ({
        tag: f.tagName.toLowerCase(), type: f.type, selector: sel(f), label: labelFor(f), placeholder: f.placeholder || '',
        required: f.required, maxLength: f.maxLength > 0 ? f.maxLength : null, minLength: f.minLength > 0 ? f.minLength : null,
        pattern: f.pattern || null, min: f.min || null, max: f.max || null,
        options: f.tagName === 'SELECT' ? [...f.options].map(o => o.text).slice(0, 30) : undefined,
      })).slice(0, 60),
      openModals: [...document.querySelectorAll('.modal.show,[role=dialog],dialog[open]')].filter(vis).map(m => txt(m)),
      textExcerpt: document.body.innerText.replace(/\s+/g, ' ').slice(0, 1500),
    };
  });
  result.snapshots.push({ name, screenshot: file, ...data });
}

await page.goto(url, { waitUntil: 'domcontentloaded', timeout: 30000 });
for (const [i, s] of steps.entries()) {
  const entry = { step: i + 1, ...s, ok: true };
  try {
    switch (s.action) {
      case 'goto': await page.goto(s.url, { waitUntil: 'domcontentloaded' }); break;
      case 'click': await page.locator(s.selector).first().click(); break;
      case 'fill': await page.locator(s.selector).first().fill(String(s.value)); break;
      case 'press': await page.locator(s.selector).first().press(s.key); break;
      case 'select': await page.locator(s.selector).first().selectOption(String(s.value)); break;
      case 'check': await page.locator(s.selector).first().check(); break;
      case 'hover': await page.locator(s.selector).first().hover(); break;
      case 'wait': await page.waitForTimeout(s.ms ?? 1000); break;
      case 'waitFor': await page.locator(s.selector).first().waitFor({ state: 'visible' }); break;
      case 'back': await page.goBack(); break;
      case 'reload': await page.reload(); break;
      case 'snapshot': await snapshot(s.name ?? `step-${i + 1}`); break;
      default: throw new Error(`unknown action ${s.action}`);
    }
  } catch (e) { entry.ok = false; entry.error = e.message.split('\n')[0]; }
  result.steps.push(entry);
}
await snapshot('final');
await browser.close();
console.log(JSON.stringify(result, null, 2));
