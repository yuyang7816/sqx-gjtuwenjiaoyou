<template>
	<view>
		<view class="view1" style="border-radius: 20upx;display: flex;flex-direction: row;" @click="goTixian">

			<view style="height: 100upx; width: 150upx;text-align: center;margin: 120upx 0 0 60upx;"
				v-if="erjiyongjin>0">
				<view style="font-size: 40rpx;color: #FE6D70;">{{ teamMoney }}</view>
				<view style="font-size: 28rpx;margin-top: 10rpx;">{{$t('team.allsy')}}</view>
			</view>
			<view style="height: 100upx; width: 150upx;text-align: center;margin: 120upx 0 0 250upx;" v-else>
				<view style="font-size: 40rpx;color: #FE6D70;">{{ teamMoney }}</view>
				<view style="font-size: 28rpx;margin-top: 10rpx;">{{$t('team.allsy')}}</view>
			</view>
			<view style="margin: 120upx 0 0 60upx;height: 100upx; width: 150upx;text-align: center;"
				v-if="erjiyongjin>0">
				<view style="font-size: 40rpx;color: #FE6D70;">{{ oneTeamMoney }}</view>
				<view style="font-size: 28rpx;margin-top: 10rpx;">{{$t('team.yjsy')}}</view>
			</view>
			<view style="margin: 120upx 0 0 60upx;height: 100upx; width: 150upx;text-align: center;"
				v-if="erjiyongjin>0">
				<view style="font-size: 40rpx;color: #FE6D70;">{{ twoTeamMoney }}</view>
				<view style="font-size: 28rpx;margin-top: 10rpx;">{{$t('team.ersy')}}</view>
			</view>
		</view>
		<view class="navbar" v-if="erjiyongjin>0">
			<view v-for="(item, index) in tabList" :key="index" class="nav-item" :class="{current: type == item.type}"
				@click="changeList(item.type)">
				{{item.text}}
			</view>
		</view>
		<view class="view2" style="border-radius: 20upx;margin-bottom: 50upx;">
			<view style="display: flex;flex-direction: row;padding: 20upx;">
				<view style="width: 15%;">{{$t('team.bh')}}</view>
				<view style="width: 20%;">{{$t('team.avatr')}}</view>
				<view style="width: 45%;">{{$t('team.nic')}}</view>
				<view style="width: 30%;text-align: center;">{{$t('team.jl')}}</view>
			</view>
			<view class="flex justify-between align-center padding" v-for="(item, index) in list" :key="index">
				<view style="width: 15%;">
					<view style="font-size: 28upx;margin-left: 15upx;margin-top: 6upx;">{{ index + 1 }}
					</view>
				</view>
				<view style="width: 20%;">
					<image :src="item.avatar?item.avatar:'../../static/logo.png'" class="round"
						style="width: 50rpx;height: 50rpx;"></image>
				</view>
				<view style="width: 45%;display: flex;flex-direction: row;align-items: center;">
					<view style="font-size: 28upx;width: 90%;overflow: hidden;">{{ item.userName }}</view>
				</view>
				<view style="width: 30%;text-align: center;display: flex;justify-content: center;align-items: center;"
					@click.stop="goList(item.userId)">
					<view style="font-size: 32upx;color: #333333;">{{$t('index.qian')}}{{ item.money ? item.money : 0 }}</view>
				</view>
			</view>
			<empty v-if="list.length==0" :content="$t('empty.zwsjs')"></empty>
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
				total: 0,
				first: 0,
				second: 0,
				list: [],
				page: 1,
				limit: 20,
				tabIndex: 1,
				checkReZhiShu: '否',
				checkReTuanZhang: '否',
				checkReFeiZhiShu: '否',
				scrollTop: false,
				tabList: [{
					state: 'zs',
					text: '',//一级
					type: 1,
					number: 0
				}, {
					state: 'fzs',
					text: '',//二级
					type: 2,
					number: 0
				}],
				type: 1,

				teamMoney: 0,
				oneTeamMoney: 0,
				twoTeamMoney: 0,
				yijiyongjin: '',
				erjiyongjin: '',
			}
		},
		onLoad() {
			uni.setNavigationBarTitle({
				title: this.$t('team.sy')
			})
			this.tabList[0].text = this.$t('team.yiji')
			this.tabList[1].text = this.$t('team.erji')
			// this.$queue.showLoading("加载中...");
			uni.showLoading({
				title:this.$t('loadingText.jzz')
			})
			
			this.getUserInfo()
			this.getTeamMoney()
			this.getList();
		},
		onPageScroll: function(e) {
			this.scrollTop = e.scrollTop > 200;
		},
		methods: {
			goList(userId) {
				uni.navigateTo({
					url: '/my/team/mysylist?byUserId=' + userId
				})
			},
			changeList(e) {
				this.page = 1
				this.type = e

				this.getList()
			},
			getUserInfo() {
				this.$Request.get("/app/user/selectUserById").then(res => {
					if (res.code == 0) {
						this.yijiyongjin = res.data.zhiRate ? res.data.zhiRate : 0;
						this.erjiyongjin = res.data.feiRate ? res.data.feiRate : 0;
					}
				});
			},
			getTeamMoney() {
				let data = {
					// type: this.type
				}
				this.$Request.getT('/app/userMoney/selectTeamStatistics', data).then(res => {
					if (res.code == 0) {

						this.teamMoney = res.data.teamMoney.toFixed(2)
						this.oneTeamMoney = res.data.oneTeamMoney.toFixed(2)
						this.twoTeamMoney = res.data.twoTeamMoney.toFixed(2)

					}
				});
			},
			getList() {
				uni.showLoading({
					title: this.$t('loadingText.jzz')//'加载中...'
				});
				let data = {
					page: this.page,
					limit: this.limit,
					type: this.type,
				}
				this.$Request.getT('/app/userMoney/selectTeamUserList', data).then(res => {
					if (res.code == 0 && res.data) {
						let data = res.data.list
						for (var i = 0; i < data.length; i++) {
							data[i].money = data[i].money.toFixed(2)
						}
						if (this.page == 1) {

							this.list = res.data.list
						} else {
							this.list = [...this.list, ...res.data.list]
						}
					}
					uni.hideLoading();
				});
			},
			goTixian() {
				uni.navigateTo({
					url: '/my/wallet/index?index=2'
				})
			}
		},
		onReachBottom: function() {
			this.page = this.page + 1;
			this.getList();
		},
		onPullDownRefresh: function() {
			this.page = 1;
			this.getList();
		}
	}
