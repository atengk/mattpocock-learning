/**
 * Markdown 代码块构建期增强插件（基于 markdown-it core rule 与 fence 规则）
 * 为全站围栏代码块包裹统一卡片外壳与固定顶栏（文件标题、语言标识、行数徽标与常驻操作按钮），
 * 收拢智能软换行检测、vp-code-group 内嵌识别与 Twoslash 行号截断修复逻辑。
 *
 * @author Ateng
 * @date 2026-12-21
 */

import type MarkdownIt from 'markdown-it'

type Token = MarkdownIt.Token

const AUTO_WRAP_LANGS = new Set(['text', 'plaintext', 'txt', 'markdown', 'md', 'log'])
const ASCII_DIAGRAM_RE = /[├└│─┌┐┘═╔╚╗╝]/

// 内联 SVG 图标常量（零图标字体闪烁，SSR 直出）
const ICON_EXPAND =
  '<svg xmlns="http://www.w3.org/2000/svg" width="14" height="14" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round" aria-hidden="true">' +
  '<path d="m7 15 5 5 5-5"/><path d="m7 9 5-5 5 5"/>' +
  '</svg>'

const ICON_FULLSCREEN =
  '<svg xmlns="http://www.w3.org/2000/svg" width="14" height="14" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round" aria-hidden="true">' +
  '<polyline points="15 3 21 3 21 9"/><polyline points="9 21 3 21 3 15"/>' +
  '<line x1="21" x2="14" y1="3" y2="10"/><line x1="3" x2="10" y1="21" y2="14"/>' +
  '</svg>'

const ICON_WRAP =
  '<svg xmlns="http://www.w3.org/2000/svg" width="14" height="14" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round" aria-hidden="true">' +
  '<path d="M3 6h18"/><path d="M3 12h15a3 3 0 1 1 0 6h-4"/>' +
  '<polyline points="16 16 14 18 16 20"/><path d="M3 18h7"/>' +
  '</svg>'

const ICON_COPY =
  '<svg class="vp-code-icon-copy" xmlns="http://www.w3.org/2000/svg" width="14" height="14" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round" aria-hidden="true">' +
  '<rect width="14" height="14" x="8" y="8" rx="2" ry="2"/>' +
  '<path d="M4 16c-1.1 0-2-.9-2-2V4c0-1.1.9-2 2-2h10c1.1 0 2 .9 2 2"/>' +
  '</svg>'

const ICON_CHECK =
  '<svg class="vp-code-icon-check" xmlns="http://www.w3.org/2000/svg" width="14" height="14" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2.2" stroke-linecap="round" stroke-linejoin="round" aria-hidden="true">' +
  '<path d="M20 6 9 17l-5-5"/>' +
  '</svg>'

/**
 * 常见语言简写的人类可读显示名映射
 */
const LANG_DISPLAY_MAP: Record<string, string> = {
  ts: 'TypeScript',
  typescript: 'TypeScript',
  tsx: 'TSX',
  js: 'JavaScript',
  javascript: 'JavaScript',
  jsx: 'JSX',
  mjs: 'ESM',
  cjs: 'CJS',
  vue: 'Vue',
  html: 'HTML',
  css: 'CSS',
  scss: 'SCSS',
  sass: 'Sass',
  less: 'Less',
  json: 'JSON',
  json5: 'JSON5',
  jsonc: 'JSONC',
  yaml: 'YAML',
  yml: 'YAML',
  toml: 'TOML',
  xml: 'XML',
  md: 'Markdown',
  markdown: 'Markdown',
  sh: 'Shell',
  bash: 'Bash',
  zsh: 'Zsh',
  shell: 'Shell',
  shellscript: 'Shell',
  powershell: 'PowerShell',
  ps1: 'PowerShell',
  bat: 'Batch',
  cmd: 'CMD',
  py: 'Python',
  python: 'Python',
  go: 'Go',
  rs: 'Rust',
  rust: 'Rust',
  java: 'Java',
  kt: 'Kotlin',
  kotlin: 'Kotlin',
  c: 'C',
  cpp: 'C++',
  cs: 'C#',
  sql: 'SQL',
  dockerfile: 'Dockerfile',
  docker: 'Docker',
  nginx: 'Nginx',
  diff: 'Diff',
  text: 'Text',
  plaintext: 'Text',
  txt: 'Text',
  log: 'Log',
}

/**
 * 转义 HTML 属性文本
 */
