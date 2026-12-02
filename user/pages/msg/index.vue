<template>
	<view style="padding-bottom: 200rpx;">
		<!-- #ifndef H5 -->
		<!-- 自定义底部导航栏 -->
		<u-navbar :title="$t('msg.title')" :placeholder="true" :bgColor="!fixeds?bgColor:'#FFFFFF'">
			<view class="u-nav-slot" slot="left"></view>
		</u-navbar>
		<!-- #endif -->
		<view class="bgColorTop">
			<view class="headTop">
				<!-- 4是动态 5是系统 6是礼物 -->
				<view class="topbox" @click="goMsg(4)">
					<image src="../../static/images/msg/hudong.png"></image>
					<view>{{$t('msg.hdxx')}}</view>
					<view class="jb">
						<u-badge type="error" max="99" :value="talkMessageCount"></u-badge>
					</view>
				</view>
				<view class="topbox" @click="goMsg(7)">
					<image src="../../static/images/msg/dashang.png"></image>
					<view>{{$t('msg.dsxx')}}</view>
					<view class="jb">
						<u-badge type="error" max="99" :value="giftMessageCount"></u-badge>
					</view>
				</view>
				<view class="topbox" @click="goMsg(5)">
					<image src="../../static/images/msg/xitong.png"></image>
					<view>{{$t('msg.xtxx')}}</view>
					<view class="jb">
						<u-badge type="error" max="99" :value="systemMessageCount"></u-badge>
					</view>
				</view>
			</view>
		</view>


		<view class="margin-top-sm margin-lr">
			<view class="flex padding-tb-sm  bg" @click="goGf(6)" style="border-radius: 24rpx;">
				<view>
					<image style="width: 100rpx;height: 100rpx;border-radius: 80rpx;"
						src="https://h5.dingjianpp.com/file/uploadPath/2023/02/08/59d114a7ff34a5fba68afcb1ebbc3bea.png">
					</image>
				</view>
				<view class="flex-sub margin-left-sm" style="margin-top:9rpx;">
					<view class="flex justify-between">
						<view class="text-white text-bold">{{$t('msg.gfgg')}}</view>
						<view v-if="pingMessageCount>0"
							style="height: 32rpx;width: 32rpx;border-radius: 100rpx;background-color: #FF4A99;color: #FFF;text-align: center;">
							{{pingMessageCount}}
						</view>
					</view>
					<view style="margin-top: 8rpx;">
						<view class="text-grey text-26">{{$t('msg.plagfgg')}}~</view>
					</view>
				</view>
			</view>
		</view>
		<view class="margin-lr 	" v-if="SelKeFu==3">
			<button type="default" open-type="contact">
				<view class="flex padding-tb  bg" style="border-radius: 24rpx;">
					<view>
						<image style="width: 100rpx;height: 100rpx;border-radius: 80rpx;"
							src="/static/images/msg/kefu.png">
						</image>
					</view>
					<view class="flex-sub margin-left-sm">
						<view class="flex justify-between">
							<view class="text-white text-bold">{{$t('help.kf')}}</view>
							<view v-if="adminmessageCount>0"
								style="height: 32rpx;width: 32rpx;border-radius: 100rpx;background-color: #FF4A99;color: #FFF;text-align: center;">
								{{adminmessageCount}}
							</view>
						</view>
						<view style="margin-top: 8rpx;text-align: left;">
							<view class="text-grey text-26">{{$t('msg.plazxkf')}}~</view>
						</view>
					</view>
				</view>
			</button>
		</view>
		<view class=" margin-lr" v-else @tap="goChat">
			<view class="flex padding-top-sm  bg" style="border-radius: 24rpx;">
				<view>
					<image style="width: 100rpx;height: 100rpx;border-radius: 80rpx;" src="/static/images/msg/kefu.png">
					</image>
				</view>
				<view class="flex-sub margin-left-sm">
					<view class="flex justify-between">
						<view class="text-white text-bold">{{$t('help.kf')}}</view>
						<view v-if="adminmessageCount>0"
							style="height: 32rpx;width: 32rpx;border-radius: 100rpx;background-color: #FF4A99;color: #FFF;text-align: center;">
							{{adminmessageCount}}
						</view>
					</view>
					<view style="margin-top: 8rpx;">
						<view class="text-grey text-26">{{$t('msg.plazxkf')}}~</view>
					</view>
				</view>
			</view>
		</view>

		<view v-if="chatList.length" class="  content  margin-lr padding-bottom-xl">

			<view v-for="(item, index) in chatList" :key="index" style="margin-top: 0rpx;border-radius: 24rpx;">
				<uni-swipe-action-item :right-options="options" @click="clickDete(index)" style="margin-top: 20rpx;"
					@change="change">
					<view class=" bg" style="width: 100%;border-radius: 24rpx;" @click.stop="goIM(item)">

						<view class="flex align-center padding-tb-sm" v-if="userId == item.userId">
							<view>
								<image :src="item.byAvatar ? item.byAvatar : '/static/logo.png'" mode="aspectFill"
									style="width:100rpx;height:100rpx;border-radius:66rpx"></image>
							</view>
							<view class="flex-sub margin-left-sm">
								<view class="flex justify-between">
									<view class="text-white text-bold text-cut" style="width: 230rpx;">
										{{item.byUserName}}
									</view>
									<view class="text-grey text-26" v-if="item.messageTime">{{item.messageTime}}</view>
								</view>
								<view class="flex justify-between" style="padding-top: 8rpx;">
									<!-- 聊天类型 类型 1文字 2图片 3语音 4表情包  5视频通话 6语音通话 7礼物 8微信 -->
									<view class="text-grey text-26"
										style="width: 500rpx;white-space: nowrap;overflow: hidden;text-overflow: ellipsis;"
										v-if="item.messageType == 1">[{{$t('msg.wz')}}]</view>
									<view class="text-grey text-26" v-if="item.messageType == 2">[{{$t('msg.tp')}}]</view>
									<view class="text-grey text-26" v-if="item.messageType == 3">[{{$t('index.yuyin')}}]</view>
									<view class="text-grey text-26" v-if="item.messageType == 4">[{{$t('msg.bq')}}]</view>
									<view class="text-grey text-26" v-if="item.messageType ==5">[{{$t('pal.shipinth')}}]</view>
									<view class="text-grey text-26" v-if="item.messageType ==6">[{{$t('pal.yuyinth')}}]</view>
									<view class="text-grey text-26" v-if="item.messageType ==8||item.messageType ==9">
										[{{$t('msg.jhwx')}}]</view>
									<view class="text-grey text-26" v-if="item.messageType ==7">[{{$t('msg.lw')}}]</view>
									<view v-if="item.contentCount"
										style="height: 32rpx;width: 32rpx;border-radius: 100rpx;background-color: #FF4A99;color: #FFF;text-align: center;">
										{{item.contentCount}}
									</view>
								</view>
							</view>
						</view>
						<view class="flex align-center padding-tb-sm" v-else>
							<view>
								<image :src="item.avatar ? item.avatar : '/static/logo.png'"
									style="width:100rpx;height:100rpx;border-radius:66rpx" mode="aspectFill"></image>

							</view>
							<view class="flex-sub margin-left-sm">
								<view class="flex justify-between">
									<view class="text-white text-bold text-cut" style="width: 230rpx;">{{item.userName}}
									</view>
									<view class="text-grey text-26" v-if="item.messageTime">{{item.messageTime}}</view>
								</view>
								<view class="flex justify-between">
									<view class="text-grey text-26"
										style="width: 500rpx;white-space: nowrap;overflow: hidden;text-overflow: ellipsis;"
										v-if="item.messageType == 1">[{{$t('msg.wz')}}]</view>
									<view class="text-grey text-26" v-if="item.messageType == 2">[{{$t('msg.tp')}}]</view>
									<view class="text-grey text-26" v-if="item.messageType == 3">[{{$t('index.yuyin')}}]</view>
									<view class="text-grey text-26" v-if="item.messageType == 4">[{{$t('msg.bq')}}]</view>
									<view class="text-grey text-26" v-if="item.messageType ==5">[{{$t('pal.shipinth')}}]</view>
									<view class="text-grey text-26" v-if="item.messageType ==6">[{{$t('pal.yuyinth')}}]</view>
									<view class="text-grey text-26" v-if="item.messageType ==8||item.messageType ==9">
										[{{$t('msg.jhwx')}}]</view>
									<view class="text-grey text-26" v-if="item.messageType ==7">[{{$t('msg.lw')}}]</view>
									<view v-if="item.contentCount"
										style="height: 32rpx;width: 32rpx;border-radius: 100rpx;background-color: #FF4A99;color: #FFF;text-align: center;">
										{{item.contentCount}}
									</view>
								</view>
							</view>
						</view>

					</view>
				</uni-swipe-action-item>
			</view>
			

		</view>
		
		<empty v-if="!chatList.length && !msgList.length" style="margin-top: 30rpx;" content='暂无消息'></empty>
	

	</view>
