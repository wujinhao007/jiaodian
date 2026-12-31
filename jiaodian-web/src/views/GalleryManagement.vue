<script setup>
import { onMounted, reactive, ref } from 'vue'
import axios from 'axios'
import { safeResourceUrl } from '../utils/richContent'

const photos = ref([])
const loading = ref(true)
const loadError = ref('')
const editingId = ref(null)
const isSaving = ref(false)
const isUploadingImage = ref(false)
const isUploadingVideo = ref(false)
const createImageInput = ref(null)
const editImageInput = ref(null)
const createVideoInput = ref(null)
const editVideoInput = ref(null)
const createForm = reactive({ title: '', image: '', description: '', video: '' })
const editForm = reactive({ title: '', image: '', description: '', video: '' })

async function loadPhotos() {
  loading.value = true
  loadError.value = ''
  try {
    const response = await axios.get('/api/gallery-photos')
    if (!Array.isArray(response.data?.data)) {
      throw new Error('图集返回数据格式异常')
    }
    photos.value = response.data.data
  } catch (error) {
    loadError.value = error.response?.data?.message || error.message || '图集加载失败'
  } finally {
    loading.value = false
  }
}

function openImagePicker(target) {
  const input = target === 'create' ? createImageInput.value : editImageInput.value
  input?.click()
}

function setEditImageInput(element) {
  editImageInput.value = element
}

function openVideoPicker(target) {
  const input = target === 'create' ? createVideoInput.value : editVideoInput.value
  input?.click()
}

/**
 * 上传图集视频并写入对应表单。
 * @param {Event} event 文件选择事件
 * @param {'create'|'edit'} target 目标表单
 */
async function uploadVideo(event, target) {
  const file = event.target.files?.[0]
  if (!file) return
  if (file.size > 50 * 1024 * 1024) {
    alert('视频不能超过 50 MB')
    event.target.value = ''
    return
  }

  isUploadingVideo.value = true
  try {
    const formData = new FormData()
    formData.append('file', file)
    const response = await axios.post('/api/gallery-photos/videos', formData, {
      headers: { Authorization: `Bearer ${localStorage.getItem('token')}` }
    })
    const videoUrl = safeResourceUrl(response.data.data)
    if (!videoUrl) throw new Error('视频上传接口返回了无效地址')
    const form = target === 'create' ? createForm : editForm
    form.video = videoUrl
  } catch (error) {
    alert(error.response?.data?.message || error.message || '视频上传失败')
  } finally {
    isUploadingVideo.value = false
    event.target.value = ''
  }
}

async function uploadImage(event, target) {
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
    const response = await axios.post('/api/products/images', formData, {
      headers: { Authorization: `Bearer ${localStorage.getItem('token')}` }
    })
    const imageUrl = safeResourceUrl(response.data.data)
    if (!imageUrl) throw new Error('图片上传接口返回了无效地址')
    const form = target === 'create' ? createForm : editForm
    form.image = imageUrl
  } catch (error) {
    alert(error.response?.data?.message || error.message || '图片上传失败')
  } finally {
    isUploadingImage.value = false
    event.target.value = ''
  }
}

function validateImage(form) {
  const imageUrl = form.image.trim()
  if (!imageUrl || !safeResourceUrl(imageUrl)) {
    alert('请填写有效图片链接，或上传本地图片')
    return null
  }
  return imageUrl
}

function createRequest(form, imageUrl) {
  return {
    title: form.title.trim(),
    image: imageUrl,
    description: form.description.trim(),
    video: form.video.trim() || null
  }
}

async function createPhoto() {
  const imageUrl = validateImage(createForm)
  if (!imageUrl) return

  isSaving.value = true
  try {
    const response = await axios.post(
      '/api/gallery-photos',
      createRequest(createForm, imageUrl),
      { headers: { Authorization: `Bearer ${localStorage.getItem('token')}` } }
    )
    if (!response.data?.data?.id) {
      throw new Error('新增图集接口未返回照片记录')
    }
    photos.value = [response.data.data, ...photos.value]
    Object.assign(createForm, { title: '', image: '', description: '', video: '' })
    alert('图集照片已添加')
  } catch (error) {
    alert(error.response?.data?.message || error.message || '添加图集照片失败')
  } finally {
    isSaving.value = false
  }
}

