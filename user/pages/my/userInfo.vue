<template>
	<view style="padding-bottom: 60rpx;">
		<view class="box">

			<!-- 	<view class="zhuy1" @click="goguanzhu">
				<image src="../../static/images/my/zhuyes.png" style="width: 128rpx;height: 56rpx;"></image>
			</view> -->
			<view class="flex align-center justify-center" style="position: relative;">
				<image :src="avatar?avatar:'../../static/logo.png'"
					style="width: 239rpx;height:239rpx;border-radius: 50%;"></image>
				<view class="phtone" @click="showAvatr = true">
					<image src="../../static/images/my/avater.png" style="width: 76rpx;height: 76rpx;"></image>
				</view>

			</view>

			<view style="padding:25rpx 0">
				<view class="name">{{$t('user.nc')}}</view>
				<view class="from-item flex align-center ">
					<u--input :placeholder="$t('user.planc')" type="nickname" border="none"
						v-model="userName"></u--input>
				</view>
			</view>
			<view>
				<view class="name">{{$t('user.sex')}}</view>
				<view class="flex align-center from-item" @click="subSex">
					<!-- <image @click="subSex(1)"
						:src="sexs==$t('user.man')?'../../static/images/my/manS.png':'../../static/images/my/man.png'"
						style="width: 220rpx;height: 100rpx" mode=""></image>
					<image @click="subSex(2)"
						:src="sexs==$t('user.woman')?'../../static/images/my/womanS.png':'../../static/images/my/woman.png'"
						style="width: 220rpx;height: 100rpx;margin-left: 20rpx" mode=""></image> -->
					<view v-if="sexs">{{sexs}}</view>
					<view v-else>{{$t('user.plasex')}}</view>
				</view>
			</view>

			<view style="padding:25rpx 0">
				<view class="name">{{$t('user.sr')}}</view>
				<view class="from-item flex align-center " @click="showbrith = true">
					<view v-if="birthday">{{birthday}}</view>
					<view v-else>{{$t('user.plasr')}}</view>
				</view>
			</view>
			<view style="padding:25rpx 0">
				<view class="name">{{$t('user.height')}}(cm)</view>
				<view class="from-item flex align-center ">
					<u--input :placeholder="$t('user.plaheight')" border="none" type="number"
						v-model="height"></u--input>
				</view>
			</view>
			<view style="padding:25rpx 0">
				<view class="name">{{$t('user.weight')}}(kg)</view>
				<view class="from-item flex align-center ">
					<u--input :placeholder="$t('user.plaweight')" border="none" type="number"
						v-model="weight"></u--input>
				</view>
			</view>

			<view v-if="phone" style=";padding:25rpx 0">
				<view class="name">{{$t('user.phone')}}</view>
				<view class="from-item flex align-center ">
					<u--input :placeholder="$t('user.plaphone')" border="none" :readonly="true"
						v-model="phone"></u--input>
				</view>
			</view>

			<view class="" style="border-bottom:1rpx solid #F2F2F2;padding:25rpx 0 0 0">
				<view class="name">{{$t('user.qm')}}</view>
				<view class="margin-top-sm"
					style="border: 1px solid #E6E6E6;border-radius: 18rpx;padding: 20rpx 30rpx;">
					<u--textarea v-model="content" :maxlength="-1" :autoHeight="false" :placeholder="$t('user.plaqm')"
						:height="100" border="none"></u--textarea>
				</view>
			</view>


			<view class="" style="padding:25rpx 0">
				<view class="name margin-bottom-sm">{{$t('user.xc')}}</view>
				<view class="flex align-center justify-between flex-wrap">
					<view v-for="(item,index) in photos" :key="index" class="margin-top-xs "
						style="position: relative;">
						<image :src="item" mode="aspectFill"
							style="width: 190rpx;height: 190rpx;border-radius: 8rpx;margin-right:11rpx">
						</image>
						<view style="position: absolute;top: -10rpx;right: -10rpx;z-index: 999;"
							@click="detePhone(index)">
							<u-icon name="close-circle" color="#000" size="24"></u-icon>
						</view>
					</view>
					<view class="flex align-center justify-center"
						style="width: 190rpx;height: 190rpx;border-radius: 8rpx;border: 1px solid #EEEEEE;"
						@click="addImage(1)" v-if="photos.length<=5">
						<u-icon name="camera" color="#000" size="38"></u-icon>
					</view>
					<view class="" style="width: 190rpx;height: 0;"></view>
				</view>
			</view>
			<view class="" style="padding:25rpx 0">
				<view class="name margin-bottom-sm">{{$t('user.yyjs')}}</view>
				<view class="flex align-center justify-between flex-wrap">
					<view class="flex justify-between" v-if="status == 2">
						<view class="u-rela" @click="playVoice">
							<image v-if="isPlay" src="../../static/jc-record/stop1.png"
								style="width: 58rpx;height: 58rpx;">
							</image>
							<image v-else src="../../static/jc-record/play1.png" style="width: 58rpx;height: 58rpx;">
							</image>
							<image src="../../static/jc-record/yinpin.png"
								style="width: 185rpx;height: 58rpx;padding: 0 15rpx;">
							</image>
							<view>{{recordLength?recordLength+'S':$t('user.wz')}}</view>
						</view>
						<u-icon name="close" color="#000" size="20" @click="clearAudio()"></u-icon>
					</view>
					<jsfun-record :maxTime="60" :minTime="5" @okClick="saveRecord" @okClickdata="okClickdata"
						@start='select' v-if="status == 1">
						<view class="flex align-center justify-center"
							style="width: 190rpx;height: 190rpx;border-radius: 8rpx;border: 1px solid #EEEEEE;">
							<view class="text-center">
								<image src="../../static/images/jiaoyou/lvyun.png" style="width: 39rpx;height:53rpx;">
								</image>
								<view style="color: #999999;" class="text-sm margin-top-xs">{{$t('user.lz')}}</view>
							</view>
						</view>
					</jsfun-record>
					<view class="" style="width: 190rpx;height: 0;"></view>
				</view>


			</view>

		</view>

		<view class="btn" @click="updeteUsInfo()">{{$t('user.save')}}</view>

		<!-- 隐私弹框  -->
		<u-popup :show="isShowTips" zIndex="99999999" mode="top">
			<view class="tips">
				{{$t('qx.userxc')}}
			</view>
		</u-popup>
		<!-- 性别选择 -->
		<u-picker :show="showsex" :columns="columnsex" keyName="label" @confirm="confirmSex" @cancel="showsex = false"
			:cancelText="$t('index.qx')" :confirmText="$t('index.sure')"></u-picker>
		<!-- 生日选择 -->
		<u-datetime-picker :show="showbrith" v-model="value1" mode="date" :minDate="300" @close="close1"
			@cancel="close1" :closeOnClickOverlay="true" @confirm="confirmbrith" :cancelText="$t('index.qx')"
			:confirmText="$t('index.sure')"></u-datetime-picker>

		<!-- 操作菜单 -->
		<u-action-sheet :actions="list" :show="showAvatr" :closeOnClickOverlay="true" :closeOnClickAction="true"
			:cancelText="$t('index.qx')" @select="uploadImg" @close="showAvatr = false"></u-action-sheet>
	</view>
