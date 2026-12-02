<template>
	<view class="">
		<!-- 自定义底部导航栏 -->
		<!-- #ifndef H5 -->
		<u-navbar :placeholder="true" :bgColor="bgColor" :title="$t('dt.title')">
			<view class="u-nav-slot" slot="left">

			</view>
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
					<!-- tab选择 -->
					<view class="tabHead">
						<u-tabs :list="tablist" :current="tabIndex" :scrollable="true" :activeStyle="activeStyle"
							:inactiveStyle="inactiveStyle" lineColor="#F46B72">
						</u-tabs>
					</view>
				</view>
			</u-sticky>
			<view>
				<!-- 动态 -->
				<view class="list-box-item">
					<Head v-if="list.length>0" :list="list" :className="false" @click="clickItem">
					</Head>
					<!-- 暂无数据 -->
					<block v-if="list.length == 0">
						<view class="flex justify-center" style="margin-top: 200rpx;">
							<image src="/static/images/index/empty.png" style="width: 500rpx;height: 500rpx;">
							</image>
						</view>
						<view class="flex justify-center"
							style="font-size: 32rpx;color: #999999;margin-top: 20rpx;font-weight: 700;">
							{{$t('empty.zwsj')}}
						</view>
					</block>
				</view>
			</view>

			<tki-qrcode ref="qrcode" :val="urls" :size="200" background="#ffffff" foreground="#000000"
				pdground="#000000" :onval="true" :loadMake="true" @result="qrR" :show="false"></tki-qrcode>
			<view class="cu-modal" v-if="haibaoShow&&imgSrc&&erweimapath" :class="modalName == 'Image' ? 'show' : ''"
				@tap="hideModal">
				<view class="cu-dialog" @tap="hideModal">
					<view class="bg-img">
						<wmPoster @success="posterSuccess" :imgSrc="imgSrc" :avatar="order.imageUrl"
							:isActivity="isActivity" :sex="order.sex" :age="order.age" :userName="order.nickName"
							:hdAdd="order.address" :hdTime="order.activityDate" :fbTime="order.createTime"
							:Referrer="$t('userText.myyqm')+':'+invitationCode" :QrSrc="erweimapath"
							:Title="order.content" :LineType="false"></wmPoster>
					</view>
				</view>
			</view>


			<view class="fabu" @click="gofabu">
				<image src="https://spjygj.xianmxkj.com/image/add.png"></image>
			</view>
	</view>
</template>

