<template>
	<view class="text-white padding-lr" style="padding-bottom: 120rpx;">


		<view class="flex  padding-tb">
			<view class="flex-sub text-df" style="line-height: 50upx;">{{$t('setting.msg')}}</view>
			<u-switch v-model="checked" @change="change" activeColor="#FE6D70"></u-switch>
		</view>
		<!-- #ifdef APP-PLUS -->
		<view class="flex  padding-tb">
			<view class="flex-sub text-df" style="line-height: 50upx;">{{$t('setting.gxh')}}</view>
			<u-switch v-model="checkedgx" @change="changegx" activeColor="#FE6D70"></u-switch>
		</view>
		<!-- #endif -->


		<view v-if="userId" class="flex  padding-tb" @click="goNav('/my/detail/goreport')">
			<view class="flex-sub text-df" style="line-height: 50upx;">{{$t('setting.tousu')}}</view>
			<image src="../../static/images/my/right.png" style="line-height: 50upx;width: 10rpx;height: 20rpx;">
			</image>
		</view>

		<view class="flex  padding-tb" @click="goNav('/my/setting/about')">
			<view class="flex-sub text-df" style="line-height: 50upx;">{{$t('set.gywm')}}</view>
			<image src="../../static/images/my/right.png" style="line-height: 50upx;width: 10rpx;height: 20rpx;">
			</image>
		</view>

		<view class="flex  padding-tb" @click="goNav('/my/setting/mzxy')">
			<view class="flex-sub text-df" style="line-height: 50upx;">{{$t('set.mzxy')}}</view>
			<image src="../../static/images/my/right.png" style="line-height: 50upx;width: 10rpx;height: 20rpx;">
			</image>
		</view>

		<view class="flex  padding-tb" @click="goNav('/my/setting/hdxy')">
			<view class="flex-sub text-df" style="line-height: 50upx;">{{$t('set.fbxy')}}</view>
			<image src="../../static/images/my/right.png" style="line-height: 50upx;width: 10rpx;height: 20rpx;">
			</image>
		</view>

		<view class="flex  padding-tb" @click="goNav('/my/setting/xieyi')">
			<view class="flex-sub text-df" style="line-height: 50upx;">{{$t('set.yhxy')}}</view>
			<image src="../../static/images/my/right.png" style="line-height: 50upx;width: 10rpx;height: 20rpx;">
			</image>
		</view>

		<view class="flex  padding-tb" @click="goNav('/my/setting/mimi')">
			<view class="flex-sub text-df" style="line-height: 50upx;">{{$t('set.ysxy')}}</view>
			<image src="../../static/images/my/right.png" style="line-height: 50upx;width: 10rpx;height:20rpx;"></image>
		</view>
		<view class="flex  padding-tb" @click="goNav('/my/setting/qsnCZxieyi')" v-if="iosShangjia!='否'">
			<view class="flex-sub text-df" style="line-height: 50upx;">{{$t('set.qsnxy')}}</view>
			<image src="../../static/images/my/right.png" style="line-height: 50upx;width: 10rpx;height:20rpx;"></image>
		</view>
		<view class="flex  padding-tb" @click="goNav('/my/setting/userCZxieyi')" v-if="iosShangjia!='否'">
			<view class="flex-sub text-df" style="line-height: 50upx;">{{$t('set.yhczxy')}}</view>
			<image src="../../static/images/my/right.png" style="line-height: 50upx;width: 10rpx;height:20rpx;"></image>
		</view>

		<view class="flex  padding-tb" @click="goNav('/my/setting/userSz')">
			<view class="flex-sub text-df" style="line-height: 50upx;">{{$t('set.ptyhsz')}}</view>
			<image src="../../static/images/my/right.png" style="line-height: 50upx;width: 10rpx;height:20rpx;"></image>
		</view>


		<view v-if="userId" class="flex  padding-tb" @click="goNav('/my/setting/zhuxiao')">
			<view class="flex-sub text-df" style="line-height: 50upx;">{{$t('zx.zxtit')}}</view>
			<image src="../../static/images/my/right.png" style="line-height: 50upx;width: 10rpx;height: 20rpx;">
			</image>
		</view>
		<view class="btn" @click="goOut" v-if="userId">{{$t('set.tcdl')}}</view>
	</view>