function startEdit(photo) {
  editingId.value = photo.id
  Object.assign(editForm, {
    title: photo.title,
    image: photo.image,
    description: photo.description || '',
    video: photo.video || ''
  })
}

function cancelEdit() {
  editingId.value = null
  Object.assign(editForm, { title: '', image: '', description: '', video: '' })
}

async function savePhoto(id) {
  const imageUrl = validateImage(editForm)
  if (!imageUrl) return

  isSaving.value = true
  try {
    const response = await axios.put(
      `/api/gallery-photos/${id}`,
      createRequest(editForm, imageUrl),
      { headers: { Authorization: `Bearer ${localStorage.getItem('token')}` } }
    )
    if (!response.data?.data?.id) {
      throw new Error('更新图集接口未返回照片记录')
    }
    photos.value = photos.value.map(photo => photo.id === id ? response.data.data : photo)
    cancelEdit()
    alert('图集照片已更新')
  } catch (error) {
    alert(error.response?.data?.message || error.message || '更新图集照片失败')
  } finally {
    isSaving.value = false
  }
}

async function deletePhoto(photo) {
  if (!window.confirm(`确定删除图集照片“${photo.title}”？`)) return
  try {
    await axios.delete(`/api/gallery-photos/${photo.id}`, {
      headers: { Authorization: `Bearer ${localStorage.getItem('token')}` }
    })
    photos.value = photos.value.filter(item => item.id !== photo.id)
    if (editingId.value === photo.id) cancelEdit()
    alert('图集照片已删除')
  } catch (error) {
    alert(error.response?.data?.message || '删除图集照片失败')
  }
}

onMounted(loadPhotos)
</script>

