<script setup>
import { computed, onMounted, onUnmounted, ref, watch } from 'vue'

const props = defineProps({
  slides: {
    type: Array,
    required: true
  },
  label: {
    type: String,
    default: '内容推荐'
  },
  eyebrow: {
    type: String,
    default: '椒点 · 农业合作社服务平台'
  }
})

const activeIndex = ref(0)
const activeSlide = computed(() => props.slides[activeIndex.value] || null)
let autoplayTimer

function showSlide(index) {
  if (!props.slides.length) return
  activeIndex.value = (index + props.slides.length) % props.slides.length
}

function stopAutoplay() {
  if (autoplayTimer) {
    clearInterval(autoplayTimer)
    autoplayTimer = undefined
  }
}

function startAutoplay() {
  stopAutoplay()
  if (props.slides.length > 1) {
    autoplayTimer = setInterval(() => showSlide(activeIndex.value + 1), 5000)
  }
}

function selectSlide(index) {
  showSlide(index)
  startAutoplay()
}

function handleFocusOut(event) {
  if (!event.currentTarget.contains(event.relatedTarget)) {
    startAutoplay()
  }
}

watch(() => props.slides.length, (length) => {
  activeIndex.value = length ? activeIndex.value % length : 0
  startAutoplay()
})

onMounted(startAutoplay)
onUnmounted(stopAutoplay)
</script>

<template>
  <section
    v-if="activeSlide"
    class="home-hero content-carousel"
    aria-roledescription="轮播图"
    :aria-label="label"
    @mouseenter="stopAutoplay"
    @mouseleave="startAutoplay"
    @focusin="stopAutoplay"
    @focusout="handleFocusOut"
  >
    <Transition name="home-banner-image" mode="out-in">
      <img
        :key="activeSlide.id"
        class="home-hero-image"
        :src="activeSlide.image"
        :alt="activeSlide.alt || ''"
        :style="{ objectPosition: activeSlide.imagePosition || 'center' }"
      />
    </Transition>
    <div class="home-hero-shade"></div>
    <div class="home-hero-copy" aria-live="polite">
      <Transition name="home-banner-copy" mode="out-in">
        <div :key="activeSlide.id" class="home-hero-copy-content">
          <p class="home-eyebrow"><span></span>{{ eyebrow }}</p>
          <h2>{{ activeSlide.title }}</h2>
          <p class="home-lead">{{ activeSlide.description }}</p>
          <router-link class="home-primary" :to="activeSlide.href">
            {{ activeSlide.buttonText }} <span>→</span>
          </router-link>
        </div>
      </Transition>
    </div>
    <template v-if="slides.length > 1">
      <button
        class="home-banner-arrow home-banner-previous"
        type="button"
        aria-label="上一张轮播图"
        @click="selectSlide(activeIndex - 1)"
      ><span aria-hidden="true">‹</span></button>
      <button
        class="home-banner-arrow home-banner-next"
        type="button"
        aria-label="下一张轮播图"
        @click="selectSlide(activeIndex + 1)"
      ><span aria-hidden="true">›</span></button>
      <div class="home-banner-indicators" aria-label="选择轮播图">
        <button
          v-for="(slide, index) in slides"
          :key="slide.id"
          type="button"
          :class="{ active: index === activeIndex }"
          :aria-label="`第 ${index + 1} 张：${slide.title}`"
          :aria-current="index === activeIndex ? 'true' : undefined"
          @click="selectSlide(index)"
        ></button>
      </div>
      <div class="home-banner-count" aria-hidden="true">
        <span>{{ String(activeIndex + 1).padStart(2, '0') }}</span>
        <i></i>
        {{ String(slides.length).padStart(2, '0') }}
      </div>
    </template>
  </section>
</template>

<style scoped>
.content-carousel {
  width: 100%;
  min-height: clamp(300px, 32vw, 440px);
  margin: 0 0 28px;
  padding: 42px clamp(68px, 8vw, 110px);
  border-radius: 18px;
}

.content-carousel .home-hero-copy {
  width: min(680px, 78%);
  margin-left: 0;
}

.content-carousel h2 {
  max-width: 660px;
  margin: 0;
  color: #fff;
  font-size: clamp(34px, 4.8vw, 58px);
  font-weight: 760;
  letter-spacing: -0.055em;
  line-height: 1.3;
  text-shadow: 0 3px 18px rgba(0, 0, 0, 0.2);
}

@media (max-width: 760px) {
  .content-carousel {
    min-height: 330px;
    padding: 40px 50px 68px;
    border-radius: 14px;
  }

  .content-carousel .home-hero-copy {
    width: 100%;
  }

  .content-carousel h2 {
    font-size: clamp(30px, 7vw, 42px);
  }
}
</style>
