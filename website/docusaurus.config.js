// @ts-check
import {themes as prismThemes} from 'prism-react-renderer';

/** @type {import('@docusaurus/types').Config} */
const config = {
  title: 'Google Play CLI',
  tagline: 'Transparent CLI for the Google Play Developer API',
  favicon: 'img/logo.svg',

  future: {
    v4: true,
  },

  url: 'https://vacxe.github.io',
  baseUrl: '/google-play-cli/',
  organizationName: 'Vacxe',
  projectName: 'google-play-cli',
  trailingSlash: false,

  onBrokenLinks: 'throw',
  onBrokenAnchors: 'throw',
  markdown: {
    // Plain .md files are CommonMark, so CLI help text with braces or angle brackets renders as-is.
    format: 'detect',
    hooks: {
      onBrokenMarkdownLinks: 'throw',
    },
  },

  i18n: {
    defaultLocale: 'en',
    locales: ['en'],
  },

  presets: [
    [
      'classic',
      /** @type {import('@docusaurus/preset-classic').Options} */
      ({
        docs: {
          routeBasePath: '/',
          sidebarPath: './sidebars.js',
          editUrl: 'https://github.com/Vacxe/google-play-cli/tree/master/website/',
        },
        blog: false,
        theme: {
          customCss: './src/css/custom.css',
        },
      }),
    ],
  ],

  themeConfig:
    /** @type {import('@docusaurus/preset-classic').ThemeConfig} */
    ({
      colorMode: {
        respectPrefersColorScheme: true,
      },
      navbar: {
        title: 'Google Play CLI',
        logo: {
          alt: 'Google Play CLI',
          src: 'img/logo.svg',
        },
        items: [
          {type: 'docSidebar', sidebarId: 'docs', position: 'left', label: 'Docs'},
          {to: '/commands/apk', label: 'Commands', position: 'left', activeBaseRegex: '/commands/'},
          {
            href: 'https://github.com/Vacxe/google-play-cli',
            label: 'GitHub',
            position: 'right',
          },
        ],
      },
      footer: {
        style: 'dark',
        links: [
          {
            title: 'Docs',
            items: [
              {label: 'Introduction', to: '/'},
              {label: 'Edits and publishing', to: '/edits'},
              {label: 'GitHub Action', to: '/github-action'},
              {label: 'AI agent skill', to: '/ai-agents'},
            ],
          },
          {
            title: 'More',
            items: [
              {label: 'GitHub', href: 'https://github.com/Vacxe/google-play-cli'},
              {
                label: 'Google Play Developer API',
                href: 'https://developers.google.com/android-publisher/api-ref',
              },
            ],
          },
        ],
        copyright: `Licensed under the Apache License, Version 2.0. Built with Docusaurus.`,
      },
      prism: {
        theme: prismThemes.github,
        darkTheme: prismThemes.dracula,
        additionalLanguages: ['bash', 'yaml', 'json'],
      },
    }),
};

export default config;
