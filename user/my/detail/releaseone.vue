<template>
	<view class="release">
		<view class="tiits" v-if="tipcont">{{tipcont}}</view>
		<view class="info flex aligin-center justify-center">
			<view class="info-box">
				<view class="padding">
					<!-- 动态内容 -->
					<view class="info-box-contont">
						<textarea @blur="bindTextAreaBlur" v-model="contont" :placeholder="$t('dt.plafb')"
							height="240rpx" :autoHeight="false" placeholder-class="titvlass" />
					</view>
					<!-- 上传图片/视频 -->
					<view class="info-box-uploud flex flex-wrap justify-between">
						<view v-for="(item,index) in uploudList" :key="index"
							class="info-box-uploud-item flex aligin-center justify-center">
							<image v-if="item.type == 1" :src="item.src" mode="aspectFill"></image>
							<video v-else :src="item.src" :controls="false"></video>
							<view class="info-box-uploud-item-close" @click="removeImg(index)">
								<u-icon name="close-circle-fill" color="#FE6D70" size="18"></u-icon>
							</view>
						</view>
						<view @click="openShoeType" class="info-box-uploud-item flex aligin-center justify-center">
							<u-icon name="plus" color="#dddcda" size="18"></u-icon>
						</view>
						<view class="info-box-uploud-item flex aligin-center justify-center"
							style="height: 0;padding: 0;">

						</view>
					</view>
				</view>
				<!-- 地址/关联活动 -->
				<view @click="openMap()" class="info-box-address-l padding-bottom-xs">
					<view class="flex align-center ">
						<image src="../../static/images/jiaoyou/adddt.png" style="width: 26rpx;height:28rpx;"></image>
						<view class="margin-left-xs">{{address?address:$t('dt.xzadd')}}</view>
					</view>
					<image src="../static/right.png" style="width: 14rpx;height: 24rpx;"></image>
				</view>
			</view>
		</view>

		<!-- 发布按钮 -->
		<view class="submitBtn flex align-center justify-center">
			<view @tap="$u.throttle(submited, 500)" class="submitBtn-box flex align-center justify-center">
				{{$t('dt.fabu')}}
			</view>
		</view>

		<!-- 选择上传类型(视频/图片) -->
		<u-action-sheet :actions="listType" :title="title" @select="select" round="24" @close="close"
			:safeAreaInsetBottom="true" :show="show"></u-action-sheet>

		<!-- 隐私弹框  -->
		<u-popup :show="isShowTips" zIndex="99999999" mode="top">
			<view class="tips">
				{{$t('qx.add')}}
			</view>
		</u-popup>

		<u-popup :show="isShowTipsImg" zIndex="99999999" mode="top">
			<view class="tips">
				{{$t('qx.xiangce')}}
			</view>
		</u-popup>
	</view>
</template>

