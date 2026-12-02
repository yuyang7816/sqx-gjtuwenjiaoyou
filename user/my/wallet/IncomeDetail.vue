<template>
	<view>
		<view class="box">
			<view class="boxleft">
				<view class="tit">{{$t('Income.num')}}</view>
				<view class="num"><text>{{$t('index.qian')}}</text>{{money}}</view>
			</view>
			<view class="boxbtn" @click="gotx">{{$t('Income.ljtx')}}</view>
		</view>

		<view class="boxs">
			<view class="tit">{{$t('Income.title')}}</view>
			<view class="itembox" v-for="(item,index) in list" :key="index">
				<view class="flex align-center">
					<view class="usrtbox">
						<image :src="item.avatar?item.avatar:'../../static/logo.png'" mode="aspectFill"></image>
						<view>{{item.userName}}</view>
					</view>
					<view class="tis">{{item.title}}</view>
				</view>
				<view class="sy">{{$t('Income.zhuan')}}{{item.money}}</view>
			</view>
			<empty v-if="list.length==0"></empty>
		</view>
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
				pages: 1,
				page: 1,
				limit: 30,
				money: 0
			}
		},
		onLoad() {
			uni.setNavigationBarTitle({
				title:this.$t('Income.title')
			})
			this.getMoney()
			this.getlist()
		},
		onShow() {

		},
		methods: {
			getlist() {
				let data = {
					page: this.page,
					limit: this.limit,
				}
				this.$Request.get("/app/userMoney/selectTeamList", data).then(res => {
					if (res.code == 0 && res.data) {
						this.pages = res.data.totalPage
						if (this.page == 1) {
							this.list = res.data.list
						} else {
							this.list = [...this.list, ...res.data.list]
						}
						uni.stopPullDownRefresh();
						uni.hideLoading()
					}
				});
			},
			gotx() {
				uni.navigateTo({
					url: '/my/wallet/index?index=2'
				})
			},
			// 我的收益余额
			getMoney() {
				this.$Request.get("/app/userMoney/selectMyMoney").then(res => {
					if (res.code == 0 && res.data) {
						console.log(res.data.money)
						this.money = res.data.money
					}
				});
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
			this.getlist()
		}
	}
</script>

<style lang="scss">
	page {
		background: #F2F2F2;
	}

	.box {
		margin: 20rpx 30rpx;
		padding: 50rpx 30rpx;
		background: #FFFFFF;
		border-radius: 16rpx;
		display: flex;
		align-items: end;
		justify-content: space-between;

		.boxleft {

			.tit {
				font-family: PingFang SC;
				font-weight: 500;
				font-size: 32rpx;
				color: #333333;
			}

			.num {
				font-family: DINPro;
				font-weight: bold;
				font-size: 50rpx;
				color: #333333;

				text {
					font-weight: 600;
					font-size: 30rpx;
				}
			}
		}

		.boxbtn {
			width: 200rpx;
			height: 74rpx;
			background: #FFF2F2;
			border-radius: 37rpx;
			font-family: PingFang SC;
			font-weight: bold;
			font-size: 28rpx;
			color: #FE6D70;
			display: flex;
			align-items: center;
			justify-content: center;
		}
	}

	.boxs {
		background: #FFFFFF;
		border-radius: 24rpx;
		margin: 20rpx 30rpx;
		padding: 30rpx;

		.tit {
			font-family: PingFang SC;
			font-weight: bold;
			font-size: 30rpx;
			color: #333333;
		}

		.itembox {
			display: flex;
			align-items: center;
			justify-content: space-between;
			margin: 20rpx 0 40rpx;

			.usrtbox {
				display: flex;
				align-items: center;
				// flex:2;

				image {
					width: 52rpx;
					height: 52rpx;
					border-radius: 50%;
					margin-right: 8rpx;
				}

				font-family: PingFang SC;
				font-weight: 500;
				font-size: 24rpx;
				color: #333333;

			}

			.tis {
				text-align: left;
				margin-left: 20rpx;
				// flex: 5;
			}

			.sy {
				width: 100rpx;
				// flex: 1;
				font-family: PingFang SC;
				font-weight: 500;
				font-size: 24rpx;
				color: #FF3838;
				text-align: left;
			}
		}
	}
</style>