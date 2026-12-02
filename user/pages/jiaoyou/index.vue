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
			<u-sticky zIndex="9">
			<!-- #endif -->
				<view class="bgColorTop">
					<!-- 搜索 -->
					<view class="headbox">
						<view @click="goNav('/my/search/index')">
							<u-icon name="search" size="28" color="#000000"></u-icon>
						</view>
						<view class="" style="width:76%;">
							<u-tabs :list="tablist" :scrollable="true" :current="current" :itemStyle="itemStyle"
								:inactiveStyle="{
							'color':'#999999'
						}" :activeStyle="{
							'color':'#000000',
							'font-size':'32rpx',
							'font-weight':'800'
						}" lineColor="#F46B72" @click="click"></u-tabs>
						</view>
						<view class="flex align-center margin-left-sm" @click="clickopen" >
							<image src="../../static/images/jiaoyou/sx.png" style="width: 25rpx;height: 26rpx;"></image>
							<view class="margin-left-xs">{{$t('index.sx')}}</view>
						</view>
					</view>
				</view>
			</u-sticky>

			<!-- 筛选列表 -->
			<view v-if="show" class="popupsx">
				<view class="sxpopupbox">
					<view class="sxtitle">{{$t('index.age')}}</view>
					<view class=" padding-lr-sm">
						<slider-range :value="popupage" :min="minAge" :max="maxAge" :step="1" :bar-height="10"
							:block-size="15" background-color="#E0E3EA" active-color="#F46B72" :format="format"
							:decorationVisible="false" @change="handleRangeChangelc"></slider-range>
					</view>

					<view class="sxtitle margin-top">{{$t('index.sex')}}</view>
					<view class="flex aligin-center justify-between margin-top-sm">
						<view v-for="(item,index) in sexpopup" :key="index" class="huibox" @click="clickSex(index)"
							:class="sexIndex==index&&item.id==2?'sexActboxwoman':sexIndex==index&&item.id==1?'sexActboxman':sexIndex==index&&item.id==0?'Actbox':''">
							<image src="../../static/images/jiaoyou/man.png" v-if="item.id==1"></image>
							<image src="../../static/images/jiaoyou/woman.png" v-if="item.id==2&&sexIndex==index">
							</image>
							<image src="../../static/images/jiaoyou/huiwoman.png" v-if="item.id==2&&sexIndex!=index">
							</image>
							{{item.name}}
						</view>
					</view>

					<view class="flex aligin-center justify-between margin-top">
						<view class="chongzhi" @click="clickCz">{{$t('index.chongzhi')}}</view>
						<view class="surebtn" @click="clickSure">{{$t('index.sure')}}</view>
					</view>
				</view>
			</view>

			<!-- 快速征友 -->
			<view class="jiaoyou " v-else>
				<userList v-if="list.length>0" :list="list" @success="goDetail"></userList>

			</view>

			<empty v-if="list.length==0"></empty>


	</view>
</template>

