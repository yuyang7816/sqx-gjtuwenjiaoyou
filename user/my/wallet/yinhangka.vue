<template>
	<view class="container">
		<list-cell :title="$t('wallet.userna')" type="text" :placeholder="$t('wallet.yhkname')"
			v-model="recipient"></list-cell>
		<list-cell :title="$t('wallet.yhk')" type="number" :placeholder="$t('wallet.yhknum')"
			v-model="bankNumber"></list-cell>
		<list-cell :title="$t('wallet.yhmc')" type="text" :placeholder="$t('wallet.yhkyhname')"
			v-model="bankName"></list-cell>
		<list-cell :title="$t('wallet.khh')" type="text" :placeholder="$t('wallet.yhkyhhu')"
			v-model="bankAddress"></list-cell>

		<wButton :text="$t('wallet.bdzh')" :rotate="logining" @click.native="toLogin()"></wButton>
		<view style="padding: 32upx 64upx;font-size: 24upx;color: #999999;">{{$t('modalTitle.wxts')}}：{{$t('wallet.top')}}
		</view>
	</view>
</template>

<script>
	import listCell from '@/components/com-input';
	import wButton from '@/my/components/watch-login/watch-button.vue'; //button
	export default {
		components: {
			listCell,
			wButton
		},
		data() {
			return {
				// bankCardAddress: '',
				// bankCarUserName: '',
				zhengjian: [],
				index_zj: 0,
				// mobile: '',
				// userName: '',
				logining: false,
				recipient: '',
				bankNumber: '',
				bankName: '',
				bankAddress: ''
			}
		},
		onLoad() {
			uni.setNavigationBarTitle({
				title: this.$t('purse.txzh')
			})
			let userId = this.$queue.getData("userId");
			if (userId) {
				this.$Request.getT('/app/user/selectUserById').then(res => {
					console.log(res)
					if (res.code == 0) {
						if (res.data.recipient) {
							this.recipient = res.data.recipient;
						}

						if (res.data.bankNumber) {
							this.bankNumber = res.data.bankNumber;
						}

						if (res.data.bankName) {
							this.bankName = res.data.bankName;
						}

						if (res.data.bankAddress) {
							this.bankAddress = res.data.bankAddress;
						}
					}
				});
			}

		},
		methods: {
			bindPickerChange: function(e) {
				console.log(e)
				this.index_zj = e.target.value;
				this.userName = this.zhengjian[this.index_zj];
			},
			inputChange(e) {
				const key = e.currentTarget.dataset.key;
				this[key] = e.detail.value;
			},
			navBack() {
				uni.navigateBack();
			},

			toLogin() {
				let userId = this.$queue.getData("userId");
				let token = uni.getStorageSync("token");
				
				if (!this.recipient) {
					this.$queue.showToast(this.$t('wallet.yhkname'));
				} else if (!this.bankNumber) {
					this.$queue.showToast(this.$t('wallet.yhknum'));
				} else if (!this.bankName) {
					this.$queue.showToast(this.$t('wallet.yhkyhname'));
				} else if (!this.bankAddress) {
					this.$queue.showToast(this.$t('wallet.yhkyhhu'));
				} else {
					this.$queue.showLoading(this.$t('loadingText.jzz'));
					this.$Request.postJson("/app/user/updateUser", {
						recipient: this.recipient,
						bankNumber: this.bankNumber,
						bankName: this.bankName,
						bankAddress: this.bankAddress,
					}).then(
						res => {
							if (res.code === 0) {
								uni.setStorageSync('recipient', this.recipient)
								uni.setStorageSync('bankNumber', this.bankNumber)
								uni.setStorageSync('bankName', this.bankName)
								uni.setStorageSync('bankAddress', this.bankAddress)
								this.$queue.showToast(this.$t('user.baocun'));
								setTimeout(d => {
									this.navBack();
								}, 1000)

							} else {
								this.$queue.showToast(res.msg)
							}
							uni.hideLoading();
						});
				}
			},
		},

	}
</script>

<style lang='scss'>
	page {
		background: #FFFFFF;
	}

	.tui-line-cell {
		width: 80%;
		box-sizing: border-box;
		display: flex;
		align-items: center;
		border-bottom: 2upx solid #f2f2f2;
		font-size: 34rpx;
		padding: 0 60rpx 16upx;
	}

	.tui-title {
		line-height: 32rpx;
		min-width: 120rpx;
		flex-shrink: 0;
	}

	.tui-input {
		font-size: 32rpx;
		color: #333;
		padding-left: 40rpx;
		flex: 1;
	}

	.container {
		padding-top: 32upx;
		position: relative;
		width: 100%;
		height: 100%;
		overflow: hidden;
		background: #fff;
	}

	.confirm-btn {
		width: 300px;
		height: 42px;
		line-height: 42px;
		border-radius: 30px;
		margin-top: 70upx;
		background: #e10a07;
		color: #fff;
		font-size: 24rpx;

		&:after {
			border-radius: 60px;
		}
	}
</style>