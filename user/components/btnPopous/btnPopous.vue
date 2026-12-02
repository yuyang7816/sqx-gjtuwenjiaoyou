<template>
	<view>
		<view class="jobAll">
			<!-- 头像部位 -->
			<view class="jobHead">
				<view class="flex padding-lr padding-bottom-sm" v-if="!isEmpty(dataUser)" style="position: relative;">
					<view class="flex align-center justify-between margin-left-sm" style="flex:2">
						<view>
							<view class="flex align-center">
								<view class="name">
									{{dataUser.userName?dataUser.userName:''}}
								</view>
								<view @click="isClick(1)">
									<image src="../../static/images/my/userma.png"
										style="width: 34rpx;height: 35rpx;margin-left: 10rpx;margin-top: 10rpx;">
									</image>
								</view>
							</view>
							<!-- <view class="flex align-center margin-top-xs flex-wrap" style="width: 500rpx;">
								<view class="margin-right-sm" v-if="dataUser.catKing==1">
									<image src="../../static/images/my/maowang.png" class="wang_ing">
								</view>
								<view class="margin-right-sm" v-if="dataUser.runKing==1">
									<image src="../../static/images/my/paowang.png" class="wang_ing">
								</view>
								<view class="margin-right-sm " v-if="dataUser.mouseKing==1">
									<image src="../../static/images/my/shuwang.png" class="wang_ing">
								</view>
							</view> -->
						</view>
					</view>
					<view class="avtImg">
						<image :src="dataUser.avatar?dataUser.avatar:'../../static/logo.png'"
							@click="goNav('/pages/my/userInfo')" class="headAvatr">
						</image>
					</view>
				</view>
				<view class="flex padding-lr justify-between padding-bottom-sm" v-else
					@click="goLogin('/pages/login/login')" style="position: relative;">

					<view class="text-whiteS text-lg text-bold">登录</view>
					<view class="avtImgs">
						<image src="../../static/logo.png" class="headAvatrs">
						</image>
					</view>

				</view>
			</view>

			<!-- 我的数据 -->
			<view class="jonContent">
				<view class="flex align-center " style=";padding: 70rpx 35rpx 0 35rpx;">
					<view @click="goNav('/my/gird/fans')" class="flex align-center">
						<view class="num">{{numData.fans}}</view>
						<view class="numtext">粉丝</view>
					</view>
					<view @click="goNav('/my/gird/guanzhu')" class="flex align-center margin-left">
						<view class="num">{{numData.follow}}</view>
						<view class="numtext">关注</view>
					</view>
					<view @click="goNav('/my/gird/saoma?index=1')" class="flex align-center margin-left">
						<view class="numtext">我扫码</view>
						<view class="num">{{numData.saoma}}</view>
						<view class="numtext">个</view>
					</view>
					<view @click="goNav('/my/gird/saoma?index=2')" class="flex align-center margin-left">
						<view class="numtext">被扫码</view>
						<view class="num">{{numData.saomas}}</view>
						<view class="numtext">个</view>
					</view>
					<view @click="goNav('/my/setting/xyf')" class="flex align-center margin-left">
						<view class="numtext">信用分</view>
						<view class="num">{{dataUser.creditScore?dataUser.creditScore:'0'}}</view>
						<view class="numtext">分</view>
					</view>
				</view>

				<view class="flex align-center justify-between margin-top margin-lr" v-if="XCXIsSelect!='否'">
					<image @click="isClick(2)" src="https://wap.mianyazuju.com/image/fabu.png"
						style="width: 325rpx;height: 90rpx;">
					</image>
					<image @click="goNav('/pages/dongtai/index')" src="https://wap.mianyazuju.com/image/fongtais.png"
						style="width: 325rpx;height: 90rpx;">
					</image>
				</view>

				<view class="flex align-center justify-between margin-top">
					<view class="dbox" @click="goNav('/my/wallet/qianbao')"
						v-if="(dataUser.consortiaId>0||dataUser.zhiRate>0)&&XCXIsSelect!='否'">
						<image src="../../static/images/my/qianbao.png" style="width: 48rpx;height: 48rpx;"></image>
						<view class="tit">我的钱包</view>
					</view>
					<view class="dbox" @click="goNav('/package/pages/store/index')" v-if="XCXIsSelect!='否'">
						<image src="../../static/images/my/shangcheng.png" style="width: 48rpx;height: 48rpx;"></image>
						<view class="tit">我的店铺</view>
					</view>
					<view class="dbox" @click="goNav('/package/pages/zysc/my/myList')">
						<image src="../../static/images/my/dingdan.png" style="width: 48rpx;height: 48rpx;"></image>
						<view class="tit">我的订单</view>
					</view>
					<view class="dbox" @click="goNav('/my/team/team')" v-if="XCXIsSelect!='否'">
						<image src="../../static/images/my/tuandui.png" style="width: 48rpx;height: 48rpx;"></image>
						<view class="tit">我的团队</view>
					</view>
					<view class="dbox" @click="goNav('/package/pages/daili/index')" v-if="dataUser.agentProvince">
						<image src="../../static/images/my/daili.png" style="width: 48rpx;height: 48rpx;"></image>
						<view class="tit">代理中心</view>
					</view>

				</view>

				<view class="margin-lr margin-top" @tap="goNav('/package/pages/daili/ruzhu?shopIndex=0')"
					v-if="XCXIsSelect!='否'">
					<image src="https://wap.mianyazuju.com/image/banner.png" style="width: 100%;height: 150rpx;">
					</image>
				</view>


				<!-- #ifdef H5 -->
				<u-sticky offsetTop="0" bgColor="#ffffff">
				<!-- #endif -->
					<!-- #ifndef H5 -->
					<u-sticky offsetTop="80" bgColor="#ffffff">
					<!-- #endif -->
						<!-- <u-tabs :list="tablist" @click="click" :current="current" :scrollable="false"
							lineColor="#333333"></u-tabs> -->
						<view class="padding-lr" style="background: #FFFFFF;" v-if="XCXIsSelect!='否'">
							<meTab :tabs="tablist" :value="current" @change="click" :height="95"></meTab>
						</view>
					</u-sticky>
					<!-- 我的报名 -->
					<view class="jobAll-item-c" v-if="current==0">
						<!-- #ifdef H5 -->
						<u-sticky offsetTop="44" bgColor="#ffffff">
						<!-- #endif -->
							<!-- #ifndef H5 -->
							<u-sticky offsetTop="124" bgColor="#ffffff">
							<!-- #endif -->
								<view class="myDtTabsbm flex align-center justify-center" v-if="XCXIsSelect!='否'">
									<view class="myDtTabs-boxbm flex align-center">
										<scroll-view class="scroll-view_H" scroll-x="true" @scroll="scroll"
											scroll-left="0">
											<view @click="myBmclick(index)" :class="orderIndex == index?'mydtActive':''"
												class="myDtTabs-box-itembm   flex align-center"
												v-for="(item,index) in list">
												{{item.name}}
											</view>
										</scroll-view>
									</view>
								</view>
							</u-sticky>
							<view class="jobAll-item flex justify-center">
								<view class="jobAll-item-box">
									<view class="list_view" v-if="orderlist.length > 0">
										<view class="list_item" v-for="(item,index) in orderlist" @tap="goDet(item)">
											<view class="flex " style="padding:30rpx 30rpx 0 30rpx">
												<view style="position: relative;width: 279rpx;height: 221rpx;">
													<image :src="item.activityImg" mode="aspectFill"></image>
													<view class="item_state" v-if="item.status==1">报名中</view>
													<view class="item_state" v-if="item.status==2">进行中</view>
													<view class="item_state" v-if="item.status==3">已结束</view>
													<view class="item_state" v-if="item.status==4">已签到</view>
													<view class="item_state" v-if="item.status==5">已取消</view>
													<view class="item_state" v-if="item.status==6">停止报名</view>
													<view class="item_state" v-if="item.status==7">待审核</view>
													<view class="item_state" v-if="item.status==8">已拒绝</view>
												</view>
												<view style="margin-left: 20rpx;width: 330rpx;">
													<view class="item_name text-cut">{{item.activityName}}</view>
													<view class="flex item_rightview">
														<image src="/static/images/index/time.png"></image>
														<text>{{item.activityDate}}</text>
													</view>
													<view class="flex item_rightview">
														<image src="/static/images/index/address.png"></image>
														<view class="text-cut add" style="width: 300rpx;">
															{{item.activityAddress}}
														</view>
													</view>
													<view class="flex item_rightview">
														<image src="/static/images/index/qianbao.png"></image>
														<view class="margin-left-xs text-sm">活动费用:</view>
														<view class="text-sm" v-if="item.paymentType==4">发起人买单</view>
														<view class="text-sm" v-else>
															<text v-if="item.price==0">免费</text>
															<text v-else>{{item.price}}</text>
														</view>

													</view>

												</view>
											</view>

											<view
												class="flex margin-top-xs align-center justify-between padding-lr padding-bottom">
												<view class="flex align-center" style="width: 400rpx;">
													<view class="text-cut flex align-center" style="max-width: 300rpx;">
														<view v-for="(ite,ind) in item.activityApplyList" :key="ind"
															style="width: 50rpx;height: 50rpx;border-radius: 50rpx;"
															:style="ind!=0?'margin-left: -20rpx;':''">
															<image :src="ite.userEntity.avatar"
																v-if="ite.userEntity&&ite.userEntity.avatar"
																style="width: 50rpx;height: 50rpx;border-radius: 50rpx;margin-left: 0rpx;">
															</image>
														</view>
													</view>
													<view class="margin-left-xs" style="color: #999999;">
														{{item.counts}}人已报名
													</view>
												</view>
												<view style="margin-left:10rpx;color: #999999;">
													活动人数：{{item.activityGirl+item.activityMan}}人
												</view>

											</view>
										</view>
									</view>
								</view>
							</view>
							<!-- 加载动画 -->
							<view class="" style="width: 100%;padding-bottom: 20rpx;">
								<u-loadmore v-if="orderlist.length >=3" :status="status" />
							</view>

							<empty v-if="orderlist.length == 0" />
					</view>
					<!-- 我的收藏 -->
					<view v-else-if="current == 2">
						<view class="list_view-c">
							<view class="list_view">
								<view class="list_item" v-for="(item,index) in sclist" @tap="goDetail(item)">
									<view class="item_state" v-if="item.status==1">报名中</view>
									<view class="item_state" v-if="item.status==2">进行中</view>
									<view class="item_state" v-if="item.status==3">已结束</view>
									<view class="flex padding">
										<view style="position: relative;">
											<image :src="item.activityImg" mode="aspectFill"></image>
											<view class="item_label">
												<view class="mf" v-if="item.price==0">免费</view>
												<view class="man" v-if="item.isSex==2">小姐姐</view>
												<view class="man" v-if="item.isSex==1">小哥哥</view>
												<view class="man" v-if="item.isSex==3">不限</view>

											</view>
										</view>
										<view style="margin-left: 20rpx;width: 330rpx;">
											<view class="item_name text-cut" style="width: 280rpx;">
												{{item.activityName}}
											</view>
											<view class="flex item_rightview">
												<image src="/static/images/index/time.png"></image>
												<text>{{item.activityDate}}</text>
											</view>
											<view class="flex item_rightview">
												<image src="/static/images/index/address.png"></image>
												<view class="text-cut add" style="width: 300rpx;">
													{{item.activityProvince}}{{item.activityCity}}{{item.activityDistrict}}{{item.activityAddress}}
												</view>
											</view>
											<view class="flex item_rightview">
												<image src="/static/images/index/qianbao.png"></image>
												<view class="margin-left-xs text">活动费用:</view>
												<view class="text-sm" v-if="item.paymentType==4">发起人买单</view>
												<view class="text-sm" v-else>
													<text v-if="item.price==0">免费</text>
													<text v-else>{{item.price}}元</text>
												</view>
											</view>
											<view
												style="display: flex;margin-top: 10rpx;margin-left: 20rpx;width: 330rpx;align-items: center;">
												<view class="flex align-center" style="width: 120rpx;">
													<view v-for="(ite,ind) in item.activityApplyList" :key="ind"
														style="width: 50rpx;height: 50rpx;border-radius: 50rpx;"
														:style="ind!=0?'margin-left: -20rpx;':''">
														<image
															:src="ite.userEntity && ite.userEntity.avatar?ite.userEntity.avatar:''"
															style="width: 50rpx;height: 50rpx;border-radius: 50rpx;margin-left: -20rpx;">
														</image>
													</view>
												</view>
												<view style="margin-left:10rpx;color: #999999;">
													活动人数：{{item.activityGirl+item.activityMan}}人
												</view>

											</view>
										</view>
									</view>
								</view>
								<!-- 加载动画 -->
								<u-loadmore v-if="sclist.length >= 3" :status="status" />
							</view>
						</view>

						<empty v-if="sclist.length == 0" />
					</view>
					<!-- 我的动态 -->
					<view class="mydongtai" v-else-if="current == 1">
						<!-- #ifdef H5 -->
						<u-sticky offsetTop="44" bgColor="#ffffff">
						<!-- #endif -->
							<!-- #ifndef H5 -->
							<u-sticky offsetTop="124" bgColor="#ffffff">
							<!-- #endif -->
								<view class="myDtTabs flex align-center justify-center">
									<view class="myDtTabs-box flex align-center">
										<view @click="myDtclick(index)" :class="myDtCurrent == index?'mydtActive':''"
											class="myDtTabs-box-item flex align-center"
											v-for="(item,index) in myDtTabs">
											{{item.name}}
										</view>
									</view>
								</view>
							</u-sticky>
							<view class="myDtList" v-if="myDtList.length>0">
								<Head bgColor="#FAFAFA" :list="myDtList" @click="clickItem" :className="true"
									:popupt="false"></Head>
							</view>
							<!-- 加载动画 -->
							<u-loadmore v-if="myDtList.length >=2" :status="status" />
							<empty v-if="myDtList.length == 0" />

					</view>


			</view>
		</view>
	</view>
