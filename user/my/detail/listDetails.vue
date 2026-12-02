<template name="Head">
	<view class="head" >
		<view class="head_box">
			<view class="headTop">
				<view class="head_left">
					<view class="flex aligin-center">
						<view class="head_img" @tap.stop="goGuanZhuDetail(item.userId)">
							<image :src="item.imageUrl ? item.imageUrl : '/static/logo.png'" mode="aspectFill"></image>
						</view>
						<view style="margin-left: 20rpx;">
							<view class="head_name" v-if="item.nickName">{{item.nickName}}

							</view>
							<view class="flex aligin-center " style="margin-top:6rpx;">
								<view class="head_data">{{item.createTime}}</view>
							</view>
						</view>
					</view>
					<view class="flex align-center">
						<view class="margin-left-sm flex aligin-center" v-if="item.userId!=userId"
							@click.stop="goTousu(item.userId,1)">
							<image src="../../static/images/jiaoyou/diandian.png" style="width: 40rpx;height:10rpx">
							</image>
						</view>
					</view>
				</view>

			
				<view class="head_conten">
					<text>{{item.content}}</text>
				</view>

				<view v-if="item.videoUrl" class=" margin-top-sm margin-lr">
					<video :src="item.videoUrl" style="width: 100%;height: 320rpx;border-radius: 10rpx;"></video>
				</view>

				<view class="head_image " :class="item.img&&item.img.length>1?'flex justify-between flex-wrap':''">
					<view v-for="(imgs,ind) in item.img" :key="ind" @tap="selectImage(item.img,ind)"
						:class="item.img&&item.img.length>1?'img2':'img1'">
						<image :src="imgs" mode="aspectFill"></image>

					</view>
					<view style="height: 0;" class="img2" v-if="item.img&&item.img.length>1"></view>
				</view>

				<view class="flex align-center margin-top-sm" :class="item.circleName?'justify-between':''">
					<view class="margin-top-sm margin-lr flex align-center" style="color: #C8BAFF;" v-if="item.address"
						@click="openMap()">
						<image src="../../static/images/jiaoyou/dtadd.png" style="width: 22rpx;height: 28rpx;"></image>
						<view class="margin-left-xs text-26 text-cut" style="width: 400rpx;color: #FE6D70;">
							{{item.address}}</view>
					</view>

				</view>
			</view>

			<view class="tabHead">
				<view class="flex aligin-center justify-between">
					<view class="tabbox" :class="tabIndex==index?'tabAct':''" v-for="(item,index) in tablist"
						:key="index" @click="clickChange(index)">
						<view class="tabname">{{item.name}}</view>
						<view class="tabline" v-if="tabIndex==index">
							<image src="../../static/images/jiaoyou/tabindex.png" mode="widthFix"></image>
						</view>
					</view>
				</view>
				<!-- 礼物 -->
				<view v-if="tabIndex==2">
					<view class="giftbox" v-for="(item,index) in giftUserlist" :key="index">
						<image :src="item.giftImg?item.giftImg:'../../static/logo.png'" mode="aspectFill"></image>
						<view class="flex justify-between margin-left-sm flex-sub">
							<view>
								<view class="name">{{item.giftName}}</view>
								<view class="nametit"><text>{{item.userName}}</text>{{$t('dt.zslw')}}{{item.giftName}}</view>
							</view>
							<view class="data">{{item.createTime}}</view>
						</view>
					</view>
					<view class="text-center" v-if="giftUserlist.length==0">
						<image src="https://spjygj.xianmxkj.com/image/empty.png"
							style="width: 500rpx;height: 500rpx;" mode="aspectFill"></image>
					</view>
				</view>
				<!-- 点赞 -->
				<view v-if="tabIndex==1">
					<view class="dzbox" v-for="(item,index) in dianzanlist" :key="index">
						<image :src="item.avatar?item.avatar:'../../static/logo.png'" mode="aspectFill"></image>
						<view class="flex justify-between margin-left-sm flex-sub">
							<view>
								<view class="name">{{item.userName}}</view>
								<view class="nametit">{{$t('dt.zdt')}}</view>
							</view>
							<view class="data">{{item.createTime}}</view>
						</view>
					</view>
					<view class="text-center" v-if="dianzanlist.length==0">
						<image src="https://spjygj.xianmxkj.com/image/empty.png"
							style="width: 500rpx;height: 500rpx;" mode="aspectFill"></image>
					</view>
				</view>
				<!-- 评论 -->
				<view v-if="tabIndex==0">
					<view class="plbox" v-for="(item,index) in list" :key="index">
						<view class="flex align-center">
							<image :src="item.imageUrl?item.imageUrl:'../../static/logo.png'" mode="aspectFill"
								style="width: 48rpx;height: 48rpx;border-radius: 50%;">
							</image>
							<view class="margin-left-xs text-sm">{{item.nickName}}</view>
						</view>
						<view class="pltit">{{item.content}}</view>
					</view>
					<view class="text-center" v-if="list.length==0">
						<image src="https://spjygj.xianmxkj.com/image/empty.png"
							style="width: 500rpx;height: 500rpx;" mode="aspectFill"></image>
					</view>
				</view>
			</view>


		</view>

		<!-- 底部聊天输入框 -->
		<view class="input-box" v-if="userId!=item.userId">
			<view class="flex">
				<view
					style="margin-top: 15rpx;background: #F5F5F5;border-radius:50rpx;min-height: 70rpx;overflow: hidden;"
					class="margin-left-sm padding-lr-sm flex-sub">
					<view class="flex align-center justify-between">
						<input confirm-type="send" maxlength="200" @confirm='setChatSave' type="text" v-model="content"
							:focus="focus" :placeholder="placeholder" @input="input"
							style="color: black;font-size: 26rpx;height: 80rpx;width: 100%;" />
					</view>
				</view>

				<view class="flex align-center justify-between " style="width:25%;margin:10rpx 10rpx 0 20rpx">
					<view class="mk" @tap="saveLove(item.talkId)">
						<view class="mk_image">
							<image src="../../static/images/msg/zan.png" v-if="item.goodTalkByUserCount != 1"></image>
							<image src="../../static/images/msg/zana.png" v-if="item.goodTalkByUserCount == 1"></image>
						</view>
					</view>
					<view class="mk" @click="openGift">
						<view class="mk_image">
							<image src="../static/gift.png" style="width: 48rpx;height:48rpx"></image>
						</view>
					</view>
				</view>
			</view>
		</view>


		<tki-qrcode ref="qrcode" :val="urls" :size="200" background="#FFFFFF" foreground="#000000" pdground="#000000"
			:onval="true" :loadMake="true" @result="qrR" :show="false"></tki-qrcode>
		<view class="cu-modal" :class="modalName == 'Image' ? 'show' : ''" @tap="hideModal">
			<view class="cu-dialog" v-if="imgSrc && erweimapath && haibaoShow" @tap="hideModal">
				<view class="bg-img">
					<wmPoster @success="posterSuccess" :imgSrc="imgSrc" :avatar="order.imageUrl"
						:isActivity="isActivity" :sex="order.sex" :age="order.age" :userName="order.nickName"
						:hdAdd="order.address" :hdTime="order.activityDate" :Referrer="$t('userText.myyqm')+':'+invitationCode"
						:QrSrc="erweimapath" :Title="order.content" :LineType="false"></wmPoster>
				</view>
			</view>
		</view>


		<!-- 礼物弹框 -->
		<giftPopup :giftShow="giftShow" v-if="giftShow" :giftList="giftList" :money="money" @close="close"
			:categoryHeight="categoryHeight" :TabCurr="TabCurr" @click="bindGift" :giftTit="giftTit"></giftPopup>


		<!-- 隐私弹框  -->
		<u-popup :show="isShowTipImg" zIndex="99999999" mode="top">
			<view class="tips">
				{{$t('qx.xiing')}}
			</view>
		</u-popup>
	</view>
