<template>
	<view>
		<!-- 顶部标题栏 -->
		<view class="head">
			<u-navbar @leftClick="leftClick" :leftIconColor="isTop?'#000':'#ffffff'" :leftText="leftText" :title="title"
				:bgColor="!isTop?'rgba(255,255,255,0)':'#ffffff'" :safeAreaInsetTop="true">
			</u-navbar>
		</view>
		<!-- 背景图 -->
		<view class="myBgImgs">
			<view>
				<!-- @tap='uploadMyImage(swiperImage)' -->
				<view v-if="swiperImage" @click="openpopup(swiperImage)">
					<image lazy-load="true" fade-show="true" :src="swiperImage" style="width: 100%; height:500upx;"
						mode="aspectFill"></image>
				</view>
				<!-- @tap='uploadMyImage(bgImage)' -->
				<view v-else @click="openpopup(bgImage)">
					<image lazy-load="true" fade-show="true" :src="bgImage" style="width: 100%; height:500upx;"
						mode="aspectFill">
					</image>
				</view>
			</view>
		</view>
		<!-- 用户信息 -->
		<view class="userInfo" :style="isFj==2?'background:#FFFFFF':''">
			<view class="userInfos">
				<view class="userbg">
					<view class="userInfos-top flex ">
						<view class="userInfos-top-r">
							<image @click="priveImgs(0,[userInfo.avatar])"
								:src="userInfo && userInfo.avatar?userInfo.avatar:logo" mode="aspectFill"></image>


						</view>

					</view>
					<view class="flex align-center justify-end  ">
						<view class="jybtn" @click="goChat" v-if="userId!=userInfo.userId&&!userInfo.userApply">
							<image src="../../my/static/jiaoyou/xiaoxi.png"></image>
						</view>
						<view class="jybtns" @click="goDetail()" v-if="userprofile">{{$t('zy.zybtn')}}</view>
					</view>
				</view>
				<view class="userInfos-top-lox">
					<view class="userInfos-top-l">
						<view class="flex align-center justify-between">
							<view class="userInfos-top-l-t flex align-center">
								{{userInfo.userName?userInfo.userName:''}}
								<image src="../../my/static/jiaoyou/renzheng.png"
									v-if="userInfo.consortiaId==1&&isFj!=2" style="width: 36rpx;height: 36rpx;"
									mode="widthFix" class="margin-left-xs"></image>
							</view>
						</view>
						<view class="userInfos-top-l-b flex align-center margin-top-sm" v-if="isFj!=2">
							<!-- 性别/年龄 -->
							<view v-if="userInfo.sex==1&&userInfo.age"
								class="userInfos-top-l-b-x flex align-center justify-center manActive">
								<image src="../../static/images/jiaoyou/man.png">
								</image>
								{{userInfo.age}}
							</view>
							<view v-if="userInfo.sex==2&&userInfo.age"
								class="userInfos-top-l-b-x flex align-center justify-center wmanActive ">
								<image src="../../static/images/jiaoyou/woman.png">
								</image>
								{{userInfo.age}}
							</view>
							<!-- <view class="lael" v-if="userInfo.label">{{userInfo.label}}</view> -->
							<view class="hlabe" v-if="userInfo.weight">{{userInfo.weight}}kg</view>
							<view class="hlabe" v-if="userInfo.height">{{userInfo.height}}cm</view>
							
							<view class="yuyin" @click="playVoice" v-if="userInfo.musicUrl">
								<image src="../static/jiaoyou/zanting.png" v-if="!isPlay" class="isbf"></image>
								<image src="../static/jiaoyou/zhengzaibof.png" v-else class="isbf"></image>
								<image src="../static/jiaoyou/yinpin.png" class="isyinpin"></image>
								{{userInfo.musicSec}}"
							</view>
						</view>

						<view class="userInfos-top-l-b flex align-center margin-top-sm" v-if="isFj!=2">
							<view class="yaoma" v-if="userInfo.invitationCode"
								@click.stop="copyInvite(userInfo.invitationCode)">
								ID:{{userInfo.invitationCode}}
								<image src="../../static/images/jiaoyou/copy.png"></image>
							</view>
							<view v-if="userInfo.city" @click="gxweizhi()" class="userInfos-top-l-b-xs  margin-left">
								IP:{{userInfo.city}}
							</view>
						</view>
						<!-- 个人简介 -->
						<view class="userInfos-content flex" v-if="userInfo.content&&isFj!=2">
							{{userInfo && userInfo.content?userInfo.content:$t('zy.zwjs')}}
						</view>


					</view>

				</view>
				<block>
					<view class="jinyongbix " v-if="isFj==2">
						<image src="../static/jinyong.png" mode="widthFix"></image>
					</view>
				</block>
				<view style="width: 100%;height:10rpx;background: #F2F2F7;"></view>
				<block v-if="isFj!=2">
					<!-- tabs -->
					<!-- #ifdef H5 -->
					<u-sticky offsetTop="0" zIndex="99">
					<!-- #endif -->
						<!-- #ifndef H5 -->
						<u-sticky offsetTop="80" zIndex="99">
						<!-- #endif -->
							<view class="userInfos-tabs">
								<view v-for="(item,index) in tabs" :key="index" class="sxtab"
									:class="current==index?'sxActTab':''" @click="clickTabs(index)">
									<view class="Tabname">{{item.name}}</view>
									<view class="line" v-if="current==index">
										<image src="../../static/images/jiaoyou/tabindex.png"></image>
									</view>
								</view>
							</view>
						</u-sticky>

						<!-- TA的动态 -->
						<view class="userInfos-list " v-if="current == 0">
							<view class=" ">
								<Head bgColor="#FFFFFF" :list="myDtList" @click="clickItem" :current="66">
								</Head>
							</view>
							<view class="empty" v-if="myDtList.length == 0">
								<image src="/static/images/index/empty.png" mode="widthFix"></image>
								<view class="empty-txt">
									{{$t('empty.zwsjs')}}
								</view>
							</view>
							<u-loadmore v-if="myDtList.length>2" :status="status" />
						</view>
						<!-- TA的相册 -->
						<view v-if="current == 1" class="margin-lr  flex align-center justify-between flex-wrap">
							<view @click="priveImgs(index,listphoto)" class="userInfos-list-phone"
								v-for="(item,index) in listphoto" :key="index">
								<image :src="item" mode="aspectFill"></image>
							</view>
							<view class="userInfos-list-phone" style="height: 0;">

							</view>
							<view class="empty" v-if="listphoto.length == 0">
								<image src="/static/images/index/empty.png" mode="widthFix"></image>
								<view class="empty-txt">
									{{$t('empty.zwsjs')}}
								</view>
							</view>
						</view>

				</block>
			</view>

			<tki-qrcode ref="qrcode" :val="urls" :size="200" background="#FFFFFF" foreground="#000000"
				pdground="#000000" :onval="true" :loadMake="true" @result="qrR" :show="false"></tki-qrcode>
			<view class="cu-modal" :class="modalName == 'Image' ? 'show' : ''" @tap="hideModal">
				<view class="cu-dialog" v-if="imgSrc && erweimapath && haibaoShow" @tap="hideModal">
					<view class="bg-img">
						<wmPoster @success="posterSuccess" :imgSrc="imgSrc" :avatar="order.imageUrl"
							:isActivity="isActivity" :sex="order.sex" :age="order.age" :userName="order.nickName"
							:hdAdd="order.address" :hdTime="order.activityDate"
							:Referrer="$t('userText.myyqm')+':'+invitationCode" :QrSrc="erweimapath"
							:Title="order.content" :LineType="false"></wmPoster>
					</view>
				</view>
			</view>

			<u-popup :show="bgshow" @close="bgshow = false" mode="bottom" :round="24" zIndex="999" zIndexs="99">
				<view class="padding-sm" style="height: 680rpx;padding-bottom: 120rpx;">
					<view class="text-lg text-center padding-bottom-sm">{{$t('zy.xzbjt')}}</view>
					<scroll-view :scroll-top="0" scroll-y="true" class="scroll-Y">
						<view class="scroll-view-item ">
							<view class="flex align-center flex-wrap">
								<view v-for="(item,index) in swiperList" :key="index" class=""
									style="width: 208rpx;height: 208rpx;margin-bottom: 12rpx;position: relative;margin-right:15rpx;margin-left:16rpx"
									@click.stop="saveImg(item.imageUrl)">
									<image :src="item.imageUrl" style="width: 100%;height: 100%;border-radius: 12rpx;"
										mode="aspectFill"></image>
									<view style="position: absolute;top: 10rpx;right: 0;">
										<u-radio-group v-model="item.radiovalue" placement="column"
											@change="groupChange(item)">
											<u-radio :customStyle="{marginBottom: '0px'}">
											</u-radio>
										</u-radio-group>
									</view>
								</view>
								<view @click="uploadMyImage()" class="flex align-center justify-center radius"
									style="background: #F5F5F5;width: 208rpx;height: 208rpx;margin-bottom: 12rpx;border-radius: 12rpx;margin-right:15rpx;margin-left:16rpx">
									<view class="text-center">
										<image src="../../static/images/index/addimage.png"
											style="width: 54rpx;height: 47rpx;">
										</image>
										<view style="font-size: 24rpx;color: #C2C2C2;">{{$t('zy.add')}}</view>
									</view>
								</view>
							</view>

						</view>
					</scroll-view>

				</view>
			</u-popup>



		</view>



		<u-popup :show="show" @close="show = false" mode="center" round="24" bgColor="transparent">
			<view class="popupshow">
				<view class="popupbox">
					<view class="title">{{$t('rz.title')}}</view>
					<!-- 关闭按钮 -->
					<view class="close" @click="show = false">
						<image src="../../static/images/jiaoyou/close.png"></image>
					</view>
					<view class="tit">{{$t('rz.plasq')}}</view>
					<view class="btn" @click="goRenzheng">{{$t('rz.qrsm')}}</view>
				</view>
			</view>
		</u-popup>
		<u-popup :show="shows" @close="shows = false" mode="center" round="24" bgColor="transparent">
			<view class="popupshow">
				<view class="popupbox">
					<view class="title">{{$t('rz.title')}}</view>
					<!-- 关闭按钮 -->
					<view class="close" @click="shows = false">
						<image src="../../static/images/jiaoyou/close.png"></image>
					</view>
					<view class="tit">{{$t('rz.plabjj')}}</view>
					<view class="btn" @click="goRenzheng">{{$t('rz.cxsm')}}</view>
				</view>
			</view>
		</u-popup>
	</view>
