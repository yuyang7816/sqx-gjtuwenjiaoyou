<template>
	<view class="content" v-if="shangxianSelect=='是'">
		<!-- <view class="mytab">
			<me-tabs v-model="tabIndex" nameKey='title' :linewidth="30" :height="90" :tabs="tabs"
				@change="tabChange"></me-tabs>
		</view> -->

		<view class="part2" v-if="list.length > 0">
			<Head :list="list" @click="clickItem" :className="false" :popupt="false" :currents="4"></Head>
		</view>
		<!-- 	<view class="part3" v-if="shangxianSelect != '否'" @click="bindfb">
			<image src="../../static/images/my/dtfb.png"></image>
		</view> -->

		<!-- 加载更多提示 -->
		<view class="s-col is-col-24" v-if="list.length > 0">
			<load-more :status="loadingType" :contentText="contentText"></load-more>
		</view>
		<!-- 加载更多提示 -->
		<empty v-if="list.length === 0" content="暂无数据" show="false"></empty>
		<!-- modal弹窗 -->
		<u-modal v-model="meShowModel" :content="meContent" :title="meTitle" :show-cancel-button='meShowCancel'
			@cancel="meHandleClose" @confirm="meHandleBtn" :confirm-text='meConfirmText'
			:cancel-text='meCancelText'></u-modal>


		<tki-qrcode ref="qrcode" :val="urls" :size="200" background="#FFFFFF" foreground="#000000" pdground="#000000"
			:onval="true" :loadMake="true" @result="qrR" :show="false"></tki-qrcode>
		<view class="cu-modal" :class="modalName == 'Image' ? 'show' : ''" @tap="hideModal">
			<view class="cu-dialog" v-if="imgSrc && erweimapath && haibaoShow" @tap="hideModal">
				<view class="bg-img">
					<wmPoster @success="posterSuccess" :imgSrc="imgSrc" :avatar="order.imageUrl" :sex="order.sex"
						:age="order.age" :isActivity="isActivity" :userName="order.nickName" :hdAdd="order.address"
						:hdTime="order.activityDate" :Referrer="'我的邀请码:'+invitationCode" :QrSrc="erweimapath"
						:Title="order.content" :LineType="false"></wmPoster>
				</view>
			</view>
		</view>

	</view>
</template>

