<template>
	<view class="videoContont" :style="{height:screenHeight+'px'}">
		<!-- 我的视频 -->
		<view class="local-video" :style="[$u.addStyle(stylObj)]" id="local-video" v-show="isOpenCamera">

		</view>
		<!-- 对方的视频 -->
		<view class="myLocalVideo" :style="[$u.addStyle(styObjs)]" id="myLocalVideo"
			v-show="isRemoterAvailable && isJie">

		</view>
		<!-- 顶部计时 -->
		<view class="topTime" v-if="isJie">
			<view class="timerInfo">
				<view class="timerInfo-box">
					<image :src="userInfo.avatar?userInfo.avatar:'../../../static/logo.png'" mode="aspectFill"></image>
					<view class="name">{{userInfo.userName}}</view>
				</view>
			</view>
			<view>
				<smh-timer ref="timer" @timing="timing" :auto="isJie"></smh-timer>
			</view>
		</view>
		<!-- 顶部信息 -->
		<view class="topInfo">
			<view class="userbox" v-if="isJie == false">
				<image :src="userInfo.avatar?userInfo.avatar:'../../../static/logo.png'" class="avatar"
					mode="aspectFill"></image>
				<view class="name">{{userInfo.userName}}</view>
				<view class="margin-top-xs" v-if="messageType==6&&isRol == 2&&videoStatus==1">{{$t('pal.playqyy')}}...
				</view>
				<view class="margin-top-xs" v-if="messageType==5&&isRol == 2&&videoStatus==1">{{$t('pal.playqsp')}}...
				</view>
				<view class="margin-top-xs" v-if="isRol == 1&&videoStatus==1">{{$t('pal.ddjt')}}...</view>
			</view>
		</view>
		<!-- 没有接电话的时候 -->
		<view class="contont" v-if="!isJie">
			<view class="userbot">
				<view class="tip" v-if="ChatPrice">{{$t('pal.jtxh')}}{{ChatPrice}}{{$t('index.bi')}}/{{$t('index.fz')}}
				</view>
				<!-- 打电话 -->
				<view class="btnjietong flex aligin-center justify-between" v-if="isRol==1">
					<view class="">
						<view @click="selectVideoCamera()" class="flipCamera flex align-center justify-center">
							<image src="../static/jiaoyou/fanzhuan.png" mode=""></image>
						</view>
						<!-- <view class="" style="color: #ffffff;margin-top: 10rpx;">翻转</view> -->
					</view>
					<view class="">
						<image @click="jieOrGuaCall(4)" class="guaBtn" src="../static/jiaoyou/redbtn.png"
							mode="aspectFill">
						</image>
						<!-- <view class="" style="color: #ffffff;margin-top: 10rpx;">取消</view> -->
					</view>
					<view class="">
						<view @click="openCamera()" v-if="isOpenCamera == false"
							class="flipCamera flex align-center justify-center">
							<image src="../static/jiaoyou/closeSxt.png" mode=""></image>
						</view>
						<view @click="closeCamera()" v-else style="background-color: #ffffff;"
							class="flipCamera flex align-center justify-center">
							<image src="../static/jiaoyou/openSxt.png" mode=""></image>
						</view>
						<!-- <view class="" style="color: #ffffff;margin-top: 10rpx;">{{isOpenCamera?'摄像头已开':'摄像头已关'}}</view> -->
					</view>

				</view>
				<!-- 接电话 -->
				<view class="">
					<view class="btnjietong flex aligin-center justify-between" v-if="isRol == 2">
						<view class="">
							<view @click="selectVideoCamera()" class="flipCamera flex align-center justify-center">
								<image src="../static/jiaoyou/fanzhuan.png" mode=""></image>
							</view>
							<!-- <view class="" style="color: #ffffff;margin-top: 10rpx;">翻转</view> -->
						</view>

						<view class="">
							<view style="background-color: #ffffff;"
								class="flipCamera flex align-center justify-center">
								<image src="../static/jiaoyou/slw.png" mode=""></image>
							</view>
							<!-- <view class="" style="color: #ffffff;margin-top: 10rpx;">礼物</view> -->
						</view>
						<view class="">
							<view @click="openCamera()" v-if="isOpenCamera == false"
								class="flipCamera flex align-center justify-center">
								<image src="../static/jiaoyou/closeSxt.png" mode=""></image>
							</view>
							<view @click="closeCamera()" v-else style="background-color: #ffffff;"
								class="flipCamera flex align-center justify-center">
								<image src="../static/jiaoyou/openSxt.png" mode=""></image>
							</view>
							<!-- <view class="" style="color: #ffffff;margin-top: 10rpx;">{{isOpenCamera?'摄像头已开':'摄像头已关'}}</view> -->
						</view>
					</view>
					<view style="margin-top: 60rpx;" class="btnjietong flex aligin-center justify-between"
						v-if="isRol == 2">

						<view class="">
							<image @click="jieOrGuaCall(4)" class="guaBtn" src="../static/jiaoyou/redbtn.png"
								mode="aspectFill">
							</image>
							<!-- <view class="" style="color: #ffffff;margin-top: 10rpx;">挂断</view> -->
						</view>
						<view class="" v-if="isJie == false">
							<image @click="jieOrGuaCall(2)" class="guaBtn" src="../static/jiaoyou/lvbtn.png"></image>
							<!-- <view class="" style="color: #ffffff;margin-top: 10rpx;">接通</view> -->
						</view>

					</view>
				</view>

			</view>
		</view>
		<!-- 接电话了（正在通话） -->
		<view class="contont" v-if="isJie">
			<view class="userbot">
				<view class="gift flex aligin-center justify-center" v-if="giftInfo.giftId">
					<view class="gift-box">
						{{giftInfo.userId == byUserId?$t('pal.zsdf'):$t('pal.dfzs')}}
						{{giftInfo.giftName}}
					</view>
					<image :src="giftInfo.giftImg" class="gift-Img" mode="widthFix"></image>
				</view>
				<view class="tip" v-if="totalPrice">{{$t('pal.yxh')}}{{totalPrice}}{{$t('index.bi')}}</view>
				<view class="btnjietong flex aligin-center justify-between">
					<view class="">
						<view style="background-color: #ffffff;"
							@click="isOpenMicrophone?stopLocalAudio():startLocalAudio()"
							class="flipCamera flex align-center justify-center">
							<image v-if="isOpenMicrophone" style="width: 58rpx;height: 68rpx;"
								src="../static/jiaoyou/closeyy.png" mode="">
							</image>
							<image v-else style="width: 58rpx;height: 68rpx;" src="../static/jiaoyou/openyy.png"
								mode="">
							</image>
						</view>
						<!-- <view class="" style="color: #ffffff;margin-top: 10rpx;">{{isOpenMicrophone?'麦克风已开':'麦克风已关'}}</view> -->
					</view>
					<view class="">
						<view style="background-color: #ffffff;"
							@click="isRemotoAudio?muteRemoteAudio(false):muteRemoteAudio(true)"
							class="flipCamera flex align-center justify-center">
							<image v-if="isRemotoAudio" src="../static/jiaoyou/opensy.png" mode="">
							</image>
							<image v-else src="../static/jiaoyou/closesy.png" mode="">
							</image>
						</view>
						<!-- <view class="" style="color: #ffffff;margin-top: 10rpx;">{{isRemotoAudio?'声音已开':'声音已关'}}</view> -->
					</view>
					<view @click="openGift " class="">
						<view style="background-color: #ffffff;" class="flipCamera flex align-center justify-center">
							<image src="../static/jiaoyou/slw.png" mode=""></image>
						</view>
						<!-- <view class="" style="color: #ffffff;margin-top: 10rpx;">礼物</view> -->
					</view>

				</view>
				<view class="btnjietong flex aligin-center justify-between">
					<view class="">
						<view @click="selectVideoCamera()" class="flipCamera flex align-center justify-center">
							<image src="../static/jiaoyou/fanzhuan.png" mode=""></image>
						</view>
						<!-- <view class="" style="color: #ffffff;margin-top: 10rpx;">翻转</view> -->
					</view>
					<view class="">
						<image @click="jieOrGuaCall(5)" class="guaBtn" src="../static/jiaoyou/redbtn.png"
							mode="aspectFill">
						</image>
						<!-- <view class="" style="color: #ffffff;margin-top: 10rpx;">挂断</view> -->
					</view>
					<view class="">
						<view @click="openCamera()" v-if="isOpenCamera == false"
							class="flipCamera flex align-center justify-center">
							<image src="../static/jiaoyou/closeSxt.png" mode=""></image>
						</view>
						<view @click="closeCamera()" v-else style="background-color: #ffffff;"
							class="flipCamera flex align-center justify-center">
							<image src="../static/jiaoyou/openSxt.png" mode=""></image>
						</view>
						<!-- <view class="" style="color: #ffffff;margin-top: 10rpx;">{{isOpenCamera?'摄像头已开':'摄像头已关'}}</view> -->
					</view>

				</view>
			</view>
		</view>
		<!-- 礼物弹框 -->
		<giftPopup :giftShow="giftShow" v-if="giftShow" :giftList="giftList" :money="money" @close="closeGift"
			:categoryHeight="categoryHeight" :TabCurr="TabCurr" @click="bindGift" :giftTit="giftTit"></giftPopup>
	</view>
