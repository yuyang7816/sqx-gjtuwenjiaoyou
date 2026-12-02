<template>
	<view>
		<!-- 自定义导航栏 -->
		<u-tabbar activeColor="#9176FF" inactiveColor="#D9D9D9" :value="value" :fixed="true" :placeholder="true"
			:safeAreaInsetBottom="true" :zIndex="999999" :placeholderHeight="placeholderHeight">
			<u-tabbar-item text="首页" iconS="/static/tabbar/first_s.png" icon="/static/tabbar/first.png"
				@click="goSwitch"></u-tabbar-item>
			<u-tabbar-item text="交友" iconS="/static/tabbar/hot_s.png" icon="/static/tabbar/hot.png"
				@click="goSwitch"></u-tabbar-item>
			<u-tabbar-item text="动态" iconS="/static/tabbar/icon/haodian_s.png" icon="/static/tabbar/icon/haodian.png"
				@click="goSwitch"></u-tabbar-item>
			<u-tabbar-item :badge="tagNum" text="消息" iconS="/static/tabbar/icon/message_s.png"
				icon="/static/tabbar/icon/message.png" @click="goSwitch"></u-tabbar-item>
				
			<u-tabbar-item text="我的" iconS="/static/tabbar/icon/my_s.png" icon="/static/tabbar/icon/my.png"
				@click="goSwitch"></u-tabbar-item>
		</u-tabbar>

		<u-popup :safeAreaInsetBottom="false" bgColor="transparent" :show="releaseShow" @close="releaseShow = false">
			<view class="releaseBlock" :style="userfbYx=='是'?'height:930rpx':'height:740rpx'">
				<view class="releaseBg" v-if="userfbYx=='是'">
					<image src="/static/images/index/releaseBg.png" mode="widthFix"></image>
				</view>
				<view class="releaseBg" v-else>
					<image src="/static/images/index/releaseBgs.png" mode="widthFix"></image>
				</view>
				<view class="releaseBlockItem">

					<view class="releaseItem flex align-center justify-center">
						<view class="releaseItem-box flex align-center" @click="releaseFrom('HD')">
							<view class="releaseItem-box-icon" style="margin-left: 60rpx;">
								<image style="width: 154rpx;height: 94rpx;" src="/static/images/index/releaseHd.png"
									mode=""></image>
							</view>
							<view class="releaseItem-box-content" style="margin-left: 110rpx;">
								<view class="releaseItem-box-content-title">
									发活动
								</view>
								<view class="releaseItem-box-content-txt">
									发布活动开始寻找搭子
								</view>
							</view>
						</view>
					</view>

					<view class="releaseItem flex align-center justify-center">
						<view class="releaseItem-box flex align-center" @click="releaseFrom('DT')">
							<view class="releaseItem-box-icon" style="margin-left: 60rpx;">
								<image style="width: 154rpx;height: 94rpx;" src="/static/images/index/releaseDt.png"
									mode=""></image>
							</view>
							<view class="releaseItem-box-content" style="margin-left: 110rpx;">
								<view class="releaseItem-box-content-title">
									发动态
								</view>
								<view class="releaseItem-box-content-txt">
									点击发布动态
								</view>
							</view>
						</view>
					</view>
				</view>
				<view class="releaseBlockCLose flex align-center justify-center">
					<u-icon @click="releaseShow = false" name="close-circle-fill" color="#000000" size="38"></u-icon>
				</view>

			</view>

		</u-popup>

		<u-popup :show="tsShow" @close="tsShow = false" mode="center" round="24" zIndex="99999" zIndexs="99999">
			<view class=""
				style="position: relative;padding:35rpx 40rpx 45rpx 40rpx;background: #FFFFFF;border-radius: 24rpx;">
				<view class="text-center" style="position: absolute;bottom:200rpx;left: 0;right: 0;">
					<image src="https://wap.mianyazuju.com/image/fd0eeb668118c9cd8534100efc67be8.png"
						style="width: 198rpx;height: 116rpx;"></image>
				</view>
				<view class="text-center" style="padding-top: 60rpx;">
					发布次数不足，请先去获取发布次数
				</view>
				<view class="flex align-center margin-top">
					<view class="sosx" @click="tsShow = false">取消</view>
					<view class="sossure" @click="gohekplist()">确认</view>
				</view>
			</view>
		</u-popup>

	</view>
