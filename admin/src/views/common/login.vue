<template>
	<div class="login-page site-wrapper site-page--login">
		<!-- 柔光背景层 -->
		<div class="login-page__backdrop">
			<span class="login-page__blob login-page__blob--1"></span>
			<span class="login-page__blob login-page__blob--2"></span>
			<span class="login-page__blob login-page__blob--3"></span>
			<span class="login-page__ring login-page__ring--1"></span>
			<span class="login-page__ring login-page__ring--2"></span>
		</div>

		<!-- ============ 居中登录卡片 ============ -->
		<main class="login-page__stage">
			<div class="login-page__card">
				<!-- 顶部品牌 -->
				<div class="login-page__brand">
					<div class="login-page__brand-logo">
						<img src="~@/assets/img/avatar.png" alt="logo">
					</div>
					<div class="login-page__brand-text">
						<span class="login-page__brand-name">MAXBRO<span>·</span>ADMIN</span>
						<span class="login-page__brand-tag">Global Video Social Platform</span>
					</div>
					<div class="login-page__status">
						<span class="login-page__dot"></span>
						<span>online</span>
					</div>
				</div>

				<!-- 标题区 -->
				<div class="login-page__head">
					<h2 class="login-page__title">欢迎回来 👋</h2>
					<p class="login-page__subtitle">登录至 MAXBRO 管理控制台，开启全球视频社交运营之旅</p>
				</div>

				<!-- 表单：前缀用内联 SVG，不依赖 element-icons 字体（线上字体常加载失败导致图标空白） -->
			<el-form :model="dataForm" :rules="dataRule" ref="dataForm" @keyup.enter.native="dataFormSubmit()"
				status-icon class="login-page__form">
				<el-form-item prop="userName" label="帐号">
					<el-input v-model="dataForm.userName" placeholder="请输入帐号" clearable>
						<svg slot="prefix" class="login-affix-icon" viewBox="0 0 24 24" aria-hidden="true">
							<path d="M12 12a4.5 4.5 0 1 0-4.5-4.5A4.5 4.5 0 0 0 12 12zm0 2.25c-3.6 0-6.75 1.8-6.75 4.125V20h13.5v-1.625C18.75 16.05 15.6 14.25 12 14.25z"/>
						</svg>
					</el-input>
				</el-form-item>
				<el-form-item prop="password" label="密码">
					<el-input v-model="dataForm.password" type="password" placeholder="请输入密码" show-password>
						<svg slot="prefix" class="login-affix-icon" viewBox="0 0 24 24" aria-hidden="true">
							<path d="M17.25 10.5h-.75V8.25a4.5 4.5 0 1 0-9 0V10.5h-.75A1.5 1.5 0 0 0 5.25 12v6.75A1.5 1.5 0 0 0 6.75 20.25h10.5a1.5 1.5 0 0 0 1.5-1.5V12a1.5 1.5 0 0 0-1.5-1.5zm-7.5-2.25a2.25 2.25 0 1 1 4.5 0V10.5h-4.5z"/>
						</svg>
					</el-input>
				</el-form-item>
				<el-form-item prop="captcha" label="验证码">
					<div class="login-captcha-row">
						<el-input v-model="dataForm.captcha" placeholder="请输入验证码" maxlength="6">
							<svg slot="prefix" class="login-affix-icon" viewBox="0 0 24 24" aria-hidden="true">
								<path d="M14.25 4.5a3.75 3.75 0 0 0-3.3 5.5L4.5 16.45V19.5h3.05l1.8-1.8.95.95 1.6-1.6-.95-.95 1.35-1.35A3.75 3.75 0 1 0 14.25 4.5zm0 2.25a1.5 1.5 0 1 1-1.5 1.5 1.5 1.5 0 0 1 1.5-1.5z"/>
							</svg>
						</el-input>
						<img class="login-captcha-img" :src="captchaPath" @click="getCaptcha()" alt="验证码" title="点击刷新验证码">
					</div>
				</el-form-item>
				<el-form-item>
					<el-button class="login-btn-submit nf-login-submit" type="primary" @click="dataFormSubmit()">
						<span>登录控制台</span>
						<svg class="login-btn-arrow" viewBox="0 0 24 24" aria-hidden="true">
							<path d="M13.5 5.25 19.5 12l-6 6.75V14.25H4.5v-4.5h9V5.25z"/>
						</svg>
					</el-button>
				</el-form-item>
			</el-form>

			<!-- 安全提示 -->
				<div class="login-page__secure">
					<svg class="login-secure-icon" viewBox="0 0 24 24" aria-hidden="true">
						<path d="M17.25 10.5h-.75V8.25a4.5 4.5 0 1 0-9 0V10.5h-.75A1.5 1.5 0 0 0 5.25 12v6.75A1.5 1.5 0 0 0 6.75 20.25h10.5a1.5 1.5 0 0 0 1.5-1.5V12a1.5 1.5 0 0 0-1.5-1.5zm-7.5-2.25a2.25 2.25 0 1 1 4.5 0V10.5h-4.5z"/>
					</svg>
					<span>账号信息加密传输 · 请妥善保管</span>
				</div>
			</div>

			<p class="login-page__footer">© 2026 MAXBRO · 码兄一对一国际交友系统</p>
		</main>
	</div>