</template>

<script>
	import empty from '../empty.vue'
	import Head from '../Head.vue'
	import meTab from '../me-tabs/me-tabs.vue'
	export default {
		name: "btnPopous",
		components: {
			empty,
			Head,
			meTab
		},
		props: {
			//边框样式
			borderStyle: {
				type: String,
				default: ''
			},
			// 用户的数据
			dataUser: {
				type: Object,
				default: {}
			},
			// 数量统计
			numData: {
				type: Object,
				default: {}
			},
			// 我的报名数据
			orderlist: {
				type: Array,
				default: []
			},
			//我的收藏数据
			sclist: {
				type: Array,
				default: []
			},
			// 我的动态数据
			myDtList: {
				type: Array,
				default: []
			},
			// 我的战绩
			myZjList: {
				type: Array,
				default: []
			},
			status: {
				type: String,
				default: 'loadmore'
			},
		},
		data() {
			return {
				XCXIsSelect: uni.getStorageSync('XCXIsSelect'),
				myDtCurrent: 0,
				//我的动态tabs
				myDtTabs: [{
					name: '全部',
					status: 0
				}, {
					name: '审核中',
					status: 1
				}, {
					name: '已发布',
					status: 2
				}, {
					name: '已拒绝',
					status: 3
				}],
				tablist: [{
					name: '我的报名',
				}, {
					name: '我的动态'
				}, {
					name: '我的收藏',
				}],
				current: 0,
				list: [{
					name: '全部',
					id: 0
				}, {
					name: '已报名',
					id: 1
				}, {
					name: '已签到',
					id: 4
				}, {
					name: '进行中',
					id: 2
				}, {
					name: '已结束',
					id: 3
				}, {
					name: '已取消',
					id: 5
				}],
				orderIndex: 0,
			};
		},
		created() {
			// this.userId = this.dataUser.userId

		},
		beforeCreate() {

		},
		methods: {
			// 搭子详情
			goDetail(e) {
				// #ifdef MP-WEIXIN
				if (uni.getStorageSync('sendMsg')) {
					console.log('授权+1')
					wx.requestSubscribeMessage({
						tmplIds: this.arr,
						success(re) {
							console.log(JSON.stringify(re), 111111111111)
							var datas = JSON.stringify(re);
							if (datas.indexOf("accept") != -1) {
								console.log(re)
							}
						},
						fail: (res) => {
							console.log(res)
						}
					})
				}
				// #endif
				uni.navigateTo({
					url: '/pages/index/gameDetail?activityId=' + e.activityId
				});
			},
			//我的报名详情
			goDet(e) {
				uni.navigateTo({
					url: '/my/order/orderDetail?activityApplyId=' + e.activityApplyId
				})
			},
			clickItem(option) {
				this.$emit('clickItem', option)
			},
			// 点击事件
			isClick(type) {
				if (uni.getStorageSync('token')) {
					switch (type) {
						case 1: //我的二维码
							this.$emit('isClick', type)
							break;
						case 2: //发布搭子
							this.$emit('isClick', type)
							break;
						default:
							break;
					}
				} else {
					uni.showModal({
						title: '提示',
						content: '您还未登录,请先登录',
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
			// 判断是否是空对象
			isEmpty(obj) {
				return Object.keys(obj).length === 0 && obj.constructor === Object;
			},
			myDtclick(e) {
				this.myDtCurrent = e
				this.$emit('myDtclick', this.myDtCurrent)
			},
			myBmclick(e) {
				this.orderIndex = e
				this.$emit('myBmclick', this.orderIndex)
			},
			click(e) {
				console.log(e)
				this.current = e
				// this.current = e.index
				this.$emit('selectCurrent', this.current)
			},
			goNav(e, name) {
				if (uni.getStorageSync('token')) {
					// #ifdef MP-WEIXIN
					if (uni.getStorageSync('sendMsg')) {
						wx.requestSubscribeMessage({
							tmplIds: this.arr,
							success(re) {
								var datas = JSON.stringify(re);
								if (datas.indexOf("accept") != -1) {
									// console.log(re)
								}
							},
							fail: (res) => {
								// console.log(res)
							}
						})
					}
					// #endif
					uni.navigateTo({
						url: e
					})

				} else {
					uni.showModal({
						title: '提示',
						content: '您还未登录,请先登录',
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
			goLogin(e) {
				uni.navigateTo({
					url: e
				})
			},
		}
	}
</script>

<style lang="scss">
	.jobAll {
		width: 100%;
		min-height: 100vh;
		// height: 100vh;
		// border-radius: 30px 30px 0px 0px;
		// position: fixed;
		// z-index: 991;
		// background-color: #FFFFFF;

		.jobHead {
			.name {
				color: #FFFFFF;
				font-size: 36rpx;
				font-family: PingFang SC;
				font-weight: bold;
			}

			.wang_ing {
				width: 90rpx;
				height: 37rpx;
			}

			.avtImg {
				width: 178rpx;
				height: 178rpx;
				background: #FFFFFF;
				display: flex;
				align-items: center;
				justify-content: center;
				border-radius: 50%;
				position: absolute;
				/* #ifdef H5 */
				top: -30rpx;
				/* #endif */
				/* #ifndef H5 */
				top: -43rpx;
				/* #endif */
				right: 40rpx;

				.headAvatr {
					width: 158rpx;
					height: 158rpx;
					border-radius: 50%;

				}
			}

			.avtImgs {
				width: 178rpx;
				height: 178rpx;
				background: #FFFFFF;
				border-radius: 50%;
				display: flex;
				align-items: center;
				justify-content: center;
				position: absolute;
				top: -60rpx;
				right: 40rpx;

				.headAvatrs {
					width: 158rpx;
					height: 158rpx;
					border-radius: 50%;
				}
			}


		}

		.jonContent {
			background-color: #FFFFFF;
			border-radius: 24rpx 24rpx 0 0;
			height: 100%;
		}

		.num {
			font-size: 32rpx;
			font-family: PingFang SC;
			font-weight: 800;
			color: #1A1A1A;
		}

		.numtext {
			font-size: 24rpx;
			font-family: PingFang SC;
			font-weight: 500;
			color: #999999;
			margin-left: 6rpx;
		}

		.dbox {
			width: 20%;
			text-align: center;
		}

		.tit {
			font-size: 24rpx;
			font-family: PingFang SC;
			font-weight: 400;
			color: #999999;
		}

		.jobAll-search {
			width: 100%;
			margin-top: 40rpx;

			.jobAll-search-box {
				width: 686rpx;
				height: 100%;
			}
		}

		.jobAll-item {
			width: 100%;

			.jobAll-item-box {
				width: 686rpx;
				height: 100%;


			}
		}

		.jobAll-item-c {
			/* #ifdef H5 */
			padding-bottom: 100rpx;
			/* #endif */


			.list_view {
				margin-top: 24rpx;

				.list_item {
					width: 686rpx;
					background: #FAFAFA;
					// margin-top: 24rpx;
					margin-bottom: 24rpx;
					border-radius: 24rpx;


					.item_name {
						width: 360rpx;
						font-size: 32rpx;
						font-family: PingFang SC;
						font-weight: bold;
						color: #333333;

						overflow: hidden;
						text-overflow: ellipsis;
						white-space: nowrap;

					}

					.item_rightview {
						margin-top: 18rpx;
						align-items: center;

						image {
							width: 32rpx;
							height: 32rpx;
						}

						text {
							margin-left: 10rpx;
							font-size: 24rpx;
							font-family: PingFang SC;
							font-weight: 500;
							color: #666666;
						}

						.add {
							margin-left: 10rpx;
							font-size: 24rpx;
							font-family: PingFang SC;
							font-weight: 500;
							color: #666666;
						}
					}

					.item_renshu {
						font-size: 24rpx;
						font-family: PingFang SC;
						font-weight: 500;
						width: 100rpx;
						color: #999999;

						image {
							width: 32rpx;
							height: 32rpx;
						}
					}

					image {
						width: 280rpx;
						height: 200rpx;
						border-radius: 24rpx;
					}
				}

				.item_state {
					width: 100rpx;
					height: 40rpx;
					background: #1EB05F;
					color: #FFFFFF;
					border-radius: 24rpx 0rpx 24rpx 0rpx;
					font-size: 24rpx;
					font-family: PingFang SC;
					font-weight: 500;

					text-align: center;
					line-height: 40rpx;
					position: absolute;
					left: 0rpx;
					top: 0rpx;
				}
			}
		}


	}



	.list_view-c {
		padding-bottom: 40rpx;
		/* #ifdef H5 */
		padding-bottom: 120rpx;

		/* #endif */
		.list_view {
			width: 686rpx;
			margin: 0 auto;

			.list_item {
				width: 686rpx;
				background: #FAFAFA;
				margin-top: 24rpx;
				border-radius: 24rpx;
				position: relative;

				.item_state {
					width: 140rpx;
					height: 47rpx;
					background: #1EB05F;
					color: #FFFFFF;
					font-size: 26rpx;
					font-family: PingFang SC;
					font-weight: 500;
					text-align: center;
					line-height: 47rpx;
					border-radius: 6rpx;
					border-top-right-radius: 24rpx;
					border-bottom-left-radius: 50rpx;
					position: absolute;
					right: 0rpx;
				}

				.item_name {
					font-size: 32rpx;
					font-family: PingFang SC;
					font-weight: bold;
					color: #333333;
				}

				.item_rightview {
					margin-top: 10rpx;
					align-items: center;

					image {
						width: 27rpx;
						height: 27rpx;
					}

					text {
						margin-left: 10rpx;
						font-size: 24rpx;
						font-family: PingFang SC;
						font-weight: 500;
						color: #666666;
					}

					.add {
						margin-left: 10rpx;
						font-size: 24rpx;
						font-family: PingFang SC;
						font-weight: 500;
						color: #666666;
					}
				}

				.item_renshu {
					font-size: 24rpx;
					font-family: PingFang SC;
					font-weight: 500;
					width: 100rpx;
					color: #999999;

					image {
						width: 32rpx;
						height: 32rpx;
					}
				}

				image {
					width: 279rpx;
					height: 221rpx;
					border-radius: 12rpx;
				}

				.item_label {
					position: absolute;
					bottom: 6rpx;
					right: 0rpx;
					display: flex;
					align-items: center;

					.mf {
						// width: 81rpx;
						// height: 37rpx;
						// background: #80B92A;
						// opacity: 0.8;
						background: rgba(128, 185, 42, 0.8);
						border-radius: 4rpx 4rpx 4rpx 4rpx;
						font-size: 26rpx;
						font-family: PingFang SC;
						font-weight: 500;
						color: #FFFFFF;
						padding: 4rpx 20rpx;
					}

					.man {
						// width: 116rpx;
						// height: 37rpx;
						// background: #FFCB80;
						// opacity: 0.8;
						background: rgba(255, 203, 128, 0.8);
						border-radius: 4rpx 4rpx 12rpx 4rpx;
						font-size: 26rpx;
						font-family: PingFang SC;
						font-weight: 500;
						color: #FFFFFF;
						margin-left: 10rpx;
						padding: 4rpx 15rpx;
					}
				}
			}
		}
	}

	.mydtActive {
		background-color: #000000 !important;
		color: #7EFF00 !important;
	}


	.mydongtai {
		width: 100%;
		margin-top: 20rpx;
		/* #ifdef H5 */
		padding-bottom: 100rpx;
		/* #endif */
		/* #ifndef H5 */
		padding-bottom: 100rpx;

		/* #endif */

	}

	.myDtTabs {
		width: 100%;
		height: 74rpx;

		.myDtTabs-box {
			width: 686rpx;
			height: 100%;
			height: 54rpx;
		}

		.myDtTabs-box-item {
			padding: 0 20rpx;
			height: 54rpx;
			border-radius: 27rpx;
			background-color: #E6E6E6;
			color: #A3A3A3;
			margin-right: 20rpx;
		}
	}

	.myDtTabsbm {
		width: 100%;
		height: 74rpx;

		.myDtTabs-boxbm {
			width: 686rpx;
			height: 100%;
			height: 54rpx;
		}

		.scroll-view_H {
			white-space: nowrap;
			width: 100%;
		}

		.myDtTabs-box-itembm {
			padding: 10rpx 20rpx;
			// height: 54rpx;
			border-radius: 55rpx;
			background-color: #e8e8e8;
			color: #999999;
			margin-right: 20rpx;

			display: inline-block;
			// width: 10%;
			text-align: center;

		}
	}


	.myZj {
		/* #ifdef H5 */
		padding-bottom: 110rpx;
		/* #endif */
		/* #ifndef H5 */
		padding-bottom: 40rpx;

		/* #endif */
		.listitem {
			margin: 20rpx 30rpx 10rpx;
			background-color: #FAFAFA;
			border-radius: 16rpx;
			width: 686rpx;
			display: flex;
			padding: 20rpx;

			.item_center {
				width: 500rpx;
			}

			.item_icon {
				width: 94rpx;
				height: 40rpx;
				margin-left: 20rpx;
			}

			.item_name {
				width: 350rpx;
				font-size: 32rpx;
				font-family: PingFang SC;
				font-weight: bold;
				color: #171717;
				// text-overflow: ellipsis;
				// overflow: hidden;
				// white-space: nowrap;
			}

			.item_time {
				font-size: 20rpx;
				font-family: PingFang SC;
				font-weight: 500;
				color: #999999;
			}

			.item_juese {
				font-size: 24rpx;
				font-family: PingFang SC;
				font-weight: 500;
				color: #171717;
			}

			image {
				width: 122rpx;
				height: 94rpx;
				border-radius: 4rpx;
			}
		}
	}
</style>