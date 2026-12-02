<template>
	<view>
		<!-- 顶部tab -->
		<view class="padding-bottom-sm mytab">
			<u-tabs :list="list" :scrollable="false" :current="current" @click="change"
				:activeStyle="{ color: '#FE6D70',  transform: 'scale(1.05)'}" lineColor="#FE6D70"></u-tabs>
		</view>

		<!-- #ifndef H5 -->
		<view :style="giftList.length!=0?'margin-top: 130rpx;':'' ">
		<!-- #endif -->
			<!-- #ifdef H5 -->
			<view :style="giftList.length!=0?'margin-top: 120rpx;':'' ">
			<!-- #endif -->
				<block v-for="(item,index) in giftList" :key="index">
					<view class="box">
						<view class="flex align-center">
							<image :src="item.giftImg?item.giftImg:'../../../static/logo.png'" style="width: 116rpx;"
								mode="widthFix"></image>
							<view class="margin-left-sm" style="width: 100%;">
								<view class="flex align-center justify-between">
									<view>{{item.giftName}}</view>
								</view>
								<view v-if="current == 0" style="color: #999999;font-size: 26rpx;"><text
										style="color: #333;"
										@click="goGuanZhuDetail(item.sendUserId)">{{item.sendUserName}}</text>{{$t('dt.zslw')}}{{item.giftName}}
								</view>
								<view v-else style="color: #999999;font-size: 26rpx;">{{$t('purse.give')}}<text style="color: #333;"
										@click="goGuanZhuDetail(item.userId)">{{item.userName}}</text>{{$t('dt.zslw')}}{{item.giftName}}
								</view>
								<view style="color: #999999;font-size: 26rpx;">{{$t('lw.zsdata')}}：{{item.createTime}}</view>
							</view>
						</view>
					</view>
				</block>
			</view>


			<empty v-if="giftList.length === 0" :content="$t('empty.zwjl')" show="false"></empty>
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
				list: [{
					name: ''//收到礼物
				}, {
					name: ''//送出礼物
				}],
				current: 0,
				page: 1,
				limit: 10,
				giftList: [],
				count: 0
			}
		},
		onLoad() {
			uni.setNavigationBarTitle({
				title:this.$t('lw.title')
			})
			this.list[0].name = this.$t('lw.sdlw')
			this.list[1].name = this.$t('lw.sclw')
			// this.$queue.showLoading("加载中...");
			uni.showLoading({
				title:this.$t('loadingText.jzz')
			})
			this.getgiftList();
		},
		methods: {
			change(e) {
				console.log(e)
				this.current = e.index;
				this.giftList = []
				this.page = 1
				this.getgiftList();
			},
			// 查询自己收到的礼物 
			getgiftList() {
				if (this.current == 0) {
					let data = {
						pageNum: this.page,
						pageSize: this.limit
					}
					this.$Request.postJson("/app/gift/selectGiftUser", data).then(res => {
						if (res.code === 0 && res.data) {
							if (this.page == 1) {
								this.giftList = res.data.list
							} else {
								res.data.list.forEach(d => {
									this.giftList.push(d);
								});
							}
							this.count = res.data.totalCount;
						}
						uni.stopPullDownRefresh();
						uni.hideLoading();
					});
				} else if (this.current == 1) {
					let data = {
						pageNum: this.page,
						pageSize: this.limit
					}
					this.$Request.postJson("/app/gift/selectGiftSendUser", data).then(res => {
						if (res.code === 0 && res.data) {
							this.totalCount = res.data.totalCount
							if (this.page == 1) {
								this.giftList = res.data.list
							} else {
								res.data.list.forEach(d => {
									this.giftList.push(d);
								});
							}
							this.count = res.data.totalCount;
						}
						uni.stopPullDownRefresh();
						uni.hideLoading();
					});
				}

			},
			goGuanZhuDetail(userId) {
				uni.navigateTo({
					url: '/my/gird/guanzhuDetail?userId=' + userId
				});
			},
		},
		onReachBottom: function() {
			if (this.giftList.length == this.count) {
				uni.showToast({
					title: this.$t('index.ddl'),//已经到底了
					icon: 'none'
				})
			} else {
				this.page = this.page + 1;
				this.getgiftList();
			}
		},
		onPullDownRefresh: function() {
			this.page = 1;
			this.getgiftList();
		}
	}
</script>

<style>
	.box {
		background: #ffffff;
		margin: 20upx 20upx;
		padding: 30upx;

		border-radius: 16upx;
	}

	.mytab {
		background: #ffffff;
		position: fixed;
		/* #ifndef H5 */
		top: 0;
		/* #endif */
		/* #ifdef H5 */
		top: 84upx;
		/* #endif */
		left: 0;
		right: 0;
		z-index: 999;
	}
</style>