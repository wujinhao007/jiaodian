<script setup>
import { computed, nextTick, ref, watch } from 'vue'
import axios from 'axios'
import { useRoute } from 'vue-router'
import newsCategories from '../config/newsCategories'
import { parseRichContent, safeResourceUrl } from '../utils/richContent'

const route = useRoute()
const isManagementPage = computed(() => route.path === '/news-management')
const title = ref('')
const content = ref('')
const category = ref('COMPANY')
const newsItems = ref([])
const categoryFilter = ref('ALL')
const listLoading = ref(true)
const listError = ref('')
const isPublishing = ref(false)
const isUploadingImage = ref(false)
const isUploadingVideo = ref(false)
const videoUrl = ref('')
const videoFileInput = ref(null)
const editVideoFileInput = ref(null)
const editingId = ref(null)
const editDraft = ref(null)
const isSavingEdit = ref(false)
const contentInput = ref(null)
const imageFileInput = ref(null)
const editContentInput = ref(null)
const editImageFileInput = ref(null)
const imageInsertionRange = ref({ start: 0, end: 0, target: 'publish' })
const filteredNews = computed(() => categoryFilter.value === 'ALL'
  ? newsItems.value
  : newsItems.value.filter((item) => item.category === categoryFilter.value))

async function loadNews() {
  listLoading.value = true
  listError.value = ''
  try {
    const response = await axios.get('/api/notifications')
    newsItems.value = response.data.data
  } catch (err) {
    listError.value = err.response?.data?.message || '新闻列表加载失败'
  } finally {
    listLoading.value = false
  }
}

function isSafeResourceUrl(value) {
  const url = value.trim()
  return /^https?:\/\/\S+$/i.test(url) || /^\/(?!\/)\S*$/.test(url)
}

function markdownUrl(value) {
  return value.trim().replace(/[()]/g, (character) => encodeURIComponent(character))
}

function editorInput(target) {
  return target === 'edit' ? editContentInput.value : contentInput.value
}

function editorContent(target) {
  return target === 'edit' ? editDraft.value?.content || '' : content.value
}

function setEditorContent(target, value) {
  if (target === 'edit' && editDraft.value) {
    editDraft.value.content = value
  } else if (target === 'publish') {
    content.value = value
  }
}

async function insertAtCursor(markdown, start, end, target = 'publish') {
  const text = editorContent(target)
  setEditorContent(target, text.slice(0, start) + markdown + text.slice(end))
  await nextTick()
  const cursor = start + markdown.length
  const input = editorInput(target)
  input?.focus()
  input?.setSelectionRange(cursor, cursor)
}

async function insertImage(target = 'publish') {
  const input = editorInput(target)
  const text = editorContent(target)
  const start = input?.selectionStart ?? text.length
  const end = input?.selectionEnd ?? start
  const url = window.prompt('请输入图片地址（支持 http(s) 地址或站内路径）：')
  if (url === null) return
  if (!isSafeResourceUrl(url)) {
    alert('图片地址无效，请使用 http(s) 地址或站内路径')
    return
  }

  const alt = window.prompt('请输入图片说明：', '新闻图片') || '新闻图片'
  const safeAlt = alt.replace(/[\[\]\r\n]/g, '')
  await insertAtCursor(`![${safeAlt}](${markdownUrl(url)})`, start, end, target)
}

function openImagePicker(target = 'publish') {
  const input = editorInput(target)
  const text = editorContent(target)
  imageInsertionRange.value = {
    start: input?.selectionStart ?? text.length,
    end: input?.selectionEnd ?? text.length,
    target
  }
  const fileInput = target === 'edit' ? editImageFileInput.value : imageFileInput.value
  fileInput?.click()
}

async function uploadSelectedImage(event) {
  const file = event.target.files?.[0]
  if (!file) return
  if (file.size > 5 * 1024 * 1024) {
    alert('图片不能超过 5 MB')
    event.target.value = ''
    return
  }

  isUploadingImage.value = true
  try {
    const formData = new FormData()
    formData.append('file', file)
    const response = await axios.post('/api/notifications/images', formData)
    const imageUrl = response.data.data
    if (!isSafeResourceUrl(imageUrl)) {
      throw new Error('图片上传接口返回了无效地址')
    }

    const alt = file.name.replace(/\.[^.]+$/, '').replace(/[\[\]\r\n]/g, '').trim() || '新闻图片'
    const { start, end, target } = imageInsertionRange.value
    await insertAtCursor(`![${alt}](${markdownUrl(imageUrl)})`, start, end, target)
  } catch (err) {
    alert(err.response?.data?.message || err.message || '图片上传失败')
  } finally {
    isUploadingImage.value = false
    event.target.value = ''
  }
}

