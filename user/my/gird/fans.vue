<template>
	<view>
		<view class="listView" v-for="(item,index) in list" @tap="goZhuYe(item.userId)">
			<view class="flex align-center ">
				<image :src="item.avatar?item.avatar:'../../static/logo.png'"></image>
				<view class="margin-left-sm flex-sub" >
					<view class="flex align-center">
						<view class="listView_name">{{item.userName}}</view>
						<image :src="item.talentImg?item.talentImg:'../../static/images/my/dazirenzheng.png'"
							style="width: 26rpx;height: 28rpx;margin-left: 10rpx;" v-if="item.talentName">
						</image>
					</view>
					<view style="color: #999999;font-size: 26rpx;">{{item.updateTime}}</view>
					
				</view>
			</view>
			<view class="listView_btn" @click.stop="guanzhu(item.userId)" v-if="item.status==2">{{$t('user.hg')}}</view>
			<view class="listView_bts" @click.stop="guanzhu(item.userId)" v-if="item.status==1">{{$t('user.hxgz')}}</view>
		</view>

		<empty v-if="list.length==0"></empty>
	</view>
</template>

<script>
	import empty from '@/components/empty.vue'
	export default {
		components: {
			empty
		},
		data() {
			return {
				list: [],
				page: 1,
				limit: 10,
				pages: 1,
			}
		},
		onLoad() {
			uni.setNavigationBarTitle({
				title:this.$t('my.myfans')
			})
			this.getList()
		},
		methods: {
			goZhuYe(userId) {
				uni.navigateTo({
					url: './zhuye?userId=' + userId
				});
			},
			guanzhu(userId) {
				this.$Request.get("/app/userFollow/insert", {
					followUserId: userId
				}).then(res => {
					if (res.code == 0) {
						uni.showToast({
							title: res.msg,
							icon: 'none'
						})
						this.page = 1
						this.getList()
					}
				});
			},
			getList() {
				let data = {
					page: this.page,
					limit: this.limit,
				}
				this.$Request.getT("/app/userFollow/selectFans", data).then(res => {
					if (res.code == 0) {
						this.pages = res.data.totalPage
						if (this.page == 1) {
							this.list = res.data.list
						} else {
							this.list = [...this.list, ...res.data.list]
						}
						uni.stopPullDownRefresh();
					}
				});
			}
		},
		onReachBottom: function() {
			if (this.pages > this.page) {
				this.page = this.page + 1;
				this.getList()
			}

		},
		onPullDownRefresh: function() {
			this.page = 1;
			this.getList()
		}
	}
</script>

<style lang="scss">
	page {
		background: #FFFFFF;
	}

	.listView {
		
		height: 145rpx;
		background: #FFFFFF;
		border-radius: 24rpx;
		margin: 0rpx 30rpx;
		display: flex;
		align-items: center;
		justify-content: space-between;

		.listView_btn {
			width: 130rpx;
			height: 60rpx;
			border-radius: 45rpx;
			background: #FE6D70;
			text-align: center;
			display: flex;
			align-items: center;
			justify-content: center;
			font-size: 24rpx;
			font-family: PingFang SC;
			font-weight: bold;
			color: #FFFFFF;
		}
		.listView_bts {
			width: 130rpx;
			height: 60rpx;
			border-radius: 45rpx;
			border: 3rpx solid #CCCCCC;
			text-align: center;
			display: flex;
			align-items: center;
			justify-content: center;
			font-size: 24rpx;
			font-family: PingFang SC;
			font-weight: bold;
			color: #CCCCCC;
		}

		.listView_sex {
			width: 400rpx;
			display: flex;
			height: 40rpx;
			align-items: center;
			margin-top: 10rpx;

			text {
				font-size: 20rpx;
				font-family: PingFang SC;
				font-weight: 500;
				color: #333333;
				margin-left: 4rpx;
			}

			image {
				width: 30rpx;
				height: 30rpx;
			}
		}

		.listView_name {
			font-size: 32rpx;
			font-family: PingFang SC;
			font-weight: 500;
			color: #1E1E1E;
		}

		image {
			width: 90rpx;
			height: 90rpx;
			border-radius: 50rpx;
		}
	}
</style>