<script>
	import Head from '../../components/Head.vue'
	import empty from '../../components/empty.vue'
	import meTabs from "@/components/me-tabs/me-tab.vue";
	import wmPoster from '@/components/wm-poster/wm-posterhd.vue';
	import configdata from '@/common/config.js';
	export default {
		components: {
			empty,
			Head,
			meTabs,
			wmPoster
		},
		data() {
			return {
				//弹窗
				meShowModel: false, //是否显示弹框
				meShowCancel: true, //是否显示取消按钮
				meTitle: '提示', //弹框标题
				meContent: '', //弹框内容
				meConfirmText: '确认', //确认按钮的文字
				meCancelText: '取消', //关闭按钮的文字
				meIndex: '', //弹窗的key
				talkId: '',
				shangxianSelect: '否',
				renzheng: 0,
				tabIndex: 0,
				tabBars: [{
						name: '全部',
						id: 'hot',
						state: '-1'
					},
					{
						name: '我的关注',
						id: 'yule',
						state: '1'
					}
				],
				gambitId: 0,
				title: '',
				content: '',
				contentImg: '',
				list: [],
				followUserId: 0,
				isEnable: '否',
				scrollTop: false,
				page: 0,
				size: 10,
				loadingType: 0,
				scrollTop: false,
				contentText: {
					contentdown: '上拉显示更多',
					contentrefresh: '正在加载...',
					contentnomore: '没有更多数据了'
				},
				tabs: [{
					title: '全部',
					status: 0
				}, {
					title: '审核中',
					status: 1
				}, {
					title: '已发布',
					status: 2
				}, {
					title: '已拒绝',
					status: 3
				}],
				status: 0,
				pagess: 0,

				urls: '',
				haibaoImg: null,
				haibaoShow: false,
				erweimapath: '',
				modalName: '',
				order: {},
				imgSrc: '',
				invitationCode: '',
				isActivity: false,
				tuiguang: '',
				bgImg: '',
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
					path: '/pages/haodian/index?invitation=' + this
						.invitationCode, //这是为了传参   onload(data){let id=data.id;} 
					title: this.tuiguang,
					imageUrl: this.bgImg
				}
			}

		},
		onLoad(d) {
			// #ifdef MP-WEIXIN
			if (d.scene) {
				const scene = decodeURIComponent(d.scene);
				this.$queue.setData('inviterCode', scene.split(',')[0]);
			}
			// #endif

			// #ifdef MP-WEIXIN
			this.shangxianSelect = this.$queue.getData('shangxianSelect');
			// #endif
			// #ifndef MP-WEIXIN
			this.shangxianSelect = '是';
			// #endif
			if (this.shangxianSelect == '是') {
				uni.setNavigationBarTitle({
					title: '动态管理'
				})
			} else {
				uni.setNavigationBarTitle({
					title: '隐私协议'
				})
			}
			let a = this.$queue.getData("isEnable")
			if (a) {
				this.isEnable = a;
			}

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
		},
		onShow() {
			this.invitationCode = uni.getStorageSync('invitationCode')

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

			this.page = 0;
			uni.showLoading({
				title: '加载中...'
			});
			this.getList();
			this.getRenZheng();
		},
		onPageScroll: function(e) {
			this.scrollTop = e.scrollTop > 200;
		},
		methods: {

			// 切换菜单
			tabChange(e) {
				// this.goods = []; // 置空列表,显示加载进度条
				console.log(e)
				this.page = 0;
				this.status = e
				this.getList()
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
			//确认
			meHandleBtn() {
				let that = this
				if (this.meIndex == 'm1') {

				}
				if (this.meIndex == 'm2') {
					uni.navigateTo({
						url: "/my/renzheng/index"
					});
				}
			},
			deleteSave(talkId) {
				let that = this;
				// this.meShowModel = true
				// this.meTitle = '删除提示'
				// this.meContent = '您确认要删除当前动态吗？'
				// this.meIndex = 'm1'
				// this.talkId = talkId
				uni.showModal({
					title: '删除提示',
					content: '您确认要删除当前动态吗？',
					success: function(res) {
						if (res.confirm) {
							that.$queue.showLoading('删除中...');
							that.$Request.postT('/app/gambit/deleteTalk?talkId=' + talkId).then(res => {
								if (res.status == 0) {
									uni.hideLoading();
									that.page = 0;
									that.getList();
								} else {
									uni.hideLoading();
									that.$queue.showToast(res.msg);
								}
							});
						} else if (res.cancel) {
							console.log('用户点击取消');
						}
					}
				});
			},
			topScrollTap: function() {
				uni.pageScrollTo({
					scrollTop: 0,
					duration: 300
				});
			},
			tabClick(e) {
				this.tabIndex = e;
				this.page = 0;
				this.getList();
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
							.invitationCode + '&talkId=' + that.list[options.id].talkId,
						success: (res2) => {
							console.log(res2)
							that.erweimapath = res2.tempFilePath
						},
						fail: err => {
							console.log(err)
							uni.hideLoading();
							uni.showToast({
								title: '海报制作失败，图片下载失败',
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
					console.log(options.id, '99')
					this.goNavs(options.id)

				}else if (options.index == 18) { //跳转圈子
					console.log(options.id, '99')
					uni.navigateTo({
						url:'/my/circle/detail?circleId='+this.list[options.id].groupPlanId
					})

				}
			},
			//联系ta
			goChat(byUserId, userName) {
				if (uni.getStorageSync('token')) {
					let userId = uni.getStorageSync('userId')
					this.$Request.postJson("/app/chat/insertChatConversation", {
						focusedUserId: byUserId,
						userId: userId
					}).then(res => {
						if (res.code == 0) {
							uni.navigateTo({
								url: '/pages/msg/chat?chatConversationId=' + res.data.chatConversationId +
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
					this.$queue.showLoading('海报生成中...');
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
						// this.page = 0
						// this.getList('')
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
						// this.page = 0;
						// this.getList('');
						if (item.goodTalkByUserCount == 1) {
							item.goodTalkByUserCount = 0
							item.goodTalkCount-=1
						} else {
							item.goodTalkByUserCount = 1
							item.goodTalkCount+=1
						}

					} else {
						this.$queue.showToast(res.msg);
					}
				});
			},
			showModal() {
				this.showShare = false
				if (!this.haibaoImg) {
					this.haibaoShow = true;
					this.$queue.showLoading('海报生成中...');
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
			//统一登录跳转
			goLoginInfo() {
				uni.navigateTo({
					url: '/pages/login/login'
				});
			},
			saveLove(talkId) {
				// if (this.renzheng != 2) {
				// 	this.meShowModel = true
				// 	this.meTitle = '温馨提示'
				// 	this.meContent = '您还未认证遛狗官,请先认证'
				// 	this.meIndex = 'm2'
				// 	return;
				// }
				let userId = this.$queue.getData('userId');
				let data = {
					talkId: talkId,
					userId: userId
				}
				this.$Request.postJson('/app/gambit/saveGoodTalk', data).then(res => {
					if (res.status == 0) {
						this.page = 0;
						this.getList();
					} else {
						this.$queue.showToast(res.msg);
					}
				});
			},
			getList() {
				this.loadingType = 1;
				let userId = this.$queue.getData('userId');
				this.$Request.getT('/app/gambit/selectTalkPage?page=' + this.page + '&size=' + this.size +
					'&followUserId=' + 0 + '&goodUserId=' + userId + '&byUserId=' + userId).then(res => {
					uni.hideLoading();
					uni.stopPullDownRefresh()
					if (res.status == 0) {
						this.pagess = res.data.page.pages
						if (this.page == 0 || res.status) {
							this.list = [];
						}
						var time = '';
						res.data.list.forEach(d => {
							d.createTime = this.getDateDiff(d.createTime);
							if (d.createTime === time) {
								d.createTime = '';
							} else {
								time = d.createTime;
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
							this.list.push(d);
						})
						if (res.data.list.length === this.size) {
							this.loadingType = 0;
						} else {
							this.loadingType = 3;
						}
					} else {
						this.loadingType = 2;
					}

				});
			},
			bindfb() {
				let token = this.$queue.getData('token');
				if (token) {
					// if (this.renzheng != 2) {
					// 	this.meShowModel = true
					// 	this.meTitle = '温馨提示'
					// 	this.meContent = '您还未认证遛狗官,请先认证'
					// 	this.meIndex = 'm2'
					// 	this.maskcloseAble = false
					// 	return;
					// }
					uni.navigateTo({
						url: '/my/detail/releaseone'
					})
				} else {
					this.goLoginInfo();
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
				} else if (diffHour > 1) { //小时
					result = parseInt(diffHour) + "小时前发布";
				} else if (diffMinute > 1) { //分钟
					result = parseInt(diffMinute) + "分钟前发布";
				} else {
					result = "刚刚发布";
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
		onReachBottom: function() {
			if (this.page < this.pagess) {
				this.page = this.page + 1;
				this.getList();
			}

		},
		onPullDownRefresh: function() {
			this.page = 0;
			this.getList();
		}
	}
</script>

<style lang="less">
	// @import '../../static/less/index.less';
	// @import '../../../static/css/index.css';

	.content {
		width: 100%;
	}

	.part3 {
		position: fixed;
		bottom: 150rpx;
		right: 10rpx;
		z-index: 999;
	}

	.part3 image {
		width: 220rpx;
		height: 220rpx;
	}

	.mytab {
		position: fixed;
		/* #ifndef H5 */
		top: 0;
		/* #endif */
		/* #ifdef H5 */
		top: 85upx;
		/* #endif */
		left: 0;
		right: 0;
		z-index: 999;
		background: #FFFFFF;
		padding: 0 30rpx;
	}

	.part2 {
		margin-top: 30upx;
	}
</style>