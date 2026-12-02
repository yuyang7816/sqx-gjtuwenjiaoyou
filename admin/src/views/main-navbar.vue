<template>
	<nav class="site-navbar site-navbar--nf" :class="'site-navbar--' + navbarLayoutType">
		<div class="site-navbar__inner">
			<div class="site-navbar__left">
				<div class="site-navbar__header">
					<h1 class="site-navbar__brand">
						<img class="site-navbar__logo" src="~@/assets/img/avatar.png" alt="logo">
						<a class="site-navbar__brand-lg" href="javascript:;">{{ entryName }}</a>
						<a class="site-navbar__brand-mini" href="javascript:;">
							<img src="~@/assets/img/avatar.png" alt="logo">
						</a>
					</h1>
				</div>
				<el-menu class="site-navbar__menu" mode="horizontal">
					<el-menu-item class="site-navbar__switch" index="0" @click="sidebarFold = !sidebarFold">
						<icon-svg name="zhedie"></icon-svg>
					</el-menu-item>
				</el-menu>
			</div>
			<div class="site-navbar__right">
				<el-menu class="site-navbar__menu site-navbar__menu--right" mode="horizontal">
					<el-menu-item index="1" style="position: relative;" @click="$router.push({ name: 'vueMchat' })">
						<template slot="title">
							<span class="left-number" v-if="chatNum">{{ chatNum }}</span>
							<icon-svg name="tixing" class="el-icon-setting" style="font-size: 28px;"></icon-svg>
							<audio id="audio" controls preload hidden="hidden" autoplay="autoplay" v-if="chatNum>0">
								<source
									src="https://pw.xianmxkj.com/file/uploadPath/2022/01/19/0753211f78d718d44ee6372e33eae9ee.mp3"
									type="audio/mpeg">
							</audio>
							<audio id="audio1" preload hidden="hidden" autoplay="autoplay" v-if="chatNum2>=1">
								<source
									src="https://pw.xianmxkj.com/file/uploadPath/2022/01/12/01beb0bc15549b9aa4d18027a7751bae.mp3"
									type="audio/mpeg">
							</audio>
						</template>
					</el-menu-item>
					<el-menu-item class="site-navbar__avatar" index="3">
						<el-dropdown :show-timeout="0" placement="bottom">
							<span class="user-pill el-dropdown-link">
								<img class="user-pill__avatar" src="~@/assets/img/avatar.png" :alt="userName">
								<span class="user-pill__info">
									<span class="user-pill__name">{{ username || userName || '管理员' }}</span>
									<span class="user-pill__hint">欢迎您</span>
								</span>
								<i class="el-icon-arrow-down user-pill__arrow"></i>
							</span>
							<el-dropdown-menu slot="dropdown">
								<el-dropdown-item @click.native="logoutHandle()">退出</el-dropdown-item>
							</el-dropdown-menu>
						</el-dropdown>
					</el-menu-item>
				</el-menu>
			</div>
		</div>
		<update-password v-if="updatePassowrdVisible" ref="updatePassowrd"></update-password>
	</nav>
</template>

