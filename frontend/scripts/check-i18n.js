// Keeps all translations in src/i18n complete and consistent with en_US (the reference).
// Fails (exit code 1) if a language
//  - misses a key or has a key that en_US does not have,
//  - uses other placeholders ({nr}, {name}, ... - also the named slots of <i18n-t>) than en_US,
//  - has a different number of plural forms ('a | b') than en_US,
//  - has a message that vue-i18n cannot compile (e.g. an unescaped '@', '{' or '|'),
//  - is missing in the backend enum Language or in src/i18n/quasarLang.js (or vice versa).
// Runs as part of "npm run lint" (and "npm test").
import fs from 'node:fs'
import path from 'node:path'
import { fileURLToPath } from 'node:url'
import { baseCompile } from '@intlify/message-compiler'
import messages from '../src/i18n/index.js'

const REFERENCE = 'en_US'

function flatten (obj, prefix = '', out = {}) {
  for (const [key, value] of Object.entries(obj)) {
    const path = prefix ? prefix + '.' + key : key
    if (value !== null && typeof value === 'object' && !Array.isArray(value)) {
      flatten(value, path, out)
    } else {
      out[path] = value
    }
  }
  return out
}

function compileErrors (message) {
  const errors = []
  baseCompile(message, { onError: (e) => errors.push(e.message) })
  return errors
}

// Walks the AST of the compiled message: returns the plural forms with the placeholders of each form
function analyze (message) {
  const ast = baseCompile(message, { onError: () => {}, jit: true, mangle: false }).ast
  const cases = ast.body.cases || [ast.body]
  return cases.map(c => {
    const names = new Set()
    const walk = (node) => {
      if (!node || typeof node !== 'object') return
      if (node.type === 4 /* Named */) names.add('{' + node.key + '}')
      if (node.type === 5 /* List */) names.add('{' + node.index + '}')
      if (node.type === 6 /* Linked */) names.add('@:' + (node.key?.value ?? '?'))
      for (const child of Object.values(node)) {
        if (Array.isArray(child)) child.forEach(walk)
        else if (child && typeof child === 'object') walk(child)
      }
    }
    walk(c)
    return [...names].sort()
  })
}

const reference = flatten(messages[REFERENCE])
const problems = []

for (const [lang, langMessages] of Object.entries(messages)) {
  const flat = flatten(langMessages)
  const report = (key, text) => problems.push(`${lang}: ${key}: ${text}`)

  for (const key of Object.keys(reference)) {
    if (!(key in flat)) report(key, 'missing')
  }
  for (const [key, value] of Object.entries(flat)) {
    if (!(key in reference)) {
      report(key, 'not in ' + REFERENCE + ' (remove it)')
      continue
    }
    if (typeof value !== 'string') {
      report(key, 'is not a string')
      continue
    }
    if (value.trim() === '' && reference[key].trim() !== '') {
      report(key, 'is empty')
      continue
    }
    const errors = compileErrors(value)
    if (errors.length) {
      report(key, 'does not compile: ' + errors.join(', ') + ' in "' + value + '"')
      continue
    }
    if (lang === REFERENCE) continue
    const refForms = analyze(reference[key])
    const forms = analyze(value)
    if (refForms.length !== forms.length) {
      report(key, `${forms.length} plural form(s), ${REFERENCE} has ${refForms.length}`)
      continue
    }
    const refNames = [...new Set(refForms.flat())].sort().join(' ')
    const names = [...new Set(forms.flat())].sort().join(' ')
    if (refNames !== names) {
      report(key, `placeholders [${names}] differ from ${REFERENCE} [${refNames}]`)
    }
  }
}

// Every language must also exist in the backend enum (offered in the appearance settings)
// and have a Quasar language pack
const here = path.dirname(fileURLToPath(import.meta.url))
const enumSource = fs.readFileSync(path.join(here, '../../backend/src/main/java/net/alex9849/cocktailpi/model/system/settings/Language.java'), 'utf8')
const backendLanguages = [...enumSource.matchAll(/^\s*(\w+)\("[^"]*",\s*"[^"]*"\)[,;]/gm)].map(m => m[1]).sort()
const quasarSource = fs.readFileSync(path.join(here, '../src/i18n/quasarLang.js'), 'utf8')
const quasarLanguages = [...quasarSource.matchAll(/^\s*(\w+): \(\) => import\(/gm)].map(m => m[1]).sort()
const frontendLanguages = Object.keys(messages).sort()
if (backendLanguages.join() !== frontendLanguages.join()) {
  problems.push(`backend enum Language [${backendLanguages}] differs from src/i18n/index.js [${frontendLanguages}]`)
}
if (quasarLanguages.join() !== frontendLanguages.join()) {
  problems.push(`src/i18n/quasarLang.js [${quasarLanguages}] differs from src/i18n/index.js [${frontendLanguages}]`)
}

if (problems.length) {
  console.error(problems.join('\n'))
  console.error(`\ni18n check failed: ${problems.length} problem(s). Reference language: ${REFERENCE}`)
  process.exit(1)
}
console.log(`i18n check passed: ${Object.keys(messages).join(', ')} match ${REFERENCE} (${Object.keys(reference).length} keys)`)