async function insertLink(target = 'publish') {
  const input = editorInput(target)
  const text = editorContent(target)
  const start = input?.selectionStart ?? text.length
  const end = input?.selectionEnd ?? start
  const selectedText = input?.value.slice(start, end) || ''
  const url = window.prompt('请输入链接地址（支持 http(s) 地址或站内路径）：')
  if (url === null) return
  if (!isSafeResourceUrl(url)) {
    alert('链接地址无效，请使用 http(s) 地址或站内路径')
    return
  }

  const label = window.prompt('请输入链接文字：', selectedText || '查看详情')
  if (label === null) return
  const safeLabel = label.replace(/[\[\]\r\n]/g, '').trim() || '查看详情'
  await insertAtCursor(`[${safeLabel}](${markdownUrl(url)})`, start, end, target)
}

async function publish() {
  isPublishing.value = true
  try {
    await axios.post('/api/notifications', {
      title: title.value,
      content: content.value,
      category: category.value,
      video: videoUrl.value.trim() || null
    })
    alert('发布成功')
    title.value = ''
    content.value = ''
    videoUrl.value = ''
    await loadNews()
  } catch (err) {
    alert(err.response?.data?.message || '发布失败，请稍后重试')
  } finally {
    isPublishing.value = false
  }
}

/**
 * 上传视频文件到后端，返回可直接访问的站内地址。
 * @param {File} file 视频文件
 * @returns {Promise<string>} 视频地址
 */
async function uploadVideoFile(file) {
  const formData = new FormData()
  formData.append('file', file)
  const response = await axios.post('/api/notifications/videos', formData)
  const url = response.data.data
  if (!isSafeResourceUrl(url)) {
    throw new Error('视频上传接口返回了无效地址')
  }
  return url
}

async function uploadSelectedVideo(event) {
  const file = event.target.files?.[0]
  if (!file) return
  if (file.size > 50 * 1024 * 1024) {
    alert('视频不能超过 50 MB')
    event.target.value = ''
    return
  }

  isUploadingVideo.value = true
  try {
    videoUrl.value = await uploadVideoFile(file)
  } catch (err) {
    alert(err.response?.data?.message || err.message || '视频上传失败')
  } finally {
    isUploadingVideo.value = false
    event.target.value = ''
  }
}

async function uploadEditVideo(event) {
  const file = event.target.files?.[0]
  if (!file || !editDraft.value) return
  if (file.size > 50 * 1024 * 1024) {
    alert('视频不能超过 50 MB')
    event.target.value = ''
    return
  }

  isUploadingVideo.value = true
  try {
    editDraft.value.video = await uploadVideoFile(file)
  } catch (err) {
    alert(err.response?.data?.message || err.message || '视频上传失败')
  } finally {
    isUploadingVideo.value = false
    event.target.value = ''
  }
}

function startEditing(item) {
  editingId.value = item.id
  editDraft.value = {
    title: item.title,
    content: item.content,
    category: item.category,
    link: item.link || '',
    video: item.video || ''
  }
}

function cancelEditing() {
  editingId.value = null
  editDraft.value = null
}

async function saveEdit(item) {
  if (!editDraft.value) return
  isSavingEdit.value = true
  try {
    await axios.put(`/api/notifications/${item.id}`, {
      ...editDraft.value,
      link: editDraft.value.link.trim() || null
    })
    alert('修改成功')
    cancelEditing()
    await loadNews()
  } catch (err) {
    alert(err.response?.data?.message || '修改失败，请稍后重试')
  } finally {
    isSavingEdit.value = false
  }
}

async function deleteNews(item) {
  if (!window.confirm(`确定删除“${item.title}”吗？此操作无法撤销。`)) return
  try {
    await axios.delete(`/api/notifications/${item.id}`)
    alert('删除成功')
    await loadNews()
  } catch (err) {
    alert(err.response?.data?.message || '删除失败，请稍后重试')
  }
}

function categoryName(value) {
  return newsCategories.find((item) => item.slug.toUpperCase() === value)?.name || '未分类'
}

function formatDate(value) {
  if (!value) return ''
  const date = new Date(value)
  return Number.isNaN(date.getTime()) ? value : date.toLocaleString('zh-CN')
}

watch(isManagementPage, (isManagement) => {
  if (isManagement) loadNews()
}, { immediate: true })
</script>