<script>
	import UpdatePassword from './main-navbar-update-password'
	import {
		clearLoginInfo
	} from '@/utils'
	import {
		entryName
	} from '@/utils/httpRequest'
	export default {
		data() {
			return {
				updatePassowrdVisible: false,
				username: '',
				intervalId: 0,
				storeId: 0,
				isshow: false,
				chatNum: 0,
				errCount: 0,
				code: 0,
				chatNumJl: 0,
				chatNumQy: 0,
				entryName: '',
				chatNum2: 0,
				numberDrrz: 0,
				numberQsh: 0,
				numberTgsp: 0,
				numberDtgl: 0,
				numberTxdsh: 0,
				numberTs: 0,
				numberZx: 0,
			}
		},
		components: {
			UpdatePassword
		},
		computed: {
			navbarLayoutType: {
				get() {
					return this.$store.state.common.navbarLayoutType
				}
			},
			sidebarFold: {
				get() {
					return this.$store.state.common.sidebarFold
				},
				set(val) {
					this.$store.commit('common/updateSidebarFold', val)
				}
			},
			userName: {
				get() {
					return this.$store.state.user.name
				}
			}
		},
		methods: {
			updatePasswordHandle() {
				this.updatePassowrdVisible = true
				this.$nextTick(() => {
					this.$refs.updatePassowrd.init()
				})
			},
			logoutHandle() {
				this.$confirm(`确定进行[退出]操作?`, '提示', {
					confirmButtonText: '确定',
					cancelButtonText: '取消',
					type: 'warning'
				}).then(() => {
					this.$cookie.set('token', '')
					this.$cookie.set('userId', '')
					clearInterval(this.chatNum2)
					clearInterval(this.chatNum)
					this.delAllCookie()
					this.$router.push({
						name: 'login'
					})
				}).catch(() => {})
			},
			delAllCookie() {
				var keys = document.cookie.match(/[^ =;]+(?=\=)/g);
				if (keys) {
					for (var i = keys.length; i--;) {
						document.cookie =
							keys[i] + "=0;path=/;expires=" + new Date(0).toUTCString();
						document.cookie =
							keys[i] +
							"=0;path=/;domain=" +
							document.domain +
							";expires=" +
							new Date(0).toUTCString();
						document.cookie =
							keys[i] +
							"=0;path=/;expires=" +
							new Date(0).toUTCString();
					}
				}
			},
			userSelect() {
				this.$http({
					url: this.$http.adornUrl(`sys/user/info`),
					method: 'get',
					params: this.$http.adornParams({})
				}).then(({
					data
				}) => {
					let returnData = data.user;
					this.username = returnData.username
				})
			},
			chatSelect() {
				this.$http({
					url: this.$http.adornUrl('chats/count'),
					method: 'get',
					params: this.$http.adornParams({
						'storeId': this.storeId
					})
				}).then(({
					data
				}) => {
					this.code = data.code
					if (data.data > 0) {
						if (this.errCount != data.data) {
							this.$notify.info({
								title: '消息',
								dangerouslyUseHTMLString: true,
								message: '您有' + data.data + '条未读消息。',
								offset: 80,
								duration: 2500,
								type: "warning"
							});
							this.chatNum = data.data
							this.errCount = data.data
						}
					} else {
						this.chatNum = 0
						this.errCount = 0
					}
					if (this.chatNum == 0) {
						this.isshow = false
					} else {
						this.isshow = true
					}
				})
			},
			notification() {
				if (!("Notification" in window)) {
					return;
				}
				Notification.requestPermission(function(permission) {});
			},
			chatSelect2() {
				this.$http({
					url: this.$http.adornUrl('chats/count'),
					method: 'get',
					params: this.$http.adornParams({
						'storeId': this.storeId
					})
				}).then(({
					data
				}) => {
					if (data.data > 0) {
						this.$notify.info({
							title: '消息',
							dangerouslyUseHTMLString: true,
							message: '您有' + data.data + '条未读消息。',
							offset: 80,
							duration: 2500,
							type: "warning"
						});
					}
				})
			},
			newsSelect() {
				var _this = this
				_this.$http({
					url: _this.$http.adornUrl(`orders/remindOrder`),
					method: 'get',
					params: _this.$http.adornParams({})
				}).then(({
					data
				}) => {
					if (data.data > 0) {
						_this.$notify.info({
							title: '消息',
							dangerouslyUseHTMLString: true,
							message: '有' + data.data + '件商品提醒发货，请前往订单中心待发货订单页面处理。',
							offset: 80,
							duration: 0,
							type: "warning",
							onClose() {
								_this.defineCallBack();
							}
						});
						_this.chatNum2 = data.data
					}
					if (data.data == 0) {
						_this.chatNum2 = 0
					}
				})
			},
			aplayAudio() {
				document.getElementById('audio').play()
			},
			dataSelect() {
				this.$http({
					url: this.$http.adornUrl('activity/selectActivityList'),
					method: 'get',
					params: this.$http.adornParams({
						'activityName': '',
						'page': 1,
						'limit': 10,
						'status': 7,
						'phone': '',
						'userName': '',
						'city': '',
						'activityType': '',
						'gameId': '',
					})
				}).then(({
					data
				}) => {
					if (data.code == 0) {
						this.$cookie.set('numberDrz', data.data.totalCount)
					}
				})
			},
			dataSelectPy() {
				this.$http({
					url: this.$http.adornUrl('userCertification/queryCertification'),
					method: 'get',
					params: this.$http.adornParams({
						'page': 1,
						'limit': 10,
						'status': 0,
						'name': ''
					})
				}).then(({
					data
				}) => {
					if (data.code == 0) {
						this.$cookie.set('numberDts', data.data.totalCount)
					}
				})
			},
			dataSelectDr() {
				this.$http({
					url: this.$http.adornUrl('talentApply/page'),
					method: 'post',
					data: this.$http.adornData({
						'pageNum': 1,
						'pageSize': 10,
						'certificationStatus': 0,
						'realName': '',
						'typeName': '',
						'userName': '',
						'applyNo': '',
						'idCard': '',
						'payStatus': 1,
					})
				}).then(({
					data
				}) => {
					if (data.code == 0) {
						this.$cookie.set('numberDrrz', data.data.total)
					}
				})
			},
			dataSelectQsh() {
				this.$http({
					url: this.$http.adornUrl('groupInfo/page'),
					method: 'post',
					data: this.$http.adornData({
						'pageNum': 1,
						'pageSize': 10,
						'userName': '',
						'phone': '',
						'groupName': '',
						'groupStatus': '',
						'typeId': '',
						'groupAuditStatus': 0
					})
				}).then(({
					data
				}) => {
					if (data && data.code === 0) {
						this.$cookie.set('numberQsh', data.data.total)
					}
				})
			},
			dataSelectTgsp() {
				this.$http({
					url: this.$http.adornUrl('groupGoods/list'),
					method: 'get',
					params: this.$http.adornParams({
						'page': 0,
						'size': 10,
						'type': '',
						'title': '',
						'status': 3
					})
				}).then(({
					data
				}) => {
					if (data && data.status === 0) {
						this.$cookie.set('numberTgsp', data.data.totalElements)
					}
				})
			},
			dataSelectDtgl() {
				this.$http({
					url: this.$http.adornUrl('gambit/selectTalkPage'),
					method: 'get',
					params: this.$http.adornParams({
						'page': 0,
						'size': 10,
						'isDelete': 1,
						'address': '',
						'status': 1,
						'city': '',
						'userName': '',
						'content': '',
						'sort': '',
						'isRecommend': '',
					})
				}).then(({
					data
				}) => {
					if (data && data.status === 0) {
						this.$cookie.set('numberDtgl', data.data.page.total)
					}
				})
			},
			dataSelectTxdsh() {
				this.$http({
					url: this.$http.adornUrl('cash/selectPayDetails'),
					method: 'get',
					params: this.$http.adornParams({
						'page': 1,
						'limit': 10,
						'classify': '',
						'zhifubaoName': '',
						'state': 0,
						'zhifubao': '',
						'startTime': '',
						'endTime': '',
					})
				}).then(({
					data
				}) => {
					if (data && data.code === 0) {
						this.$cookie.set('numberTxdsh', data.data.totalCount)
					}
				})
			},
			dataSelectTs() {
				this.$http({
					url: this.$http.adornUrl(`message/selectMessageByType`),
					method: 'get',
					params: this.$http.adornParams({
						'page': 1,
						'limit': 10,
						'state': 3,
						'platform': '',
						'status': 0,
					})
				}).then(({
					data
				}) => {
					if (data && data.code === 0) {
						this.$cookie.set('numberTs', data.data.totalCount)
					}
				})
			},
			dataSelectZx() {
				this.$http({
					url: this.$http.adornUrl(`message/selectMessageByType`),
					method: 'get',
					params: this.$http.adornParams({
						'page': 1,
						'limit': 10,
						'state': 50,
						'platform': '',
						'status': 0,
					})
				}).then(({
					data
				}) => {
					if (data && data.code === 0) {
						this.$cookie.set('numberZx', data.data.totalCount)
					}
				})
			},
			defineCallBack() {
				this.$router.replace({
					name: 'disposeOrder'
				})
			},
			startPlay() {
				document.getElementById('audio1').play()
			},
		},
		mounted() {
			this.entryName = entryName
			this.userSelect()
			this.chatSelect()
			this.chatSelect2()
			this.notification();
		},
		created() {
			this.chatNum = setInterval(() => {
				var token = this.$cookie.get('token')
				if (token !== '') {
					this.chatSelect()
				} else {
					clearInterval(this.chatNum)
				}
			}, 6000)
			this.chatNumQy = setInterval(() => {
				this.dataSelectPy()
			}, 6000)
			this.numberDtgl = setInterval(() => {
				this.dataSelectDtgl()
			}, 6000)
			this.numberTxdsh = setInterval(() => {
				this.dataSelectTxdsh()
			}, 6000)
			this.numberTs = setInterval(() => {
				this.dataSelectTs()
			}, 6000)
			this.numberZx = setInterval(() => {
				this.dataSelectZx()
			}, 6000)
			setInterval(() => {
				var token = this.$cookie.get('token')
				if (token !== '') {
				} else {
					clearInterval(this.chatNum2)
				}
			}, 10000)
		},
		beforeDestroy() {
			clearInterval(this.chatNum)
		},
		watch: {
			'chatNum': function() {
				if (this.chatNum > 0) {
					this.aplayAudio()
				}
			},
		}
	}
</script>

<style scoped="scoped">
	.left-number {
		position: absolute;
		top: 8px;
		right: 12px;
		width: 18px;
		height: 18px;
		line-height: 18px;
		border-radius: 50%;
		background: #ff4949;
		color: #ffffff;
		text-align: center;
		font-size: 10px;
		font-weight: 400;
	}
</style>
