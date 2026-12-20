/**
 * 仓库 Markdown 文档卫生与工程红线静态扫描脚本
 * 检查项：1. 零本地绝对路径（禁止 file://、宿主机盘符路径与 Unix 家目录绝对路径）；2. docs/ 内零跨出源根目录的相对链接/图片死链。
 *
 * @author Ateng
 * @since 2026-12-20
 */

import fs from 'node:fs'
import path from 'node:path'

const REPO_ROOT = process.cwd()
const DOCS_ROOT = path.resolve(REPO_ROOT, 'docs')

const IGNORED_DIRS = new Set([
  '.git',
  'node_modules',
  'dist',
  'cache',
  'target',
  '.vitepress',
])

/** 匹配 Markdown 中的 file:// 本地协议路径（涵盖 file:/// 与 file://host/...） */
const FILE_URI_RE = /file:\/\/[^\s`'")\]>]+/i

/** 匹配裸 Markdown 链接目标中的 file:// */
const MARKDOWN_FILE_LINK_RE = /\]\(\s*file:\/\//i

/** 匹配 Windows 宿主机盘符路径（例如 C:\Users\... 或 D:/My/...，不误伤行内规范示例 `C:/`） */
const WINDOWS_ABS_PATH_RE = /(?<![A-Za-z0-9_])([A-Za-z]:[/\\][^\s`'")\]>]+)/g

/** 匹配 macOS / Linux 宿主机家目录绝对路径（例如 /Users/alice/... 或 /home/bob/...） */
const UNIX_HOME_ABS_PATH_RE = /(?<![A-Za-z0-9_:/])(\/(?:Users|home)\/[A-Za-z0-9._-]+\/[^\s`'")\]>]*)/g

/** 匹配 Markdown 普通链接与图片相对链接目标 [text](target) / ![alt](target) */
const MARKDOWN_LINK_OR_IMG_RE = /!?\[[^\]]*]\(([^)]+)\)/g

/** 匹配任意长度的代码围栏起始/结束（```、````、~~~ 等） */
const FENCE_RE = /^\s*(`{3,}|~{3,})/

/**
 * 递归收集仓库内所有受检 Markdown 文件
 *
 * @param dir 当前目录
 * @returns Markdown 文件绝对路径列表
 */
function collectMarkdownFiles(dir) {
  const results = []
  const entries = fs.readdirSync(dir, { withFileTypes: true })
  for (const entry of entries) {
    if (IGNORED_DIRS.has(entry.name)) continue
    const fullPath = path.join(dir, entry.name)
    if (entry.isDirectory()) {
      results.push(...collectMarkdownFiles(fullPath))
    } else if (entry.isFile() && entry.name.endsWith('.md')) {
      results.push(fullPath)
    }
  }
  return results
}

/**
 * 剥离文档规范中以反引号举出的极短前缀示例（如 `file:///`、`C:/`），避免误报规则文档本身
 *
 * @param line 原始文本行
 * @returns 清理短规范示例后的文本
 */
function stripRuleExamples(line) {
  return line.replace(/`(?:file:\/\/\/?|[A-Za-z]:[/\\])`/g, '')
}

/**
 * 剥离普通行内代码片段，用于相对链接检查时忽略文档反引号中举出的非法语法示例
 *
 * @param line 原始文本行
 * @returns 移除行内反引号片段后的文本
 */
function stripInlineCode(line) {
  return line.replace(/`[^`]*`/g, '')
}

/**
 * 扫描单个 Markdown 文件的违规项
 *
 * @param filePath 文件绝对路径
 * @returns 违规记录列表
 */
function scanFile(filePath) {
  const relPath = path.relative(REPO_ROOT, filePath).replace(/\\/g, '/')
  const isInsideDocs = filePath.startsWith(DOCS_ROOT + path.sep)
  const content = fs.readFileSync(filePath, 'utf-8')
  const lines = content.split(/\r?\n/)
  const violations = []
  let activeFence = null

  for (let i = 0; i < lines.length; i++) {
    const lineNum = i + 1
    const rawLine = lines[i]

    const fenceMatch = rawLine.match(FENCE_RE)
    if (fenceMatch) {
      const marker = fenceMatch[1]
      if (!activeFence) {
        activeFence = { char: marker[0], len: marker.length }
      } else if (marker[0] === activeFence.char && marker.length >= activeFence.len && rawLine.trim().slice(marker.length).trim() === '') {
        activeFence = null
      }
      continue
    }

    const line = stripRuleExamples(rawLine)

    // 1. 禁止 file:// 本地协议路径
    if (FILE_URI_RE.test(line) || MARKDOWN_FILE_LINK_RE.test(line)) {
      violations.push(`${relPath}:${lineNum} 存在禁止的 file:// 本地绝对路径`)
    }

    // 2. 禁止 Windows 盘符绝对路径与 Unix 家目录绝对路径
    const winMatches = line.match(WINDOWS_ABS_PATH_RE)
    if (winMatches) {
      for (const hit of winMatches) {
        violations.push(`${relPath}:${lineNum} 存在禁止的宿主机盘符绝对路径 (${hit})`)
      }
    }
    const unixMatches = line.match(UNIX_HOME_ABS_PATH_RE)
    if (unixMatches) {
      for (const hit of unixMatches) {
        violations.push(`${relPath}:${lineNum} 存在禁止的宿主机家目录绝对路径 (${hit})`)
      }
    }

    // 3. docs/ 内页面禁止用相对链接/图片跳出 docs/ 根目录（否则 VitePress 构建报死链）
    if (isInsideDocs && !activeFence) {
      const linkLine = stripInlineCode(rawLine)
      let match
      MARKDOWN_LINK_OR_IMG_RE.lastIndex = 0
      while ((match = MARKDOWN_LINK_OR_IMG_RE.exec(linkLine)) !== null) {
        const rawTarget = match[1].trim().split(/\s+/)[0]
        if (!rawTarget || /^(?:[a-z]+:|#|\/)/i.test(rawTarget)) continue
        const cleanTarget = rawTarget.split('#')[0].split('?')[0]
        if (!cleanTarget) continue

        const resolved = path.resolve(path.dirname(filePath), cleanTarget)
        const relToDocs = path.relative(DOCS_ROOT, resolved)
        if (relToDocs.startsWith('..') || path.isAbsolute(relToDocs)) {
          violations.push(`${relPath}:${lineNum} 相对链接跳出 docs/ 根目录 (${rawTarget})，请改用行内代码或外部 URL`)
        }
      }
    }
  }

  return violations
}

function main() {
  const files = collectMarkdownFiles(REPO_ROOT)
  const allViolations = []

  for (const file of files) {
    allViolations.push(...scanFile(file))
  }

  if (allViolations.length > 0) {
    console.error(`[check:docs] 发现 ${allViolations.length} 处文档红线违规：`)
    for (const v of allViolations) {
      console.error(`  - ${v}`)
    }
    process.exit(1)
  }

  console.log(`[check:docs] 扫描 ${files.length} 个 Markdown 文件全部通过（零绝对路径 / 零跨根死链）。`)
}

main()
