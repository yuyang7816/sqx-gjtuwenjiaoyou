<template>
	<view>
		<view class="lists flex align-center justify-center">
			<view class="list-box flex justify-between flex-wrap">

				<!-- 左边数据 -->
				<view class="list-box-ite">
					<view @click="clickItem(item)" class="list-box-ite-item" v-for="(item,index) in arrListLeft"
						:key="index">
						<view class="list-box-ite-item-img">
							<image :src="item.userImages?item.userImages:'../static/logo.png'" mode="widthFix"></image>
						</view>
						<view class="list-box-ite-top"
							:style="current!=3?'justify-content: space-between;':'justify-content: end;'">
							<view class="list-box-ite-item-txt-l" v-if="current!=3">{{item.addressCity}}</view>
							<view class="list-box-ite-item-zx" v-if="item.onLine==1">
								<view class="dian"></view>
								{{$t('index.zx')}}
							</view>
							<view class="list-box-ite-item-zx" v-if="item.onLine==2">
								<view class="dians"></view>
								{{$t('index.lx')}}
							</view>
						</view>
						<view class="list-box-ite-bot">
							<view class="flex align-center">
								<view class="list-box-ite-item-txt">{{item.userName}}</view>
								<view v-if="item.sex==1" class="userInfos-top-l-b-x manActive">
									<u-icon name="man" color="#FFFFFF" size="12"></u-icon>
									{{item.age}}
								</view>
								<view v-if="item.sex==2" class="userInfos-top-l-b-x wmanActive ">
									<u-icon name="woman" color="#FFFFFF" size="12"></u-icon>
									{{item.age}}
								</view>
							</view>
							<!-- #ifndef MP-WEIXIN -->
							<view class="list-box-ite-botsp"
								:style="current==3&&item.isVoiceChat==1||item.isVideoChat==1?'justify-content: space-between;':''">
								<view>
									<view class="list-box-ite-item-txt-l" v-if="item.isVoiceChat==1">
										{{$t('index.yuyin')}}{{item.voiceChatPrice}}{{$t('index.bi')}}/{{$t('index.fz')}}</view>
									<view class="list-box-ite-item-txt-l" v-if="item.isVideoChat==1">
										{{$t('index.shipin')}}{{item.videoChatPrice}}{{$t('index.bi')}}/{{$t('index.fz')}}</view>
								</view>
								<view class="shipnbtb" v-if="current==3&&item.isVoiceChat==1||item.isVideoChat==1">
									<image src="../static/images/jiaoyou/dphone.png"></image>
								</view>
							</view>
							<!-- #endif -->
						</view>
					</view>
				</view>
				<!-- 右边数据 -->
				<view class="list-box-ite">
					<view @click="clickItem(item)" class="list-box-ite-item" v-for="(item,index) in arrListRight"
						:key="index">
						<view class="list-box-ite-item-img">
							<image :src="item.userImages" mode="widthFix"></image>
						</view>
						<view class="list-box-ite-top"
							:style="current!=3?'justify-content: space-between;':'justify-content: end;'">
							<view class="list-box-ite-item-txt-l" v-if="current!=3">{{item.addressCity}}</view>
							<view class="list-box-ite-item-zx" v-if="item.onLine==1">
								<view class="dian"></view>
								{{$t('index.zx')}}
							</view>
							<view class="list-box-ite-item-zx" v-if="item.onLine==2">
								<view class="dians"></view>
								{{$t('index.lx')}}
							</view>
						</view>
						<view class="list-box-ite-bot">
							<view class="flex align-center">
								<view class="list-box-ite-item-txt">{{item.userName}}</view>
								<view v-if="item.sex==1" class="userInfos-top-l-b-x manActive">
									<u-icon name="man" color="#FFFFFF" size="12"></u-icon>
									{{item.age}}
								</view>
								<view v-if="item.sex==2" class="userInfos-top-l-b-x wmanActive ">
									<u-icon name="woman" color="#FFFFFF" size="12"></u-icon>
									{{item.age}}
								</view>
							</view>
							<!-- #ifndef MP-WEIXIN -->
							<view class="list-box-ite-botsp"
								:style="current==3&&item.isVoiceChat==1||item.isVideoChat==1?'justify-content: space-between;':''">
								<view>
									<view class="list-box-ite-item-txt-l" v-if="item.isVoiceChat==1">
										{{$t('index.yuyin')}}{{item.voiceChatPrice}}{{$t('index.bi')}}/{{$t('index.fz')}}</view>
									<view class="list-box-ite-item-txt-l" v-if="item.isVideoChat==1">
										{{$t('index.shipin')}}{{item.videoChatPrice}}{{$t('index.bi')}}/{{$t('index.fz')}}</view>
								</view>
								<view class="shipnbtb" v-if="current==3&&item.isVoiceChat==1||item.isVideoChat==1">
									<image src="../static/images/jiaoyou/dphone.png"></image>
								</view>
							</view>
							<!-- #endif -->
						</view>
					</view>
				</view>
			</view>
		</view>
	</view>