</template>

<script>
	// #ifdef H5
	import TRTC from 'trtc-sdk-v5';
	import {
		BasicBeauty
	} from 'trtc-sdk-v5/plugins/video-effect/basic-beauty';
	// #endif

	import giftPopup from '@/components/giftPopup/giftPopup.vue'
	const RECONNECT_INTERVAL = 3000; // 延迟3秒后进行重连
	const HEARTBEAT_INTERVAL = 2000; // 每20秒发送一次心跳消息
	import configdata from '../../../common/config.js'
	export default {
		components: {
			giftPopup,
		},
		data() {
			return {
				giftTit: '', //快来给TA送小礼物吧~
				TabCurr: 0,
				categoryHeight: '480rpx',
				money: 0,
				giftList: [], //礼物列表
				giftShow: false, //是否显示礼物弹窗
				byUserId: '',
				userId: '',
				userInfo: {},
				isVoice: false,
				ChatPrice: 0,
				chatContentId: '',
				isOpenCamera: false, //是否打开摄像头
				cameraType: 1, //默认使用前置摄像头
				isAudio: 0, //默认使用第一个麦克风
				isRol: 1, //1:发起人，2:被邀请人
				otherUserId: '', //其他人的userid
				streamType: '', //视频流类型
				videoStatusInter: null, //获取通话状态的定时器
				videoStatus: -1,
				isRemoterAvailable: false, //是否拉取到别人的视频流
				trtc: null,
				isJie: false, //是否接电话了
				isOpenMicrophone: false, //是否打开麦克风
				isOpenSpeaker: false, //是否打开扬声器
				isRemotoAudio: true, //是否关闭对方的音频
				stylObj: {
					width: '100%',
					height: '100vh',
					top: '0',
					left: '0',
					zIndex: '666',
					borderRadius: '0rpx',
				},
				styObjs: {
					width: '200rpx',
					height: '300rpx',
					top: '100rpx',
					right: '30rpx',
					zIndex: '999',
					borderRadius: '24rpx',
				},
				chatConversationId: '',
				messageType: 5, //5:视频通话 6:语音通话
				countMin: 1, //计时分钟（拨打了几分钟了）
				currentSeconds: 0, //计时描述
				totalPrice: 0, //总价格
				timeData: 0, //通话总秒数
				isOpen: false, //scoket是否正在链接
				socketTimer: null, //心跳定时器
				giftInfo: {
					giftId: '',
					giftImg: '',
					giftName: ''
				}, //礼物信息
				screenHeight: '',
				AUDIO: uni.createInnerAudioContext(),
			}
		},
		watch: {
			videoStatus() {
				//通话中
				if (this.videoStatus == 2) {
					this.AUDIO.stop();
					console.log('开始拉取视频')
					//接通后开启音频
					this.startLocalAudio()
					this.isJie = true
					if (this.isRol == 1) {
						this.deduction()
					}

				} else if (this.videoStatus == 4) { //如果等于4，那么就是挂断电话
					console.log(this.videoStatus, '走这里了4444444')
					this.AUDIO.stop();
					this.exitRoom()
				}
			},
		},
		onLoad(e) {
			this.giftTit = this.$t('bi.lwtit'); //快来给TA送小礼物吧~

			let systemInfo = uni.getSystemInfoSync();
			//获取手机系统状态栏高度
			this.screenHeight = systemInfo.screenHeight;
			console.log(systemInfo, '==', this.screenHeight)
			this.addRefreshListener()
			this.onRemoteVideoAvailable()
			this.getVideoStatus()
			this.userId = uni.getStorageSync('userId')
			if (e.byUserId) {
				this.byUserId = e.byUserId
			}
			if (e.ChatPrice) { //通话需要多少金币
				this.ChatPrice = e.ChatPrice
				this.totalPrice = this.ChatPrice
			}
			if (e.chatContentId) { //房间ID
				this.chatContentId = e.chatContentId
			}
			if (e.chatConversationId) {
				this.chatConversationId = e.chatConversationId
			}
			if (e.isRol) {
				this.isRol = e.isRol
			}
			if (e.messageType) { //通话类型
				this.messageType = e.messageType
			}
			if (this.userId && this.chatContentId) {
				this.connect()
			}
			//获取用户信息
			this.getByUserInfo()
			// #ifdef H5
			this.getUserSig()
			this.getgift()
			// #endif
		},
		onShow() {
			if (uni.getStorageSync('token')) {
				this.getMoney()
			}


		},
		onBackPress(e) {
			if (e.from != 'navigateBack') { //如果不是挂断也走挂断操作
				this.jieOrGuaCall(5)
			}
		},
		onUnload(e) {
			uni.removeStorageSync('isDial')
			console.log(e, '页面卸载')
			clearInterval(this.videoStatusInter)
			this.videoStatusInter = null
			clearInterval(this.socketTimer)
			this.socketTimer = null
			this.unloadRoom()
			//关闭scoket连接
			uni.closeSocket()
			this.isOpen = false
		},
		methods: {
			openGift() {
				this.getMoney()
				this.giftShow = true
			},
			//监听页面是否刷新了
			addRefreshListener() {
				// 监听页面显示的事件，可以用来判断是否刷新了页面
				window.addEventListener('pageshow', (event) => {
					console.log(event, '页面刷新了')
					// alert('页面刷新了')
					this.jieOrGuaCall(5)
					// 页面刷新了直接挂断电话
				});
			},
			// 发送心跳包
			startHeartbeat() {
				// HeartBeat 这里是和后端约定好的值，我们发送给后端，后端再把这个值返给我们
				// 目的就是让后端知道我们一直在
				const heartbeatMsg = 'HeartBeat';
				const sendHeartbeat = () => {
					if (this.isOpen) {
						// console.log('发送HeartBeat')
						uni.sendSocketMessage({
							data: heartbeatMsg,
						}).catch(error => {
							console.log('发送心跳消息失败:', error);
							//发送消息失败则进行重新链接
							this.connect()
						});
					}
				};
				this.socketTimer = setInterval(sendHeartbeat, HEARTBEAT_INTERVAL);
			},
			// 开始重连
			reconnect() {
				if (!this.isOpen) {
					clearTimeout(this.socketTimer);
					this.socketTimer = setTimeout(() => {
						console.log('开始重连...');
						this.connect();
					}, RECONNECT_INTERVAL);
				}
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
			//连接scoket
			connect() {
				let that = this
				uni.connectSocket({
					url: that.config("WSHOST1") + uni.getStorageSync('userId'),
					data() {
						return {
							msg: 'Hello'
						}
					},
					header: {
						'content-type': 'application/json'
					},
					method: 'GET',
					success(res) {
						// 这里是接口调用成功的回调，不是连接成功的回调，请注意
					},
					fail(err) {
						// 这里是接口调用失败的回调，不是连接失败的回调，请注意
					}
				})
				//连接打开
				uni.onSocketOpen((res) => {
					console.log('链接打开1111111')
					that.isOpen = true;
					that.startHeartbeat()
				})
				//连接异常
				uni.onSocketError((err) => {
					//如果连接异常那么把状态设置为false
					console.log('链接异常1111111')
					that.isOpen = false;
					//并尝试进行重连
					that.reconnect();
				})
				//连接关闭
				uni.onSocketClose((res) => {
					console.log('链接关闭1111111')
					that.isOpen = false;
					//链接关闭的时候也尝试进行重连
					// that.reconnect();
				})
				//接收消息
				uni.onSocketMessage((res) => {
					if (res.data == 'HeartBeat') { //如果是心跳回推则不进行处理
						return
					}
					let getRes = JSON.parse(res.data)
					console.log(getRes, '1111111')
					if (getRes && getRes.messageType == 99) { //如果对方挂断了，这边也进行退房操作
						this.exitRoom()
						return
					}
					if (getRes && getRes.messageType == 7) { //礼物消息
						let giftInfo = getRes.content
						giftInfo.userId = getRes.userId
						that.giftInfo = giftInfo
					}
				})
			},
			/**
			 * @param {Object} giftId 礼物id
			 * @param {Object} giftImg 礼物图片
			 * @param {Object} giftName 礼物名称
			 */
			giveGift(giftId, giftImg, giftName) {
				let that = this
				let data = {
					giftId: giftId,
					userId: this.byUserId,
				}
				this.$Request.postJson('/app/gift/sendGift', data).then(res => {
					if (res.code == 0) {
						let content = {
							giftId: giftId,
							giftImg: giftImg,
							giftName: giftName
						}
						let messageData = {
							userId: this.byUserId,
							content: content,
							messageType: 7,
							chatConversationId: this.chatConversationId
						}
						let sendMessage = JSON.stringify(messageData);
						uni.sendSocketMessage({
							data: sendMessage,
							success(res) {
								// that.$queue.showToast('赠送成功！');
								uni.showToast({
									title:this.$t('pal.zsok'),
									icon:'none'
								})
								that.getMoney()
								uni.hideLoading();
								that.giftShow = false
							},
							fail(err) {
								// console.log(err);
							}
						})

					} else {
						uni.hideLoading();
						this.$queue.showToast(res.msg)
					}
				});

			},
			//选中礼物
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
						let giftImg = option.item.giftImg
						let giftName = option.item.giftName
						console.log(option.item.giftImg)
						this.giveGift(giftId, giftImg, giftName)
					}

				} else {
					uni.navigateTo({
						url: '/pages/public/login'
					})
				}

			},
			//关闭礼物弹窗
			closeGift() {
				this.giftShow = false
			},
			// 我的余额
			getMoney() {
				this.$Request.get("/app/coin/userBlanace").then(res => {
					if (res.code == 0 && res.data) {
						this.money = res.data.coinBalance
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
			async unloadRoom() {
				await this.trtc.exitRoom();
				// 退房成功后，若后续无需使用 trtc 实例，则可以调用 trtc.destroy 方法销毁实例，及时释放相关资源。销毁后的 trtc 实例无法继续使用，需要重新创建新的实例。
				this.trtc.destroy();
			},
			//退房
			async exitRoom() {
				let pages = getCurrentPages();
				let hasPrevPage = pages.length > 1;
				if (hasPrevPage) {
					// 有上一页
					//直接返回
					uni.navigateBack()
					uni.setStorageSync('isDial', false)
				} else {
					// 没有上一页
					//返回首页
					uni.switchTab({
						url: '/pages/jiaoyou/index'
					})
					uni.setStorageSync('isDial', false)
				}
			},
			//接电话或拒绝
			jieOrGuaCall(type) {
				let that = this
				this.AUDIO.stop();
				let data = {
					videoStatus: type,
					chatContentId: this.chatContentId,
				}
				if (type == 5) { //接通后挂电话
					let hasRemainder = this.timeData % 60 !== 0;
					data.voiceLength = this.timeData //秒数
					data.minute = this.countMin //分钟数
				}
				this.$Request.post('/app/chat/updateChatContent', data).then(res => {
					if (res.code == 0) {
						if (type == 4 || type == 5) {
							// this.exitRoom()
							let messageData = {
								userId: that.byUserId,
								content: '',
								messageType: 99,
								chatConversationId: this.chatConversationId
							}
							let sendMessage = JSON.stringify(messageData);
							console.log(sendMessage, '走了')
							uni.sendSocketMessage({
								data: sendMessage,
								success(res) {
									//发送挂断消息之后再进行退房操作
									that.exitRoom()
								},
								fail(err) {
									console.log(err);
								}
							})
							that.exitRoom()
						} else if (type == 2) { //接通
							this.isJie = true
							let newObj = JSON.parse(JSON.stringify(this.stylObj))
							this.stylObj = JSON.parse(JSON.stringify(this.styObjs))
							this.styObjs = newObj
							this.$forceUpdate()
						}
					} else {
						uni.showToast({
							title: res.msg,
							icon: 'none'
						})
					}
				})
			},
			//关闭或开启远端声音
			async muteRemoteAudio(type) {
				await trtc.muteRemoteAudio('*', type);
				this.isRemotoAudio = type
			},
			//定时器获取接电话的状态
			getVideoStatus() {
				this.videoStatus = uni.getStorageSync('videoStatus')
				this.videoStatusInter = setInterval(() => {
					this.videoStatus = uni.getStorageSync('videoStatus')
				}, 1000)

			},
			//打开摄像头
			async openCamera() {
				if (this.messageType == 6) {
					uni.showToast({
						title: this.$t('pal.yybzcsp'),//'语音通话不支持开启摄像头',
						icon: 'none'
					})
					return
				}
				// 打开摄像头
				await this.trtc.updateLocalVideo({
					mute: false
				});
				this.isOpenCamera = true
			},
			//关闭摄像头
			async closeCamera() {
				if (this.messageType == 6) {
					uni.showToast({
						title: this.$t('pal.yybzcsp'),//'语音通话不支持开启摄像头',
						icon: 'none'
					})
					return
				}
				// 关闭摄像头，在关闭摄像头后，摄像头预览画面会变成黑屏，您可以在此时显示业务侧自身的 UI 遮罩。
				await this.trtc.updateLocalVideo({
					mute: true
				});
				this.isOpenCamera = false
			},
			//切换摄像头
			async selectVideoCamera() {
				if (this.cameraType == 2) { //切换至前置摄像头
					await this.trtc.updateLocalVideo({
						option: {
							useFrontCamera: true
						}
					});
					this.cameraType = 1
				} else { //切换至后置摄像头
					await this.trtc.updateLocalVideo({
						option: {
							useFrontCamera: false
						}
					});
					this.cameraType = 2
				}
			},
			//获取sign
			getUserSig() {
				this.$Request.getT('/app/chat/selectSign').then(res => {
					if (res.code == 0) {
						this.setEnterRoom(res.data)

						this.AUDIO.src =
							uni.getStorageSync('MusicUrl') ? uni.getStorageSync('MusicUrl') :
							'https://img.tukuppt.com/newpreview_music/09/00/23/5c890e127ef2071538.mp3';
						this.AUDIO.loop = true
						this.$nextTick(function() {
							this.AUDIO.play();
							console.log('开始播放')
						});
					} else {
						uni.showToast({
							title: res.msg,
							icon: 'none'
						})
					}
				})
			},
			//h5进房
			async setEnterRoom(userSig) {
				try {
					let data = {
						strRoomId: this.chatContentId.toString(),
						scene: 'rtc', //rtc实时通话模式 live在线直播模式
						sdkAppId: uni.getStorageSync('trtcAppId'),
						userId: uni.getStorageSync('userId') + '',
						userSig: userSig,
						role: 'anchor', //anchor:“主播”角色，可以推流和拉流。 audience:“观众”角色，只能拉流观看，无法推流。
					}
					await this.trtc.enterRoom(data);
					if (this.messageType == 5) { //视频通话时开启摄像头
						this.openCameraAndAudio()
					}


					console.log('进房成功');
				} catch (error) {
					console.error('进房失败 ' + error);
				}
			},
			async openCameraAndAudio() {
				//开启摄像头
				const view = 'local-video';
				await this.trtc.startLocalVideo({
					view
				});
				// 设置基础美颜效果
				await this.trtc.startPlugin('BasicBeauty', {
					beauty: 0.5, // 美颜
					brightness: 0.5, // 明亮
					ruddy: 0.5, // 红润
				});
				//摄像头状态设置为开启
				this.isOpenCamera = true
			},
			//开启麦克风
			async startLocalAudio() {
				//开启麦克风
				await this.trtc.startLocalAudio();
				this.isOpenMicrophone = true
			},
			//关闭麦克风
			async stopLocalAudio() {
				//关闭麦克风
				await this.trtc.stopLocalAudio();
				this.isOpenMicrophone = false
			},
			//监听其他的视频流
			onRemoteVideoAvailable() {
				//创建trtc实例
				this.trtc = TRTC.create({
					plugins: [BasicBeauty]
				});
				this.trtc.on(TRTC.EVENT.REMOTE_VIDEO_AVAILABLE, ({
					userId,
					streamType
				}) => {
					this.isRemoterAvailable = true
					// this.exchangeCamera()
					// 为了播放视频画面，您需在 DOM 中放置一个 HTMLElement，可以是一个 div 标签，假设其 id 为 `${userId}_${streamType}`
					const view = 'myLocalVideo';
					this.trtc.startRemoteVideo({
						userId,
						streamType,
						view
					});
					console.log('已拉取到别人的视频流')
					//已拉取到别人的视频流

				});
			},
			//交换摄像头画面
			async exchangeCamera() {
				// 把我的摄像头设置为小的 myLocalVideo
				const view = 'myLocalVideo';
				await this.trtc.startLocalVideo({
					view
				});
				// 设置基础美颜效果
				await this.trtc.startPlugin('BasicBeauty', {
					beauty: 0.5, // 美颜
					brightness: 0.5, // 明亮
					ruddy: 0.5, // 红润
				});
			},
			//计时回掉
			timing(e) {

				this.currentSeconds++
				console.log(e, '通话时间')
				// //每当50秒的时候判断一下余额是否足够
				// if (this.currentSeconds == 50) {
				// 	//进行余额是否足够计算
				// }
				if (this.isRol != 1) {
					return
				}
				this.timeData = e
				if (this.currentSeconds == 60) { //如果达到60秒了，那么重置秒数，并且给分钟+1
					this.currentSeconds = 0
					this.countMin++
					this.deduction()
				}
			},
			deduction() {
				this.$Request.postT("/app/chat/deductionCharges?chatContentId=" + this.chatContentId + '&voiceLength=' +
					this.timeData).then(res => {
					console.log(res, '进行扣费', this.timeData)
					if (res.code == 0) {
						console.log(res, '进行扣费成功')
						this.getMyMoney()
					} else {
						// 扣费失败 关闭聊天室
						uni.showToast({
							title: res.msg,
							icon: 'none',
							duration: 2000
						})
						setTimeout(() => {
							this.jieOrGuaCall(5)
						}, 1000)


					}
				});

			},
			//获取个人余额
			getMyMoney() {
				this.$Request.get("/app/coin/userBlanace").then(res => {
					if (res.code == 0 && res.data) {
						//获取金币余额
						let jinbi = res.data.coinBalance
						//计算总价
						let price = (Number(this.countMin) * Number(this.ChatPrice)).toFixed(0)
						this.totalPrice = price
						
					}
				});
			},
			//获取用户信息
			getByUserInfo() {
				this.$Request.getT("/app/user/selectUserDetailsByUserId?userId=" + this.byUserId).then(res => {
					if (res.code == 0) {
						this.userInfo = res.data
					}
				});
			},
		}
	}
</script>

<style lang="scss">
	.videoContont {
		// background:  radial-gradient(circle at center, #6B3B59 10%, #0D0D0D 100%);
		background-image: radial-gradient(circle at center, #6B3B59 10%, #0D0D0D 100%);
		position: relative;
		// height: 100vh;
		// background-repeat: no-repeat;
		// background-size: 100% 100%;
	}

	.local-video {
		position: absolute;
		// width: 100%;
		// height: 100vh;
		// top: 0;
		// left: 0;
		// z-index: 666;
		// border-radius: 0rpx;
	}

	.myLocalVideo {
		position: absolute;
		// width: 200rpx;
		// height: 300rpx;
		// top: 100rpx;
		// right: 30rpx;
		// z-index: 999;
		// border-radius: 24rpx;
	}

	.topTime {
		width: 100%;
		position: absolute;
		top: 100rpx;
		left: 50%;
		transform: translate(-50%, 0);
		z-index: 9999;
	}

	.timerInfo {
		width: 100%;
		display: flex;
		align-items: center;
		justify-content: center;

		.timerInfo-box {


			border-radius: 24rpx;
			font-weight: 500;
			font-size: 44rpx;
			color: #FFFFFF;
			text-align: center;

			image {
				width: 170rpx;
				height: 170rpx;
				border-radius: 24rpx;
			}
		}
	}

	.topInfo {
		width: 100%;
		position: absolute;
		top: 150rpx;
		left: 50%;
		transform: translate(-50%, 0);
		z-index: 9999;
	}

	.contont {
		width: 100%;
		position: absolute;
		bottom: 500rpx;
		left: 50%;
		transform: translate(-50%, 0);
		z-index: 9999;
	}



	.userbox {
		font-family: Source Han Sans CN;
		font-weight: 500;
		font-size: 28rpx;
		color: #FFFFFF;
		display: flex;
		align-items: center;
		justify-content: center;
		flex-direction: column;

		.avatar {
			width: 170rpx;
			height: 170rpx;
			border-radius: 24rpx;
		}

		.name {
			font-family: Source Han Sans CN;
			font-weight: 500;
			font-size: 44rpx;
			color: #FFFFFF;
		}
	}

	.userbot {
		text-align: center;
		margin: 560rpx 50rpx 0;

		.gift {
			margin: 0 auto;
			width: fit-content;
			position: relative;
			padding-bottom: 20rpx;

			.gift-box {
				width: fit-content;
				background: rgba(0, 0, 0, 0.25);
				padding: 10rpx 30rpx;
				color: #FFFFFF;
				border-radius: 35rpx;
			}

			.gift-Img {
				width: 108rpx;
				// height: 125rpx;
				position: absolute;
				right: -90rpx;
				top: 50%;
				transform: translate(-10%, -60%);
				z-index: 900;
			}
		}

		.tip {
			height: 62rpx;
			border-radius: 31rpx;
			background: rgba(0, 0, 0, 0.4);
			display: inline-flex;
			align-items: center;
			justify-content: center;
			padding: 0 10rpx;
			font-family: Source Han Sans CN;
			font-weight: 500;
			font-size: 28rpx;
			color: #FFFFFF;
		}

		.btnjietong {
			margin-top: 30rpx;

			.flipCamera {
				width: 164rpx;
				height: 164rpx;
				background: rgba(0, 0, 0, 0.4);
				border-radius: 50%;

				image {
					width: 80rpx;
					height: 80rpx;
				}
			}

			.guaBtn {
				width: 164rpx;
				height: 164rpx;
			}
		}
	}
</style>