</template>

<script>
	var innerAudioContext; //播放
	import configdata from '@/common/config.js';
	import jsfunRecord from '@/components/jc-record/jc-record.vue'
	export default {
		components: {
			jsfunRecord
		},
		data() {
			return {
				avatar: '',
				phone: '',
				age: '',
				showsex: false,
				columnsex: [
					[{
						id: 1,
						label: '' //男
					}, {
						id: 2,
						label: '' //女
					}]
				],
				sex: '',
				sexs: '',
				birthday: '',
				userName: '',
				photo: '',
				content: '',
				photos: [],
				showbrith: false,
				value1: Number(new Date()),
				height: '', //身高
				weight: '', //体重

				swiperList: '',
				swiperLists: [],
				isSex: false,
				isShowTips: false,

				status: 1,
				//录音相关参数
				// #ifndef H5
				//H5不能录音
				RECORDER: uni.getRecorderManager(),
				// #endif
				recording: false,
				willStop: false,
				recordLength: 0, //录音时长
				id: '',
				AUDIO: uni.createInnerAudioContext(),
				isPlay: false,
				voiceIntroduce: '',
				sec: '',
				showAvatr: false,
				list: [{
						name: '', //查看头像
						id: 1
					},
					{
						name: '', //从相册选择图片
						id: 2
					}
				],

			}
		},
		onLoad() {
			uni.setNavigationBarTitle({
				title: this.$t('user.title')
			})
			this.columnsex[0][0].label = this.$t('user.man');
			this.columnsex[0][1].label = this.$t('user.woman');

			this.list[0].name = this.$t('user.cktx');
			this.list[1].name = this.$t('user.chageImg');
			this.getUserInfo()

			//语音自然播放结束
			this.AUDIO.onEnded((res) => {
				this.isPlay = !this.isPlay;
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
		methods: {

			playVoice() {
				console.log(this.isPlay)
				this.AUDIO.src = this.voiceIntroduce;
				if (this.isPlay) {
					this.AUDIO.stop();
				} else {
					this.AUDIO.play();
				}
				this.isPlay = !this.isPlay;
			},
			okClickdata(data) {
				let sec = data % 60;
				// #ifdef H5
				this.sec = data
				this.recordLength = data
				// #endif
			},
			saveRecord(recordPath) {
				uni.showLoading({
					title: this.$t('loadingText.scz') + '...' //录音上传中
				})
				let that = this
				uni.uploadFile({
					// url: this.config("APIHOST1") + '/alioss/uploadMusic', //仅为示例，非真实的接口地址
					url: 'https://spjygj.xianmxkj.com/sqx_fast/alioss/uploadMusic',
					// #ifdef H5
					file: recordPath,
					// #endif
					// #ifndef H5
					filePath: recordPath,
					// #endif
					name: 'file',
					success: (uploadFileRes) => {
						that.voiceIntroduce = JSON.parse(uploadFileRes.data).data.url
						// #ifndef H5
						that.sec = JSON.parse(uploadFileRes.data).data.sec
						that.recordLength = JSON.parse(uploadFileRes.data).data.sec
						// #endif
						uni.hideLoading()
					},
					fail: (err) => {
						console.log(err)
						uni.hideLoading()
					}
				});
			},
			select(e) {
				this.status = e
			},
			// 清除录音
			clearAudio() {
				this.status = 1
				this.recordLength = 0
				this.form.voiceIntroduce = ''
			},
			confirmSex(e) {
				console.log(e)
				this.sex = e.value[0].id
				this.sexs = e.value[0].label
				this.showsex = false
			},
			subSex() {
				let that = this
				if (!that.isSex) {
					uni.showModal({
						title: that.$t('modalTitle.wxts'),
						content: that.$t('user.sextip'),
						cancelText: that.$t('index.qx'),
						confirmText: that.$t('index.sure'),
						complete(ret) {
							if (ret.confirm) {
								that.showsex = true
							}
						}
					})
				} else {
					uni.showToast({
						title: that.$t('user.sexpla'), //性别已设置，无法修改
						icon: 'none',
						duration: 3000
					})
				}
			},

			goguanzhu() {
				let userId = uni.getStorageSync('userId')
				uni.navigateTo({
					url: '/my/gird/zhuye?userId=' + userId
				})
			},
			//微信填写能力获取头像
			//审核发送的消息
			async auditContent(content) {
				let data = {
					content
				};
				let result = await this.$Request.post('/app/user/auditContent', data);
				if (result.code === 0) {
					return true; // 审核成功，返回true
				} else if (result.code === 501) {
					this.clear()
					// this.$queue.showToast('你的昵称不合格，请重新设置');
					uni.showToast({
						title: this.$t('user.ncbhg')
					})
					return false; // 审核失败，返回false
				} else {
					uni.showToast({
						title: result.msg,
						icon: 'none'
					});
					return false; // 审核失败，返回false
				}
			},
			async updeteUsInfo() {
				if (!this.avatar) {
					uni.showToast({
						title: this.$t('user.platx'), //请设置你的头像
						icon: "none"
					})
					return;
				}
				//调用接口判断发送的内容是否违规
				let result = await this.auditContent(this.userName); // 需要传入实际的内容参数
				if (result === false) {
					return; // 停止执行 sendMessage 方法的剩余部分
				}
				if (!this.sex) {
					uni.showToast({
						title: this.$t('user.plasex'), //请设置你的性别
						icon: "none"
					})
					return;
				}
				if (!this.birthday) {
					uni.showToast({
						title: this.$t('user.plasr'), //请选择生日
						icon: "none"
					})
					return;
				}

				if (!this.height) {
					uni.showToast({
						title: this.$t('user.plaheight'), //请输入身高
						icon: "none"
					})
					return;
				}
				if (!this.weight) {
					uni.showToast({
						title: this.$t('user.plaweight'), //请输入体重
						icon: "none"
					})
					return;
				}
				// if (!this.phone) {
				// 	uni.showToast({
				// 		title: this.$t('user.plaphone'),//请设置你的联系电话
				// 		icon: "none"
				// 	})
				// 	return;
				// }

				this.photo = this.photos
				this.photo = this.photo.toString()
				this.swiperList = this.swiperLists
				this.swiperList = this.swiperList.toString()
				this.$Request.postJson("/app/user/updateUser", {
					userName: this.userName,
					avatar: this.avatar,
					phone: this.phone,
					sex: this.sex,
					birthday: this.birthday,
					photo: this.photo,
					age: this.age,
					content: this.content,
					userBackgroundImage: this.swiperList,
					label: this.label,
					height: this.height,
					weight: this.weight,
					musicUrl: this.voiceIntroduce,
					musicSec: this.sec

				}).then(res => {
					if (res.code === 0) {
						uni.showToast({
							title: this.$t('user.baocun'), //保存成功
							icon: "none"
						})
						this.getUserInfo()
						setTimeout(function() {
							uni.navigateBack()
						}, 1000)
					} else {
						uni.showToast({
							title: res.msg,
							icon: "none"
						})
					}
				})
			},
			detePhone(index) {
				this.photos.splice(index, 1)
			},
			detePhones(index) {
				this.swiperLists.splice(index, 1)
			},
			getUserInfo() {
				let userId = uni.getStorageSync('userId')
				this.$Request.get("/app/user/selectUserById").then(res => {
					if (res.code == 0) {
						if (res.data.sex == 1) {
							this.sexs = this.$t('user.man'); // '男'
						} else if (res.data.sex == 2) {
							this.sexs = this.$t('user.woman'); //'女'
						} else {
							this.sexs = ''
						}

						this.sex = res.data.sex ? res.data.sex : ''

						if (this.sex) {
							this.isSex = true
						} else {
							this.isSex = false
						}
						this.age = res.data.age
						this.birthday = res.data.birthday
						this.phone = res.data.phone;
						this.avatar = res.data.avatar
						this.userName = res.data.userName;
						this.content = res.data.content
						if (res.data.photo) {
							this.photo = res.data.photo
							this.photos = res.data.photo.split(',')
						}
						if (res.data.userBackgroundImage) {
							this.swiperList = res.data.userBackgroundImage
							this.swiperLists = res.data.userBackgroundImage.split(',')
						}
						if (res.data.voiceIntroduce) {
							this.status = 2
						} else {
							this.status = 1
						}
						if (res.data.musicUrl) {
							this.voiceIntroduce = res.data.musicUrl
							this.sec = res.data.musicSec
							this.recordLength = res.data.musicSec
							this.status = 2
						}
						this.height = res.data.height
						this.weight = res.data.weight

					}
					uni.hideLoading();
				});


			},
			close1() {
				this.showbrith = false
			},
			confirmbrith(e) {
				let data = uni.$u.timeFormat(e.value, 'yyyy-mm-dd');
				this.birthday = data
				this.showbrith = false
			},
			uploadImg(e) {
				let token = uni.getStorageSync('token')

				if (!token) {
					this.goLoginInfo();
					return;
				}
				let that = this;
				// #ifdef APP
				// 在弹出选择弹框之前先判断一下是否获取了相册权限
				const sysInfo = uni.getSystemInfoSync()
				if (sysInfo.osName == 'ios') { //ios

				} else { //安卓
					var Manifest = plus.android.importClass("android.Manifest");
					var MainActivity = plus.android.runtimeMainActivity();
					let flag = MainActivity.checkSelfPermission(Manifest.permission.CAMERA)
					console.log(flag); // 查看是否拥有相机权限 -1/0
					if (flag == -1) { //没有授权
						that.isShowTips = true
						plus.android.requestPermissions(['android.permission.CAMERA'], (success) => {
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
				var url = null;
				that.showAvatr = false
				if (e.id === 1) {
					// 用户点击了预览当前图片
					// 可以自己实现当前头像链接的读取
					let url = that.avatar;
					let arr = []
					arr.push(url)
					uni.previewImage({
						// 预览功能图片也必须是数组的
						urls: arr
					})
				} else if (e.id === 2) {
					uni.chooseImage({
						count: 1, //默认9
						sizeType: ['original', 'compressed'], //可以指定是原图还是压缩图，默认二者都有
						sourceType: ['album'], //从相册选择
						success: function(res) {
							uni.showLoading({
								title: that.$t('loadingText.scz')//'上传中...'
							});
							let token = uni.getStorageSync('token');
							let userId = uni.getStorageSync('userId');
							uni.uploadFile({
								// url: that.config("APIHOST1") +'/alioss/uploads', //真实的接口地址
								url: 'https://spjygj.xianmxkj.com/sqx_fast/alioss/uploads', //真实的接口地址
								filePath: res.tempFilePaths[0],
								header: {
									token: token
								},
								name: 'file',
								success: uploadFileRes => {
									uni.hideLoading();
									let url = JSON.parse(uploadFileRes.data)
									if (url.code == 0) {
										that.avatar = url.data
									} else {
										uni.showToast({
											title: url.msg,
											icon: 'none'
										})
									}


								}
							});
						}
					});
				}
			},

			addImage(index) {
				let that = this
				let count = ''
				if (index == 1) {
					count = 6 - that.photos.length
				} else {
					count = 1
				}
				uni.chooseImage({
					count: count,
					sourceType: ['album', 'camera'],
					success: res => {
						for (let i = 0; i < res.tempFilePaths.length; i++) {
							uni.showLoading({
								title: that.$t('loadingText.scz')//'上传中...'
							});
							// console.log('开始上传图片')
							uni.uploadFile({ // 上传接口
								// url: that.config("APIHOST1") + '/alioss/uploads', //真实的接口地址
								url: 'https://spjygj.xianmxkj.com/sqx_fast/alioss/uploads', //真实的接口地址
								filePath: res.tempFilePaths[i],
								name: 'file',
								success: (uploadFileRes) => {
									uni.hideLoading();
									let url = JSON.parse(uploadFileRes.data)
									if (url.code == 0) {
										if (index == 1) {
											that.photos.push(url.data)
										} else {
											that.swiperLists.push(url.data)
										}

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
		}
	}
</script>

<style lang="less">
	page {
		background: #F2F2F7;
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


	::v-deep.u-textarea {
		padding: 0 !important;
	}

	.from-item {
		border: 1px solid #E6E6E6;
		border-radius: 18rpx;
		padding: 20rpx 30rpx;
		margin-top: 20rpx;
	}

	button::after {
		border: none;
		background-color: none;
	}

	button {
		display: flex;
		align-items: center;
		position: relative;
		display: block;
		margin-left: auto;
		margin-right: auto;
		padding-left: 0px;
		padding-right: 0px;
		box-sizing: border-box;
		text-decoration: none;
		line-height: 96rpx;
		overflow: hidden;
		color: #FFFFFF;
		/* background-color: #fff; */
		background-color: rgba(255, 255, 255, 0) !important;
		font-size: 28rpx;
		width: 100%;
		height: 100%;
		color: #21FD91;
	}

	.box {
		border-radius: 24rpx;
		padding: 30rpx;
		margin: 30rpx;
		background: #FFFFFF;
		position: relative;
	}

	.zhuy1 {
		position: absolute;
		right: 40rpx;
		top: 30rpx;
		z-index: 99;
	}

	.phtone {
		position: absolute;

		right: 30%;
		/* #ifdef H5 */
		bottom: -10rpx;
		transform: translate(-20%, 0);
		/* #endif */
		/* #ifndef H5 */
		bottom: -40rpx;
		transform: translate(0, 0);
		/* #endif */

	}

	.name {
		width: 230rpx;
		font-size: 32rpx;
		font-family: PingFang SC;
		font-weight: bold;
		color: #000000;
	}

	.btn {
		width: 686rpx;
		height: 100rpx;
		background: linear-gradient(111deg, #FE6D70 0%, #FC8C80 100%);
		box-shadow: 3rpx 6rpx 12rpx 0rpx #C9E5FF;
		border-radius: 24rpx;
		font-size: 32rpx;
		font-family: PingFang SC;
		font-weight: bold;
		color: #FFFFFF;
		margin: 0 auto;
		text-align: center;
		line-height: 100rpx;
	}


	.u-rela {
		// width: 360rpx;
		// height: 78rpx;
		background: linear-gradient(111deg, #FE6D70 0%, #FC8C80 100%);
		border-radius: 50rpx;
		display: flex;
		align-items: center;
		justify-content: center;
		padding: 10rpx 20rpx;
		color: #FFFFFF;
	}
</style>