<template>
  <section class="publish-news">
    <header>
      <p class="eyebrow">管理员功能</p>
      <h1>{{ isManagementPage ? '管理已有通知' : '发布新通知' }}</h1>
      <p>{{ isManagementPage ? '查看、编辑和删除已发布的合作社通知及行业新闻。' : '选择分类并发布合作社通知或行业新闻。' }}</p>
    </header>
    <nav class="news-management-menu" aria-label="新闻通知管理菜单">
      <router-link to="/notice-create">发布新通知</router-link>
      <router-link to="/news-management">管理已有通知</router-link>
    </nav>
    <section v-if="!isManagementPage" class="manage-section">
      <h2>发布新闻</h2>
      <form @submit.prevent="publish">
        <label>
          新闻分类
          <select v-model="category" required>
            <option value="COMPANY">合作社通知</option>
            <option value="INDUSTRY">行业新闻</option>
          </select>
        </label>
        <label>
          标题
          <input v-model="title" maxlength="100" placeholder="请输入标题" required />
        </label>
        <label>
          内容
          <span class="editor-toolbar">
            <button
              type="button"
              class="editor-insert"
              :disabled="isUploadingImage || isPublishing"
              @click="openImagePicker"
            >{{ isUploadingImage ? '上传中…' : '上传图片' }}</button>
            <button
              type="button"
              class="editor-insert"
              :disabled="isUploadingImage || isPublishing"
              @click="insertImage"
            >插入图片地址</button>
            <button
              type="button"
              class="editor-insert"
              :disabled="isUploadingImage || isPublishing"
              @click="insertLink"
            >插入链接</button>
            <small>图片支持 PNG/JPG/GIF/WebP，单张不超过 5 MB；插入内容会放在光标处。</small>
          </span>
          <input
            ref="imageFileInput"
            class="image-file-input"
            type="file"
            accept="image/png,image/jpeg,image/gif,image/webp"
            aria-label="选择要上传的图片"
            @change="uploadSelectedImage"
          />
          <textarea
            ref="contentInput"
            v-model="content"
            rows="8"
            placeholder="请输入新闻内容，可使用上方按钮插入图片或链接"
            required
          ></textarea>
        </label>
        <label>
          视频（可选）
          <span class="editor-toolbar">
            <button
              type="button"
              class="editor-insert"
              :disabled="isUploadingVideo || isPublishing"
              @click="videoFileInput?.click()"
            >{{ isUploadingVideo ? '上传中…' : '上传视频' }}</button>
            <button
              v-if="videoUrl"
              type="button"
              class="editor-insert"
              :disabled="isUploadingVideo || isPublishing"
              @click="videoUrl = ''"
            >移除视频</button>
            <small>支持 MP4/WebM，单个不超过 50 MB。</small>
          </span>
          <input
            ref="videoFileInput"
            class="image-file-input"
            type="file"
            accept="video/mp4,video/webm"
            aria-label="选择要上传的视频"
            @change="uploadSelectedVideo"
          />
          <video
            v-if="safeResourceUrl(videoUrl)"
            :src="safeResourceUrl(videoUrl)"
            controls
            class="video-preview"
          ></video>
        </label>
        <div class="form-actions">
          <router-link to="/profile">返回个人中心</router-link>
          <button type="submit" :disabled="isPublishing || isUploadingImage || isUploadingVideo">
            {{ isPublishing ? '发布中…' : isUploadingImage ? '图片上传中…' : isUploadingVideo ? '视频上传中…' : '发布新闻' }}
          </button>
        </div>
      </form>
    </section>

    <section v-if="isManagementPage" class="manage-section news-management-list">
      <div class="news-list-heading">
        <div>
          <h2>已发布新闻</h2>
          <p>共 {{ filteredNews.length }} 条</p>
        </div>
        <label class="category-filter">
          筛选
          <select v-model="categoryFilter">
            <option value="ALL">全部分类</option>
            <option v-for="item in newsCategories" :key="item.slug" :value="item.slug.toUpperCase()">
              {{ item.name }}
            </option>
          </select>
        </label>
      </div>
      <p v-if="listLoading" class="list-state">正在加载新闻…</p>
      <p v-else-if="listError" class="list-state list-error" role="alert">{{ listError }}</p>
      <p v-else-if="filteredNews.length === 0" class="list-state">当前分类暂无新闻。</p>
      <div v-else class="news-items">
        <article v-for="item in filteredNews" :key="item.id" class="news-item">
          <template v-if="editingId === item.id">
            <form class="news-edit-form" @submit.prevent="saveEdit(item)">
              <label>
                新闻分类
                <select v-model="editDraft.category" required>
                  <option v-for="option in newsCategories" :key="option.slug" :value="option.slug.toUpperCase()">
                    {{ option.name }}
                  </option>
                </select>
              </label>
              <label>
                标题
                <input v-model="editDraft.title" maxlength="100" required />
              </label>
              <label>
                正文
                <span class="editor-toolbar">
                  <button
                    type="button"
                    class="editor-insert"
                    :disabled="isUploadingImage || isSavingEdit"
                    @click="openImagePicker('edit')"
                  >{{ isUploadingImage ? '上传中…' : '上传图片' }}</button>
                  <button
                    type="button"
                    class="editor-insert"
                    :disabled="isUploadingImage || isSavingEdit"
                    @click="insertImage('edit')"
                  >插入图片地址</button>
                  <button
                    type="button"
                    class="editor-insert"
                    :disabled="isUploadingImage || isSavingEdit"
                    @click="insertLink('edit')"
                  >插入链接</button>
                  <small>支持上传 PNG/JPG/GIF/WebP 图片，单张不超过 5 MB。</small>
                </span>
                <input
                  ref="editImageFileInput"
                  class="image-file-input"
                  type="file"
                  accept="image/png,image/jpeg,image/gif,image/webp"
                  aria-label="选择要插入到通知正文的图片"
                  @change="uploadSelectedImage"
                />
                <textarea
                  ref="editContentInput"
                  v-model="editDraft.content"
                  rows="8"
                  required
                ></textarea>
              </label>
              <label>
                附加链接（可选）
                <input v-model="editDraft.link" placeholder="https://example.com" />
              </label>
              <label>
                视频（可选）
                <span class="editor-toolbar">
                  <button
                    type="button"
                    class="editor-insert"
                    :disabled="isUploadingVideo || isSavingEdit"
                    @click="editVideoFileInput?.click()"
                  >{{ isUploadingVideo ? '上传中…' : '上传视频' }}</button>
                  <button
                    v-if="editDraft.video"
                    type="button"
                    class="editor-insert"
                    :disabled="isUploadingVideo || isSavingEdit"
                    @click="editDraft.video = ''"
                  >移除视频</button>
                  <small>支持 MP4/WebM，单个不超过 50 MB。</small>
                </span>
                <input
                  ref="editVideoFileInput"
                  class="image-file-input"
                  type="file"
                  accept="video/mp4,video/webm"
                  aria-label="选择要替换的视频"
                  @change="uploadEditVideo"
                />
                <video
                  v-if="safeResourceUrl(editDraft.video)"
                  :src="safeResourceUrl(editDraft.video)"
                  controls
                  class="video-preview"
                ></video>
              </label>
              <div class="news-actions">
                <button type="submit" :disabled="isSavingEdit">
                  {{ isSavingEdit ? '保存中…' : '保存修改' }}
                </button>
                <button type="button" class="secondary-action" :disabled="isSavingEdit" @click="cancelEditing">
                  取消
                </button>
              </div>
            </form>
          </template>
          <template v-else>
            <div class="news-item-heading">
              <div>
                <span class="news-category">{{ categoryName(item.category) }}</span>
                <h3>{{ item.title }}</h3>
              </div>
              <time>{{ formatDate(item.createTime) }}</time>
            </div>
            <p class="news-item-content">
              <template v-for="(part, index) in parseRichContent(item.content)" :key="index">
                <img v-if="part.type === 'image'" :src="part.url" :alt="part.text" />
                <a v-else-if="part.type === 'link'" :href="part.url" target="_blank" rel="noopener noreferrer">
                  {{ part.text }}
                </a>
                <span v-else>{{ part.text }}</span>
              </template>
            </p>
            <video
              v-if="safeResourceUrl(item.video)"
              :src="safeResourceUrl(item.video)"
              controls
              class="news-item-video"
            ></video>
            <a v-if="safeResourceUrl(item.link)" :href="safeResourceUrl(item.link)" target="_blank" rel="noopener noreferrer">
              查看详情
            </a>
            <div class="news-actions">
              <button type="button" @click="startEditing(item)">编辑</button>
              <button type="button" class="button-danger" @click="deleteNews(item)">删除</button>
            </div>
          </template>
        </article>
      </div>
    </section>
  </section>