</script>

<style lang="less">
	page {
		background-color: #f2f2f2;
	}

	.view1 {
		background-color: #FFFFFF;
		width: 93%;
		height: 300upx;
		margin-left: 26upx;
		border-radius: 20upx;
		margin-top: 20upx;
		box-shadow: 7px 9px 34px rgba(0, 0, 0, 0.1);
	}

	.view2 {
		background-color: #FFFFFF;
		width: 93%;
		margin-left: 26upx;
		border-radius: 20upx;
		margin-top: 20upx;
		margin-bottom: 20upx;
	}

	.yaoqing_view {
		width: 95%;
		display: flex;
		position: fixed;
		bottom: 100rpx;
		justify-content: center;
	}


	.tui-tab-item-title {
		// color: #ffffff;
		font-size: 30rpx;
		height: 80rpx;
		line-height: 80rpx;
		flex-wrap: nowrap;
		white-space: nowrap;
	}

	.tui-tab-item-title-active {
		border-bottom: 1px solid #1EB05F;
		color: #1EB05F;
		font-size: 32upx;
		font-weight: bold;
		border-bottom-width: 6upx;
		text-align: center;
	}

	.item {
		background: #f5f5f5;
		padding: 32rpx;
		margin: 32rpx;
		font-size: 28rpx;
		box-shadow: 7px 9px 34px rgba(0, 0, 0, 0.1);
		border-radius: 16upx;
	}

	.navbar {
		display: flex;
		height: 40px;
		border-radius: 20upx;
		box-shadow: 0 1px 5px rgba(0, 0, 0, .06);
		position: relative;
		z-index: 10;
		margin: 20upx 24upx 0;
		border-radius: 16upx;
		overflow: hidden;

		.nav-item {
			flex: 1;
			display: flex;
			justify-content: center;
			align-items: center;
			height: 100%;
			font-size: 15px;
			// color: $font-color-dark;
			position: relative;

			&.current {
				// color: $base-color;
				background-color: #FFFFFF;

				&:after {
					content: '';
					position: absolute;
					left: 50%;
					bottom: 0;
					transform: translateX(-50%);
					width: 44px;
					height: 0;
					// border-bottom: 2px solid $base-color;
				}
			}
		}
	}
</style>