</template>

<script>
	export default {
		data() {
			return {
				XCXIsSelect: '否',
				userId: "",
				iosShangjia: '否',
				checked: true,
				checkedgx: true
			}
		},
		onLoad() {
			uni.setNavigationBarTitle({
				title: this.$t('setting.title')
			})
			// #ifdef APP-PLUS
			// console.log(this.$queue.getData('gexing'))
			let gexing = this.$queue.getData('gexing');
			if (gexing == 1) {
				this.checkedgx = true;
			} else if (gexing == 2) {
				this.checkedgx = false;
			} else {
				this.checkedgx = true;
			}
			// #endif
			this.userId = uni.getStorageSync('userId')
			this.getUserInfo()
			this.XCXIsSelect = this.$queue.getData("XCXIsSelect");
		},
		onShow() {
			this.iosShangjia = uni.getStorageSync('iosShangjia')
			this.userId = uni.getStorageSync('userId')

		},
		methods: {
			getUserInfo() {
				this.$Request.getT("/app/user/selectUserById").then(res => {
					if (res.code == 0) {
						console.log(res.data.isSendMsg)
						if (res.data.isSendMsg) {
							this.checked = res.data.isSendMsg == 1 || res.data.isSendMsg == null ? true : false
						}

					}
				});
			},
			changegx(status) {
				console.log(status)
				if (status) {
					this.$queue.setData('gexing', 1);
				} else {
					this.$queue.setData('gexing', 2);
				}
			},
			change(status) {
				console.log(status);
				this.$Request.post('/app/user/updateSendMsg', {
					isSendMsg: status ? 1 : 2
				}).then(res => {
					if (res.code == 0) {

					}
				});
			},
			goNav(e) {
				if (e == "/my/detail/goreport" || e == "/my/setting/zhuxiao") {
					if (!uni.getStorageSync('userId')) {
						uni.navigateTo({
							url: '/pages/login/login'
						})
					} else {
						uni.navigateTo({
							url: e
						})
					}


				} else {
					uni.navigateTo({
						url: e
					})
				}

			},
			goOut() {
				let that = this
				uni.showModal({
					title: that.$t('modalTitle.wxts'),
					cancelText: that.$t('index.qx'),
					confirmText: that.$t('index.sure'),
					content: that.$t('set.platcdl')+'？',//确定退出登录吗
					success: function(res) {
						if (res.confirm) {
							console.log('用户点击确定');
							uni.removeStorageSync('userName')
							uni.removeStorageSync('avatar')
							uni.removeStorageSync('userId')
							uni.removeStorageSync('token')
							uni.removeStorageSync('phone')
							uni.removeStorageSync('zhiFuBaoName')
							uni.removeStorageSync('zhiFuBao')
							uni.removeStorageSync('invitationCode')
							uni.removeStorageSync('unionId')
							uni.removeStorageSync('openId')
							uni.removeStorageSync('isVIP')

							uni.removeStorageSync('isDial')
							uni.removeStorageSync('videoStatus')
							// uni.clearStorageSync()
							uni.showToast({
								title: that.$t('set.tccg')+'！',//退出成功
								icon: 'none'
							})
							setTimeout(function() {
								uni.navigateBack()
							}, 1000)
						} else if (res.cancel) {
							console.log('用户点击取消');
						}
					}
				})
			}
		}

	}
</script>

<style>
	.btn {
		width: 100%;
		height: 88upx;
		border-radius: 14upx;
		text-align: center;
		line-height: 80upx;
		margin-top: 40upx;
		font-size: 34upx;
		background: linear-gradient(111deg, #FE6D70 0%, #FC8C80 100%);
		color: #FFFFFF;
	}
</style>