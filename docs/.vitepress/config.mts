import { defineConfig } from 'vitepress'

// The site is served from https://alex9849.github.io/CocktailPi/
// If you configure a custom domain (e.g. docs.cocktailpi.org), set DOCS_BASE=/ in the workflow.
const base = process.env.DOCS_BASE ?? '/CocktailPi/'

export default defineConfig({
  base,
  lang: 'en-US',
  title: 'CocktailPi',
  description: 'Documentation for CocktailPi – the open source cocktail machine software for the Raspberry Pi.',
  cleanUrls: true,
  lastUpdated: true,
  head: [['link', { rel: 'icon', href: `${base}favicon.ico` }]],

  themeConfig: {
    logo: '/logo.png',

    nav: [
      { text: 'Guide', link: '/guide/introduction' },
      { text: 'Installation', link: '/guide/installation' },
      { text: 'Hardware', link: '/guide/hardware' },
      { text: 'Demo', link: 'https://demo.cocktailpi.org/' },
      { text: 'Website', link: 'https://cocktailpi.org/' }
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
      message: 'Released as open source on GitHub.',
      copyright: '© Alexander Liggesmeyer'
    }
  }
})
