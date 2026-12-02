<template>
	<view class="index-content">

		<view class="headtop">
			<view class="icon_header" @tap='goSearch'>
				<u-search placeholder="输入关键字或者粘贴宝贝标题" bgColor="#FFFFFF" v-model="keyword"
					:showAction="false"></u-search>
			</view>
			<view class="flex align-center justify-between" style="width: 20%;">
				<view @click="goOrder()">
					<image src="../../static/zishcat.png" style="width: 50rpx;height: 50rpx;"></image>
				</view>
				<view @click="goMsg()">
					<image src="../../static/zymsg.png" style="width: 50rpx;height: 50rpx;"></image>
				</view>
			</view>
		</view>
		<view class="red_bg">
			<!-- #ifdef APP-PLUS -->
			<swiper class="swiper-container" :style="{ top : topNum,height: topHeight}" :autoplay="true"
				:interval="4000" :circular="true" :indicator-dots="false">
				<swiper-item class="swiper-wrapper" v-for="(item, index3) in bannerList" :key="index3"
					@tap='toNavList(item.linkUrl,item.title)'>
					<image lazy-load='true' fade-show='true' :src="item.imgUrl" v-if="item"
						style="width: 100%;height: 240upx;overflow: hidden;border-radius: 32upx;" mode="scaleToFill">
					</image>
				</swiper-item>
			</swiper>
			<!-- #endif -->

			<!-- #ifndef APP-PLUS -->
			<swiper class="swiper-container" :autoplay="true" :interval="4000" :circular="true" :indicator-dots="false">
				<swiper-item class="swiper-wrapper" style="" v-for="(item, index3) in bannerList" :key="index3"
					@tap='toNavList(item.linkUrl,item.title)'>
					<image lazy-load='true' fade-show='true' :src="item.imgUrl" v-if="item"
						style="width: 100%;height: 240upx;overflow: hidden;border-radius: 32upx;" mode="scaleToFill">
					</image>
				</swiper-item>
			</swiper>
			<!-- #endif -->
		</view>
		<view
			style="background: linear-gradient(to bottom, #FBFFF8 0%, #FFFFFF 100%);padding-bottom: 30rpx;margin-top: 50rpx;">

			<!--首页菜单开始-->
			<view class="category " v-if="navlist.length>0">
				<view class="box">
					<swiper class="swiper" duration="300" :style="{ height: categoryHeight }" @change="categoryChange">
						<swiper-item v-for="(nav, index5) in navlist" :key="index5">
							<view class="category-list">
								<view class="icon" v-for="(item,ind) in nav" :key="ind"
									@tap="toNavList(item.url, item.title)">
									<image mode="widthFix" :src="item.image_url" style="height: 90upx;width: 90upx">
									</image>
									<view style="margin-top: 8rpx;">{{ item.title }}</view>
								</view>
							</view>
						</swiper-item>
					</swiper>
					<!-- <view class="dots">
						<view v-for="(page, pageindex) in navlist" :key="pageindex"
							:class="{ active: pageindex == currentPageindex }"></view>
					</view> -->
				</view>
			</view>


			<view class="header-wus" v-if="mrscList.length>0">
				<view @tap="goCommondityList('推荐商品')" style="display: flex;margin-bottom: 20upx;">
					<view style="color:#333333;width: 86%; font-size: 32upx;font-weight: bold;">
						为你推荐
					</view>
					<view class="sale">超级折扣价</view>
					<view class="fr-jutext" style="width: 86%;text-align: right;color: #999999;">查看更多<text
							class="cuIcon-right" style="margin-left: 2px"></text></view>
				</view>
				<view style="display: flex;margin-right: 20upx;" v-if="mrscList.length>0">
					<view v-for="(g, index) in mrscList" :key="index" class="box-float" @tap='goDetail(g.id)'>
						<image lazy-load='true' fade-show='true'
							style="border-radius: 16upx;width: 214upx;height: 214upx;margin-right: 20upx;" class="image"
							:src="g.coverImg" mode="scaleToFill"></image>
						<!-- <view class="index-conts">{{g.title}}</view> -->
						<view>
							<view v-if="relation" class="index-conts2"><text
									style="font-size: 30upx;">￥</text>{{ g.memberPrice }}
								<text
									style="font-size: 24upx;color: #999999;text-decoration:line-through;margin-left: 4upx">￥{{g.originalPrice}}</text>
							</view>
							<view v-if='!relation' class="index-conts2">
								<text style="font-size: 30upx;">￥</text>{{ g.price }}
								<text
									style="font-size: 20upx;color: #999999;text-decoration:line-through;margin-left: 4upx;font-weight:400;">￥{{g.originalPrice}}</text>
							</view>
						</view>
					</view>
				</view>
			</view>

			<view class="index-views">
				<view class="jx" @tap="goCommondityList('精选好物')">
					<view class="jx_tit">精选好物</view>
					<view class="note">精选畅销品</view>
					<view class="jx_img_wrap">
						<image :src="jximg1" lazy-load="true"></image>
					</view>
				</view>

				<view class="rm" @tap="goCommondityList('热卖榜单')">
					<view class="jx_tit  ">热卖榜单</view>
					<view class="note">全球惊喜爆款</view>
					<image :src="rmimg1" lazy-load="true"></image>
				</view>
				<view class="sx" @tap="goCommondityList('每日上新')">
					<view class="jx_tit">每日上新</view>
					<view class="note">每日活动福利</view>
					<image :src="newsimg1" lazy-load="true"></image>
				</view>

			</view>
		</view>

		<view v-if="homegoodsList.length>0"
			style="text-align: center;margin-top: 20upx;margin-bottom: 16upx;padding-top: 16upx;">
			<text class="zy_jx_tit">为 • 你 • 推 • 荐</text>
		</view>
		<!-- #ifdef H5 -->
		<view class="flex flex-wrap justify-between" style="padding: 25upx;" v-if="homegoodsList.length>0">
		<!-- #endif -->
			<!-- #ifndef H5 -->
			<view class="flex flex-wrap justify-between" style="padding:25upx;" v-if="homegoodsList.length>0">
			<!-- #endif -->
				<view
					style="width: 340rpx; background-color: #FFFFFF; border-radius: 20upx;overflow: hidden;;margin-bottom:25upx;"
					@tap='goDetail(item.id)' v-for="(item,index) in homegoodsList" :key='index'
					v-if="homegoodsList.length > 0">
					<image :src="item.coverImg" lazy-load="true" style="width: 100%;height: 250upx;flex-shrink: 0;">
					</image>
					<view style="padding: 16upx 16upx 16upx 20upx;flex: 1;">
						<view style="margin: 5upx 2upx 20upx;">
							<view style="width: 100%;height:  60upx;">
								<text class="limapboxqing2"><text class="indexr"
										style=""><text>自营</text></text>{{ item.title }}</text>
							</view>
						</view>
						<!-- <view class="reverse">
								<view class="" v-if="item.descrition&&isEnable == '是'">预估返￥{{ item.descrition }}</view>
							</view> -->
						<view style="display: flex;flex-direction: column;justify-content: space-between;">
							<view
								style="padding: 0rpx 0;display: flex;justify-content: space-between;margin:10upx 0 12upx;">
								<view style="display: flex;justify-content: space-between;width: 94%;">
									<view
										style="font-size: 38upx;color: #333333;font-weight: 700;overflow: hidden;white-space: nowrap;text-overflow: ellipsis;">
										<text style="font-size:20upx;margin-right: 10upx">¥</text>
										{{item.price}}
									</view>
									<view
										style="margin-left:10px;font-size: 24upx;color: #999999;margin-top: 10upx;overflow: hidden;white-space: nowrap;text-overflow: ellipsis;text-align: left;">
										已售{{item.sales}}件</view>
								</view>
								<!-- <view v-if="item.descrition&&isEnable == '是'" style="color: rgb(254, 108, 0);font-size: 24upx;padding: 8upx 0;">预估返￥ {{item.descrition}}</view> -->
							</view>

							<view style="display: flex;align-items: center;font-size: 24upx;color: rgb(153, 153, 153);">
								<image style="height: 30upx;width:30upx;margin-right: 4upx;"
									src="https://renwu.xiansqx.com/img/20210813/78058c9a635e4822853306964fa02d09.png">
								</image>
								<view>官方自营店铺</view>
							</view>


						</view>

					</view>
				</view>

			</view>
			<empty v-if="homegoodsList.length==0"></empty>
			<!-- 悬浮上拉 -->
			<view class="scroll_top" @tap="topScrollTap" v-bind:class="[scrollTop ? 'active' : '','']"
				style="bottom: 56px;">
				<!-- <text class="iconfont icon-shangla"></text> -->
				<u-icon name="arrow-up" color="#FFFFFF" size="24"></u-icon>
			</view>
			<!-- 加载更多提示 -->
			<view class="s-col is-col-24 " v-if="homegoodsList.length > 0" style="padding-bottom:30rpx;">
				<!-- <load-more :loadingType="loadingType" :contentText="contentText"></load-more> -->
				<u-loadmore :status="status" :loading-text="loadingText" :loadmore-text="loadmoreText"
					:nomore-text="nomoreText" />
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
				keyword: '',

				TabCur: 0,
				day: 1,
				hour: 2,
				page: 0,
				size: 10,
				minute: 30,
				money: 0,
				relation: false,
				jximg1: '',
				isEnable: '否',
				rmimg1: '',
				newsimg1: '',
				homegoodsList: [],
				bannerList: [],
				mrscList: [],
				navlist: [],
				relation_id: '',
				navlists: [],
				loadingType: 0,
				scrollTop: false,

				categoryHeight: '300rpx',
				currentPageindex: 0,
				topNum: 0,
				topHeight: 0,
				// contentText: {
				// 	contentdown: "上拉显示更多",
				// 	contentrefresh: "正在加载...",
				// 	contentnomore: "没有更多数据了"
				// }
				status: 'loadmore',
				loadingText: '努力加载中',
				loadmoreText: '轻轻上拉',
				nomoreText: '实在没有了~'
			}
		},
		onShow() {
			let relation_id = this.$queue.getData('relation_id');
			this.relation_id = relation_id;
			if (relation_id && relation_id !== 'undefined') {
				this.relation = true;
			} else {
				this.relation = false;
			}
			let a = this.$queue.getData("isEnable")
			if (a === '是') {
				let b = this.$queue.getData('isLieBiaoEnable');
				if (b) {
					this.isEnable = b;
				} else {
					this.isEnable = a;
				}
			} else {
				this.isEnable = a;
			}
			this.getmrsc();
			this.getHomeGoods();

		},
		onLoad() {
			this.getBannerList();
			this.loadMenuList();

			// #ifdef APP-PLUS
			if (plus.os.name.toLowerCase() === 'android') {
				this.topNum = '170upx';
				this.topHeight = '360upx'
			} else {
				this.topNum = '120upx';
				this.topHeight = '300upx'
			}
			// #endif
		},
		methods: {
			//更新分类指示器
			categoryChange(event) {
				this.currentPageindex = event.detail.current;
			},
			/**
			 * 登录检测
			 */
			loginS() {
				//#ifdef H5
				uni.navigateTo({
					url: '/pages/login/login'
				});
				//#endif
				//#ifndef H5
				uni.navigateTo({
					url: '/pages/login/login'
				});
				//#endif
			},
			getmrsc() {
				this.$Request.getT('/app/goodss/recommend?page=0&size=3&sort=createAt').then(res => {
					if (res.status === 0) {
						this.mrscList = res.data.content;
					}
				});
			},
			getNews() {
				this.$Request.getT('/app/goodss/news?page=0&size=1&sort=createAt').then(res => {
					if (res.status === 0) {
						this.newsimg1 = res.data.content[0].coverImg;
					}
				});
			},
			topScrollTap: function() {
				uni.pageScrollTo({
					scrollTop: 0,
					duration: 300
				});
			},
			getSelectGoods() {
				this.$Request.getT('/app/goodss/selectGoods?page=0&size=1&sort=createAt ').then(res => {
					if (res.status === 0) {
						this.jximg1 = res.data.content[0].coverImg;
					}
				});
			},
			getSellingList() {
				this.$Request.getT('/app/goodss/selling?page=0&size=1&sort=sales').then(res => {
					if (res.status === 0) {
						this.rmimg1 = res.data.content[0].coverImg;
					}
				});
			},
			getHomeGoods(type) {
				this.loadingType = 1;
				this.$Request.getT('/app/goodss/homeGoods?page=' + this.page + '&size=' + this.size).then(res => {
					if (res.status === 0) {
						if (this.page === 0 || res.status) {
							this.homegoodsList = [];
						}
						let grade = this.$queue.getData('grade');
						res.data.content.forEach(d => {
							d.sales = d.sales > 10000 ? (d.sales / 10000).toFixed(1) + '万' : d.sales;
							this.homegoodsList.push(d);
							console.log(this.homegoodsList)
						});
						if (res.data.content.length === this.size) {
							this.status = 'loadmore'
						} else {
							this.status = 'nomore'
						}
					} else {
						this.loadingType = 2;
					}

					if (type === "Refresh") {
						uni.stopPullDownRefresh(); // 停止刷新
					}
				});
			},
			goMsg() {
				uni.navigateTo({
					url: '/pages/msg/message'
				})
			},
			goOrder() {
				uni.navigateTo({
					url: '/package/pages/zysc/member/shopCart'
				})
			},
			goSearch() {
				uni.navigateTo({
					url: '/package/pages/zysc/index/search'
				});
			},
			goCommondityList(name) {
				uni.navigateTo({
					url: '/package/pages/zysc/index/commodityList?name=' + name
				});
			},
			// 传进数组和指定个数，进行拆分
			chunk: function(array, size) {
				//获取数组的长度，如果你传入的不是数组，那么获取到的就是undefined
				const length = array.length
				//判断不是数组，或者size没有设置，size小于1，就返回空数组
				if (!length || !size || size < 1) {
					return []
				}
				//核心部分
				let index = 0 //用来表示切割元素的范围start
				let resIndex = 0 //用来递增表示输出数组的下标

				//根据length和size算出输出数组的长度，并且创建它。
				let result = new Array(Math.ceil(length / size))
				//进行循环
				while (index < length) {
					//循环过程中设置result[0]和result[1]的值。该值根据array.slice切割得到。
					result[resIndex++] = array.slice(index, (index += size))
				}
				//输出新数组
				return result
			},
			loadMenuList: function() {
				this.$Request.getT('/app/selfActivity/state?state=1').then(res => {
					if (res.status === 0) {
						if (res.data.length > 0) {
							var datanew = this.chunk(res.data, 10)
							this.navlist = datanew;
							if (res.data.length > 5) {
								this.categoryHeight = "300rpx"
							} else {
								this.categoryHeight = "150rpx"
							}
						}
					}
				});
				this.$Request.getT('/app/selfActivity/state?state=3').then(res => {
					if (res.status === 0) {
						if (res.data.length > 0) {
							this.jximg1 = res.data[0].image_url;
						}
					}
				});
				this.$Request.getT('/app/selfActivity/state?state=4').then(res => {
					if (res.status === 0) {
						if (res.data.length > 0) {
							this.rmimg1 = res.data[0].image_url;
						}
					}
				});
				this.$Request.getT('/app/selfActivity/state?state=5').then(res => {
					if (res.status === 0) {
						if (res.data.length > 0) {
							this.newsimg1 = res.data[0].image_url;
						}
					}
				});
			},
			goDetail(id) {
				uni.navigateTo({
					url: '/package/pages/zysc/index/commoditydetail?ordersId=' + id
				});
			},
			/**
			 * @param {Object} url
			 */
			toNavList: function(url, title) {
				let token = this.$queue.getData('token');
				if (token) {
					if (url.indexOf('/pages/') !== -1 || url.indexOf('/my/') !== -1 || url.indexOf('/package/') !== -
						1) {
						uni.navigateTo({
							url
						});
					} else {
						//#ifndef H5
						uni.navigateTo({
							url: '/pages/member/webview?url=' + url
						});
						//#endif
						//#ifdef H5
						if (url.indexOf('http://') !== -1 && url.indexOf('https://') !== -1) {
							window.location.href = url;
						} else {
							window.location.href = 'http://' + url;

						}
						//#endif
					}
				} else {
					this.goLoginInfo();
				}
			},
			getBannerList() {
				this.$Request.getT('/app/advert/list').then(res => {
					if (res.status === 0) {
						this.bannerList = [];
						res.data.forEach(d => {
							this.bannerList.push(d)
						});
					}
				});
			},
			goMyList() {
				let token = this.$queue.getData('token');
				if (token) {
					uni.navigateTo({
						url: '/package/pages/zysc/my/myList'
					});
				} else {
					this.goLoginInfo();
				}
			},
			//统一登录跳转
			goLoginInfo() {
				this.$queue.setData('href', '/pages/zysc/index/index');
				//#ifdef H5
				uni.navigateTo({
					url: '/pages/login/login'
				});
				//#endif
				//#ifndef H5
				uni.navigateTo({
					url: '/pages/login/login'
				});
				//#endif
			},
			tabSlect(item, index) {
				this.TabCur = index;
			}
		},
		onPageScroll: function(e) {
			this.scrollTop = e.scrollTop > 200;
		},
		onReachBottom: function() {
			this.page = this.page + 1;
			this.getHomeGoods('');
		},
		onPullDownRefresh: function() {
			this.page = 0;
			this.min_id = 1;
			this.getHomeGoods("Refresh");
		}
	}
