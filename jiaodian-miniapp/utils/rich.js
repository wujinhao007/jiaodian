const { toAbsoluteUrl } = require('./url')

const IMAGE_RE = /!\[[^\]]*\]\(([^)]+)\)/g
const LINK_RE = /\[([^\]]+)\]\([^)]*\)/g

const TEXT_STYLE = 'font-size:36rpx;line-height:1.8;color:#333333;margin:0 0 16rpx'
const IMAGE_STYLE = 'width:100%;height:auto;display:block;border-radius:12rpx;margin:16rpx 0'

/**
 * 把纯文本通知内容转换为 rich-text 可渲染的节点数组。
 * 支持 markdown 图片 ![alt](url) 与链接 [文字](url)；空行跳过。
 * @param {string} content 后端返回的通知正文
 * @returns {Array} rich-text nodes
 */
function toRichNodes(content) {
  if (!content) {
    return []
  }

  const nodes = []
  String(content).split(/\r?\n/).forEach((rawLine) => {
    const line = rawLine.trim()
    if (!line) {
      return
    }

    const images = []
    const textLine = line
      .replace(IMAGE_RE, (match, url) => {
        const src = toAbsoluteUrl(url)
        if (src) {
          images.push(src)
        }
        return ''
      })
      .replace(LINK_RE, (match, text) => text)
      .trim()

    if (textLine) {
      nodes.push({
        name: 'p',
        attrs: { style: TEXT_STYLE },
        children: [{ type: 'text', text: textLine }]
      })
    }

    images.forEach((src) => {
      nodes.push({
        name: 'img',
        attrs: { src, style: IMAGE_STYLE }
      })
    })
  })

  return nodes
}

module.exports = { toRichNodes }
