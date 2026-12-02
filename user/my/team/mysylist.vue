<template>
	<view>
		<view style="text-align: left;padding-bottom: 10rpx;">
			<view v-for="(item, index) in list" :key="index" class="item">
				<view>

					<view style="font-size: 28upx;">
						<view style="margin-bottom: 8upx">{{item.title}}</view>

						<view style="margin-bottom: 8upx">{{item.content}}</view>
						<view style="margin-bottom: 8upx"> {{$t('purse.cjsj')}}：{{item.createTime}}</view>
						<view style="margin-bottom: 8upx;text-align: right;">
							<text v-if="item.type == 1" style="color: #9176ff;font-size: 32upx;font-weight: 600"><text
									class="text-olive">+</text>{{item.money}}</text>
							<text v-if="item.type == 2" style="color: #9176ff;font-size: 32upx;font-weight: 600"><text
									class="text-red">-</text>{{item.money}}</text>
						</view>
					</view>
				</view>
			</view>

			<empty v-if="list.length == 0" :content="$t('empty.zwmx')"></empty>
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
				page: 1,
				limit: 10,
				tabIndex: 1,
				checkReZhiShu: '否',
				checkReTuanZhang: '否',
				checkReFeiZhiShu: '否',
				scrollTop: false,

				count: 0,
				byUserId: ''
			}
		},
		onLoad(option) {
			uni.setNavigationBarTitle({
				title: this.$t('Income.title')
			})
			uni.showLoading({
				title: this.$t('loadingText.jzz')
			})
			// this.$queue.showLoading("加载中...");
			if (option.byUserId) {
				this.byUserId = option.byUserId
				this.getList();
			}

		},
		onPageScroll: function(e) {
			this.scrollTop = e.scrollTop > 200;
		},
		methods: {

			getList() {
				let data = {
					page: this.page,
					limit: this.limit,
					byUserId: this.byUserId,
					classify: 1,
				}
				this.$Request.getT('/app/userMoney/selectConsortiaPersonMoneyDetails', data).then(res => {
					if (res.code == 0 && res.data) {
						if (this.page == 1) {
							this.list = res.data.records
						} else {
							this.list = [...this.list, ...res.data.records]
						}
						this.count = res.data.total
					}
					uni.hideLoading();
					uni.stopPullDownRefresh();
				});
			}
		},
		onReachBottom: function() {
			if (this.list.length == this.count) {
				uni.showToast({
					title: this.$t('index.ddl'), // '已经到底了',
					icon: 'none'
				})
			} else {
				this.page = this.page + 1;
				this.getList();
			}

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
		background: #ffffff;
		padding: 32rpx;
		margin: 32rpx;
		font-size: 28rpx;
		box-shadow: 7px 9px 34px rgba(0, 0, 0, 0.1);
		border-radius: 16upx;
	}
</style>