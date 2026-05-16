<template>
  <div class="login-page">
    <!-- ========== 左侧: 3D视觉区域 (60%) ========== -->
    <div class="visual-panel">
      <div class="light-rays"></div>
      <div class="ambient-light"></div>

      <div class="shapes-layer">
        <div class="shape sphere sphere-lg"></div>
        <div class="shape sphere sphere-md"></div>
        <div class="shape sphere sphere-sm"></div>
        <div class="shape cylinder cyl-1"></div>
        <div class="shape cube cube-1"></div>
        <div class="shape cube cube-2"></div>
        <div class="shape pyramid pyr-1"></div>
        <div class="shape ring ring-1"></div>
        <div class="shape pill pill-1"></div>
        <div class="shape shadow-dot sd-1"></div>
        <div class="shape shadow-dot sd-2"></div>
        <div class="shape shadow-dot sd-3"></div>
      </div>

      <div class="particles">
        <div class="particle p1"></div>
        <div class="particle p2"></div>
        <div class="particle p3"></div>
        <div class="particle p4"></div>
        <div class="particle p5"></div>
        <div class="particle p6"></div>
      </div>

      <div class="visual-content">
        <div class="brand-icon">
          <svg viewBox="0 0 48 48" fill="none" xmlns="http://www.w3.org/2000/svg">
            <rect x="4" y="8" width="40" height="32" rx="4" stroke="currentColor" stroke-width="2" fill="none"/>
            <path d="M4 18h40" stroke="currentColor" stroke-width="1.5"/>
            <circle cx="14" cy="13" r="1.5" fill="currentColor"/>
            <circle cx="20" cy="13" r="1.5" fill="currentColor"/>
            <circle cx="26" cy="13" r="1.5" fill="currentColor"/>
            <rect x="10" y="24" width="12" height="1.5" rx="0.75" fill="currentColor" opacity="0.5"/>
            <rect x="10" y="29" width="18" height="1.5" rx="0.75" fill="currentColor" opacity="0.5"/>
            <rect x="10" y="34" width="8" height="1.5" rx="0.75" fill="currentColor" opacity="0.3"/>
          </svg>
        </div>
        <h1 class="visual-title">ProjMaster 项目大师</h1>
        <p class="visual-subtitle">高效协作，规范管控</p>
        <div class="visual-features">
          <div class="v-feature" style="animation-delay: 0.4s">全流程项目生命周期管理</div>
          <div class="v-feature" style="animation-delay: 0.55s">WBS 任务分解与进度追踪</div>
          <div class="v-feature" style="animation-delay: 0.7s">团队即时沟通与文件共享</div>
        </div>
      </div>
    </div>

    <!-- ========== 右侧: 登录表单 (40%) ========== -->
    <div class="form-panel">
      <div class="form-inner" :class="{ 'shake': shakeError }">
        <!-- 标题组: 渐入 1 -->
        <div class="form-header" style="animation-delay: 0.3s">
          <h2 class="form-title">欢迎登录</h2>
          <p class="form-subtitle">登录您的账号以继续使用系统</p>
        </div>

        <el-form
          ref="formRef"
          :model="loginForm"
          :rules="rules"
          size="large"
          class="login-form"
          @keyup.enter="handleLogin"
        >
          <!-- 用户名: 渐入 2 -->
          <el-form-item prop="username" style="animation-delay: 0.45s">
            <el-input
              v-model="loginForm.username"
              placeholder="请输入用户名"
              :prefix-icon="User"
            />
          </el-form-item>

          <!-- 密码: 渐入 3 -->
          <el-form-item prop="password" style="animation-delay: 0.6s">
            <el-input
              v-model="loginForm.password"
              type="password"
              show-password
              placeholder="请输入密码"
              :prefix-icon="Lock"
            />
          </el-form-item>

          <!-- 按钮: 渐入 4 -->
          <el-form-item class="btn-item" style="animation-delay: 0.75s">
            <el-button
              type="primary"
              :loading="loading"
              class="login-btn"
              @click="handleLogin"
            >
              <span v-if="!loading">登 录</span>
            </el-button>
          </el-form-item>
        </el-form>
      </div>

      <p class="form-footer">Software Project Management System v1.0</p>
    </div>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { useUserStore } from '@/store/user'
import { User, Lock } from '@element-plus/icons-vue'
import { ElMessage } from 'element-plus'

const router = useRouter()
const userStore = useUserStore()
const formRef = ref(null)
const loading = ref(false)
const shakeError = ref(false)

const loginForm = reactive({
  username: '',
  password: ''
})

const rules = {
  username: [{ required: true, message: '请输入用户名', trigger: 'blur' }],
  password: [{ required: true, message: '请输入密码', trigger: 'blur' }]
}