<template>
  <section class="gallery-management">
    <header class="gallery-management-heading">
      <p>管理员功能 · 首页内容</p>
      <h1>精美图集管理</h1>
      <span>管理首页精美图集中的照片，可使用图片链接或上传本地图片。</span>
    </header>

    <form class="gallery-photo-form" @submit.prevent="createPhoto">
      <h2>添加图集照片</h2>
      <label>
        图片标题
        <input v-model="createForm.title" maxlength="100" placeholder="请输入图片标题" required />
      </label>
      <label>
        图片说明
        <textarea v-model="createForm.description" maxlength="500" rows="3" placeholder="可选，填写图片说明"></textarea>
      </label>
      <label>
        图片
        <span class="gallery-image-hint">支持 PNG/JPG/GIF/WebP，最大 5 MB。</span>
        <div class="gallery-image-actions">
          <input
            v-model="createForm.image"
            type="text"
            maxlength="255"
            placeholder="图片链接（http(s) 或站内路径）"
            required
          />
          <button
            type="button"
            class="gallery-secondary-button"
            :disabled="isUploadingImage || isSaving"
            @click="openImagePicker('create')"
          >{{ isUploadingImage ? '上传中…' : '本地上传' }}</button>
          <input
            ref="createImageInput"
            class="gallery-file-input"
            type="file"
            accept="image/png,image/jpeg,image/gif,image/webp"
            aria-label="选择图集图片"
            @change="uploadImage($event, 'create')"
          />
        </div>
        <img
          v-if="safeResourceUrl(createForm.image)"
          :src="safeResourceUrl(createForm.image)"
          alt="新增图集照片预览"
          class="gallery-image-preview"
        />
      </label>
      <label>
        视频（可选）
        <span class="gallery-image-hint">支持 MP4/WebM，最大 50 MB。</span>
        <div class="gallery-image-actions">
          <input
            v-model="createForm.video"
            type="text"
            maxlength="255"
            placeholder="视频链接（http(s) 或站内路径）"
          />
          <button
            type="button"
            class="gallery-secondary-button"
            :disabled="isUploadingVideo || isSaving"
            @click="openVideoPicker('create')"
          >{{ isUploadingVideo ? '上传中…' : '本地上传视频' }}</button>
          <input
            ref="createVideoInput"
            class="gallery-file-input"
            type="file"
            accept="video/mp4,video/webm"
            aria-label="选择图集视频"
            @change="uploadVideo($event, 'create')"
          />
        </div>
        <video
          v-if="safeResourceUrl(createForm.video)"
          :src="safeResourceUrl(createForm.video)"
          controls
          class="gallery-video-preview"
        ></video>
      </label>
      <div class="gallery-form-actions">
        <button type="submit" :disabled="isSaving || isUploadingImage || isUploadingVideo">
          {{ isSaving ? '保存中…' : '添加到图集' }}
        </button>
      </div>
    </form>

    <section class="gallery-existing-section">
      <header class="gallery-existing-heading">
        <h2>现有图集照片</h2>
        <span v-if="!loading && !loadError">{{ photos.length }} 张</span>
      </header>
      <p v-if="loading" class="gallery-state">正在加载图集照片…</p>
      <p v-else-if="loadError" class="gallery-state gallery-error" role="alert">{{ loadError }}</p>
      <p v-else-if="photos.length === 0" class="gallery-state">图集暂时为空，添加照片后会展示在首页。</p>
      <div v-else class="gallery-photo-grid">
        <article v-for="photo in photos" :key="photo.id" class="gallery-photo-card">
          <form
            v-if="editingId === photo.id"
            class="gallery-photo-edit-form"
            @submit.prevent="savePhoto(photo.id)"
          >
            <h3>编辑图集照片</h3>
            <label>
              图片标题
              <input v-model="editForm.title" maxlength="100" required />
            </label>
            <label>
              图片说明
              <textarea v-model="editForm.description" maxlength="500" rows="3"></textarea>
            </label>
            <label>
              图片
              <span class="gallery-image-hint">可粘贴新链接或重新上传本地图片。</span>
              <div class="gallery-image-actions">
                <input v-model="editForm.image" type="text" maxlength="255" required />
                <button
                  type="button"
                  class="gallery-secondary-button"
                  :disabled="isUploadingImage || isSaving"
                  @click="openImagePicker('edit')"
                >{{ isUploadingImage ? '上传中…' : '本地上传' }}</button>
                <input
                  :ref="setEditImageInput"
                  class="gallery-file-input"
                  type="file"
                  accept="image/png,image/jpeg,image/gif,image/webp"
                  aria-label="选择替换后的图集图片"
                  @change="uploadImage($event, 'edit')"
                />
              </div>
              <img
                v-if="safeResourceUrl(editForm.image)"
                :src="safeResourceUrl(editForm.image)"
                alt="编辑图集照片预览"
                class="gallery-image-preview"
              />
            </label>
            <label>
              视频（可选）
              <span class="gallery-image-hint">可粘贴新链接或重新上传本地视频。</span>
              <div class="gallery-image-actions">
                <input v-model="editForm.video" type="text" maxlength="255" placeholder="视频链接" />
                <button
                  type="button"
                  class="gallery-secondary-button"
                  :disabled="isUploadingVideo || isSaving"
                  @click="openVideoPicker('edit')"
                >{{ isUploadingVideo ? '上传中…' : '本地上传视频' }}</button>
                <input
                  ref="editVideoInput"
                  class="gallery-file-input"
                  type="file"
                  accept="video/mp4,video/webm"
                  aria-label="选择替换后的图集视频"
                  @change="uploadVideo($event, 'edit')"
                />
              </div>
              <video
                v-if="safeResourceUrl(editForm.video)"
                :src="safeResourceUrl(editForm.video)"
                controls
                class="gallery-video-preview"
              ></video>
            </label>
            <div class="gallery-card-actions">
              <button type="submit" :disabled="isSaving || isUploadingImage || isUploadingVideo">
                {{ isSaving ? '保存中…' : '保存修改' }}
              </button>
              <button type="button" class="gallery-secondary-button" :disabled="isSaving || isUploadingImage || isUploadingVideo" @click="cancelEdit">
                取消
              </button>
            </div>
          </form>
          <template v-else>
            <img
              :src="safeResourceUrl(photo.image) || '/images/home-banner-1.png'"
              :alt="photo.title"
              class="gallery-photo-image"
            />
            <div class="gallery-photo-copy">
              <h3>{{ photo.title }}</h3>
              <p>{{ photo.description || '暂无图片说明' }}</p>
              <video
                v-if="safeResourceUrl(photo.video)"
                :src="safeResourceUrl(photo.video)"
                controls
                class="gallery-video-preview"
              ></video>
              <div class="gallery-card-actions">
                <button type="button" :disabled="isUploadingImage || isUploadingVideo" @click="startEdit(photo)">编辑</button>
                <button type="button" class="button-danger" :disabled="isUploadingImage || isUploadingVideo" @click="deletePhoto(photo)">删除</button>
              </div>
            </div>
          </template>
        </article>
      </div>
    </section>
  </section>
