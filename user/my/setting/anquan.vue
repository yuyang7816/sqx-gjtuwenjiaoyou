<!-- 帮助反馈页面 -->
<template>
	<view>
		<!-- <view class="text-top">常见问题</view> -->

		<view class="bg-list">
			<view v-for="(item,index) in helpClassifyList" :key="index" :title="item.title"
				class="list-title padding-bottom">
				<view class="flex align-center justify-between" @click.stop="openList(item)">
					<view class="text-title">{{item.title}}</view>
					<view @click.stop="openList(item)">
						<image src="../static/up.png" style="width: 24rpx;height: 13rpx;" v-if="item.parentId==0">
						</image>
						<image src="../static/down.png" style="width: 24rpx;height: 13rpx;" v-else></image>
					</view>
				</view>
				<view class="list-question" hover-class="hover"  v-if="item.parentId==0">
					<view class="text-item" v-html="item.content"></view>
					<!-- <view class="line" ></view> -->
				</view>
			</view>
		</view>

	</view>
</template>

<script>
	export default {
		data() {
			return {
				page: 1,
				limit: 10,


				helpClassifyList: [],
				SelKeFu: 1
			}
		},
		onLoad() {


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
				let data = {
					page: this.page,
					limit: this.limit,
					state: 500
				}
				this.$Request.get("/app/message/selectMessageList", data).then(res => {
					if (res.code == 0) {
						// this.helpClassifyList = res.data
						// for (var i = 0; i < this.helpClassifyList.length; i++) {
						// 	this.helpClassifyList[i].parentId = 1
						// }
						// // this.helpClassifyList.isTrue = false
						this.pages = res.data.totalPage
						res.data.list.forEach((d, index) => {
							d.isTrue = false
							d.parentId =1
						})
						if (this.page == 1) {
							this.helpClassifyList = res.data.list
						} else {
							this.helpClassifyList = [...this.helpClassifyList, ...res.data.list]
						}
						uni.stopPullDownRefresh();
						uni.hideLoading()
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
		},
		onReachBottom: function() {
			if (this.pages > this.page) {
				this.page = this.page + 1;
				this.getlist()
			}

		},
		onPullDownRefresh: function() {
			this.page = 1;
			this.getlist();
		},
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
		flex-direction: row;
		justify-content: center;
		align-items: center;
		padding: 10rpx;
		border-radius: 20rpx;

		font-size: 32rpx;
	}

	.vertical-line {
		height: 20rpx;
		background-color: #cecece;
		width: 2rpx;
		margin-left: 30rpx;
		margin-right: 30rpx;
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
		color: #999999;
		font-size: 26rpx;
		padding: 24rpx 0;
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