</template>

<script>
	import Head from '../../components/Head.vue'
	import empty from '../../components/empty.vue'
	import wmPoster from '@/components/wm-poster/wm-posterhd.vue';
	import configdata from '@/common/config.js';
	var innerAudioContext; //播放
	export default {
		components: {
			empty,
			Head,
			wmPoster,
		},
		data() {
			return {
				leftText: '',
				status: 'loadmore',

				userId: '', //自己的userId
				logo: '../../static/logo.png',
				byUserId: '', //用户userId
				activityCount: 0, //累计参加搭子次数



				userInfo: {}, //用户信息
				listphoto: [], //用户相册
				isfollow: false, //是否关注
				current: 0,
				tabs: [{
						name: '', //TA的动态
						status: 0
					},
					{
						name: '', //TA的相册
						status: 2
					}
				],
				page: 1,
				pages: 1,
				limit: 10,

				myDtList: [], //动态数据

				isTop: false,
				title: '',
				tuiguang: '', //分享文字
				bgImg: '', //分享背景图
				swiperList: [],
				bgImage: '',
				swiperImage: '',

				urls: '',
				haibaoImg: null,
				haibaoShow: false,
				erweimapath: '',
				modalName: '',
				order: {},
				imgSrc: '',
				bgshow: false,

				isActivity: false,




				chatConversationId: '',
				isFj: -1,

				show: false,
				shows: false,
				AUDIO: uni.createInnerAudioContext(),
				isPlay: false,
				isVip: '',
				userprofile: {}
			}
		},
		onShareAppMessage(res) {
			if (res.from == 'button') {
				return {
					path: '/my/detail/listDetails?invitation=' + this.invitationCode + '&talkId=' + res.target.dataset
						.goodsId, //这是为了传参   onload(data){let id=data.id;} 
					title: res.target.dataset.imType,
					imageUrl: this.bgImg
				}
			} else {
				return {
					path: '/my/gird/zhuye?invitation=' + this.invitationCode + '&userId=' + this
						.byUserId, //这是为了传参   onload(data){let id=data.id;} 
					title: this.tuiguang,
					imageUrl: this.bgImg
				}
			}
		},
		/*
		 * uniapp微信小程序分享页面到微信朋友圈
		 */
		onShareTimeline(res) {
			return {
				path: '/my/gird/zhuye?invitation=' + this.invitationCode + '&userId=' + this
					.byUserId, //这是为了传参   onload(data){let id=data.id;} 
				title: this.tuiguang,
				imageUrl: this.bgImg
			}
		},
		//判断是否触底
		onPageScroll(e) {
			if (e.scrollTop > 140) {
				this.isTop = true
				// this.title = this.userName
				this.title = this.userInfo.userName
			} else {
				this.isTop = false
				this.title = ''
			}
		},
		onLoad(option) {
			uni.setNavigationBarTitle({
				title: this.$t('zy.title')
			})
			this.tabs[0].name = this.$t('zy.dt') //TA的动态
			this.tabs[1].name = this.$t('zy.xc') //TA的相册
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
			// #ifdef MP-WEIXIN
			if (option.scene) {
				const scene = decodeURIComponent(option.scene);
				this.$queue.setData('inviterCode', scene.split(',')[0]);
				this.byUserId = scene.split(',')[1]
			}
			// #endif
			this.invitationCode = uni.getStorageSync('invitationCode')
			this.userId = uni.getStorageSync('userId')
			//获取并储存当前用户的userid
			if (option.userId) {
				if (!this.byUserId) {
					this.byUserId = option.userId
				}

				//获取用户信息
				this.getByUserInfo()
				//查询关注状态
				this.getTaskList();

				//获取动态
				let dats = {
					userId: this.byUserId,
					byUserId: this.userId,
					state: 300
				}
				this.$Request.postJson('/app/message/insertMessage', dats).then(res => { //userId 传对方 byUserId 传你自己
					if (res.code == 0) {}
				});
			}
			if (this.userId) {
				this.getguanzhu()
				this.getmyInfo()
				// 查询资料详情
				this.getDetailsInfo()
			}
			//语音自然播放结束
			this.AUDIO.onEnded((res) => {
				this.isPlay = !this.isPlay;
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
						this.urls = this.$queue.publicYuMing() + '/my/gird/zhuye?invitation=' + this
							.invitationCode + '&userId=' + this.byUserId;
					}
				}
			});
		},
		onShow() {


		},
		onReady() {
			this.AUDIO.onEnded(function(res) {
				this.isPlay = false;
			});
		},
		onUnload() {
			if (this.isPlay) {
				this.AUDIO.stop();
			}
			this.isPlay = !this.isPlay;
		},
		onReachBottom: function() {
			if (this.page < this.pages) {
				this.page += 1
				this.status = 'loading'
				this.getTaskList()
			} else {
				this.status = 'nomore'
			}
		},
		onPullDownRefresh: function() {
			this.page = 1
			this.getTaskList()
		},
		methods: {
			// 查询资料详情
			getDetailsInfo() {
				let data = {
					userId: this.byUserId
				}
				this.$Request.get("/app/userIssue/selectUserIssueDetailsByUserIds", data).then(res => {
					if (res.code == 0) {
						this.userprofile = res.data
					}
				});
			},
			//获取用户信息
			getmyInfo() {
				this.$Request.get("/app/user/selectUserById").then(res => {
					if (res.code == 0) {
						this.isVip = res.data.isVip
					}
				});
			},
			// 播放语音
			playVoice() {
				console.log(this.isPlay)
				this.AUDIO.src = this.userInfo.musicUrl;
				if (this.isPlay) {
					this.AUDIO.stop();
				} else {
					this.AUDIO.play();
				}
				this.isPlay = !this.isPlay;
			},
			// 跳转实名认证
			goRenzheng() {
				this.show = false
				uni.navigateTo({
					url: '/my/renzheng/index'
				})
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
									title: that.$t('index.copyok'), //"复制成功",
									icon: 'none',
								});
							},
						});
					},
				});
			},
			gxweizhi() {
				if (this.byUserId == this.userId) {
					let that = this
					uni.getLocation({
						success(ret) {
							that.getLatAndLngAddress(ret.latitude, ret.longitude)
						},
						fail(err) {
							uni.showToast({
								title: that.$t('dt.adderrs'), //'获取位置失败',
								icon: 'none'
							})
						}
					})
				}

			},
			//根据经纬度获取地址
			getLatAndLngAddress(lat, lng) {
				uni.showLoading({
					title: this.$t('zy.gxwz') //'更新位置中...'
				})
				let data = {
					lat: lat,
					lng: lng,
				}
				this.$Request.get('/app/Login/selectAddress', data).then(res => {
					if (res.code == 0) {
						let datas = {
							city: res.data.addressComponent.city,
							province: res.data.addressComponent.province
						}
						this.$Request.post('/app/user/updateUserCity', datas).then(ret => {
							if (ret.code == 0) {
								this.getByUserInfo()

							} else {
								uni.showToast({
									title: ret.msg,
									icon: 'none'
								})
							}
							uni.hideLoading()
						})

					} else {
						uni.showToast({
							title: res.msg,
							icon: 'none'
						})
					}
				})
			},

			goTousu() {
				if (uni.getStorageSync('token')) {
					this.isShow = false
					uni.navigateTo({
						url: '/my/order/complain?byUserId=' + this.userId + '&platform==2&platformId=' + this
							.byUserId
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


			getBgImg() {
				this.$Request.get("/app/banner/selectBannerList", {
					classify: 30,
					languageType:uni.getStorageSync('language')
				}).then(res => {
					if (res.code == 0) {
						let arr = []
						res.data.forEach(d => {
							d.radiovalue = false
							d.imageUrl = d.imageUrl
							arr.push(d)
						})
						this.swiperList = arr
						if (res.data.length != 0) {
							this.bgImage = res.data[0].imageUrl
						}


					}
				});
			},
			groupChange(n) {
				console.log('groupChange', n);
				let userBackgroundImage = n.imageUrl
				this.$Request.postJson("/app/user/updateUser", {
					userBackgroundImage: userBackgroundImage
				}).then(res => {
					if (res.code === 0) {
						uni.showToast({
							title: this.$t('zy.qhcg'), //切换成功
							icon: "none"
						})
						this.getByUserInfo()
						this.bgshow = false
					} else {
						uni.showToast({
							title: res.msg,
							icon: "none"
						})
					}
				})

			},
			// 查看图片
			saveImg(photoImg) {
				let imgsArray = [];
				imgsArray[0] = photoImg;
				uni.previewImage({
					current: 0,
					urls: imgsArray
				});
			},
			openpopup(bgImage) {
				if (this.userId == this.byUserId) {
					if (uni.getStorageSync('token')) {
						this.getBgImg()
						this.bgshow = true
					} else {
						uni.navigateTo({
							url: '/pages/login/login'
						})
					}

				} else {
					this.saveImg(bgImage)
				}
			},
			uploadMyImage(bgImage) {
				let that = this
				that.bgshow = false
				uni.chooseImage({
					count: 1,
					sourceType: ['album', 'camera'],
					success: res => {
						for (let i = 0; i < res.tempFilePaths.length; i++) {
							uni.showLoading({
								title: that.$t('loadingText.jzz') // '加载中'
							});
							uni.uploadFile({ // 上传接口
								// url: that.config("APIHOST1") + '/alioss/uploads', //真实的接口地址
								url: 'https://wap.mianyazuju.com/sqx_fast/alioss/uploads', //真实的接口地址
								filePath: res.tempFilePaths[i],
								name: 'file',
								success: (uploadFileRes) => {
									uni.hideLoading();
									let url = JSON.parse(uploadFileRes.data)
									if (url.code == 0) {
										that.$Request.postJson("/app/user/updateUser", {
											userBackgroundImage: url.data
												.toString(),
										}).then(res => {
											if (res.code === 0) {
												uni.showToast({
													title: that.$t(
														'loadingText.scgx'
													), //'上传成功',
													icon: "none"
												})
												that.getByUserInfo()
											} else {
												uni.showToast({
													title: res.msg,
													icon: "none"
												})
											}
										})
									} else {
										uni.showToast({
											title: url.msg,
											icon: 'none',
											duration: 2000
										})
									}

								}
							});
						}
					}
				})
			},

			//预览图片
			priveImgs(index, url) {
				uni.previewImage({
					current: index,
					urls: url
				})
			},
			//跳转搭子详情
			goDetail(e) {
				
				if(uni.getStorageSync('token')){
					uni.navigateTo({
						url: '/package/pages/game/detail?userIssueId=' + this.userprofile.userIssueId
					});
				}else{
					uni.navigateTo({
						url: '/pages/login/login'
					});
				}
				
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
						// this.page = 1;
						// this.getTaskList();
						if (item.goodTalkByUserCount == 1) {
							item.goodTalkByUserCount = 0
						} else {
							item.goodTalkByUserCount = 1
						}

					} else {
						this.$queue.showToast(res.msg);
					}
				});
			},
			// 查看图片
			saveImgs(photoImg, index) {
				uni.previewImage({
					current: index,
					urls: photoImg
				});
			},
			//动态操作
			clickItem: function(options) {
				console.log(options)
				if (options.index == 0) {
					uni.navigateTo({
						url: '/my/detail/listDetails?talkId=' + this.myDtList[options.id].talkId
					});
				} else if (options.index == 2) {
					let token = this.$queue.getData('token');
					if (!token) {
						uni.navigateTo({
							url: '/pages/login/login'
						});
						return;
					}
					this.guanzhu(this.myDtList[options.id].userId, this.myDtList[options.id]);
				} else if (options.index == 3) {
					let token = this.$queue.getData('token');
					if (!token) {
						uni.navigateTo({
							url: '/pages/login/login'
						});
						return;
					}
					this.saveLove(this.myDtList[options.id].talkId, this.myDtList[options.id]);
				} else if (options.index == 6) {
					uni.navigateTo({
						url: '/pages/index/gameDetail?activityId=' + this.myDtList[options.id].activityId
					})
				} else if (options.index == 7) { //点击放大查看图片
					this.saveImgs(this.myDtList[options.id].imgleng, options.ind)
				} else if (options.index == 9) { //分享
					console.log(this.myDtList[options.id])
					if (this.myDtList[options.id].activity) {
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

					this.order = this.myDtList[options.id]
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
								.myDtList[options.id].talkId,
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
							.invitationCode + ',' + that.myDtList[options.id].talkId,
						success: (res2) => {
							console.log(res2)
							that.erweimapath = res2.tempFilePath
						},
						fail: err => {
							console.log(err)
							uni.hideLoading();
							uni.showToast({
								title: that.$t('yao.hbsb'), //'海报制作失败，图片下载失败',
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
					this.openMap(this.myDtList[options.id].latitude, this.myDtList[options.id].longitude, this
						.myDtList[options.id]
						.address)
				} else if (options.index == 12) { //去投诉
					let talkId = this.myDtList[options.id].talkId
					let userId = this.myDtList[options.id].userId
					uni.navigateTo({
						url: '/my/order/complain?byUserId=' + userId + '&platform=3&platformId=' + talkId
					});
				} else if (options.index == 13) { //联系ta
					let byUserId = this.myDtList[options.id].userId
					let userName = this.myDtList[options.id].nickName

					this.goChat(byUserId, userName)
				} else if (options.index == 18) { //跳转圈子
					// console.log(options.id, '99')
					uni.navigateTo({
						url: '/my/circle/detail?circleId=' + this.myDtList[options.id].groupPlanId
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
				this.showShare = false
				if (!this.haibaoImg) {
					this.haibaoShow = true;
					// this.$queue.showLoading('海报生成中...');
					uni.showLoading({
						title: this.$t('yao.hbscz')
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
			},
			//获取我的动态
			getTaskList() {
				let userId = this.$queue.getData('userId') ? this.$queue.getData('userId') : '';
				this.$Request.getT('/app/gambit/selectTalkPage?page=' + (this.page - 1) + '&size=' + this.limit +
					'&byUserId=' +
					userId + '&userId=' + this.byUserId + '&followUserId=' + 0).then(res => {
					uni.stopPullDownRefresh()
					if (res.status == 0) {
						this.pages = res.data.page.pages
						if (this.page + 1 < this.pages) {
							this.status = 'loadmore'
						} else {
							this.status = 'nomore'
						}
						var time = []
						res.data.list.forEach(d => {

							d.createTime = this.getDateDiff(d.createTime);
							if (d.createTime === time) {
								d.createTime = '';
							} else {
								time = d.createTime;
							}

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
							if (d.isWangZhe) {
								d.isWangZhe = d.isWangZhe.split(',')
							}
						})
						if (this.page = 1) {
							this.myDtList = res.data.list
						} else {
							this.myDtList = [...this.myDtList, ...res.data.list]
						}
					}
					uni.hideLoading();
				});
			},
			//返回上一页
			leftClick() {
				// var page = pages[pages.length - 2];
				var pages = getCurrentPages();
				console.log(pages)
				if (pages.length > 1) {
					uni.navigateBack()
				} else {
					uni.switchTab({
						url: '/pages/haodian/index'
					})
				}
				// uni.navigateBack()
			},

			//切换tabs
			clickTabs(index) {
				this.page = 1
				this.current = index
				this.getTaskList()
				console.log(index)
			},
			//查询关注状态
			getguanzhu() {
				this.$Request.getT("/app/userFollow/selectFollowUser?followUserId=" + this.byUserId).then(res => {
					if (res.code == 0) {
						this.isfollow = res.data
					}
				});
			},
			//关注/取消关注
			guanzhu() {
				if (uni.getStorageSync('token')) {
					this.$Request.get("/app/userFollow/insert", {
						followUserId: this.byUserId
					}).then(res => {
						if (res.code == 0) {
							uni.showToast({
								title: res.msg,
								icon: 'none'
							})
							this.getguanzhu()
							this.getTaskList()()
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

			//联系ta
			goChat() {
				if (!uni.getStorageSync('token')) {
					uni.navigateTo({
						url: '/pages/login/login'
					})
					return
				}
				this.$Request.get("/app/user/selectUserById").then(res => {
					if (res.code == 0) {
						if (res.data.isAuthentication == 1) { //1 已实名
							this.$Request.postJson("/app/chat/insertChatConversation", {
								focusedUserId: this.byUserId,
								userId: this.userId
							}).then(res => {
								if (res.code == 0) {
									this.chatConversationId = res.data.chatConversationId
									let userName
									if (this.userInfo && this.userInfo.userName) {
										userName = this.userInfo.userName
									} else {
										userName = this.$t('zy.chat') //'聊天'
									}
									uni.navigateTo({
										url: '/pages/msg/chat?chatConversationId=' + res.data
											.chatConversationId +
											'&byUserId=' + this.byUserId + '&byNickName=' + this
											.userInfo
											.userName
									})
								} else {
									uni.showToast({
										title: res.msg,
										icon: 'none'
									})
								}
							});
						} else {
							this.$Request.get("/app/userCertification/queryInsert").then(ret => {
								if (ret.code == 0) {
									if (ret.data) {
										if (ret.data.status == 0) { //待审核
											uni.showToast({
												title: this.$t('rx.shez'), //'实名认证审核中，请等待通过',
												icon: 'none'
											})
											return
										}
										if (ret.data.status == 2) { //已拒绝
											this.shows = true
											return
										}
									} else {
										this.show = true
									}
								}
							});
						}
					}
				});

			},
			//获取用户信息
			getByUserInfo() {
				this.$Request.getT("/app/user/selectUserDetailsByUserId?userId=" + this.byUserId + '&byUserId=' + this
					.userId).then(res => {
					if (res.code == 0) {
						this.isFj = res.data.status
						if (res.data.activityCount) { //累计参加搭子次数
							this.activityCount = res.data.activityCount
						}

						//存储用户信息
						this.userInfo = res.data
						//设置用户相册
						if (res.data.photo) {
							this.listphoto = res.data.photo.split(',')
						}
						if (res.data.userBackgroundImage) {
							this.swiperImage = res.data.userBackgroundImage
						} else {
							this.getBgImg()
						}

					}
				});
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
					result = parseInt(diffHour) + this.$t('dt.hourfb'); //"小时前发布";
				} else if (diffMinute > 1) { //分钟
					result = parseInt(diffMinute) + this.$t('dt.minutesfb'); //"分钟前发布";
				} else {
					result = this.$t('dt.now'); //"刚刚发布";
				}
				return result;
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
		},


	}
</script>

<style lang="scss">
	.empty {
		width: 100%;
		text-align: center;
		margin-top: 10rpx;
		background-color: transparent;

		.empty-txt {
			width: 100%;
			text-align: center;
		}
	}

	.manActive {
		color: #518DF7 !important;
		background-color: #E0EDFD !important;
	}

	.wmanActive {
		background-color: #FFEBF3 !important;
		color: #FA6D8C !important;
	}

	.myBgImgs {
		width: 100%;
		position: fixed;
		top: 0;
		left: 0;
		right: 0;
		z-index: 0;

		image {
			width: 100%;
		}
	}

	.userInfo {
		width: 100%;
		position: relative;
		top: 450rpx;
		left: 0;
		right: 0;
		min-height: 100vh;
		background: #EAF0F8;
		border-radius: 40rpx 40rpx 0rpx 0rpx;

		.userInfos {
			width: 100%;
			min-height: 100vh;
			background: #FFFFFF;
			border-radius: 40rpx 40rpx 0rpx 0rpx;
		}
	}

	.userbg {
		background-color: #ffffff;
		border-radius: 40rpx 40rpx 0rpx 0rpx;
		padding: 20rpx 30rpx 20rpx 240rpx;
		// margin-top: -60rpx;
		position: relative;

	}

	.userInfos-top {
		position: absolute;
		left: 40rpx;
		top: -80rpx;

		.wang_ing {
			width: 120rpx;
			height: 46rpx;
			margin-right: 10rpx;
		}

		.userInfos-top-r {
			width: 178rpx;
			height: 178rpx;
			background: #FFFFFF;
			display: flex;
			align-items: center;
			justify-content: center;
			border-radius: 50%;
			position: relative;


			image {
				width: 158rpx;
				height: 158rpx;
				border-radius: 50%;

			}


		}


	}

	.yuyin {
		background: #F6F4FC;
		border-radius: 20rpx;
		font-family: Source Han Sans CN;
		font-weight: bold;
		font-size: 26rpx;
		color: #9176FF;
		display: flex;
		align-items: center;
		padding: 4rpx 10rpx;
		margin-left: 10rpx;

		.isbf {
			width: 40rpx;
			height: 40rpx;

		}

		.isyinpin {
			width: 139rpx;
			height: 20rpx;
			padding: 0 6rpx;
		}
	}

	.userInfos-top-lox {
		padding: 0 30rpx;
		// margin-top: -70rpx;
		background: #FFFFFF;

	}

	.userInfos-top-l {
		padding-bottom: 20rpx;

		.userInfos-top-l-t {
			color: #000000;
			font-size: 38rpx;
			font-weight: bold;

		}

		.userInfos-top-l-b-x {
			padding: 0rpx 15rpx;
			border-radius: 55rpx;

			height: 38rpx;
			font-family: Microsoft YaHei;
			font-weight: 400;
			font-size: 22rpx;
			color: #FFFFFF;

			image {
				width: 22rpx;
				height: 22rpx;
				margin-right: 4rpx;
			}
		}

		.userInfos-top-l-b-xs {
			padding: 4rpx 10rpx;
			border-radius: 55rpx;
			font-size: 26rpx;
		}

		.yaoma {
			font-family: Source Han Sans CN;
			font-weight: 400;
			font-size: 26rpx;
			color: #191919;

			display: flex;
			align-items: center;

			image {
				width: 22rpx;
				height: 22rpx;
				margin-left: 10rpx;
			}
		}

		.lael {
			background: linear-gradient(90deg, #FEDFEA 0%, #FE6D70 100%);
			border-radius: 35rpx;
			font-family: PingFang SC;
			font-weight: 500;
			font-size: 22rpx;
			color: #FFFFFF;
			display: flex;
			align-items: center;
			justify-content: center;
			margin-left: 10rpx;
			padding: 4rpx 10rpx;
		}

		.hlabe {
			padding: 4rpx 10rpx;
			background: #F2F2F2;
			border-radius: 19rpx;
			font-family: PingFang SC;
			font-weight: 500;
			font-size: 22rpx;
			color: #999999;
			margin-left: 10rpx;
		}

		.userInfos-content {
			width: 100%;
			margin: 10rpx 0;
			font-family: PingFang SC;
			font-weight: 500;
			font-size: 25rpx;
			color: #666666;
			background: rgba(254, 223, 234, 0.4);
			border-radius: 12rpx;
			padding: 15rpx 20rpx;
		}
	}


	.userInfos-btns {
		background: #FFFFFF;
		margin-top: 30rpx;
		display: flex;
		align-items: center;
		justify-content: space-between;

		.userInfos-btns-gz {
			width: 439rpx;
			height: 90rpx;
			background: #1EB05F;
			border-radius: 45rpx;
			font-family: Microsoft YaHei;
			font-weight: 400;
			font-size: 28rpx;
			color: #FFFFFF;
			display: flex;
			align-items: center;
			justify-content: center;

			image {
				width: 39rpx;
				height: 35rpx;
				margin-right: 10rpx;
			}
		}

		.userInfos-btns-ygz {
			width: 439rpx;
			height: 90rpx;
			background: #000000;
			border-radius: 45rpx;
			font-family: Microsoft YaHei;
			font-weight: 400;
			font-size: 28rpx;
			color: #FFFFFF;
			display: flex;
			align-items: center;
			justify-content: center;

			image {
				width: 39rpx;
				height: 35rpx;
				margin-right: 10rpx;
			}
		}

		.userInfos-btns-i {
			width: 241rpx;
			height: 90rpx;
			background: #000000;
			border-radius: 45rpx;
			font-family: Microsoft YaHei;
			font-weight: 400;
			font-size: 28rpx;
			color: #FFFFFF;
			display: flex;
			align-items: center;
			justify-content: center;

			image {
				width: 37rpx;
				height: 37rpx;
				border-radius: 14rpx;
				margin-right: 10rpx;
			}
		}
	}

	.userInfos-list {
		width: 100%;
		background: #FFFFFF;
		// padding: 0 30rpx;
	}

	::v-deep .head_box {
		margin: 0 0rpx !important;
		padding: 0 !important;

	}

	.userInfos-tabs {
		// margin: 0rpx 0 20rpx 0;
		// padding-bottom: 40rpx;
		// background: linear-gradient(to bottom, #FFFFFF 60%, #EAF0F8);
		background: #FFFFFF;
		display: flex;
		align-items: center;
		padding: 20rpx 30rpx;

		.sxtab {
			font-family: Source Han Sans CN;
			font-weight: 500;
			font-size: 28rpx;
			color: #999999;
			position: relative;
			margin-right: 100rpx;
		}

		.Tabname {
			position: relative;
			z-index: 99;
		}

		.sxActTab {
			font-family: Source Han Sans CN;
			font-weight: 800;
			font-size: 32rpx;
			color: #000000;

		}

		.line {
			position: absolute;
			top: 5rpx;
			right: 0;
			left: 0;
			z-index: 3;
			text-align: center;

			image {
				width: 75rpx;
				height: 35rpx;

			}
		}

		.userInfos-hei {
			width: 20%;
			height: 80rpx;
			margin-right: 30rpx;
			display: flex;
			align-items: center;
			justify-content: flex-end;



		}
	}


	.item_state {
		width: 100rpx;
		height: 40rpx;
		background: #1EB05F;
		color: #FFFFFF;
		font-size: 24rpx;
		font-family: PingFang SC;
		font-weight: 500;
		text-align: center;
		line-height: 40rpx;
		position: absolute;
		left: 0rpx;
		top: 0rpx;
		z-index: 9;
	}

	.userInfos-list-phone {
		width: 230rpx;
		height: 230rpx;
		border-radius: 14rpx;

		image {
			width: 210rpx;
			height: 210rpx;
			border-radius: 14rpx;

		}
	}

	.listitem {
		// margin: 20rpx 30rpx 10rpx;
		margin-bottom: 20rpx;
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

	.popupbtn {
		background: #FFFFFF;
		color: #333333;
		border-radius: 20upx;
		padding: 25upx 30upx;
		margin-bottom: 20rpx;
		display: flex;
		align-items: center;

		image {
			margin-right: 10rpx;
		}
	}

	.scroll-Y {
		height: 500rpx;
	}

	.scroll-view-item {
		height: 500rpx;
	}

	.jinyongbix {
		width: 448rpx;
		height: 397rpx;
		margin: 200rpx auto 0;

		image {
			width: 100%;
			height: 100%;
		}
	}


	.jybtns {
		margin-left: 20rpx;
		padding: 0 40rpx;
		height: 70rpx;
		background: linear-gradient(111deg, #FE6D70 0%, #FC8C80 100%);
		border-radius: 35rpx;
		font-family: PingFang SC;
		font-weight: bold;
		font-size: 24rpx;
		color: #FFFFFF;
		display: flex;
		align-items: center;
		justify-content: center;
	}

	.jybtn {
		width: 100rpx;
		height: 70rpx;
		background: linear-gradient(111deg, #FE6D70 0%, #FC8C80 100%);
		border-radius: 35rpx;
		font-family: PingFang SC;
		font-weight: bold;
		font-size: 24rpx;
		color: #FFFFFF;
		display: flex;
		align-items: center;
		justify-content: center;

		image {
			width: 39rpx;
			height: 34rpx;
			margin-right: 10rpx;
		}
	}

	// 弹框样式
	.popupshow {
		width: 100%;
		background: #FFFFFF;
		position: relative;
		width: 596rpx;
		border-radius: 24rpx;
	}

	.popupshow::before {
		border-radius: 24rpx;
		content: '';
		position: absolute;
		top: 0;
		left: 0;
		right: 0;
		bottom: 0;
		background: linear-gradient(90deg, #D7E2FF 42%, #F3DAF7 96%);
		z-index: 1;
		/* 确保在垂直渐变之上 */
	}

	.popupshow::after {
		border-radius: 24rpx;
		content: "";
		position: absolute;
		top: 0;
		left: 0;
		right: 0;
		bottom: 0;
		background: linear-gradient(to bottom, transparent, #FFFFFF);
		/* 垂直渐变，结束颜色为透明 */
		z-index: 2;
		/* 确保在水平渐变之上 */
	}

	.popupbox {
		position: relative;
		z-index: 99;
		padding: 30rpx 30rpx 60rpx;

		.title {
			font-family: PingFang SC;
			font-weight: 800;
			font-size: 38rpx;
			color: #1E1E1E;
			text-align: center;
		}

		.close {
			position: absolute;
			top: 30rpx;
			right: 30rpx;
			z-index: 99;

			image {
				width: 44rpx;
				height: 44rpx;
			}
		}

		.tit {
			font-family: PingFang SC;
			font-weight: 500;
			font-size: 32rpx;
			color: #999999;
			width: 400rpx;
			text-align: center;
			margin: 40rpx auto;
		}

		.btn {
			width: 494rpx;
			height: 92rpx;
			background: linear-gradient(111deg, #FE6D70 0%, #FC8C80 100%);
			border-radius: 46rpx;
			font-family: PingFang SC;
			font-weight: bold;
			font-size: 28rpx;
			color: #FFFFFF;
			display: flex;
			align-items: center;
			justify-content: center;
			margin: 0 auto;
		}
	}
</style>