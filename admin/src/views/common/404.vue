<template>
  <div class="nf-not-found-page site-wrapper site-page--not-found">
    <div class="nf-not-found-page__bg">
      <span class="nf-not-found-page__orb nf-not-found-page__orb--1"></span>
      <span class="nf-not-found-page__orb nf-not-found-page__orb--2"></span>
    </div>
    <div class="nf-not-found-page__container">
      <div class="nf-not-found-card">
        <span class="nf-not-found-card__badge">404</span>
        <div class="nf-not-found-card__code">404</div>
        <p class="nf-not-found-card__desc">抱歉！您访问的页面<em>失联</em>啦 ...</p>
        <div class="nf-not-found-card__actions">
          <el-button class="nf-not-found-btn-back" @click="$router.go(-1)">返回上一页</el-button>
          <el-button type="primary" class="nf-not-found-btn-home" @click="$router.push({ name: 'home' })">进入首页</el-button>
        </div>
      </div>
    </div>
  </div>
</template>

<script>
  export default {
  }
</script>

<style lang="scss" scoped>
.nf-not-found-page {
  position: fixed;
  inset: 0;
  display: flex;
  align-items: center;
  justify-content: center;
  overflow: hidden;
  background: var(--nf-page-bg, #f4f6fa);
}

.nf-not-found-page__bg {
  position: absolute;
  inset: 0;
  background:
    radial-gradient(ellipse 70% 55% at 15% 25%, rgba(255, 86, 182, 0.12), transparent 60%),
    radial-gradient(ellipse 60% 45% at 85% 75%, rgba(255, 35, 160, 0.08), transparent 55%),
    var(--nf-page-bg, #f4f6fa);
  z-index: 0;
  overflow: hidden;
}

.nf-not-found-page__orb {
  position: absolute;
  border-radius: 50%;
  pointer-events: none;
}

.nf-not-found-page__orb--1 {
  width: 280px;
  height: 280px;
  top: -60px;
  right: 12%;
  background: radial-gradient(circle, rgba(255, 86, 182, 0.1) 0%, transparent 70%);
  animation: nf-not-found-float 7s ease-in-out infinite;
}

.nf-not-found-page__orb--2 {
  width: 200px;
  height: 200px;
  bottom: 10%;
  left: 8%;
  background: radial-gradient(circle, rgba(255, 147, 208, 0.12) 0%, transparent 70%);
  animation: nf-not-found-float 9s ease-in-out infinite reverse;
}

@keyframes nf-not-found-float {
  0%, 100% { transform: translateY(0); }
  50% { transform: translateY(-12px); }
}

.nf-not-found-page__container {
  position: relative;
  z-index: 1;
  width: 100%;
  max-width: 480px;
  padding: 16px;
}

.nf-not-found-card {
  background: var(--nf-card-bg, #fff);
  border: 1px solid var(--nf-border, #e8eaed);
  border-radius: 10px;
  box-shadow: var(--nf-shadow-card, 0 1px 4px rgba(0, 0, 0, 0.06));
  padding: 32px 28px 28px;
  text-align: center;
  border-bottom: 3px solid var(--nf-brand, #ff56b6);
}

.nf-not-found-card__badge {
  display: inline-flex;
  padding: 2px 10px;
  font-size: 12px;
  color: var(--nf-brand, #ff56b6);
  background: var(--nf-brand-lite, #ffebf6);
  border-radius: 6px;
  margin-bottom: 12px;
}

.nf-not-found-card__code {
  margin: 0 0 8px;
  font-size: 72px;
  font-weight: 700;
  line-height: 1;
  letter-spacing: 2px;
  color: var(--nf-brand, #ff56b6);
}

.nf-not-found-card__desc {
  margin: 0 0 24px;
  font-size: 15px;
  line-height: 1.6;
  color: var(--nf-text-secondary, #909399);

  > em {
    font-style: normal;
    color: var(--nf-brand-deep, #ff23a0);
    font-weight: 500;
  }
}

.nf-not-found-card__actions {
  display: flex;
  align-items: center;
  justify-content: center;
  flex-wrap: wrap;
  gap: 12px;
}

.nf-not-found-btn-back.el-button {
  min-width: 120px;
  border-color: var(--nf-border, #e8eaed);
  color: var(--nf-text-regular, #303133);
  background-color: #fff;

  &:hover,
  &:focus {
    color: var(--nf-brand, #ff56b6);
    border-color: var(--nf-brand, #ff56b6);
    background-color: var(--nf-brand-lite, #ffebf6);
  }
}

.nf-not-found-btn-home.el-button--primary {
  min-width: 120px;
  background-color: var(--nf-brand, #ff56b6) !important;
  border-color: var(--nf-brand, #ff56b6) !important;
  color: #fff !important;

  &:hover,
  &:focus {
    background-color: var(--nf-brand-deep, #ff23a0) !important;
    border-color: var(--nf-brand-deep, #ff23a0) !important;
    color: #fff !important;
  }
}

@media (max-width: 480px) {
  .nf-not-found-card {
    padding: 24px 20px 20px;
  }

  .nf-not-found-card__code {
    font-size: 56px;
  }

  .nf-not-found-card__actions {
    flex-direction: column;
    width: 100%;
  }

  .nf-not-found-btn-back.el-button,
  .nf-not-found-btn-home.el-button--primary {
    width: 100%;
    margin-left: 0;
  }
}
</style>
