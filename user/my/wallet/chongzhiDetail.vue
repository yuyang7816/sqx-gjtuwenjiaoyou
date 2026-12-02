<template>
	<view>
		<!-- #ifdef H5 -->
		<u-sticky bgColors="#FFFFFF" offsetTop="0" :customNavHeight="0" zIndex="99">
		<!-- #endif -->
			<!-- #ifndef H5 -->
			<u-sticky bgColors="#FFFFFF" offsetTop="0" :customNavHeight="0" zIndex="99">
			<!-- #endif -->
				<u-tabs :list="tablist" :scrollable="false" :current="current" lineColor="#FE6D70" :activeStyle="{
				color:'#FE6D70',fontSize:'30rpx', fontWeight: 'bold',
			}" :inactiveStyle="{
				color:'#666666',fontSize:'30rpx'
			}" @change="tabchange"></u-tabs>
			</u-sticky>
			<view class="margin-top" style="text-align: left;padding-bottom: 10rpx;">
				<view v-for="(item, index) in list" :key="index" class="item" v-if="current==0">
					<view class="flex align-center justify-between">
						<view>
							<view style="margin-bottom: 8upx;color: #333333;font-size:30rpx;">{{item.title}}</view>
							<view style="color: #999999;font-size: 24rpx;">{{item.createTime}}</view>
						</view>
						<view style="margin-bottom: 8upx;text-align: right;">
							<text v-if="item.type == 1">+</text>
							<text v-if="item.type == 2">-</text>
							{{item.coinNum?item.coinNum:'0'}}{{$t('purse.bi')}}
						</view>
					</view>
				</view>

				<view v-for="(item, index) in list" :key="index" class="item" v-if="current==1">
					<view class="flex align-center justify-between">
						<view v-if="item.classify==6">
							<view style="margin-bottom: 8upx;color: #333333;" v-if="item.classify != 7">
								{{$t('purse.give')}}{{item.userName}}{{$t('purse.zsyg')}}{{item.giftName?item.giftName:$t('purse.lw')}}</view>
							<view style="margin-bottom: 8upx;color: #333333;" v-if="item.classify == 7">
								{{item.title}}
							</view>
							<view class="flex align-center margin-bottom-xs">
								<image :src="item.avatar?item.avatar:'../../static/logo.png'"
									style="width: 32rpx;height: 32rpx;border-radius: 50%;"></image>
								<view style="color: #999999;" class="margin-left-xs">{{item.userName}}</view>
							</view>
							<view style="color: #999999;font-size: 24rpx;"> {{item.createTime}}</view>
						</view>
						<view v-if="item.classify==2">
							<view>{{item.title}}</view>
							<view style="color: #999999;font-size: 24rpx;"> {{item.createTime}}</view>
						</view>
						<view style="margin-bottom: 8upx;text-align: right;">
							<text v-if="item.type == 1">+</text>
							<text v-if="item.type == 2">-</text>
							{{item.money}}{{$t('purse.bi')}}
						</view>
					</view>
				</view>

				<empty v-if="list.length == 0&&current==1" :content="$t('empty.zwjl')"></empty>
				<empty v-if="list.length == 0&&current==0" :content="$t('empty.zwjl')"></empty>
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
				tablist: [{
					name: ''//充值记录
				}, {
					name: ''//消费记录
				}],
				current: 0,
				customNavHeight: 98,
				statusBarHeight: 0,

				list: [],
				page: 1,
				limit: 10,
				tabIndex: 1,
				checkReZhiShu: '否',
				checkReTuanZhang: '否',
				checkReFeiZhiShu: '否',
				scrollTop: false,
				
			}
		},
		onLoad() {
			uni.setNavigationBarTitle({
				title: this.$t('purse.mxjl')
			})
			this.tablist[0].name = this.$t('purse.czjl')
			this.tablist[1].name = this.$t('purse.xfjl')
			// this.$queue.showLoading("加载中...");
			uni.showLoading({
				title:this.$t('loadingText.jzz')
			})
			this.getList();
			// #ifndef H5
			//因为手机状态栏高度的偏差，需要对条件粘性布局进行调整
			//获取手机系统信息
			let systemInfo = uni.getSystemInfoSync();
			//获取手机系统状态栏高度
			this.statusBarHeight = systemInfo.statusBarHeight;
			// 判断系统状态栏高度是否小于47
			if (this.statusBarHeight <= 47) {
				// 如果小于，则粘性布局距离顶部的距离等于导航栏的高度（88）-47跟系统导航栏的差
				this.customNavHeight = 88 - (47 - this.statusBarHeight)
			}
			console.log(this.customNavHeight, '宽')
			
			// #endif
		},
		onPageScroll: function(e) {
			this.scrollTop = e.scrollTop > 200;
		},
		methods: {
			tabchange(e) {
				console.log(e)
				this.current = e.index
				this.list = []
				this.page = 1
				this.getList();
			},
			getList() {
				if (this.current == 0) {
					let userId = this.$queue.getData('userId');
					let data = {
						pageNum: this.page,
						pageSize: this.limit,
					}
					this.$Request.postJson('/app/coin/queryRecord', data).then(res => {
						if (res.code === 0) {
							if (this.page === 1) {
								this.list = res.data.list;
							} else {
								this.list = [...this.list, ...res.data.list];
							}
						}
						uni.stopPullDownRefresh();
						uni.hideLoading();
					});
				} else {
					let userId = this.$queue.getData('userId');
					let data = {
						pageNum: this.page,
						pageSize: this.limit,
					}
					this.$Request.postJson('/app/coin/sendGiftRecord', data).then(res => {
						if (res.code === 0) {

							if (this.page === 1) {
								this.list = res.data.list;
							} else {
								this.list = [...this.list, ...res.data.list];
							}
						}
						uni.stopPullDownRefresh();
						uni.hideLoading();
					});
				}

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
		background: #FFFFFF;
	}

	.tui-tab-item-title {
		color: #ffffff;
		font-size: 30rpx;
		height: 80rpx;
		line-height: 80rpx;
		flex-wrap: nowrap;
		white-space: nowrap;
	}

	.tui-tab-item-title-active {
		border-bottom: 1px solid #5E81F9;
		color: #5E81F9;
		font-size: 32upx;
		font-weight: bold;
		border-bottom-width: 6upx;
		text-align: center;
	}

	.item {
		margin: 32rpx;
		font-size: 28rpx;
		border-bottom: 1px solid #E6E6E6;
		padding-bottom: 30rpx;
	}
</style>