</template>

<style scoped>
.publish-news {
  width: min(100%, 760px);
  margin: 0 auto;
  color: #52675a;
}

header {
  margin-bottom: 24px;
}

.eyebrow {
  margin: 0 0 6px;
  color: #47815a;
  font-size: 12px;
  font-weight: 700;
}

h1 {
  margin: 0 0 8px;
  color: #203b2b;
  font-size: clamp(26px, 4vw, 34px);
}

header p:last-child {
  color: #738276;
}

.manage-section {
  margin-top: 28px;
}

.news-management-menu {
  display: flex;
  gap: 10px;
  margin: 0 0 24px;
  padding: 6px;
  border: 1px solid #e3e9dd;
  border-radius: 12px;
  background: #f7f9f5;
}

.news-management-menu a {
  flex: 1;
  padding: 11px 14px;
  border-radius: 8px;
  color: #52675a;
  font-weight: 650;
  text-align: center;
  text-decoration: none;
}

.news-management-menu a.router-link-active {
  color: #fff;
  background: #34784c;
}

.manage-section > h2,
.news-list-heading h2 {
  margin: 0;
  color: #203b2b;
  font-size: 21px;
}

.news-list-heading {
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 18px;
  margin-bottom: 16px;
}

.news-list-heading p {
  margin: 4px 0 0;
  color: #738276;
  font-size: 13px;
}

