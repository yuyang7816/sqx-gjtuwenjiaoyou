<template>
	<view class="">
		<!-- 吸顶 -->
		<u-sticky offsetTop="0">
			<view class="search-box">
				<u-search style="width: 100%;" :placeholder="$t('search.platit')" :focus="true" v-model="keyword"
					:show-action="true" :animation="true" shape="square" bg-color="#F5F5F5" color="#000000"
					:action-text="$t('index.qx')" @custom="goBack()" @search="doSearch(false)"></u-search>

			</view>
		</u-sticky>


		<view class="">
			<view class="padding-lr" v-if="list.length==0&&!keyword" style="background: #FFFFFF;"
				:style="{height: (screenHeight)+'px'}">
				<view class="flex align-centrer justify-between">
					<view>{{$t('search.history')}}</view>
					<image src="../static/search_dete.png" style="width: 30rpx;height: 30rpx;" mode="widthFix"
						@click="clicldete"></image>
				</view>
				<view class="flex align-centrer flex-wrap">
					<view class="box" @click="goSearch(item)" v-for="(item,index) in Historylist" :key="index">
						{{item}}
					</view>
				</view>
				<view v-if="Historylist.length==0" class="text-center">
					<image src="https://spjygj.xianmxkj.com/image/empty.png"
						style="width: 500rpx;height: 500rpx;margin: 0 auto;" mode="aspectFill"></image>
				</view>
			</view>
		</view>

		<view class="contbg">
			<userList v-if="list.length>0" :list="list" @success="goDetail"></userList>
		</view>

	</view>
</template>

<script>
	import configdata from '@/common/config.js';
	import empty from '@/components/empty.vue'
	import userList from '@/components/userList.vue'
	export default {
		components: {
			empty,
			userList
		},
		data() {
			return {
				defaultKeyword: "",
				keyword: "",
				keywordList: [], //搜索列表

				limit: 30,
				page: 1,
				userId: '',

				list: [],
				ggList: [],
				ggIndex: 0,
				showGG: '否',

				
				current: '',
				screenHeight: '',
				Historylist: []

			}
		},
		onLoad(e) {
			uni.setNavigationBarTitle({
				title:this.$t('search.title')
			})
			let systemInfo = uni.getSystemInfoSync();
			//获取手机系统状态栏高度
			this.screenHeight = systemInfo.screenHeight;
			// console.log(systemInfo)
			if (e.current) {
				this.current = e.current
			}
			if (uni.getStorageSync('token')) {
				this.getHistory()
			}

		},
		onShow() {
			this.invitationCode = uni.getStorageSync('invitationCode')
		},
		methods: {
			//点击记录搜索
			goSearch(item) {
				this.keyword = item
				this.doSearch()
			},
			clicldete() {
				if (!uni.getStorageSync('token')) {
					return
				}
				this.$Request.getT("/app/appSearchController/deleteAppSearch").then(res => {
					if (res.code == 0) {
						uni.showToast({
							title: this.$t('search.clear'),//清除成功
							icon: 'none'
						})
						this.getHistory()
					}
				});
			},
			getHistory() {
				this.$Request.getT("/app/appSearchController/selectAppSearchNum").then(res => {
					if (res.code == 0) {
						this.Historylist = res.data.userSearchName
					}
				});
			},
			// 跳转征友详情
			goDetail(item) {
				uni.navigateTo({
					url: '/package/pages/game/detail?userIssueId=' + item.userIssueId
				})
			},
			goNav(url) {
				if (uni.getStorageSync('token')) {
					if (url.indexOf('/pages/') !== -1 || url.indexOf('/my/') !== -1 || url.indexOf('/package/') !== -1) {
						uni.navigateTo({
							url
						})
					} else {
						//#ifndef H5
						uni.navigateTo({
							url: '/pages/index/webView?url=' + url
						});
						//#endif
						//#ifdef H5
						window.location.href = url;
						//#endif	
					}
				} else {
					uni.showModal({
						title: this.$t('modalTitle.wxts'),
						content: this.$t('login.tit'),
						cancelText: this.$t('index.qx'),
						confirmText: this.$t('index.sure'),
						success: function(res) {
							if (res.confirm) {
								console.log('用户点击确定');
								uni.navigateTo({
									url: '/pages/login/login'
								})
							} else if (res.cancel) {
								console.log('用户点击取消');
							}
						}
					})
				}
			},
			setMorKm(m) {
				var n = ''
				if (m) {
					if (m >= 1000) {
						n = (m / 1000).toFixed(0) + 'km'
					} else {
						n = parseInt(m) + 'm'
					}
				} else {
					n = '0m'
				}
				return n
			},
			//执行搜索
			doSearch(keyword) {
				if (!this.keyword) {
					uni.showToast({
						title: this.$t('search.planr'),//请输入查询内容
						icon: 'none'
					})
					return
				}
				let byUserId = uni.getStorageSync('userId') ? uni.getStorageSync('userId') : ''
				let data = {
					page: this.page,
					limit: this.limit,
					nickName: this.keyword,
					byUserId: byUserId
				}
				this.$Request.getT('/app/userIssue/selectUserIssueList', data).then(
					res => {
						if (res.code == 0) {
							this.pages = res.data.pages
							res.data.list.forEach((d, index) => {
								if (d.userImages) {
									let userImages = ''
									userImages = d.userImages.split(',')
									d.userImages = userImages[0]
								}
								d.num = this.generateRandomNumber()
							})
							
							if (this.page == 1) {
								this.list = res.data.list
							} else {
								this.list = [...this.list, ...res.data.list]
							}
						}
						uni.hideLoading();
						uni.stopPullDownRefresh();
					});

			},
			generateRandomNumber() {
				const min = 0;
				const max = 3;
				// 生成 min 到 max 之间的随机整数
				// Math.random() 函数返回一个大于等于 0 且小于 1 的随机浮点数。通过将其乘以 (max - min + 1)，我们得到一个大于等于 0 且小于等于 (max - min + 1) 的随机浮点数。	
				// 接着，我们将结果舍去小数部分，即使用 Math.floor() 方法对结果进行向下取整。
				// 最后，我们加上 min，这样就将取整后的结果偏移为在 min 到 max 之间的随机整数。
				const randomNumber = Math.floor(Math.random() * (max - min + 1) + min);
				return randomNumber;
			},
			goBack() {
				uni.navigateBack()
			},

		},
		onReachBottom: function() {
			if (this.keyword) {
				this.page = this.page + 1;
				this.doSearch(false);
			}

		},
		onPullDownRefresh: function() {
			this.page = 1;
			this.doSearch(false);
		},
	}
</script>
<style lang="less">
	page {
		background-color: #F2F2F2;
	}

	.search-box {
		padding: 30rpx;
		background-color: #FFFFFF;
	}

	.tit {
		font-family: PingFang SC;
		font-weight: bold;
		font-size: 28rpx;
		color: #333333;
	}

	.box {
		background: #F5F6FA;
		border-radius: 8rpx;
		font-family: PingFang SC;
		font-weight: 500;
		font-size: 24rpx;
		color: #333333;
		padding: 14rpx 30rpx;
		margin-top: 20rpx;
		margin-right: 20rpx;
	}

	.contbg {
		background: linear-gradient(to bottom, #FFFFFF 40%, #F2F2F2 100%);
	}
</style>