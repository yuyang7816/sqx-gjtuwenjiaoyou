<template>
	<view style="padding-bottom: 50upx;">

		<view class="padding">
			<view class="bg text-white padding" style="border-radius: 24rpx;">
				<view class="text-lg">{{$t('purse.ye')}}</view>
				<view class="flex margin-top-sm">
					<view class="text-xxl" style="color: #333333;">{{money}}{{$t('index.yuan')}}</view>
				</view>
			</view>
			<view class="bg text-white padding margin-top-sm" style="border-radius: 24rpx;">
				<view class="text-lg margin-bottom">{{$t('purse.txje')}}</view>
				<input :placeholder="$t('purse.platxje')" v-model="moneyNum">
			</view>

			<view class="padding-left-sm text-grey margin-top">{{placeholder}}</view>
			<view class="btn" @click="goRenzheng">{{$t('Income.ljtx')}}</view>



			<view class="selectClass flex align-center justify-center">
				<view class="selectClass-box">
					<view @click="goNav('/my/wallet/yinhangka')"
						class="selectClass-box-item flex align-center justify-between">
						<view class="selectClass-box-item-l flex align-center">
							<image src="../static/txzh.png" mode=""></image>
							{{$t('purse.txzh')}}
						</view>
						<view class="">
							<u-icon name="arrow-right" color="#999999" size="16"></u-icon>
						</view>
					</view>
					<view @click="goNav('/my/wallet/cashList')"
						class="selectClass-box-item flex align-center justify-between">
						<view class="selectClass-box-item-l flex align-center">
							<image src="../static/txjl.png" mode=""></image>
							{{$t('purse.txjl')}}
						</view>
						<view class="">
							<u-icon name="arrow-right" color="#999999" size="16"></u-icon>
						</view>
					</view>
					<view @click="goNav('/my/wallet/mymoneydetail')"
						class="selectClass-box-item flex align-center justify-between">
						<view class="selectClass-box-item-l flex align-center">
							<image src="../static/qbmx.png" mode=""></image>
							{{$t('purse.qbmx')}}
						</view>
						<view class="">
							<u-icon name="arrow-right" color="#999999" size="16"></u-icon>
						</view>
					</view>
				</view>
			</view>

		</view>


		<!-- <view class="flex justify-around margin-top text-white">
			<view @click="goNav('/my/wallet/zhifubao')" >提现账号</view>
			
			<view @click="goNav('/my/wallet/mymoneydetail')">钱包明细</view>
			<view @click="goNav('/my/wallet/cashList')">提现记录</view>
		</view> -->

	</view>
</template>