const triggerShake = () => {
  shakeError.value = true
  setTimeout(() => { shakeError.value = false }, 600)
}

const handleLogin = async () => {
  const valid = await formRef.value.validate().catch(() => false)
  if (!valid) return
  loading.value = true
  try {
    await userStore.login(loginForm)
    ElMessage.success('登录成功')
    router.push('/dashboard')
  } catch (e) {
    triggerShake()
  } finally {
    loading.value = false
  }
}

onMounted(() => {
  if (userStore.isLoggedIn) {
    router.push('/dashboard')
  }
})
</script>

<style scoped>
/* ============================================================
   页面布局
   ============================================================ */
.login-page {
  display: flex;
  height: 100vh;
  width: 100%;
  overflow: hidden;
}

/* ============================================================
   左侧: 视觉面板 (60%)
   ============================================================ */
.visual-panel {
  flex: 6;
  position: relative;
  background: linear-gradient(160deg,
    #f5f3f0 0%,
    #f0eeeb 15%,
    #eae9e7 35%,
    #e8e8ea 50%,
    #ebe9ec 65%,
    #f0eeeb 80%,
    #f5f3f0 100%
  );
  display: flex;
  align-items: center;
  justify-content: center;
  overflow: hidden;
  min-width: 0;
}

.light-rays {
  position: absolute;
  inset: 0;
  background:
    conic-gradient(
      from 215deg at 30% 25%,
      rgba(255,255,255,0.9) 0deg,
      rgba(255,255,255,0.4) 8deg,
      rgba(255,255,255,0.05) 20deg,
      transparent 45deg
    ),
    conic-gradient(
      from 200deg at 28% 22%,
      rgba(220,225,240,0.5) 0deg,
      transparent 15deg
    );
  pointer-events: none;
}

.ambient-light {
  position: absolute;
  top: -40%;
  right: -20%;
  width: 80%;
  height: 120%;
  background: radial-gradient(
    ellipse at 60% 40%,
    rgba(180,190,220,0.35) 0%,
    rgba(170,180,210,0.15) 30%,
    transparent 70%
  );
  pointer-events: none;
}

/* -- 3D 图形 -- */
.shapes-layer {
  position: absolute;
  inset: 0;
  pointer-events: none;
}

.shape { position: absolute; }

.sphere { border-radius: 50%; }