<script>
	import configdata from '@/common/config.js';
	import empty from '@/components/empty.vue'
	import {
		showLoading
	} from '../../common/queue';
	export default {
		components: {
			empty
		},
		data() {
			return {
				shangxianSelect: '否',
				contont: '', //文字内容
				title: '', //选择上传类型
				listType: [{
						name: '', //上传图片
						type: 1,
					},
					{
						name: '', //上传视频
						type: 2
					},
				],
				show: false, //是否显示类型选择
				uploudList: [], //上传资源数组
				type: 0, //上传类型 1:图片 2:视频
				showhd: false, //是否显示活动选择
				list: [], //活动列表
				page: 1,
				limit: 10,
				pages: 1,
				scrollTop: 0,
				activityName: '', //活动名称
				activityId: '', //活动id
				address: '',
				province: '',
				city: '',
				district: '',
				latitude: '',
				longitude: '',
				videoUrl: [], //视频数组
				img: [], //图片
				talkId: '',

				tipcont: '',



				isShowTips: false,
				isShowTipsImg: false,
				createTime: ''

			}
		},
		onLoad(d) {
			uni.setNavigationBarTitle({
				title: this.$t('dt.tit')
			})
			this.listType[0].name = this.$t('dt.image')
			this.listType[1].name = this.$t('dt.video')

			this.title = this.$t('dt.typetit')

			if (d.circleId) {
				this.circleId = d.circleId
				this.circleName = d.circleName
			}
			if (d.talkId) {
				this.talkId = d.talkId
				this.getCont()
			} else {
				this.getAddress()
			}

			//动态发布文字配置
			this.$Request.getT('/app/common/type/1020').then(res => {
				if (res.code == 0) {
					if (res.data && res.data.value) {
						this.tipcont = res.data.value
					}
				}
			});

			// #ifdef MP-WEIXIN
			this.shangxianSelect = this.$queue.getData('shangxianSelect');
			// #endif
			// #ifndef MP-WEIXIN
			this.shangxianSelect = '是';
			// #endif

		},
		onShow() {
			let that = this
			uni.$once('Appaddress', function(data) {
				console.log('监听到事件来自 Appaddress ，携带参数 msg 为：' + data);
				let add = JSON.parse(data.content)
				that.latitude = add.lat
				that.longitude = add.lng
				that.address = add.address
				that.province =add.province
				that.city =add.city
				that.district = add.county
				console.log('结束复制', add)
			})
		},
		methods: {
			bindTextAreaBlur: function(e) {
				console.log(e.detail.value)
			},


			openShoeType() {
				let index = this.uploudList.findIndex(item => item.type != 1)
				let that = this
				// #ifdef APP
				// 在弹出选择弹框之前先判断一下是否获取了相册权限
				const sysInfo = uni.getSystemInfoSync()
				if (sysInfo.osName == 'ios') { //ios

				} else { //安卓
					var Manifest = plus.android.importClass("android.Manifest");
					var MainActivity = plus.android.runtimeMainActivity();
					let flag = MainActivity.checkSelfPermission(Manifest.permission.READ_EXTERNAL_STORAGE)
					console.log(flag); // 查看是否拥有相机权限 -1/0
					if (flag == -1) { //没有授权
						that.isShowTipsImg = true
						plus.android.requestPermissions(['android.permission.READ_EXTERNAL_STORAGE'], (success) => {
							that.isShowTipsImg = false
						}, (err) => {
							that.isShowTipsImg = false
						})
						return
					} else {
						that.isShowTipsImg = false
					}

				}
				// #endif
				if (index != -1) {
					that.listType = [{
						name: that.$t('dt.image'), //'上传图片',
						type: 1,
					}]
				} else {
					that.listType = [{
							name: that.$t('dt.image'), //'上传图片',
							type: 1,
						},
						{
							name: that.$t('dt.video'), //'上传视频',
							type: 2
						},
					]
				}
				that.show = true
			},
			getCont() {
				let data = {
					talkId: this.talkId
				}
				this.$Request.getT('/app/gambit/selectById', data).then(res => {
					if (res.status == 0) {
						this.contont = res.data.content
						let img = []
						if (res.data.img) {
							img = res.data.img.split(',')
						}
						let videoUrl = []
						if (res.data.videoUrl) {
							videoUrl = res.data.videoUrl.split(',')
						}

						let arr = []
						img.map(item => { //图片
							let data = {}
							data.type = 1;
							data.src = item
							arr.push(data)
						})

						videoUrl.map(item => { //视频
							let data = {}
							data.type = 2;
							data.src = item
							arr.push(data)
						})

						this.uploudList = arr
						let index = this.uploudList.findIndex(item => item.type != 1)
						if (index != -1) {
							this.listType = [{
								name: this.$t('dt.image'), //'上传图片',
								type: 1,
							}]
						} else {
							this.listType = [{
									name: this.$t('dt.image'), //'上传图片',
									type: 1,
								},
								{
									name: this.$t('dt.video'), //'上传视频',
									type: 2
								},
							]
						}
						this.circleId = res.data.groupPlanId
						this.circleName = res.data.groupPlanName
						this.createTime = res.data.createTime
						if (res.data.activity && res.data.activity.activityName) {
							this.activityName = res.data.activity.activityName
						}
						this.activityId = res.data.activityId
						this.address = res.data.address
						this.province = res.data.province
						this.city = res.data.city
						this.district = res.data.district
						this.longitude = res.data.longitude
						this.latitude = res.data.latitude

					} else {
						uni.hideLoading();
						this.$queue.showToast(res.msg);
					}
				});
			},
			//发布活动
			submited() {
				if (!this.contont) {
					uni.showToast({
						title: this.$t('dt.sharecont'), //'请输入要分享的内容',
						icon: 'none'
					})
					return
				}
				if (this.$queue.getChatSearchKeys(this.contont)) {
					uni.showToast({
						title: this.$t('dt.placont'), //"输入内容带有非法关键字请重新输入",
						mask: false,
						duration: 1500,
						icon: "none"
					});
					this.$Request.postT('/app/risk/insertRisk?riskType=2&content=' + this.contont).then(res => {})
					return;
				}
				if (this.uploudList.length <= 0) {
					uni.showToast({
						title: this.$t('dt.imgvide'), //'请上传图片或者视频',
						icon: 'none'
					})
					return
				}
				if (!this.latitude || !this.longitude) {
					uni.showToast({
						title: this.$t('dt.plaadd'), //'请选择地址',
						icon: 'none'
					})
					return
				}
				this.uploudList.map(item => {
					if (item.type == 1) { //图片
						this.img.push(item.src)
					} else {
						this.videoUrl.push(item.src)
					}
				})
				uni.showLoading({
					title: this.$t('loadingText.jzz')+'...'//加载中
				})
				let userId = this.$queue.getData('userId');
				let data = {
					userId: userId,
					content: this.contont,
					img: this.img.toString(),
					videoUrl: this.videoUrl.toString(),
					activityId: this.activityId,
					address: this.address,
					province: this.province,
					city: this.city,
					district: this.district,
					longitude: this.longitude,
					latitude: this.latitude,
					groupPlanId: this.circleId,
					groupPlanName: this.circleName,
					createTime: this.createTime
				}
				if (this.talkId) {
					data.talkId = this.talkId
					this.$Request.postJson('/app/gambit/updateTalk', data).then(res => {
						if (res.status == 0) {
							uni.hideLoading();
							// this.$queue.showToast('修改成功');
							uni.showToast({
								title:this.$t('dt.updete'),
								icon:'none'
							})
							setTimeout(d => {
								uni.redirectTo({
									url: '/my/detail/dongtai'
								})
							}, 1000)
						} else {
							uni.hideLoading();
							this.$queue.showToast(res.msg);
						}
						this.img = []
						this.videoUrl = []
					});
				} else {

					this.$Request.postJson('/app/gambit/saveTalk', data).then(res => {
						if (res.status == 0) {
							uni.hideLoading();
							// this.$queue.showToast('发布成功');
							uni.showToast({
								title:this.$t('dt.fbok'),
								icon:'none'
							})
							setTimeout(d => {
								uni.redirectTo({
									url: '/my/detail/dongtai'
								})
							}, 1000)
						} else {
							uni.hideLoading();
							this.$queue.showToast(res.msg);
						}
						this.img = []
						this.videoUrl = []
					});
				}

			},
			//打开地图选择位置
			openMap() {
				let that = this
				// #ifdef APP
				// 在弹出选择弹框之前先判断一下是否获取了相册权限
				const sysInfo = uni.getSystemInfoSync()
				if (sysInfo.osName == 'ios') { //ios

				} else { //安卓
					var Manifest = plus.android.importClass("android.Manifest");
					var MainActivity = plus.android.runtimeMainActivity();
					let flag = MainActivity.checkSelfPermission(Manifest.permission.ACCESS_FINE_LOCATION)
					console.log(flag); // 查看是否拥有相机权限 -1/0
					if (flag == -1) { //没有授权
						that.isShowTips = true
						plus.android.requestPermissions(['android.permission.ACCESS_FINE_LOCATION'], (success) => {
							that.isShowTips = false
						}, (err) => {
							that.isShowTips = false
						})
						return
					} else {
						that.isShowTips = false
					}

				}
				// #endif
				that.$Request.getT('/app/common/type/918').then(res => { //更新地图1手动 2自动  
					if (res.code == 0) {
						if (res.data && res.data.value == 1) {
							uni.navigateTo({
								url: '/pages/index/webView?url=http://192.168.0.134:8080/my/address/addy'
							});
							return
							// #ifdef APP
							uni.navigateTo({
								url: '/pages/index/webView?url=http://192.168.0.134:8080/my/address/addy'
							});
							// #endif
							// #ifdef H5
							uni.chooseLocation({
								success(ret) {
									
									let data = {
										lat: ret.latitude,
										lng: ret.longitude,
									}
									that.$Request.get('/app/Login/selectAddress', data).then(res => {
										if (res.code == 0) {
											that.latitude = ret.latitude
											that.longitude = ret.longitude
											that.address = ret.name
											that.province = res.data.addressComponent.province
											that.city = res.data.addressComponent.city
											that.district = res.data.addressComponent.county
										} else {
											uni.showToast({
												title: res.msg,
												icon: 'none'
											})
										}
									})
								},
								fail() {
									uni.showToast({
										title: that.$t('dt.adderr'),//拉起地图失败
										icon: 'none'
									})
								}
							})
							// #endif
							
						} else {
							uni.getLocation({
								type: 'wgs84',
								geocode: true, //设置该参数为true可直接获取经纬度及城市信息
								success(ret) {
									console.log(ret, '11111111')
									that.getLatAndLngAddress(ret.latitude, ret.longitude)
								},
								fail(err) {
									uni.showToast({
										title: that.$t('dt.adderrs'),//获取位置失败
										icon: 'none'
									})
								}
							})
						}
					}
				});


			},
			//选择活动
			goDetail(item) {
				this.activityName = item.activity.activityName
				this.activityId = item.activityId
				this.showhd = false
			},
			upper: function(e) {
				this.page = 1
				this.gethuodong()

			},
			lower: function(e) {
				// console.log(e)
				if (this.pages > this.page) {
					this.page = this.page + 1;
					this.gethuodong()
				}
			},
			
			//获取活动列表
			gethuodong(type) {
				this.$Request.get("/app/activityApply/selectActivityApplyList", {
					page: this.page,
					limit: this.limit,
					userId: uni.getStorageSync('userId'),
					status: 10
				}).then(res => {
					if (res.code == 0) {
						uni.hideLoading()
						if (res.data.list.length != 0) {
							this.pages = res.data.totalPage
							if (this.page == 1) {
								this.list = res.data.list

							} else {
								this.list = [...this.list, ...res.data.list]
							}

						} else {
							uni.showToast({
								title: this.$t('empty.zwhd'),//暂无活动
								icon: 'none'
							})
						}
					}

				});
			},
			openShoe() {
				// this.$queue.showLoading('加载中...')
				uni.showLoading({
					title:this.$t('loadingText.jzz')
				})
				this.page = 1
				this.gethuodong(true)
				this.showhd = true
			},
			//获取当前位置
			getAddress() {
				let that = this
				// #ifdef APP
				// 在弹出选择弹框之前先判断一下是否获取了相册权限
				const sysInfo = uni.getSystemInfoSync()
				if (sysInfo.osName == 'ios') { //ios

				} else { //安卓
					var Manifest = plus.android.importClass("android.Manifest");
					var MainActivity = plus.android.runtimeMainActivity();
					let flag = MainActivity.checkSelfPermission(Manifest.permission.ACCESS_FINE_LOCATION)
					console.log(flag); // 查看是否拥有相机权限 -1/0
					if (flag == -1) { //没有授权
						that.isShowTips = true
						plus.android.requestPermissions(['android.permission.ACCESS_FINE_LOCATION'], (success) => {
							that.isShowTips = false
						}, (err) => {
							that.isShowTips = false
						})
						return
					} else {
						that.isShowTips = false
					}

				}
				// #endif
				uni.getLocation({
					success(ret) {
						that.getLatAndLngAddress(ret.latitude, ret.longitude)
					},
					fail(err) {
						uni.showToast({
							title: that.$t('dt.adderrs'),//获取位置失败
							icon: 'none'
						})
					}
				})
			},
			//根据经纬度获取地址
			getLatAndLngAddress(lat, lng) {
				let data = {
					lat: lat,
					lng: lng,
				}
				this.$Request.get('/app/Login/selectAddress', data).then(res => {
					if (res.code == 0) {
						this.latitude = lat
						this.longitude = lng
						this.address = res.data.addressComponent.address
						this.province = res.data.addressComponent.province
						this.city = res.data.addressComponent.city
						this.district = res.data.addressComponent.county
					} else {
						uni.showToast({
							title: res.msg,
							icon: 'none'
						})
					}
				})
			},
			//移除上传
			removeImg(index) {
				this.uploudList.splice(index, 1)
			},
			/**
			 * @param {Object} type 类型 1:图片 2:视频
			 * 上传资源
			 */
			uploudRes(type) {
				let that = this

				if (type == 1) { //图片
					uni.chooseImage({
						count: 8,
						// sourceType: ['album', 'camera'],
						sourceType: ['album'],
						success: res => {
							for (let i = 0; i < res.tempFilePaths.length; i++) {
								uni.showLoading({
									title: that.$t('loadingText.scz')//'上传中'
								});
								uni.uploadFile({ // 上传接口
									// url: this.config("APIHOST1") + '/alioss/uploads', //真实的接口地址
									url: 'https://wap.mianyazuju.com/sqx_fast/alioss/uploads',
									filePath: res.tempFilePaths[i],
									name: 'file',
									success: (uploadFileRes) => {
										uni.hideLoading();
										let url = JSON.parse(uploadFileRes.data)
										if (url.code == 0) {
											let arr = []
											let data = {
												src: url.data,
												index: i,
												type: 1
											}
											arr.push(data)
											arr.sort((a, b) => a.index - b.index);
											that.uploudList = [...that.uploudList, ...arr]
										} else {
											uni.showToast({
												title: url.msg,
												icon: 'none'
											})
										}

									}
								});
							}
						}
					})
				} else { //视频
					uni.chooseVideo({
						count: 1,
						// sourceType: ['album', 'camera'],
						sourceType: ['album'],
						success: res => {
							console.log(res)
							// for (let i = 0; i < res.tempFilePath.length; i++) {
							uni.showLoading({
								title: that.$t('loadingText.scz')//'上传中'
							});
							uni.uploadFile({ // 上传接口
								// url: that.config("APIHOST1") + '/alioss/uploads', //真实的接口地址
								url: 'https://wap.mianyazuju.com/sqx_fast/alioss/uploads',
								filePath: res.tempFilePath,
								name: 'file',
								success: (uploadFileRes) => {
									uni.hideLoading();
									let url = JSON.parse(uploadFileRes.data)
									that.ysVider(url.data)
									if (url.code == 0) {
										let data = {
											src: url.data,
											type: 2
										}
										that.uploudList.push(data)
									} else {
										uni.showToast({
											title: url.msg,
											icon: 'none'
										})
									}

								}
							});
							// }
						}
					})
				}

			},
			ysVider(tempFilePath) {
				wx.compressVideo({
					bitrate: 720,
					fps: 60,
					quality: 'medium',
					resolution: 1,
					src: tempFilePath,
					success(comRes) {
						console.log("comRes=-==", comRes)
						
					},
					fail(comErr) {
						// that.setUpload(2)
						console.log("comErr=-==", comErr)
					}
				})
			},
			select(e) {
				console.log(e)
				this.uploudRes(e.type)
			},
			//关闭选择
			close() {
				this.show = false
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
			}
		}
	}
