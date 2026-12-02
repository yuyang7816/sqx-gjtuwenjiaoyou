<template>
	<view class="page" style="background-color: #ffffff;">
		<view class="feedback-title">
			<text>{{$t('yijian.yjwt')}}</text>
			<text @tap="chooseMsg">{{$t('yijian.ksjr')}}</text>
		</view>
		<view class="feedback-body">
			<textarea :placeholder="$t('yijian.plaxq')+'...'" v-model="sendDate.content" class="feedback-textare" />
		</view>
		<view class="feedback-title"><text>{{$t('login.yxname')}}</text></view>
		<view class="feedback-body">
			<input class="feedback-input" v-model="sendDate.contact" :placeholder="$t('yijian.lx') " />
		</view>

		<button style="" class="feedback-submit" @tap="send">{{$t('yijian.tj')}}</button>


		<u-action-sheet :actions="list" :show="show" :safeAreaInsetBottom="true"
			:cancelText="$t('index.qx')" @select="select" @close="show = false"></u-action-sheet>

	</view>
</template>

<script>
	export default {
		data() {
			return {
				// msgContents: ['界面显示错乱', '启动缓慢，卡出翔了', 'UI无法直视，丑哭了', '偶发性崩溃'],
				stars: [1, 2, 3, 4, 5],
				imageList: [],
				sendDate: {
					score: 5,
					content: '',
					contact: ''
				},
				list: [{
						name: '', //界面显示错乱
					},
					{
						name: '', //启动缓慢，卡出翔了
					},
					{
						name: '', //UI无法直视，丑哭了
					}, {
						name: '', //偶发性崩溃
					}
				],
				show: false

			};
		},
		onLoad() {

			uni.setNavigationBarTitle({
				title: this.$t('set.yjfk') //'意见反馈'
			})

			this.list[0].name = this.$t('msgCont.jmcl')
			this.list[1].name = this.$t('msgCont.qdhm')
			this.list[2].name = this.$t('msgCont.ui')
			this.list[3].name = this.$t('msgCont.bk')

			let deviceInfo = {
				appid: plus.runtime.appid,
				imei: plus.device.imei, //设备标识
				p: plus.os.name === 'Android' ? 'a' : 'i', //平台类型，i表示iOS平台，a表示Android平台。
				md: plus.device.model, //设备型号
				app_version: plus.runtime.version,
				plus_version: plus.runtime.innerVersion, //基座版本号
				os: plus.os.version,
				net: '' + plus.networkinfo.getCurrentType()
			};
			this.sendDate = Object.assign(deviceInfo, this.sendDate);
		},
		methods: {
			close(e) {
				this.imageList.splice(e, 1);
			},
			select(e){
				console.log(e)
				this.sendDate.content = e.name
				this.show = false
			},
			chooseMsg() {
				this.show = true
			},
			chooseImg() {
				//选择图片
				uni.chooseImage({
					sourceType: ['camera', 'album'],
					sizeType: 'compressed',
					count: 8 - this.imageList.length,
					success: res => {
						this.imageList = this.imageList.concat(res.tempFilePaths);
					}
				});
			},
			chooseStar(e) {
				//点击评星
				this.sendDate.score = e;
			},
			previewImage() {
				//预览图片
				uni.previewImage({
					urls: this.imageList
				});
			},
			send() {
				//发送反馈
				if (!this.sendDate.content) {
					uni.showToast({
						icon: 'none',
						title: this.$t('yijian.plaqdr') //'请输入反馈内容'
					});
					return;
				}
				if (this.$queue.getChatSearchKeys(this.sendDate.content)) {
					uni.showToast({
						title: this.$t('dt.placont'), //"输入内容带有非法关键字请重新输入",
						mask: false,
						duration: 1500,
						icon: "none"
					});

					return;
				}
				if (!this.sendDate.contact) {
					uni.showToast({
						icon: 'none',
						title: this.$t('yijian.playx')//'请填写邮箱'
					});
					return;
				}
				// this.$queue.showLoading('加载中...');
				uni.showLoading({
					title:this.$t('loadingText.jzz')
				})
				this.$Request.postJson('/app/message/insertMessage', {
					title: this.sendDate.contact,
					content: JSON.stringify(this.sendDate),
					state: 2
				}).then(res => {
					if (res.code === 0) {
						uni.showToast({
							title: this.$t('yijian.fkcg')//'反馈成功'
						});
						setTimeout(function() {
							uni.navigateBack();
						}, 1000);
					} else {
						uni.hideLoading();
						uni.showModal({
							showCancel: false,
							title: this.$t('yijian.fksb'),//'反馈成功',
							content: res.msg
						});
					}
				});
			}
		}
	};
</script>

<style>
	@font-face {
		font-family: uniicons;
		font-weight: normal;
		font-style: normal;
		src: url('https://img-cdn-qiniu.dcloud.net.cn/fonts/uni.ttf') format('truetype');
	}

	page {
		background-color: #FFFFFF !important;
	}

	view {
		font-size: 28upx;
	}


	/*问题反馈*/
	.feedback-title {
		display: flex;
		flex-direction: row;
		justify-content: space-between;
		align-items: center;
		padding: 20upx;
		color: #8f8f94;
		font-size: 28upx;
	}

	.feedback-star-view.feedback-title {
		justify-content: flex-start;
		margin: 0;
	}

	.feedback-body {
		font-size: 32upx;
		padding: 10upx;
		margin: 16upx;
		border-radius: 16upx;
		background: #F5F5F5;
		/* color: #FFF; */
	}

	.feedback-textare {
		height: 200upx;
		font-size: 30upx;
		line-height: 50upx;
		width: 100%;
		box-sizing: border-box;
		padding:10upx 10upx 0;

	}

	.feedback-input {
		font-size: 32upx;
		height: 60upx;
		padding: 15upx 20upx;
		line-height: 60upx;
	}


	.feedback-submit {
		background: linear-gradient(111deg, #FE6D70 0%, #FC8C80 100%);
		color: #FFFFFF;
		margin: 20upx;
		margin-top: 32upx;
	}
</style>