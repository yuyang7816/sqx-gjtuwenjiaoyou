<template>
	<view>
		<!-- #ifndef H5 -->
		<!-- 自定义底部导航栏 -->
		<u-navbar :title="$t('my.title')" :placeholder="true" :bgColor="!fixeds?bgColor:'#FFFFFF'">
			<view class="u-nav-slot" slot="left"></view>
		</u-navbar>
		<!-- #endif -->
		<view class="bgColorTop">
			<view class="usrtinfo">
				<view class="usrtleft">
					<image :src="userInfo.avatar?userInfo.avatar:'../../static/logo.png'" mode="aspectFill"
						class="userAvatr" @click.stop="goNavs('/pages/my/userInfo')"></image>
					<view class="margin-left-sm" v-if="!isLogin">
						<view class="nametut">{{userInfo.userName?userInfo.userName:$t('my.niming')}}</view>

						<view class="yaoma " v-if="userInfo.invitationCode" style="margin:6rpx 0;"
							@click.stop="copyInvite(userInfo.invitationCode)">
							ID:{{userInfo.invitationCode}}
							<image src="../../static/images/jiaoyou/copy.png"></image>
						</view>
						<view class="flex align-center" @click.stop="goNavs('/my/gird/zhuye?userId='+userId)">
							<view class="zhuy">{{$t('my.zhuy')}}
								<image src="../../static/images/my/right.png"></image>
							</view>

						</view>
					</view>
					<view v-if="isLogin" class="nametut margin-left-sm" @click.stop="goLogin">{{$t('login.home')}}
					</view>
				</view>

				<view class=" langebtn" @tap="qhTypeSel">
					<image src="../../static/images/guoji.png" style="width: 53rpx;height:51rpx;"></image>
				</view>
			</view>

			<view class="xinbox">
				<view class="text-center" @click="goNavs('/my/gird/guanzhu')">
					<view class="num">{{follow}}</view>
					<view class="tir">{{$t('my.mygz')}}</view>
				</view>
				<view class="text-center" @click="goNavs('/my/gird/fans')">
					<view class="num">{{fans}}</view>
					<view class="tir">{{$t('my.myfans')}}</view>
				</view>
				<view class="text-center" @click="goNavs('/my/gird/history')">
					<view class="num">{{visitor}}</view>
					<view class="tir">{{$t('my.skme')}}</view>
				</view>
			</view>
		</view>

		<view class="userzh">
			<view class="ustit">{{$t('my.grzh')}}</view>
			<view class="flex aligin-center justify-between margin-top-sm">
				<view class="box" @click="goNavs('/my/wallet/IncomeDetail')">
					<view>
						<view class="ustuts">{{$t('my.mysy')}}</view>
						<view class="usnum text-cut">{{money}}</view>
					</view>
					<image src="../../static/images/jiaoyou/mysy.png" style="width: 134rpx;height: 121rpx;"></image>
				</view>
				<view class="box" @click="goNavs('/my/wallet/chongzhi')">
					<view>
						<view class="ustuts">{{$t('my.mybj')}}</view>
						<view class="usnum text-cut">{{jinbi}}</view>
					</view>
					<image src="../../static/images/jiaoyou/myjb.png" style="width: 112rpx;height:114rpx"></image>
				</view>
			</view>

		</view>

		<view class="zybox" @click="goNav('/package/pages/game/userinfo')">
			<image src="../../static/images/jiaoyou/zybg.png"></image>
			<view class="zyleft">
				<view class="zytit">{{$t('my.zy')}}</view>
				<view class="zytits">{{$t('my.plazy')}}</view>
			</view>
		</view>


		<view class="listbox">

			<view class="boxitem" @click="goNavs('/my/renzheng/index')">
				<view class="flex align-center">
					<image src="../../static/images/my/zhengyou.png"></image>
					<view class="">{{$t('rz.title')}}</view>
				</view>
				<image src="/static/images/my/right.png" style="width: 12rpx;height: 15rpx;" mode="widthFix"></image>
			</view>
			<view class="boxitem" @click="goNavs('/my/detail/dongtai')">
				<view class="flex align-center">
					<image src="../../static/images/my/dtgl.png"></image>
					<view class="">{{$t('dt.dtgl')}}</view>
				</view>
				<image src="/static/images/my/right.png" style="width: 12rpx;height: 15rpx;" mode="widthFix"></image>
			</view>
			<view class="boxitem" @click="goNavs('/my/detail/releaseone')">
				<view class="flex align-center">
					<image src="../../static/images/my/fbdt.png"></image>
					<view class="">{{$t('dt.tit')}}</view>
				</view>
				<image src="/static/images/my/right.png" style="width: 12rpx;height: 15rpx;" mode="widthFix"></image>
			</view>

			<view class="boxitem" @click="goNavs('/package/pages/gift/index')">
				<view class="flex align-center">
					<image src="../../static/images/my/liwu.png"></image>
					<view class="">{{$t('lw.title')}}</view>
				</view>
				<image src="/static/images/my/right.png" style="width: 12rpx;height: 15rpx;" mode="widthFix"></image>
			</view>
			<view class="boxitem" @click="goNavs('/pages/my/invitationUser')">
				<view class="flex align-center">
					<image src="../../static/images/my/share.png"></image>
					<view class="">{{$t('my.yao')}}</view>
				</view>
				<image src="/static/images/my/right.png" style="width: 12rpx;height: 15rpx;" mode="widthFix"></image>
			</view>
			<view class="boxitem" @click="changeKefu">
				<view class="flex align-center">
					<image src="../../static/images/my/keu.png"></image>
					<view class="">{{$t('my.kefu')}}</view>
				</view>
				<image src="/static/images/my/right.png" style="width: 12rpx;height: 15rpx;" mode="widthFix"></image>
			</view>

			<view class="boxitem" @click="goNavs('/my/team/team')"
				v-if="userInfo.zhiRate != 0 && userInfo.feiRate != 0">
				<view class="flex align-center">
					<image src="../../static/images/my/team.png"></image>
					<view class="">{{$t('team.title')}}</view>
				</view>
				<image src="/static/images/my/right.png" style="width: 12rpx;height: 15rpx;" mode="widthFix"></image>
			</view>
			<view class="boxitem" @click="goNavs('/my/setting/feedbackIndex')">
				<view class="flex align-center">
					<image src="../../static/images/my/help.png"></image>
					<view class="">{{$t('help.title')}}</view>
				</view>
				<image src="/static/images/my/right.png" style="width: 12rpx;height: 15rpx;" mode="widthFix"></image>
			</view>
			<view class="boxitem" @click="goNavs('/my/feedback/index')">
				<view class="flex align-center">
					<image src="../../static/images/my/yijian.png"></image>
					<view class="">{{$t('set.yjfk')}}</view>
				</view>
				<image src="/static/images/my/right.png" style="width: 12rpx;height: 15rpx;" mode="widthFix"></image>
			</view>
			<view class="boxitem" @click="goNavs('/my/setting/index')">
				<view class="flex align-center">
					<image src="../../static/images/my/set.png"></image>
					<view class="">{{$t('setting.title')}}</view>
				</view>
				<image src="/static/images/my/right.png" style="width: 12rpx;height: 15rpx;" mode="widthFix"></image>
			</view>
		</view>


		<u-picker :show="Languageshow" :columns="listLanguage" keyName="remark" @cancel="Languageshow = false"
			@confirm="confirm" :cancelText="$t('index.qx')" :confirmText="$t('index.sure')"></u-picker>
	</view>