<script>
	let settingWritePhotosAlbum = false;
	import Head from '../../components/Head.vue'
	import wmPoster from '@/components/wm-poster/wm-posterhd.vue';
	import configdata from '@/common/config.js';
	export default {
		components: {
			Head,
			wmPoster,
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
		data() {
			return {
				bgColor: 'linear-gradient(90deg, #FEE3ED 0%, #FFF4FA 100%)',
				fixeds: false,

				tablist: [{
					name: '', //推荐
					sort: '1'
				}, {
					name: '', //关注
					sort: '1'
				}, {
					name: '', //附近
					sort: '2'
				}],
				tabIndex: 0,
				activeStyle: {
					'fontFamily': 'Source Han Sans CN',
					'fontWeight': '800',
					'fontSize': '34rpx',
					'color': '#2F2F2F'
				},
				inactiveStyle: {
					'fontFamily': 'Source Han Sans CN',
					'fontWeight': '500',
					'fontSize': '30rpx',
					'color': '#999999'
				},

				page: 1,
				pages: 1,
				limit: 10,
				lng: '',
				lat: '',
				tuiguang: '',
				bgImg: '',
				invitationCode: '',
				XCXIsSelect: '是',
				list: [],

				urls: '',
				haibaoImg: null,
				haibaoShow: false,
				erweimapath: '',
				modalName: '',
				order: {},
				imgSrc: '',


				ggList: [],
				ggIndex: 0,
				showGG: '否',
			}
		},
		onShareAppMessage(res) {
			console.log(res)
			if (res.from == 'button') {
				return {
					path: '/my/detail/listDetails?invitation=' + this.invitationCode + '&talkId=' + res.target.dataset
						.goodsId, //这是为了传参   onload(data){let id=data.id;} 
					title: res.target.dataset.imType,
					imageUrl: this.bgImg
				}
			} else {
				return {
					path: '/pages/haodian/index?invitation=' + this
						.invitationCode, //这是为了传参   onload(data){let id=data.id;} 
					title: this.tuiguang,
					imageUrl: this.bgImg
				}
			}

		},
		/*
		 * uniapp微信小程序分享页面到微信朋友圈
		 */
		onShareTimeline(res) {
			console.log(res)
			return {
				path: '/pages/haodian/index?invitation=' + this.invitationCode, //这是为了传参   onload(data){let id=data.id;} 
				title: this.tuiguang,
				imageUrl: this.bgImg
			}
		},
		onLoad(e) {
			uni.setNavigationBarTitle({
				title: this.$t('dt.title')
			})
			this.tablist[0].name = this.$t('index.tabtj')
			this.tablist[1].name = this.$t('dt.gz')
			this.tablist[2].name = this.$t('index.tabfj')
			this.$Request.getT('/app/common/type/116').then(res => { //分享文字
				if (res.code === 0) {
					if (res.data && res.data.value) {
						this.tuiguang = res.data.value;
					}
				}
			});
			this.$Request.getT('/app/common/type/313').then(res => { //分享图片配置 
				if (res.code === 0) {
					if (res.data && res.data.value) {
						this.bgImg = res.data.value;
					}
				}
			});

			this.$Request.getT('/app/common/type/141').then(res => { //H5是否分享app页面
				if (res.code === 0) {
					if (res.data && res.data.value && res.data.value == '是') {
						this.$Request.getT('/app/common/type/25').then(ress => { //app下载地址
							if (ress.code === 0) {
								if (ress.data && ress.data.value) {
									this.urls = ress.data.value;
								}
							}
						});
					} else {
						this.urls = this.$queue.publicYuMing() + '/pages/haodian/index?invitation=' + this
							.invitationCode
					}
				}
			});
			let that = this
			
			uni.showLoading({
				title: that.$t('loadingText.jzz') + '...'
			})
			//获取城市
			if (uni.getStorageSync('city') && uni.getStorageSync('lat')) {
				that.lat = uni.getStorageSync('lat')
				that.lng = uni.getStorageSync('lng')
				that.city = uni.getStorageSync('city')
				that.page = 0;
				that.getList('');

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

			this.showGG = this.$queue.getData("showGG");
			this.invitationCode = uni.getStorageSync('invitationCode')
			this.XCXIsSelect = this.$queue.getData("XCXIsSelect");

			if (uni.getStorageSync('token')) {
				this.getUserInfo()
			}

			this.getdtguanggao()
		},
		//下拉刷新
		onPullDownRefresh() {
			uni.showLoading({
				title: this.$t('loadingText.jzz')+'...'//加载中
			})
			this.page = 0
			this.getList('');

		},
		//上拉加载更多
		onReachBottom() {
			if (this.page < this.pages) {
				this.page += 1
				this.getList('refresh');
			} else {
				this.status = 'nomore'
				uni.showToast({
					title: this.$t('index.ddl')+'~',//已经到底了
					icon: 'none'
				})
			}
		},
		methods: {
			gofabu() {
				let token = this.$queue.getData('token');
				if (!token) {
					this.goLoginInfo();
					return;
				}
				uni.navigateTo({
					url: '/my/detail/releaseone'
				})
			},
			getUserInfo() {
				this.$Request.get("/app/user/selectUserById").then(res => {
					if (res.code == 0) {
						this.invitationCode = res.data.invitationCode
					}
				});
			},
			clickItem: function(options) {
				if (options.index == 0) {
					uni.navigateTo({
						url: '/my/detail/listDetails?talkId=' + this.list[options.id].talkId
					});
				} else if (options.index == 1) { //跳转主页
					//去关注页面
					uni.navigateTo({
						url: '/my/gird/zhuye?userId=' + this.list[options.id].userId
					});

				} else if (options.index == 2) {
					let token = this.$queue.getData('token');
					if (!token) {
						this.goLoginInfo();
						return;
					}
					this.guanzhu(this.list[options.id].userId, this.list[options.id]);
				} else if (options.index == 3) {
					let token = this.$queue.getData('token');
					if (!token) {
						this.goLoginInfo();
						return;
					}
					this.saveLove(this.list[options.id].talkId, this.list[options.id]);
				} else if (options.index == 6) { //跳转搭子详情

					uni.navigateTo({
						url: '/pages/index/gameDetail?activityId=' + this.list[options.id].activityId
					})
				} else if (options.index == 7) { //点击放大查看图片
					this.saveImg(this.list[options.id].imgleng, options.ind)
				} else if (options.index == 9) { //分享
					let token = this.$queue.getData('token');
					if (!token) {
						this.goLoginInfo();
						return;
					}
					if (this.list[options.id].activity) {
						this.isActivity = true
					} else {
						this.isActivity = false
					}

					this.$Request.getT('/app/common/type/313').then(res => { //分享图片配置
						if (res.code === 0) {
							if (res.data && res.data.value) {
								this.imgSrc = res.data.value
							}
						}
					});
					this.order = this.list[options.id]
					this.talkId = this.list[options.id].talkId
					if (this.order.activity && this.order.activity.activityDate) {
						this.order.activityDate = this.order.activity.activityDate.substring(0, 16)
					} else {
						this.order.activityDate = ''
					}

					let that = this
					// #ifdef APP
					//app分享 跳转小程序
					uni.share({
						provider: "weixin",
						scene: "WXSceneSession", //分享到聊天界面
						type: 5, //weixin  小程序
						imageUrl: that.imgSrc,
						title: that.order.content,
						miniProgram: {
							id: 'gh_e660aa02edb7', //微信小程序原始id
							// path: 'pages/haodian/index', //点击链接进入的页面
							path: 'my/detail/listDetails?invitation=' + that.invitationCode + '&talkId=' + that
								.list[options.id].talkId,
							type: 0, //微信小程序版本类型，可取值： 0-正式版； 1-测试版； 2-体验版。 默认值为0。
							webUrl: 'https://wap.mianyazuju.com' //兼容低版本的网页链接
						},
						success: function(res) {
							console.log("success:" + JSON.stringify(res));
						},
						fail: function(err) {
							console.log("fail:" + JSON.stringify(err));
						}
					});

					// #endif
					// #ifndef APP
					uni.downloadFile({
						url: that.config("APIHOST1") +
							'/app/invite/mpCreateQr?page=my/detail/listDetails&invitation=' + that
							.invitationCode + ',' + that.list[options.id].talkId,
						success: (res2) => {
							console.log(res2)
							that.erweimapath = res2.tempFilePath
						},
						fail: err => {
							console.log(err)
							uni.hideLoading();
							uni.showToast({
								title: that.$t('yao.hbsb'),//海报制作失败，图片下载失败
								icon: 'none'
							});
						},
						complete: com => {
							console.log(com)
							uni.showToast({
								title: com,
								icon: 'none'
							});
						},
					});
					that.showModal()
					// #endif
				} else if (options.index == 11) { //查看位置
					this.openMap(this.list[options.id].latitude, this.list[options.id].longitude, this.list[options.id]
						.address)
				} else if (options.index == 12) { //去投诉
					let talkId = this.list[options.id].talkId
					let userId = this.list[options.id].userId
					uni.navigateTo({
						url: '/my/order/complain?byUserId=' + userId + '&platform=3&platformId=' + talkId
					});
				} else if (options.index == 13) { //联系ta
					let byUserId = this.list[options.id].userId
					let userName = this.list[options.id].nickName

					this.goChat(byUserId, userName)
				} else if (options.index == 99) { //万能跳转
					this.goNavs(options.id)

				} else if (options.index == 18) { //跳转圈子
					uni.navigateTo({
						url: '/my/circle/detail?circleId=' + this.list[options.id].groupPlanId
					})

				}
			},

			//联系ta
			goChat(byUserId, userName) {
				if (uni.getStorageSync('token')) {
					this.receiveUserId = byUserId
					let userId = uni.getStorageSync('userId')
					this.$Request.postJson("/app/chat/insertChatConversation", {
						focusedUserId: byUserId,
						userId: userId,

					}).then(res => {
						if (res.code == 0) {
							this.chatConversationId = res.data.chatConversationId
							uni.navigateTo({
								url: '/pages/msg/chat?chatConversationId=' + res.data
									.chatConversationId +
									'&byUserId=' + byUserId + '&byNickName=' + userName
							})
						} else {
							uni.showToast({
								title: res.msg,
								icon: 'none'
							})
						}
					});
				} else {
					uni.navigateTo({
						url: '/pages/login/login'
					})
				}

			},
			// 一键导航
			openMap(latitude, longitude, address) {
				uni.openLocation({
					latitude: latitude - 0, //要去的纬度-地址       
					longitude: longitude - 0, //要去的经度-地址
					name: address, //地址名称
					address: address, //详细地址名称
					success: function() {
						console.log('导航成功');
					},
					fail: function(error) {
						console.log(error)
					}
				});
			},
			showModal() {
				// console.log(!this.haibaoImg, '88888888')
				if (!this.haibaoImg) {
					this.haibaoShow = true;
					// this.$queue.showLoading('海报生成中...');
					uni.showLoading({
						title:this.$t('yao.hbscz')+'...',
						icon:'none'
					})
				} else {
					this.modalName = 'Image';

				}
			},
			qrR(path) {
				// #ifdef H5
				this.erweimapath = path;
				// #endif
			},
			posterSuccess(haibaoImg) {
				this.haibaoImg = haibaoImg;
				this.modalName = 'Image';
			},
			hideModal() {
				this.modalName = null;
				this.haibaoImg = null
				this.haibaoShow = false

			},
			// 查看图片
			saveImg(photoImg, index) {
				let that = this
				// #ifdef APP
				// 在弹出选择弹框之前先判断一下是否获取了相册权限
				const sysInfo = uni.getSystemInfoSync()
				if (sysInfo.osName == 'ios') { //ios

				} else { //安卓
					var Manifest = plus.android.importClass("android.Manifest");
					var MainActivity = plus.android.runtimeMainActivity();
					let flag = MainActivity.checkSelfPermission(Manifest.permission
						.WRITE_EXTERNAL_STORAGE)
					console.log(flag); // 查看是否拥有相机权限 -1/0
					if (flag == -1) { //没有授权
						that.isShowTipImg = true
						plus.android.requestPermissions([
							'android.permission.WRITE_EXTERNAL_STORAGE'
						], (success) => {
							that.isShowTipImg = false
						}, (err) => {
							that.isShowTipImg = false
						})
						return
					} else {
						that.isShowTipImg = false
					}

				}
				// #endif

				uni.previewImage({
					current: index,
					urls: photoImg
				});
			},
			//关注
			guanzhu(userId, item) {
				this.$Request.get("/app/userFollow/insert", {
					followUserId: userId
				}).then(res => {
					if (res.code == 0) {
						uni.showToast({
							title: res.msg,
							icon: 'none'
						})
						
						if (item.followCount == 1) {
							item.followCount = 0
						} else {
							item.followCount = 1
						}
					}
				});
			},
			//点赞
			saveLove(talkId, item) {
				let userId = this.$queue.getData('userId');
				let data = {
					talkId: talkId,
					userId: userId
				}
				this.$Request.postJson('/app/gambit/saveGoodTalk', data).then(res => {
					if (res.status == 0) {
						if (item.goodTalkByUserCount == 1) {
							item.goodTalkByUserCount = 0
							item.goodTalkCount -= 1
						} else {
							item.goodTalkByUserCount = 1
							item.goodTalkCount += 1
						}
					} else {
						this.$queue.showToast(res.msg);
					}
				});
			},
			goFt() {
				if (uni.getStorageSync('token')) {
					this.$Request.get("/app/user/selectUserById").then(re => {
						if (re.code == 0) {
							let user = re.data
							let obj = {
								sex: user.sex,
								age: user.age,
								phone: user.phone,
								userName: user.userName,
								avatar: user.avatar,

							}
							let a = this.checkEmptyOrNullProperties(obj)
							if (a.length == 0) {
								uni.navigateTo({
									url: '/my/detail/releaseone'
								})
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
										default:
											break;
									}
								})
							}

						}

					});


				} else {
					uni.navigateTo({
						url: '/pages/login/login'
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

			config: function(name) {
				var info = null;
				if (name) {
					var name2 = name.split("."); //字符分割
					if (name2.length > 1) {
						info = configdata[name2[0]][name2[1]] || null;
					} else {
						info = configdata[name] || null;
					}
					if (info == null) {
						let web_config = cache.get("web_config");
						if (web_config) {
							if (name2.length > 1) {
								info = web_config[name2[0]][name2[1]] || null;
							} else {
								info = web_config[name] || null;
							}
						}
					}
				}
				return info;
			},
			getdtguanggao() { //动态广告配置  22
				this.$Request.getT('/app/banner/selectBannerList?classify=22').then(res => {
					if (res.code == 0) {
						this.ggList = res.data
					}
				})
			},
			getList(type) {
				// this.loadingType = 1;
				let rand = Math.floor(Math.random() * (8 - 5 + 1)) + 5

				let userId = this.$queue.getData('userId') ? this.$queue.getData('userId') : ''
				let followUserId = '';
				let isRecommend = '' //传1 就是推荐
				let sort = '' //传1 就是最新
				// alert(this.tabIndex)
				if (this.tabIndex == 1) {
					followUserId = userId;
				} else {
					followUserId = ''
				}
				if (this.tabIndex == 0) {
					isRecommend = 1
				} else {
					isRecommend = ''
				}
				if (this.tabIndex == 2) {
					sort = 2
				} else {
					sort = ''
				}

				let city = uni.getStorageSync('city')
				let datas = {
					page: this.page,
					size: this.limit,
					byUserId: userId,
					followUserId: followUserId,
					city: city,
					sort: sort,
					longitude: this.lng,
					latitude: this.lat,
					// sex: sex,
					isRecommend: isRecommend
				}
				
				this.$Request.getT('/app/gambit/selectTalkPage', datas).then(res => {
					if (res.status == 0) {
						this.pages = res.data.page.pages
						if (this.page == 0 || res.status) {
							this.list = [];
						}
						var time = '';
						res.data.list.forEach(d => {
							d.createTime = this.getDateDiff(d.createTime);
							if (d.distance) {
								if (d.distance >= 1000) {
									d.distance = Number(d.distance / 1000).toFixed(2) + 'km'
								} else {
									d.distance = Number(d.distance).toFixed(2) + 'm'
								}
							} else {
								d.distance = 0
							}

							let imgarr = []
							d.imgleng = []
							if (d.img) {
								d.img.split(',').forEach((dite, ind) => {
									if (dite) {
										imgarr.push(dite)
										d.imgleng.push(dite)
									}
								})
								d.img = imgarr.splice(0, 3)
							}
						})
						if (res.data.list) {
							for (var i in res.data.list) {
								res.data.list[i].gg = false;
								if (i == rand - 1 && res.data.list.length >= rand && this.ggList.length >
									0 && this.showGG != '否') {
									if (this.ggList.length > this.ggIndex) {
										this.ggList[this.ggIndex].gg = true;
										this.list.push(this.ggList[this.ggIndex]);
										this.ggIndex++
									}
								}
								this.list.push(res.data.list[i])
							}
							
						}
						if (this.page < this.pages) { //还有下一页
							this.loadingType = 0;
						} else {
							this.loadingType = 2;
						}
					} else {
						this.loadingType = 2;
					}
					uni.hideLoading();
					uni.stopPullDownRefresh();
				});
			},
			clickChange(index) {
				this.tabIndex = index
				this.page = 0
				this.getList('');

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
			// 跳转配置路由
			goNavs(item) {
				if (item.name === '跳转小程序') {
					// #ifdef MP-WEIXIN
					let wxitem = item.describes.split('~');
					uni.navigateToMiniProgram({
						appId: wxitem[0],
						path: wxitem[1],
						envVersion: 'release',
						success(res) {
							// 打开成功
							console.log(res);
						}
					})
					return;
					// #endif
				}
				let url = item.url
				if (url) {
					if (url.indexOf('/pages/') !== -1 || url.indexOf('/my/') !== -1 || url.indexOf('/package/') !== -1) {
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
						that.page = 0;
						that.getList('');


					}
				});

			},
			//商家入住
			installDianPu() {
				if (uni.getStorageSync('token')) {
					uni.navigateTo({
						url: '/package/pages/daili/ruzhu?shopIndex=0'
					})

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

			getDateDiff(data) {
				// 传进来的data必须是日期格式，不能是时间戳
				//var str = data;
				//将字符串转换成时间格式
				var timePublish = new Date(data);
				var timeNow = new Date();
				var minute = 1000 * 60;
				var hour = minute * 60;
				var day = hour * 24;
				var month = day * 30;
				var result = "2";

				var diffValue = timeNow - timePublish;
				var diffMonth = diffValue / month;
				var diffWeek = diffValue / (7 * day);
				var diffDay = diffValue / day;
				var diffHour = diffValue / hour;
				var diffMinute = diffValue / minute;


				if (diffMonth > 3) {
					result = timePublish.getFullYear() + "-";
					result += timePublish.getMonth() + "-";
					result += timePublish.getDate();
				} else if (diffMonth > 1) { //月
					result = data.substring(0, 16);
				} else if (diffWeek > 1) { //周
					result = data.substring(0, 16);
				} else if (diffDay > 1) { //天
					result = data.substring(0, 16);
				} else if (diffHour > 72) { //小时
					// result = parseInt(diffHour) + "小时前";
					result = timePublish.getFullYear() + "-";
					result += timePublish.getMonth() + "-";
					result += timePublish.getDate();
				} else if (diffHour > 1) { //小时
					result = parseInt(diffHour) + this.$t('dt.hourfb');//"小时前发布";
				} else if (diffMinute > 1) { //分钟
					result = parseInt(diffMinute) + this.$t('dt.minutesfb');//"分钟前发布";
				} else {
					result = this.$t('dt.now');//"刚刚发布";
				}
				return result;
			},
			//统一登录跳转
			goLoginInfo() {
				uni.navigateTo({
					url: '/pages/login/login'
				});
			},
		},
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
		background: linear-gradient(to bottom, transparent, #F5F5F5);
		/* 垂直渐变，结束颜色为透明 */
		z-index: 2;
		/* 确保在水平渐变之上 */
	}

	.tabHead {
		position: relative;
		z-index: 99;
		display: flex;
		align-items: center;
		padding: 20rpx 30rpx;


	}

	.fabu {
		position: fixed;
		bottom: 200rpx;
		right: 30rpx;
		z-index: 99;
		image{
			width: 100rpx;
			height: 100rpx;
		}
	}
</style>