<template>
	<view>
		
		<view class="listView" v-for="(item,index) in list">
			<view class="flex align-center ">
				<view @click="goguanzhu(item)">
					<image :src="item.avatar?item.avatar:'../../static/logo.png'"></image>
				</view>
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
			
			<view class="listView_btn" >{{$t('user.ygz')}}</view>
			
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
				title:this.$t('my.mygz')
			})
			this.getList()
		},
		methods: {
			goguanzhu(item) {
				uni.navigateTo({
					url: '/my/gird/zhuye?userId=' + item.userId
				})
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
				this.$Request.getT("/app/userFollow/selectMyFollow", data).then(res => {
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
			},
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
		margin: 20rpx 30rpx;
		display: flex;
		align-items: center;
		justify-content: space-between;

		.listView_btn {
			width: 130rpx;
			height: 60rpx;
			border-radius: 45rpx;
			border: 3rpx solid #CCCCCC;
			text-align: center;
			font-size: 24rpx;
			font-family: PingFang SC;
			font-weight: bold;
			color: #CCCCCC;
			display: flex;
			align-items: center;
			justify-content: center;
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