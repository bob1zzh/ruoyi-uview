<template>
  <section class="video-hero">
    <video class="hero-video" autoplay muted loop playsinline>
      <source
        src="https://d8j0ntlcm91z4.cloudfront.net/user_38xzZboKViGWJOttwIXH07lWA1P/hf_20260622_204221_5339e40b-e73d-4ab0-9c65-79c18c66fd50.mp4"
        type="video/mp4"
      />
    </video>

    <div class="hero-content">
      <div class="hero-top">
        <p class="hero-badge">Brand &amp; Visual Storytelling</p>
        <h1 class="hero-title">
          <template v-for="(line, index) in heroTitleLines" :key="`${line}-${index}`">
            {{ line }}
            <br v-if="index < heroTitleLines.length - 1" />
          </template>
        </h1>
      </div>

      <div class="hero-bottom">
        <p class="hero-description">
          Turning vision into reality through craft, motion, and an endless pursuit of beauty.
        </p>
      </div>
    </div>
  </section>
</template>

<script setup lang="ts">
const heroTitle = import.meta.env.VITE_APP_HERO_TITLE || import.meta.env.VITE_APP_TITLE || 'myTempProject'
const heroTitleLines = heroTitle.split('\n').filter(Boolean)
</script>

<style lang="scss" scoped>
.video-hero {
  position: relative;
  width: 100%;
  height: 100%;
  overflow: hidden;
  background: #000;
  font-family: 'Geist', sans-serif;
}

.video-hero::after {
  content: '';
  position: absolute;
  inset: 0;
  background:
    linear-gradient(90deg, rgba(0, 0, 0, 0.78) 0%, rgba(0, 0, 0, 0.46) 42%, rgba(0, 0, 0, 0.28) 100%),
    linear-gradient(180deg, rgba(0, 0, 0, 0.1) 0%, rgba(0, 0, 0, 0.32) 100%);
  pointer-events: none;
}

.hero-video {
  position: absolute;
  inset: 0;
  width: 100%;
  height: 100%;
  object-fit: cover;
  object-position: 70% center;
}

.hero-content {
  position: relative;
  z-index: 1;
  display: flex;
  flex-direction: column;
  justify-content: space-between;
  height: 100%;
  padding: 48px 24px 40px;
}

.hero-top {
  max-width: 768px;
}

.hero-bottom {
  max-width: 680px;
}

.hero-badge {
  margin: 0 0 16px;
  color: rgba(255, 255, 255, 0.9);
  font-size: 12px;
  line-height: 1.5;
  letter-spacing: 0.01em;
  animation: fadeSlideUp 0.8s ease 0.2s both;
}

.hero-title {
  margin: 0;
  color: #fff;
  font-size: 30px;
  font-weight: 500;
  line-height: 1.1;
  letter-spacing: -0.04em;
  animation: fadeSlideUp 0.8s ease 0.4s both;
}

.hero-description {
  max-width: 340px;
  margin: 0;
  color: rgba(255, 255, 255, 0.6);
  font-size: 14px;
  line-height: 1.7;
  animation: fadeSlideUp 0.8s ease 0.7s both;
}

@keyframes fadeSlideUp {
  from {
    opacity: 0;
    transform: translateY(24px);
  }

  to {
    opacity: 1;
    transform: translateY(0);
  }
}

@media (min-width: 640px) {
  .hero-content {
    padding: 64px 24px 48px;
  }

  .hero-badge {
    margin-bottom: 24px;
    font-size: 14px;
  }

  .hero-title {
    font-size: 48px;
  }

  .hero-description {
    max-width: 512px;
    font-size: 16px;
  }
}

@media (min-width: 768px) {
  .hero-content {
    padding: 80px 48px 64px;
  }

  .hero-title {
    font-size: 60px;
  }

  .hero-description {
    font-size: 18px;
  }
}

@media (min-width: 1200px) {
  .hero-content {
    padding-left: 64px;
    padding-right: 64px;
  }

  .hero-title {
    font-size: 72px;
  }
}
</style>