</template>

<script>
	import {
		getUUID
	} from '@/utils'
	import { entryName } from '@/utils/httpRequest'
	export default {
		data() {
			return {
				dataForm: {
					userName: '',
					password: '',
					uuid: '',
					captcha: '',
					entryName:'',
				},
				dataRule: {
					userName: [{
						required: true,
						message: '帐号不能为空',
						trigger: 'blur'
					}],
					password: [{
						required: true,
						message: '密码不能为空',
						trigger: 'blur'
					}],
					captcha: [{
						required: true,
						message: '验证码不能为空',
						trigger: 'blur'
					}]
				},
				captchaPath: '',
				show: false,
			}
		},
		created() {
			this.entryName = entryName
			this.getCaptcha()
		},
		methods: {
			dataFormSubmit() {
				this.$refs['dataForm'].validate((valid) => {
					if (valid) {
						this.$http({
							url: this.$http.adornUrl('sys/login'),
							method: 'post',
							data: this.$http.adornData({
								'username': this.dataForm.userName,
								'password': this.dataForm.password,
								'uuid': this.dataForm.uuid,
								'captcha': this.dataForm.captcha
							})
						}).then(({
							data
						}) => {
							if (data && data.code === 0) {
								this.$cookie.set('token', data.token)
								this.$cookie.set('language', 'zh')
								this.getRouter()
							} else {
								this.getCaptcha()
								this.$message.error(data.msg)
							}
						})
					}
				})
			},
			getCaptcha() {
				this.dataForm.uuid = getUUID()
				this.captchaPath = this.$http.adornUrl(`captcha.jpg?uuid=${this.dataForm.uuid}`)
			},
			xianshi() {
				this.$http({
					url: this.$http.adornUrl('app/common/type/261'),
					method: 'get',
					data: this.$http.adornData({})
				}).then(({
					data
				}) => {
					if (data.code == 0) {
						if (data.data.value == '是') {
							this.show = true
						}
					}
				})
			},
			getRouter(userId) {
				this.$http({
					url: this.$http.adornUrl(`sys/menu/nav`),
					method: 'get',
					params: this.$http.adornData()
				}).then(({
					data
				}) => {
					if (data && data.code === 0) {
						sessionStorage.setItem('menuList', JSON.stringify(data.menuList || '[]'))
						sessionStorage.setItem('permissions', JSON.stringify(data.permissions || '[]'))
						this.$router.replace({
							name: 'home'
						})
					} else {
						sessionStorage.setItem('menuList', '[]')
						sessionStorage.setItem('permissions', '[]')
					}
				})
			},
		}
	}
</script>

