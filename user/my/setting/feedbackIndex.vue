<!-- 帮助反馈页面 -->
<template>
	<view>
		<view class="bg-list">
			<view v-for="(item,index) in helpClassifyList" :key="index" :title="item.helpClassifyName"
				class="list-title padding-bottom">
				<view class="flex align-center justify-between" @click.stop="openList(item)">
					<view class="text-title">{{item.helpClassifyName}}</view>
					<view @click.stop="openList(item)">
						<image src="../static/up.png" style="width: 24rpx;height:13rpx;" v-if="item.parentId==0">
						</image>
						<image src="../static/down.png" style="width: 24rpx;height: 13rpx;" v-else></image>
					</view>
				</view>
				<view v-for="(problemItem,problemIndex) in item.helpWordList" :key="problemIndex" class="list-question"
					hover-class="hover" @click="onClick(problemItem)" v-if="item.parentId==0">
					<view class="text-item">{{problemItem.helpWordTitle}}</view>
					<view class="line" v-if="problemIndex!=item.helpWordList.length-1"></view>
				</view>
			</view>
		</view>
		<view class="bg-box">
			<view class="bg-white-box">
				<view v-if="SelKeFu==3">
					<button type="default" open-type="contact">
						<view class="flex align-center">
							<image src="../static/icon-letter.png" class="image"></image>
							</image>
							<view class="text-feedback" hover-class="hover">{{$t('help.kf')}}</view>
						</view>
					</button>
				</view>
				<view v-else class="flex align-center">
					<image src="../static/icon-letter.png" class="image"></image>
					<view class="text-feedback" hover-class="hover" @click="goChat">{{$t('my.kefu')}}</view>
				</view>
				<view class="vertical-line"></view>

				<view class="flex align-center">
					<image src="../static/icon-edit.png" class="image"></image>
					<view class="text-feedback" hover-class="hover" @click="toFeedback">{{$t('mineText.wyfk')}}</view>
				</view>
			</view>

		</view>
	</view>
</template>

<script>
	export default {
		data() {
			return {

				helpClassifyList: [],
				SelKeFu: 1
			}
		},
		onLoad() {
			uni.setNavigationBarTitle({
				title: this.$t('help.title')
			})
			this.SelKeFu = this.$queue.getData('SelKeFu');

			this.getlist()
		},
		methods: {
			openList(item) {
				var oldhelpClassifyList = item
				if (oldhelpClassifyList.parentId == 1) {
					item.parentId = 0
				} else {
					item.parentId = 1
				}
			},
			getlist() {
				this.$Request.get("/app/help/selectHelpList ").then(res => {
					if (res.code == 0) {
						this.helpClassifyList = res.data
						for (var i = 0; i < this.helpClassifyList.length; i++) {
							this.helpClassifyList[i].parentId = 1
						}
						// this.helpClassifyList.isTrue = false

					} else {
						uni.showToast({
							title: res.msg,
							icon: 'none'
						})
					}
				});
			},
			onClick(item) {
				uni.navigateTo({
					url: '/my/setting/helpDetail?title=' + item.helpWordTitle + '&helpWordId=' + item
						.helpWordId,
				})

			},
			
			// 在线客服
			goChat() {
				let that = this
				let SelKeFu = that.$queue.getData('SelKeFu')
				if (SelKeFu == '1') {
					let url = that.$queue.getData('SelKeFuLink');

					if (url.indexOf('/pages/') !== -1 || url.indexOf('/my/') !== -1) {
						uni.navigateTo({
							url
						});
					} else {
						//#ifndef H5
						uni.navigateTo({
							url: '/pages/index/webView?url=' + url
						});
						//#endif
						//#ifdef H5
						window.location.href = url;
						//#endif
					}

				} else if (SelKeFu == '2') {
					let token = that.$queue.getData('token');
					if (token) {
						uni.navigateTo({
							url: '/my/setting/chat'
						});
					} else {
						that.goLoginInfo();
					}
				} else if (SelKeFu == '4') {
					let token = that.$queue.getData('token');
					if (token) {
						uni.navigateTo({
							url: '/my/setting/customer'
						});
					} else {
						that.goLoginInfo();
					}
				}
			},
			toFeedback() {
				uni.navigateTo({
					url: '/my/feedback/index',
					success: res => {},
					fail: () => {},
					complete: () => {}
				});
			}
		}
	}
</script>

<style>
	page {
		background: #FFFFFF;
	}

	button::after {
		border: none;
		background-color: none;
	}

	button {
		position: relative;
		display: block;
		margin-left: auto;
		margin-right: auto;
		padding-left: 0px;
		padding-right: 0px;
		box-sizing: border-box;
		text-decoration: none;
		line-height: 1.35;
		overflow: hidden;
		color: #FFFFFF;
		/* background-color: #fff; */
		background-color: rgba(255, 255, 255, 0) !important;
		font-size: 28rpx;
		width: 100%;
		height: 100%;
	}

	.bg-box {
		/* background-color: #ffffff; */
		position: fixed;
		bottom: 0;
		left: 0;
		right: 0;
	}

	.bg-list {
		margin-bottom: 100rpx;
		background-color: #ffffff;
		padding: 30rpx
	}

	.bg-white-box {
		background-color: #ffffff;
		margin: 30rpx;
		display: flex;
		flex-direction: column;
		justify-content: center;
		
		padding: 10rpx;
		border-radius: 20rpx;

		font-size: 32rpx;
	}

	.vertical-line {
		height: 2rpx;
		background-color: #cecece;
		width: 100%;
	}

	.line {
		width: 100%;
		height: 1rpx;
		background-color: #999999;
	}



	.text-title {

		font-size: 32rpx;
		font-weight: bold;
	}

	.text-item {

		font-size: 28rpx;
		padding: 24rpx;
	}

	.list-title {
		margin-bottom: 30rpx;
	}

	.list-question {

		font-size: 28rpx;
	}

	.hover {
		background-color: #f5f5f5;
		opacity: 0.6;
	}

	.image {
		width: 40rpx;
		height: 40rpx;
		margin-left: 20rpx;
	}

	.text-feedback {
		padding: 20rpx;
		/* color: #000000; */
	}

	.text-top {
		margin: 30rpx;

		font-size: 34rpx;
	}
</style>