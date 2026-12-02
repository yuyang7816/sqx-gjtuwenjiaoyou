<template>
	<view style="padding-bottom: 240rpx;">
		<!-- 自定义底部导航栏 -->
		<u-navbar :title="$t('pal.title')" :placeholder="false" leftIconColor="#ffffff" :titleStyle="titleStyle" :fixed="true"
			:bgColor="bgColor" @leftClick="leftClick">
		</u-navbar>
		<view class="banner">
			<swiper class="swiper-container" :autoplay="true" :interval="4000" :circular="true" :indicator-dots="false"
				indicator-active-color="#f2ad44" indicator-color="#cccccc" style="height: 684rpx;">
				<block v-for="(item, index3) in order.userImages" :key="index3">
					<swiper-item class="swiper-wrapper" @click="saveImg(order.userImages,index3)" v-if="item">
						<image lazy-load="true" fade-show="true" :src="item" style="width: 100%; height:684rpx;"
							mode="aspectFill">
						</image>
					</swiper-item>
				</block>
			</swiper>
		</view>
	
		<view class="userbox">
			<view class="flex  align-center " @click="gozhuye(order)">
				<view class="username">{{order.userName}}</view>
				<image src="../../../static/images/jiaoyou/renzheng.png" v-if="order.isAuthentication==1"
					style="width: 40rpx;height: 40rpx;margin-left: 20rpx;"></image>
			</view>
			<view class="flex align-center margin-top-sm">
				<view class="sexwoman" v-if="order.sex==2&&order.age">
					<image src="../../../static/images/jiaoyou/whitewoman.png"></image>
					{{order.age}}
				</view>
				<view class="sexman" v-if="order.sex==1&&order.age">
					<image src="../../../static/images/jiaoyou/whiteman.png"></image>
					{{order.age}}
				</view>
				<view class="hlabe" v-if="order.weight">{{order.weight}}kg</view>
				<view class="hlabe" v-if="order.height">{{order.height}}cm</view>
			</view>
			<view class="userip" v-if="order.addressCity">IP:{{order.addressCity}}</view>
			<view class="userips">
				<text v-if="order.isVoiceChat==1">{{$t('pal.yuyinth')}}({{order.voiceChatPrice}}{{$t('index.bi')}}/{{$t('index.fz')}})</text>
				<text v-if="order.isVideoChat==1">{{$t('pal.shipinth')}}/({{order.videoChatPrice}}{{$t('index.bi')}}/{{$t('index.fz')}})</text>
			</view>
		</view>
		<view style="width: 100%;height: 1rpx;background: #E6E6E6;margin: 30rpx 0;"></view>
		<view class="box">
			<view class="tutrelw">{{$t('pal.about')}}</view>
			<view class="jstit">{{order.introduceYourself}}</view>
		</view>
		<view style="width: 100%;height: 1rpx;background: #E6E6E6;margin: 30rpx 0;"></view>
		<view class="box" v-if="dongta.length!=0">
			<view class="flex align-center justify-between">
				<view class="tutrelw">{{$t('dt.mydt')}}</view>
				<view class="text-sm" style="color: #999999;" @click="gozhuye">{{$t('index.all')}}</view>
			</view>

			<view class="margin-top-sm flex align-center ">
				<view v-for="(item,index) in dongta" :key="index" class="margin-right">
					<view class="flex">
						<image :src="item.img[0]?item.img[0]:'../../../static/logo.png'" @click="saveImg(item.img,0)"
							style="width: 160rpx;height: 160rpx;border-radius: 24rpx;">
						</image>

					</view>
				</view>

			</view>

		</view>
		<view class="padding">
			<view class="tutrelw">{{$t('pal.jbzl')}}</view>
			<view class="flex align-center margin-top-xs flex-wrap">
				<view class="label" v-if="order.height">
					<image src="../static/jiaoyou/shengao.png" style="width: 38rpx;height:38rpx;"></image>
					<text style="margin-left: 6rpx;">{{order.height}}cm</text>
				</view>

				<view class="label" v-if="order.starSign">
					<image src="../static/jiaoyou/xingzuo.png" style="width: 38rpx;height:38rpx;"></image>
					<text style="margin-left: 6rpx;">{{order.starSign}}</text>
				</view>
				<view class="label" v-if="order.weight">
					<image src="../static/jiaoyou/tizhong.png" style="width: 38rpx;height:38rpx;"></image>
					<text style="margin-left: 6rpx;">{{order.weight}}kg</text>
				</view>
				<view class="label" v-if="order.qualification">
					<image src="../static/jiaoyou/xueli.png" style="width: 38rpx;height:38rpx;"></image>
					<text style="margin-left: 6rpx;">{{order.qualification}}</text>
				</view>
				<view class="label" v-if="order.occupation">
					<image src="../static/jiaoyou/zhichang.png" style="width: 38rpx;height:38rpx;"></image>
					<text style="margin-left: 6rpx;">{{$t('pal.zhiye')}}：{{order.occupation}}</text>
				</view>
				<view class="label">
					<image src="../static/jiaoyou/yuexin.png" style="width: 38rpx;height:38rpx;"></image>
					<text style="margin-left: 6rpx;" v-if="order.monthlyIncome">{{$t('pal.yuexin')}}{{order.monthlyIncome}}.{{$t('pal.now')}}</text>
					<text v-if="order.isHouse==1">{{$t('pal.you')}}</text>
					<text v-if="order.isHouse==2">{{$t('pal.wu')}}</text>
					{{$t('pal.home')}}
					<text v-if="order.isCar==1">{{$t('pal.you')}}</text>
					<text v-if="order.isCar==2">{{$t('pal.wu')}}</text>
					{{$t('pal.car')}}
				</view>
				<view class="label" v-if="order.homeTownProvince">
					<image src="../static/jiaoyou/jiaixang.png" style="width: 38rpx;height:38rpx;"></image>
					<text style="margin-left: 6rpx;">{{$t('pal.jx')}}：{{order.homeTownProvince}}
						<text v-if="order.homeTownCity!='市辖区'">{{order.homeTownCity}}</text>
						{{order.homeTownDistricts}}
					</text>
				</view>
				<view class="label" v-if="order.addressCity">
					<image src="../static/jiaoyou/dizhi.png" style="width: 30rpx;height:30rpx;"></image>
					<text style="margin-left: 6rpx;">{{$t('pal.xjd')}}：
						<text v-if="order.addressCity!='市辖区'">{{order.addressCity}}</text>
						<text v-else> {{order.addressProvince}}</text>
						{{order.addressDistricts}}
					</text>
				</view>
			</view>
		</view>

		<view class="padding-lr" v-if="order.hobbiesInterests">
			<view class="tutrelw">{{$t('pal.xqah')}}</view>
			<view class="margin-top-xs">
				{{order.hobbiesInterests}}
			</view>
		</view>

		<view class="taber" v-if="order.userId!=userId">
			<view class="sxbtn" @click="submit(1)">
				<image src="../static/jiaoyou/sixin.png"></image>
			</view>
			<!-- #ifndef MP-WEIXIN -->
			<view @click="submit(6)">
				<image src="../static/jiaoyou/yuyin.png" style="width: 80rpx;height: 80rpx;"></image>
			</view>
			<view @click="submit(5)">
				<image src="../static/jiaoyou/shipin.png" style="width: 80rpx;height: 80rpx;"></image>
			</view>
			<!-- #endif -->
			<view @click="clickguanzhu">
				<image src="../static/jiaoyou/boxh.png" style="width: 80rpx;height: 80rpx;"
					v-if="order.userFollowCount==0"></image>
				<image src="../static/jiaoyou/xihuan.png" style="width: 80rpx;height: 80rpx;" v-else></image>
			</view>
			<view @click="openGift ">
				<image src="../static/jiaoyou/liwu.png" style="width: 80rpx;height: 80rpx;"></image>
			</view>
		</view>


		<u-popup :show="show" @close="show = false" mode="center" round="24" bgColor="transparent">
			<view class="popupshow">
				<view class="popupbox">
					<view class="title">{{$t('rz.title')}}</view>
					<!-- 关闭按钮 -->
					<view class="close" @click="show = false">
						<image src="../../../static/images/jiaoyou/close.png"></image>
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
						<image src="../../../static/images/jiaoyou/close.png"></image>
					</view>
					<view class="tit">{{$t('rz.plabjj')}}</view>
					<view class="btn" @click="goRenzheng">{{$t('rz.cxsm')}}</view>
				</view>
			</view>
		</u-popup>

		<u-popup :show="showSp" @close="showSp = false" mode="center" round="24" bgColor="transparent">
			<view class="popupshow">
				<view class="popupbox">
					<view class="title">{{$t('pal.thts')}}</view>
					<!-- 关闭按钮 -->
					<view class="close" @click="showSp = false">
						<image src="../../../static/images/jiaoyou/close.png"></image>
					</view>
					<view class="tit"> {{$t('pal.yebz')}}{{ChatPrice}}{{$t('index.bi')}}/({{$t('index.fz')}})</view>
					<view class="redjb">{{$t('pal.dqsy')}}{{money}}{{$t('index.bi')}}</view>
					<view class="btn" @click="goNav('/my/wallet/chongzhi',1)">{{$t('pal.qcz')}}</view>
				</view>
			</view>
		</u-popup>

		<u-popup :show="showUserxy" @close="showUserxy = false" mode="center" round="24" bgColor="transparent">
			<view class="popupshow">
				<view class="popupbox">
					<view class="title">{{$t('pal.yhth')}}</view>
					<!-- 关闭按钮 -->
					<view class="close" @click="showUserxy = false">
						<image src="../../../static/images/jiaoyou/close.png"></image>
					</view>
					<!-- <view class="tits" v-html="contentValue"></view> -->
					 <view class="tits" >{{$t('pal.tit')}}</view> 
					<view class="xiytit">{{$t('pal.rnty')}}<text @click="goNav('/my/setting/thxy')">《{{$t('pal.thxy')}}》</text>，
						{{$t('pal.tysy')}}。</view>
					<view class="btn" @click="checkboxChange(1)">{{$t('pal.ydty')}}</view>
					<view class="notu" @click="checkboxChange(2)">{{$t('pal.bty')}}</view>
				</view>
			</view>
		</u-popup>
		<u-popup :show="showAction" @close="showAction = false" mode="bottom" round="24" bgColor="transparent">
			<view class="popupbot">
				<view class="tut" @click="goVoice(1)" v-if="order.isVideoChat==1">{{$t('pal.shipinth')}}({{order.videoChatPrice}}{{$t('index.bi')}}/{{$t('index.fz')}})
				</view>
				<view class="tut" @click="goVoice(2)" v-if="order.isVoiceChat==1">{{$t('pal.yuyinth')}}({{order.voiceChatPrice}}{{$t('index.bi')}}/{{$t('index.fz')}})
				</view>

				<view class="tutqx" @click="showAction = false">{{$t('index.qx')}}</view>
			</view>
		</u-popup>

		<!-- 礼物弹框 -->
		<giftPopup :giftShow="giftShow" v-if="giftShow" :giftList="giftList" :money="money" @close="close"
			:categoryHeight="categoryHeight" :TabCurr="TabCurr" @click="bindGift" :giftTit="giftTit"></giftPopup>

		<u-popup :show="isShowTipsImg" zIndex="99999999" mode="top">
			<view class="tips">
				{{$t('qx.sxt')}}
			</view>
		</u-popup>


		<u-popup :show="isShowTipsImgs" zIndex="99999999" mode="top">
			<view class="tips">
				{{$t('qx.mkf')}}
			</view>
		</u-popup>
	</view>