<style lang="scss" scoped>
/* ============ 整体布局 ============ */
.login-page {
	position: fixed;
	inset: 0;
	display: flex;
	overflow: hidden;
	color: #2a2a3e;
	background: linear-gradient(135deg, #fff5fb 0%, #fce7f3 45%, #fdf2f8 100%);
	font-family: -apple-system, BlinkMacSystemFont, 'Segoe UI', 'PingFang SC', 'Helvetica Neue', Arial, sans-serif;
	/* 覆盖全局 .site-wrapper { min-width: 1180px }，避免登录页在窄屏横向溢出 */
	min-width: 0 !important;
	width: 100%;
	max-width: 100vw;
}

/* ============ 柔光背景层 ============ */
.login-page__backdrop {
	position: absolute;
	inset: 0;
	z-index: 0;
	pointer-events: none;
	overflow: hidden;
}

.login-page__blob {
	position: absolute;
	border-radius: 50%;
	filter: blur(70px);
	opacity: 0.55;
}

.login-page__blob--1 {
	width: 520px; height: 520px;
	top: -180px; left: -120px;
	background: radial-gradient(circle, rgba(255, 86, 182, 0.55) 0%, transparent 70%);
	animation: login-float-a 20s ease-in-out infinite;
}

.login-page__blob--2 {
	width: 460px; height: 460px;
	bottom: -160px; right: -100px;
	background: radial-gradient(circle, rgba(168, 85, 247, 0.45) 0%, transparent 70%);
	animation: login-float-b 24s ease-in-out infinite;
}

.login-page__blob--3 {
	width: 360px; height: 360px;
	top: 40%; right: 30%;
	background: radial-gradient(circle, rgba(244, 114, 182, 0.4) 0%, transparent 70%);
	animation: login-float-c 28s ease-in-out infinite;
}

@keyframes login-float-a {
	0%, 100% { transform: translate(0, 0) scale(1); }
	50% { transform: translate(50px, 30px) scale(1.1); }
}
@keyframes login-float-b {
	0%, 100% { transform: translate(0, 0) scale(1); }
	50% { transform: translate(-40px, -20px) scale(1.08); }
}
@keyframes login-float-c {
	0%, 100% { transform: translate(0, 0); }
	50% { transform: translate(-30px, 20px); }
}

.login-page__ring {
	position: absolute;
	border-radius: 50%;
	border: 1.5px dashed rgba(255, 86, 182, 0.25);
}

.login-page__ring--1 {
	width: 280px; height: 280px;
	top: 8%; right: 6%;
	animation: login-spin 40s linear infinite;
}

.login-page__ring--2 {
	width: 180px; height: 180px;
	bottom: 10%; left: 8%;
	border-color: rgba(168, 85, 247, 0.25);
	animation: login-spin 30s linear infinite reverse;
}

@keyframes login-spin {
	from { transform: rotate(0deg); }
	to { transform: rotate(360deg); }
}

/* ============ 居中舞台 ============ */
.login-page__stage {
	position: relative;
	z-index: 1;
	flex: 1;
	display: flex;
	flex-direction: column;
	align-items: center;
	justify-content: center;
	gap: 22px;
	padding: 32px;
}

/* ============ 登录卡片 ============ */
.login-page__card {
	position: relative;
	width: min(440px, 100%);
	padding: 40px 40px 32px;
	border-radius: 24px;
	background: rgba(255, 255, 255, 0.88);
	backdrop-filter: blur(24px) saturate(180%);
	-webkit-backdrop-filter: blur(24px) saturate(180%);
	border: 1px solid rgba(255, 255, 255, 0.95);
	box-shadow:
		0 32px 64px -16px rgba(255, 86, 182, 0.28),
		0 14px 32px -10px rgba(168, 85, 247, 0.18),
		0 2px 8px -2px rgba(255, 86, 182, 0.08),
		inset 0 1px 0 rgba(255, 255, 255, 1);
	animation: login-rise 0.7s cubic-bezier(0.22, 1, 0.36, 1);
	transition: transform 0.4s cubic-bezier(0.22, 1, 0.36, 1), box-shadow 0.4s ease;
	overflow: hidden;
}

.login-page__card:hover {
	transform: translateY(-4px);
	box-shadow:
		0 40px 72px -16px rgba(255, 86, 182, 0.32),
		0 18px 36px -10px rgba(168, 85, 247, 0.22),
		0 2px 8px -2px rgba(255, 86, 182, 0.1),
		inset 0 1px 0 rgba(255, 255, 255, 1);
}

/* 卡片顶部渐变装饰条 */
.login-page__card::before {
	content: '';
	position: absolute;
	top: 0; left: 0; right: 0;
	height: 5px;
	background: linear-gradient(90deg, #ff56b6 0%, #a855f7 50%, #f472b6 100%);
	box-shadow: 0 2px 8px rgba(255, 86, 182, 0.4);
}

/* 卡片右上角柔光 */
.login-page__card::after {
	content: '';
	position: absolute;
	top: -60px; right: -60px;
	width: 180px; height: 180px;
	border-radius: 50%;
	background: radial-gradient(circle, rgba(255, 86, 182, 0.12) 0%, transparent 70%);
	pointer-events: none;
}

@keyframes login-rise {
	from { opacity: 0; transform: translateY(20px) scale(0.98); }
	to { opacity: 1; transform: translateY(0) scale(1); }
}

/* ============ 顶部品牌 ============ */
.login-page__brand {
	display: flex;
	align-items: center;
	gap: 12px;
	margin-bottom: 28px;
}

.login-page__brand-logo {
	width: 44px; height: 44px;
	border-radius: 12px;
	padding: 2px;
	background: linear-gradient(135deg, #ff56b6, #a855f7);
	box-shadow: 0 6px 16px rgba(255, 86, 182, 0.35);
	transition: transform 0.4s cubic-bezier(0.22, 1, 0.36, 1);

	&:hover { transform: rotate(-8deg) scale(1.05); }

	img {
		width: 100%; height: 100%;
		border-radius: 10px;
		object-fit: cover;
	}
}

.login-page__brand-text {
	display: flex;
	flex-direction: column;
	gap: 2px;
	flex: 1;
	min-width: 0;
}

.login-page__brand-name {
	font-size: 15px;
	font-weight: 700;
	letter-spacing: 1.5px;
	color: #1a1a2e;

	span {
		margin: 0 5px;
		color: #ff56b6;
	}
}

.login-page__brand-tag {
	font-size: 11px;
	font-weight: 500;
	letter-spacing: 0.5px;
	color: #9ca3b8;
}

.login-page__status {
	display: flex;
	align-items: center;
	gap: 6px;
	padding: 4px 10px;
	border-radius: 100px;
	background: rgba(16, 185, 129, 0.1);
	font-size: 11px;
	font-weight: 600;
	color: #10b981;
	letter-spacing: 0.3px;
}

.login-page__dot {
	width: 7px; height: 7px;
	border-radius: 50%;
	background: #10b981;
	box-shadow: 0 0 0 3px rgba(16, 185, 129, 0.2);
	animation: login-pulse 2.4s ease-in-out infinite;
}

@keyframes login-pulse {
	0%, 100% { box-shadow: 0 0 0 3px rgba(16, 185, 129, 0.2); }
	50% { box-shadow: 0 0 0 6px rgba(16, 185, 129, 0.08); }
}

/* ============ 标题区 ============ */
.login-page__head {
	margin-bottom: 28px;
	position: relative;
}

.login-page__title {
	margin: 0 0 12px;
	font-size: 28px;
	font-weight: 700;
	letter-spacing: -0.5px;
	color: #1a1a2e;
	position: relative;
	display: inline-block;

	/* 标题左侧装饰小色块 */
	&::before {
		content: '';
		position: absolute;
		left: -16px;
		top: 50%;
		transform: translateY(-50%);
		width: 4px;
		height: 22px;
		border-radius: 2px;
		background: linear-gradient(180deg, #ff56b6, #a855f7);
	}
}

.login-page__subtitle {
	margin: 0;
	font-size: 13px;
	line-height: 1.65;
	color: #6b7288;
	max-width: 320px;
}

/* ============ 表单 ============ */
.login-page__form ::v-deep {
	.el-form-item { margin-bottom: 20px; }

	.el-form-item__label {
		display: block;
		float: none;
		text-align: left;
		line-height: 1;
		padding: 0 0 9px;
		font-size: 12px;
		font-weight: 600;
		letter-spacing: 0.5px;
		color: #4a4a6a;

		&::before { color: #ff56b6; }
	}

	.el-form-item__content { line-height: 1; }

	.el-input__inner {
		height: 50px;
		border-radius: 12px;
		border: 1.5px solid #ece9f0;
		background: rgba(255, 255, 255, 0.6);
		color: #1a1a2e;
		box-shadow: inset 0 1px 2px rgba(255, 86, 182, 0.04);
		transition: border-color 0.2s, box-shadow 0.2s, background 0.2s;

		&::placeholder { color: #b8b8c8; }

		&:hover {
			border-color: rgba(255, 86, 182, 0.5);
			background: rgba(255, 255, 255, 0.85);
		}

		&:focus {
			border-color: #ff56b6;
			background: #fff;
			box-shadow: 0 0 0 4px rgba(255, 86, 182, 0.14), inset 0 1px 2px rgba(255, 86, 182, 0.06);
		}
	}

	.el-input__prefix {
		left: 14px;
		display: flex;
		align-items: center;
		justify-content: center;
		height: 100%;
		color: #c4c4d0;
		transition: color 0.2s;
		i { font-size: 16px; }
	}

	.login-affix-icon {
		width: 18px;
		height: 18px;
		display: block;
		fill: currentColor;
		flex-shrink: 0;
	}

	.el-input--prefix .el-input__inner { padding-left: 42px; }
	.el-input__suffix {
		right: 12px;
		color: #c4c4d0;
		display: flex;
		align-items: center;
	}

	/* 聚焦时图标变粉 */
	.el-input.is-focus .el-input__prefix,
	.el-input--prefix .el-input__inner:focus + .el-input__prefix {
		color: #ff56b6;
	}

	.el-input__icon.el-icon-circle-close,
	.el-input__icon.el-icon-view {
		color: #c4c4d0;
		&:hover { color: #ff56b6; }
	}

	.el-form-item__error {
		padding-top: 6px;
		font-size: 12px;
	}
}

.login-captcha-row {
	display: flex;
	align-items: center;
	gap: 12px;
	width: 100%;
}

.login-captcha-row .el-input {
	flex: 1;
	min-width: 0;
}

.login-captcha-img {
	width: 150px;
	height: 50px;
	flex-shrink: 0;
	border-radius: 12px;
	cursor: pointer;
	object-fit: contain;
	border: 1.5px solid #ece9f0;
	background: #fff;
	padding: 2px 4px;
	box-shadow: inset 0 1px 2px rgba(255, 86, 182, 0.04);
	transition: border-color 0.2s, box-shadow 0.2s, transform 0.15s;

	&:hover {
		border-color: #ff56b6;
		box-shadow: 0 0 0 4px rgba(255, 86, 182, 0.14);
		transform: translateY(-1px);
	}
}

/* ============ 登录按钮 ============ */
.login-btn-submit {
	width: 100%;
	height: 52px;
	margin-top: 6px;
	border: none !important;
	border-radius: 12px;
	font-size: 15px;
	font-weight: 600;
	letter-spacing: 1px;
	color: #fff !important;
	background: linear-gradient(135deg, #ff56b6 0%, #a855f7 100%) !important;
	background-size: 200% 100% !important;
	box-shadow: 0 10px 24px rgba(255, 86, 182, 0.4), inset 0 1px 0 rgba(255, 255, 255, 0.3);
	transition: transform 0.2s, box-shadow 0.25s, filter 0.2s, background-position 0.4s;
	display: inline-flex;
	align-items: center;
	justify-content: center;
	gap: 8px;

	span { letter-spacing: 2px; }
	.login-btn-arrow {
		width: 16px;
		height: 16px;
		fill: currentColor;
		transition: transform 0.2s;
	}
	i {
		font-size: 16px;
		transition: transform 0.2s;
	}

	&:hover,
	&:focus {
		filter: brightness(1.05);
		background: linear-gradient(135deg, #ff56b6 0%, #a855f7 100%) !important;
		background-position: 100% 0 !important;
		border: none !important;
		color: #fff !important;
		box-shadow: 0 16px 32px rgba(255, 86, 182, 0.5), 0 0 0 4px rgba(255, 86, 182, 0.12), inset 0 1px 0 rgba(255, 255, 255, 0.35);
		i, .login-btn-arrow { transform: translateX(4px); }
	}

	&:active {
		transform: translateY(1px);
		box-shadow: 0 6px 16px rgba(255, 86, 182, 0.35);
	}
}

/* ============ 安全提示 + 页脚 ============ */
.login-page__secure {
	display: flex;
	align-items: center;
	justify-content: center;
	gap: 6px;
	margin: 20px 0 0;
	font-size: 12px;
	color: #9ca3b8;

	i { font-size: 13px; color: #ff56b6; }

	.login-secure-icon {
		width: 14px;
		height: 14px;
		fill: #ff56b6;
		flex-shrink: 0;
	}
}

.login-page__footer {
	margin: 0;
	text-align: center;
	font-size: 12px;
	color: #b8b8c8;
	letter-spacing: 0.3px;
}

/* ============ 响应式 / 移动端 ============ */
@media (max-width: 768px) {
	/* 覆盖全局 .site-wrapper { min-width: 1180px }，否则手机横向撑开 */
	.login-page.site-wrapper,
	.login-page {
		min-width: 0 !important;
		width: 100%;
		max-width: 100vw;
		overflow-x: hidden;
		overflow-y: auto;
		-webkit-overflow-scrolling: touch;
		background: linear-gradient(180deg, #fff7fb 0%, #fce7f3 50%, #fff 100%);
	}

	.login-page__blob--1 { width: 180px; height: 180px; top: -70px; left: -50px; opacity: 0.35; }
	.login-page__blob--2 { width: 160px; height: 160px; bottom: -50px; right: -40px; opacity: 0.3; }
	.login-page__blob--3 { display: none; }
	.login-page__ring--1,
	.login-page__ring--2 { display: none; }

	.login-page__stage {
		justify-content: center;
		align-items: stretch;
		padding:
			max(16px, env(safe-area-inset-top))
			14px
			max(16px, env(safe-area-inset-bottom));
		min-height: 100%;
		min-height: 100dvh;
		box-sizing: border-box;
		gap: 12px;
		width: 100%;
		max-width: 100%;
	}

	.login-page__card {
		width: 100%;
		max-width: 420px;
		margin: 0 auto;
		padding: 24px 18px 20px;
		border-radius: 18px;
		box-shadow:
			0 12px 28px -10px rgba(255, 86, 182, 0.22),
			0 4px 12px -6px rgba(168, 85, 247, 0.12),
			inset 0 1px 0 rgba(255, 255, 255, 1);
		/* 触控设备取消悬停抬升，避免点按闪动 */
		transform: none !important;
		animation: none;
	}

	.login-page__card:hover {
		transform: none;
		box-shadow:
			0 12px 28px -10px rgba(255, 86, 182, 0.22),
			0 4px 12px -6px rgba(168, 85, 247, 0.12),
			inset 0 1px 0 rgba(255, 255, 255, 1);
	}

	.login-page__card::after { display: none; }

	.login-page__brand {
		margin-bottom: 16px;
		flex-wrap: nowrap;
		gap: 10px;
	}

	.login-page__brand-logo {
		width: 40px;
		height: 40px;
		border-radius: 10px;
		flex-shrink: 0;

		&:hover { transform: none; }

		img { border-radius: 8px; }
	}

	.login-page__brand-name {
		font-size: 13px;
		letter-spacing: 1px;
		white-space: nowrap;
	}

	.login-page__brand-tag { display: none; }

	.login-page__status {
		margin-left: auto;
		padding: 3px 8px;
		font-size: 10px;
		flex-shrink: 0;
	}

	.login-page__head { margin-bottom: 16px; }

	.login-page__title {
		font-size: 22px;
		letter-spacing: -0.3px;
		line-height: 1.25;
		margin-bottom: 8px;

		&::before {
			left: 0;
			top: auto;
			bottom: -6px;
			transform: none;
			width: 28px;
			height: 3px;
		}
	}

	.login-page__subtitle {
		font-size: 12px;
		line-height: 1.5;
		max-width: none;
		margin-top: 10px;
		/* 两行截断，避免副标题过长挤占首屏 */
		display: -webkit-box;
		-webkit-line-clamp: 2;
		-webkit-box-orient: vertical;
		overflow: hidden;
	}

	.login-page__form ::v-deep {
		.el-form-item { margin-bottom: 14px; }

		.el-form-item__label {
			padding-bottom: 6px;
			font-size: 12px;
		}

		.el-input__inner {
			height: 46px;
			font-size: 16px; /* 避免 iOS 自动放大页面 */
			border-radius: 10px;
			background: #fff;
		}

		.el-input__prefix {
			left: 12px;
			i { font-size: 17px; }
		}

		.el-input--prefix .el-input__inner { padding-left: 40px; }

		/* 移动端隐藏校验状态图标，避免与密码可见按钮挤在一起 */
		.el-input__validateIcon { display: none; }

		.el-form-item__error {
			padding-top: 4px;
			font-size: 11px;
		}
	}

	/* 验证码始终横排，避免竖排后空白图占满一行 */
	.login-captcha-row {
		flex-direction: row;
		gap: 8px;
		align-items: stretch;
	}

	.login-captcha-img {
		width: 108px;
		height: 46px;
		border-radius: 10px;
		background: #f8f5f9;
		object-fit: contain;

		&:active { transform: scale(0.98); }
		&:hover { transform: none; box-shadow: none; }
	}

	.login-btn-submit {
		height: 48px;
		border-radius: 10px;
		font-size: 15px;
		margin-top: 4px;
		-webkit-tap-highlight-color: transparent;
		/* 覆盖壳层皮肤的纯色 !important，保留渐变 */
		background: linear-gradient(135deg, #ff56b6 0%, #a855f7 100%) !important;
		background-size: 200% 100% !important;
		border: none !important;
		color: #fff !important;

		span { letter-spacing: 1.5px; }

		&:hover,
		&:focus {
			filter: none;
			background: linear-gradient(135deg, #ff56b6 0%, #a855f7 100%) !important;
			background-position: 0 0 !important;
			border: none !important;
			color: #fff !important;
			box-shadow: 0 10px 24px rgba(255, 86, 182, 0.4), inset 0 1px 0 rgba(255, 255, 255, 0.3);
			i, .login-btn-arrow { transform: none; }
		}

		&:active {
			transform: scale(0.98);
			filter: brightness(0.97);
		}
	}

	.login-page__secure {
		margin-top: 14px;
		font-size: 11px;
		line-height: 1.4;
		text-align: center;
	}

	.login-page__footer {
		font-size: 11px;
		padding: 0 8px;
		line-height: 1.45;
		color: #a8a8b8;
		max-width: 420px;
		margin: 0 auto;
	}
}

/* 窄屏手机：收紧内边距，隐藏 online 徽标 */
@media (max-width: 420px) {
	.login-page__stage {
		padding-left: 12px;
		padding-right: 12px;
	}

	.login-page__card {
		padding: 20px 14px 18px;
		border-radius: 16px;
	}

	.login-page__title { font-size: 20px; }
	.login-page__status { display: none; }

	.login-captcha-img {
		width: 96px;
		height: 46px;
	}
}

/* 矮屏：压缩间距，尽量一屏展示 */
@media (max-height: 720px) and (max-width: 768px) {
	.login-page__stage {
		justify-content: flex-start;
		padding-top: max(10px, env(safe-area-inset-top));
		gap: 10px;
	}

	.login-page__brand { margin-bottom: 12px; }
	.login-page__head { margin-bottom: 12px; }
	.login-page__subtitle { display: none; }
	.login-page__blob { opacity: 0.22; }
	.login-page__secure { margin-top: 10px; }
	.login-page__form ::v-deep .el-form-item { margin-bottom: 12px; }
}

@media (max-width: 768px) and (orientation: landscape) {
	.login-page__stage {
		justify-content: flex-start;
		padding-top: 10px;
		padding-bottom: 10px;
	}

	.login-page__card {
		max-width: 400px;
		margin: 0 auto;
		padding: 16px 18px 14px;
	}

	.login-page__brand { margin-bottom: 10px; }
	.login-page__head { margin-bottom: 10px; }
	.login-page__title { font-size: 18px; margin-bottom: 0; }
	.login-page__title::before { display: none; }
	.login-page__subtitle { display: none; }
	.login-page__secure { display: none; }
	.login-page__form ::v-deep .el-form-item { margin-bottom: 10px; }
	.login-page__form ::v-deep .el-input__inner { height: 42px; }
	.login-captcha-img { height: 42px; width: 100px; }
	.login-btn-submit { height: 44px; margin-top: 2px; }
}
</style>