</script>

<style lang="scss">
	page {
		background: #EAF0F8;
	}

	.tips {
		width: 100%;
		padding: 30rpx;
		font-size: 26rpx;
		color: #333333;
		position: fixed;
		top: 30rpx;
		left: 0;
		z-index: 99999 !important;
		background-color: #ffffff;
	}

	.tiits {
		font-family: PingFang SC;
		font-weight: 500;
		font-size: 24rpx;
		color: #1EB05F;
		width: 686rpx;
		margin: 30rpx auto 0;
	}

	.info {
		width: 100%;
		height: auto;
		margin-top: 20rpx;


		.info-box {
			width: 686rpx;
			height: 100%;
			background-color: #ffffff;
			border-radius: 16rpx;
			// padding: 30rpx 30rpx 15rpx 30rpx;

		}

		.info-box-contont {
			width: 100%;
		}

		.info-box-uploud {
			width: 100%;
		}

		.info-box-uploud-item {
			background-color: #f1f0ee;
			width: calc(100% / 3 - 20rpx);
			height: 200rpx;
			border-radius: 16rpx;
			margin-top: 20rpx;
			position: relative;
			padding: 20rpx;

			image {
				width: 100%;
				height: 100%;
				border-radius: 16rpx;
			}

			video {
				width: 100%;
				height: 100%;
				border-radius: 16rpx;
			}

			.info-box-uploud-item-close {
				position: absolute;
				right: -10rpx;
				top: -10rpx;
			}
		}


		.info-box-address-l {
			border-top: 1px solid #F2F2F2;
			padding: 20rpx 30rpx;
			width: 100%;
			display: flex;
			align-items: center;
			justify-content: space-between;
		}



	}

	.submitBtn {
		width: 100%;
		height: 88rpx;
		margin-top: 100rpx;

		.submitBtn-box {
			width: 686rpx;
			height: 100%;

			background: linear-gradient(111deg, #FE6D70 0%, #FC8C80 100%);
			border-radius: 50rpx;
			color: #ffffff;
			font-weight: bold;
		}
	}

	.titvlass {
		font-size: 26rpx;
	}
</style>