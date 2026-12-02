<template>
	<view style="height: 100vh;margin: 32upx;">
		<view style="text-align: center;background: #FFFFFF;padding: 40upx;border-radius: 32upx;">
			<view style="font-size: 38upx;">{{$t('kf.tit')}}</view>
			<view v-if="weixin" style="font-size: 32upx;margin-top: 32upx;">{{weixin}}</view>
			<view v-if="weixin" @click="copyHref"
				style="background: #FE6D70;margin-top: 32upx;font-size: 30upx;color: #FFFFFF;padding: 4upx 20upx;border-radius: 24upx;display: inline-block;">
				{{$t('yao.yjfz')}}</view>

			<image @click="saveImg" mode="aspectFit" style="margin-top: 32upx" :src="image"></image>
			<view style="font-size: 28upx;margin-top: 32upx" v-if="isWeiXin">{{ isWeiXin ? $t('kf.caimg') : '' }}</view>
		</view>
	</view>
</template>

<script>
	export default {
		data() {
			return {
				image: 'https://game.shengqianxiong.com.cn/custom.jpg',
				isWeiXin: false,
				weixin: '710070994',
				webviewStyles: {
					progress: {
						color: '#1A1929 '
					}
				}
			};
		},
		onLoad() {
			uni.setNavigationBarTitle({
				title:this.$t('my.kefu')
			})
			// #ifdef H5
			let ua = navigator.userAgent.toLowerCase();
			if (ua.indexOf('micromessenger') !== -1) {
				this.isWeiXin = true;
			}
			// #endif
			//获取客服二维码
			this.$Request.getT('/app/common/type/1').then(res => {
				if (res.code == 0) {
					if (res.data && res.data.value) {
						console.log(res.data.value)
						this.image = res.data.value;
					}
				}
			});
			this.$Request.getT('/app/common/type/44').then(res => {
				if (res.code == 0) {
					if (res.data && res.data.value) {
						this.weixin = res.data.value;
					}
				}
			});
		},
		onPullDownRefresh: function() {
			uni.stopPullDownRefresh(); // 停止刷新
		},
		methods: {
			//邀请码复制
			copyHref() {
				let that = this;
				uni.setClipboardData({
					data: that.weixin,
					success: r => {
						// this.$queue.showToast('复制成功');
						uni.showToast({
							title:that.$t('index.copyok')
						})
					}
				});
			},
			saveImg() {
				let that = this;
				let imgArr = []
				imgArr.push(that.image);
				//预览图片
				uni.previewImage({
					urls: imgArr,
					current: imgArr[0]
				});
			},
			rests() {
				uni.showToast({
					// title: '已刷新请再次长按识别',
					title:this.$t('kf.sx'),
					mask: false,
					duration: 1500,
					icon: 'none'
				});
				window.location.reload();
			},
			// 在线客服
			goChat() {
				let token = this.$queue.getData('token');
				if (token) {
					uni.navigateTo({
						url: '/my/setting/chat'
					});
				} else {
					this.goLoginInfo();
				}
			},
			//统一登录跳转
			goLoginInfo() {
				uni.navigateTo({
					url: '/pages/login/loginphone'
				});
			},
		}
	};
</script>

<style>
	/* @import '../../static/css/index.css'; */

	page {
		background: #F5F5F5;
	}
</style>