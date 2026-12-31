<script setup>
import { onMounted, onUnmounted } from 'vue'

defineProps({
  image: { type: Object, default: null }
})
const emit = defineEmits(['close'])

function handleKeydown(event) {
  if (event.key === 'Escape') {
    emit('close')
  }
}

onMounted(() => window.addEventListener('keydown', handleKeydown))
onUnmounted(() => window.removeEventListener('keydown', handleKeydown))
</script>

<template>
  <div
    v-if="image"
    class="image-lightbox"
    role="dialog"
    aria-modal="true"
    aria-label="查看大图"
    @click.self="emit('close')"
  >
    <button class="image-lightbox-close" type="button" aria-label="关闭大图" @click="emit('close')">×</button>
    <figure class="image-lightbox-figure">
      <video
        v-if="image.video"
        :src="image.video"
        controls
        autoplay
        class="image-lightbox-video"
      ></video>
      <img v-else :src="image.src" :alt="image.alt || image.title || '图集大图'" />
      <figcaption v-if="image.title">
        <strong>{{ image.title }}</strong>
        <span v-if="image.description">{{ image.description }}</span>
      </figcaption>
    </figure>
  </div>
</template>

<style scoped>
.image-lightbox {
  position: fixed;
  inset: 0;
  z-index: 200;
  display: grid;
  place-items: center;
  padding: 24px;
  background: rgba(9, 20, 13, 0.88);
}

.image-lightbox-close {
  position: absolute;
  top: 18px;
  right: 20px;
  width: 44px;
  height: 44px;
  border: 1px solid rgba(255, 255, 255, 0.5);
  border-radius: 50%;
  color: #fff;
  background: rgba(0, 0, 0, 0.35);
  cursor: pointer;
  font-size: 26px;
  line-height: 1;
}

.image-lightbox-close:hover {
  background: rgba(0, 0, 0, 0.6);
}

.image-lightbox-figure {
  max-width: min(1100px, 94vw);
  max-height: 88vh;
  margin: 0;
  overflow: auto;
  border-radius: 12px;
  background: #14251a;
}

.image-lightbox-figure img {
  display: block;
  max-width: 100%;
  max-height: 76vh;
  margin: 0 auto;
  object-fit: contain;
}

.image-lightbox-video {
  display: block;
  max-width: 100%;
  max-height: 76vh;
  margin: 0 auto;
  background: #000;
}

.image-lightbox-figure figcaption {
  display: grid;
  gap: 4px;
  padding: 14px 18px 16px;
  color: #dfe9d9;
  font-size: 14px;
}

.image-lightbox-figure strong {
  color: #fff;
  font-size: 16px;
}
</style>
