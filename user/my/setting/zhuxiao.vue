<template>
	<view>
		<view style="width: 100%;text-align: center;margin: 20upx 0upx;">
			<view style="font-size: 28upx;color: #333333;">{{$t('zx.one')}}</view>
			<view style="margin-top: 20upx;font-size: 24upx;color: #B2B2B2;">{{$t('zx.two')}}</view>
		</view>

		<view style="margin: 0upx 10upx;background: #FFFFFF;padding: 20upx 30upx;border-radius: 10upx;">
			<view style="color: #333333;">{{$t('zx.tip')}}：</view>
			<view style="color: #333333;margin-top: 15upx;font-size: 24upx;">{{$t('zx.three')}}</view>
			<view style="color: #333333;margin-top: 20upx;font-size: 24upx;">{{$t('zx.four')}}</view>
			<view class="title_item">
				<view class="item_yuan"></view>
				<view class="item_title">{{$t('zx.five')}}</view>
			</view>
			<view class="title_item">
				<view class="item_yuan"></view>
				<view class="item_title">{{$t('zx.six')}}</view>
			</view>
			<view class="title_item">
				<view class="item_yuan"></view>
				<view class="item_title">{{$t('zx.syqk')}}</view>
			</view>
			<view class="title_item">
				<view class="item_yuan"></view>
				<view class="item_title">{{$t('zx.sqzh')}}</view>
			</view>
			<view class="title_item">
				<view class="item_yuan"></view>
				<view class="item_title">{{$t('zx.cliso')}}</view>
			</view>
			<view class="title_item">
				<view class="item_yuan"></view>
				<view class="item_title">{{$t('zx.zhdete')}}</view>
			</view>
			<view class="title_item">
				<view class="item_yuan"></view>
				<view class="item_title" style="color: #FE6D70;">{{$t('zx.titys')}}</view>
			</view>
		</view>


		<view style="margin-top: 100upx;display: flex;padding: 20upx;">
			<view @tap="send"
				style="flex: 1;background: #B2B2B2;color: #FFFFFF;height: 80upx;line-height: 80upx;border-radius: 50upx;text-align: center;">
				{{$t('zx.jxzx')}}</view>
			<view @tap="back"
				style="margin-left: 10upx;flex: 1;background: linear-gradient(111deg, #FE6D70 0%, #FC8C80 100%);color: #FFFFFF;height: 80upx;line-height: 80upx;border-radius: 50upx;text-align: center;">
				{{$t('zx.zbzx')}}</view>
		</view>
	</view>
</template>

<script>
	export default {
		data() {
			return {

			}
		},
		onLoad() {
			uni.setNavigationBarTitle({
				title: this.$t('zx.zxtit')
			})
		},
		methods: {
			back() {
				uni.navigateBack();
			},
			send() {
				let that = this;
				let userId = this.$queue.getData('userId');
				let phone = this.$queue.getData('phone') ? this.$queue.getData('phone') : '';
				uni.showModal({
					title: that.$t('modalTitle.wxts'),//'温馨提示',
					content: that.$t('zx.zxtits'),//注销后您的账号信息将会永久清除且无法恢复，继续注销将在三日内清除完毕，确认继续注销吗？
					showCancel: true,
					cancelText: that.$t('zx.zbzx'),//暂不注销
					confirmText: that.$t('zx.jxzx'),//继续注销
					success: res => {
						if (res.confirm) {
							// that.$queue.showLoading('注销中...');
							uni.showLoading({
								title:that.$t('loadingText.zxz')
							})
							that.$Request
								.postJson('/app/message/insertMessage', {
									state: 50,
									title: phone ? phone : that.$t('zx.zxtit'),//注销账号
									content: that.$t('zx.myxzxh')+'！',//我要注销账号
									phone: phone,
									userId: userId
								})
								.then(res => {
									if (res.code === 0) {
										uni.showToast({
											title: that.$t('pal.thok')+'！'//提交成功
										});
										that.$queue.logout();
										setTimeout(function() {
											uni.switchTab({
												url: '/pages/my/index'
											})
										}, 1000);
									} else {
										uni.hideLoading();
										uni.showModal({
											showCancel: false,
											title: that.$t('zx.zxsb'),//注销失败
											content: res.msg,
											cancelText: that.$t('index.qx'),
											confirmText: that.$t('index.sure'),
										});
									}
								});
						}
					}
				});
			}
		}
	}
</script>

<style>
	page {
		background: #f1f1f1;
	}

	.title_item {
		display: flex;
		align-items: center;
		margin-top: 15upx;
	}

	.item_yuan {
		width: 10upx;
		height: 10upx;
		border-radius: 50upx;
		background: #999999;
	}

	.item_title {
		margin-left: 10upx;
		font-size: 24upx;
		color: #B2B2B2;
	}
</style>