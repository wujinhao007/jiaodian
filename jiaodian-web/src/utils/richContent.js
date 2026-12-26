export function safeResourceUrl(value) {
  if (typeof value !== 'string') return null
  const url = value.trim()
  if (/^https?:\/\/\S+$/i.test(url) || /^\/(?!\/)\S*$/.test(url)) {
    return url
  }
  return null
}

export function parseRichContent(value = '') {
  const content = typeof value === 'string' ? value : ''
  const parts = []
  const pattern = /!\[([^\]]*)\]\(([^)\s]+)\)|\[([^\]]+)\]\(([^)\s]+)\)/g
  let cursor = 0
  let match

  while ((match = pattern.exec(content)) !== null) {
    if (match.index > cursor) {
      parts.push({ type: 'text', text: content.slice(cursor, match.index) })
    }

    const image = match[1] !== undefined
    const url = safeResourceUrl(image ? match[2] : match[4])
    if (!url) {
      parts.push({ type: 'text', text: match[0] })
    } else {
      parts.push({
        type: image ? 'image' : 'link',
        text: image ? match[1] : match[3],
        url
      })
    }
    cursor = pattern.lastIndex
  }

  if (cursor < content.length) {
    parts.push({ type: 'text', text: content.slice(cursor) })
  }
  return parts
}