<script>
	export default {
		data() {
			return {
				money: 0,
				charge: 0, //提现手续费
				maxMoney: 0, //最高提现额度
				minMoney: 0, //最低提现额度
				moneyNum: '',
				placeholder: '',

				recipient: '',
				bankNumber: '',
				bankName: '',
				bankAddress: '',

				rzstatus: '',

			}
		},
		onLoad(option) {
			uni.setNavigationBarTitle({
				title: this.$t('purse.title')
			})


		},
		onShow() {
			this.getUserInfo()
			this.getMoney()
			this.getCharge()
			this.getMinMoney()
			this.getMaxMoney()
			this.getRenZhengStatus()

		},
		methods: {
			//判断认证状态
			getRenZhengStatus() {
				this.$Request.getT('/app/userCertification/queryInsert').then(res => {
					if (res.code == 0) {
						if (res.data) {
							this.rzstatus = res.data.status
						}
					}
				})
			},
			//搭子认证
			goRenzheng() {
				// console.log(this.consortiaId>0,'this.consortiaId')
				if (this.rzstatus !== '' && Number(this.rzstatus) === 0) { //审核中
					uni.showModal({
						title: this.$t('modalTitle.wxts'),
						content: this.$t('purse.rzshz') + '？', //认证审核中，是否查看详情						
						confirmText: this.$t('purse.ckxq'), //查看详情
						cancelText: this.$t('index.qx'),
						complete(ret) {
							if (ret.confirm) {
								uni.navigateTo({
									url: '/my/renzheng/index?cashType=1'
								})
							}
						}
					})
					return
				} else if (this.rzstatus !== '' && Number(this.rzstatus) === 1) { //已认证
					this.cashMoney()
				} else if (this.rzstatus !== '' && Number(this.rzstatus) === 2) { //已拒绝
					uni.showModal({
						title: this.$t('modalTitle.wxts'),
						content: this.$t('purse.rzbjj') + '？', //认证被拒绝，请修改后重新提交						
						confirmText: this.$t('purse.qxg'), //去修改
						cancelText: this.$t('index.qx'),
						complete(ret) {
							if (ret.confirm) {
								uni.navigateTo({
									url: '/my/renzheng/index?cashType=1'
								})
							}
						}
					})
					return
				} else {
					uni.showModal({
						title: this.$t('modalTitle.wxts'),
						content: this.$t('purse.qrz'), //按照相关规定！用户需要进行实名认证后才可提现！				
						confirmText: this.$t('purse.qrx'), //去认证
						cancelText: this.$t('index.qx'),
						complete(ret) {
							if (ret.confirm) {
								uni.navigateTo({
									url: '/my/renzheng/index?cashType=1'
								})
							}
						}
					})
				}

			},
			getUserInfo() {
				this.$Request.get("/app/user/selectUserById").then(des => {
					if (des.code == 0) {
						this.recipient = des.data.recipient
						this.bankNumber = des.data.bankNumber
						this.bankName = des.data.bankName
						this.bankAddress = des.data.bankAddress

					}
				});
			},
			// 提现手续费
			getCharge() {
				this.$Request.get("/app/common/type/152").then(res => {
					if (res.code == 0) {
						this.charge = parseFloat(res.data.value)
						this.placeholder = this.$t('purse.sxf') + ':' + parseFloat(this.charge * 100).toFixed(
								0) + '%' + ',' + this.$t('purse.mintx') + ':' +
							this.minMoney * 1 + ',' + this.$t('purse.maxtx') + ':' + this.maxMoney * 1
					}
				});
			},
			// 最低提现额度
			getMinMoney() {
				this.$Request.get("/app/common/type/112").then(res => {
					if (res.code == 0) {
						this.minMoney = parseFloat(res.data.value)
						this.placeholder = this.$t('purse.sxf') + ':' + parseFloat(this.charge * 100).toFixed(
								0) + '%' + ',' + this.$t('purse.mintx') + ':' +
							this.minMoney * 1 + ',' + this.$t('purse.maxtx') + ':' + this.maxMoney * 1
					}
				});
			},
			// 最高提现额度
			getMaxMoney() {
				this.$Request.get("/app/common/type/153").then(res => {
					if (res.code == 0) {
						this.maxMoney = parseFloat(res.data.value)
						this.placeholder = this.$t('purse.sxf') + ':' + parseFloat(this.charge * 100).toFixed(
								0) + '%' + ',' + this.$t('purse.mintx') + ':' +
							this.minMoney * 1 + ',' + this.$t('purse.maxtx') + ':' + this.maxMoney * 1
					}
				});
			},
			goNav(url) {
				uni.navigateTo({
					url
				})
			},

			// 我的余额
			getMoney() {
				this.$Request.get("/app/userMoney/selectMyMoney").then(res => {
					if (res.code == 0 && res.data) {
						console.log(res.data.money)
						this.money = res.data.money
					}
				});
			},
			// 提现
			cashMoney() {
				if (!this.moneyNum) {
					uni.showToast({
						icon: 'none',
						title: this.$t('purse.platxje') //'请输入提现金额'
					})
					return
				}
				if (this.moneyNum > this.money * 1) {
					uni.showToast({
						icon: 'none',
						title: this.$t('purse.yebz') //'您的余额不足'
					})
					return
				}
				if (this.moneyNum < this.minMoney || this.moneyNum > this.maxMoney * 1) {
					uni.showToast({
						icon: 'none',
						title: this.$t('purse.surenum') //'请输入正确的金额'
					})
					return
				}

				let that = this

				if (!that.recipient && !that.bankNumber && !that.bankName && !that.bankAddress) {
					uni.navigateTo({
						url: '/my/wallet/yinhangka'
					})
					return
				}

				that.sp = (that.moneyNum * that.charge).toFixed(2)
				uni.showModal({
					title: that.$t('purse.wxst'), //提现申请提示
					content: that.$t('purse.bctx') + that.moneyNum + that.$t('index.yuan') + '，' + that.$t(
						'purse.fwf') + that.sp + that.$t('index.yuan') + '，' + that.$t('purse.sftx') + '？',
					success: function(res) {
						if (res.confirm) {
							that.$Request.get("/app/cash/cashMoney", {
								money: that.moneyNum,
								classify: 4
							}).then(res => {
								if (res.code == 0) {
									uni.showToast({
										icon: 'none',
										title: res.msg
									})
									that.moneyNum = null
								} else {
									uni.showToast({
										icon: 'none',
										title: res.msg
									})
								}
								that.getMoney()
							});
						} else if (res.cancel) {
							console.log('用户点击取消');
						}
					}
				});

			}
		}
	}
</script>

<style lang="less">
	.bg {
		background: #FFFFFF;
	}

	.btn {
		width: 100%;
		height: 100upx;
		background: linear-gradient(111deg, #FE6D70 0%, #FC8C80 100%);
		color: #FFFFFF;
		border-radius: 44upx;
		text-align: center;
		line-height: 100upx;
		margin-top: 40upx;
		font-weight: bold;
		font-size: 28upx;
		border-radius: 50rpx;
	}

	.selectClass {
		width: 100%;
		height: auto;
		margin-top: 20rpx;

		.selectClass-box {
			width: 100%;
			height: 100%;
			background-color: #FFFFFF;
			border-radius: 24rpx;
			padding: 0 24rpx;
		}

		.selectClass-box-item {
			width: 100%;
			margin: 30rpx 0;
		}

		.selectClass-box-item-l {
			image {
				width: 60rpx;
				height: 60rpx;
				border-radius: 50%;
				margin-right: 20rpx;
			}
		}
	}
</style>