</template>

<script>
	export default {
		name: "myTabbar",
		props: {
			text: {
				type: String,
				default: ''
			},
			value: {
				type: Number,
				default: 0
			},
			placeholderHeight: {
				type: Number,
				default: 0
			},
		},
		data() {
			return {
				tsShow: false,
				releaseShow: false,
				userfbYx: '是',
				rzstatus: '', //认证状态
				XCXIsSelect: '是'
			};
		},
		mounted() {


		},
		created() {
			this.XCXIsSelect = this.$queue.getData("XCXIsSelect") ? this.$queue.getData("XCXIsSelect") : '是';
			this.userfbYx = uni.getStorageSync('userfbYx') ? uni.getStorageSync('userfbYx') : '是'
		},
		//计算属性获取tagNum，用于设置角标
		computed: {
			tagNum() {
				return this.$store.getters.param
			}
		},
		methods: {
			gohekplist() {
				this.tsShow = false
				this.releaseShow = false
				uni.navigateTo({
					url: '/my/wallet/payNumber'
				})
			},
			releaseFrom(type) {
				if (!uni.getStorageSync('token')) {
					this.releaseShow = false
					uni.showModal({
						title: '提示',
						content: '还未登录，请登录后发布',
						showCancel: true,
						complete(ret) {
							if (ret.confirm) {
								uni.navigateTo({
									url: '/pages/login/login'
								});
							}
						}
					});
					return
				}

				this.$Request.getT('/app/userCertification/queryInsert').then(res => {
					if (res.code == 0) {
						if (res.data) {
							this.rzstatus = res.data.status
						}
					}
				})
				this.$Request.get("/app/user/selectUserById").then(re => {
					if (re.code == 0) {
						let rate = re.data.rate
						let createCount = re.data.createCount
						let consortiaId = re.data.consortiaId
						let user = re.data
						let obj = {
							sex: user.sex,
							age: user.age,
							phone: user.phone,
							userName: user.userName,
							avatar: user.avatar,

						}
						let a = this.checkEmptyOrNullProperties(obj)
						if (a.length == 0) {
							if (type == 'DT') {
								uni.navigateTo({
									url: '/my/detail/releaseone'
								})
								return;
							}
							if (consortiaId && consortiaId > 0) {
								if (createCount && createCount > 0) {
									if (rate > 0) {
										switch (type) {
											case "HD": //搭子
												uni.navigateTo({
													url: '/my/publish/editor?activityType=2'
												})
												break;
											case "GAME": //游戏
												uni.navigateTo({
													url: '/my/publish/editor?activityType=1'
												})
												break;
											default:
												break;
										}
										this.releaseShow = false
									} else {
										uni.showToast({
											title: '您当前暂无权限发布，请联系客服',
											icon: 'none'
										})
										return
									}

								} else {
									// this.releaseShow = false
									this.tsShow = true

								}

							} else {
								this.releaseShow = false
								if (this.rzstatus !== '' && Number(this.rzstatus) === 0) { //审核中
									uni.showModal({
										title: '提示',
										content: '认证审核中，是否查看详情？',
										confirmText: '查看详情',
										complete(ret) {
											if (ret.confirm) {
												uni.navigateTo({
													url: '/my/renzheng/renzheng'
												})
											}
										}
									})
									return
								}
								if (this.rzstatus !== '' && Number(this.rzstatus) === 1) { //已拒绝
									uni.navigateTo({
										url: '/package/pages/huodong/index'
									})
								}
								if (this.rzstatus !== '' && Number(this.rzstatus) === 2) { //已拒绝
									uni.showModal({
										title: '提示',
										content: '认证被拒绝，请修改后重新提交',
										confirmText: '去修改',
										complete(ret) {
											if (ret.confirm) {
												uni.navigateTo({
													url: '/my/renzheng/renzheng'
												})
											}
										}
									})
									return
								}
								uni.showModal({
									title: '提示',
									content: '按照相关规定！组织者需要进行实名认证后才可发布搭子！',
									confirmText: '去认证',
									complete(ret) {
										if (ret.confirm) {
											uni.navigateTo({
												url: '/my/renzheng/renzheng'
											})
										}
									}
								})
							}
						} else {
							a.some(ite => {
								switch (ite) {
									case 'avatar':
										uni.showModal({
											title: '提示',
											content: '请先去个人资料完善头像',
											success: function(res) {
												if (res.confirm) {
													uni.navigateTo({
														url: '/pages/my/userInfo'
													})
												} else if (res.cancel) {
													console.log('用户点击取消');
												}
											}
										});
										return true;
										break;
									case 'userName':
										uni.showModal({
											title: '提示',
											content: '请先去个人资料完善昵称',
											success: function(res) {
												if (res.confirm) {
													uni.navigateTo({
														url: '/pages/my/userInfo'
													})
												} else if (res.cancel) {
													console.log('用户点击取消');
												}
											}
										});
										return true;
										break;
									case 'age':
										uni.showModal({
											title: '提示',
											content: '请先去个人资料完善年龄',
											success: function(res) {
												if (res.confirm) {
													uni.navigateTo({
														url: '/pages/my/userInfo'
													})
												} else if (res.cancel) {
													console.log('用户点击取消');
												}
											}
										});
										return true;
										break;
									case 'sex':
										uni.showModal({
											title: '提示',
											content: '请先去个人资料完善性别',
											success: function(res) {
												if (res.confirm) {
													uni.navigateTo({
														url: '/pages/my/userInfo'
													})
												} else if (res.cancel) {
													console.log('用户点击取消');
												}
											}
										});
										return true;
										break;
									case 'phone':
										uni.showModal({
											title: '提示',
											content: '请先去个人资料完善手机号码',
											success: function(res) {
												if (res.confirm) {
													uni.navigateTo({
														url: '/pages/my/userInfo'
													})
												} else if (res.cancel) {
													console.log('用户点击取消');
												}
											}
										});
										return true;
										break;
									default:
										break;
								}
							})
						}

					}

				});

			},
			checkEmptyOrNullProperties(obj) {
				let keysWithEmptyOrNullValues = [];

				for (let key in obj) {
					if (obj.hasOwnProperty(key)) {
						if (obj[key] === null || obj[key] === '') {
							keysWithEmptyOrNullValues.push(key);
						}
					}
				}

				return keysWithEmptyOrNullValues;
			},
			goSwitch(e) {
				console.log(e)
				switch (e) {
					case 0:
						uni.switchTab({
							url: '/pages/jiaoyou/index'
						})
						break;
					case 1:
						uni.switchTab({
							url: '/pages/jiaoyou/jiaoyou'
						})
						break;
					case 3:
						uni.switchTab({
							url: '/pages/msg/index'
						})
						break;
					case 4:
						uni.switchTab({
							url: '/pages/my/index'
						})
						break;
					default:
						break;
				}
			},
		}
	}