.sphere-lg {
  width: 210px; height: 210px; top: 8%; left: 12%;
  background: radial-gradient(circle at 35% 30%, #ffffff 0%, #f5f4f2 20%, #dcdad6 60%, #c8c5c0 100%);
  box-shadow: inset 0 -8px 24px rgba(140,135,130,0.2), 8px 12px 32px rgba(120,115,110,0.12), 20px 25px 60px rgba(120,115,110,0.06);
  animation: floatMain 14s ease-in-out infinite;
}

.sphere-md {
  width: 90px; height: 90px; top: 55%; left: 60%;
  background: radial-gradient(circle at 38% 32%, #ffffff 0%, #f2f0ee 25%, #e0ddda 65%, #d0cdc9 100%);
  box-shadow: inset 0 -3px 10px rgba(140,135,130,0.15), 4px 6px 18px rgba(120,115,110,0.1);
  animation: floatSub 11s ease-in-out infinite 2s;
}

.sphere-sm {
  width: 40px; height: 40px; top: 25%; left: 72%;
  background: radial-gradient(circle at 35% 30%, #fff, #e8e6e3 70%, #d5d2ce 100%);
  box-shadow: 2px 3px 10px rgba(120,115,110,0.1);
  animation: floatSub 9s ease-in-out infinite 1s;
}

.cyl-1 {
  width: 70px; height: 130px; top: 35%; left: 8%; border-radius: 35px;
  background: linear-gradient(180deg, #ffffff 0%, #f0eeec 15%, #e5e2df 40%, #d8d5d1 70%, #cac7c3 100%);
  box-shadow: inset 8px 0 16px rgba(255,255,255,0.5), inset -4px 0 12px rgba(140,135,130,0.12), 6px 8px 20px rgba(120,115,110,0.1);
  animation: floatMain 16s ease-in-out infinite 3s;
}

.cube { border-radius: 18px; }

.cube-1 {
  width: 110px; height: 110px; top: 5%; left: 48%;
  background: linear-gradient(135deg, #ffffff 0%, #f3f1ef 25%, #e5e3df 55%, #d5d2ce 100%);
  box-shadow: inset 4px 4px 12px rgba(255,255,255,0.4), 6px 8px 22px rgba(120,115,110,0.1);
  transform: rotate(8deg);
  animation: floatSub 13s ease-in-out infinite 4s;
}

.cube-2 {
  width: 50px; height: 50px; top: 65%; left: 45%; border-radius: 14px;
  background: linear-gradient(145deg, #fff 0%, #eae8e5 50%, #ddd9d5 100%);
  box-shadow: inset 2px 2px 6px rgba(255,255,255,0.5), 4px 5px 14px rgba(120,115,110,0.08);
  transform: rotate(-12deg);
  animation: floatSub 10s ease-in-out infinite 6s;
}

.pyr-1 {
  width: 0; height: 0;
  border-left: 40px solid transparent;
  border-right: 40px solid transparent;
  border-bottom: 70px solid #e0ddd9;
  background: transparent;
  filter: drop-shadow(4px 6px 10px rgba(120,115,110,0.1));
  top: 15%; left: 33%;
  animation: floatSub 12s ease-in-out infinite 5s;
}

.ring-1 {
  width: 80px; height: 80px; top: 50%; left: 75%;
  border: 3px solid rgba(180,175,170,0.3);
  border-radius: 50%;
  background: transparent;
  animation: floatSub 8s ease-in-out infinite 3s;
}

.pill-1 {
  width: 100px; height: 28px; top: 72%; left: 15%; border-radius: 20px;
  background: linear-gradient(180deg, #f5f3f0 0%, #e5e2df 50%, #d5d2ce 100%);
  box-shadow: 2px 4px 12px rgba(120,115,110,0.08);
  transform: rotate(25deg);
  animation: floatSub 11s ease-in-out infinite 7s;
}

.shadow-dot {
  width: 60px; height: 12px; border-radius: 50%;
  background: rgba(150,145,140,0.1);
}

.sd-1 { top: 80%; left: 35%; animation: dotPulse 4s ease-in-out infinite; }
.sd-2 { top: 10%; left: 65%; animation: dotPulse 5s ease-in-out infinite 1.5s; }
.sd-3 { top: 45%; left: 85%; width: 40px; height: 8px; animation: dotPulse 3.5s ease-in-out infinite 3s; }

@keyframes dotPulse {
  0%, 100% { opacity: 0.4; transform: scale(1); }
  50%      { opacity: 0.8; transform: scale(1.15); }
}

@keyframes floatMain {
  0%, 100% { transform: translate(0, 0); }
  25%      { transform: translate(8px, -12px); }
  50%      { transform: translate(-4px, -6px); }
  75%      { transform: translate(-10px, 4px); }
}

@keyframes floatSub {
  0%, 100% { transform: translate(0, 0); }
  30%      { transform: translate(-6px, -8px); }
  60%      { transform: translate(5px, 3px); }
}

/* -- 粒子 -- */
.particles {
  position: absolute;
  inset: 0;
  pointer-events: none;
}

.particle {
  position: absolute;
  border-radius: 50%;
  background: rgba(160,165,180,0.5);
}

.p1 { width: 3px; height: 3px; top: 30%; left: 25%; animation: particleDrift 14s linear infinite; }
.p2 { width: 2px; height: 2px; top: 40%; left: 70%; animation: particleDrift 18s linear infinite 3s; }
.p3 { width: 3px; height: 3px; top: 60%; left: 40%; animation: particleDrift 16s linear infinite 5s; }
.p4 { width: 2px; height: 2px; top: 20%; left: 80%; animation: particleDrift 20s linear infinite 2s; }
.p5 { width: 2px; height: 2px; top: 70%; left: 55%; animation: particleDrift 15s linear infinite 7s; }
.p6 { width: 3px; height: 3px; top: 80%; left: 20%; animation: particleDrift 19s linear infinite 4s; }

@keyframes particleDrift {
  0%   { transform: translate(0, 0); opacity: 0; }
  10%  { opacity: 0.7; }
  90%  { opacity: 0.7; }
  100% { transform: translate(40px, -50px); opacity: 0; }
}

/* -- 品牌内容 -- */
.visual-content {
  position: relative;
  z-index: 2;
  text-align: center;
  padding: 60px;
  animation: contentIn 1s cubic-bezier(0.16, 1, 0.3, 1);
}

@keyframes contentIn {
  from { opacity: 0; transform: translateY(24px); }
  to   { opacity: 1; transform: translateY(0); }
}

.brand-icon {
  width: 64px; height: 64px;
  margin: 0 auto 28px;
  color: rgba(60,60,70,0.7);
}

.brand-icon svg { width: 100%; height: 100%; }

.visual-title {
  font-size: 34px;
  font-weight: 700;
  color: #2c2c33;
  letter-spacing: 4px;
  margin: 0 0 14px;
  line-height: 1.3;
}

.visual-subtitle {
  font-size: 17px;
  color: rgba(60,60,70,0.5);
  letter-spacing: 8px;
  margin: 0 0 44px;
  font-weight: 300;
}

.visual-features {
  display: flex;
  flex-direction: column;
  gap: 14px;
  align-items: center;
}

.v-feature {
  font-size: 14px;
  color: rgba(60,60,70,0.45);
  letter-spacing: 1px;
  animation: contentIn 0.6s cubic-bezier(0.16, 1, 0.3, 1) both;
}

/* ============================================================
   右侧: 表单面板 (40%)
   ============================================================ */
.form-panel {
  flex: 4;
  position: relative;
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  /* 背景无缝融合 —— 无白色块 */
  background: linear-gradient(175deg, #efeeec 0%, #ebeae8 30%, #eeedeb 100%);
  min-width: 440px;
}

/*
   无卡片包裹 —— 表单直接放置在面板背景上。
   通过内边距提供充足的空间。
*/
.form-inner {
  width: 380px;
  padding: 0;
}

.form-inner.shake {
  animation: shake 0.5s ease-in-out;
}

@keyframes shake {
  0%, 100% { transform: translateX(0); }
  10%, 50%, 90% { transform: translateX(-5px); }
  30%, 70% { transform: translateX(5px); }
}

/* -- 表单头部 (顺序渐入) -- */
.form-header {
  animation: fadeInItem 0.6s ease-out both;
}

.form-title {
  font-size: 28px;
  font-weight: 700;
  color: #1d2129;
  margin: 0 0 10px;
  letter-spacing: 1px;
}

.form-subtitle {
  font-size: 14px;
  color: #999;
  margin: 0 0 44px;
}

/* 表单项目的顺序渐入 */
.login-form :deep(.el-form-item) {
  animation: fadeInItem 0.6s ease-out both;
}

@keyframes fadeInItem {
  from { opacity: 0; transform: translateY(10px); }
  to   { opacity: 1; transform: translateY(0); }
}

/* ============================================================
   输入框: 下划线样式 (无边框)
   ============================================================ */
.login-form :deep(.el-input .el-input__wrapper) {
  border-radius: 0;
  box-shadow: none;
  border-bottom: 1px solid #d5d2ce;
  padding: 2px 0 8px;
  height: auto;
  background: transparent;
  transition: border-color 0.3s, transform 0.25s;
}

.login-form :deep(.el-input .el-input__wrapper:hover) {
  border-bottom-color: #b8b4af;
}

.login-form :deep(.el-input.is-focus .el-input__wrapper) {
  box-shadow: none;
  border-bottom: 1.5px solid #165DFF;
  transform: translateY(-2px);
}

.login-form :deep(.el-input .el-input__inner) {
  font-size: 14px;
  color: #1d2129;
  line-height: 1.6;
  padding-left: 6px;
}

.login-form :deep(.el-input .el-input__inner::placeholder) {
  color: #c0bdb8;
}

/* 前缀图标: 更大间距, 简洁外观 */
.login-form :deep(.el-input .el-input__prefix) {
  color: #c0bdb8;
  transition: color 0.3s;
  margin-right: 4px;
}

.login-form :deep(.el-input.is-focus .el-input__prefix) {
  color: #165DFF;
}

/* 表单项间距 */
.login-form :deep(.el-form-item) {
  margin-bottom: 28px;
}

.login-form :deep(.el-form-item__error) {
  font-size: 12px;
  padding-top: 6px;
  color: #e05050;
}

.btn-item {
  margin-top: 12px;
}

/* ============================================================
   登录按钮: 简洁, 无光晕, 圆角, 更大
   ============================================================ */
.login-btn {
  width: 100%;
  height: 50px;
  border-radius: 10px;
  font-size: 16px;
  font-weight: 500;
  letter-spacing: 8px;
  background: #165DFF;
  border-color: #165DFF;
  box-shadow: none;
  transition: background 0.25s, border-color 0.25s, opacity 0.2s;
}

.login-btn:hover {
  background: #0e4cd9;
  border-color: #0e4cd9;
  font-weight: 700;
}

.login-btn:active {
  opacity: 0.85;
}

.login-btn.is-loading {
  opacity: 0.8;
}

/* -- 页脚 -- */
.form-footer {
  position: absolute;
  bottom: 36px;
  font-size: 11px;
  color: #c5c2be;
  letter-spacing: 1px;
}

/* ============================================================
   响应式
   ============================================================ */
@media (max-width: 900px) {
  .visual-panel {
    display: none;
  }

  .form-panel {
    flex: 1;
    min-width: unset;
    padding: 40px 20px;
    background: linear-gradient(175deg, #edebe8 0%, #e8e6e3 100%);
  }

  .form-inner {
    width: 100%;
    max-width: 380px;
  }

  .form-footer {
    position: static;
    margin-top: 32px;
  }
}
</style>
