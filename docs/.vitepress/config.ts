/**
 * Matt Pocock Skills 实战手册站点核心配置（基于 VitePress Zenith 增强架构）
 * @author Ateng
 * @since 2026-12-20
 */

import path from 'node:path'
import { defineConfig, type DefaultTheme } from 'vitepress'
import { withPwa } from '@vite-pwa/vitepress'
import UnoCSS from 'unocss/vite'
import { transformerTwoslash } from '@shikijs/vitepress-twoslash'
import { scanDirectory } from './utils/sidebar'
import { enhanceMarkdownTables } from './utils/markdown-tables'

/**
 * 统一解析站点基础路径（兼容 BASE_PATH 环境变量、CLI --base 参数与 GitHub Actions CI）
 */
function resolveBase(): string {
  if (process.env.BASE_PATH) {
    return process.env.BASE_PATH.endsWith('/') ? process.env.BASE_PATH : `${process.env.BASE_PATH}/`
  }
  const cliBaseIdx = process.argv.findIndex((arg) => arg === '--base' || arg.startsWith('--base='))
  if (cliBaseIdx !== -1) {
    const arg = process.argv[cliBaseIdx]
    const val = arg.includes('=') ? arg.slice('--base='.length) : process.argv[cliBaseIdx + 1]
    if (val) return val.endsWith('/') ? val : `${val}/`
  }
  return process.env.CI ? '/mattpocock-learning/' : '/'
}

const base = resolveBase()
const repoUrl = 'https://github.com/atengk/mattpocock-learning'

/**
 * Zenith 旗舰级特性开关矩阵 (Zenith Feature Switches)
 * 聚焦实战教程阅读体验：保留核心可视化、专注阅读、全文检索与灯箱，静默无关博客/多版本/评论模块
 */
const zenithConfig = {
  // 1. 进阶/特定场景特性
  i18n: false,
  versionSwitcher: false,
  helpful: false,
  zenModeToggle: false,
  contributors: false,
  themePicker: true,
  banner: false,
  pwaStatus: false,

  // 2. 核心阅读与可视化特性
  commandPalette: true,
  blog: false,
  imageLightbox: true,
  readingMetrics: true,
  readingProgressBar: true,
  linkPreview: true,
  keyboardShortcuts: true,
  codeFolding: true,
  zenMode: true,
}

/**
 * 学习主线 7 大实战阶段目录映射（按真实工程流转顺序排列）
 */
const learningStages: Array<{ dir: string; title: string; collapsed?: boolean }> = [
  { dir: '00-quickstart', title: '00 · 开箱上手与全局心智', collapsed: false },
  { dir: '01-align-and-model', title: '01 · 需求对齐与领域建模', collapsed: false },
  { dir: '02-plan-and-slice', title: '02 · 规格拆解与任务规划', collapsed: false },
  { dir: '03-build-and-debug', title: '03 · 编码实现与闭环排障', collapsed: false },
  { dir: '04-review-and-evolve', title: '04 · 评审重构与架构演进', collapsed: false },
  { dir: '05-collab-and-meta', title: '05 · 跨会话协作与元技能', collapsed: false },
  { dir: '06-capstone-lab', title: '06 · 真实项目多技能实战剧本', collapsed: false },
]

/**
 * 基于物理目录与 Frontmatter order 字段按顶栏模块拆分构建独立侧边栏 (SidebarMulti)
 * 访问哪个阶段仅展示该阶段自身目录，保持左侧一屏清爽、避免全站 49 页堆成一堵墙
 */
function buildMultiSidebar(): DefaultTheme.SidebarMulti {
  const docsRoot = path.resolve(process.cwd(), 'docs')
  const sidebar: DefaultTheme.SidebarMulti = {}

  for (const stage of learningStages) {
    const stageDir = path.join(docsRoot, stage.dir)
    const routePrefix = `/${stage.dir}/`
    const items = scanDirectory(stageDir, routePrefix, {
      locale: 'root',
      defaultCollapsed: false,
    }).map((item) => (item.link === routePrefix && item.text === stage.title ? { ...item, text: '本章导览' } : item))

    if (items.length > 0) {
      sidebar[routePrefix] = [
        {
          text: stage.title,
          collapsed: stage.collapsed ?? false,
          items,
        },
      ]
    }
  }

  return sidebar
}

