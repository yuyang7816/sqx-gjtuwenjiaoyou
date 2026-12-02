<template>
	<view class="margin-sm">
		<view class="bg padding">
			<view class="box">
				<view class="tit">总资金(元)</view>
				<view class="pri"><text>{{money?money:'0'}}</text> 元</view>
			
			</view>
			<view class="flex align-center justify-between padding-top">
				<view>
					<view class="padding-bottom-xs">可用资金(元)</view>
					<view class="text-bold" style="font-size: 48rpx;">{{money?money:'0'}}</view>
				</view>
				<view class="flex align-center">
					<view class="tx" @click="goTo('/my/wallet/index?index=2')">提现</view>
					<!-- <view class="cz" @click="goTo('/my/wallet/index?index=1')">充值</view> -->
				</view>
			</view>
		</view>

		<!-- 我的列表 -->
		<view class="mylist">
			<view class="list_box" @click="goTo('/my/wallet/mymoneydetail')">
				<view class="list_left">
					<view class="margin-right-xs">
						<image src="../static/zijin.png" style="width: 44rpx;height: 44rpx;"></image>
					</view>
					<view class="t">钱包明细</view>
				</view>
				<view class="">
					<image src="../static/icon_go.png" style="width: 18rpx;height: 32rpx;"></image>
				</view>
			</view>
			<view class="list_box" @click="goTo('/my/wallet/zhifubao')">
				<view class="list_left">
					<view class="margin-right-xs">
						<image src="../static/zhanghao.png" style="width: 48rpx;height: 34rpx;"></image>
					</view>
					<view class="t">提现账号</view>
				</view>
				<view class="">
					<image src="../static/icon_go.png" style="width: 18rpx;height: 32rpx;"></image>
				</view>
			</view>
			<view class="list_box" @click="goTo('/my/wallet/cashList')">
				<view class="list_left">
					<view class="margin-right-xs">
						<image src="../static/tixian.png" style="width: 44rpx;height: 52rpx;"></image>
					</view>
					<view class="t" style="margin-left: 4rpx;">提现记录</view>
				</view>
				<view class="">
					<image src="../static/icon_go.png" style="width: 18rpx;height: 32rpx;"></image>
				</view>
			</view>

		</view>
	</view>
</template>

<script>
	export default {
		data() {
			return {
				money: 0,
				mylist: [{
					id: 1,
					name: '保证金',
					image: '../../../static/rider/qqq.png'
				}, {
					id: 2,
					name: '账户明细',
					image: '../../../static/rider/qq.png'
				}],
				shangxian: '是',
				moneys:0
			}
		},
		onLoad() {
			this.shangxian = uni.getStorageSync('shangxian')
		},
		onShow() {
			this.getMoney()
			// this.getUserInfo()
		},
		methods: {
			// 获取个人信息
			getUserInfo() {
				this.$Request.getT("/app/userinfo/findUserInfoById").then(res => {
					if (res.code == 0) {
						// this.balance = res.data.balance
					} else {
						this.$queue.logout();
						uni.showModal({
							showCancel: false,
							title: '登录失败',
							content: res.msg,
						});
					}
				});
			},
			goTo(url){
				uni.navigateTo({
					url
				})
			},
			// 我的余额
			getMoney() {
				this.$Request.get("/app/userMoney/selectMyMoney").then(res => {
					if (res.code == 0 && res.data) {
						this.money = res.data.money
					}
				});
				this.$Request.get("/app/userMoney/selectMyProfit").then(res => {
					if (res.code == 0 && res.data) {
						this.moneys = res.data
					}
				});
			},
			bindTxmoney() {
				uni.navigateTo({
					url: '/pages/riderMy/myAccount/Txmoney/Txmoney'
				})
			},
		}
	}
</script>

<style lang="less">
	page {
		background: #F5F5F5;
	}

	.bg {
		background: #FFFFFF;
	}

	.box {
		// width: 690rpx;
		// height: 312rpx;
		background: #000000;
		border-radius: 16rpx;
		color: #FFFFFF;
		// text-align: center;
		padding: 50rpx 40rpx 30rpx;


		.tit {
			font-size: 32rpx;
			font-family: PingFang SC;
			font-weight: 500;
		}

		.pri {
			margin-top: 20rpx;

			text {
				font-size: 68rpx;
				font-family: DINPro;
				font-weight: 500;
				color: #FFFFFF;
				margin-right: 10rpx;
			}
		}
	}

	.tx {
		width: 160rpx;
		height: 70rpx;
		border: 3rpx solid #000000;
		border-radius: 8rpx;
		text-align: center;
		line-height: 70rpx;
		color: #000000;
	}

	.cz {
		width: 160rpx;
		height: 70rpx;
		border-radius: 8rpx;
		text-align: center;
		line-height: 70rpx;
		color: #FFFFFF;
		margin-left: 20rpx;
		background: #1EB05F;
	}


	/* 我的列表 */
	.mylist {
		background-color: #FFFFFF;
		margin-top: 20rpx;
		padding: 30rpx 28rpx;
	}

	.list_box {
		display: flex;
		height: 95rpx;
		align-items: center;
	}

	.list_left {
		flex: 1;
		display: flex;
		justify-content: left;
		align-items: center;
		.t{
			letter-spacing: 1rpx;
		}
	}
</style>