</template>

<script>
	import wmPoster from '@/components/wm-poster/wm-posterhd.vue';
	import configdata from '@/common/config.js';
	import giftPopup from '@/components/giftPopup/giftPopup.vue'
	import empty from '@/components/empty.vue'
	export default {
		components: {
			wmPoster,
			giftPopup,
			empty
		},
		data() {
			return {
				imgWidth: 350,
				imgHeight: 350,
				currentPageindex: 0,
				categoryHeight: '320rpx',

				content: '',
				userId: '',
				item: {},
				list: [],
				talkId: 0,
				page: 1,
				size: 20,

				scrollTop: false,

				show: false,
				money: 0,
				giftList: [],
				TabCurr: 0,

				

				urls: '',
				haibaoImg: null,
				haibaoShow: false,
				erweimapath: '',
				modalName: '',
				order: {},
				imgSrc: '',
				invitationCode: '',


				placeholder: '',//发布评论

				focus: false,
				isActivity: false,
				Imageshow: false,

				imgageSrc: '',
				canvasImg: '', //canvas生成的图片
				imageSy: 'https://wap.mianyazuju.com/image/shuiyin.png',
				erweima: '否',


				userNum: '0',
				giftShow: false,
				daShang: false,
				giftTit: '',//快来给TA送小礼物吧~
				isGift: '否',
				iosShangjia: '否',
				chatConversationId: '',
				
				isShowTipImg: false,


				tablist: [{
					id: '0',
					name: ''//评论
				}, {
					id: '0',
					name: ''//点赞
				}, {
					id: '0',
					name: ''//礼物
				}],
				tabIndex: 0,
				dianzanlist: [],
				giftUserlist: [], //礼物榜
			}
		},
		onLoad(d) {
			uni.setNavigationBarTitle({
				title:this.$t('dt.detail')
			})
			this.placeholder = this.$t('dt.fbpl')+'...'
			this.giftTit = this.$t('bi.lwtit')
			this.tablist[0].name = this.$t('dt.review')
			this.tablist[1].name = this.$t('dt.zan')
			this.tablist[2].name = this.$t('dt.liwu')
			
			this.mpnum = this.$queue.getData('mpnum')
			this.iosShangjia = uni.getStorageSync('iosShangjia')
			this.isGift = uni.getStorageSync('isGift')
			this.erweima = this.$queue.getData("erweima");
			
			this.invitationCode = this.$queue.getData("invitationCode");
			this.userId = this.$queue.getData('userId');

			this.talkId = d.talkId;

			if (d.invitation) {
				this.$queue.setData('inviterCode', d.invitation);
			}

			// #ifdef MP-WEIXIN
			if (d.scene) {
				const scene = decodeURIComponent(d.scene);
				this.$queue.setData('inviterCode', scene.split(',')[0]);
				this.talkId = scene.split(',')[1]
				this.$queue.setData('inviterCode', scene.split(',')[2]);
			}
			// #endif
			this.$Request.getT('/app/common/type/313').then(res => { //分享图片配置
				if (res.code === 0) {
					if (res.data && res.data.value) {
						this.imgSrc = res.data.value
					}
				}
			});
			this.getListDetail();
			this.getPingLun(); //获取评论列表
			this.getdianzan() //获取点赞列表

			this.getgift() //获取礼物列表
			this.getgiftlist() //获取赠送礼物列表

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
						this.urls = this.$queue.publicYuMing() + '?invitation=' + this.invitationCode
					}
				}
			});



		},
		onShow() {
			this.invitationCode = this.$queue.getData("invitationCode");
			if (this.userId) {
				this.getRenZheng();
				this.getMoney()


			}

		},
		/*
		 * uniapp微信小程序分享页面到微信朋友圈
		 */
		onShareTimeline(res) {
			return {
				path: '/my/detail/listDetails?talkId=' + this.talkId + '&invitation=' + this
					.invitationCode, //这是为了传参   onload(data){let id=data.id;}
				title: this.item.content,
				imageUrl: this.item.img[0]
			}
		},
		onShareAppMessage(res) {
			return {
				path: '/my/detail/listDetails?talkId=' + this.talkId + '&invitation=' + this
					.invitationCode, //这是为了传参   onload(data){let id=data.id;} 
				title: this.item.content,
				imageUrl: this.item.img[0]
			}

		},

		methods: {
			clickChange(index) {
				this.tabIndex = index
				this.page = 1
				if (this.tabIndex == 0) {
					this.getPingLun(); //获取评论列表
				} else if (this.tabIndex == 1) {
					this.getdianzan() //获取点赞列表
				} else {
					this.getgiftlist()
				}


			},
			getgiftlist() {
				let data = {
					page: this.page,
					limit: this.size,
					talkId: this.talkId
				}
				this.$Request.getT('/app/gift/selectGiftUserListByTalkId', data).then(res => {
					if (res.code == 0) {
						if (this.page === 1 || res.status) {
							this.giftUserlist = [];
						}
						let time = ''
						res.data.list.forEach(d => {
							d.createTime = this.getDateDiff(d.createTime);
							if (d.createTime === time) {
								d.createTime = '';
							} else {
								d.createTimee = d.createTime;
							}

							this.giftUserlist.push(d);
						});


					} else {
						uni.hideLoading();
						this.$queue.showToast(res.msg)
					}
				});

			},

			close() {
				this.giftShow = false
			},
			openGift() {
				this.giftTit = this.$t('bi.lwtit')
				this.giftShow = true
			},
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
			// 赠送礼物
			giveGift(giftId) {
				let data = {
					giftId: giftId,
					userId: this.item.userId,
					talkId: this.talkId,
					sendUserId: this.$queue.getData('userId')
				}
				this.$Request.postJson('/app/taklGift/sendGift', data).then(res => {
					if (res.code == 0) {
						// this.$queue.showToast('打赏成功！');
						uni.showToast({
							title:this.$t('dt.dsok'),
							icon:'none'
						})

						setTimeout(d => {
							this.getMoney()
							this.getListDetail()
							this.getgiftlist() //获取礼物排行榜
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
							if (res.data.length > 4) {
								this.categoryHeight = "480rpx"
							} else {
								this.categoryHeight = "240rpx"
							}
						} else {
							var datanew = this.chunk(this.giftList, 8)
							this.giftList = datanew;
						}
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
			// 跳转礼物排行榜
			golibang() {
				if (uni.getStorageSync('token')) {
					uni.navigateTo({
						url: '/package/pages/gift/paihangbang?talkId=' + this.talkId + '&byUserId=' + this.item
							.userId
					})

				} else {
					uni.navigateTo({
						url: '/pages/login/login'
					})
				}
			},
			//联系ta
			goChat() {
				if (uni.getStorageSync('token')) {
					let userId = uni.getStorageSync('userId')
					this.$Request.postJson("/app/chat/insertChatConversation", {
						focusedUserId: this.item.userId,
						userId: userId
					}).then(res => {
						if (res.code == 0) {
							this.chatConversationId = res.data.chatConversationId
							uni.navigateTo({
								url: '/pages/msg/chat?chatConversationId=' + res.data
									.chatConversationId +
									'&byUserId=' + this.item.userId + '&byNickName=' + this.item
									.nickName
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
			openMap() {
				let that = this
				uni.openLocation({
					latitude: that.item.latitude - 0, //要去的纬度-地址       
					longitude: that.item.longitude - 0, //要去的经度-地址
					name: that.item.address, //地址名称
					address: that.item.address, //详细地址名称
					success: function() {
						console.log('导航成功');
					},
					fail: function(error) {
						console.log(error)
					}
				});
			},
			showModal() {
				let that = this
				let userId = uni.getStorageSync('userId')
				if (!userId) {
					uni.navigateTo({
						url: '/pages/login/login'
					})
					return
				}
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
						path: 'my/detail/listDetails?invitation=' + that.invitationCode + '&talkId=' + that.talkId,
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
						'/app/invite/mpCreateQr?page=my/detail/listDetails&invitation=' + that.invitationCode +
						',' + that.talkId,
					success: (res2) => {
						console.log(res2.tempFilePath)
						that.erweimapath = res2.tempFilePath
					},
					fail: err => {
						// console.log(err)
						uni.hideLoading();
						uni.showToast({
							title: that.$t('yao.hbsb'),//海报制作失败，图片下载失败
							icon: 'none'
						});
					},
					complete: com => {
						// console.log(com)
						uni.showToast({
							title: com,
							icon: 'none'
						});
					},
				});
				that.showShare = false
				if (!that.haibaoImg) {
					that.haibaoShow = true;
					// that.$queue.showLoading('海报生成中...');
					uni.showLoading({
						title:that.$t('yao.hbscz')
					})
				} else {
					that.modalName = 'Image';
				}

				// #endif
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
			goDetail() {
				uni.navigateTo({
					url: '/pages/index/gameDetail?activityId=' + this.item.activityId
				})
			},
			// 关注
			Follow(followUserId) {
				if (uni.getStorageSync('token')) {
					this.$Request.post("/app/userFollow/insert", {
						followUserId: followUserId
					}).then(res => {
						if (res.code == 0) {
							uni.showToast({
								title: res.msg,
								icon: 'none'
							})
						
							this.getListDetail();
						}
					});


				} else {
					uni.navigateTo({
						url: '/pages/login/login'
					})
				}

			},
			goTousu(userId, index) {
				if (uni.getStorageSync('token')) {
					uni.navigateTo({
						url: '/my/order/complain?byUserId=' + userId + '&platform=3&platformId=' + this.talkId
					});
				} else {
					uni.navigateTo({
						url: '/pages/login/login'
					})
				}
			},
			goNav(url) {
				if (uni.getStorageSync('token')) {
					uni.navigateTo({
						url
					})

				} else {
					uni.navigateTo({
						url: '/pages/login/login'
					})
				}
			},
			getRenZheng() {
				this.$Request.get("/app/userCertification/queryInsert").then(res => {
					if (res.code == 0) {
						// 0审核中 1通过 2拒绝 
						if (res.data == null) {
							this.renzheng = 0 //未实名
						} else if (res.data.status == 0) {
							this.renzheng = 1 //审核中
						} else if (res.data.status == 1) {
							this.renzheng = 2 //已实名
						} else if (res.data.status == 2) {
							this.renzheng = 3 //已拒绝
						}
					}
				});
			},
			goFollowUser(userId) {
				console.error(userId)
				if (userId) {
					//去关注页面
					uni.navigateTo({
						url: '/package/pages/task/followUser?userId=' + userId
					});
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

			goNavs(e) {
				uni.navigateTo({
					url: e
				})
			},

			scroll: function(e) {
				console.log(e)
				this.old.scrollTop = e.detail.scrollTop
			},
			selectImage(url, index) {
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
					urls: url,

				})
			},
			selectImages(url, index) {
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
				console.log(url)
				let image = []
				image.push(url)
				uni.previewImage({
					current: index,
					urls: image
				})
			},

			// 发送评论
			setChatSave() {
				if (uni.getStorageSync('token')) {
					if (this.content === '') {
						// this.$queue.showToast('评论不能为空！');
						uni.showToast({
							title:this.$t('dt.plk'),
							icon:'none'
						})
						return;
					}

					if (this.$queue.getChatSearchKeys(this.content)) {
						uni.showToast({
							title: this.$t('dt.placont'),//输入内容带有非法关键字请重新输入
							mask: false,
							duration: 1500,
							icon: "none"
						});
						this.$Request.postT('/app/risk/insertRisk?riskType=3&content=' + this.content).then(res => {

						})
						return;
					}


					let userId = this.$queue.getData('userId');
					let data = {
						talkId: this.talkId,
						userId: userId,
						content: this.content,
						byUserId: this.byUserId,
						parentId: this.commentId,
					}
					this.$Request.postJson('/app/gambit/saveComment', data).then(res => {
						if (res.status == 0) {
							let data
							data = {
								nickName: this.$queue.getData('userName'),
								imageUrl: this.$queue.getData('avatar'),
								userId: this.$queue.getData('userId'),
								byNickName: '',
								goodCounts: 0,
								createTime: this.$t('dt.now'),//'刚刚',
								content: this.content,
							}
							this.list.push(data)

							this.content = '';
							this.placeholder = ''

							this.placeholder = this.$t('dt.fbpl')+'...'//发布评论
							// this.getListDetail();
						} else {
							this.$queue.showToast(res.msg);
						}
						this.contentUser = '';
					});

				} else {
					uni.navigateTo({
						url: '/pages/login/login'
					})
				}

			},
			saveLove(talkId) {
				if (uni.getStorageSync('token')) {
					let userId = this.$queue.getData('userId');
					let data = {
						talkId: talkId,
						userId: userId
					}
					this.$Request.postJson('/app/gambit/saveGoodTalk', data).then(res => {
						if (res.status == 0) {
							this.getListDetail();
						} else {
							this.$queue.showToast(res.msg);
						}
					});

				} else {
					uni.navigateTo({
						url: '/pages/login/login'
					})
				}

			},
			getdianzan() {
				uni.showLoading({
					title: this.$t('loadingText.jzz')+'...'//加载中
				});
				let userId = this.$queue.getData('userId');

				let url = '/app/gambit/selectGoodTalkCountByTalkIdList?page=' + this.page + '&size=' + this.size +
					'&talkId=' + this.talkId
				this.$Request.getT(url).then(res => {
					if (res.code === 0) {
						if (this.page === 1 || res.data) {
							this.dianzanlist = [];
						}
						let time = ''
						res.data.content.forEach(d => {
							d.createTime = this.getDateDiff(d.createTime);
							if (d.createTime === time) {
								d.createTime = '';
							} else {
								d.createTimee = d.createTime;
							}

							this.dianzanlist.push(d);
						});

					}
					uni.hideLoading();
				});
			},
			getPingLun() {
				uni.showLoading({
					title: this.$t('loadingText.jzz')+'...'//加载中
				});
				let userId = this.$queue.getData('userId');
				let url = '/app/gambit/selectCommentPageV1?page=' + this.page + '&size=' + this.size +
					'&talkId=' + this.talkId + '&byUserId=' + userId
				if (!userId) {
					url = '/app/gambit/selectCommentPageV1?page=' + this.page + '&size=' + this.size +
						'&talkId=' + this.talkId
				}
				this.$Request.getT(url).then(res => {
					if (res.status === 0) {
						if (this.page === 1 || res.status) {
							this.list = [];
						}
						let time = ''
						res.data.list.forEach(d => {
							d.createTime = this.getDateDiff(d.createTime);
							if (d.createTime === time) {
								d.createTime = '';
							} else {
								d.createTimee = d.createTime;
							}

							this.list.push(d);
						});

					}
					uni.hideLoading();
				});
			},


			getListDetail() {
				uni.showLoading({
					title: this.$t('loadingText.jzz')+'...'//加载中
				});
				let userId = this.$queue.getData('userId') ? this.$queue.getData('userId') : ''
				let lat = uni.getStorageSync('lat')
				let lng = uni.getStorageSync('lng')
				this.$Request.getT('/app/gambit/selectTalkByTalkId?talkId=' + this.talkId + '&byUserId=' + userId +
						'&longitude=' + lng + '&latitude=' + lat)
					.then(
						res => {
							if (res.status == 0) {
								uni.hideLoading();
								if (res.data.activity) {
									this.isActivity = true
								} else {
									this.isActivity = false
								}

								if (res.data.img) {
									res.data.img = res.data.img.split(',');
								}
								
								let time = ''
								res.data.createTime = this.getDateDiff(res.data.createTime);
								if (res.data.createTime === time) {
									res.data.createTime = '';
								} else {
									res.data.createTime = res.data.createTime;
								}
								if (res.data.distance) {
									if (res.data.distance >= 1000) {
										res.data.distance = Number(res.data.distance / 1000).toFixed(2) + 'km'
									} else {
										res.data.distance = Number(res.data.distance).toFixed(2) + 'm'
									}
								} else {
									res.data.distance = '0'
								}
								// 处理点赞大于1万
								if (res.data.goodTalkCount) {
									if (res.data.goodTalkCount >= 10000) {
										res.data.goodTalkCount = Number(res.data.goodTalkCount / 10000).toFixed(0) + 'w'
									} else {
										res.data.goodTalkCount = Number(res.data.goodTalkCount).toFixed(0)
									}
								} else {
									res.data.goodTalkCount = '0'
								}

								this.item = res.data;
								this.order = this.item
								

								if (this.order.activity && this.order.activity.activityDate) {
									this.order.activityDate = this.order.activity.activityDate.substring(0, 16)
								} else {
									this.order.activityDate = ''
								}
							} else {
								uni.navigateBack()
							}
						});
			},
			topScrollTap: function() {
				uni.pageScrollTo({
					scrollTop: 0,
					duration: 300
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
			// 跳转用户主页
			goGuanZhuDetail(userId) {
				if (userId) {
					uni.navigateTo({
						url: '/my/gird/zhuye?userId=' + userId
					});
				}
			},
			input(e) {
				console.log(e.detail.value)
				let value = e.detail.value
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
		onPageScroll: function(e) {
			this.scrollTop = e.scrollTop > 200;
		},
		onReachBottom: function() {
			this.page = this.page + 1;
			this.getPingLun();
		},
		onPullDownRefresh: function() {
			this.page = 0;
			this.getPingLun();
		}
	}
</script>

<style lang="scss">
	page {
		background: #F5F5F5;
	}


	.head {
		width: 100%;
		padding-bottom: 120px;
	}

	.head_box {
		// width: 100%;
		// background: #FFFFFF;
		// padding-top: 20rpx;

	}

	.headTop {
		background: #FFFFFF;
		border-radius: 24rpx;
		padding: 30rpx 0;
		margin: 30rpx;
	}

	.head_left {
		display: flex;
		justify-content: space-between;
		padding: 0 30rpx;
	}

	.head_img image {
		width: 90rpx;
		height: 90rpx;
		border-radius: 100rpx;
	}

	.head_name {
		margin-top: 10rpx;
		font-size: 28rpx;
		color: #000000;
		font-weight: bold;
	}

	.head_data {
		color: #999999;
		font-size: 24rpx;
	}

	.head_conten {
		width: 90%;
		margin: 0 auto;
		letter-spacing: 2rpx;
		font-size: 28rpx;
		margin-top: 20rpx;
		color: #333333;
	}

	.head_image {
		width: 90%;
		margin: 0 auto;
		margin-top: 20rpx;
	}

	.img1 {
		width: 420rpx;
		height: 320rpx;
		border-radius: 15rpx;

		image {
			width: 100%;
			height: 100%;
			border-radius: 15rpx;
		}
	}

	.img2 {
		width: 200rpx;
		height: 202rpx;
		margin-top: 15rpx;
		border-radius: 15rpx;

		image {
			width: 100%;
			height: 100%;
			border-radius: 15rpx;
		}

	}

	// tab  评论 点赞 礼物
	.tabHead {
		background: #FFFFFF;
		border-radius: 24rpx;
		margin: 20rpx 30rpx;
		padding: 20rpx 30rpx;

		.tabbox {
			font-family: PingFang SC;
			font-weight: 500;
			font-size: 26rpx;
			color: #999999;
			position: relative;
			// margin-right: 140rpx;
		}

		.tabAct {
			font-family: PingFang SC;
			font-weight: bold;
			font-size: 28rpx;
			color: #333333;
		}

		.tabname {
			position: relative;
			z-index: 99;
		}

		.tabline {
			position: absolute;
			top: 5rpx;

			image {
				width: 60rpx;
				height: 35rpx;
			}
		}
	}

	//礼物列表样式
	.giftbox {
		display: flex;
		align-items: center;
		margin: 30rpx 0;

		image {
			width: 85rpx;
			height: 114rpx;
		}

		.name {
			font-family: PingFang SC;
			font-weight: 500;
			font-size: 28rpx;
			color: #333333;
		}

		.nametit {
			font-family: PingFang SC;
			font-weight: 500;
			font-size: 26rpx;
			color: #999999;
			margin-top: 6rpx;

			text {
				color: #2F2F2F;
			}
		}

		.data {
			font-family: PingFang SC;
			font-weight: 400;
			font-size: 24rpx;
			color: #999999;
		}
	}

	// 点赞列表样式
	.dzbox {
		display: flex;
		align-items: center;
		margin: 40rpx 0;

		image {
			width: 68rpx;
			height: 68rpx;
			border-radius: 55%;
		}

		.name {
			font-family: PingFang SC;
			font-weight: bold;
			font-size: 28rpx;
			color: #1A1A1A;
		}

		.nametit {
			font-family: PingFang SC;
			font-weight: 400;
			font-size: 24rpx;
			color: #1A1A1A;
		}

		.data {
			font-family: PingFang SC;
			font-weight: 400;
			font-size: 24rpx;
			color: #999999;
		}
	}

	// 评论列表样式
	.plbox {
		margin: 30rpx 0;

		.pltit {
			font-family: PingFang SC;
			font-weight: 500;
			font-size: 24rpx;
			color: #1A1A1A;
			margin-top: 20rpx;
		}
	}

	// /* 分享 评论 点赞 */


	.mk {
		flex: 1;
		text-align: center;
	}

	.mk_image {
		width: 50rpx;
		height: 50rpx;
		margin: 0 auto;
	}

	.mk_image image {
		width: 50rpx;
		height: 50rpx;
	}

	.input-box {
		position: fixed;
		bottom: 0;
		left: 0;
		min-height: 100rpx;
		width: 100%;

		z-index: 999;
		background-color: #FFFFFF;
		padding: 5rpx 5rpx 25rpx;
	}

	.save {
		width: 130rpx;
		text-align: center;
		border-radius: 10rpx;
		height: 70rpx;
		color: #FFFFFF;
		background: #1EB05F;
		margin: 5rpx 10rpx 0;
		line-height: 70rpx;
	}

	.gengduo image {
		width: 16rpx;
		height: 10rpx;
	}
</style>