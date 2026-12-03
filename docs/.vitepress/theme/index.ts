import DefaultTheme from 'vitepress/theme'
import type { Theme } from 'vitepress'
import { useRoute, withBase } from 'vitepress'
import { h, nextTick, onMounted, watch } from 'vue'
import mediumZoom, { type Zoom } from 'medium-zoom'
import Gallery from './Gallery.vue'
import DemoDialog from './DemoDialog.vue'
import LegalLinks from './LegalLinks.vue'
import './custom.css'

export default {
  extends: DefaultTheme,

  // Imprint / privacy links below every doc page (the default footer is hidden on pages with a sidebar).
  // DemoDialog shows the demo credentials when any link to the online demo is clicked.
  Layout: () =>
    h(DefaultTheme.Layout, null, {
      'doc-after': () => h(LegalLinks),
      'layout-bottom': () => h(DemoDialog)
    }),

  enhanceApp({ app }) {
    app.component('Gallery', Gallery)
  },

  setup() {
    const route = useRoute()
    let zoom: Zoom | undefined

    // Click on any content image to see it in full size.
    // Images can provide a high resolution version via `data-zoom-src`.
    const initZoom = () => {
      zoom?.detach()
      // data-zoom-src="/img/..." in markdown is not rewritten by VitePress – add the base path here
      document.querySelectorAll<HTMLImageElement>('.vp-doc img[data-zoom-src^="/"]').forEach((img) => {
        const src = img.dataset.zoomSrc!
        if (!src.startsWith(withBase('/'))) img.dataset.zoomSrc = withBase(src)
      })
      // screenshots in the guide pages zoom into their high resolution version in /img/screenshots/full
      document.querySelectorAll<HTMLImageElement>('.vp-doc p > img[src*="/img/screenshots/"]').forEach((img) => {
        if (!img.dataset.zoomSrc) img.dataset.zoomSrc = img.src.replace('/img/screenshots/', '/img/screenshots/full/')
      })
      zoom = mediumZoom('.vp-doc img:not(.no-zoom)', { background: 'var(--vp-c-bg)', margin: 24 })
    }

    onMounted(initZoom)
    watch(() => route.path, () => nextTick(initZoom))
  }
} satisfies Theme