</template>

<script>
	import giftPopup from '@/components/giftPopup/giftPopup.vue'
	export default {
		components: {
			giftPopup,
		},
		data() {
			return {
				bgColor: 'transparent',
				swiperList: [],
				checked: false,
				show: false,
				shows: false,
				order: {},

				userIssueId: '',
				userId: '',


				isSq: true,
				userApply: {}, //申请状态
				titleStyle: {
					color: '#ffffff'
				},
				invitationCode: '',


				dongta: [],
				showSp: false,
				showUserxy: false, //通话协议弹框
				isCheck: false, //是否同意通话协议
				contentValue: '', //通话协议
				ChatPrice: 0, //通话弹框余额不足  当前所需金币

				showAction: false,
				giftShow: false,
				daShang: false,
				giftTit: '',//快来给TA送小礼物吧~
				money: 0,
				giftList: [],
				TabCurr: 0,
				isShowTipsImg: false,
				isShowTipsImgs: false,
				Videotype: ''

			}
		},
		onShareAppMessage(res) {
			return {
				path: '/pages/jiaoyou/detail?invitation=' + this.invitationCode + '&userIssueId=' + this
					.userIssueId, //这是为了传参   onload(data){let id=data.id;} 
				title: this.order.userName,
				imageUrl: this.order.SharImg
			}
		},
		/*
		 * uniapp微信小程序分享页面到微信朋友圈
		 */
		onShareTimeline(res) {
			return {
				path: '/pages/jiaoyou/detail?invitation=' + this.invitationCode + '&userIssueId=' + this
					.userIssueId, //这是为了传参   onload(data){let id=data.id;} 
				title: this.order.userName,
				imageUrl: this.order.SharImg
			}
		},
		onLoad(e) {
			uni.setNavigationBarTitle({
				title:this.$t('pal.title')
			})
			this.giftTit = this.$t('bi.lwtit')
			// #ifdef MP-WEIXIN
			if (e.scene) {
				const scene = decodeURIComponent(e.scene);
				this.$queue.setData('inviterCode', scene.split(',')[0]);

				this.userIssueId = scene.split(',')[1]
			}
			// #endif

			// 获取邀请码保存到本地
			if (e.invitation) {
				this.$queue.setData('inviterCode', e.invitation);
			}
			this.userId = uni.getStorageSync('userId')
			if (e.userIssueId) {
				this.userIssueId = e.userIssueId
				this.getDetail()
				this.getgift()
			}
			// 通话协议	1051
			this.$Request.getT('/app/common/type/1051').then(res => {
				if (res.code == 0) {
					if (res.data && res.data.value) {
						this.contentValue = res.data.value
					}
				}
			});
		},
		onShow() {
			this.invitationCode = uni.getStorageSync('invitationCode')
			this.getMoney()
		},
		methods: {
			openGift() {
				if (!uni.getStorageSync('token')) {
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
					return
				}
				this.giftShow = true
			},
			//点击关注
			clickguanzhu() {
				if (!uni.getStorageSync('token')) {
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
					return
				}
				this.$Request.get("/app/userFollow/insert", {
					followUserId: this.order.userId
				}).then(res => {
					if (res.code == 0) {
						uni.showToast({
							title: res.msg,
							icon: 'none'
						})
						this.getDetail()
					}
				});
			},
			// 点击私信  视频 效验是否实名认证  type 1 私信  6语音 5 视频
			submit(type) {
				if (!uni.getStorageSync('token')) {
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
					return
				}
				this.$Request.get("/app/user/selectUserById").then(ret => {
					if (ret.code == 0) {
						if (ret.data.isAuthentication == 1) { //1 已实名
							if (type == 1) {
								this.goChat()
							} else {
								this.openVidro(type)
							}
						} else {
							this.$Request.get("/app/userCertification/queryInsert").then(red => {
								if (red.code == 0) {
									if (red.data) {
										if (red.data.status == 0) { //待审核
											uni.showToast({
												title: this.$t('rx.shez'),//'实名认证审核中，请等待通过',
												icon: 'none'
											})
											return
										}
										if (red.data.status == 2) { //已拒绝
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
			// 私信 联系他
			goChat() {
				this.$Request.postJson("/app/chat/insertChatConversation", {
					focusedUserId: this.order.userId,
					userId: this.userId
				}).then(res => {
					if (res.code == 0) {
						this.chatConversationId = res.data.chatConversationId
						let userName
						if (this.order && this.order.userName) {
							userName = this.order.userName
						} else {
							userName =this.$t('zy.chat')// '聊天'
						}
						uni.navigateTo({
							url: '/pages/msg/chat?chatConversationId=' + res.data
								.chatConversationId + '&byUserId=' + this.order.userId + '&byNickName=' +
								this.order
								.userName
						})
					} else {
						uni.showToast({
							title: res.msg,
							icon: 'none'
						})
					}
				});
			},
			checkboxChange(type) { //协议点击事件 type 1同意  2拒绝
				if (type == 1) {
					this.isCheck = true
				}
				this.showUserxy = false
				if (type == 1 && this.isCheck) {
					this.goVoice(this.Videotype)
				}
				// if (type == 1) {
				// 	this.showAction = true
				// }
			},
			goNav(url, type) {
				if (type == 1) {
					this.showSp = false
				}
				uni.navigateTo({
					url
				})
			},
			// 打开视频 语音弹框选择
			openVidro(type) {
				// uni.setStorageSync('isDial', false)
				if (!this.isCheck) {
					this.showUserxy = true
					this.Videotype = type
					return
				}
				this.goVoice(type)
				// this.showAction = true
			},
			// 点击拨打电话  //index 1 视频 2语音
			goVoice(index) {
				// #ifdef APP
				if (index == 5) {
					// 在弹出选择弹框之前先判断一下是否获取了摄像头权限
					const sysInfo = uni.getSystemInfoSync()
					if (sysInfo.osName == 'ios') { //ios

					} else { //安卓
						var Manifest = plus.android.importClass("android.Manifest");
						var MainActivity = plus.android.runtimeMainActivity();
						let flag = MainActivity.checkSelfPermission(Manifest.permission.CAMERA)
						console.log(flag); // 查看是否拥有摄像头权限 -1/0
						if (flag == -1) { //没有授权
							this.isShowTipsImg = true
							plus.android.requestPermissions(['android.permission.CAMERA'], (success) => {
								this.isShowTipsImg = false
							}, (err) => {
								this.isShowTipsImg = false
							})
							return
						} else {
							this.isShowTipsImg = false
						}

					}
				} else {
					// 在弹出选择弹框之前先判断一下是否获取了麦克风权限
					const sysInfo = uni.getSystemInfoSync()
					if (sysInfo.osName == 'ios') { //ios

					} else { //安卓
						var Manifest = plus.android.importClass("android.Manifest");
						var MainActivity = plus.android.runtimeMainActivity();
						let flag = MainActivity.checkSelfPermission(Manifest.permission.RECORD_AUDIO)
						console.log(flag); // 查看是否拥有麦克风权限 -1/0
						if (flag == -1) { //没有授权
							this.isShowTipsImgs = true
							plus.android.requestPermissions(['android.permission.RECORD_AUDIO'], (success) => {
								this.isShowTipsImgs = false
							}, (err) => {
								this.isShowTipsImgs = false
							})
							return
						} else {
							this.isShowTipsImgs = false
						}

					}
				}
				// #endif
				// focusedUserId 对方的userId  messageType 5视频通话 6语音通话
				let ChatPrice = index == 5 ? this.order.videoChatPrice : this.order.voiceChatPrice

				// let messageType = index == 1 ? 5 : 6
				if (ChatPrice > this.money) {
					this.ChatPrice = index == 5 ? this.order.videoChatPrice : this.order.voiceChatPrice
					// this.showAction = false
					this.showSp = true
					return
				}
				let byUserId = this.order.userId
				let data = {
					focusedUserId: byUserId,
					messageType: index,
					userId: this.$queue.getData('userId'),
					voiceChatPrice: this.order.videoChatPrice,
					videoChatPrice: this.order.voiceChatPrice
				}
				this.$Request.postJson('/app/chat/insertChatConversationByChatVideo', data).then(red => {
					if (red.code == 0) {
						this.showAction = false
						// #ifdef APP
						uni.setStorageSync('isDial', true) //跳转通话页面  做标识  true 已跳转 false 未跳转
						uni.setStorageSync('videoStatus', 1)
						uni.navigateTo({
							url: '/package/pages/game/Voice?byUserId=' + byUserId + '&ChatPrice=' +
								ChatPrice + '&chatContentId=' + red.data.chatContentId + '&messageType=' +
								index + '&isUser=1' + '&chatConversationId=' + red.data
								.chatConversationId
							
						})
						// #endif
						
						// #ifdef H5
						//isRol: 1:发起人 2:被邀请人
						uni.navigateTo({
							url: '/package/pages/game/Voice?byUserId=' + this.order.userId +
								'&ChatPrice=' +
								ChatPrice + '&chatContentId=' + red.data.chatContentId +
								'&isRol=1&messageType=' + index + '&chatConversationId=' + red.data
								.chatConversationId,
							success() {
								uni.setStorageSync('isDial', true)
								uni.setStorageSync('videoStatus', 1)

							}
						})
						// #endif

					} else {
						if(red.code == 501){
							this.closeRoom(red.data)
						}else{
							uni.showToast({
								title: red.msg,
								icon: 'none'
							})
						}
					}
				})
			},
			closeRoom(chatContentId) {
				let data = {
					videoStatus: 5,
					chatContentId: chatContentId
				}
				data.voiceLength = 0 //秒数
				data.minute = 0 //分钟数
			
				// 通话状态 1申请中 2通话中 3已取消 4已拒绝  5已结束
				this.$Request.postT("/app/chat/updateChatContent", data)
					.then(res => {
						if (res.code == 0) {
							uni.setStorageSync('isDial', false)
						}
					});
			},
			
			// 关闭礼物弹框
			close() {
				this.giftShow = false
			},
			// 点击礼物弹框事件
			bindGift(option) {
				let token = uni.getStorageSync('token')
				if (token) {
					if (option.index == 1) {
						uni.navigateTo({
							url: '/my/wallet/chongzhi'
						})
						this.giftShow = false
					} else if (option.index == 2) {
						// 选中礼物
						this.TabCurr = option.item.giftId
					} else if (option.index == 3) {
						//赠送礼物
						let giftId = option.item.giftId
						this.giveGift(giftId)
					}

				} else {
					uni.navigateTo({
						url: '/pages/login/login'
					})
				}

			},
			// 我的余额
			getMoney() {
				this.$Request.get("/app/coin/userBlanace").then(res => {
					if (res.code == 0 && res.data) {
						this.money = res.data.coinBalance
					}
				});
			},
			// 赠送礼物
			giveGift(giftId) {
				let data = {
					giftId: giftId,
					userId: this.order.userId,
				}
				this.$Request.postJson('/app/gift/sendGift', data).then(res => {
					if (res.code == 0) {
						// this.$queue.showToast('打赏成功！');
						uni.showToast({
							title:this.$t('dt.dsok'),
							icon:'none'
						})

						setTimeout(d => {
							this.getMoney()
							uni.hideLoading();
							// this.show = false
						}, 1000);
					} else {
						uni.hideLoading();
						this.$queue.showToast(res.msg)
					}
				});

			},
			// 获取礼物列表
			getgift() {
				this.$Request.getT("/app/gift/selectGiftList", {
					status: 1
				}).then(res => {
					if (res.code == 0) {
						if (res.data.length > 0) {
							var datanew = this.chunk(res.data, 8)
							this.giftList = datanew;
							console.log('giftList的数据', datanew)
							if (res.data.length > 4) {
								this.categoryHeight = "480rpx"
							} else {
								this.categoryHeight = "240rpx"
							}
						} else {
							var datanew = this.chunk(this.giftList, 8)
							this.giftList = datanew;
						}

						// this.giftList = res.data
					}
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
			// 获取动态
			getdongtai() {
				this.$Request.getT("/app/gambit/selectTalkPage?byUserId=" + this.userId + '&page=0&size=4&userId=' + this
					.order.userId).then(res => {
					if (res.status == 0) {
						let list = res.data.list
						list.map(d => {
							if (d.img) {
								d.img = d.img.split(',')
							}
						})
						this.dongta = list
						console.log(this.dongta)
					}
					uni.hideLoading();
				});
			},
			// 跳转实名认证
			goRenzheng() {
				this.show = false
				this.shows = false
				uni.navigateTo({
					url: '/my/renzheng/index'
				})
			},

			// 跳转主页
			gozhuye() {
				uni.navigateTo({
					url: '/my/gird/zhuye?userId=' + this.order.userId
				})
			},
			// 获取详情
			getDetail() {
				let data = {
					userIssueId: this.userIssueId,
					userId: uni.getStorageSync('userId')
				}
				this.$Request.getT("/app/userIssue/selectUserIssueDetails", data).then(res => {
					if (res.code == 0) {
						this.order = res.data
						if (res.data && res.data.userApply) {
							this.userApply = res.data.userApply
						}
						if (res.data.userImages) {
							this.order.userImages = res.data.userImages.split(',')
							this.order.SharImg = this.order.userImages[0]
						}
						if (res.data.avatars) {
							this.order.avatars = res.data.avatars.split(',')
						}
						this.getdongtai() //获取动态
					}

				});
			},
			// 查看图片
			saveImg(photoImg, index) {
				console.log(photoImg)
				uni.previewImage({
					current: index,
					urls: photoImg
				});
			},
			leftClick(e) {
				// console.error(e)
				uni.navigateBack()
			},
		}
	}
</script>

<style lang="scss">
	page {
		background: #FFFFFF;
	}

	.tips {
		width: 100%;
		padding: 30rpx;
		font-size: 26rpx;
		color: #333333;
		position: fixed;
		top: 60rpx;
		left: 0;
		z-index: 99999 !important;
		background-color: #ffffff;
	}

	.isNoBtn {
		background: #999999 !important;
	}

	.banner {
		// position: absolute;
		// top: 0;
		// left: 0;
		// right: 0;
		// z-index: 5;
	}


	.zybtn {
		background: rgba(11, 11, 11, 0.76);
		border-radius: 22rpx;
		font-family: PingFang SC;
		font-weight: 400;
		font-size: 24rpx;
		color: #FFFFFF;
		display: inline-flex;
		padding: 6rpx 20rpx;

	}

	.userbox {
		width: 100%;
		background: #FFFFFF;
		padding: 30rpx 30rpx 0;

		.username {
			font-family: Source Han Sans CN;
			font-weight: bold;
			font-size: 40rpx;
			color: #292929;
		}

		.userip {
			font-family: PingFang SC;
			font-weight: 500;
			font-size: 26rpx;
			color: #999999;
			margin-top: 20rpx;
		}

		.userips {
			font-family: Source Han Sans CN;
			font-weight: 500;
			font-size: 28rpx;
			color: #FE6D70;
			margin-top: 20rpx;
		}

		.sexwoman {
			background: #FA6D8C;
			border-radius: 10rpx;
			font-family: PingFang SC;
			font-weight: 500;
			font-size: 24rpx;
			color: #FFFFFF;
			padding: 4rpx 10rpx;

			image {
				width: 22rpx;
				height: 22rpx;
				margin-right: 6rpx;
			}
		}

		.sexman {
			color: #FFFFFF;
			border-radius: 10rpx;
			font-family: PingFang SC;
			font-weight: 500;
			font-size: 24rpx;
			background: #518DF7;
			padding: 4rpx 10rpx;

			image {
				width: 22rpx;
				height: 22rpx;
				margin-right: 6rpx;
			}
		}

		.labe {
			padding: 4rpx 10rpx;
			background: #DAE5FF;
			border-radius: 19rpx;
			font-family: PingFang SC;
			font-weight: 500;
			font-size: 22rpx;
			color: #467EFF;
			margin-left: 10rpx;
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
	}

	.tutrelw {
		font-family: PingFang SC;
		font-weight: 800;
		font-size: 32rpx;
		color: #292929;
	}

	.box {
		background: #FFFFFF;
		padding: 0 30rpx;



		.jstit {
			font-family: Source Han Sans CN;
			font-weight: 400;
			font-size: 28rpx;
			color: #666666;
			line-height: 42rpx;
		}

	}

	.taber {
		position: fixed;
		bottom: 0rpx;
		left: 0;
		right: 0;
		z-index: 99;
		padding: 20rpx 40rpx;
		background-color: #F5F7FA;
		display: flex;
		align-items: center;
		justify-content: space-between;

		.sxbtn {
			width: 220rpx;
			height: 90rpx;
			background: linear-gradient(111deg, #FE6D70 0%, #FC8C80 100%);
			border-radius: 50rpx;
			display: flex;
			align-items: center;
			justify-content: center;
			font-family: PingFang SC;
			font-weight: bold;
			font-size: 28rpx;
			color: #FFFFFF;

			image {
				width: 49rpx;
				height: 42rpx;
				margin-right: 15rpx;
			}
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
		background: linear-gradient(to bottom, #F9E0F7 42%, #FFFFFF 96%);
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
		padding: 60rpx 30rpx 40rpx;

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

		.xiytit {
			margin: 40rpx 40rpx 0;
			text-align: center;
			font-family: PingFang SC;
			font-weight: bold;
			font-size: 26rpx;
			color: #252525;

			text {
				color: #FE6D70;
			}
		}

		.notu {
			font-family: PingFang SC;
			font-weight: 500;
			font-size: 24rpx;
			color: #999999;
			text-align: center;
			margin-top: 25rpx;
		}

		.tits {
			width: 526rpx;
			text-align: center;
			font-family: Source Han Sans CN;
			font-weight: 400;
			font-size: 28rpx;
			color: #999999;
			line-height: 36rpx;
			overflow: hidden; //溢出隐藏
			text-overflow: ellipsis; //省略号
			display: -webkit-box; //
			-webkit-box-orient: vertical; //设置弹性盒子的子元素
			-webkit-line-clamp: 4; //设置显示文本的行数
			margin-top: 30rpx;

		}

		.redjb {
			font-family: PingFang SC;
			font-weight: 500;
			font-size: 32rpx;
			color: #FE6D70;
			text-align: center;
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
			margin: 20rpx auto 0;
		}
	}

	.popupbot {
		background: #FFFFFF;
		border-radius: 24rpx 24rpx 0 0;
		padding: 30rpx;
		text-align: center;

		.tut {
			font-family: PingFang SC;
			font-weight: 800;
			font-size: 30rpx;
			color: #333333;
			padding: 25rpx 0;
		}

		.tutqx {
			font-family: PingFang SC;
			font-weight: 500;
			font-size: 30rpx;
			color: #666666;
			margin-top: 30rpx;
		}
	}

	.label {
		height: 70rpx;
		border: 4rpx solid #F2F2F2;
		border-radius: 12rpx;
		padding: 0 20rpx;
		display: flex;
		align-items: center;
		margin-bottom: 20rpx;
		margin-right: 20rpx;
	}
</style>