</template>

<script>
	export default {
		name: "userList",
		props: {
			//背景颜色
			bgColor: {
				type: String,
				default: 'linear-gradient(43deg, #27333E 1%, #2F283F 84%)'
			},
			list: {
				type: Array,
				default: []
			},
			className: {
				type: Boolean,
				default: false
			},
			current: {
				type: Number,
				default: 0
			}
		},
		data() {
			return {
				userId: uni.getStorageSync('userId'),
				arrListLeft: [], //左边数据
				arrListRight: [], //右边数据
			}
		},
		watch: {
			list: {
				handler() {
					this.spliceArrayListr()
				},
				deep: true,
			}
		},
		created() {
			this.spliceArrayListr()
		},
		methods: {
			/**
			 * @param {Object} item
			 * 点击事件
			 */
			clickItem(item) {
				this.$emit('success', item);
			},
			/**
			 * @param {Array} list 原数组
			 * @param {number} type 1:是从奇数开始，2是从偶数开始
			 * 拆分数据
			 */
			spliceArrayListr() {
				this.arrListRight = []
				this.arrListLeft = []
				this.list.map((item, index) => {
					if (index % 2 === 0) {
						this.arrListLeft.push(item)
					} else {
						this.arrListRight.push(item)
					}
				})
			},
		}
	}
</script>

<style lang="scss">
	.lists {
		width: 100%;
		height: auto;

		.list-box {
			width: 686rpx;
			height: 100%;

		}

		.list-box-ite {
			width: calc((100% - 20rpx) / 2);
			height: auto;
		}

		.list-box-ite-item {
			width: 100%;
			height: auto;
			margin-bottom: 20rpx;
			border-radius: 24rpx;
			position: relative;

			.list-box-ite-item-img {
				width: 100%;
				border-radius: 24rpx;
				min-height: 300rpx;

				image {
					width: 100%;
					min-height: 300rpx;
					border-radius: 24rpx;
				}
			}

			.list-box-ite-top {
				width: 100%;
				// background: linear-gradient(to bottom, rgba(0, 0, 0, 0) 1%, rgba(0, 0, 0, 0.1) 84%);
				padding: 10rpx 10rpx 25rpx 19rpx;
				border-radius: 0 0 24rpx 24rpx;
				position: absolute;
				top: 5rpx;
				display: flex;
				align-items: center;

			}

			.list-box-ite-bot {
				width: 100%;
				background: linear-gradient(to bottom, rgba(0, 0, 0, 0) 1%, rgba(0, 0, 0, 0.1) 84%);
				padding: 19rpx 20rpx 25rpx 19rpx;
				border-radius: 0 0 24rpx 24rpx;
				position: absolute;
				bottom: 5rpx;
			}

			.list-box-ite-botsp {
				display: flex;
				align-items: center;
			}

			.list-box-ite-item-zx {
				.dian {
					width: 12rpx;
					height: 12rpx;
					background: #0EDC32;
					border-radius: 50%;
					margin-right: 10rpx;
				}

				.dians {
					width: 12rpx;
					height: 12rpx;
					background: #ff0000;
					border-radius: 50%;
					margin-right: 10rpx;
				}

				font-family: PingFang SC;
				font-weight: 500;
				font-size: 22rpx;
				color: #FFFFFF;
				display: flex;
				align-items: center;
				height: 36rpx;
				border-radius: 18rpx;
				background: rgba(0, 0, 0, 0.4);
				padding: 0 15rpx;
			}


			.list-box-ite-item-txt {
				font-family: Source Han Sans CN;
				font-weight: bold;
				font-size: 32rpx;
				color: #FFFFFF;
			}

			.userInfos-top-l-b-x {
				display: flex;
				align-items: center;
				width: 70rpx;
				height: 30rpx;
				border-radius: 17rpx;
				justify-content: center;
				font-family: PingFang SC;
				font-weight: 500;
				font-size: 20rpx;
				margin-left: 10rpx;

			}

			.manActive {
				color: #FFFFFF;
				background: #518DF7;
			}

			.wmanActive {
				color: #FFFFFF;
				background: #FF56B6;
			}


			.list-box-ite-item-txt-l {
				font-family: PingFang SC;
				font-size: 24rpx;
				color: #FFFFFF;
				margin-top: 8rpx;
			}

			.shipnbtb {
				width: 60rpx;
				height:60rpx;
				border-radius: 55rpx;
				background: #FF56B6;
				font-family: PingFang SC;
				font-weight: 500;
				font-size: 24rpx;
				color: #FFFFFF;
				display: flex;
				align-items: center;
				justify-content: center;

				image {
					width: 30rpx;
					height: 30rpx;
					margin-right: 6rpx;
				}
			}
		}

	}
</style>