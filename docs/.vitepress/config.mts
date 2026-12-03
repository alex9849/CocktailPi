import { defineConfig } from 'vitepress'

// The site works on any domain: in CI, DOCS_BASE and SITE_URL are taken from the
// GitHub Pages settings (custom domain → "/", github.io → "/CocktailPi/").
// All internal links are written as "/path" and VitePress prefixes them with `base`.
const base = process.env.DOCS_BASE ?? '/'
const siteUrl = process.env.SITE_URL?.replace(/\/$/, '')

export default defineConfig({
  base,
  lang: 'en-US',
  title: 'CocktailPi',
  description: 'CocktailPi – the open source cocktail machine software for the Raspberry Pi.',
  cleanUrls: true,
  lastUpdated: true,
  ignoreDeadLinks: [/\.fzz$/],
  sitemap: siteUrl ? { hostname: `${siteUrl}/` } : undefined,
  head: [
    ['link', { rel: 'icon', href: `${base}favicon.ico` }],
    ['meta', { property: 'og:title', content: 'CocktailPi' }],
    ['meta', { property: 'og:description', content: 'Open source software for your Raspberry Pi cocktail machine.' }],
    // og:image must be an absolute URL, so it is only added when the site URL is known
    ...(siteUrl ? [['meta', { property: 'og:image', content: `${siteUrl}/img/screenshots/full/sv_recipes.png` }] as const] : [])
  ],

  themeConfig: {
    logo: { light: '/logo-light.svg', dark: '/logo-dark.svg' },

    nav: [
      { text: 'Guide', link: '/guide/introduction', activeMatch: '/guide/(introduction|first-steps|users-and-roles|ingredients-and-recipes|bar|making-cocktails|pumps-in-use|event-mode|network|kiosk|events-and-actions|backup-and-updates|cli|troubleshooting)' },
      { text: 'Installation', link: '/guide/installation' },
      { text: 'Hardware', link: '/guide/hardware', activeMatch: '/guide/(hardware|pumps)(?!-)' },
      { text: 'Screenshots', link: '/guide/screenshots' },
      { text: 'Demo', link: 'https://demo.cocktailpi.org/' },
      { text: '♥ Donate', link: 'https://www.paypal.com/donate/?hosted_button_id=FQUPSE8DCXFMC' }
    ],

    sidebar: [
      {
        text: 'Getting started',
        items: [
          { text: 'Introduction', link: '/guide/introduction' },
          { text: 'Screenshots', link: '/guide/screenshots' },
          { text: 'Installation', link: '/guide/installation' },
          { text: 'First steps', link: '/guide/first-steps' }
        ]
      },
      {
        text: 'Using CocktailPi',
        items: [
          { text: 'Users & roles', link: '/guide/users-and-roles' },
          { text: 'Ingredients & recipes', link: '/guide/ingredients-and-recipes' },
          { text: 'The bar', link: '/guide/bar' },
          { text: 'Making cocktails', link: '/guide/making-cocktails' },
          { text: 'Pumps in daily use', link: '/guide/pumps-in-use' },
          { text: 'Event mode', link: '/guide/event-mode' },
          { text: 'Network & hotspot', link: '/guide/network' },
          { text: 'Kiosk & touchscreen', link: '/guide/kiosk' }
        ]
      },
      {
        text: 'Advanced',
        items: [
          { text: 'Events & actions', link: '/guide/events-and-actions' },
          { text: 'Backup, import/export & updates', link: '/guide/backup-and-updates' },
          { text: 'Command line (CLI)', link: '/guide/cli' },
          { text: 'Troubleshooting & FAQ', link: '/guide/troubleshooting' }
        ]
      },
      {
        text: 'Hardware',
        items: [
          { text: 'Building instructions', link: '/guide/hardware' },
          { text: 'Choosing pumps', link: '/guide/pumps' }
        ]
      }
    ],

    socialLinks: [
      { icon: 'github', link: 'https://github.com/alex9849/CocktailPi' },
      { icon: 'discord', link: 'https://discord.gg/kGy7Up4b6S' }
    ],

    editLink: {
      pattern: 'https://github.com/alex9849/CocktailPi/edit/master/docs/:path',
      text: 'Edit this page on GitHub'
    },

    search: { provider: 'local' },

    footer: {
      message:
        'Open source on <a href="https://github.com/alex9849/CocktailPi">GitHub</a> under the ' +
        '<a href="https://github.com/alex9849/CocktailPi/blob/master/LICENSE">Apache License 2.0</a> · ' +
        `<a href="${base}imprint">Impressum / Imprint</a> · <a href="${base}privacy">Datenschutz / Privacy</a>`,
      copyright: '© Alexander Liggesmeyer'
    }
  }
})