</template>

<script>
	import empty from '../../components/empty.vue'
	export default {
		components: {
			empty,
		},
		//判断粘性布局是否触顶
		onPageScroll(e) {
			// console.log(e.scrollTop)
			if (Number(e.scrollTop) >= 60) {
				this.fixeds = true
			} else {
				this.fixeds = false
			}
		},
		data() {
			return {
				fixeds: false,
				bgColor: 'linear-gradient(90deg, #FFFFFF 0%, #FFE8F3 42%, #FFF7FB 96%)',
				
				SelKeFu: '2',
				page: 1,
				limit: 100,
				chatList: [],
				userId: '',
				msgList: [],
				time: '',
				messageCount: 0,
				arr: [],

				chatCount: 0, //聊天未读
				talkMessageCount: 0, //动态未读
				systemMessageCount: 0, //系统未读
				giftMessageCount: 0, //礼物未读
				pingMessageCount: 0, //官方公告
				status: -1,
				qdcSel: false,
				phone: '',

				tuiguang: '',
				bgImg: '',
				invitationCode: '',

				options: [{
					text: '删除',
					style: {
						backgroundColor: '#dd524d'
					}
				}],


				text: '',
				placeholderHeight: 0,
				// gfMessageCount: 0, //好友申请数量
				adminmessageCount: 0, //管理员消息数量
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
		//计算属性获取tagNum，用于设置角标
		computed: {
			tagNum() {
				return this.$store.getters.param
			}
		},
		onLoad() {
			uni.setNavigationBarTitle({
				title: this.$t('msg.title')
			})

			this.userfbYx = uni.getStorageSync('userfbYx') ? uni.getStorageSync('userfbYx') : '是'
			this.XCXIsSelect = this.$queue.getData("XCXIsSelect");
			this.SelKeFu = uni.getStorageSync('SelKeFu')
			let that = this;
			that.getChatList()

			that.$Request.getT('/app/common/type/240').then(res => { //消息推送
				if (res.code == 0) {
					if (res.data && res.data.value) {
						that.arr.push(res.data.value)
					}
				}
			})


			that.time = setInterval(function() {
				that.getChatList()
				that.getMsgList()
				// that.selectUserApplyCountByUserId()
				that.$nextTick(function() {
					that.chatCount = uni.getStorageSync('chatCount')
					that.talkMessageCount = uni.getStorageSync('talkMessageCount') //动态未读
					that.systemMessageCount = uni.getStorageSync('systemMessageCount') //系统未读
					that.giftMessageCount = uni.getStorageSync('giftMessageCount') //礼物未读
					that.pingMessageCount = uni.getStorageSync('pingMessageCount') //官方公告
					// that.gfMessageCount = uni.getStorageSync('gfMessageCount') //好友申请未读
				})

			}, 5000)

		},
		onShow() {
			let that = this
			that.$Request.getT('/app/common/type/116').then(res => { //分享文字
				if (res.code === 0) {
					if (res.data && res.data.value) {
						that.tuiguang = res.data.value;
					}
				}
			});
			that.$Request.getT('/app/common/type/313').then(res => { //分享图片配置 
				if (res.code === 0) {
					if (res.data && res.data.value) {
						that.bgImg = res.data.value;
					}
				}
			});
			that.invitationCode = uni.getStorageSync('invitationCode')
			that.$queue.setData('ISMap', "否")
			that.userId = uni.getStorageSync('userId')
			if (that.userId) {
				that.getMsgList()
				that.getUserInfo()
				that.getRenZheng()
				that.getChatList()
				// that.selectUserApplyCountByUserId()
				that.chatCount = uni.getStorageSync('chatCount')
				// that.gfMessageCount = uni.getStorageSync('gfMessageCount') //好友申请未读
				that.talkMessageCount = uni.getStorageSync('talkMessageCount') //动态未读
				that.systemMessageCount = uni.getStorageSync('systemMessageCount') //系统未读
				that.giftMessageCount = uni.getStorageSync('giftMessageCount') //礼物未读
				that.pingMessageCount = uni.getStorageSync('pingMessageCount') //官方公告


			} else {
				that.status = -1;
				that.qdcSel = false;
				that.chatList = []
				that.msgList = []
				that.gfList = []
			}
		},
		onHide() {
			clearInterval(this.time)
		},
		methods: {
			//查询好友申请
			selectUserApplyCountByUserId() {
				if (!uni.getStorageSync('token')) {
					return
				}
				this.$Request.getT('/app/userApply/selectUserApplyCountByUserId').then(res => {
					if (res.code == 0) {
						if (res.data > 0) {
							this.gfMessageCount = res.data
						}

					}
				})
			},
			change(e) {
				console.log(e, '=======')
			},
			swipeChange(e, index) {
				console.log('当前状态：' + e + '，下标：' + index)
			},
			clickDete(index) {
				console.log('删除', index)
				// return
				let that = this
				let chatConversationId = that.chatList[index].chatConversationId
				uni.showModal({
					content: '确认删除当前记录？删除后双方记录都会删除，无法恢复',
					confirmText: '删除',
					success: function(res) {
						if (res.confirm) {
							console.log('用户点击确定');
							let data = {
								chatConversationId: chatConversationId
							}
							that.$Request.post("/app/chat/removeChatContentAll", data).then(res => {
								if (res.code == 0) {
									uni.showToast({
										title: '删除成功',
										icon: 'none'
									})
									that.getChatList()



								}
							});
						} else if (res.cancel) {
							console.log('用户点击取消');
						}
					}
				});
			},
			getUserInfo() {
				this.$Request.get("/app/user/selectUserById").then(res => {
					if (res.code == 0) {
						if (res.data.phone) {
							this.phone = res.data.phone;
						} else {
							this.phone = '';
						}
						uni.setStorageSync('consortiaId', res.data.consortiaId)
						uni.setStorageSync('isSafetyMoney', res.data.isSafetyMoney)
						uni.setStorageSync('avatar', res.data.avatar)
						uni.setStorageSync('invitationCode', res.data.invitationCode)
						uni.setStorageSync('zhiFuBao', res.data.zhiFuBao)
						uni.setStorageSync('zhiFuBaoName', res.data.zhiFuBaoName)
					}
				});
			},
			getRenZheng() {
				this.$Request.get("/app/userCertification/queryInsert").then(res => {
					if (res.code == 0) {
						// 0审核中 1通过 2拒绝 
						if (res.data == null) {
							this.status = 0 //未实名
						} else if (res.data.status == 0) {
							this.status = 1 //审核中
						} else if (res.data.status == 1) {
							this.status = 2 //已实名
						} else if (res.data.status == 2) {
							this.status = 3 //已拒绝
						}
					}
				});
			},
			goGf(type) {
				let token = this.$queue.getData('token');
				if (token) {
					uni.navigateTo({
						url: '/pages/msg/gonggao?type=' + type
					})
				} else {
					this.goLoginInfo();
				}
			},
			
			// 在线客服
			goChat() {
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
					let token = that.$queue.getData('token');
					if (token) {
						uni.navigateTo({
							url: '/my/setting/chat'
						});
					} else {
						that.goLoginInfo();
					}
				} else if (SelKeFu == '4') {
					let token = that.$queue.getData('token');
					if (token) {
						uni.navigateTo({
							url: '/my/setting/customer'
						});
					} else {
						that.goLoginInfo();
					}
				}
			},
			getChatList() {
				this.$Request.getMsg("/app/chat/selectChatConversationPage", {
					page: this.page,
					limit: this.limit
				}).then(res => {
					if (res.code == 0) {
						res.data.list.map(d => {
							d.show = true
						})

						this.chatList = res.data.list
					}
				});
			},
			getMsgList() {
				this.$Request.getMsg("/app/message/selectMessageByUserIdLimit1").then(res => {
					if (res.code == 0) {
						this.msgList = res.data.list
					}
				});
			},
			goIM(e) {
				let userId = this.$queue.getData('userId');
				let byNickName = ''
				if (e.userId == userId) {
					byNickName = e.byUserName
				} else {
					byNickName = e.userName
				}

				if (e.userId == userId) {
					userId = e.byUserId
				} else {
					userId = e.userId
				}
			
				let token = this.$queue.getData('token');
				if (token) {
					
					uni.navigateTo({
						url: '/pages/msg/chat?chatConversationId=' + e.chatConversationId + '&byUserId=' + userId +
							'&byNickName=' + byNickName
					})
				} else {
					this.goLoginInfo();
				}
			},
			//统一登录跳转
			goLoginInfo() {
				uni.navigateTo({
					url: '/pages/login/login'
				})
			},
			goMsg(index) {
				let token = this.$queue.getData('token');
				if (token) {
					
					uni.navigateTo({
						url: '/pages/msg/message?index=' + index
					})
				} else {
					this.goLoginInfo();
				}
			},

		}
	}
</script>

<style lang="less">
	page {
		background-color: #FFFFFF;
	}

	button::after {
		border: none;
		background-color: none;
	}

	button {
		position: relative;
		display: block;
		margin-left: auto;
		margin-right: auto;
		padding-left: 0px;
		padding-right: 0px;
		box-sizing: border-box;
		text-decoration: none;
		line-height: 1.35;
		overflow: hidden;
		color: #FFFFFF;
		/* background-color: #fff; */
		background-color: rgba(255, 255, 255, 0) !important;
		font-size: 28rpx;
		width: 100%;
		height: 100%;
	}

	uni-button:after {
		border: none !important;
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
		background: linear-gradient(90deg, #FFFFFF 0%, #FFE8F3 42%, #FFF7FB 96%);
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
		background: linear-gradient(to bottom, transparent, #FFFFFF);
		/* 垂直渐变，结束颜色为透明 */
		z-index: 2;
		/* 确保在水平渐变之上 */
	}

	.headTop {
		position: relative;
		z-index: 9;
		display: flex;
		align-items: center;
		justify-content: space-between;
		padding: 20rpx 30rpx;

		.topbox {
			text-align: center;
			position: relative;

			.jb {
				position: absolute;
				top: 0;
				right: 0;
				z-index: 99;
			}

			image {
				width: 100rpx;
				height: 100rpx;
				border-radius: 50%;
			}
		}
	}
</style>