<script>
	import empty from '@/components/empty.vue'
	import userList from '@/components/userList.vue'
	import SliderRange from '@/components/primewind-sliderrange/index.vue'
	export default {
		components: {
			empty,
			userList,
			SliderRange
		},
		data() {
			return {
				actionStyle: {
					'fontSize': '24rpx'
				},
				bgColor: 'linear-gradient(90deg, #FEE3ED 0%, #FFF4FA 100%)',
				tablist: [{
					id: '',
					name: '' //推荐
				}, {
					id: '',
					name: '' //附近
				}, {
					id: '',
					name: '' //新人
				}, {
					id: '',
					name: '' //高颜
				}],
				current: 0,

				itemStyle: {
					'height': '35px'
				},
				city: '',
				lat: '',
				lng: '',
				keyword: '',



				page: 1,
				limit: 10,
				pages: 1,
				list: [],
				fixeds: false,

				show: false,
				minAge: 18,
				maxAge: 60,
				popupage: [18, 60],
				sexpopup: [{
					name: '', //不限
					id: ''
				}, {
					name: '', //男生
					id: 1
				}, {
					name: '', //女生
					id: 2
				}],
				sexIndex: 1,
				rzlabel: [{
					name: '不限'
				}, {
					name: '已实名'
				}],
				rzIndex: 0,
				isSx: false,
			}
		},
		//判断粘性布局是否触顶
		onPageScroll(e) {
			// console.log(e.scrollTop)
			if (Number(e.scrollTop) >= 70) {
				this.fixeds = true
			} else {
				this.fixeds = false
			}
		},
		onLoad(e) {
			uni.setNavigationBarTitle({
				title: this.$t('index.title')
			})
			this.tablist[0].name = this.$t('index.tabtj')
			this.tablist[1].name = this.$t('index.tabfj')
			this.tablist[2].name = this.$t('index.tabxr')
			this.tablist[3].name = this.$t('index.tabgy')

			this.sexpopup[0].name = this.$t('index.bx')
			this.sexpopup[1].name = this.$t('index.man')
			this.sexpopup[2].name = this.$t('index.woman')

			this.popupage[0] = uni.getStorageSync('minAge')
			this.popupage[1] = uni.getStorageSync('maxAge')
			// #ifdef MP-WEIXIN
			if (e.scene) {
				const scene = decodeURIComponent(e.scene);
				this.$queue.setData('inviterCode', scene.split(',')[0]);
			}
			// #endif
			// 获取邀请码保存到本地
			if (e.invitation) {
				this.$queue.setData('inviterCode', e.invitation);
			}
			let that = this
			//获取城市
			if (!uni.getStorageSync('lat') || !uni.getStorageSync('lng')) {
				uni.getLocation({
					type: 'gcj02', //wgs84  gcj02
					success: function(res) {
						//根据定位的经纬度获取城市名称
						that.lat = res.latitude
						that.lng = res.longitude
						uni.setStorageSync('lat', res.latitude)
						uni.setStorageSync('lng', res.longitude)
						that.selectCity(res.longitude, res.latitude);

					},
					fail: function() {
						console.log('获取地址失败')
					}
				})
			} else {

			}

		},
		onShow() {
			if (uni.getStorageSync('lng') && uni.getStorageSync('lat')) {
				this.lat = uni.getStorageSync('lat')
				this.lng = uni.getStorageSync('lng')
				this.city = uni.getStorageSync('city')
				this.page = 1;
				this.getlist('');
			}

		},
		methods: {
			selectCity(longitude, latitude) {
				let that = this
				let data = {
					lat: latitude,
					lng: longitude
				}
				that.$Request.get("/app/Login/selectCity", data).then(ret => {
					if (ret.code == 0) {
						
						uni.setStorageSync('city', ret.data.city)
						that.city = ret.data.city
						that.page = 1;
						that.getlist('');
					}
				});
			},
			format(val) {
				return val
				// return val + '%'
			},
			click(e) {
				console.log(e)
				this.current = e.index
				this.page = 1;
				this.getlist('');
			},
			// 筛选弹框切换 打开  关闭
			clickopen() {
				uni.pageScrollTo({
					scrollTop: 0,
					duration: 300
				})
				this.show = !this.show
			},
			// 筛选弹框  选择性别
			clickSex(index) {
				this.sexIndex = index
			},
			// 筛选弹框  选择是否实名
			clickrz(index) {
				this.rzIndex = index
			},
			// 年龄滑动选择
			handleRangeChangelc(e) {
				console.log(e)
				this.popupage = e
			},
			// 跳转征友详情
			goDetail(item) {
				console.log(item)
				uni.navigateTo({
					url: '/package/pages/game/detail?userIssueId=' + item.userIssueId
				})
			},
			// 筛选重置
			clickCz() {
				this.popupage = uni.getStorageSync('minAge')
				this.sexIndex = 0
				this.rzIndex = 0
				this.isSx = false
				this.clickopen()
				this.page = 1
				this.getlist()
			},
			// 筛选确认
			clickSure() {
				this.isSx = true
				this.clickopen()
				this.page = 1
				this.getlist()
			},
			// 获取征友列表
			getlist() {
				uni.showLoading({
					title: this.$t('loadingText.jzz')+'...'
				})
				let isRecommend = ''
				if (this.current == 0) {
					isRecommend = 1
				}

				let sort = ''
				if (this.current == 1) {
					sort = 2
				} else if (this.current == 2) {
					sort = 3
				}
				let renzheng = this.rzlabel[this.rzIndex].name
				let sex = this.sexpopup[this.sexIndex].id


				let minAge = ''
				let maxAge = ''

				if (this.popupage[0] != this.$queue.getData('minAge') || this.popupage[1] != this.$queue.getData(
						'maxAge')) {
					minAge = this.popupage[0]
					maxAge = this.popupage[1]
				}
				let data = {
					page: this.page,
					limit: this.limit,
					isRecommend: isRecommend,
					city: this.current == 1 ? this.city : '',
					sort: sort,
					isBeautiful: this.current == 3 ? 1 : '',
					minAge: minAge,
					maxAge: maxAge,
					isAuthentication: this.isSx && renzheng != '不限' ? 1 : '',
					sex: this.isSx ? sex : '',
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
							d.num = this.generateRandomNumber()
						})
						if (this.page == 1) {
							this.list = res.data.list
						} else {
							this.list = [...this.list, ...res.data.list]
						}
					}
					uni.stopPullDownRefresh();
					uni.hideLoading()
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
			goNavs(url) {
				uni.navigateTo({
					url
				})
			},
			goNav(url) {
				if (uni.getStorageSync('token')) {
					if (url) {
						if (url.indexOf('/pages/') !== -1 || url.indexOf('/my/') !== -1 || url.indexOf('/package/') !== -
							1) {
							uni.navigateTo({
								url
							});
						} else {
							if (url) {
								//#ifndef H5
								uni.navigateTo({
									url: '/pages/index/webView?url=' + url
								});
								//#endif
								//#ifdef H5
								window.location.href = url;
								//#endif
							}
						}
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
		// background: linear-gradient(90deg, #FFFFFF 0%, #E0F3FF 42%, #F0E2FF 96%);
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
		// background: linear-gradient(90deg, #FFFFFF 0%, #E0F3FF 42%, #F0E2FF 96%);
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


	// 征友样式
	.jiaoyou {
		margin: 0rpx 30rpx;
	}

	// 筛选弹框样式
	::v-deepuni-slider {
		margin: 10rpx 0px !important;
	}

	::v-deep uni-slider .uni-slider-handle-wrapper {
		height: 20rpx !important;
	}

	.popupsx {
		background: rgba(0, 0, 0, 0.48);
		height: 100vh;
		z-index: 99;
		position: fixed;
		width: 100%;
	}

	.sxpopupbox {
		background: #FFFFFF;
		border-radius: 0 0 35rpx 35rpx;
		padding: 30rpx;

		.sxtitle {
			font-family: PingFang SC;
			font-weight: 500;
			font-size: 28rpx;
			color: #666666;
		}

		.huibox {
			width: 215rpx;
			height: 70rpx;
			background: #E6E6E6;
			border-radius: 16rpx;
			display: flex;
			align-items: center;
			justify-content: center;

			image {
				width: 20rpx;
				height: 19rpx;
				margin-right: 10rpx;
			}
		}

		.Actbox {
			width: 215rpx;
			height: 70rpx;
			background: #FEDFEA;
			border-radius: 16rpx;
			border: 1px solid #F46B72;
			color: #F46B72;
		}

		.sexActboxwoman {
			width: 215rpx;
			height: 70rpx;
			background: #FFEBF3;
			border-radius: 16rpx;
			border: 1px solid #FA6D8C;
			color: #FA6D8C;
		}

		.sexActboxman {
			width: 215rpx;
			height: 70rpx;
			background: #D4EBFF;
			border-radius: 16rpx;
			border: 1px solid #518DF7;
			color: #518DF7;
		}

		.chongzhi {
			width: 333rpx;
			height: 80rpx;
			background: #E6E6E6;
			border-radius: 12rpx;
			font-family: Source Han Sans CN;
			font-weight: 500;
			font-size: 28rpx;
			color: #646466;
			display: flex;
			align-items: center;
			justify-content: center;
		}

		.surebtn {
			width: 333rpx;
			height: 80rpx;
			background: linear-gradient(111deg, #FE6D70 0%, #FC8C80 100%);
			border-radius: 12rpx;
			font-family: Source Han Sans CN;
			font-weight: bold;
			font-size: 28rpx;
			color: #FCFCFD;
			display: flex;
			align-items: center;
			justify-content: center;
		}
	}
</style>