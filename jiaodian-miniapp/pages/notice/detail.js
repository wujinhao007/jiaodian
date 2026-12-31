const { formatDate } = require('../../utils/date')
const { toRichNodes } = require('../../utils/rich')
const { toAbsoluteUrl } = require('../../utils/url')

Page({
  data: {
    notice: {
      title: '',
      dateText: '',
      nodes: [],
      videoUrl: ''
    }
  },

  // 详情内容来自列表页缓存的 currentNotice，纯文本转成 rich-text 节点后渲染。
  onLoad() {
    const notice = wx.getStorageSync('currentNotice') || {}
    this.setData({
      notice: {
        title: notice.title || '通知详情',
        dateText: formatDate(notice.createTime),
        nodes: toRichNodes(notice.content),
        videoUrl: toAbsoluteUrl(notice.video)
      }
    })
  }
})