</template>

<style scoped>
.gallery-management {
  width: min(100%, 1080px);
  margin: 0 auto;
}

.gallery-management-heading {
  display: grid;
  gap: 6px;
  margin-bottom: 22px;
}

.gallery-management-heading p {
  margin: 0;
  color: #47815a;
  font-size: 12px;
  font-weight: 700;
}

.gallery-management-heading h1 {
  margin: 0;
  color: #203b2b;
  font-size: clamp(26px, 4vw, 34px);
}

.gallery-management-heading span,
.gallery-image-hint {
  color: #738276;
}

.gallery-photo-form,
.gallery-photo-card {
  overflow: hidden;
  border: 1px solid #e3e9dd;
  border-radius: 15px;
  background: #fff;
  box-shadow: 0 8px 24px rgba(31, 57, 39, 0.05);
}

.gallery-photo-form {
  display: grid;
  gap: 14px;
  margin-bottom: 34px;
  padding: clamp(18px, 3vw, 28px);
}

.gallery-photo-form h2,
.gallery-existing-heading h2 {
  margin: 0;
  color: #203b2b;
  font-size: 21px;
}

.gallery-photo-form label,
.gallery-photo-edit-form label {
  display: grid;
  gap: 7px;
  color: #46584b;
  font-size: 14px;
  font-weight: 650;
}

.gallery-photo-form input,
.gallery-photo-form textarea,
.gallery-photo-edit-form input,
.gallery-photo-edit-form textarea {
  width: 100%;
  min-width: 0;
  padding: 10px 12px;
  border: 1px solid #dbe4d8;
  border-radius: 9px;
  color: #46584b;
  background: #fff;
  font: inherit;
}

.gallery-image-hint {
  font-size: 12px;
  font-weight: 400;
}

.gallery-image-actions {
  display: flex;
  gap: 9px;
}

.gallery-secondary-button,
.gallery-form-actions button,
.gallery-image-actions button {
  flex: 0 0 auto;
}

.gallery-file-input {
  display: none;
}

.gallery-image-preview {
  width: min(100%, 340px);
  max-height: 220px;
  border-radius: 10px;
  object-fit: cover;
}

.gallery-video-preview {
  width: 100%;
  max-height: 260px;
  border-radius: 10px;
  background: #0b1a10;
}

.gallery-form-actions {
  display: flex;
  justify-content: flex-end;
}

.gallery-form-actions button {
  border-color: #34784c;
  color: #fff;
  background: #34784c;
  font-weight: 700;
}

.gallery-form-actions button:disabled,
.gallery-card-actions button:disabled,
.gallery-secondary-button:disabled {
  cursor: not-allowed;
  opacity: 0.6;
}

.gallery-existing-heading {
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 14px;
  margin-bottom: 15px;
}

.gallery-existing-heading > span {
  color: #738276;
  font-size: 13px;
}

.gallery-state {
  padding: 24px;
  color: #738276;
  text-align: center;
}

.gallery-error {
  color: #a94037;
}

.gallery-photo-grid {
  display: grid;
  grid-template-columns: repeat(auto-fill, minmax(min(100%, 280px), 1fr));
  gap: 16px;
}

.gallery-photo-image {
  display: block;
  width: 100%;
  aspect-ratio: 4 / 3;
  object-fit: cover;
}

.gallery-photo-copy {
  padding: 16px 18px 18px;
}

.gallery-photo-copy h3,
.gallery-photo-edit-form h3 {
  margin: 0 0 8px;
  color: #203b2b;
  font-size: 18px;
}

.gallery-photo-copy p {
  min-height: 44px;
  margin: 0;
  color: #66776c;
  font-size: 13px;
  line-height: 1.7;
  white-space: pre-wrap;
}

.gallery-photo-edit-form {
  display: grid;
  gap: 14px;
  padding: 18px;
}

@media (max-width: 520px) {
  .gallery-image-actions {
    flex-direction: column;
  }
}
</style>
