<template>
	<view style="text-align: left;padding-bottom: 10rpx;">
		<view v-for="(item, index) in list" :key="index" class="item">
			<view>
				<view style="margin-bottom: 8upx;text-align: right;">
					<text style="margin-bottom: 8upx;color: #AC75FE" v-if="item.state==1"> {{$t('purse.txok')}}</text>
					<text style="margin-bottom: 8upx;color: #AC75FE" v-if="item.state==0"> {{$t('purse.txz')}}</text>
					<text style="margin-bottom: 8upx;color: #AC75FE" v-if="item.state==-1"> {{$t('purse.txerr')}}</text>
				</view>

				<view style="color: #999999;font-size: 28upx;">
					
					<view style="margin-bottom: 8upx"> {{$t('wallet.userna')}}：{{item.recipient}}</view>
					<view style="margin-bottom: 8upx"> {{$t('wallet.yhk')}}：{{item.bankNumber}}</view>
					<view style="margin-bottom: 8upx"> {{$t('wallet.yhmc')}}：{{item.bankName}}</view>
					<view style="margin-bottom: 8upx"> {{$t('wallet.khh')}}：{{item.bankAddress}}</view>
					
					<view style="margin-bottom: 8upx"> {{$t('purse.txdata')}}：{{item.createAt}}</view>
					<view style="margin-bottom: 8upx" v-if="item.state==1">{{$t('purse.cgdata')}} {{item.outAt}}</view>
					<view style="margin-bottom: 8upx;color: #e10a07" v-if="item.state==-1">{{item.refund}}</view>
					<view style="margin-bottom: 8upx;text-align: right;">
						<text style="color: #FF6F1B;font-size: 32upx;font-weight: 600"> {{$t('index.qian')}}{{item.money}}</text>
					</view>
				</view>

			</view>
		</view>
		<empty v-if="list.length === 0" :content="$t('purse.zwjl')" show="false"></empty>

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
				limit: 10
			}
		},
		onLoad: function(e) {
			uni.setNavigationBarTitle({
				title:this.$t('purse.txjl')
			})
			uni.showLoading({
				title:this.$t('loadingText.jzz')
			})
			// this.$queue.showLoading("加载中...");
			this.getMoney();
		},
		methods: {
			getMoney() {
				let that = this;
				let token = that.$queue.getData("token");
				let userId = that.$queue.getData("userId");
				if (token) {
					//可以提现金额查询预估收入查询
					let data = {
						page: that.page,
						limit: that.limit
					}
					that.$Request.getT("/app/cash/selectPayDetails", data).then(res => {
						if (res.code === 0 && res.data) {
							if (that.page == 1) {
								that.list = res.data.list;
							} else {
								that.list = [...that.list, ...res.data.list]
							}
						}
						uni.stopPullDownRefresh();
						uni.hideLoading();
					});
				}

			},
		},
		onReachBottom: function() {
			this.page = this.page + 1;
			this.getMoney();
		},
		onPullDownRefresh: function() {
			this.page = 1;
			this.getMoney();
		}

	}
</script>

<style lang='scss'>
	@import "../../static/css/index.css";

	page {
		background: #f2f2f2;
	}

	.item {
		background: #FFFFFF;
		padding: 32rpx;
		margin: 32rpx;
		font-size: 28rpx;
		/* box-shadow: 7px 9px 34px rgba(0, 0, 0, 0.1); */
		border-radius: 16upx;
	}
</style>