.category-filter {
  display: flex;
  align-items: center;
  gap: 8px;
  color: #52675a;
  font-size: 13px;
  white-space: nowrap;
}

.category-filter select {
  width: auto;
  min-width: 140px;
}

.news-items {
  display: grid;
  gap: 14px;
}

.news-item {
  padding: clamp(16px, 3vw, 24px);
  border: 1px solid #e3e9dd;
  border-radius: 14px;
  background: #fff;
  box-shadow: 0 8px 24px rgba(31, 57, 39, 0.05);
}

.news-item-heading {
  display: flex;
  align-items: flex-start;
  justify-content: space-between;
  gap: 16px;
}

.news-item-heading h3 {
  margin: 6px 0 12px;
  color: #203b2b;
  font-size: 19px;
}

.news-item-heading time {
  color: #788679;
  font-size: 12px;
  white-space: nowrap;
}

.news-category {
  display: inline-flex;
  padding: 3px 9px;
  border-radius: 999px;
  color: #2f7047;
  background: #edf4e8;
  font-size: 12px;
  font-weight: 700;
}

.news-item-content {
  margin: 0;
  color: #52675a;
  line-height: 1.8;
  white-space: pre-wrap;
}

.news-item-content img {
  display: block;
  max-width: 100%;
  max-height: 420px;
  margin: 10px 0;
  border-radius: 9px;
  object-fit: contain;
}

.news-item > a {
  display: inline-block;
  margin-top: 10px;
  color: #34784c;
  font-weight: 650;
}

.news-actions button:disabled {
  cursor: wait;
  opacity: 0.65;
}

.news-edit-form {
  display: grid;
  gap: 14px;
}

.news-edit-form textarea {
  resize: vertical;
}

.list-state {
  padding: 20px;
  color: #738276;
  text-align: center;
}

.list-error {
  color: #a94037;
}

form {
  display: grid;
  gap: 18px;
  padding: clamp(18px, 3vw, 28px);
  border: 1px solid #e3e9dd;
  border-radius: 16px;
  background: #fff;
}

label {
  display: grid;
  gap: 7px;
  color: #46584b;
  font-size: 14px;
  font-weight: 650;
}

input,
select,
textarea {
  width: 100%;
  padding: 11px 12px;
  border: 1px solid #dbe4d8;
  border-radius: 9px;
  color: #46584b;
  background: #fff;
  font: inherit;
}

.editor-toolbar {
  display: flex;
  flex-wrap: wrap;
  align-items: center;
  gap: 8px;
}

.editor-toolbar small {
  color: #788679;
  font-size: 12px;
  font-weight: 400;
}

.editor-toolbar .editor-insert {
  min-height: 34px;
  padding: 6px 11px;
  border: 1px solid #dbe4d8;
  color: #34784c;
  background: #f7f9f5;
  font-size: 13px;
}

.editor-toolbar .editor-insert:hover {
  background: #edf4e8;
}

.editor-toolbar .editor-insert:disabled {
  cursor: wait;
  opacity: 0.6;
}

.image-file-input {
  display: none;
}

.video-preview {
  width: 100%;
  max-height: 360px;
  border-radius: 9px;
  background: #0b1a10;
}

.news-item-video {
  display: block;
  width: 100%;
  max-height: 420px;
  margin-top: 12px;
  border-radius: 9px;
  background: #0b1a10;
}

textarea {
  resize: vertical;
}

input:focus,
select:focus,
textarea:focus {
  border-color: #6f9d79;
  outline: 3px solid rgba(52, 120, 76, 0.12);
}

.form-actions {
  display: flex;
  flex-wrap: wrap;
  align-items: center;
  justify-content: space-between;
  gap: 12px;
}

button:disabled {
  cursor: wait;
  opacity: 0.65;
}
</style>