export default withPwa(defineConfig({
  title: 'Matt Pocock Skills 实战手册',
  description: '基于 mattpocock/skills v1.3.2 的图文并茂、多实践少理论中文实战指南与 Java Spring Boot 演练靶场',
  lang: 'zh-CN',
  base,

  pwa: {
    outDir: '.vitepress/dist',
    registerType: 'autoUpdate',
    includeAssets: ['logo.svg', 'favicon.svg', 'apple-touch-icon.png', 'pwa-192x192.png', 'pwa-512x512.png'],
    manifest: {
      id: base,
      name: 'Matt Pocock Skills 实战手册',
      short_name: 'mattpocock-learning',
      description: '基于 mattpocock/skills v1.3.2 的图文并茂、多实践少理论中文实战指南与 Java Spring Boot 演练靶场',
      theme_color: '#1e1b4b',
      background_color: '#090d1a',
      display: 'standalone',
      orientation: 'portrait',
      start_url: base,
      scope: base,
      lang: 'zh-CN',
      categories: ['documentation', 'productivity', 'education'],
      icons: [
        {
          src: `${base}favicon.svg`,
          sizes: 'any',
          type: 'image/svg+xml',
          purpose: 'any',
        },
        {
          src: `${base}pwa-192x192.png`,
          sizes: '192x192',
          type: 'image/png',
          purpose: 'any',
        },
        {
          src: `${base}pwa-512x512.png`,
          sizes: '512x512',
          type: 'image/png',
          purpose: 'any',
        },
        {
          src: `${base}pwa-512x512.png`,
          sizes: '512x512',
          type: 'image/png',
          purpose: 'maskable',
        },
      ],
    },
    workbox: {
      // 预缓存核心静态页面与壳资源（匹配每个文档路由的 SSG HTML，防止 navigateFallback 回退 index.html 触发水合失配）；大体积图文与离线 Demo 走运行期缓存
      globPatterns: ['**/*.{html,css,js,ico,woff2}'],
      globIgnores: ['demos/**', 'images/**', 'diagrams/**', 'screenshots/**'],
      navigateFallbackDenylist: [/^\/.*\/demos\//, /^\/demos\//],
      runtimeCaching: [
        {
          urlPattern: ({ url }) => /\/demos\/.+\.html$/.test(url.pathname),
          handler: 'NetworkFirst',
          options: {
            cacheName: 'demos-cache',
            expiration: {
              maxEntries: 20,
              maxAgeSeconds: 30 * 24 * 60 * 60,
            },
            cacheableResponse: {
              statuses: [0, 200],
            },
          },
        },
        {
          urlPattern: ({ request }) =>
            request.destination === 'style' ||
            request.destination === 'script' ||
            request.destination === 'worker',
          handler: 'StaleWhileRevalidate',
          options: {
            cacheName: 'static-resources',
            expiration: {
              maxEntries: 120,
              maxAgeSeconds: 30 * 24 * 60 * 60,
            },
            cacheableResponse: {
              statuses: [0, 200],
            },
          },
        },
        {
          urlPattern: ({ request }) => request.destination === 'image',
          handler: 'CacheFirst',
          options: {
            cacheName: 'images-cache',
            expiration: {
              maxEntries: 120,
              maxAgeSeconds: 60 * 24 * 60 * 60,
            },
            cacheableResponse: {
              statuses: [0, 200],
            },
          },
        },
      ],
    },
    experimental: {
      includeAllowlist: true,
    },
  },

  markdown: {
    math: true,
    lineNumbers: true,
    codeTransformers: [
      transformerTwoslash(),
    ],
    config(md) {
      enhanceMarkdownTables(md)
      const defaultFence = md.renderer.rules.fence!
      md.renderer.rules.fence = (tokens, idx, options, env, self) => {
        const token = tokens[idx]
        const lang = token.info.trim().split(/\s+/)[0]
        if (lang === 'mermaid') {
          const key = `mermaid-${idx}`
          const code = encodeURIComponent(token.content)
          return `<Mermaid id="${key}" code="${code}" />\n`
        }
        if (lang === 'markmap') {
          const key = `markmap-${idx}`
          const code = encodeURIComponent(token.content)
          return `<Markmap id="${key}" code="${code}" />\n`
        }
        const rendered = defaultFence(tokens, idx, options, env, self)

        // 对纯文本/Markdown 长文本块默认启用软换行（自动跳过含 ASCII 框线/目录树的块，防折行破坏结构）
        const autoWrapLangs = new Set(['text', 'plaintext', 'txt', 'markdown', 'md', 'log'])
        const hasAsciiTree = /[├└│─┌┐┘═╔╚╗╝]/.test(token.content)
        const forceNoWrap = /\bnowrap\b/i.test(token.info)
        const forceWrap = /\bwrap\b/i.test(token.info)
        const shouldAutoWrap = forceWrap || (autoWrapLangs.has(lang) && !hasAsciiTree && !forceNoWrap)

        let output = rendered
        if (shouldAutoWrap) {
          output = output.replace(
            /(<div\s+class="language-[^"]*)/,
            '$1 vp-code-wrap'
          )
        }

        // 修复 VitePress 内置 lineNumberPlugin 结合 Twoslash 时行号截断缺陷
        const wrapperIdx = output.indexOf('<div class="line-numbers-wrapper"')
        if (wrapperIdx !== -1) {
          const matchStartLineNumber = token.info.match(/=(\d+)/)
          const startLineNumber = matchStartLineNumber ? parseInt(matchStartLineNumber[1], 10) : 1
          const codeBeforeWrapper = output.slice(0, wrapperIdx)
          const cleanCode = codeBeforeWrapper
            .replace(/<template\s+(?:v-slot:popper|#popper)[\s\S]*?<\/template>/g, '')
            .replace(/<span\s+class="[^"]*twoslash-floating[^"]*"[\s\S]*?<\/span>\s*<\/span>\s*<\/span>/g, '')
          const lineMatches = cleanCode.match(/class="line(?:\s+[^"]*)?"/g)
          const rawLines = token.content.replace(/\r\n/g, '\n').replace(/\n$/, '').split('\n').length
          const lineCount = lineMatches ? lineMatches.length : rawLines

          const lineNumbersCode = Array.from(
            { length: lineCount },
            (_, i) => `<span class="line-number">${i + startLineNumber}</span><br>`
          ).join('')

          return output.replace(
            /<div class="line-numbers-wrapper"[^>]*>[\s\S]*?<\/div>/,
            `<div class="line-numbers-wrapper" aria-hidden="true">${lineNumbersCode}</div>`
          )
        }

        return output
      }
    },
  },

  sitemap: {
    hostname: 'https://atengk.github.io',
  },

  head: [
    ['meta', { name: 'theme-color', content: '#1e1b4b' }],
    ['link', { rel: 'icon', type: 'image/svg+xml', href: `${base}favicon.svg` }],
    ['link', { rel: 'apple-touch-icon', sizes: '180x180', href: `${base}apple-touch-icon.png` }],
    ['meta', { name: 'mobile-web-app-capable', content: 'yes' }],
    ['meta', { name: 'apple-mobile-web-app-capable', content: 'yes' }],
    ['meta', { name: 'apple-mobile-web-app-status-bar-style', content: 'black-translucent' }],
    ['meta', { name: 'apple-mobile-web-app-title', content: 'MattPocock Skills' }],
    ['meta', { name: 'keywords', content: 'Matt Pocock, Agent Skills, AI 编程工程化, TDD, Spring Boot, Claude Code, Antigravity, Grill Me' }],
    ['meta', { property: 'og:type', content: 'website' }],
    ['meta', { property: 'og:locale', content: 'zh_CN' }],
    ['meta', { property: 'og:title', content: 'Matt Pocock Skills 实战手册' }],
    ['meta', { property: 'og:site_name', content: 'mattpocock-learning' }],
    ['meta', { property: 'og:description', content: '基于 mattpocock/skills v1.3.2 的图文并茂、多实践少理论中文实战指南与 Java Spring Boot 演练靶场' }],
    ['meta', { name: 'twitter:card', content: 'summary_large_image' }],
    ['script', {}, `(function(){try{var p=localStorage.getItem('zenith-theme-palette');if(p&&p!=='indigo'){document.documentElement.dataset.themePalette=p;}}catch(e){}})();`],
  ],

  themeConfig: {
    siteTitle: 'Matt Pocock Skills 实战',
    logo: '/favicon.svg',

    zenith: zenithConfig,

    socialLinks: [
      { icon: 'github', link: repoUrl },
    ],

    giscus: {
      enabled: false,
      repo: 'atengk/mattpocock-learning',
      repoId: '',
      category: 'General',
      categoryId: '',
      mapping: 'pathname',
      strict: '0',
      reactionsEnabled: '1',
      emitMetadata: '0',
      inputPosition: 'top',
      lang: 'zh-CN',
      loading: 'lazy',
    },

    search: {
      provider: 'local',
      options: {
        locales: {
          root: {
            translations: {
              button: {
                buttonText: '搜索技能 / 实战',
                buttonAriaLabel: '搜索文档',
              },
              modal: {
                displayDetails: '显示详细列表',
                resetButtonTitle: '重置搜索',
                backButtonTitle: '关闭搜索',
                noResultsText: '无法找到相关结果',
                footer: {
                  selectText: '选择',
                  selectKeyAriaLabel: '回车键',
                  navigateText: '切换',
                  navigateUpKeyAriaLabel: '向上箭头',
                  navigateDownKeyAriaLabel: '向下箭头',
                  closeText: '关闭',
                  closeKeyAriaLabel: '退出键',
                },
              },
            },
          },
        },
        miniSearch: {
          options: {
            tokenize(text) {
              if (typeof text !== 'string') return []
              if (/[\u4e00-\u9fa5]/.test(text) && typeof Intl !== 'undefined' && Intl.Segmenter) {
                const segmenter = new Intl.Segmenter('zh-CN', { granularity: 'word' })
                const tokens: string[] = []
                for (const { segment } of segmenter.segment(text)) {
                  const s = segment.trim()
                  if (s) tokens.push(s.toLowerCase())
                }
                return tokens
              }
              return text.toLowerCase().split(/[\s,./\\;:'"[\]{}|`~!@#$%^&*()_+\-=?<>]+/).filter(Boolean)
            },
          },
          searchOptions: {
            fuzzy: 0.2,
            prefix: true,
            boost: { title: 4, text: 2, titles: 1 },
          },
        },
      },
    },

    footer: {
      message: '基于 Apache-2.0 协议开源 · 对齐上游 mattpocock/skills v1.3.2',
      copyright: 'Copyright © 2026-present Ateng · mattpocock-learning',
    },
  },

  locales: {
    root: {
      label: '简体中文',
      lang: 'zh-CN',
      title: 'Matt Pocock Skills 实战手册',
      description: '基于 mattpocock/skills v1.3.2 的图文并茂、多实践少理论中文实战指南与 Java Spring Boot 演练靶场',
      themeConfig: {
        nav: [
          { text: '首页', link: '/' },
          { text: '开箱上手', link: '/00-quickstart/', activeMatch: '^/00-quickstart/' },
          {
            text: '实战主线 (27 技能)',
            activeMatch: '^/0[1-5]-',
            items: [
              { text: '01 · 需求对齐与领域建模', link: '/01-align-and-model/', activeMatch: '^/01-align-and-model/' },
              { text: '02 · 规格拆解与任务规划', link: '/02-plan-and-slice/', activeMatch: '^/02-plan-and-slice/' },
              { text: '03 · 编码实现与闭环排障', link: '/03-build-and-debug/', activeMatch: '^/03-build-and-debug/' },
              { text: '04 · 评审重构与架构演进', link: '/04-review-and-evolve/', activeMatch: '^/04-review-and-evolve/' },
              { text: '05 · 跨会话协作与元技能', link: '/05-collab-and-meta/', activeMatch: '^/05-collab-and-meta/' },
            ],
          },
          { text: '组合剧本与演练', link: '/06-capstone-lab/', activeMatch: '^/06-capstone-lab/' },
          { text: '原版仓库', link: 'https://github.com/mattpocock/skills' },
        ],
        sidebar: buildMultiSidebar(),
        editLink: {
          pattern: `${repoUrl}/edit/main/docs/:path`,
          text: '在 GitHub 上编辑此页',
        },
        docFooter: {
          prev: '上一篇',
          next: '下一篇',
        },
        outline: {
          level: [2, 3],
          label: '本页大纲',
        },
        lastUpdated: {
          text: '最后更新于',
          formatOptions: {
            dateStyle: 'short',
            timeStyle: 'medium',
          },
        },
        returnToTopLabel: '返回顶部',
        sidebarMenuLabel: '目录菜单',
        darkModeSwitchLabel: '深浅主题',
        lightModeSwitchTitle: '切换为浅色模式',
        darkModeSwitchTitle: '切换为深色模式',
        skipToContentLabel: '跳转至正文',
        langMenuLabel: '切换语言',
        notFound: {
          title: '页面不存在',
          quote: '抱歉，你访问的实战页面暂未上线或路径已调整。',
          linkLabel: '返回首页',
          linkText: '返回首页',
        },
      },
    },
  },

  vite: {
    plugins: [
      UnoCSS(),
    ],
  },
}))