</script>

<style lang="scss">
	@import '../../../../static/less/index.less';
	@import '../../../../static/css/index.css';

	page {
		background: #F2F6FC;
	}

	.headtop {
		background: linear-gradient(32deg, #FFFFFF 0%, #E7FFD0 100%);
		padding: 30rpx;
		position: fixed;
		/* #ifdef APP */
		top: 0rpx;
		padding-top: 120rpx;
		/* #endif */
		left: 0;
		right: 0;
		z-index: 99;
		display: flex;
		align-items: center;
		justify-content: space-between;
	}

	.index-views {
		// display: flex;
		// position: relative;
		// background: #F2F6FC;
		margin: 20upx 20upx 0;
		// border-radius: 10upx; 
		display: flex;
		justify-content: space-between;
		align-items: flex-end;
		border-radius: 24rpx;

		.jx {
			// width: 342rpx;
			// position: relative;
			// align-items: center;
			// background: url(https://renwu.xiansqx.com/img/20210813/440b6b02210245c1936bc4bedd243866.png);
			// background-size: cover;
			width: 225rpx;
			text-align: center;
			background: linear-gradient(185deg, #F2FDEA 0%, #FBFFF8 100%);
			// background: #FFFFFF;
			border-radius: 28rpx;
			padding: 20rpx 0;

			.jx_tit {

				font-size: 32rpx;
				font-family: PingFang SC;
				font-weight: 800;
				color: #333333;
			}

			.note {
				margin-top: 10rpx;
				font-size: 24rpx;
				font-family: PingFang SC;
				font-weight: 400;
				color: #999999;
			}

			.jx_img_wrap {
				position: relative;
				top: 4rpx;
				text-align: center;

				image {
					width: 90rpx;
					height: 105rpx;
					margin-top: 30rpx;
				}
			}
		}

		.rm {
			width: 225rpx;
			text-align: center;
			// background: #FFFFFF;
			background: linear-gradient(185deg, #F2FDEA 0%, #FBFFF8 100%);
			border-radius: 28rpx;
			padding: 20rpx 0;

			.jx_tit {
				// margin-left: 27rpx;
				font-size: 32rpx;
				font-family: PingFang SC;
				font-weight: 800;
				color: #333333;
			}

			.note {
				margin-top: 10rpx;
				font-size: 24rpx;
				font-family: PingFang SC;
				font-weight: 400;
				color: #999999;
			}

			image {
				width: 90rpx;
				height: 105rpx;
				margin-top: 30rpx;
			}
		}

		.sx {
			width: 225rpx;
			text-align: center;
			// background: #FFFFFF;
			background: linear-gradient(185deg, #F2FDEA 0%, #FBFFF8 100%);
			border-radius: 28rpx;
			padding: 20rpx 0;

			.jx_tit {
				font-size: 32rpx;
				font-family: PingFang SC;
				font-weight: 800;
				color: #333333;
			}

			.note {
				font-size: 24rpx;
				font-family: PingFang SC;
				font-weight: 400;
				color: #999999;
				margin-top: 10rpx;
			}

			image {
				width: 90rpx;
				height: 105rpx;
				margin-top: 30rpx;
			}
		}
	}

	.sale {
		background: url(https://renwu.xiansqx.com/img/20210813/f7e4e8af89aa48998b5ec0d89da162f1.png);
		background-size: cover;
		font-size: 20upx;
		width: 320rpx;
		height: 32rpx;
		text-align: center;
		color: #fff;
		position: relative;
		left: -108rpx;
		top: 8rpx;
	}

	.arrow_img {
		width: 78rpx;
		height: 23rpx;

	}

	.zy_jx_tit {
		font-size: 32rpx;
		font-family: YouSheBiaoTiHei;
		font-weight: 400;
		line-height: 32rpx;
		color: #000000;
		margin: 0 10rpx;
	}

	.reverse {
		display: flex;
		justify-content: flex-start;
		align-items: flex-end;
		margin-top: 28rpx;
		font-size: 24rpx;
		font-family: PingFang SC;
		/* font-weight: bold; */
		color: #FFFFFF;
		line-height: 32rpx;
	}

	.reverse>view:nth-child(1) {
		padding: 4rpx 10rpx;
		background: #FF2638;
		border-radius: 5px;
		color: #ffffff;
		margin-right: 20rpx;
		position: relative;
		top: 10rpx;
	}


	.index-conts {
		width: 200upx;
		margin-bottom: 7px;
		overflow: hidden;
		-o-text-overflow: ellipsis;
		text-overflow: ellipsis;
		white-space: nowrap;
		display: block;
	}

	.indexr {
		color: #333333;
		background: #A4FFD2;
		font-size: 22upx;
		padding-left: 12upx;
		display: inline-block;
		padding-right: 13upx;
		border-radius: 8upx;
		margin-right: 8upx;
		padding-top: 4upx;
		padding-bottom: 2upx;
	}

	.index-conts2 {
		font-size: 30upx;
		font-weight: bold;
		position: absolute;
		float: left;
		color: #333333;
		width: 80%;
		text-align: left;
	}


	.limapboxqing2 {

		font-size: 28upx;
		color: #333333;
		overflow: hidden;
		text-overflow: ellipsis;
		display: -webkit-box;
		-webkit-line-clamp: 2;
		-webkit-box-orient: vertical;
	}

	.icon_header {
		width: 75%;
		// margin-right: 20rpx;
		// width: 700upx;
		// display: flex;
		// height: 77upx;
		// align-items: center;
		// line-height: 40upx;
		// padding: 10upx 20upx;
		// // background-color: #FFFFFF;
		// border-radius: 15upx;
		// margin-top: 14upx;
		// margin-left: -20upx;
	}

	.swiper-container {
		width: 690upx;
		height: 300upx;
		border-radius: 4upx;

		position: relative;
		/* #ifdef APP-PLUS */
		// top: 120upx;
		/* #endif */
		/* #ifdef H5 */
		top: 130upx;
		/* #endif */
		/* #ifdef MP-WEIXIN */
		top: 80upx;
		/* #endif */
		right: 0upx;
		left: 0;
		margin: auto;
	}

	.content-div {

		width: 100%;
		display: flex;
		justify-content: space-around;
		z-index: 999;
	}

	.news_title {
		font-weight: bold;
		color: #FF2638;
		margin-right: 32upx;
		margin-left: 32upx;
		width: 12upx;
	}

	.header-wus {
		background: linear-gradient(185deg, #F2FDEA 0%, #FBFFF8 100%);
		// background-color: #FFFFFF;
		position: relative;
		margin: 0upx 20upx 0upx 20upx;
		border-radius: 24upx;
		padding: 28upx 28upx 50upx;
	}

	.header-wus2 {
		color: #333333;
		font-size: 32upx;
		margin-bottom: 10upx;
		font-weight: bold;
	}

	.header-wus3 {
		color: #333333;
		font-size: 30upx;
		margin-bottom: 10upx;
	}

	.home-bg {
		background: #FF2222;
		height: 350upx;
		border-bottom-right-radius: 32upx;
		border-bottom-left-radius: 32upx;

	}


	.box-float {
		width: 235upx;
		position: relative;
		border-radius: 10upx;
		padding: 6upx 0;
	}


	.icon_search {
		background: #f6f6f6;
		border-radius: 22px;
		height: 69upx;
		line-height: 66upx;
		font-size: 28upx;
		color: #dcdcdc;
		text-align: left;
		text-indent: 17px;
	}

	.index_header {
		background: #FF332F;
		/* #ifdef H5 */
		height: 110upx;
		/* #endif */
		/* #ifdef  APP-PLUS */
		height: 170upx;
		padding-top: 50upx;
		/* #endif */
		/* #ifdef MP-WEIXIN */
		height: 110upx;
		/* #endif */
		background-size: 100%;
		position: fixed;
		z-index: 999;
		width: 100%;
		background: -webkit-linear-gradient(left, #FF2638 0, #FF2638 100%);
		background: -o-linear-gradient(left, #FF2638 0, #FF2638 100%);
		background: -ms-linear-gradient(left, #FF2638 0, #FF2638 100%);
		background: -webkit-gradient(linear, right top, left top, color-stop(0, #FF2638), to(#FF2638));
		background: -o-linear-gradient(right, #FF2638 0, #FF2638 100%);
		background: linear-gradient(to left, #FF2638 0, #FF2638 100%);
	}

	.category {
		width: 100%;
		/* #ifdef APP-PLUS */
		padding: 20upx;
		/* #endif */
		/* #ifndef APP-PLUS */
		padding: 20upx;
		/* #endif */

		.box {
			width: 100%;
			border-radius: 20upx;
			background-color: #ffffff;

			.dots {
				display: flex;
				justify-content: center;
				height: 15upx;
				width: 100%;

				view {
					width: 30upx;
					height: 5upx;
					background-color: rgba(0, 0, 0, 0.2);

					&.active {
						background-color: #ff570a;
					}
				}
			}

			.swiper {
				width: 100%;
				padding: 10upx 0 0 0;

				.uni-swiper-dot {
					width: 20upx;
				}

				.category-list {
					width: 100%;
					height: auto;
					display: flex;
					justify-content: flex-start;
					padding: 10upx 0 0;
					flex-flow: wrap;

					.icon {
						width: 20%;
						display: flex;
						flex-flow: wrap;
						justify-content: center;
						font-size: 22upx;
						color: #666;
						margin-bottom: 20upx;

						image {
							width: 70%;
							height: 13.3vw;
						}

						view {
							width: 100%;
							display: flex;
							justify-content: center;
						}
					}
				}
			}
		}
	}



	.red_bg {
		width: 750rpx;
		/* #ifdef MP-WEIXIN */
		height: 300rpx;
		/* #endif */
		/* #ifndef MP-WEIXIN */
		// height: 360rpx;
		/* #endif */
		// border-radius: 0 0 34% 34%;
		// background: linear-gradient(32deg, #FFFFFF 0%, #E7FFD0 100%);
		background-image: url('https://wap.mianyazuju.com/image/zybf.png');
		background-size: 100% 100%;
		// position: fixed;
		// top: 0;
		// left: 0;
		// right: 0;
		// z-index: 0;
		// background-color: #FF2638;
		padding-top: var(--status-bar-height);

	}



	.index-views-image {
		width: 50%;
		height: 300upx;
		position: relative;
		border-bottom-right-radius: 15upx;
	}

	.index-views-view1 {
		width: 74%;
		background: #ffffff;
		border-radius: 28upx;
		// padding: 5rpx 0rpx 0 5rpx;
		margin-right: 15rpx;
	}

	.index-views-view1-top {

		color: #333333;
		font-size: 32upx;
		font-weight: 700;
		overflow: hidden;
		text-overflow: ellipsis;
		white-space: nowrap;
	}

	.index-views-view1-top1 {
		color: #999999;
		font-size: 25rpx;

	}
</style>