function escapeHtmlAttr(value: string): string {
  return value
    .replace(/&/g, '&amp;')
    .replace(/"/g, '&quot;')
    .replace(/</g, '&lt;')
    .replace(/>/g, '&gt;')
}

/**
 * 转义 HTML 正文文本
 */
function escapeHtml(value: string): string {
  return value
    .replace(/&/g, '&amp;')
    .replace(/</g, '&lt;')
    .replace(/>/g, '&gt;')
}

/**
 * 从围栏信息字符串中解析语言名、文件标题、高亮标记等元数据
 * 兼容 `[filename]` 与 `title="filename"` / `title='filename'` 两种标准写法
 */
function parseFenceMeta(rawInfo: string): {
  lang: string
  langLabel: string
  title: string
  isActive: boolean
  isTwoslash: boolean
} {
  const trimmed = rawInfo.trim()
  const langMatch = trimmed.match(/^([^\s{[]+)/)
  const lang = (langMatch ? langMatch[1] : '').toLowerCase()
  const langLabel = lang ? (LANG_DISPLAY_MAP[lang] || lang.toUpperCase()) : 'CODE'

  // 优先解析显式 title="..." / title='...'，其次解析 VitePress 常用的 [filename]
  let title = ''
  const titleAttrMatch = trimmed.match(/\btitle\s*=\s*(?:"([^"]*)"|'([^']*)'|([^\s}\]]+))/i)
  if (titleAttrMatch) {
    title = (titleAttrMatch[1] ?? titleAttrMatch[2] ?? titleAttrMatch[3] ?? '').trim()
  } else {
    const bracketMatch = trimmed.match(/\[([^\]]+)\]/)
    if (bracketMatch) {
      title = bracketMatch[1].trim()
    }
  }

  // VitePress code-group 会给默认激活项的 token.info 末尾追加 " active"
  const isActive = /(?:^|\s)active(?:\s|$)/.test(trimmed)
  const isTwoslash = /(?:^|\s)twoslash(?:\s|$)/i.test(trimmed)

  return { lang, langLabel, title, isActive, isTwoslash }
}

/**
 * 修复 VitePress 内置 lineNumberPlugin 在结合 Twoslash 时因误用 indexOf("</code>")
 * 导致行号在第一个悬浮弹窗处提前截断的缺陷，并返回准确的主干代码行数
 */
function fixLineNumbersAndCount(
  output: string,
  token: Token
): { html: string; lineCount: number } {
  const rawLines = token.content.replace(/\r\n/g, '\n').replace(/\n$/, '').split('\n').length
  const wrapperIdx = output.indexOf('<div class="line-numbers-wrapper"')

  if (wrapperIdx === -1) {
    return { html: output, lineCount: rawLines }
  }

  const matchStartLineNumber = token.info.match(/=(\d+)/)
  const startLineNumber = matchStartLineNumber ? parseInt(matchStartLineNumber[1], 10) : 1
  const codeBeforeWrapper = output.slice(0, wrapperIdx)

  // 排除 Twoslash 悬浮提示框 (<template v-slot:popper>...</template>) 内部包含的独立高亮代码行，仅统计主干代码行数
  const cleanCode = codeBeforeWrapper
    .replace(/<template\s+(?:v-slot:popper|#popper)[\s\S]*?<\/template>/g, '')
    .replace(/<span\s+class="[^"]*twoslash-floating[^"]*"[\s\S]*?<\/span>\s*<\/span>\s*<\/span>/g, '')

  const lineMatches = cleanCode.match(/class="line(?:\s+[^"]*)?"/g)
  const lineCount = lineMatches ? lineMatches.length : rawLines

  const lineNumbersCode = Array.from(
    { length: lineCount },
    (_, i) => `<span class="line-number">${i + startLineNumber}</span><br>`
  ).join('')

  const html = output.replace(
    /<div class="line-numbers-wrapper"[^>]*>[\s\S]*?<\/div>/,
    `<div class="line-numbers-wrapper" aria-hidden="true">${lineNumbersCode}</div>`
  )

  return { html, lineCount }
}

/**
 * 向 markdown-it 实例注册代码块构建期增强规则
 */
export function enhanceMarkdownCodeBlocks(md: MarkdownIt): void {
  // 1. 追踪 vp-code-group 容器深度，标记嵌套在代码组内的 fence（避免双层标题与双层边框）
  md.core.ruler.push('vp_code_group_meta', (state) => {
    let groupDepth = 0
    for (const token of state.tokens as Token[]) {
      if (token.type === 'container_code-group_open') {
        groupDepth++
      } else if (token.type === 'container_code-group_close') {
        groupDepth = Math.max(0, groupDepth - 1)
      } else if (token.type === 'fence' && groupDepth > 0) {
        token.meta = token.meta || {}
        token.meta.inCodeGroup = true
      }
    }
  })

  // 2. 包装 fence 渲染输出
  const defaultFence = md.renderer.rules.fence!
  md.renderer.rules.fence = (tokens, idx, options, env, self) => {
    const token = tokens[idx]
    const rawInfo = token.info || ''
    const firstWord = rawInfo.trim().split(/\s+/)[0]

    // Mermaid / Markmap 专有图代码块保持原有自定义组件渲染链路
    if (firstWord === 'mermaid') {
      const key = `mermaid-${idx}`
      const code = encodeURIComponent(token.content)
      return `<Mermaid id="${key}" code="${code}" />\n`
    }
    if (firstWord === 'markmap') {
      const key = `markmap-${idx}`
      const code = encodeURIComponent(token.content)
      return `<Markmap id="${key}" code="${code}" />\n`
    }

    const { lang, langLabel, title, isActive, isTwoslash } = parseFenceMeta(rawInfo)
    const inCodeGroup = Boolean(token.meta?.inCodeGroup)

    // 先由 VitePress 内置渲染器生成高亮 HTML
    let output = defaultFence(tokens, idx, options, env, self)

    // 智能默认软换行判定：纯文本/Markdown/日志默认换行，跳过 ASCII 目录树与框线图，支持 wrap/nowrap 显式覆盖
    const hasAsciiTree = ASCII_DIAGRAM_RE.test(token.content)
    const forceNoWrap = /\bnowrap\b/i.test(rawInfo)
    const forceWrap = /\bwrap\b/i.test(rawInfo)
    const shouldAutoWrap = forceWrap || (AUTO_WRAP_LANGS.has(lang) && !hasAsciiTree && !forceNoWrap)

    if (shouldAutoWrap) {
      output = output.replace(
        /(<div\s+class="language-[^"]*)/,
        '$1 vp-code-wrap'
      )
    }

    // 修复 Twoslash 行号并得到准确行数
    const { html: fixedHtml, lineCount } = fixLineNumbersAndCount(output, token)

    // 若未产出 VitePress 标准代码块包裹层，直接安全回退
    if (!/<div\s+class="language-/.test(fixedHtml)) {
      return fixedHtml
    }

    // 构建期同步标记 card 激活态，保障 vp-code-group 首项正常可见且切换 Tab 不错位
    const cardClasses = ['vp-code-card']
    if (isActive) cardClasses.push('active')
    if (inCodeGroup) cardClasses.push('is-in-group')

    const safeTitle = escapeHtml(title)
    const safeTitleAttr = escapeHtmlAttr(title)
    const safeLang = escapeHtmlAttr(lang || 'text')
    const safeLangLabel = escapeHtml(langLabel)
    const wrapLabel = shouldAutoWrap ? '切换为横向滚动（保留行号）' : '切换为自动换行'
    const showLineBadge = lineCount >= 12 || Boolean(title && !inCodeGroup)

    // 独立代码块有标题时显示标题；code-group 内已有顶部胶囊标签，隐藏重复标题
    const titleHtml = title && !inCodeGroup
      ? `<span class="vp-code-title" title="${safeTitleAttr}">${safeTitle}</span>`
      : ''

    const twoslashHtml = isTwoslash
      ? '<span class="vp-code-badge vp-code-badge-ts" title="支持 TypeScript 类型悬浮与编译期诊断">Twoslash</span>'
      : ''

    const linesHtml = showLineBadge
      ? `<span class="vp-code-lines">${lineCount} 行</span>`
      : ''

    const headerHtml =
      `<div class="vp-code-header">` +
        `<div class="vp-code-header-meta">` +
          titleHtml +
          `<span class="vp-code-lang">${safeLangLabel}</span>` +
          twoslashHtml +
          linesHtml +
        `</div>` +
        `<div class="vp-code-actions">` +
          `<button type="button" class="vp-code-action-btn vp-code-expand-btn" data-vp-code-expand hidden aria-pressed="false" aria-label="展开全部代码" title="展开全部代码">` +
            ICON_EXPAND +
            `<span class="vp-code-btn-label">展开</span>` +
          `</button>` +
          `<button type="button" class="vp-code-action-btn vp-code-fullscreen-btn" data-vp-code-fullscreen hidden aria-label="全屏查看代码" title="全屏查看代码">` +
            ICON_FULLSCREEN +
            `<span class="vp-code-btn-label">全屏</span>` +
          `</button>` +
          `<button type="button" class="vp-code-action-btn vp-code-wrap-toggle${shouldAutoWrap ? ' is-active' : ''}" data-vp-code-wrap aria-pressed="${shouldAutoWrap ? 'true' : 'false'}" aria-label="${wrapLabel}" title="${wrapLabel}">` +
            ICON_WRAP +
          `</button>` +
          `<button type="button" class="vp-code-action-btn vp-code-copy-btn" data-vp-code-copy aria-label="复制代码" title="复制代码">` +
            ICON_COPY +
            ICON_CHECK +
          `</button>` +
        `</div>` +
      `</div>`

    return (
      `<div class="${cardClasses.join(' ')}"` +
      ` data-lang="${safeLang}"` +
      ` data-lang-label="${escapeHtmlAttr(langLabel)}"` +
      ` data-lines="${lineCount}"` +
      ` data-wrap="${shouldAutoWrap ? 'true' : 'false'}"` +
      ` data-expanded="false"` +
      (inCodeGroup ? ' data-in-group="true"' : '') +
      (title ? ` data-title="${safeTitleAttr}"` : '') +
      `>` +
      headerHtml +
      fixedHtml +
      `</div>\n`
    )
  }
}