</template>

<script>
	export default {
		data() {
			return {
				bgColor: 'linear-gradient(90deg, #FFFBFC 0%, #FFE0F1 42%, #F0E2FF 96%)',
				tuiguang: '',
				bgImg: '',
				fixeds: false,
				invitationCode: '',
				userId: '',
				XCXIsSelect: '否',
				isLogin: true,
				userInfo: {},
				jinbi: 0,
				money: 0,
				isVip: '',
				fans: 0, //粉丝
				follow: 0, //关注
				visitor: 0, //谁看过我

				zyType: '',
				Languageshow: false,
				listLanguage: [],

			}
		},
		onShareAppMessage(res) {
			return {
				path: '/pages/haodian/index?invitation=' + this.invitationCode, //这是为了传参   onload(data){let id=data.id;} 
				title: this.tuiguang,
				imageUrl: this.bgImg
			}
		},
		/*
		 * uniapp微信小程序分享页面到微信朋友圈
		 */
		onShareTimeline(res) {
			return {
				path: '/pages/haodian/index?invitation=' + this.invitationCode, //这是为了传参   onload(data){let id=data.id;} 
				title: this.tuiguang,
				imageUrl: this.bgImg
			}
		},
		//判断是否触底
		onPageScroll(e) {
			if (e.scrollTop > 140) {
				this.fixeds = true
			} else {
				this.fixeds = false
			}
		},
		onLoad(option) {
			uni.setNavigationBarTitle({
				title: this.$t('my.title')
			})
			this.invitationCode = uni.getStorageSync('invitationCode')
			this.userId = uni.getStorageSync('userId')

		},
		onShow() {
			this.XCXIsSelect = uni.getStorageSync('XCXIsSelect')
			this.userId = uni.getStorageSync('userId')
			if (this.userId) {
				this.isLogin = false
				this.getUserInfo()
				this.getMoneyjinbu() // 我的金币余额
				this.getMoney() // 我的收益余额
				this.getAmount() //获取统计
			} else {
				this.isLogin = true
				this.userInfo = {
					avatar: '',
					userName: ''
				}
				this.jinbi = 0
				this.money = 0
				this.isVip = ''
				this.fans = 0
				this.follow = 0
				this.visitor = 0
			}

		},
		methods: {
			confirm(e) {
				console.log(e)
				let languagelabel = e.value[0].remark
				let languagevalue = e.value[0].language
				let that = this
				that.Languageshow = false
				that.$Request.get('/app/configI18n/getLanguageByKey?language=' + languagevalue +
					'&primaryKey=language.tit,modalTitle.wxts,index.qx,index.sure').then(res => { // 选择语言弹框
					if (res.code == 0 && res.data) {
						let ts = ''
						let title = ''
						let no = ''
						let yes = ''
						res.data.forEach((d, index) => {
							if (d.primaryKey == 'modalTitle.wxts') {
								ts = d.languageValue
							}
							if (d.primaryKey == 'language.tit') {
								title = d.languageValue
							}
							if (d.primaryKey == 'index.qx') {
								no = d.languageValue
							}
							if (d.primaryKey == 'index.sure') {
								yes = d.languageValue
							}
						})
						uni.showModal({
							title: ts,
							content: title,
							showCancel: true,
							cancelText: no,
							confirmText: yes,
							success: res => {
								if (res.confirm) {
									that.zyType = languagevalue;
									uni.setLocale(languagevalue);
									uni.setStorageSync("UNI_LOCALE", languagevalue)
									uni.setStorageSync("language", languagevalue)
									that.$i18n.locale = languagevalue;
									// #ifdef APP-PLUS
									plus.runtime.restart();
									// #endif
									// #ifdef H5
									that.$router.go(0);
									// #endif


								}
							}
						});
					}
				});
			},
			qhTypeSel() {
				this.listLanguage = []
				this.$Request.get('/app/languageType/getLanguageTypeList').then(res => { // 获取国际化语种类别
					if (res.code == 0 && res.data) {
						this.listLanguage = [res.data.records]
						uni.setStorageSync("languageList", res.data.records)
						this.Languageshow = true
					}
				});
			},

			goLogin() {
				uni.navigateTo({
					url: '/pages/login/login'
				})
			},
			//获取统计
			getAmount() {
				this.$Request.getT('/app/userBrowse/selectAmount').then(res => {
					if (res.code == 0) {
						this.fans = res.data.fans
						this.follow = res.data.follow
						this.visitor = res.data.visitor
					}
				})
			},

			// 我的收益余额
			getMoney() {
				this.$Request.get("/app/userMoney/selectMyMoney").then(res => {
					if (res.code == 0 && res.data) {
						console.log(res.data.money)
						this.money = res.data.money
					}
				});
			},
			// 我的金币余额
			getMoneyjinbu() {
				this.$Request.get("/app/coin/userBlanace").then(res => {
					if (res.code == 0 && res.data) {
						this.jinbi = res.data.coinBalance
					}
				});
			},
			//联系客服
			changeKefu() {
				let that = this
				let SelKeFu = that.$queue.getData('SelKeFu')
				if (SelKeFu == '1') {
					let url = that.$queue.getData('SelKeFuLink');
					if (url.indexOf('/pages/') !== -1 || url.indexOf('/my/') !== -1) {
						uni.navigateTo({
							url
						});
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

				} else if (SelKeFu == '2') {
					uni.navigateTo({
						url: '/my/setting/chat'
					});
				} else if (SelKeFu == '4') {
					uni.navigateTo({
						url: '/my/setting/customer'
					});
				}
			},
			// 邀请码复制
			copyInvite(copy) {
				let that = this;
				uni.setClipboardData({
					data: copy,
					success: function(res) {
						uni.getClipboardData({
							success: function(res) {
								uni.showToast({
									title: that.$t('index.copyok'), //复制成功
									icon: 'none',
								});
							},
						});
					},
				});
			},
			//页面跳转
			goNavs(url) {
				if (this.userId) {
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
			checkEmptyOrNullProperties(obj) {
				let keysWithEmptyOrNullValues = [];
				for (let key in obj) {
					if (obj.hasOwnProperty(key)) {
						if (obj[key] === null || obj[key] === '') {
							keysWithEmptyOrNullValues.push(key);
						}

					}
				}
				return keysWithEmptyOrNullValues;
			},
			goNav(url) {
				if (this.userId) {
					this.$Request.getT("/app/user/selectUserById").then(re => {
						if (re.code == 0) {
							let user = re.data
							let obj = {
								sex: user.sex,
								age: user.age,
								phone: user.phone,
								userName: user.userName,
								avatar: user.avatar,
								height: user.height,
								weight: user.weight,
							}
							let a = this.checkEmptyOrNullProperties(obj)
							if (a.length == 0) {
								this.$Request.get("/app/user/selectUserById").then(res => {
									if (res.code == 0) {
										if (res.data.isAuthentication == 1) { //1 已实名
											uni.navigateTo({
												url
											})
										} else {
											this.$Request.get("/app/userCertification/queryInsert").then(
												ret => {
													if (ret.code == 0) {
														if (ret.data) {
															if (ret.data.status == 0) { //待审核
																uni.showToast({
																	title: this.$t('rx.shez'), //实名认证审核中，请等待通过
																	icon: 'none'
																})
																return
															}
															if (ret.data.status == 2) { //已拒绝
																uni.showModal({
																	title: this.$t('modalTitle.wxts'),
																	content: this.$t('user.rznj'), //实名认证被拒绝，请先去实名认证
																	cancelText: this.$t('index.qx'),
																	confirmText: this.$t('index.sure'),
																	success: function(res) {
																		if (res.confirm) {
																			uni.navigateTo({
																				url: '/my/renzheng/index'
																			})
																		} else if (res
																			.cancel) {
																			console.log(
																				'用户点击取消'
																			);
																		}
																	}
																});
																return
															}
														} else {
															uni.showModal({
																title: this.$t('modalTitle.wxts'),
																content: this.$t('user.qrz'), //您还未实名认证，请先去实名认证
																cancelText: this.$t('index.qx'),
																confirmText: this.$t('index.sure'),
																success: function(res) {
																	if (res.confirm) {
																		uni.navigateTo({
																			url: '/my/renzheng/index'
																		})
																	} else if (res
																		.cancel) {
																		console.log(
																			'用户点击取消');
																	}
																}
															});
														}
													}
												});
										}
									}
								});

							} else {
								a.some(ite => {
									switch (ite) {
										case 'avatar':
											uni.showModal({
												title: this.$t('modalTitle.wxts'),
												content: this.$t('user.wstx'),
												cancelText: this.$t('index.qx'),
												confirmText: this.$t('index.sure'),
												success: function(res) {
													if (res.confirm) {
														uni.navigateTo({
															url: '/pages/my/userInfo'
														})
													} else if (res.cancel) {
														console.log('用户点击取消');
													}
												}
											});
											return true;
											break;
										case 'userName':
											uni.showModal({
												title: this.$t('modalTitle.wxts'),
												content: this.$t('user.wxnc'),
												cancelText: this.$t('index.qx'),
												confirmText: this.$t('index.sure'),
												success: function(res) {
													if (res.confirm) {
														uni.navigateTo({
															url: '/pages/my/userInfo'
														})
													} else if (res.cancel) {
														console.log('用户点击取消');
													}
												}
											});
											return true;
											break;
										case 'age':
											uni.showModal({
												title: this.$t('modalTitle.wxts'),
												content: this.$t('user.wsage'),
												cancelText: this.$t('index.qx'),
												confirmText: this.$t('index.sure'),
												success: function(res) {
													if (res.confirm) {
														uni.navigateTo({
															url: '/pages/my/userInfo'
														})
													} else if (res.cancel) {
														console.log('用户点击取消');
													}
												}
											});
											return true;
											break;
										case 'sex':
											uni.showModal({
												title: this.$t('modalTitle.wxts'),
												content: this.$t('user.wsxb'),
												cancelText: this.$t('index.qx'),
												confirmText: this.$t('index.sure'),
												success: function(res) {
													if (res.confirm) {
														uni.navigateTo({
															url: '/pages/my/userInfo'
														})
													} else if (res.cancel) {
														console.log('用户点击取消');
													}
												}
											});
											return true;
											break;
										case 'phone':
											uni.showModal({
												title: this.$t('modalTitle.wxts'),
												content: this.$t('user.wsphoe'),
												cancelText: this.$t('index.qx'),
												confirmText: this.$t('index.sure'),
												success: function(res) {
													if (res.confirm) {
														uni.navigateTo({
															url: '/pages/my/userInfo'
														})
													} else if (res.cancel) {
														console.log('用户点击取消');
													}
												}
											});
											return true;
											break;
										case 'height':
											uni.showModal({
												title: this.$t('modalTitle.wxts'),
												content: this.$t('user.wsheight'), //请先去个人资料完善身高
												cancelText: this.$t('index.qx'),
												confirmText: this.$t('index.sure'),
												success: function(res) {
													if (res.confirm) {
														uni.navigateTo({
															url: '/pages/my/userInfo'
														})
													} else if (res.cancel) {
														console.log('用户点击取消');
													}
												}
											});
											return true;
											break;
										case 'weight':
											uni.showModal({
												title: this.$t('modalTitle.wxts'),
												content: this.$t('user.wsweight'), //请先去个人资料完善体重
												cancelText: this.$t('index.qx'),
												confirmText: this.$t('index.sure'),
												success: function(res) {
													if (res.confirm) {
														uni.navigateTo({
															url: '/pages/my/userInfo'
														})
													} else if (res.cancel) {
														console.log('用户点击取消');
													}
												}
											});
											return true;
											break;

										default:
											break;
									}
								})
							}

						}

					});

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
			//获取用户信息
			getUserInfo() {
				this.$Request.get("/app/user/selectUserById").then(res => {
					if (res.code == 0) {
						this.userInfo = res.data
						this.isVip = res.data.isVip
						this.invitationCode = res.data.invitationCode
						uni.setStorageSync('invitationCode', res.data.invitationCode)
						uni.setStorageSync('avatar', res.data.avatar)
						uni.setStorageSync('sex', res.data.sex)


					}
				});
			},
		}


	}
</script>

<style lang="scss">
	page {
		background: #F5F5F5;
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
		background: linear-gradient(90deg, #FFFBFC 0%, #FFE0F1 42%, #F0E2FF 96%);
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
		background: linear-gradient(to bottom, transparent, #F5F5F5);
		/* 垂直渐变，结束颜色为透明 */
		z-index: 2;
		/* 确保在水平渐变之上 */
	}

	.usrtinfo {
		position: relative;
		z-index: 9;
		padding: 20rpx 40rpx;
		display: flex;
		align-items: center;
		justify-content: space-between;

		.zhuy {
			font-family: PingFang SC;
			font-weight: 500;
			font-size: 24rpx;
			color: #999999;

			image {
				width: 10rpx;
				height: 20rpx;
				margin-left: 10rpx;
			}
		}

		.usrtleft {
			display: flex;
			align-items: center;

			.userAvatr {
				width: 143rpx;
				height: 143rpx;
				border-radius: 50%;
			}

			.nametut {
				font-family: Source Han Sans CN;
				font-weight: bold;
				font-size: 32rpx;
				color: #191919;
			}

			.woman {
				padding: 4rpx 10rpx;
				background: #FFEBF3;
				color: #FA6D8C;
				border-radius: 19rpx;
				font-family: PingFang SC;
				font-weight: 500;
				font-size: 24rpx;
				margin-right: 15rpx;

				image {
					width: 20rpx;
					height: 20rpx;
					margin-right: 6rpx;
				}
			}

			.man {
				background: #E0EDFD;
				color: #518DF7;
				font-size: 24rpx;
				border-radius: 19rpx;
				font-family: PingFang SC;
				font-weight: 500;
				padding: 4rpx 10rpx;
				margin-right: 15rpx;

				image {
					width: 20rpx;
					height: 20rpx;
					margin-right: 6rpx;
				}
			}

			.label {
				background: linear-gradient(90deg, #CCE6FF 0%, #7EBEFC 100%);
				border-radius: 19rpx;
				font-family: PingFang SC;
				font-weight: 500;
				font-size: 22rpx;
				color: #FFFFFF;
				padding: 4rpx 10rpx;
				margin-right: 15rpx;
			}

			.yaoma {
				font-family: Source Han Sans CN;
				font-weight: 400;
				font-size: 26rpx;
				color: #666666;

				display: flex;
				align-items: center;

				image {
					width: 22rpx;
					height: 22rpx;
					margin-left: 10rpx;
				}
			}
		}

	}

	// 关注 粉丝 
	.xinbox {
		position: relative;
		z-index: 9;
		display: flex;
		align-items: center;
		justify-content: space-between;
		padding: 30rpx 50rpx;

		.num {
			font-family: PingFang SC;
			font-weight: 800;
			font-size: 38rpx;
			color: #212121;
		}

		.tir {
			font-family: PingFang SC;
			font-weight: 500;
			font-size: 24rpx;
			color: #212121;
		}
	}

	// 个人账户样式
	.userzh {
		background: #FFFFFF;
		border-radius: 24rpx;
		margin: 20rpx 30rpx;
		padding: 20rpx 30rpx;

		.ustit {
			font-family: PingFang SC;
			font-weight: bold;
			font-size: 32rpx;
			color: #333333;
		}

		.box {
			width: 308rpx;
			background: #f3f5f9;
			border-radius: 12rpx;
			display: flex;
			align-items: center;
			justify-content: space-between;
			padding: 10rpx 0 20rpx 30rpx;


			.ustuts {
				font-family: Source Han Sans CN;
				font-weight: 400;
				font-size: 26rpx;
				color: #999999;
			}

			.usnum {
				font-family: PingFang SC;
				font-weight: bold;
				font-size: 40rpx;
				color: #333333;
				width: 150rpx;
			}
		}
	}

	.zybox {
		height: 140rpx;
		margin: 20rpx 30rpx;
		position: relative;

		image {
			width: 100%;
			height: 100%;
		}

		.zyleft {
			position: absolute;
			top: 30rpx;
			left: 40rpx;
		}

		.zytit {
			font-family: Source Han Sans CN;
			font-weight: 800;
			font-size: 32rpx;
			color: #4d3e8f;
		}

		.zytits {
			font-family: Source Han Sans CN;
			font-weight: 400;
			font-size: 26rpx;
			color: #4d3e8f;
			margin-top: 5rpx;
		}
	}

	.listbox {
		background: #FFFFFF;
		border-radius: 24rpx;
		padding: 20rpx 30rpx;
		margin: 20rpx 30rpx;


		.boxitem {
			font-family: PingFang SC;
			font-weight: 500;
			font-size: 24rpx;
			color: #333333;
			padding: 30rpx 0;
			display: flex;
			align-items: center;
			justify-content: space-between;

			image {
				width: 46rpx;
				height: 46rpx;
				margin-right: 15rpx;
			}
		}
	}
</style>