</script>

<style lang="scss" scoped>
	.releaseBlock {
		width: 100%;
		height: 686rpx;
		position: relative;
		bottom: -10rpx;
	}

	.releaseBg {
		width: 100%;
		height: auto;
		position: absolute;
		bottom: 0;

		image {
			width: 100%;
		}
	}

	.releaseBlockItem {
		width: 100%;
		position: absolute;
		top: 120rpx;
	}

	.releaseItem {
		width: 100%;

		.releaseItem-box {
			width: 686rpx;
			height: 200rpx;
			border-radius: 24rpx;
			background-color: #000000;
			margin-top: 20rpx;
		}
	}

	.releaseItem-box-content-title {
		color: #FFFFFF;
		font-size: 38rpx;
		font-weight: 800;
	}

	.releaseItem-box-content-txt {
		color: #999999;
		font-size: 24rpx;
		margin-top: 20rpx;
	}

	.releaseBlockCLose {
		width: 100%;
		position: absolute;
		bottom: 30rpx;
	}

	.sosx {
		width: 187rpx;
		height: 66rpx;
		background: #f2f2f2;
		border-radius: 33rpx;
		display: flex;
		align-items: center;
		justify-content: center;
		margin-right: 15rpx;
	}

	.sossure {
		width: 187rpx;
		height: 66rpx;
		background: #333333;
		color: #FFFFFF;
		border-radius: 33rpx;
		display: flex;
		align-items: center;
		justify-content: center;
		margin-left: 15rpx;
	}
</style>