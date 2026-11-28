<script setup lang="ts">
import { nextTick, onBeforeUnmount, onMounted, ref } from 'vue'

// Every link to the online demo (nav, hero actions, markdown links) opens this dialog first,
// so visitors see the login credentials. The links stay normal links: without JS, or with
// ctrl/cmd/shift/alt or the middle mouse button, they open the demo directly.
const DEMO_URL = 'https://demo.cocktailpi.org/'
const credentials = [
  { key: 'user', label: 'User', value: 'Admin' },
  { key: 'password', label: 'Password', value: '123456' }
]

const dialog = ref<HTMLDialogElement>()
const openButton = ref<HTMLAnchorElement>()
const copied = ref<string>()
let returnFocus: HTMLElement | null = null
let copiedTimer: ReturnType<typeof setTimeout> | undefined

function open() {
  const el = dialog.value
  if (!el || el.open) return
  returnFocus = document.activeElement as HTMLElement | null
  copied.value = undefined
  el.showModal()
  nextTick(() => openButton.value?.focus())
}

function close() {
  dialog.value?.close()
}

// Fired by close() as well as by Esc (native <dialog> behaviour)
function onClose() {
  returnFocus?.focus?.()
  returnFocus = null
}

// Click on the backdrop: the event target is the <dialog> itself, not its content
function onDialogClick(e: MouseEvent) {
  if (e.target === dialog.value) close()
}

async function copy(key: string, value: string) {
  try {
    await navigator.clipboard.writeText(value)
  } catch {
    // Fallback for non-secure contexts / older browsers
    const ta = document.createElement('textarea')
    ta.value = value
    ta.setAttribute('readonly', '')
    ta.style.position = 'fixed'
    ta.style.opacity = '0'
    dialog.value?.appendChild(ta)
    ta.select()
    document.execCommand('copy')
    ta.remove()
  }
  copied.value = key
  clearTimeout(copiedTimer)
  copiedTimer = setTimeout(() => (copied.value = undefined), 1500)
}

function onDocumentClick(e: MouseEvent) {
  if (e.defaultPrevented || e.button !== 0 || e.ctrlKey || e.metaKey || e.shiftKey || e.altKey) return
  const link = (e.target as Element | null)?.closest?.('a[href]') as HTMLAnchorElement | null
  if (!link || link.closest('.cp-demo-dialog')) return
  if (!link.href.startsWith('https://demo.cocktailpi.org')) return
  e.preventDefault()
  open()
}

onMounted(() => document.addEventListener('click', onDocumentClick, true))
onBeforeUnmount(() => {
  document.removeEventListener('click', onDocumentClick, true)
  clearTimeout(copiedTimer)
})
</script>

<template>
  <dialog
    ref="dialog"
    class="cp-demo-dialog"
    role="dialog"
    aria-modal="true"
    aria-labelledby="cp-demo-dialog-title"
    aria-describedby="cp-demo-dialog-desc"
    @click="onDialogClick"
    @close="onClose"
  >
    <div class="cp-demo-dialog__content">
      <button type="button" class="cp-demo-dialog__close" aria-label="Close" @click="close">
        <svg viewBox="0 0 24 24" width="18" height="18" aria-hidden="true">
          <path d="M6 6l12 12M18 6L6 18" stroke="currentColor" stroke-width="2" stroke-linecap="round" />
        </svg>
      </button>

      <h2 id="cp-demo-dialog-title" class="cp-demo-dialog__title">Try the online demo</h2>
      <p id="cp-demo-dialog-desc" class="cp-demo-dialog__text">
        Log in with the credentials below. The demo is shared with other visitors and is reset from
        time to time, so your changes may be lost.
      </p>

      <dl class="cp-demo-dialog__creds">
        <div v-for="c in credentials" :key="c.key" class="cp-demo-dialog__row">
          <dt>{{ c.label }}</dt>
          <dd>
            <code>{{ c.value }}</code>
            <button
              type="button"
              class="cp-demo-dialog__copy"
              :class="{ copied: copied === c.key }"
              :aria-label="`Copy ${c.label.toLowerCase()}`"
              @click="copy(c.key, c.value)"
            >
              {{ copied === c.key ? 'Copied' : 'Copy' }}
            </button>
          </dd>
        </div>
      </dl>
      <p class="cp-demo-dialog__live" aria-live="polite">
        <span v-if="copied">{{ credentials.find((c) => c.key === copied)?.label }} copied to clipboard</span>
      </p>

      <div class="cp-demo-dialog__actions">
        <button type="button" class="cp-demo-dialog__btn alt" @click="close">Cancel</button>
        <a
          ref="openButton"
          class="cp-demo-dialog__btn brand"
          :href="DEMO_URL"
          target="_blank"
          rel="noopener"
          @click="close"
        >
          Open demo
        </a>
      </div>
    </div>
  </dialog>
</template>
