<template>
	<view>
		<!-- 吸顶 -->
		<!-- #ifdef H5 -->
		<u-sticky customNavHeight="0">
		<!-- #endif -->
			<!-- #ifndef H5 -->
			<u-sticky>
			<!-- #endif -->
				<view class="flex aligin-center">
					<view class="flex-sub text-center padding-tb" :class="tabIndex ==index?'tabAct':''"
						v-for="(item,index) in tablist" :key="index" @click="bindChange(index)">
						{{item.name}}
					</view>
				</view>
			</u-sticky>


			<view class="listView" v-for="(item,index) in list" @tap="goZhuYe(item.userId)">
				<view class="flex align-center ">
					<image :src="item.avatar?item.avatar:'../../static/logo.png'" mode="aspectFill"></image>
					<view class="margin-left-sm flex-sub">
						<view class="listView_name">{{item.userName}}</view>
						<view class="listView_sex">
							<view class="text-sm " v-if="item.sex==1"
								style="background: #38CAFF;display: inline-flex;color: #FFFFFF;border-radius: 50rpx;padding:4rpx 8rpx;">
								<u-icon
									name="https://xxpw.xianmxkj.com/file/uploadPath/2023/09/14/5bfce02a8c324db6a63db9d57e2e67e9.png"
									color="#FFFFFF" size="14"></u-icon>
								{{item.age?item.age:''}}
							</view>
							<view class="text-sm " v-if="item.sex==2"
								style="background: #FF56B6;display: flex;color: #FFFFFF;border-radius: 50rpx;padding:4rpx 8rpx;">
								<u-icon
									name="https://xxpw.xianmxkj.com/file/uploadPath/2023/09/14/79ab0697a8dce14ff1d9305022e1a890.png"
									color="#FFFFFF" size="14"></u-icon>
								{{item.age?item.age:''}}
							</view>
						</view>
					</view>
				</view>
				<view style="color: #999999;" class="margin-top-xs">{{item.updateTime}}</view>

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

				tablist: [{
					id: 1,
					name: '' //谁看过我
				}, {
					id: 2,
					name: '' //我看过谁
				}],
				tabIndex: 0
			}
		},
		onLoad() {
			uni.setNavigationBarTitle({
				title: this.$t('my.skme')
			})
			this.tablist[0].name = this.$t('my.skme');
			this.tablist[1].name = this.$t('my.mesk');
			this.getList()
		},
		methods: {
			bindChange(index) {
				this.tabIndex = index
				this.page = 1
				this.getList()
			},
			goZhuYe(userId) {
				uni.navigateTo({
					url: '/my/gird/zhuye?userId=' + userId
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
			//谁看过我/我看过谁
			getList() {
				let data = {
					page: this.page,
					limit: this.limit,
				}
				let url = this.tabIndex == 0 ? '/app/userBrowse/myVisitor' : '/app/userBrowse/selectVisitor'
				this.$Request.getT(url, data).then(res => {
					uni.stopPullDownRefresh()
					if (res.code == 0) {
						this.pages = res.data.totalPage
						if (this.page == 1) {
							this.list = res.data.list
						} else {
							this.list = [...this.list, ...res.data.list]
						}
					}
				})
			},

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
			border: 3rpx solid #000000;
			text-align: center;
			display: flex;
			align-items: center;
			justify-content: center;
			font-size: 24rpx;
			font-family: PingFang SC;
			font-weight: bold;
			color: #000000;
		}

		.listView_sex {
			display: flex;
			height: 40rpx;
			align-items: center;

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

	.tabAct {
		border-bottom: 1px solid #FE6D70;
	}
</style>