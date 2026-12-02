<template>
	<view style="padding-bottom: 120rpx;">
		<!-- #ifndef H5 -->
		<!-- 自定义底部导航栏 -->
		<u-navbar :title="$t('index.title')" :placeholder="true" :bgColor="bgColor">
			<view class="u-nav-slot" slot="left"></view>
		</u-navbar>

		<!-- #endif -->
		<!-- 吸顶 -->
		<!-- #ifdef H5 -->
		<u-sticky customNavHeight="0">
		<!-- #endif -->
			<!-- #ifndef H5 -->
			<u-sticky>
			<!-- #endif -->
				<view class="bgColorTop">
					<!-- 搜索 -->
					<view class="headbox">
						<view class="">
							<u-tabs :list="tablist" :scrollable="false" :itemStyle="itemStyle" :inactiveStyle="{
							'color':'#999999'
						}" :activeStyle="{
							'color':'#000000',
							'font-size':'30rpx',
							'font-weight':'800'
						}" lineColor="#F46B72" @click="click"></u-tabs>
						</view>
					</view>
				</view>

			</u-sticky>
			<!-- 数据列表 -->

			<userList v-if="list.length>0" :list="list" @success="goDetail" :current="3"></userList>
			<!-- 暂无数据 -->
			<empty v-if="list.length==0"></empty>

	</view>
</template>

<script>
	import empty from '@/components/empty.vue'
	import userList from '@/components/userList.vue'
	export default {
		components: {
			empty,
			userList
		},
		data() {
			return {
				bgColor: 'linear-gradient(90deg, #FEE3ED 0%, #FFF4FA 100%)',
				actionStyle: {
					'fontSize': '24rpx'
				},
				city: '',
				keyword: '',

				fixeds: false,

				tablist: [{
					id: '',
					name: ''//视频特惠
				}],
				current: 0,
				itemStyle: {
					'height': '35px'
				},

				page: 1,
				limit: 10,
				pages: 1,
				list: [],
				jylist: [],



			}
		},
		//判断粘性布局是否触顶
		onPageScroll(e) {
			// console.log(e.scrollTop)
			if (Number(e.scrollTop) >= 170) {
				this.fixeds = true
			} else {
				this.fixeds = false
			}
		},
		onLoad() {
			uni.setNavigationBarTitle({
				title:this.$t('index.title')
			})
			this.tablist[0].name = this.$t('index.sptit')
			let systemInfo = uni.getSystemInfoSync();
			//获取手机系统状态栏高度
			this.screenHeight = systemInfo.screenHeight;
			// console.log(systemInfo)

			let that = this
			that.getLabel()
			//获取城市
			if (uni.getStorageSync('city') && uni.getStorageSync('lat')) {
				that.lat = uni.getStorageSync('lat')
				that.lng = uni.getStorageSync('lng')
				that.city = uni.getStorageSync('city')
				that.getlist('');
			} else {
				uni.getLocation({
					type: 'gcj02', //wgs84  gcj02
					success: function(res) {
						console.log('获取地址', res)
						//根据定位的经纬度获取城市名称
						that.lat = res.latitude
						that.lng = res.longitude
						that.selectCity(res.longitude, res.latitude);
					},
					fail: function() {
						console.log('获取地址失败')
					}
				})
			}
		},
		onShow() {


		},
		methods: {
			goNavs(url) {
				uni.navigateTo({
					url
				})
			},
			getLabel() {
				// /系统预设标签	854
				this.$Request.getT('/app/banner/selectBannerList?classify=40').then(res => {
					if (res.code == 0) {
						let data = [{
							name:this.$t('dt.all')// '全部'
						}]
						this.labellist = [...data, ...res.data]
						this.page = 1;
						this.getlist('');
					}
				});
			},
			// 跳转征友详情
			goDetail(item) {
				uni.navigateTo({
					url:'/package/pages/game/detail?userIssueId='+item.userIssueId
				})
			},
			//根据经纬度获取城市地址
			selectCity(longitude, latitude) {
				let that = this
				let data = {
					lat: latitude,
					lng: longitude
				}

				that.$Request.get("/app/Login/selectCity", data).then(res => {
					if (res.code == 0) {
						//修改当前城市
						uni.setStorageSync('lat', latitude)
						uni.setStorageSync('lng', longitude)
						uni.setStorageSync('city', res.data.city)
						that.lat = uni.getStorageSync('lat')
						that.lng = uni.getStorageSync('lng')
						that.city = res.data.city

						that.page = 1
						that.getlist('');

					}
				});

			},

			// 获取征友列表
			getlist() {
				uni.showLoading({
					title: this.$t('loadingText.jzz')//'加载中...'
				})
				let data = {
					page: this.page,
					limit: this.limit,
					isPreference:1
				}
				this.$Request.getT("/app/userIssue/selectUserIssueList", data).then(res => {
					if (res.code == 0) {
						this.pages = res.data.totalPage
						res.data.list.forEach((d, index) => {
							if (d.userImages) {
								let userImages = ''
								userImages = d.userImages.split(',')
								d.userImages = userImages[0]
							}

						})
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
		background: #FFF4FA;
	}

	.headbox {
		display: flex;
		align-items: center;
		// background: linear-gradient(90deg, #FEE3ED 0%, #FFF4FA 100%);
		padding: 15rpx 30rpx;
		position: relative;
		z-index: 9;

		.headcity {
			display: flex;
			align-items: center;

			.cityname {
				font-family: Source Han Sans CN;
				font-weight: 400;
				font-size: 28rpx;
				color: #121212;
				margin-left: 15rpx;
			}
		}

		.headsearch {
			flex: 1;
			margin-left: 30rpx;
		}
	}

	.bgColorTop {
		width: 100%;
		background: #ffffff;
		position: relative;
	}

	.bgColorTop::before {
		content: '';
		position: absolute;
		top: 0;
		left: 0;
		right: 0;
		bottom: 0;
		background: linear-gradient(90deg, #FEE3ED 0%, #FFF4FA 100%);
		z-index: 1;
		/* 确保在垂直渐变之上 */
	}

	.bgColorTop::after {
		content: "";
		position: absolute;
		top: 0;
		left: 0;
		right: 0;
		bottom: 0;
		background: linear-gradient(to bottom, transparent, #FFF4FA);
		/* 垂直渐变，结束颜色为透明 */
		z-index: 2;
		/* 确保在水平渐变之上 */
	}
</style>